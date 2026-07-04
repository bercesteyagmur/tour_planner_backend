package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.domain.entities.TourLogEntity;
import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.domain.enums.TransportType;
import at.fhtw.tour_app.dto.RouteInfoDTO;
import at.fhtw.tour_app.dto.TourRequestDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;
import at.fhtw.tour_app.exception.TourNotFoundException;
import at.fhtw.tour_app.repository.TourRepository;
import at.fhtw.tour_app.service.OpenRouteServiceAgent;
import at.fhtw.tour_app.service.TourLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TourServiceImplTest {

    @Mock
    private TourRepository tourRepository;

    @Mock
    private TourLogService tourLogService;

    @Mock
    private OpenRouteServiceAgent openRouteServiceAgent;

    private TourServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TourServiceImpl(tourRepository, tourLogService, openRouteServiceAgent);
    }

    // Checks that three tour logs make a tour popular.
    @Test
    void calculatePopularity_withThreeLogs_returnsPopular() {
        assertEquals("Popular", service.calculatePopularity(List.of(new TourLogEntity(), new TourLogEntity(), new TourLogEntity())));
    }

    // Checks that easy tour logs are classified as child friendly.
    @Test
    void calculateChildFriendliness_withEasyAverage_returnsChildFriendly() {
        TourLogEntity easy = log(2, 5.0, 60);
        TourLogEntity medium = log(4, 17.0, 180);

        assertEquals("Child Friendly", service.calculateChildFriendliness(List.of(easy, medium)));
    }

    // Checks that a difficult tour is not classified as child friendly.
    @Test
    void calculateChildFriendliness_withHardTour_returnsNotChildFriendly() {
        assertEquals("Not Child Friendly", service.calculateChildFriendliness(List.of(log(5, 20.0, 180))));
    }

    // Checks that creating a tour stores route data and the owning user.
    @Test
    void createTour_setsUserCalculatesRouteAndSavesTour() {
        UserEntity user = user(10L, "zeynep");
        TourRequestDTO request = tourRequest("Vienna Walk", "Schwedenplatz", "Stephansplatz", TransportType.WALKING);
        RouteInfoDTO routeInfo = RouteInfoDTO.builder()
                .distance(1.4)
                .estimatedTime(18)
                .routeInformation("encoded-route")
                .build();

        when(openRouteServiceAgent.calculateRoute(16.37, 48.21, 16.38, 48.20, TransportType.WALKING)).thenReturn(routeInfo);
        when(tourRepository.save(any(TourEntity.class))).thenAnswer(invocation -> {
            TourEntity entity = invocation.getArgument(0);
            entity.setId(99L);
            return entity;
        });
        when(tourLogService.getLogEntitiesForTour(99L)).thenReturn(List.of());

        TourResponseDTO response = service.createTour(request, user);

        assertEquals(99L, response.getId());
        assertEquals("Vienna Walk", response.getName());
        assertEquals(1.4, response.getDistance());
        assertEquals(18, response.getEstimatedTime());
        assertEquals("encoded-route", response.getRouteInformation());
        verify(tourRepository).save(any(TourEntity.class));
    }

    // Checks that only tours for the current user are loaded and enriched.
    @Test
    void getAllTours_returnsOnlyToursFromRepositoryAndComputesAttributes() {
        UserEntity user = user(1L, "bera");
        TourEntity tour = tour(7L, user);

        when(tourRepository.findByUser(user)).thenReturn(List.of(tour));
        when(tourLogService.getLogEntitiesForTour(7L)).thenReturn(List.of(log(2, 4.0, 40), log(2, 5.0, 50), log(3, 6.0, 60)));

        List<TourResponseDTO> result = service.getAllTours(user);

        assertEquals(1, result.size());
        assertEquals("Popular", result.getFirst().getPopularity());
        assertEquals("Child Friendly", result.getFirst().getChildFriendliness());
        verify(tourRepository).findByUser(user);
    }

    // Checks that updating a tour changes fields and recalculates the route.
    @Test
    void updateTour_updatesFieldsAndRecalculatesRoute() {
        UserEntity user = user(1L, "bera");
        TourEntity existing = tour(5L, user);
        TourRequestDTO request = tourRequest("Updated Tour", "Prater", "Karlsplatz", TransportType.BIKE);

        when(tourRepository.findByIdAndUser(5L, user)).thenReturn(Optional.of(existing));
        when(openRouteServiceAgent.calculateRoute(16.37, 48.21, 16.38, 48.20, TransportType.BIKE))
                .thenReturn(RouteInfoDTO.builder().distance(8.0).estimatedTime(30).routeInformation("new-route").build());
        when(tourRepository.save(existing)).thenReturn(existing);
        when(tourLogService.getLogEntitiesForTour(5L)).thenReturn(List.of());

        TourResponseDTO response = service.updateTour(5L, request, user);

        assertEquals("Updated Tour", response.getName());
        assertEquals("Prater", response.getFromLocation());
        assertEquals(8.0, response.getDistance());
        assertEquals("new-route", response.getRouteInformation());
    }

    // Checks that users cannot access tours that do not belong to them.
    @Test
    void getTourById_whenTourDoesNotBelongToUser_throwsTourNotFoundException() {
        UserEntity user = user(2L, "other");
        when(tourRepository.findByIdAndUser(123L, user)).thenReturn(Optional.empty());

        assertThrows(TourNotFoundException.class, () -> service.getTourById(123L, user));
    }

    private TourRequestDTO tourRequest(String name, String from, String to, TransportType transportType) {
        return TourRequestDTO.builder()
                .name(name)
                .description("description")
                .fromLocation(from)
                .toLocation(to)
                .transportType(transportType)
                .fromLongitude(16.37)
                .fromLatitude(48.21)
                .toLongitude(16.38)
                .toLatitude(48.20)
                .fromFeatureJson("{from}")
                .toFeatureJson("{to}")
                .build();
    }

    private TourEntity tour(Long id, UserEntity user) {
        return TourEntity.builder()
                .id(id)
                .name("Tour " + id)
                .description("description")
                .fromLocation("From")
                .toLocation("To")
                .transportType(TransportType.CAR)
                .distance(12.5)
                .estimatedTime(25)
                .routeInformation("route")
                .user(user)
                .build();
    }

    private TourLogEntity log(Integer difficulty, Double distance, Integer time) {
        return TourLogEntity.builder()
                .difficulty(difficulty)
                .totalDistance(distance)
                .totalTime(time)
                .build();
    }

    private UserEntity user(Long id, String username) {
        return UserEntity.builder().id(id).username(username).password("password").build();
    }
}
