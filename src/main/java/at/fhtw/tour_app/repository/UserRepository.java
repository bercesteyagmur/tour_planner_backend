package at.fhtw.tour_app.repository;

import at.fhtw.tour_app.domain.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    // Find a user by their Authentik ID (the "sub" claim from the JWT)
    Optional<UserEntity> findByAuthentikId(String authentikId);
}
