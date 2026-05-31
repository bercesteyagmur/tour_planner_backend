package at.fhtw.tour_app.service;

// Imports Java List collection
// Used when returning multiple TourEntity objects
import java.util.List;

import at.fhtw.tour_app.dto.TourRequestDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;

public interface TourService {

    // Returns a list of all tours
    List<TourResponseDTO> getAllTours();

    // Creates and saves a new tour
    // Returns the saved TourEntity object
    TourResponseDTO createTour(TourRequestDTO request);

    // Returns one tour by its ID
    TourResponseDTO getTourById(Long id);

    // Updates an existing tour
    TourResponseDTO updateTour(Long id, TourRequestDTO request);

    // Deletes an existing tour
    void deleteTour(Long id);
}
