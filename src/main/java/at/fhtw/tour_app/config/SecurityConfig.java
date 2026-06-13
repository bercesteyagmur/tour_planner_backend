package at.fhtw.tour_app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // CSRF is not needed because we use stateless JWT tokens instead of sessions/cookies
                .csrf(csrf -> csrf.disable())

                // Enable CORS using the CorsConfigurationSource bean from CorsConfig.java
                .cors(Customizer.withDefaults())

                // Do not create HTTP sessions - every request must include a Bearer token
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Every API endpoint requires a valid JWT token
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated()
                )

                // Spring Boot validates incoming Bearer tokens using Authentik's public keys
                // The issuer URI is configured in application.properties
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                );

        return http.build();
    }
}
