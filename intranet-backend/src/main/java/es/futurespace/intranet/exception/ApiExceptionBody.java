package es.futurespace.intranet.exception;

import lombok.Data;
import org.springframework.http.HttpStatus;

import java.util.Date;

@Data
public class ApiExceptionBody {
    private final String message;
    private final HttpStatus httpStatus;

    private final String errorKey;
    private final Date timestamp;

    public ApiExceptionBody(String message,
                            HttpStatus httpStatus,
                            String errorKey,
                            Date timestamp){
        this.message = message;
        this.httpStatus = httpStatus;
        this.errorKey = errorKey;
        this.timestamp = timestamp;
    }
}
