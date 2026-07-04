package at.fhtw.tour_app.service;

import at.fhtw.tour_app.config.JwtUtil;
import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.exception.InvalidCredentialsException;
import at.fhtw.tour_app.exception.UserNotFoundException;
import at.fhtw.tour_app.exception.UsernameAlreadyTakenException;
import at.fhtw.tour_app.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Returns the user entity for the given username
    // Throws an exception if the user does not exist
    public UserEntity getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    // Creates a new user with a hashed password
    // Throws an exception if the username is already taken
    public void register(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new UsernameAlreadyTakenException();
        }

        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
    }

    // Checks the username and password and returns a JWT token if correct
    // Throws an exception if the credentials are wrong
    public String login(String username, String password) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return jwtUtil.generateToken(username);
    }
}
