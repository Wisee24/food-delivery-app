package mk.ukim.finki.fooddeliverybackend.web.exception;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.fooddeliverybackend.model.exceptions.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;

@Hidden
@RestControllerAdvice
public class ApiExceptionHandler {
    public record ErrorResponse(Instant timestamp, int status, String error, String message, String path) {
        public ErrorResponse(HttpStatus status, String message, String path) {
            this(Instant.now(), status.value(), status.getReasonPhrase(), message, path);
        }
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErrorResponse(status, message, request.getRequestURI()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> invalidFields(MethodArgumentNotValidException ex, HttpServletRequest request) {
        var field = ex.getBindingResult().getFieldError();
        String message = field == null ? "Invalid input." : field.getField() + " " + field.getDefaultMessage();
        return error(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorResponse> invalidFormat(HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "Invalid request format or field type.", request);
    }

    @ExceptionHandler({DishOutOfStockException.class, EmptyOrderException.class})
    ResponseEntity<ErrorResponse> invalidOrder(RuntimeException ex, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler({IncorrectPasswordException.class, UsernameNotFoundException.class})
    ResponseEntity<ErrorResponse> loginFailed(HttpServletRequest request) {
        return error(HttpStatus.UNAUTHORIZED, "Invalid username or password.", request);
    }

    @ExceptionHandler({DishNotFoundException.class, RestaurantNotFoundException.class, UserNotFoundException.class})
    ResponseEntity<ErrorResponse> notFound(HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, "Requested resource was not found.", request);
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErrorResponse> statusError(ResponseStatusException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return error(status, ex.getReason() == null ? status.getReasonPhrase() : ex.getReason(), request);
    }

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    ResponseEntity<ErrorResponse> duplicateUsername(HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "Username already exists.", request);
    }
}
