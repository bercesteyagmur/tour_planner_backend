package at.fhtw.tour_app.domain.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The "sub" claim from the JWT - Authentik's unique ID for this user
    // We use this to find the user in our database when they log in
    @Column(unique = true, nullable = false)
    private String authentikId;

    @Column(nullable = false)
    private String username;

    private String email;
}
