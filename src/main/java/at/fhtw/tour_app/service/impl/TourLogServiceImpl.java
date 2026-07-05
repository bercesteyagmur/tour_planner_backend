package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.domain.entities.TourLogEntity;
import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.dto.TourLogRequestDTO;
import at.fhtw.tour_app.dto.TourLogResponseDTO;
import at.fhtw.tour_app.exception.InvalidTourLogPhotoException;
import at.fhtw.tour_app.exception.TourLogNotFoundException;
import at.fhtw.tour_app.exception.TourNotFoundException;
import at.fhtw.tour_app.repository.TourLogRepository;
import at.fhtw.tour_app.repository.TourRepository;
import at.fhtw.tour_app.service.TourLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Set;

@Service
public class TourLogServiceImpl implements TourLogService {

    private static final Logger logger = LoggerFactory.getLogger(TourLogServiceImpl.class);
    private static final int MAX_PHOTO_BYTES = 750_000;
    private static final Set<String> ALLOWED_PHOTO_PREFIXES = Set.of(
            "data:image/jpeg;base64,",
            "data:image/png;base64,",
            "data:image/webp;base64,"
    );

    private final TourLogRepository tourLogRepository;
    private final TourRepository tourRepository;

    public TourLogServiceImpl(TourLogRepository tourLogRepository, TourRepository tourRepository) {
        this.tourLogRepository = tourLogRepository;
        this.tourRepository = tourRepository;
    }

    @Override
    public List<TourLogEntity> getLogEntitiesForTour(Long tourId) {
        return tourLogRepository.findByTourId(tourId);
    }

    @Override
    public List<TourLogResponseDTO> getLogsForTour(Long tourId, UserEntity user) {
        logger.info("Fetching all logs for tour with id: {}", tourId);

        // Verifies the tour exists AND belongs to the user before returning logs
        findTourOrThrow(tourId, user);

        List<TourLogEntity> entities = tourLogRepository.findByTourId(tourId);
        List<TourLogResponseDTO> responses = new ArrayList<>();

        for (TourLogEntity entity : entities) {
            responses.add(mapToResponseDTO(entity));
        }

        logger.info("Found {} log(s) for tour with id: {}", responses.size(), tourId);

        return responses;
    }

    @Override
    public TourLogResponseDTO getLogById(Long tourId, Long logId, UserEntity user) {
        logger.info("Looking for log with id {} in tour with id: {}", logId, tourId);

        findTourOrThrow(tourId, user);
        TourLogEntity entity = findLogOrThrow(tourId, logId);

        logger.info("Log with id {} was found in tour with id: {}", logId, tourId);

        return mapToResponseDTO(entity);
    }

    @Override
    public TourLogResponseDTO createLog(Long tourId, TourLogRequestDTO request, UserEntity user) {
        logger.info("Creating new log for tour with id: {}", tourId);

        validatePhotoData(request.getPhotoData());

        TourEntity tour = findTourOrThrow(tourId, user);

        TourLogEntity entity = mapToEntity(request);
        entity.setTour(tour);

        TourLogEntity savedEntity = tourLogRepository.save(entity);

        logger.info("Log was created successfully with id: {} for tour with id: {}", savedEntity.getId(), tourId);

        return mapToResponseDTO(savedEntity);
    }

    @Override
    public TourLogResponseDTO updateLog(Long tourId, Long logId, TourLogRequestDTO request, UserEntity user) {
        logger.info("Updating log with id {} in tour with id: {}", logId, tourId);

        validatePhotoData(request.getPhotoData());

        findTourOrThrow(tourId, user);
        TourLogEntity existingLog = findLogOrThrow(tourId, logId);

        existingLog.setDate(request.getDate());
        existingLog.setComment(request.getComment());
        existingLog.setDifficulty(request.getDifficulty());
        existingLog.setRating(request.getRating());
        existingLog.setTotalDistance(request.getTotalDistance());
        existingLog.setTotalTime(request.getTotalTime());
        existingLog.setPhotoData(request.getPhotoData());

        TourLogEntity savedLog = tourLogRepository.save(existingLog);

        logger.info("Log with id {} was updated successfully", logId);

        return mapToResponseDTO(savedLog);
    }

    @Override
    public void deleteLog(Long tourId, Long logId, UserEntity user) {
        logger.info("Deleting log with id {} from tour with id: {}", logId, tourId);

        findTourOrThrow(tourId, user);
        TourLogEntity existingLog = findLogOrThrow(tourId, logId);
        tourLogRepository.delete(existingLog);

        logger.info("Log with id {} was deleted successfully", logId);
    }

    // Verifies the tour exists AND belongs to the logged-in user
    private TourEntity findTourOrThrow(Long tourId, UserEntity user) {
        return tourRepository.findByIdAndUser(tourId, user)
                .orElseThrow(() -> new TourNotFoundException(tourId));
    }

    private TourLogEntity findLogOrThrow(Long tourId, Long logId) {
        return tourLogRepository.findByIdAndTourId(logId, tourId)
                .orElseThrow(() -> new TourLogNotFoundException(tourId, logId));
    }

    private TourLogEntity mapToEntity(TourLogRequestDTO request) {
        return TourLogEntity.builder()
                .date(request.getDate())
                .comment(request.getComment())
                .difficulty(request.getDifficulty())
                .rating(request.getRating())
                .totalDistance(request.getTotalDistance())
                .totalTime(request.getTotalTime())
                .photoData(request.getPhotoData())
                .build();
    }

    private TourLogResponseDTO mapToResponseDTO(TourLogEntity entity) {
        return TourLogResponseDTO.builder()
                .id(entity.getId())
                .tourId(entity.getTour().getId())
                .date(entity.getDate())
                .comment(entity.getComment())
                .difficulty(entity.getDifficulty())
                .rating(entity.getRating())
                .totalDistance(entity.getTotalDistance())
                .totalTime(entity.getTotalTime())
                .photoData(entity.getPhotoData())
                .build();
    }

    private void validatePhotoData(String photoData) {
        if (photoData == null || photoData.isBlank()) {
            return;
        }

        String matchingPrefix = null;
        for (String prefix : ALLOWED_PHOTO_PREFIXES) {
            if (photoData.startsWith(prefix)) {
                matchingPrefix = prefix;
                break;
            }
        }

        if (matchingPrefix == null) {
            throw new InvalidTourLogPhotoException("Photo must be a JPEG, PNG, or WebP image");
        }

        String encodedPhoto = photoData.substring(matchingPrefix.length());
        byte[] decodedPhoto;

        try {
            decodedPhoto = Base64.getDecoder().decode(encodedPhoto);
        } catch (IllegalArgumentException exception) {
            throw new InvalidTourLogPhotoException("Photo data is not valid Base64");
        }

        if (decodedPhoto.length > MAX_PHOTO_BYTES) {
            throw new InvalidTourLogPhotoException("Photo is too large");
        }
    }
}
