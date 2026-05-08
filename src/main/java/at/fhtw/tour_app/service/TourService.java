package at.fhtw.tour_app.service;

// Imports the TourEntity class used as the data type
import at.fhtw.tour_app.domain.entities.TourEntity;

// Imports Java List collection
// Used when returning multiple TourEntity objects
import java.util.List;

public interface TourService {

    // Returns a list of all tours
    List<TourEntity> getAllTours();

    // Creates and saves a new tour
    // Returns the saved TourEntity object
    TourEntity createTour(TourEntity tour);
}
