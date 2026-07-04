package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.domain.entities.TourLogEntity;
import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.domain.enums.TransportType;
import at.fhtw.tour_app.dto.TourExportDTO;
import at.fhtw.tour_app.dto.TourLogExportDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;
import at.fhtw.tour_app.exception.TourNotFoundException;
import at.fhtw.tour_app.mapper.TourImportExportMapper;
import at.fhtw.tour_app.repository.TourLogRepository;
import at.fhtw.tour_app.repository.TourRepository;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TourImportExportServiceImplTest {

    @Mock
    private TourRepository tourRepository;

    @Mock
    private TourLogRepository tourLogRepository;

    private TourImportExportServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TourImportExportServiceImpl(tourRepository, tourLogRepository, new TourImportExportMapper());
    }

    // Checks that exporting all tours includes only the user's tours with logs.
    @Test
    void exportTours_exportsOnlyToursReturnedForUserWithLogs() {
        UserEntity user = user();
        TourEntity tour = tour(11L, user);
        TourLogEntity log = log(1L, tour);

        when(tourRepository.findByUser(user)).thenReturn(List.of(tour));
        when(tourLogRepository.findByTourId(11L)).thenReturn(List.of(log));

        List<TourExportDTO> result = service.exportTours(user);

        assertEquals(1, result.size());
        assertEquals("Danube Tour", result.getFirst().getName());
        assertEquals(1, result.getFirst().getLogs().size());
        assertEquals("Great route", result.getFirst().getLogs().getFirst().getComment());
    }

    // Checks that a user cannot export a tour they do not own.
    @Test
    void exportTour_whenTourIsNotOwnedByUser_throwsTourNotFoundException() {
        UserEntity user = user();
        when(tourRepository.findByIdAndUser(404L, user)).thenReturn(Optional.empty());

        assertThrows(TourNotFoundException.class, () -> service.exportTour(404L, user));
    }

    // Checks that imported tours and logs are saved for the current user.
    @Test
    void importTours_savesTourAndLogsForUser() {
        UserEntity user = user();
        TourExportDTO export = TourExportDTO.builder()
                .name("Imported Tour")
                .description("Imported description")
                .fromLocation("A")
                .toLocation("B")
                .transportType(TransportType.BIKE)
                .distance(12.0)
                .estimatedTime(40)
                .routeInformation("encoded")
                .logs(List.of(TourLogExportDTO.builder()
                        .date("2026-07-04T10:00:00")
                        .comment("Imported log")
                        .difficulty(2)
                        .rating(5)
                        .totalDistance(12.0)
                        .totalTime(40)
                        .build()))
                .build();

        when(tourRepository.save(any(TourEntity.class))).thenAnswer(invocation -> {
            TourEntity entity = invocation.getArgument(0);
            entity.setId(22L);
            return entity;
        });
        when(tourLogRepository.save(any(TourLogEntity.class))).thenAnswer(invocation -> {
            TourLogEntity entity = invocation.getArgument(0);
            entity.setId(33L);
            return entity;
        });
        when(tourLogRepository.findByTourId(22L)).thenReturn(List.of(log(33L, TourEntity.builder().id(22L).build())));

        List<TourResponseDTO> result = service.importTours(List.of(export), user);

        assertEquals(1, result.size());
        assertEquals("Imported Tour", result.getFirst().getName());
        assertEquals("Not Popular", result.getFirst().getPopularity());
        verify(tourRepository).save(any(TourEntity.class));
        verify(tourLogRepository).save(any(TourLogEntity.class));
    }

    // Checks that single-tour export keeps route information and log data.
    @Test
    void exportTour_includesRouteInformationAndComputedLogData() {
        UserEntity user = user();
        TourEntity tour = tour(11L, user);
        TourLogEntity log = log(1L, tour);

        when(tourRepository.findByIdAndUser(11L, user)).thenReturn(Optional.of(tour));
        when(tourLogRepository.findByTourId(11L)).thenReturn(List.of(log));

        TourExportDTO result = service.exportTour(11L, user);

        assertEquals("encoded-route", result.getRouteInformation());
        assertEquals(TransportType.CAR, result.getTransportType());
        assertEquals(1, result.getLogs().size());
    }

    // Checks that exported tours with logs can be written as XML.
    @Test
    void exportTour_withLogs_canBeSerializedAsXml() throws Exception {
        UserEntity user = user();
        TourEntity tour = tour(11L, user);
        TourLogEntity log = log(1L, tour);

        when(tourRepository.findByIdAndUser(11L, user)).thenReturn(Optional.of(tour));
        when(tourLogRepository.findByTourId(11L)).thenReturn(List.of(log));

        TourExportDTO result = service.exportTour(11L, user);
        String xml = new XmlMapper().writeValueAsString(result);

        assertTrue(xml.contains("<tour>"));
        assertTrue(xml.contains("<logs>"));
        assertTrue(xml.contains("<date>2026-07-04T10:00:00</date>"));
    }

    private TourEntity tour(Long id, UserEntity user) {
        return TourEntity.builder()
                .id(id)
                .name("Danube Tour")
                .description("Description")
                .fromLocation("Vienna")
                .toLocation("Krems")
                .transportType(TransportType.CAR)
                .distance(80.0)
                .estimatedTime(60)
                .routeInformation("encoded-route")
                .user(user)
                .build();
    }

    private TourLogEntity log(Long id, TourEntity tour) {
        return TourLogEntity.builder()
                .id(id)
                .tour(tour)
                .date(LocalDateTime.of(2026, 7, 4, 10, 0))
                .comment("Great route")
                .difficulty(2)
                .rating(5)
                .totalDistance(80.0)
                .totalTime(60)
                .build();
    }

    private UserEntity user() {
        return UserEntity.builder().id(1L).username("bera").password("password").build();
    }
}
