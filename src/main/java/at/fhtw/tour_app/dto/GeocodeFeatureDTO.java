package at.fhtw.tour_app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeocodeFeatureDTO {

    private String label;

    private String name;

    private String street;

    private String housenumber;

    private String neighbourhood;

    private String locality;

    private String region;

    private String country;

    private List<Double> coordinates;

    private List<Double> bbox;
}
