package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.dto.TourResponseDTO;
import at.fhtw.tour_app.dto.TourRequestDTO;
import at.fhtw.tour_app.repository.TourRepository;
import at.fhtw.tour_app.service.TourService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;

// This class contains the business logic for tours
// @Service tells Spring to create an object (bean) of this class
@Service
public class TourServiceImpl implements TourService {

    // Repository is used to read and write tour data in the database
    private final TourRepository repository;

    // Constructor Injection
    public TourServiceImpl(TourRepository repository) {
        this.repository = repository;
    }

    // Load all tours from the database
    @Override
    public List<TourResponseDTO> getAllTours() {
        // First, load all TourEntity objects from the database
        List<TourEntity> entities = repository.findAll();

        // Create a new list that will contain the mapped DTOs
        List<TourResponseDTO> responses = new ArrayList<>();

        // Convert each entity into a response DTO
        for (TourEntity entity : entities) {

            TourResponseDTO dto = TourResponseDTO.builder()
                    .id(entity.getId())
                    .name(entity.getName())
                    .description(entity.getDescription())
                    .fromLocation(entity.getFromLocation())
                    .toLocation(entity.getToLocation())
                    .transportType(entity.getTransportType())
                    .distance(entity.getDistance())
                    .estimatedTime(entity.getEstimatedTime())
                    .routeInformation(entity.getRouteInformation())
                    .build();

            // Add the mapped DTO to the result list
            responses.add(dto);
        }

        // Return the DTO list to the controller
        return responses;
    }

    // Creates a new tour from the request DTO,
    // saves it to the database,
    // and returns a response DTO.
    @Override
    public TourResponseDTO createTour(TourRequestDTO request) {
        // Convert the incoming request DTO into a JPA(database) entity
        TourEntity entity = TourEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .fromLocation(request.getFromLocation())
                .toLocation(request.getToLocation())
                .transportType(request.getTransportType())

                // These values will later come from OpenRouteService API
                .distance(0.0)
                .estimatedTime(0)
                .routeInformation("")
                .build();

        // Save the entity into PostgreSQL
        TourEntity savedEntity = repository.save(entity);

        // Convert the saved entity back into a response DTO
        return TourResponseDTO.builder()
                .id(savedEntity.getId())
                .name(savedEntity.getName())
                .description(savedEntity.getDescription())
                .fromLocation(savedEntity.getFromLocation())
                .toLocation(savedEntity.getToLocation())
                .transportType(savedEntity.getTransportType())
                .distance(savedEntity.getDistance())
                .estimatedTime(savedEntity.getEstimatedTime())
                .routeInformation(savedEntity.getRouteInformation())
                .build();


    }

}
