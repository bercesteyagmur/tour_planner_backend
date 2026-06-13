package at.fhtw.tour_app.controller;

import at.fhtw.tour_app.dto.TourLogRequestDTO;
import at.fhtw.tour_app.dto.TourLogResponseDTO;
import at.fhtw.tour_app.service.TourLogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tours/{tourId}/logs")
public class TourLogController {

    private final TourLogService tourLogService;

    public TourLogController(TourLogService tourLogService) {
        this.tourLogService = tourLogService;
    }

    @GetMapping
    public List<TourLogResponseDTO> getLogsForTour(@PathVariable Long tourId) {
        return tourLogService.getLogsForTour(tourId);
    }

    @GetMapping("/{logId}")
    public TourLogResponseDTO getLogById(
            @PathVariable Long tourId,
            @PathVariable Long logId) {

        return tourLogService.getLogById(tourId, logId);
    }

    @PostMapping
    public TourLogResponseDTO createLog(
            @PathVariable Long tourId,
            @Valid @RequestBody TourLogRequestDTO request) {

        return tourLogService.createLog(tourId, request);
    }

    @PutMapping("/{logId}")
    public TourLogResponseDTO updateLog(
            @PathVariable Long tourId,
            @PathVariable Long logId,
            @Valid @RequestBody TourLogRequestDTO request) {

        return tourLogService.updateLog(tourId, logId, request);
    }

    @DeleteMapping("/{logId}")
    public void deleteLog(
            @PathVariable Long tourId,
            @PathVariable Long logId) {

        tourLogService.deleteLog(tourId, logId);
    }
}
