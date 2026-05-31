package at.fhtw.tour_app.client;

import at.fhtw.tour_app.client.dto.OpenRouteDirectionsRequest;
import at.fhtw.tour_app.client.dto.OpenRouteDirectionsResponse;
import at.fhtw.tour_app.client.dto.OpenRouteGeocodeResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "openRouteClient", url = "${openrouteservice.base-url}")
public interface OpenRouteClient {

    @PostMapping("/v2/directions/{profile}")
    OpenRouteDirectionsResponse getDirections(
            @RequestHeader("Authorization") String apiKey,
            @PathVariable String profile,
            @RequestBody OpenRouteDirectionsRequest request
    );

    @GetMapping("/geocode/search")
    OpenRouteGeocodeResponse geocode(
            @RequestHeader("Authorization") String apiKey,
            @RequestParam("text") String text,
            @RequestParam("size") Integer size
    );
}
