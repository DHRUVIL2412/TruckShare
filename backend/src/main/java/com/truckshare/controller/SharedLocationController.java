package com.truckshare.controller;

import com.truckshare.entity.Route;
import com.truckshare.repository.RouteRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/shared/locations")
public class SharedLocationController {

    private final RouteRepository routeRepository;

    // Default static list of popular US cities for seeding suggestions
    private static final List<String> POPULAR_CITIES = Arrays.asList(
            "New York", "Los Angeles", "Chicago", "Houston", "Phoenix", 
            "Philadelphia", "San Antonio", "San Diego", "Dallas", "San Jose", 
            "Austin", "Jacksonville", "San Jose", "San Francisco", "Indianapolis", 
            "Columbus", "Fort Worth", "Charlotte", "Seattle", "Denver", 
            "El Paso", "Detroit", "Boston", "Boston", "Baltimore"
    );

    public SharedLocationController(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    @GetMapping("/suggest")
    public ResponseEntity<List<String>> suggestLocations(@RequestParam("query") String query) {
        if (query == null || query.trim().length() < 1) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        
        String cleanQuery = query.trim().toLowerCase();

        // Fetch unique sources and destinations from historical routes
        Set<String> locations = new HashSet<>();
        for (Route route : routeRepository.findAll()) {
            if (route.getSource() != null) locations.add(route.getSource());
            if (route.getDestination() != null) locations.add(route.getDestination());
            if (route.getStops() != null) {
                for (com.truckshare.entity.RouteStop stop : route.getStops()) {
                    if (stop.getLocation() != null) {
                        locations.add(stop.getLocation().trim());
                    }
                }
            }
        }
        
        // Add default popular cities
        locations.addAll(POPULAR_CITIES);

        // Filter and return matches starting with/containing query
        List<String> matched = locations.stream()
                .filter(loc -> loc != null && loc.toLowerCase().contains(cleanQuery))
                .sorted()
                .limit(8) // Limit suggestion list to 8 items
                .collect(Collectors.toList());

        return ResponseEntity.ok(matched);
    }
}
