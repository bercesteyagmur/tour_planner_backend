package at.fhtw.tour_app.controller;

import at.fhtw.tour_app.domain.entities.UserEntity;
import at.fhtw.tour_app.dto.TourExportDTO;
import at.fhtw.tour_app.dto.TourExportListDTO;
import at.fhtw.tour_app.dto.TourRequestDTO;
import at.fhtw.tour_app.dto.TourResponseDTO;
import at.fhtw.tour_app.service.TourImportExportService;
import at.fhtw.tour_app.service.TourService;
import at.fhtw.tour_app.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tours")
public class TourController {

    private final TourService tourService;
    private final TourImportExportService tourImportExportService;
    private final UserService userService;

    public TourController(TourService tourService, TourImportExportService tourImportExportService, UserService userService) {
        this.tourService = tourService;
        this.tourImportExportService = tourImportExportService;
        this.userService = userService;
    }

    @GetMapping
    public List<TourResponseDTO> getTours(@AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourService.getAllTours(user);
    }

    @GetMapping("/search")
    public List<TourResponseDTO> searchTours(@RequestParam String q, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourService.searchTours(q, user);
    }

    @GetMapping("/export")
    public ResponseEntity<List<TourExportDTO>> exportTours(@AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tourplanner-export.json")
                .contentType(MediaType.APPLICATION_JSON)
                .body(tourImportExportService.exportTours(user));
    }

    @GetMapping(value = "/export/xml", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<TourExportListDTO> exportToursXml(@AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tourplanner-export.xml")
                .contentType(MediaType.APPLICATION_XML)
                .body(new TourExportListDTO(tourImportExportService.exportTours(user)));
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<TourExportDTO> exportTour(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tourplanner-tour-" + id + ".json")
                .contentType(MediaType.APPLICATION_JSON)
                .body(tourImportExportService.exportTour(id, user));
    }

    @GetMapping(value = "/{id}/export/xml", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<TourExportDTO> exportTourXml(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tourplanner-tour-" + id + ".xml")
                .contentType(MediaType.APPLICATION_XML)
                .body(tourImportExportService.exportTour(id, user));
    }

    @PostMapping("/import")
    public List<TourResponseDTO> importTours(@RequestBody List<TourExportDTO> tours, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourImportExportService.importTours(tours, user);
    }

    @PostMapping(value = "/import/xml", consumes = MediaType.APPLICATION_XML_VALUE)
    public List<TourResponseDTO> importToursXml(@RequestBody TourExportListDTO tours, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourImportExportService.importTours(tours.getTours(), user);
    }

    @GetMapping("/{id}")
    public TourResponseDTO getTourById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourService.getTourById(id, user);
    }

    @PostMapping
    public TourResponseDTO createTour(@Valid @RequestBody TourRequestDTO request, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourService.createTour(request, user);
    }

    @PutMapping("/{id}")
    public TourResponseDTO updateTour(@PathVariable Long id, @Valid @RequestBody TourRequestDTO request, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        return tourService.updateTour(id, request, user);
    }

    @DeleteMapping("/{id}")
    public void deleteTour(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        UserEntity user = userService.getByUsername(jwt.getSubject());
        tourService.deleteTour(id, user);
    }
}
