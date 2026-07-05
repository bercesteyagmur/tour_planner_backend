package at.fhtw.tour_app.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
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

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleUserNotFound(UserNotFoundException exception) {
        logger.warn("User was not found: {}", exception.getMessage());
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(UsernameAlreadyTakenException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleUsernameAlreadyTaken(UsernameAlreadyTakenException exception) {
        logger.warn("Registration failed: {}", exception.getMessage());
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> handleInvalidCredentials(InvalidCredentialsException exception) {
        logger.warn("Login failed: {}", exception.getMessage());
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(InvalidTourLogPhotoException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleInvalidTourLogPhoto(InvalidTourLogPhotoException exception) {
        logger.warn("Tour log photo was rejected: {}", exception.getMessage());
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> handleDatabaseError(DataAccessException exception) {
        logger.error("Database operation failed", exception);
        return Map.of("message", "A database error occurred");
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

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<Map<String, String>> handleMediaTypeNotAcceptable(
            HttpMediaTypeNotAcceptableException exception
    ) {
        logger.warn("Requested response media type is not supported: {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("message", "Requested response format is not supported"));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> handleUnexpectedError(Exception exception) {
        logger.error("Unexpected application error", exception);
        return Map.of("message", "An unexpected error occurred");
    }
}
