package at.fhtw.tour_app.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TourLogResponseDTO {

    private Long id;

    private Long tourId;

    private LocalDateTime date;

    private String comment;

    private Integer difficulty;

    private Integer rating;

    private Double totalDistance;

    private Integer totalTime;

    private String photoData;
}
