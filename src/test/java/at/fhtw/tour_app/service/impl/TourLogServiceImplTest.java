package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.domain.entities.TourLogEntity;
import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.dto.TourLogRequestDTO;
import at.fhtw.tour_app.dto.TourLogResponseDTO;
import at.fhtw.tour_app.exception.InvalidTourLogPhotoException;
import at.fhtw.tour_app.exception.TourLogNotFoundException;
import at.fhtw.tour_app.repository.TourLogRepository;
import at.fhtw.tour_app.repository.TourRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TourLogServiceImplTest {

    private static final String VALID_PHOTO = "data:image/png;base64,dGVzdA==";

    @Mock
    private TourLogRepository tourLogRepository;

    @Mock
    private TourRepository tourRepository;

    private TourLogServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TourLogServiceImpl(tourLogRepository, tourRepository);
    }

    // Checks that logs are loaded only after verifying tour ownership.
    @Test
    void getLogsForTour_verifiesTourOwnershipAndMapsLogs() {
        UserEntity user = user();
        TourEntity tour = tour(10L, user);
        TourLogEntity log = log(77L, tour, "nice");

        when(tourRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(tour));
        when(tourLogRepository.findByTourId(10L)).thenReturn(List.of(log));

        List<TourLogResponseDTO> result = service.getLogsForTour(10L, user);

        assertEquals(1, result.size());
        assertEquals(77L, result.getFirst().getId());
        assertEquals(10L, result.getFirst().getTourId());
        assertEquals("nice", result.getFirst().getComment());
        verify(tourRepository).findByIdAndUser(10L, user);
    }

    // Checks that a new log is linked to the selected tour before saving.
    @Test
    void createLog_linksLogToTourAndSavesIt() {
        UserEntity user = user();
        TourEntity tour = tour(10L, user);
        TourLogRequestDTO request = request("created", 2, 5);

        when(tourRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(tour));
        when(tourLogRepository.save(any(TourLogEntity.class))).thenAnswer(invocation -> {
            TourLogEntity entity = invocation.getArgument(0);
            entity.setId(88L);
            return entity;
        });

        TourLogResponseDTO result = service.createLog(10L, request, user);

        assertEquals(88L, result.getId());
        assertEquals(10L, result.getTourId());
        assertEquals("created", result.getComment());
        assertEquals(VALID_PHOTO, result.getPhotoData());
    }

    // Checks that editing a log updates the stored log fields.
    @Test
    void updateLog_updatesExistingLogFields() {
        UserEntity user = user();
        TourEntity tour = tour(10L, user);
        TourLogEntity existing = log(55L, tour, "old");
        TourLogRequestDTO request = request("updated", 4, 3);

        when(tourRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(tour));
        when(tourLogRepository.findByIdAndTourId(55L, 10L)).thenReturn(Optional.of(existing));
        when(tourLogRepository.save(existing)).thenReturn(existing);

        TourLogResponseDTO result = service.updateLog(10L, 55L, request, user);

        assertEquals("updated", result.getComment());
        assertEquals(4, result.getDifficulty());
        assertEquals(3, result.getRating());
        assertEquals(VALID_PHOTO, result.getPhotoData());
    }

    // Checks that deleting a log removes the existing log entity.
    @Test
    void deleteLog_deletesExistingLog() {
        UserEntity user = user();
        TourEntity tour = tour(10L, user);
        TourLogEntity existing = log(55L, tour, "delete me");

        when(tourRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(tour));
        when(tourLogRepository.findByIdAndTourId(55L, 10L)).thenReturn(Optional.of(existing));

        service.deleteLog(10L, 55L, user);

        verify(tourLogRepository).delete(existing);
    }

    // Checks that missing logs return the correct not-found exception.
    @Test
    void getLogById_whenLogIsMissing_throwsTourLogNotFoundException() {
        UserEntity user = user();
        TourEntity tour = tour(10L, user);

        when(tourRepository.findByIdAndUser(10L, user)).thenReturn(Optional.of(tour));
        when(tourLogRepository.findByIdAndTourId(999L, 10L)).thenReturn(Optional.empty());

        assertThrows(TourLogNotFoundException.class, () -> service.getLogById(10L, 999L, user));
    }

    // Checks that invalid photo data is rejected before the log is saved.
    @Test
    void createLog_whenPhotoIsNotAnImageDataUrl_throwsInvalidTourLogPhotoException() {
        UserEntity user = user();
        TourLogRequestDTO request = request("bad photo", 2, 5);
        request.setPhotoData("not-an-image");

        assertThrows(InvalidTourLogPhotoException.class, () -> service.createLog(10L, request, user));
    }

    // Checks that malformed Base64 data is rejected.
    @Test
    void createLog_whenPhotoBase64IsInvalid_throwsInvalidTourLogPhotoException() {
        UserEntity user = user();
        TourLogRequestDTO request = request("bad base64", 2, 5);
        request.setPhotoData("data:image/png;base64,%%%");

        assertThrows(InvalidTourLogPhotoException.class, () -> service.createLog(10L, request, user));
    }

    private TourLogRequestDTO request(String comment, int difficulty, int rating) {
        return TourLogRequestDTO.builder()
                .date(LocalDateTime.of(2026, 7, 4, 12, 0))
                .comment(comment)
                .difficulty(difficulty)
                .rating(rating)
                .totalDistance(7.5)
                .totalTime(90)
                .photoData(VALID_PHOTO)
                .build();
    }

    private TourLogEntity log(Long id, TourEntity tour, String comment) {
        return TourLogEntity.builder()
                .id(id)
                .tour(tour)
                .date(LocalDateTime.of(2026, 7, 4, 12, 0))
                .comment(comment)
                .difficulty(2)
                .rating(5)
                .totalDistance(7.5)
                .totalTime(90)
                .photoData("data:image/png;base64,b2xk")
                .build();
    }

    private TourEntity tour(Long id, UserEntity user) {
        return TourEntity.builder().id(id).name("Tour").user(user).build();
    }

    private UserEntity user() {
        return UserEntity.builder().id(1L).username("bera").password("password").build();
    }
}
