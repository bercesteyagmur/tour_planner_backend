package at.fhtw.tour_app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteInfoDTO {

    private Double distance;

    private Integer estimatedTime;

    private String routeInformation;
}
