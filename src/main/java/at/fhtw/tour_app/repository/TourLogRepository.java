package at.fhtw.tour_app.repository;

import at.fhtw.tour_app.domain.entities.TourLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TourLogRepository extends JpaRepository<TourLogEntity, Long> {

    List<TourLogEntity> findByTourId(Long tourId);

    Optional<TourLogEntity> findByIdAndTourId(Long id, Long tourId);
}
