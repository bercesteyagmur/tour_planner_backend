package at.fhtw.tour_app.repository;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.domain.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// JpaRepository already provides CRUD operations
public interface TourRepository extends JpaRepository<TourEntity, Long> {

    // Returns only the tours that belong to the given user
    List<TourEntity> findByUser(UserEntity user);

    // Returns a tour by ID only if it belongs to the given user
    // This prevents users from accessing other users' tours
    Optional<TourEntity> findByIdAndUser(Long id, UserEntity user);

    // Search tours by keyword - checks tour fields and related tour log fields
    // LEFT JOIN so tours without logs are also included
    // DISTINCT so a tour with multiple matching logs only appears once
    // LOWER makes the search case-insensitive
    // CAST converts integer fields (difficulty, rating) to string so LIKE can be used on them
    // ESCAPE '\' lets the caller search for a literal "%" or "_" instead of a SQL wildcard
    // (the caller must escape those characters in the query string before calling this method)
    @Query("""
            SELECT DISTINCT t FROM TourEntity t
            LEFT JOIN TourLogEntity l ON l.tour = t
            WHERE t.user = :user
            AND (
                LOWER(t.name)                      LIKE LOWER(CONCAT('%', :query, '%')) ESCAPE '\\' OR
                LOWER(t.description)               LIKE LOWER(CONCAT('%', :query, '%')) ESCAPE '\\' OR
                LOWER(t.fromLocation)              LIKE LOWER(CONCAT('%', :query, '%')) ESCAPE '\\' OR
                LOWER(t.toLocation)                LIKE LOWER(CONCAT('%', :query, '%')) ESCAPE '\\' OR
                LOWER(CAST(t.transportType AS string)) LIKE LOWER(CONCAT('%', :query, '%')) ESCAPE '\\' OR
                LOWER(l.comment)                   LIKE LOWER(CONCAT('%', :query, '%')) ESCAPE '\\' OR
                CAST(l.difficulty AS string)       LIKE CONCAT('%', :query, '%') ESCAPE '\\' OR
                CAST(l.rating AS string)           LIKE CONCAT('%', :query, '%') ESCAPE '\\'
            )
            """)
    List<TourEntity> search(@Param("query") String query, @Param("user") UserEntity user);
}
