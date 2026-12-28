package tn.esprit.autoloc.aspect;

import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.AgenceServiceImpl;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.service.IVehiculeService;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ServiceExecutionTimeTests {

    @Test
    void mesureUneMethodePubliqueDuServiceSansModifierSonResultat() {
        IAgenceRepository agenceRepository = mock(IAgenceRepository.class);
        IVehiculeService vehiculeService = mock(IVehiculeService.class);
        IEmployeService employeService = mock(IEmployeService.class);
        AgenceServiceImpl target =
                new AgenceServiceImpl(agenceRepository, vehiculeService, employeService);
        AspectJProxyFactory proxyFactory = new AspectJProxyFactory(target);
        proxyFactory.addAspect(new ServiceExecutionTime());
        IAgenceService agenceService = proxyFactory.getProxy();
        List<String> messages = new ArrayList<>();

        when(agenceRepository.agencesAvecStats()).thenReturn(List.of());
        java.util.logging.Logger logger =
                java.util.logging.Logger.getLogger(ServiceExecutionTime.class.getName());
        Handler handler = new Handler() {
            @Override
            public void publish(LogRecord record) {
                messages.add(record.getMessage());
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
        logger.addHandler(handler);

        try {
            assertEquals(List.of(), agenceService.findNbEmployesParAgence());
        } finally {
            logger.removeHandler(handler);
        }

        assertEquals(1, messages.size());
        Matcher duration = Pattern.compile(
                        "Temps d'exécution de la méthode findNbEmployesParAgence "
                                + "de la classe AgenceServiceImpl : (\\d+\\.\\d{3}) ms")
                .matcher(messages.get(0));
        assertTrue(duration.matches(), messages.get(0));
        assertTrue(Double.parseDouble(duration.group(1)) >= 0);
    }
}
