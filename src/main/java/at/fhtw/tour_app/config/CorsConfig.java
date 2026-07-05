package at.fhtw.tour_app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Marks this class as a Spring configuration class
@Configuration
public class CorsConfig {

    // Read from application.properties (cors.allowed-origin), which in turn reads
    // from the CORS_ALLOWED_ORIGIN environment variable. This way the allowed
    // frontend origin can be changed per environment without touching the code.
    @Value("${cors.allowed-origin}")
    private String allowedOrigin;

    // Spring Security's .cors(Customizer.withDefaults()) looks for a CorsConfigurationSource bean
    // This bean tells Spring Security to allow requests from the Angular frontend
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Only allow requests from the Angular frontend
        config.setAllowedOrigins(List.of(allowedOrigin));

        // Allow these HTTP methods from the frontend
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Allow the Authorization header (needed for JWT) and Content-Type
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
