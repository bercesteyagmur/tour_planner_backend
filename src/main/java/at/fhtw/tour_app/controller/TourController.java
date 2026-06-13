package at.fhtw.tour_app.controller;

import at.fhtw.tour_app.dto.TourRequestDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;
import at.fhtw.tour_app.service.TourService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tours")
public class TourController {

    // Service layer reference
    private final TourService tourService;

    // Constructor Injection
    public TourController(TourService tourService) {
        this.tourService = tourService;
    }

    // GET all tours
    @GetMapping
    public List<TourResponseDTO> getTours() {
        return tourService.getAllTours();
    }

    // GET one tour by ID
    @GetMapping("/{id}")
    public TourResponseDTO getTourById(@PathVariable Long id) {
        return tourService.getTourById(id);
    }

    // CREATE new tour
    @PostMapping
    public TourResponseDTO createTour(
            @Valid @RequestBody TourRequestDTO request) {

        return tourService.createTour(request);
    }

    // UPDATE existing tour
    @PutMapping("/{id}")
    public TourResponseDTO updateTour(
            @PathVariable Long id,
            @Valid @RequestBody TourRequestDTO request) {

        return tourService.updateTour(id, request);
    }

    // DELETE existing tour
    @DeleteMapping("/{id}")
    public void deleteTour(@PathVariable Long id) {
        tourService.deleteTour(id);
    }


}
