package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.logging.Logger;

@Aspect
@Component
public class RepositoryLogging {

    private final Logger logger = Logger.getLogger(getClass().getName());

    @Around("this(org.springframework.data.repository.Repository+)")
    public Object logRepositoryMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String repositoryName = Arrays.stream(AopProxyUtils.proxiedUserInterfaces(joinPoint.getThis()))
                .filter(type -> type.getPackageName().startsWith("tn.esprit.autoloc.repository"))
                .map(Class::getSimpleName)
                .findFirst()
                .orElse(joinPoint.getTarget().getClass().getSimpleName());

        logger.info("Début d'exécution de la méthode " + methodName
                + " de la classe " + repositoryName);
        try {
            return joinPoint.proceed();
        } finally {
            logger.info("Fin d'exécution de la méthode " + methodName
                    + " de la classe " + repositoryName);
        }
    }
}
