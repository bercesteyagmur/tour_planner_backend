package at.fhtw.tour_app.service;

import at.fhtw.tour_app.domain.entities.TourLogEntity;
import at.fhtw.tour_app.repository.TourLogRepository;
import at.fhtw.tour_app.repository.TourRepository;
import at.fhtw.tour_app.service.impl.TourServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Tests for the popularity and child-friendliness calculations
class TourServiceImplTest {

    private TourServiceImpl service;

    // Before each test, create a new service with mocked dependencies
    @BeforeEach
    void setUp() {
        TourRepository tourRepository = Mockito.mock(TourRepository.class);
        TourLogRepository tourLogRepository = Mockito.mock(TourLogRepository.class);
        OpenRouteServiceAgent openRouteServiceAgent = Mockito.mock(OpenRouteServiceAgent.class);
        service = new TourServiceImpl(tourRepository, tourLogRepository, openRouteServiceAgent);
    }

    // --- Popularity tests ---

    @Test
    void popularity_noLogs_returnsZero() {
        // A tour with no logs has popularity 0
        int result = service.calculatePopularity(List.of());
        assertEquals(0, result);
    }

    @Test
    void popularity_threeLogs_returnsThree() {
        // A tour with 3 logs has popularity 3
        List<TourLogEntity> logs = List.of(
                new TourLogEntity(),
                new TourLogEntity(),
                new TourLogEntity()
        );
        int result = service.calculatePopularity(logs);
        assertEquals(3, result);
    }

    @Test
    void popularity_sevenLogs_returnsSeven() {
        // A tour with 7 logs has popularity 7
        List<TourLogEntity> logs = List.of(
                new TourLogEntity(), new TourLogEntity(), new TourLogEntity(),
                new TourLogEntity(), new TourLogEntity(), new TourLogEntity(),
                new TourLogEntity()
        );
        int result = service.calculatePopularity(logs);
        assertEquals(7, result);
    }

    // --- Child-friendliness tests ---

    @Test
    void childFriendliness_noLogs_returnsFive() {
        // No logs = unknown tour = give maximum score
        int result = service.calculateChildFriendliness(List.of());
        assertEquals(5, result);
    }

    @Test
    void childFriendliness_easyTour_returnsFive() {
        // Easy tour: low difficulty, short distance, short time -> score stays at 5
        TourLogEntity log = new TourLogEntity();
        log.setDifficulty(2);
        log.setTotalDistance(4.0);
        log.setTotalTime(45);

        int result = service.calculateChildFriendliness(List.of(log));
        assertEquals(5, result);
    }

    @Test
    void childFriendliness_hardTour_returnsTwo() {
        // Hard tour: high difficulty, long distance, long time -> score goes down by 3 -> 5-3=2
        TourLogEntity log = new TourLogEntity();
        log.setDifficulty(5);
        log.setTotalDistance(20.0);
        log.setTotalTime(180);

        int result = service.calculateChildFriendliness(List.of(log));
        assertEquals(2, result);
    }

    @Test
    void childFriendliness_hardTour_neverGoesBelowOne() {
        // Even with all bad conditions, score should never go below 1
        // But with only 3 penalties possible (difficulty, distance, time), minimum is 5-3=2
        // To test the floor we need a scenario that would give 0 — not possible with 3 conditions
        // Instead, we verify that a tour with all conditions bad gives at least 1
        TourLogEntity log = new TourLogEntity();
        log.setDifficulty(5);
        log.setTotalDistance(50.0);
        log.setTotalTime(300);

        int result = service.calculateChildFriendliness(List.of(log));
        // 5 - 1 (difficulty) - 1 (distance) - 1 (time) = 2, which is already >= 1
        assertEquals(2, result);
    }

    @Test
    void childFriendliness_mixedLogs_returnsCorrectScore() {
        // Two logs: one easy, one hard -> averages are moderate
        // avg difficulty = (2 + 4) / 2 = 3.0 -> not > 3 -> no penalty
        // avg distance = (4 + 20) / 2 = 12.0 -> > 10 -> -1
        // avg time = (45 + 180) / 2 = 112.5 -> not > 120 -> no penalty
        // score = 5 - 1 = 4
        TourLogEntity easy = new TourLogEntity();
        easy.setDifficulty(2);
        easy.setTotalDistance(4.0);
        easy.setTotalTime(45);

        TourLogEntity hard = new TourLogEntity();
        hard.setDifficulty(4);
        hard.setTotalDistance(20.0);
        hard.setTotalTime(180);

        int result = service.calculateChildFriendliness(List.of(easy, hard));
        assertEquals(4, result);
    }
}
