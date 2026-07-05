package at.fhtw.tour_app.domain.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "tour_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TourLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tour_id", nullable = false)
    private TourEntity tour;

    private LocalDateTime date;

    private String comment;

    private Integer difficulty;

    private Integer rating;

    private Double totalDistance;

    private Integer totalTime;

    @Column(columnDefinition = "TEXT")
    private String photoData;
}
