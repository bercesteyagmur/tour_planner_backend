package at.fhtw.tour_app.controller;

import at.fhtw.tour_app.dto.GeocodeFeatureDTO;
import at.fhtw.tour_app.dto.RouteCalculationRequestDTO;
import at.fhtw.tour_app.dto.RouteInfoDTO;
import at.fhtw.tour_app.service.OpenRouteServiceAgent;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    @PostMapping("/calculate")
    public RouteInfoDTO calculateRoute(@Valid @RequestBody RouteCalculationRequestDTO request) {
        return openRouteServiceAgent.calculateRoute(
                request.getFromLongitude(),
                request.getFromLatitude(),
                request.getToLongitude(),
                request.getToLatitude(),
                request.getTransportType()
        );
    }
}
