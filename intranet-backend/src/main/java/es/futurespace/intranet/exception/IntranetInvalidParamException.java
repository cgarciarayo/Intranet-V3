package es.futurespace.intranet.exception;

/**
 * Se utiliza para indicar resultados inválidos en las validaciones que se realizan sobre
 * los beans/dto que formen parte del flujo.
 * Siguen necesitando para su lanzamiento, un código de error (definido en constantes)
 */
public class IntranetInvalidParamException extends IntranetException {

    public IntranetInvalidParamException(Exception e) {
        super(e);
    }

    public IntranetInvalidParamException(String message) {
        super(message);
    }

    public IntranetInvalidParamException(String message, String entityName, String errorKey, String defaultMessage) {
        super(message, entityName, errorKey, defaultMessage);
    }

}
