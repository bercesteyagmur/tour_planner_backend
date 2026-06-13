package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.dto.RouteInfoDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;
import at.fhtw.tour_app.dto.TourRequestDTO;
import at.fhtw.tour_app.exception.TourNotFoundException;
import at.fhtw.tour_app.repository.TourRepository;
import at.fhtw.tour_app.service.OpenRouteServiceAgent;
import at.fhtw.tour_app.service.TourService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

// This class contains the business logic for tours
// @Service tells Spring to create an object (bean) of this class
@Service
public class TourServiceImpl implements TourService {

    private static final Logger logger = LoggerFactory.getLogger(TourServiceImpl.class);

    // Repository is used to read and write tour data in the database
    private final TourRepository repository;
    private final OpenRouteServiceAgent openRouteServiceAgent;

    // Constructor Injection
    public TourServiceImpl(TourRepository repository, OpenRouteServiceAgent openRouteServiceAgent) {
        this.repository = repository;
        this.openRouteServiceAgent = openRouteServiceAgent;
    }

    // Load all tours from the database
    @Override
    public List<TourResponseDTO> getAllTours() {
        logger.info("Fetching all tours from the database");

        // First, load all TourEntity objects from the database
        List<TourEntity> entities = repository.findAll();

        // Create a new list that will contain the mapped DTOs
        List<TourResponseDTO> responses = new ArrayList<>();

        // Convert each entity into a response DTO
        for (TourEntity entity : entities) {
            TourResponseDTO dto = mapToResponseDTO(entity);

            // Add the mapped DTO to the result list
            responses.add(dto);
        }

        logger.info("Found {} tour(s) in the database", responses.size());

        // Return the DTO list to the controller
        return responses;
    }

    // Creates a new tour from the request DTO,
    // saves it to the database,
    // and returns a response DTO.
    @Override
    public TourResponseDTO createTour(TourRequestDTO request) {
        logger.info("Creating new tour with name: {}", request.getName());

        // Convert the incoming request DTO into a JPA(database) entity
        TourEntity entity = mapToEntity(request);
        RouteInfoDTO routeInfo = calculateRouteInfo(request);

        entity.setDistance(routeInfo.getDistance());
        entity.setEstimatedTime(routeInfo.getEstimatedTime());
        entity.setRouteInformation(routeInfo.getRouteInformation());

        // Save the entity into PostgreSQL
        TourEntity savedEntity = repository.save(entity);

        logger.info("Tour was created successfully with id: {}", savedEntity.getId());

        // Convert the saved entity back into a response DTO
        return mapToResponseDTO(savedEntity);
    }

    // Loads one tour from the database by ID
    @Override
    public TourResponseDTO getTourById(Long id) {
        logger.info("Looking for tour with id: {}", id);

        TourEntity entity = findTourOrThrow(id);

        logger.info("Tour with id {} was found", id);

        return mapToResponseDTO(entity);
    }

    // Updates an existing tour and saves the changed entity
    @Override
    public TourResponseDTO updateTour(Long id, TourRequestDTO request) {
        logger.info("Updating tour with id: {}", id);

        TourEntity existingTour = findTourOrThrow(id);

        existingTour.setName(request.getName());
        existingTour.setDescription(request.getDescription());
        existingTour.setFromLocation(request.getFromLocation());
        existingTour.setToLocation(request.getToLocation());
        existingTour.setTransportType(request.getTransportType());
        existingTour.setFromLongitude(request.getFromLongitude());
        existingTour.setFromLatitude(request.getFromLatitude());
        existingTour.setToLongitude(request.getToLongitude());
        existingTour.setToLatitude(request.getToLatitude());
        existingTour.setFromFeatureJson(request.getFromFeatureJson());
        existingTour.setToFeatureJson(request.getToFeatureJson());

        RouteInfoDTO routeInfo = calculateRouteInfo(request);
        existingTour.setDistance(routeInfo.getDistance());
        existingTour.setEstimatedTime(routeInfo.getEstimatedTime());
        existingTour.setRouteInformation(routeInfo.getRouteInformation());

        TourEntity savedTour = repository.save(existingTour);

        logger.info("Tour with id {} was updated successfully", id);

        return mapToResponseDTO(savedTour);
    }

    // Deletes an existing tour from the database
    @Override
    public void deleteTour(Long id) {
        logger.info("Deleting tour with id: {}", id);

        TourEntity existingTour = findTourOrThrow(id);
        repository.delete(existingTour);

        logger.info("Tour with id {} was deleted successfully", id);
    }

    // Helper method: loads a tour or fails with a clear message
    private TourEntity findTourOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TourNotFoundException(id));
    }

    private RouteInfoDTO calculateRouteInfo(TourRequestDTO request) {
        return openRouteServiceAgent.calculateRoute(
                request.getFromLongitude(),
                request.getFromLatitude(),
                request.getToLongitude(),
                request.getToLatitude(),
                request.getTransportType()
        );
    }

    // Helper method: converts data received from the frontend into a database entity
    private TourEntity mapToEntity(TourRequestDTO request) {
        return TourEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .fromLocation(request.getFromLocation())
                .toLocation(request.getToLocation())
                .transportType(request.getTransportType())
                .fromLongitude(request.getFromLongitude())
                .fromLatitude(request.getFromLatitude())
                .toLongitude(request.getToLongitude())
                .toLatitude(request.getToLatitude())
                .fromFeatureJson(request.getFromFeatureJson())
                .toFeatureJson(request.getToFeatureJson())
                .build();
    }

    // Helper method: converts a database entity into data sent back to the frontend
    private TourResponseDTO mapToResponseDTO(TourEntity entity) {
        return TourResponseDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .fromLocation(entity.getFromLocation())
                .toLocation(entity.getToLocation())
                .transportType(entity.getTransportType())
                .fromLongitude(entity.getFromLongitude())
                .fromLatitude(entity.getFromLatitude())
                .toLongitude(entity.getToLongitude())
                .toLatitude(entity.getToLatitude())
                .fromFeatureJson(entity.getFromFeatureJson())
                .toFeatureJson(entity.getToFeatureJson())
                .distance(entity.getDistance())
                .estimatedTime(entity.getEstimatedTime())
                .routeInformation(entity.getRouteInformation())
                .build();
    }
}
