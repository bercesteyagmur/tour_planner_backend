package at.fhtw.tour_app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Marks this class as a Spring configuration class
@Configuration
public class CorsConfig {

    // Spring Security's .cors(Customizer.withDefaults()) looks for a CorsConfigurationSource bean
    // This bean tells Spring Security to allow requests from the Angular frontend
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Only allow requests from the Angular frontend
        config.setAllowedOrigins(List.of("http://localhost:4200"));

        // Allow all HTTP methods (GET, POST, PUT, DELETE, OPTIONS)
        config.setAllowedMethods(List.of("*"));

        // Allow all headers including the Authorization header (needed for JWT Bearer tokens)
        config.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
