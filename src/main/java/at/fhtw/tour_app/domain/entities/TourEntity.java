package at.fhtw.tour_app.domain.entities;

// Imports all JPA annotations used for ORM mapping
import jakarta.persistence.*;
// Lombok imports
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import at.fhtw.tour_app.domain.enums.TransportType;

// Marks this class as a JPA entity
// Hibernate maps this class to a database table
@Entity

// Specifies the exact table name in PostgreSQL
// Without this, Hibernate would generate a default table name
@Table(name = "tours")

// Lombok annotation:
// Automatically generates getters, setters,
// toString(), equals(), and hashCode()
@Data

// Generates an empty constructor
// Required by JPA/Hibernate
@NoArgsConstructor

// Generates a constructor with all fields
@AllArgsConstructor
@Builder
public class TourEntity {

    // Marks this field as the primary key
    @Id
    // Automatically generates ID values
    // IDENTITY strategy uses PostgreSQL auto-increment
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Creates a database column
    // nullable = false means this field is required
    @Column(nullable = false)
    private String name;

    private String description;

    private String fromLocation;

    private String toLocation;

    private Double fromLongitude;

    private Double fromLatitude;

    private Double toLongitude;

    private Double toLatitude;

    @Column(columnDefinition = "TEXT")
    private String fromFeatureJson;

    @Column(columnDefinition = "TEXT")
    private String toFeatureJson;

    private Double distance;

    private Integer estimatedTime;

    @Column(columnDefinition = "TEXT")
    private String routeInformation;

    @Enumerated(EnumType.STRING)
    private TransportType transportType;

    // Each tour belongs to exactly one user
    // user_id column in the database links to the users table
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;

}
