package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.domain.entities.UserEntity;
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

    // Load only the tours that belong to the logged-in user
    @Override
    public List<TourResponseDTO> getAllTours(UserEntity user) {
        logger.info("Fetching all tours for user: {}", user.getUsername());

        List<TourEntity> entities = repository.findByUser(user);

        List<TourResponseDTO> responses = new ArrayList<>();
        for (TourEntity entity : entities) {
            responses.add(mapToResponseDTO(entity));
        }

        logger.info("Found {} tour(s) for user: {}", responses.size(), user.getUsername());

        return responses;
    }

    // Creates a new tour from the request DTO,
    // saves it to the database,
    // and returns a response DTO.
    @Override
    public TourResponseDTO createTour(TourRequestDTO request, UserEntity user) {
        logger.info("Creating new tour with name: {}", request.getName());

        // Convert the incoming request DTO into a JPA (database) entity
        TourEntity entity = mapToEntity(request);

        // Link the tour to the logged-in user
        entity.setUser(user);

        RouteInfoDTO routeInfo = calculateRouteInfo(request);
        entity.setDistance(routeInfo.getDistance());
        entity.setEstimatedTime(routeInfo.getEstimatedTime());
        entity.setRouteInformation(routeInfo.getRouteInformation());

        // Save the entity into PostgreSQL
        TourEntity savedEntity = repository.save(entity);

        logger.info("Tour was created successfully with id: {}", savedEntity.getId());

        return mapToResponseDTO(savedEntity);
    }

    // Loads one tour from the database by ID
    // Only returns the tour if it belongs to the logged-in user
    @Override
    public TourResponseDTO getTourById(Long id, UserEntity user) {
        logger.info("Looking for tour with id: {}", id);

        TourEntity entity = findTourOrThrow(id, user);

        logger.info("Tour with id {} was found", id);

        return mapToResponseDTO(entity);
    }

    // Updates an existing tour and saves the changed entity
    // Only updates the tour if it belongs to the logged-in user
    @Override
    public TourResponseDTO updateTour(Long id, TourRequestDTO request, UserEntity user) {
        logger.info("Updating tour with id: {}", id);

        TourEntity existingTour = findTourOrThrow(id, user);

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
    // Only deletes the tour if it belongs to the logged-in user
    @Override
    public void deleteTour(Long id, UserEntity user) {
        logger.info("Deleting tour with id: {}", id);

        TourEntity existingTour = findTourOrThrow(id, user);
        repository.delete(existingTour);

        logger.info("Tour with id {} was deleted successfully", id);
    }

    // Search tours by keyword - delegates to the repository query
    @Override
    public List<TourResponseDTO> searchTours(String query, UserEntity user) {
        logger.info("Searching tours for user: {} with query: {}", user.getUsername(), query);

        List<TourEntity> results = repository.search(query, user);

        List<TourResponseDTO> responses = new ArrayList<>();
        for (TourEntity entity : results) {
            responses.add(mapToResponseDTO(entity));
        }

        logger.info("Search found {} tour(s) for query: {}", responses.size(), query);

        return responses;
    }

    // Helper method: loads a tour only if it belongs to the given user
    // If the tour does not exist or belongs to another user, throws TourNotFoundException
    private TourEntity findTourOrThrow(Long id, UserEntity user) {
        return repository.findByIdAndUser(id, user)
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
