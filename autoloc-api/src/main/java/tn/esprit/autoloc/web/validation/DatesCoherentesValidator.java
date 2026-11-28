package tn.esprit.autoloc.web.validation;

import java.lang.reflect.Method;
import java.time.LocalDate;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DatesCoherentesValidator implements ConstraintValidator<tn.esprit.autoloc.web.validation.DatesCoherentes, Object> {

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        try {
            Object dateDebut = value.getClass().getMethod("getDateDebut").invoke(value);
            Object dateFin = value.getClass().getMethod("getDateFin").invoke(value);
            if (dateDebut == null || dateFin == null) {
                return true;
            }
            LocalDate debut = (LocalDate) dateDebut;
            LocalDate fin = (LocalDate) dateFin;
            return !fin.isBefore(debut);
        } catch (Exception e) {
            return true;
        }
    }
}
