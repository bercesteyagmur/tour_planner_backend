package at.fhtw.tour_app.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourLogRequestDTO {

    @NotNull(message = "Date is required")
    private LocalDateTime date;

    @Size(max = 1000, message = "Comment must not exceed 1000 characters")
    private String comment;

    @NotNull(message = "Difficulty is required")
    @Min(value = 1, message = "Difficulty must be between 1 and 5")
    @Max(value = 5, message = "Difficulty must be between 1 and 5")
    private Integer difficulty;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer rating;

    @NotNull(message = "Total distance is required")
    @DecimalMin(value = "0.0", message = "Total distance must be 0 or greater")
    private Double totalDistance;

    @NotNull(message = "Total time is required")
    @Min(value = 0, message = "Total time must be 0 or greater")
    private Integer totalTime;

    @Size(max = 1500000, message = "Photo is too large")
    private String photoData;
}
