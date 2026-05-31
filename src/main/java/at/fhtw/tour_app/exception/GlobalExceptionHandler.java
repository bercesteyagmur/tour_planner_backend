package at.fhtw.tour_app.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TourNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleTourNotFound(TourNotFoundException exception) {
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(TourLogNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleTourLogNotFound(TourLogNotFoundException exception) {
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(OpenRouteServiceException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public Map<String, String> handleOpenRouteServiceError(OpenRouteServiceException exception) {
        return Map.of("message", exception.getMessage());
    }
}
