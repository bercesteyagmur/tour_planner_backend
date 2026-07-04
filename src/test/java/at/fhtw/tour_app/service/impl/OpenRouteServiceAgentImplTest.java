package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.client.OpenRouteClient;
import at.fhtw.tour_app.client.dto.OpenRouteDirectionsRequest;
import at.fhtw.tour_app.client.dto.OpenRouteDirectionsResponse;
import at.fhtw.tour_app.client.dto.OpenRouteGeocodeResponse;
import at.fhtw.tour_app.domain.enums.TransportType;
import at.fhtw.tour_app.dto.GeocodeFeatureDTO;
import at.fhtw.tour_app.dto.RouteInfoDTO;
import at.fhtw.tour_app.exception.OpenRouteServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OpenRouteServiceAgentImplTest {

    @Mock
    private OpenRouteClient openRouteClient;

    private OpenRouteServiceAgentImpl service;

    @BeforeEach
    void setUp() {
        service = new OpenRouteServiceAgentImpl(openRouteClient, "https://api.openrouteservice.org", "api-key");
    }

    // Checks that geocoding maps every returned feature to our DTO.
    @Test
    void geocode_mapsAllReturnedFeatures() {
        OpenRouteGeocodeResponse response = new OpenRouteGeocodeResponse();
        response.setFeatures(List.of(feature("Vienna, Austria", 16.37, 48.21), feature("Graz, Austria", 15.44, 47.07)));
        when(openRouteClient.geocode("api-key", "Austria", 5)).thenReturn(response);

        List<GeocodeFeatureDTO> result = service.geocode("Austria");

        assertEquals(2, result.size());
        assertEquals("Vienna, Austria", result.getFirst().getLabel());
        assertEquals(List.of(16.37, 48.21), result.getFirst().getCoordinates());
    }

    // Checks that geocoding fails clearly when no API key is configured.
    @Test
    void geocode_withoutApiKey_throwsOpenRouteServiceException() {
        OpenRouteServiceAgentImpl serviceWithoutKey = new OpenRouteServiceAgentImpl(openRouteClient, "https://api.openrouteservice.org", "");

        assertThrows(OpenRouteServiceException.class, () -> serviceWithoutKey.geocode("Vienna"));
        verify(openRouteClient, never()).geocode("api-key", "Vienna", 5);
    }

    // Checks that route calculation sends coordinates and converts the summary.
    @Test
    void calculateRoute_sendsCoordinatesAndConvertsSummaryValues() {
        OpenRouteDirectionsResponse response = directionsResponse(12345.0, 1800.0, "encoded-route");
        when(openRouteClient.getDirections(org.mockito.ArgumentMatchers.eq("api-key"), org.mockito.ArgumentMatchers.eq("cycling-regular"), org.mockito.ArgumentMatchers.any(OpenRouteDirectionsRequest.class)))
                .thenReturn(response);

        RouteInfoDTO result = service.calculateRoute(16.37, 48.21, 16.38, 48.20, TransportType.BIKE);

        assertEquals(12.345, result.getDistance());
        assertEquals(30, result.getEstimatedTime());
        assertEquals("encoded-route", result.getRouteInformation());

        ArgumentCaptor<OpenRouteDirectionsRequest> requestCaptor = ArgumentCaptor.forClass(OpenRouteDirectionsRequest.class);
        verify(openRouteClient).getDirections(org.mockito.ArgumentMatchers.eq("api-key"), org.mockito.ArgumentMatchers.eq("cycling-regular"), requestCaptor.capture());
        assertEquals(List.of(List.of(16.37, 48.21), List.of(16.38, 48.20)), requestCaptor.getValue().getCoordinates());
    }

    // Checks that missing coordinates return a fallback without calling ORS.
    @Test
    void calculateRoute_withMissingCoordinates_returnsFallbackWithoutCallingClient() {
        RouteInfoDTO result = service.calculateRoute(null, 48.21, 16.38, 48.20, TransportType.CAR);

        assertEquals(0.0, result.getDistance());
        assertEquals(0, result.getEstimatedTime());
        assertEquals("Route calculation needs selected coordinates", result.getRouteInformation());
        verify(openRouteClient, never()).getDirections(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    private OpenRouteGeocodeResponse.Feature feature(String label, double longitude, double latitude) {
        OpenRouteGeocodeResponse.Properties properties = new OpenRouteGeocodeResponse.Properties();
        properties.setLabel(label);
        properties.setName(label);
        properties.setCountry("Austria");

        OpenRouteGeocodeResponse.Geometry geometry = new OpenRouteGeocodeResponse.Geometry();
        geometry.setType("Point");
        geometry.setCoordinates(List.of(longitude, latitude));

        OpenRouteGeocodeResponse.Feature feature = new OpenRouteGeocodeResponse.Feature();
        feature.setProperties(properties);
        feature.setGeometry(geometry);
        feature.setBbox(List.of(longitude - 0.01, latitude - 0.01, longitude + 0.01, latitude + 0.01));
        return feature;
    }

    private OpenRouteDirectionsResponse directionsResponse(double distance, double duration, String geometry) {
        OpenRouteDirectionsResponse.Summary summary = new OpenRouteDirectionsResponse.Summary();
        summary.setDistance(distance);
        summary.setDuration(duration);

        OpenRouteDirectionsResponse.Route route = new OpenRouteDirectionsResponse.Route();
        route.setSummary(summary);
        route.setGeometry(geometry);

        OpenRouteDirectionsResponse response = new OpenRouteDirectionsResponse();
        response.setRoutes(List.of(route));
        return response;
    }
}
