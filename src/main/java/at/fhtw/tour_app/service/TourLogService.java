package at.fhtw.tour_app.service;

import at.fhtw.tour_app.domain.entities.TourLogEntity;
import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.dto.TourLogRequestDTO;
import at.fhtw.tour_app.dto.TourLogResponseDTO;

import java.util.List;

public interface TourLogService {

    List<TourLogResponseDTO> getLogsForTour(Long tourId, UserEntity user);

    // Returns raw entities so TourService can calculate computed attributes
    List<TourLogEntity> getLogEntitiesForTour(Long tourId);

    TourLogResponseDTO getLogById(Long tourId, Long logId, UserEntity user);

    TourLogResponseDTO createLog(Long tourId, TourLogRequestDTO request, UserEntity user);

    TourLogResponseDTO updateLog(Long tourId, Long logId, TourLogRequestDTO request, UserEntity user);

    void deleteLog(Long tourId, Long logId, UserEntity user);
}
