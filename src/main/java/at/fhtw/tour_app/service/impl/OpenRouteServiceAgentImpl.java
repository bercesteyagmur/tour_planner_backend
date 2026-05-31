package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.domain.enums.TransportType;
import at.fhtw.tour_app.dto.RouteInfoDTO;
import at.fhtw.tour_app.service.OpenRouteServiceAgent;
import org.springframework.stereotype.Service;

@Service
public class OpenRouteServiceAgentImpl implements OpenRouteServiceAgent {

    @Override
    public RouteInfoDTO calculateRoute(String fromLocation, String toLocation, TransportType transportType) {
        return RouteInfoDTO.builder()
                .distance(0.0)
                .estimatedTime(0)
                .routeInformation("Route calculation is not connected yet")
                .build();
    }
}
