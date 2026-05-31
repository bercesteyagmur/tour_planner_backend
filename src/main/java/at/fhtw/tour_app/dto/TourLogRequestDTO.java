package at.fhtw.tour_app.dto;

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

    private LocalDateTime date;

    private String comment;

    private Integer difficulty;

    private Integer rating;

    private Double totalDistance;

    private Integer totalTime;
}
