package es.futurespace.intranet.exception;

import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * Esta clase sirve para crear una excepción propia
 */
@Getter
@Setter
public class IntranetException extends Exception {

    private String entityName;
    private String errorKey;
    private String defaultMessage;
    private Throwable originalException;

    public IntranetException(Exception e) {
        super(e);
        this.defaultMessage = e.getMessage();
        this.originalException = e;
    }

    public IntranetException(String message) {
        super(message);
        this.defaultMessage = message;
    }

    public IntranetException(String message, String entityName, String errorKey, String defaultMessage) {
        super(message);
        this.entityName = entityName;
        this.errorKey = errorKey;
        this.defaultMessage = defaultMessage;
    }

    public IntranetException(ErroresEnum error) {
        super(error.getValue());
        this.errorKey = error.getCode();
        this.defaultMessage = error.getValue();
    }

    public IntranetException(ErroresEnum error, Throwable originalException) {
        super(error.getValue(), originalException);
        this.errorKey = error.getCode();
        this.defaultMessage = error.getValue();
        this.originalException = originalException;
    }

    public IntranetException(Class<?> clazz, Object property) {
        super("Entity " + clazz.getName() + " not found for parameters " + property);
        this.entityName = clazz.getName();
        this.defaultMessage = "Entity " + clazz.getName() + " not found for parameters " + property;
    }

    public IntranetException(Class<?> clazz) {
        super("Entity " + clazz.getName() + " not found.");
        this.entityName = clazz.getName();
        this.defaultMessage = "Entity " + clazz.getName() + " not found.";
    }
}