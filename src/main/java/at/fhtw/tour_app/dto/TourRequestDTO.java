package at.fhtw.tour_app.dto;

import at.fhtw.tour_app.domain.enums.TransportType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO used when creating a new tour
// fields, the user gives as an input in form
@Data
@Builder

// I added @NoArgsConstructor because I got an error saying that
// TourRequestDTO could not be created from the JSON request body.
// Spring Boot uses Jackson to convert JSON into Java objects.
// For this, Jackson first needs to create an empty object.
// Without a default constructor, the following error occurred:
// "Cannot construct instance of TourRequestDTO (no Creators, like default constructor, exist)"
// @NoArgsConstructor automatically generates an empty constructor,
// so Jackson can create the object and fill in the fields from the JSON data.
@NoArgsConstructor
@AllArgsConstructor
public class TourRequestDTO {

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    private String name;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @NotBlank(message = "From location is required")
    private String fromLocation;

    @NotBlank(message = "To location is required")
    private String toLocation;

    @NotNull(message = "Transport type is required")
    private TransportType transportType;

    private Double fromLongitude;

    private Double fromLatitude;

    private Double toLongitude;

    private Double toLatitude;

    private String fromFeatureJson;

    private String toFeatureJson;
}
