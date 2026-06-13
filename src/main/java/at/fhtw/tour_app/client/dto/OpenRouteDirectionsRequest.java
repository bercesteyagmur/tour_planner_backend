package at.fhtw.tour_app.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpenRouteDirectionsRequest {

    private List<List<Double>> coordinates;
    private Boolean instructions;
}
