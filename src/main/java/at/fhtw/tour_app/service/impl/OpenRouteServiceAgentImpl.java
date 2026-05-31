package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.client.OpenRouteClient;
import at.fhtw.tour_app.domain.enums.TransportType;
import at.fhtw.tour_app.dto.RouteInfoDTO;
import at.fhtw.tour_app.service.OpenRouteServiceAgent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OpenRouteServiceAgentImpl implements OpenRouteServiceAgent {

    private final OpenRouteClient openRouteClient;
    private final String baseUrl;
    private final String apiKey;

    public OpenRouteServiceAgentImpl(
            OpenRouteClient openRouteClient,
            @Value("${openrouteservice.base-url}") String baseUrl,
            @Value("${openrouteservice.api-key}") String apiKey) {

        this.openRouteClient = openRouteClient;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
    }

    @Override
    public RouteInfoDTO calculateRoute(String fromLocation, String toLocation, TransportType transportType) {
        String profile = mapTransportTypeToProfile(transportType);
        String apiKeyStatus = apiKey == null || apiKey.isBlank() ? "without API key" : "with API key";

        // Next step: build an OpenRouteDirectionsRequest with coordinates and call openRouteClient.getDirections(...).
        return RouteInfoDTO.builder()
                .distance(0.0)
                .estimatedTime(0)
                .routeInformation("Route calculation is prepared for " + profile + " via " + baseUrl + " " + apiKeyStatus)
                .build();
    }

    private String mapTransportTypeToProfile(TransportType transportType) {
        if (transportType == TransportType.BIKE) {
            return "cycling-regular";
        }

        if (transportType == TransportType.WALKING) {
            return "foot-walking";
        }

        return "driving-car";
    }
}
