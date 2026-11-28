package tn.esprit.autoloc.web.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DatesCoherentesValidator.class)
public @interface DatesCoherentes {
    String message() default "La date de fin doit être postérieure ou égale à la date de début";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
