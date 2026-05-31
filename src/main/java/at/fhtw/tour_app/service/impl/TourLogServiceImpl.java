package at.fhtw.tour_app.service.impl;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.domain.entities.TourLogEntity;
import at.fhtw.tour_app.dto.TourLogRequestDTO;
import at.fhtw.tour_app.dto.TourLogResponseDTO;
import at.fhtw.tour_app.exception.TourLogNotFoundException;
import at.fhtw.tour_app.exception.TourNotFoundException;
import at.fhtw.tour_app.repository.TourLogRepository;
import at.fhtw.tour_app.repository.TourRepository;
import at.fhtw.tour_app.service.TourLogService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TourLogServiceImpl implements TourLogService {

    private final TourLogRepository tourLogRepository;
    private final TourRepository tourRepository;

    public TourLogServiceImpl(TourLogRepository tourLogRepository, TourRepository tourRepository) {
        this.tourLogRepository = tourLogRepository;
        this.tourRepository = tourRepository;
    }

    @Override
    public List<TourLogResponseDTO> getLogsForTour(Long tourId) {
        findTourOrThrow(tourId);

        List<TourLogEntity> entities = tourLogRepository.findByTourId(tourId);
        List<TourLogResponseDTO> responses = new ArrayList<>();

        for (TourLogEntity entity : entities) {
            responses.add(mapToResponseDTO(entity));
        }

        return responses;
    }

    @Override
    public TourLogResponseDTO getLogById(Long tourId, Long logId) {
        TourLogEntity entity = findLogOrThrow(tourId, logId);

        return mapToResponseDTO(entity);
    }

    @Override
    public TourLogResponseDTO createLog(Long tourId, TourLogRequestDTO request) {
        TourEntity tour = findTourOrThrow(tourId);

        TourLogEntity entity = mapToEntity(request);
        entity.setTour(tour);

        TourLogEntity savedEntity = tourLogRepository.save(entity);

        return mapToResponseDTO(savedEntity);
    }

    @Override
    public TourLogResponseDTO updateLog(Long tourId, Long logId, TourLogRequestDTO request) {
        TourLogEntity existingLog = findLogOrThrow(tourId, logId);

        existingLog.setDate(request.getDate());
        existingLog.setComment(request.getComment());
        existingLog.setDifficulty(request.getDifficulty());
        existingLog.setRating(request.getRating());
        existingLog.setTotalDistance(request.getTotalDistance());
        existingLog.setTotalTime(request.getTotalTime());

        TourLogEntity savedLog = tourLogRepository.save(existingLog);

        return mapToResponseDTO(savedLog);
    }

    @Override
    public void deleteLog(Long tourId, Long logId) {
        TourLogEntity existingLog = findLogOrThrow(tourId, logId);

        tourLogRepository.delete(existingLog);
    }

    private TourEntity findTourOrThrow(Long tourId) {
        return tourRepository.findById(tourId)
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
                .build();
    }
}
