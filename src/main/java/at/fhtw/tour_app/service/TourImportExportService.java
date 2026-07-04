package at.fhtw.tour_app.service;

import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.dto.TourExportDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;

import java.util.List;

public interface TourImportExportService {

    List<TourExportDTO> exportTours(UserEntity user);

    TourExportDTO exportTour(Long id, UserEntity user);

    List<TourResponseDTO> importTours(List<TourExportDTO> tours, UserEntity user);
}
