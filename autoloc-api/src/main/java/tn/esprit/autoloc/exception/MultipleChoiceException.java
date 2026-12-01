package tn.esprit.autoloc.exception;

public class MultipleChoiceException extends RuntimeException {

    public MultipleChoiceException(String ressource, String field, String value) {
        super(ressource + " trouvé plusieurs fois avec " + field + " '" + value + "'");
    }
}