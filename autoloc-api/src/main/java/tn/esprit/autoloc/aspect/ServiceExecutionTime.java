package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.logging.Logger;

@Aspect
@Component
public class ServiceExecutionTime {

    private final Logger logger = Logger.getLogger(getClass().getName());

    @Around("execution(public * tn.esprit.autoloc.service..*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            double elapsedMillis = (System.nanoTime() - startTime) / 1_000_000.0;
            String methodName = joinPoint.getSignature().getName();
            String serviceName = joinPoint.getTarget().getClass().getSimpleName();
            logger.info("Temps d'exécution de la méthode " + methodName
                    + " de la classe " + serviceName + " : "
                    + String.format(Locale.ROOT, "%.3f ms", elapsedMillis));
        }
    }
}
