package at.fhtw.tour_app.service;

import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

// This service checks if the logged-in user already exists in our database.
// If not, it creates a new user record automatically (first login).
@Service
public class UserSyncService {

    private static final Logger logger = LoggerFactory.getLogger(UserSyncService.class);

    private final UserRepository userRepository;

    public UserSyncService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserEntity syncUser(Jwt jwt) {
        // The "sub" claim is the unique Authentik user ID (a UUID)
        String authentikId = jwt.getSubject();

        // "preferred_username" is the login name the user chose in Authentik
        String username = jwt.getClaimAsString("preferred_username");
        String email = jwt.getClaimAsString("email");

        return userRepository.findByAuthentikId(authentikId)
                .orElseGet(() -> {
                    logger.info("First login for user: {}. Creating local user record.", username);

                    UserEntity newUser = UserEntity.builder()
                            .authentikId(authentikId)
                            .username(username)
                            .email(email)
                            .build();

                    return userRepository.save(newUser);
                });
    }
}
