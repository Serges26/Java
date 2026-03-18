package web.error;

import domain.exception.InvalidGameException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidGameException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidGame(InvalidGameException ex) {
        return new ErrorResponse(ex.getMessage());
    }
}