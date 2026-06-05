package at.fhtw.tour_app.service;

import at.fhtw.tour_app.domain.enums.TransportType;
import at.fhtw.tour_app.dto.GeocodeFeatureDTO;
import at.fhtw.tour_app.dto.RouteInfoDTO;

import java.util.List;

public interface OpenRouteServiceAgent {

    List<GeocodeFeatureDTO> geocode(String text);

    RouteInfoDTO calculateRoute(
            Double fromLongitude,
            Double fromLatitude,
            Double toLongitude,
            Double toLatitude,
            TransportType transportType
    );
}
