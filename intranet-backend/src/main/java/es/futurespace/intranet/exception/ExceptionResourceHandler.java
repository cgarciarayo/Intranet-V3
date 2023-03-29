package es.futurespace.intranet.exception;

import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;

@ControllerAdvice
@Log4j2
public class ExceptionResourceHandler extends ResponseEntityExceptionHandler {

    private static final String exceptionMsg = "Exception";

    @ExceptionHandler(value = {IntranetException.class})
    protected ResponseEntity<Object> intranetExceptionHandler(IntranetException e) {
        // payload containing exception details
        ApiExceptionBody apiExceptionBody = new ApiExceptionBody(
                e.getOriginalException() != null ? e.getOriginalException().getLocalizedMessage() : e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                e.getErrorKey() == null ? ErroresEnum.UNKNOWN_INTERNAL_ERROR.getCode() : e.getErrorKey(),
                new Date(System.currentTimeMillis())
        );

        // exception log
        if (e.getOriginalException() != null) {
            log.error(exceptionMsg, e.getOriginalException());
        } else {
            log.error(exceptionMsg, e);
        }

        // Return response entity
        return new ResponseEntity<>(apiExceptionBody, HttpStatus.INTERNAL_SERVER_ERROR);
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
        ApiExceptionBody apiExceptionBody = new ApiExceptionBody(
                StringUtils.hasText(e.getLocalizedMessage()) ? e.getLocalizedMessage() : ErroresEnum.UNKNOWN_INTERNAL_ERROR.getValue(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErroresEnum.UNKNOWN_INTERNAL_ERROR.getCode(),
                new Date(System.currentTimeMillis())
        );

        log.error(exceptionMsg, e);

        // Return response entity
        return new ResponseEntity<>(apiExceptionBody, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Método que controla las excepciones relacionadas con el tamaño de los archivos
     *
     * @param e Excepción no controlada
     * @return Devuelve una respuesta estándar indicando que ha habido un error interno no controlado
     */
    @ExceptionHandler(value = {MaxUploadSizeExceededException.class})
    protected ResponseEntity<Object> handleMaxSizeException(
            MaxUploadSizeExceededException e
    ) {
        // payload containing exception details
        ApiExceptionBody apiExceptionBody = new ApiExceptionBody(
                StringUtils.hasText(e.getLocalizedMessage()) ? e.getLocalizedMessage() : ErroresEnum.FILE_SIZE_PROBLEM.getValue(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErroresEnum.FILE_SIZE_PROBLEM.getCode(),
                new Date(System.currentTimeMillis())
        );

        log.error(exceptionMsg, e);

        // Return response entity
        return new ResponseEntity<>(apiExceptionBody, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}