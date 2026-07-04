package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.domain.entities.TourLogEntity;
import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.dto.TourExportDTO;
import at.fhtw.tour_app.dto.TourLogExportDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;
import at.fhtw.tour_app.exception.TourNotFoundException;
import at.fhtw.tour_app.mapper.TourImportExportMapper;
import at.fhtw.tour_app.repository.TourLogRepository;
import at.fhtw.tour_app.repository.TourRepository;
import at.fhtw.tour_app.service.TourImportExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TourImportExportServiceImpl implements TourImportExportService {

    private static final Logger logger = LoggerFactory.getLogger(TourImportExportServiceImpl.class);

    private final TourRepository tourRepository;
    private final TourLogRepository tourLogRepository;
    private final TourImportExportMapper mapper;

    public TourImportExportServiceImpl(
            TourRepository tourRepository,
            TourLogRepository tourLogRepository,
            TourImportExportMapper mapper) {
        this.tourRepository = tourRepository;
        this.tourLogRepository = tourLogRepository;
        this.mapper = mapper;
    }

    @Override
    public List<TourExportDTO> exportTours(UserEntity user) {
        logger.info("Exporting tours for user: {}", user.getUsername());

        List<TourEntity> entities = tourRepository.findByUser(user);
        List<TourExportDTO> exports = new ArrayList<>();

        for (TourEntity entity : entities) {
            List<TourLogEntity> logs = tourLogRepository.findByTourId(entity.getId());
            exports.add(mapper.toExportDTO(entity, logs));
        }

        logger.info("Exported {} tour(s) for user: {}", exports.size(), user.getUsername());

        return exports;
    }

    @Override
    public TourExportDTO exportTour(Long id, UserEntity user) {
        logger.info("Exporting tour with id {} for user: {}", id, user.getUsername());

        TourEntity entity = findTourOrThrow(id, user);
        List<TourLogEntity> logs = tourLogRepository.findByTourId(entity.getId());

        return mapper.toExportDTO(entity, logs);
    }

    @Override
    public List<TourResponseDTO> importTours(List<TourExportDTO> tours, UserEntity user) {
        logger.info("Importing {} tour(s) for user: {}", tours.size(), user.getUsername());

        List<TourResponseDTO> importedTours = new ArrayList<>();

        for (TourExportDTO tourExport : tours) {
            TourEntity entity = mapper.toEntity(tourExport, user);
            TourEntity savedTour = tourRepository.save(entity);

            if (tourExport.getLogs() != null) {
                for (TourLogExportDTO logExport : tourExport.getLogs()) {
                    TourLogEntity logEntity = mapper.toLogEntity(logExport, savedTour);
                    tourLogRepository.save(logEntity);
                }
            }

            List<TourLogEntity> savedLogs = tourLogRepository.findByTourId(savedTour.getId());
            importedTours.add(mapper.toResponseDTO(savedTour, savedLogs));
        }

        logger.info("Imported {} tour(s) for user: {}", importedTours.size(), user.getUsername());

        return importedTours;
    }

    private TourEntity findTourOrThrow(Long id, UserEntity user) {
        return tourRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new TourNotFoundException(id));
    }
}
