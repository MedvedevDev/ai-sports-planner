package dev.aisportsplanner.api;

import java.util.List;

import dev.aisportsplanner.domain.Coordinate;

// Holds the generated route details returned by our API
public record RouteGenerationResponse(double distanceKm, List<Coordinate> points) {
} 
