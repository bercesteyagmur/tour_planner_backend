package at.fhtw.tour_app.controller;

import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.dto.TourRequestDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;
import at.fhtw.tour_app.service.TourService;
import at.fhtw.tour_app.service.UserSyncService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tours")
public class TourController {

    // Service layer reference
    private final TourService tourService;

    // UserSyncService creates a local user record on first login
    private final UserSyncService userSyncService;

    // Constructor Injection
    public TourController(TourService tourService, UserSyncService userSyncService) {
        this.tourService = tourService;
        this.userSyncService = userSyncService;
    }

    // GET all tours - returns only the tours of the logged-in user
    @GetMapping
    public List<TourResponseDTO> getTours(@AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userSyncService.syncUser(jwt);
        return tourService.getAllTours(user);
    }

    // SEARCH tours by keyword
    // Example: GET /api/tours/search?q=vienna
    @GetMapping("/search")
    public List<TourResponseDTO> searchTours(@RequestParam String q, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userSyncService.syncUser(jwt);
        return tourService.searchTours(q, user);
    }

    // GET one tour by ID
    @GetMapping("/{id}")
    public TourResponseDTO getTourById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userSyncService.syncUser(jwt);
        return tourService.getTourById(id, user);
    }

    // CREATE new tour
    @PostMapping
    public TourResponseDTO createTour(@Valid @RequestBody TourRequestDTO request, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userSyncService.syncUser(jwt);
        return tourService.createTour(request, user);
    }

    // UPDATE existing tour
    @PutMapping("/{id}")
    public TourResponseDTO updateTour(
            @PathVariable Long id,
            @Valid @RequestBody TourRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        UserEntity user = userSyncService.syncUser(jwt);
        return tourService.updateTour(id, request, user);
    }

    // DELETE existing tour
    @DeleteMapping("/{id}")
    public void deleteTour(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userSyncService.syncUser(jwt);
        tourService.deleteTour(id, user);
    }
}
