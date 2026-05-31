package at.fhtw.tour_app.service;

import at.fhtw.tour_app.domain.enums.TransportType;
import at.fhtw.tour_app.dto.RouteInfoDTO;

public interface OpenRouteServiceAgent {

    RouteInfoDTO calculateRoute(String fromLocation, String toLocation, TransportType transportType);
}
