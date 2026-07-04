package at.fhtw.tour_app.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JacksonXmlRootElement(localName = "log")
public class TourLogExportDTO {

    private String date;

    private String comment;

    private Integer difficulty;

    private Integer rating;

    private Double totalDistance;

    private Integer totalTime;
}
