package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.repository.TourRepository;
import at.fhtw.tour_app.service.TourService;
import org.springframework.stereotype.Service;

import java.util.List;


// Marks this class as a Spring service component
@Service
public class TourServiceImpl implements TourService {

    // Repository used for database operations
    private final TourRepository repository;

    // Constructor Injection
    public TourServiceImpl(TourRepository repository) {
        this.repository = repository;
    }

    // Returns all tours from database
    @Override
    public List<TourEntity> getAllTours() {
        return repository.findAll();
    }

    // Saves a new tour into database
    @Override
    public TourEntity createTour(TourEntity tour) {
        return repository.save(tour);
    }

}
