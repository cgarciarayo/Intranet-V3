package es.futurespace.intranet.exception;

import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Date;

@ControllerAdvice
public class ExceptionResourceHandler extends ResponseEntityExceptionHandler {
    final Logger log = LoggerFactory.getLogger(ExceptionResourceHandler.class);

    final String EXCEPTION_MSG = "Exception";

    @ExceptionHandler(value = { IntranetException.class })
    protected ResponseEntity<Object> intranetExceptionHandler(IntranetException e) {

        //Payload containing exception details

        ApiException apiException = new ApiException(
                e.getMessage().isEmpty() ? ErroresEnum.NOT_FOUND.getValue() : e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                e.getErrorKey().isEmpty() ? ErroresEnum.NOT_FOUND.getCode() : e.getErrorKey(),
                new Date(System.currentTimeMillis())
        );

         // exception log

        log.error(EXCEPTION_MSG, e);


         // Retun response entity

        return new ResponseEntity<>(apiException, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
