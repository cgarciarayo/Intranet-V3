package es.futurespace.intranet.exception;

import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Date;

@ControllerAdvice
public class ExceptionResourceHandler extends ResponseEntityExceptionHandler {
    final Logger log = LoggerFactory.getLogger(ExceptionResourceHandler.class);

    final String EXCEPTION_MSG = "Exception";

    @ExceptionHandler(value = {IntranetException.class})
    protected ResponseEntity<Object> intranetExceptionHandler(IntranetException e) {
        // payload containing exception details
        ApiException apiException = new ApiException(
                e.getOriginalException() != null ? e.getOriginalException().getLocalizedMessage() : e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                e.getErrorKey() == null ? ErroresEnum.UNKNOWN_INTERNAL_ERROR.getCode() : e.getErrorKey(),
                new Date(System.currentTimeMillis())
        );

        // exception log
        if (e.getOriginalException() != null) {
            log.error(EXCEPTION_MSG, e.getOriginalException());
        } else {
            log.error(EXCEPTION_MSG, e);
        }

        // Return response entity
        return new ResponseEntity<>(apiException, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Método que controla cualquier excepción no definida en los anterior métodos
     *
     * @param e Excepción no controlada
     * @return Devuelve una respuesta estándar indicando que ha habido un error interno no controlado
     */
    @ExceptionHandler(value = {Exception.class})
    protected ResponseEntity<Object> genericExceptionHandler(Exception e) {
        // payload containing exception details
        ApiException apiException = new ApiException(
                StringUtils.hasText(e.getLocalizedMessage()) ? e.getLocalizedMessage() : ErroresEnum.UNKNOWN_INTERNAL_ERROR.getValue(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErroresEnum.UNKNOWN_INTERNAL_ERROR.getCode(),
                new Date(System.currentTimeMillis())
        );

        log.error(EXCEPTION_MSG, e);

        // Return response entity
        return new ResponseEntity<>(apiException, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}