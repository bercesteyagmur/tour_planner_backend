package at.fhtw.tour_app.exception;

public class TourLogNotFoundException extends RuntimeException {

    public TourLogNotFoundException(Long tourId, Long logId) {
        super("Tour log with id " + logId + " for tour with id " + tourId + " was not found");
    }
}
