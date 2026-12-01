package dev.aisportsplanner.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import dev.aisportsplanner.api.RouteGenerationRequest;
import dev.aisportsplanner.api.RouteGenerationResponse;
import dev.aisportsplanner.domain.Coordinate;

// Calls GraphHopper's hosted routing API over HTTP
@Service
public class GraphHopperClient {

    private static final String BASE_URL = "https://graphhopper.com/api/1";

    private final RestClient restClient;
    private final String apiKey;

    public GraphHopperClient(@Value("${graphhopper.api-key}") String apiKey) {
        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .build();
        this.apiKey = apiKey;
    }

    // Requests a round trip and mapps GraphHopper's response to our API response
    public RouteGenerationResponse generateRoundTrip(RouteGenerationRequest request) {
        int distanceMeters = (int) Math.round(request.targetDistanceKm() * 1000);

        GraphHopperResponse response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/route")
                        .queryParam("point", "{startLatitude},{startLongitude}")
                        .queryParam("point", "{endLatitude},{endLongitude}")
                        .queryParam("profile", "foot")
                        .queryParam("algorithm", "round_trip")
                        .queryParam("round_trip.distance", "{distanceMeters}")
                        .queryParam("round_trip.seed", "{seed}")
                        .queryParam("points_encoded", false)
                        .queryParam("key", "{apiKey}")
                        .build(
                                request.latitude(),
                                request.longitude(),
                                request.latitude(),
                                request.longitude(),
                                distanceMeters,
                                ThreadLocalRandom.current().nextInt(),
                                apiKey))
                .retrieve()
                .body(GraphHopperResponse.class);

        if (response == null || response.paths() == null || response.paths().isEmpty()) {
            throw new IllegalStateException("GraphHopper returned no route");
        }

        GraphHopperPath path = response.paths().get(0);

        if (path.points() == null || path.points().coordinates() == null) {
            throw new IllegalStateException("GraphHopper returned no route coordinates");
        }

        List<Coordinate> coordinates = path.points().coordinates().stream()
                .map(this::toCoordinate)
                .toList();

        return new RouteGenerationResponse(path.distance() / 1000.0, coordinates);
    }

    // Changes GraphHopper's [longitude, latitude] pair to our Coordinate format
    private Coordinate toCoordinate(List<Double> point) {
        if (point == null || point.size() < 2 || point.get(0) == null || point.get(1) == null) {
            throw new IllegalStateException("GraphHopper returned an invalid coordinate");
        }

        return new Coordinate(point.get(1), point.get(0));
    }

    // Represents the parts of GraphHopper's JSON response that this app uses
    public record GraphHopperResponse(List<GraphHopperPath> paths) {
    }

    // Holds one route path from GraphHopper's response
    public record GraphHopperPath(double distance, GraphHopperLineString points) {
    }

    // Holds the route geometry as GeoJSON coordinate pairs
    public record GraphHopperLineString(List<List<Double>> coordinates) {
    }
}