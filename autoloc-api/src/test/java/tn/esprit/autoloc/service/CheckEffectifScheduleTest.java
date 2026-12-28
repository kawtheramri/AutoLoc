package tn.esprit.autoloc.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.dto.AgenceNbEmployesDto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(CheckEffectifScheduleTest.Config.class)
class CheckEffectifScheduleTest {

    private static final String HEADER = "=== Contrôle des effectifs des agences ===";
    private static final String DETAIL =
            "Agence ariana : effectif déclaré 5, employés réels 0 => INCOHÉRENCE";
    private static final String WARNING =
            "Incohérence agence 11 (Agence ariana) : effectif = 5, employés réels = 0";
    private static final CountDownLatch CONTROLS_RECEIVED = new CountDownLatch(3);
    private static final CapturingAppender LOGS = new CapturingAppender();

    static {
        LOGS.start();
        ((Logger) LoggerFactory.getLogger(AgenceServiceImpl.class)).addAppender(LOGS);
    }

    @Test
    void enteteEtAvertissementSontEmisToutesLes15Secondes() throws InterruptedException {
        assertTrue(CONTROLS_RECEIVED.await(35, TimeUnit.SECONDS),
                "trois contrôles planifiés doivent se terminer");
        List<ILoggingEvent> events = LOGS.snapshot();
        List<ILoggingEvent> headers = events.stream()
                .filter(event -> event.getLevel() == Level.INFO && HEADER.equals(event.getFormattedMessage()))
                .toList();
        List<ILoggingEvent> warnings = events.stream()
                .filter(event -> event.getLevel() == Level.WARN && WARNING.equals(event.getFormattedMessage()))
                .toList();
        List<ILoggingEvent> details = events.stream()
                .filter(event -> event.getLevel() == Level.INFO && DETAIL.equals(event.getFormattedMessage()))
                .toList();

        assertTrue(headers.size() >= 3, "en-têtes reçus : " + headers.size());
        assertTrue(details.size() >= 3, "détails d'agence reçus : " + details.size());
        assertTrue(warnings.size() >= 3, "avertissements reçus : " + warnings.size());
        assertIntervalleDe15Secondes(headers.get(0), headers.get(1));
        assertIntervalleDe15Secondes(headers.get(1), headers.get(2));
        assertEquals(HEADER, headers.get(0).getFormattedMessage());
    }

    @AfterAll
    static void detachLoggerAppender() {
        Logger logger = (Logger) LoggerFactory.getLogger(AgenceServiceImpl.class);
        logger.detachAppender(LOGS);
        LOGS.stop();
    }

    private static void assertIntervalleDe15Secondes(ILoggingEvent premiere, ILoggingEvent suivante) {
        long intervalle = suivante.getTimeStamp() - premiere.getTimeStamp();
        assertTrue(intervalle >= 14_000 && intervalle <= 16_000,
                "intervalle entre deux en-têtes : " + intervalle + " ms");
    }

    private static final class CapturingAppender extends AppenderBase<ILoggingEvent> {
        private final List<ILoggingEvent> events = Collections.synchronizedList(new ArrayList<>());

        @Override
        protected void append(ILoggingEvent event) {
            events.add(event);
            if (event.getLevel() == Level.WARN && WARNING.equals(event.getFormattedMessage())) {
                CONTROLS_RECEIVED.countDown();
            }
        }

        private List<ILoggingEvent> snapshot() {
            synchronized (events) {
                return List.copyOf(events);
            }
        }
    }

    @Configuration
    @EnableScheduling
    static class Config {

        @Bean
        IAgenceRepository agenceRepository() {
            IAgenceRepository repository = mock(IAgenceRepository.class);
            when(repository.agencesAvecStats()).thenReturn(List.of(
                    new AgenceNbEmployesDto(11L, "Agence ariana", 5, 0L)));
            return repository;
        }

        @Bean
        IVehiculeService vehiculeService() {
            return mock(IVehiculeService.class);
        }

        @Bean
        IEmployeService employeService() {
            return mock(IEmployeService.class);
        }

        @Bean
        AgenceServiceImpl agenceService(IAgenceRepository agenceRepository,
                                        IVehiculeService vehiculeService,
                                        IEmployeService employeService) {
            return new AgenceServiceImpl(agenceRepository, vehiculeService, employeService);
        }
    }
}
