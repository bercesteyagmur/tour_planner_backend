package at.fhtw.tour_app.repository;

import at.fhtw.tour_app.domain.entities.TourEntity;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository already provides CRUD operations
public interface TourRepository  extends JpaRepository<TourEntity, Long>  {
}
