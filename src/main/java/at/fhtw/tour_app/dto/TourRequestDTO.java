package at.fhtw.tour_app.dto;

import at.fhtw.tour_app.domain.enums.TransportType;

import lombok.Builder;
import lombok.Data;

// DTO used when creating a new tour
// fields, the user gives as an input in form
@Data
@Builder
public class TourRequestDTO {
    private String name;

    private String description;

    private String fromLocation;

    private String toLocation;

    private TransportType transportType;
}
