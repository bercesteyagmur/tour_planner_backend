package at.fhtw.tour_app.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class TourController {

    @GetMapping("/api/tours")
    public List<String> getTours() {
        return List.of("Tour 1", "Tour 2");
    }

}
