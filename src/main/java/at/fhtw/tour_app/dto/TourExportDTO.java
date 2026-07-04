package at.fhtw.tour_app.dto;

import at.fhtw.tour_app.domain.enums.TransportType;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JacksonXmlRootElement(localName = "tour")
public class TourExportDTO {

    private String name;

    private String description;

    private String fromLocation;

    private String toLocation;

    private TransportType transportType;

    private Double fromLongitude;

    private Double fromLatitude;

    private Double toLongitude;

    private Double toLatitude;

    private String fromFeatureJson;

    private String toFeatureJson;

    private Double distance;

    private Integer estimatedTime;

    private String routeInformation;

    @JacksonXmlElementWrapper(localName = "logs")
    @JacksonXmlProperty(localName = "log")
    private List<TourLogExportDTO> logs;
}
