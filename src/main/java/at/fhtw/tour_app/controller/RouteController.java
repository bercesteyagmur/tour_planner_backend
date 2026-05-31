package at.fhtw.tour_app.controller;

import at.fhtw.tour_app.dto.GeocodeFeatureDTO;
import at.fhtw.tour_app.service.OpenRouteServiceAgent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
public class RouteController {

    private final OpenRouteServiceAgent openRouteServiceAgent;

    public RouteController(OpenRouteServiceAgent openRouteServiceAgent) {
        this.openRouteServiceAgent = openRouteServiceAgent;
    }

    @GetMapping("/geocode")
    public List<GeocodeFeatureDTO> geocode(@RequestParam String text) {
        return openRouteServiceAgent.geocode(text);
    }
}
