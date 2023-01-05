package es.futurespace.intranet.config;

import es.futurespace.intranet.exception.IntranetException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class ExceptionResourceHandler extends ResponseEntityExceptionHandler {
    final Logger log = LoggerFactory.getLogger(ExceptionResourceHandler.class);

    final String EXCEPTION_MSG = "Exception";

    @ExceptionHandler(value = { IntranetException.class })
    protected ResponseEntity<Object> intranetExceptionHandler(IntranetException ex) {
        log.error(EXCEPTION_MSG, ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getDefaultMessage());
    }
}
