package com.skypath.api;

import com.skypath.api.dto.ItineraryDto;
import com.skypath.config.FlightDataLoader;
import com.skypath.service.ItinerarySearchService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api")
public class SearchController {

    private static final Pattern IATA_CODE = Pattern.compile("^[A-Z]{3}$");

    private final ItinerarySearchService searchService;
    private final FlightDataLoader dataLoader;

    public SearchController(ItinerarySearchService searchService, FlightDataLoader dataLoader) {
        this.searchService = searchService;
        this.dataLoader = dataLoader;
    }

    @GetMapping(value = "/search", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> search(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam String date) {

        String originNorm = origin == null ? "" : origin.trim().toUpperCase();
        String destinationNorm = destination == null ? "" : destination.trim().toUpperCase();

        if (originNorm.length() != 3 || !IATA_CODE.matcher(originNorm).matches()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Invalid origin",
                    "message", "Origin must be a 3-letter IATA airport code (e.g. JFK)"
            ));
        }
        if (destinationNorm.length() != 3 || !IATA_CODE.matcher(destinationNorm).matches()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Invalid destination",
                    "message", "Destination must be a 3-letter IATA airport code (e.g. LAX)"
            ));
        }
        if (originNorm.equals(destinationNorm)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Invalid search",
                    "message", "Origin and destination cannot be the same"
            ));
        }

        LocalDate searchDate;
        try {
            searchDate = LocalDate.parse(date == null ? "" : date.trim());
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Invalid date",
                    "message", "Date must be in ISO 8601 format (YYYY-MM-DD)"
            ));
        }

        if (!dataLoader.getAirportsByCode().containsKey(originNorm)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Unknown airport",
                    "message", "Origin airport '" + originNorm + "' is not in the dataset"
            ));
        }
        if (!dataLoader.getAirportsByCode().containsKey(destinationNorm)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Unknown airport",
                    "message", "Destination airport '" + destinationNorm + "' is not in the dataset"
            ));
        }

        List<ItineraryDto> itineraries = searchService.search(originNorm, destinationNorm, searchDate);
        return ResponseEntity.ok(Map.of("itineraries", itineraries));
    }
}
