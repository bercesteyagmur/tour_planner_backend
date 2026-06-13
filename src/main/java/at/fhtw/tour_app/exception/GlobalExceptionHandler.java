package at.fhtw.tour_app.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(TourNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleTourNotFound(TourNotFoundException exception) {
        logger.warn("Tour was not found: {}", exception.getMessage());
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(TourLogNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleTourLogNotFound(TourLogNotFoundException exception) {
        logger.warn("Tour log was not found: {}", exception.getMessage());
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(OpenRouteServiceException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public Map<String, String> handleOpenRouteServiceError(OpenRouteServiceException exception) {
        logger.error("OpenRouteService request failed: {}", exception.getMessage());
        return Map.of("message", exception.getMessage());
    }

    // Triggered when @Valid fails on a @RequestBody
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidationErrors(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return errors;
    }
}
