package at.fhtw.tour_app.controller;

import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.dto.TourLogRequestDTO;
import at.fhtw.tour_app.dto.TourLogResponseDTO;
import at.fhtw.tour_app.service.TourLogService;
import at.fhtw.tour_app.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tours/{tourId}/logs")
public class TourLogController {

    private final TourLogService tourLogService;
    private final UserService userService;

    public TourLogController(TourLogService tourLogService, UserService userService) {
        this.tourLogService = tourLogService;
        this.userService = userService;
    }

    @GetMapping
    public List<TourLogResponseDTO> getLogsForTour(@PathVariable Long tourId, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourLogService.getLogsForTour(tourId, user);
    }

    @GetMapping("/{logId}")
    public TourLogResponseDTO getLogById(@PathVariable Long tourId, @PathVariable Long logId, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourLogService.getLogById(tourId, logId, user);
    }

    @PostMapping
    public TourLogResponseDTO createLog(@PathVariable Long tourId, @Valid @RequestBody TourLogRequestDTO request, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourLogService.createLog(tourId, request, user);
    }

    @PutMapping("/{logId}")
    public TourLogResponseDTO updateLog(@PathVariable Long tourId, @PathVariable Long logId, @Valid @RequestBody TourLogRequestDTO request, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourLogService.updateLog(tourId, logId, request, user);
    }

    @DeleteMapping("/{logId}")
    public void deleteLog(@PathVariable Long tourId, @PathVariable Long logId, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        tourLogService.deleteLog(tourId, logId, user);
    }
}
