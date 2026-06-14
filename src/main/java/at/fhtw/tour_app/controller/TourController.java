package at.fhtw.tour_app.controller;

import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.dto.TourRequestDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;
import at.fhtw.tour_app.service.TourService;
import at.fhtw.tour_app.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tours")
public class TourController {

    private final TourService tourService;
    private final UserService userService;

    public TourController(TourService tourService, UserService userService) {
        this.tourService = tourService;
        this.userService = userService;
    }

    @GetMapping
    public List<TourResponseDTO> getTours(@AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourService.getAllTours(user);
    }

    @GetMapping("/search")
    public List<TourResponseDTO> searchTours(@RequestParam String q, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourService.searchTours(q, user);
    }

    @GetMapping("/{id}")
    public TourResponseDTO getTourById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourService.getTourById(id, user);
    }

    @PostMapping
    public TourResponseDTO createTour(@Valid @RequestBody TourRequestDTO request, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourService.createTour(request, user);
    }

    @PutMapping("/{id}")
    public TourResponseDTO updateTour(@PathVariable Long id, @Valid @RequestBody TourRequestDTO request, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourService.updateTour(id, request, user);
    }

    @DeleteMapping("/{id}")
    public void deleteTour(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        tourService.deleteTour(id, user);
    }
}
