package at.fhtw.tour_app.mapper;

import at.fhtw.tour_app.domain.entities.TourEntity;
import at.fhtw.tour_app.domain.entities.TourLogEntity;
import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.dto.TourExportDTO;
import at.fhtw.tour_app.dto.TourLogExportDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class TourImportExportMapper {

    private static final DateTimeFormatter EXPORT_DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public TourExportDTO toExportDTO(TourEntity entity, List<TourLogEntity> logs) {
        List<TourLogExportDTO> exportedLogs = new ArrayList<>();

        for (TourLogEntity log : logs) {
            exportedLogs.add(toLogExportDTO(log));
        }

        return TourExportDTO.builder()
                .name(entity.getName())
                .description(entity.getDescription())
                .fromLocation(entity.getFromLocation())
                .toLocation(entity.getToLocation())
                .transportType(entity.getTransportType())
                .fromLongitude(entity.getFromLongitude())
                .fromLatitude(entity.getFromLatitude())
                .toLongitude(entity.getToLongitude())
                .toLatitude(entity.getToLatitude())
                .fromFeatureJson(entity.getFromFeatureJson())
                .toFeatureJson(entity.getToFeatureJson())
                .distance(entity.getDistance())
                .estimatedTime(entity.getEstimatedTime())
                .routeInformation(entity.getRouteInformation())
                .logs(exportedLogs)
                .build();
    }

    public TourEntity toEntity(TourExportDTO tourExport, UserEntity user) {
        return TourEntity.builder()
                .name(tourExport.getName())
                .description(tourExport.getDescription())
                .fromLocation(tourExport.getFromLocation())
                .toLocation(tourExport.getToLocation())
                .transportType(tourExport.getTransportType())
                .fromLongitude(tourExport.getFromLongitude())
                .fromLatitude(tourExport.getFromLatitude())
                .toLongitude(tourExport.getToLongitude())
                .toLatitude(tourExport.getToLatitude())
                .fromFeatureJson(tourExport.getFromFeatureJson())
                .toFeatureJson(tourExport.getToFeatureJson())
                .distance(tourExport.getDistance())
                .estimatedTime(tourExport.getEstimatedTime())
                .routeInformation(tourExport.getRouteInformation())
                .user(user)
                .build();
    }

    public TourLogEntity toLogEntity(TourLogExportDTO logExport, TourEntity tour) {
        return TourLogEntity.builder()
                .date(parseDate(logExport.getDate()))
                .comment(logExport.getComment())
                .difficulty(logExport.getDifficulty())
                .rating(logExport.getRating())
                .totalDistance(logExport.getTotalDistance())
                .totalTime(logExport.getTotalTime())
                .tour(tour)
                .build();
    }

    public TourResponseDTO toResponseDTO(TourEntity entity, List<TourLogEntity> logs) {
        return TourResponseDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .fromLocation(entity.getFromLocation())
                .toLocation(entity.getToLocation())
                .transportType(entity.getTransportType())
                .fromLongitude(entity.getFromLongitude())
                .fromLatitude(entity.getFromLatitude())
                .toLongitude(entity.getToLongitude())
                .toLatitude(entity.getToLatitude())
                .fromFeatureJson(entity.getFromFeatureJson())
                .toFeatureJson(entity.getToFeatureJson())
                .distance(entity.getDistance())
                .estimatedTime(entity.getEstimatedTime())
                .routeInformation(entity.getRouteInformation())
                .popularity(calculatePopularity(logs))
                .childFriendliness(calculateChildFriendliness(logs))
                .build();
    }

    private TourLogExportDTO toLogExportDTO(TourLogEntity log) {
        return TourLogExportDTO.builder()
                .date(formatDate(log.getDate()))
                .comment(log.getComment())
                .difficulty(log.getDifficulty())
                .rating(log.getRating())
                .totalDistance(log.getTotalDistance())
                .totalTime(log.getTotalTime())
                .build();
    }

    private String formatDate(LocalDateTime date) {
        if (date == null) {
            return null;
        }
        return date.format(EXPORT_DATE_FORMAT);
    }

    private LocalDateTime parseDate(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(date, EXPORT_DATE_FORMAT);
    }

    private String calculatePopularity(List<TourLogEntity> logs) {
        if (logs.size() >= 3) {
            return "Popular";
        }
        return "Not Popular";
    }

    private String calculateChildFriendliness(List<TourLogEntity> logs) {
        if (logs.isEmpty()) {
            return "Child Friendly";
        }

        double totalDifficulty = 0;
        double totalDistance = 0;
        double totalTime = 0;

        for (TourLogEntity log : logs) {
            totalDifficulty += (log.getDifficulty() != null) ? log.getDifficulty() : 0;
            totalDistance += (log.getTotalDistance() != null) ? log.getTotalDistance() : 0;
            totalTime += (log.getTotalTime() != null) ? log.getTotalTime() : 0;
        }

        int count = logs.size();
        double avgDifficulty = totalDifficulty / count;
        double avgDistance = totalDistance / count;
        double avgTime = totalTime / count;

        if (avgDifficulty <= 3 && avgDistance <= 11 && avgTime <= 120) {
            return "Child Friendly";
        }

        return "Not Child Friendly";
    }
}
