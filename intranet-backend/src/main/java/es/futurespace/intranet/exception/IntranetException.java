package es.futurespace.intranet.exception;


import es.futurespace.intranet.utils.enums.ErroresEnum;

/**
 * Esta clase sirve para crear una excepción propia
 */
public class IntranetException extends Exception {

    private String entityName;
    private String errorKey;
    private String defaultMessage;
    private Throwable originalException;


    public IntranetException(Exception e) {
        super(e);
    }

    public IntranetException(String message) {
        super(message);
    }

    public IntranetException(String message, String entityName, String errorKey, String defaultMessage) {
        super(message);
        this.defaultMessage = defaultMessage;
        this.errorKey = errorKey;
        this.entityName = entityName;
    }

    public IntranetException(ErroresEnum invalidCode) {
        this.errorKey = invalidCode.getCode();
        this.defaultMessage = invalidCode.getValue();
    }

    public IntranetException(ErroresEnum invalidCode, Throwable originalException) {
        this.errorKey = invalidCode.getCode();
        this.defaultMessage = invalidCode.getValue();
        this.originalException = originalException;
    }

    public IntranetException(Class<?> clazz, Object property) {
        super("Entity " + clazz.getName() + " not found for parameters " + property);
    }

    public IntranetException(Class<?> clazz) {
        super("Entity " + clazz.getName() + " not found.");
    }

    public Throwable getOriginalException() {
        return originalException;
    }

    public String getEntityName() {
        return entityName;
    }

    public String getErrorKey() {
        return errorKey;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
