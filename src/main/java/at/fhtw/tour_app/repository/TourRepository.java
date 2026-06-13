package at.fhtw.tour_app.repository;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.domain.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// JpaRepository already provides CRUD operations
public interface TourRepository extends JpaRepository<TourEntity, Long> {

    // Returns only the tours that belong to the given user
    List<TourEntity> findByUser(UserEntity user);

    // Returns a tour by ID only if it belongs to the given user
    // This prevents users from accessing other users' tours
    Optional<TourEntity> findByIdAndUser(Long id, UserEntity user);
}
