package tn.esprit.autoloc.aspect;

import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RepositoryLoggingTests {

    @Test
    void logueLeDebutEtLaFinAvecLeNomDeLaMethodeEtDuDepot() {
        IAgenceRepository target = mock(IAgenceRepository.class);
        when(target.findByNom("Ariana")).thenReturn(List.of());
        AspectJProxyFactory proxyFactory = new AspectJProxyFactory(target);
        proxyFactory.addAspect(new RepositoryLogging());
        IAgenceRepository repository = proxyFactory.getProxy();

        java.util.logging.Logger logger =
                java.util.logging.Logger.getLogger(RepositoryLogging.class.getName());
        List<String> messages = new ArrayList<>();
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
            assertEquals(List.of(), repository.findByNom("Ariana"));
        } finally {
            logger.removeHandler(handler);
        }

        assertEquals(List.of(
                "Début d'exécution de la méthode findByNom de la classe IAgenceRepository",
                "Fin d'exécution de la méthode findByNom de la classe IAgenceRepository"), messages);
    }
}
