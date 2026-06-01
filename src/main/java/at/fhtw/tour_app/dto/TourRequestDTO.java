package at.fhtw.tour_app.dto;

import at.fhtw.tour_app.domain.enums.TransportType;

import lombok.Builder;
import lombok.Data;
import lombok.AllArgsConstructor;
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
    private String name;

    private String description;

    private String fromLocation;

    private String toLocation;

    private TransportType transportType;

    private Double fromLongitude;

    private Double fromLatitude;

    private Double toLongitude;

    private Double toLatitude;

    private String fromFeatureJson;

    private String toFeatureJson;

}
