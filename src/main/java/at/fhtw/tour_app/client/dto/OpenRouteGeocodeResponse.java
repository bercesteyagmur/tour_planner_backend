package at.fhtw.tour_app.client.dto;

import lombok.Data;

import java.util.List;

@Data
public class OpenRouteGeocodeResponse {

    private List<Feature> features;

    @Data
    public static class Feature {
        private String type;
        private Geometry geometry;
        private Properties properties;
        private List<Double> bbox;
    }

    @Data
    public static class Geometry {
        private String type;
        private List<Double> coordinates;
    }

    @Data
    public static class Properties {
        private String label;
        private String name;
        private String street;
        private String housenumber;
        private String neighbourhood;
        private String locality;
        private String region;
        private String country;
    }
}
