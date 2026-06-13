package at.fhtw.tour_app.dto;

import at.fhtw.tour_app.domain.enums.TransportType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteCalculationRequestDTO {

    @NotNull(message = "From longitude is required")
    private Double fromLongitude;

    @NotNull(message = "From latitude is required")
    private Double fromLatitude;

    @NotNull(message = "To longitude is required")
    private Double toLongitude;

    @NotNull(message = "To latitude is required")
    private Double toLatitude;

    @NotNull(message = "Transport type is required")
    private TransportType transportType;
}
