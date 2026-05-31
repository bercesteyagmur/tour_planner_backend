package at.fhtw.tour_app.client;

import at.fhtw.tour_app.client.dto.OpenRouteDirectionsRequest;
import at.fhtw.tour_app.client.dto.OpenRouteDirectionsResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "openRouteClient", url = "${openrouteservice.base-url}")
public interface OpenRouteClient {

    @PostMapping("/v2/directions/{profile}")
    OpenRouteDirectionsResponse getDirections(
            @RequestHeader("Authorization") String apiKey,
            @PathVariable String profile,
            @RequestBody OpenRouteDirectionsRequest request
    );
}
