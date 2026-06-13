package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.client.OpenRouteClient;
import at.fhtw.tour_app.client.dto.OpenRouteDirectionsRequest;
import at.fhtw.tour_app.client.dto.OpenRouteDirectionsResponse;
import at.fhtw.tour_app.client.dto.OpenRouteGeocodeResponse;
import at.fhtw.tour_app.domain.enums.TransportType;
import at.fhtw.tour_app.dto.GeocodeFeatureDTO;
import at.fhtw.tour_app.dto.RouteInfoDTO;
import at.fhtw.tour_app.exception.OpenRouteServiceException;
import at.fhtw.tour_app.service.OpenRouteServiceAgent;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class OpenRouteServiceAgentImpl implements OpenRouteServiceAgent {

    private static final Logger logger = LoggerFactory.getLogger(OpenRouteServiceAgentImpl.class);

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
        logger.info("Starting geocode request for text: {}", text);

        if (apiKey == null || apiKey.isBlank()) {
            throw new OpenRouteServiceException("OpenRouteService API key is not configured");
        }

        OpenRouteGeocodeResponse response;

        try {
            response = openRouteClient.geocode(apiKey, text, 5);
        } catch (FeignException exception) {
            logger.error("Geocode request failed for text: {}. Status: {}", text, exception.status());
            throw new OpenRouteServiceException("OpenRouteService geocoding request failed: " + exception.status());
        }

        if (response.getFeatures() == null) {
            return Collections.emptyList();
        }

        List<GeocodeFeatureDTO> results = new ArrayList<>();

        for (OpenRouteGeocodeResponse.Feature feature : response.getFeatures()) {
            results.add(mapToGeocodeFeatureDTO(feature));
        }

        logger.info("Geocode request was successful. Found {} result(s) for text: {}", results.size(), text);

        return results;
    }

    @Override
    public RouteInfoDTO calculateRoute(
            Double fromLongitude,
            Double fromLatitude,
            Double toLongitude,
            Double toLatitude,
            TransportType transportType) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new OpenRouteServiceException("OpenRouteService API key is not configured");
        }

        if (fromLongitude == null || fromLatitude == null || toLongitude == null || toLatitude == null) {
            return RouteInfoDTO.builder()
                    .distance(0.0)
                    .estimatedTime(0)
                    .routeInformation("Route calculation needs selected coordinates")
                    .build();
        }

        String profile = mapTransportTypeToProfile(transportType);

        logger.info("Starting route calculation from [{}, {}] to [{}, {}] with transport type: {}",
                fromLongitude, fromLatitude, toLongitude, toLatitude, transportType);

        OpenRouteDirectionsRequest request = OpenRouteDirectionsRequest.builder()
                .coordinates(List.of(
                        List.of(fromLongitude, fromLatitude),
                        List.of(toLongitude, toLatitude)
                ))
                .instructions(false)
                .build();

        OpenRouteDirectionsResponse response;

        try {
            response = openRouteClient.getDirections(apiKey, profile, request);
        } catch (FeignException exception) {
            logger.error("Route calculation failed for transport type: {}. Status: {}", transportType, exception.status());
            throw new OpenRouteServiceException("OpenRouteService directions request failed: " + exception.status());
        }

        if (response.getRoutes() == null || response.getRoutes().isEmpty()) {
            throw new OpenRouteServiceException("OpenRouteService did not return a route");
        }

        OpenRouteDirectionsResponse.Route route = response.getRoutes().getFirst();
        OpenRouteDirectionsResponse.Summary summary = route.getSummary();

        double distanceInKm = summary == null || summary.getDistance() == null
                ? 0.0
                : summary.getDistance() / 1000;
        int durationInMinutes = summary == null || summary.getDuration() == null
                ? 0
                : (int) Math.round(summary.getDuration() / 60);

        logger.info("Route calculation was successful. Distance: {} km, Duration: {} min", distanceInKm, durationInMinutes);

        return RouteInfoDTO.builder()
                .distance(distanceInKm)
                .estimatedTime(durationInMinutes)
                .routeInformation(route.getGeometry())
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
