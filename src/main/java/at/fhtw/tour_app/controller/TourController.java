package at.fhtw.tour_app.controller;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.service.TourService;
import org.springframework.web.bind.annotation.*;
import at.fhtw.tour_app.dto.TourRequestDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;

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

    // CREATE new tour
    @PostMapping
    public TourResponseDTO createTour(
            @RequestBody TourRequestDTO request) {

        return tourService.createTour(request);
    }



}
