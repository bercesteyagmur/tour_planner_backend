package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.client.OpenRouteClient;
import at.fhtw.tour_app.client.dto.OpenRouteGeocodeResponse;
import at.fhtw.tour_app.domain.enums.TransportType;
import at.fhtw.tour_app.dto.GeocodeFeatureDTO;
import at.fhtw.tour_app.dto.RouteInfoDTO;
import at.fhtw.tour_app.exception.OpenRouteServiceException;
import at.fhtw.tour_app.service.OpenRouteServiceAgent;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
    public List<GeocodeFeatureDTO> geocode(String text) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new OpenRouteServiceException("OpenRouteService API key is not configured");
        }

        OpenRouteGeocodeResponse response;

        try {
            response = openRouteClient.geocode(apiKey, text, 5);
        } catch (FeignException exception) {
            throw new OpenRouteServiceException("OpenRouteService geocoding request failed: " + exception.status());
        }

        if (response.getFeatures() == null) {
            return Collections.emptyList();
        }

        List<GeocodeFeatureDTO> results = new ArrayList<>();

        for (OpenRouteGeocodeResponse.Feature feature : response.getFeatures()) {
            results.add(mapToGeocodeFeatureDTO(feature));
        }

        return results;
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

    private GeocodeFeatureDTO mapToGeocodeFeatureDTO(OpenRouteGeocodeResponse.Feature feature) {
        OpenRouteGeocodeResponse.Properties properties = feature.getProperties();
        OpenRouteGeocodeResponse.Geometry geometry = feature.getGeometry();

        return GeocodeFeatureDTO.builder()
                .label(properties == null ? null : properties.getLabel())
                .name(properties == null ? null : properties.getName())
                .street(properties == null ? null : properties.getStreet())
                .housenumber(properties == null ? null : properties.getHousenumber())
                .neighbourhood(properties == null ? null : properties.getNeighbourhood())
                .locality(properties == null ? null : properties.getLocality())
                .region(properties == null ? null : properties.getRegion())
                .country(properties == null ? null : properties.getCountry())
                .coordinates(geometry == null ? null : geometry.getCoordinates())
                .bbox(feature.getBbox())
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
