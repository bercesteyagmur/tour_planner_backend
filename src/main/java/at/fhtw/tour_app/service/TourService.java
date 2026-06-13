package at.fhtw.tour_app.service;

import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.dto.TourRequestDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;

import java.util.List;

public interface TourService {

    // Returns only the tours that belong to the given user
    List<TourResponseDTO> getAllTours(UserEntity user);

    // Creates and saves a new tour for the given user
    TourResponseDTO createTour(TourRequestDTO request, UserEntity user);

    // Returns one tour by ID - only if it belongs to the given user
    TourResponseDTO getTourById(Long id, UserEntity user);

    // Updates an existing tour - only if it belongs to the given user
    TourResponseDTO updateTour(Long id, TourRequestDTO request, UserEntity user);

    // Deletes an existing tour - only if it belongs to the given user
    void deleteTour(Long id, UserEntity user);

    // Search tours by keyword across tour fields and tour log comments
    List<TourResponseDTO> searchTours(String query, UserEntity user);
}
