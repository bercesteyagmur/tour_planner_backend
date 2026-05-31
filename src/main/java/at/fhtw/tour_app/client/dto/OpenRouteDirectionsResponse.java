package at.fhtw.tour_app.client.dto;

import lombok.Data;

import java.util.List;

@Data
public class OpenRouteDirectionsResponse {

    private List<Route> routes;

    @Data
    public static class Route {
        private Summary summary;
        private String geometry;
    }

    @Data
    public static class Summary {
        private Double distance;
        private Double duration;
    }
}
