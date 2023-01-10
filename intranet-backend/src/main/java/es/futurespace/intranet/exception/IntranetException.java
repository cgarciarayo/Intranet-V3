package es.futurespace.intranet.exception;


import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.http.HttpStatus;

/**
 * Esta clase sirve para crear una Excepcion propia de este proyecto
 *
 * @author: Intranet
 * @version: 23/06/2020
 */
public class IntranetException extends Exception {

    private String entityName;
    private String errorKey;
    private String defaultMessage;
    private HttpStatus status;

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

    public IntranetException(Class<?> clazz, Object property) {
        this.defaultMessage = "Entity " + clazz.getName() + " not found for parameters " + String.valueOf(property);
    }

    public IntranetException(Class<?> clazz){
        this.defaultMessage = "Entity " + clazz.getName() + " not found.";
    }

    public IntranetException(HttpStatus status) {
        this.status = status;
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
