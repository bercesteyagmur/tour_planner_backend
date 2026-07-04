package at.fhtw.tour_app.service;

import at.fhtw.tour_app.config.JwtUtil;
import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.exception.InvalidCredentialsException;
import at.fhtw.tour_app.exception.UsernameAlreadyTakenException;
import at.fhtw.tour_app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService(userRepository, passwordEncoder, jwtUtil);
    }

    // Checks that registration hashes the password and saves the user.
    @Test
    void register_withNewUsername_hashesPasswordAndSavesUser() {
        when(userRepository.findByUsername("bera")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret123")).thenReturn("hashed-password");

        service.register("bera", "secret123");

        verify(passwordEncoder).encode("secret123");
        verify(userRepository).save(any(UserEntity.class));
    }

    // Checks that duplicate usernames are rejected before saving.
    @Test
    void register_withExistingUsername_throwsAndDoesNotSave() {
        when(userRepository.findByUsername("bera")).thenReturn(Optional.of(UserEntity.builder().username("bera").build()));

        UsernameAlreadyTakenException exception = assertThrows(UsernameAlreadyTakenException.class, () -> service.register("bera", "secret123"));

        assertEquals("Username already taken", exception.getMessage());
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    // Checks that a valid login returns a generated JWT token.
    @Test
    void login_withCorrectPassword_returnsJwtToken() {
        UserEntity user = UserEntity.builder().username("bera").password("hashed-password").build();
        when(userRepository.findByUsername("bera")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "hashed-password")).thenReturn(true);
        when(jwtUtil.generateToken("bera")).thenReturn("jwt-token");

        String token = service.login("bera", "secret123");

        assertEquals("jwt-token", token);
        verify(jwtUtil).generateToken("bera");
    }

    // Checks that invalid login data does not create a JWT token.
    @Test
    void login_withWrongPassword_throwsAndDoesNotGenerateToken() {
        UserEntity user = UserEntity.builder().username("bera").password("hashed-password").build();
        when(userRepository.findByUsername("bera")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed-password")).thenReturn(false);

        InvalidCredentialsException exception = assertThrows(InvalidCredentialsException.class, () -> service.login("bera", "wrong"));

        assertEquals("Wrong username or password", exception.getMessage());
        verify(jwtUtil, never()).generateToken("bera");
    }
}
