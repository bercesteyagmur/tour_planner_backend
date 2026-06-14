package at.fhtw.tour_app.dto;

// Imports the TransportType enum
// Used to represent available transport options
// such as CAR, BIKE, WALKING, etc.
import at.fhtw.tour_app.domain.enums.TransportType;
// Lombok annotations
import lombok.Data;
import lombok.Builder;

// DTO returned from backend to frontend
// Represents the API response object
@Data
@Builder
//data to send to frontend for example when get method is used
public class TourResponseDTO {

    // Unique identifier of the tour
    private Long id;

    // Tour title/name
    private String name;

    // Tour description/details
    private String description;

    // Starting location of the tour
    private String fromLocation;

    // Destination location of the tour
    private String toLocation;

    private Double fromLongitude;

    private Double fromLatitude;

    private Double toLongitude;

    private Double toLatitude;

    private String fromFeatureJson;

    private String toFeatureJson;

    // Distance calculated via OpenRouteService API
    private Double distance;

    // Estimated travel time retrieved from external API
    private Integer estimatedTime;

    // Stores graphical route/map information
    // retrieved from the routing service
    private String routeInformation;

    // Selected transport type for the tour
    private TransportType transportType;

    // Popularity label - calculated automatically from number of logs, not stored in database
    private String popularity;

    // Child-friendliness label - calculated automatically from log data, not stored in database
    private String childFriendliness;

}
