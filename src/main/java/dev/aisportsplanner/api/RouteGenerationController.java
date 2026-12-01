package dev.aisportsplanner.api;

import  jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.aisportsplanner.service.GraphHopperClient;

// Accepts route-generation requests and returns generated routes
@RestController 
@RequestMapping("/api/routes")
public class RouteGenerationController {

    private final GraphHopperClient graphHopperClient;

    // Connect controller to the GraphHopper HTTP client
    public RouteGenerationController(GraphHopperClient client) {
        this.graphHopperClient = client;
    }
    
    @PostMapping("/generate")
    public RouteGenerationResponse generate(@Valid @RequestBody RouteGenerationRequest request) {
        return  graphHopperClient.generateRoundTrip(request);
    } 
}
