package at.fhtw.tour_app.exception;

public class TourNotFoundException extends RuntimeException {

    public TourNotFoundException(Long id) {
        super("Tour with id " + id + " was not found");
    }
}
