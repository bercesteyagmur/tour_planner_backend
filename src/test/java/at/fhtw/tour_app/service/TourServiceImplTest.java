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
    void popularity_noLogs_returnsNotPopular() {
        // 0 logs -> Not Popular
        String result = service.calculatePopularity(List.of());
        assertEquals("Not Popular", result);
    }

    @Test
    void popularity_twoLogs_returnsNotPopular() {
        // 2 logs -> Not Popular (threshold is 3)
        List<TourLogEntity> logs = List.of(new TourLogEntity(), new TourLogEntity());
        String result = service.calculatePopularity(logs);
        assertEquals("Not Popular", result);
    }

    @Test
    void popularity_threeLogs_returnsPopular() {
        // 3 logs -> Popular
        List<TourLogEntity> logs = List.of(
                new TourLogEntity(), new TourLogEntity(), new TourLogEntity()
        );
        String result = service.calculatePopularity(logs);
        assertEquals("Popular", result);
    }

    @Test
    void popularity_fiveLogs_returnsPopular() {
        // 5 logs -> Popular
        List<TourLogEntity> logs = List.of(
                new TourLogEntity(), new TourLogEntity(), new TourLogEntity(),
                new TourLogEntity(), new TourLogEntity()
        );
        String result = service.calculatePopularity(logs);
        assertEquals("Popular", result);
    }

    // --- Child-friendliness tests ---

    @Test
    void childFriendliness_noLogs_returnsChildFriendly() {
        // No logs = unknown tour = assume child friendly
        String result = service.calculateChildFriendliness(List.of());
        assertEquals("Child Friendly", result);
    }

    @Test
    void childFriendliness_easyTour_returnsChildFriendly() {
        // Easy tour: difficulty=2, distance=5km, time=60min -> all conditions met
        TourLogEntity log = new TourLogEntity();
        log.setDifficulty(2);
        log.setTotalDistance(5.0);
        log.setTotalTime(60);

        String result = service.calculateChildFriendliness(List.of(log));
        assertEquals("Child Friendly", result);
    }

    @Test
    void childFriendliness_hardTour_returnsNotChildFriendly() {
        // Hard tour: difficulty=5, distance=20km, time=180min -> no condition met
        TourLogEntity log = new TourLogEntity();
        log.setDifficulty(5);
        log.setTotalDistance(20.0);
        log.setTotalTime(180);

        String result = service.calculateChildFriendliness(List.of(log));
        assertEquals("Not Child Friendly", result);
    }

    @Test
    void childFriendliness_highDifficultyOnly_returnsNotChildFriendly() {
        // Only difficulty is too high -> not child friendly
        TourLogEntity log = new TourLogEntity();
        log.setDifficulty(5);
        log.setTotalDistance(5.0);
        log.setTotalTime(60);

        String result = service.calculateChildFriendliness(List.of(log));
        assertEquals("Not Child Friendly", result);
    }

    @Test
    void childFriendliness_mixedLogs_returnsCorrectLabel() {
        // Two logs: avg difficulty = (2+4)/2 = 3.0 <= 3 ok
        //           avg distance = (5+17)/2 = 11.0 <= 11 ok
        //           avg time = (60+180)/2 = 120 <= 120 ok
        // -> all conditions met -> Child Friendly
        TourLogEntity easy = new TourLogEntity();
        easy.setDifficulty(2);
        easy.setTotalDistance(5.0);
        easy.setTotalTime(60);

        TourLogEntity hard = new TourLogEntity();
        hard.setDifficulty(4);
        hard.setTotalDistance(17.0);
        hard.setTotalTime(180);

        String result = service.calculateChildFriendliness(List.of(easy, hard));
        assertEquals("Child Friendly", result);
    }
}
