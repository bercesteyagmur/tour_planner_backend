package at.fhtw.tour_app.service;

import at.fhtw.tour_app.dto.TourLogRequestDTO;
import at.fhtw.tour_app.dto.TourLogResponseDTO;

import java.util.List;

public interface TourLogService {

    List<TourLogResponseDTO> getLogsForTour(Long tourId);

    TourLogResponseDTO getLogById(Long tourId, Long logId);

    TourLogResponseDTO createLog(Long tourId, TourLogRequestDTO request);

    TourLogResponseDTO updateLog(Long tourId, Long logId, TourLogRequestDTO request);

    void deleteLog(Long tourId, Long logId);
}
