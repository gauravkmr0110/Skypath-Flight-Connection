package com.skypath.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.skypath.model.Airport;
import com.skypath.model.Flight;
import com.skypath.model.FlightsDataset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Loads flights.json on startup and provides in-memory access to airports and flights.
 * Flights with unknown origin/destination (e.g. data typos like "JKF") are excluded.
 */
@Component
public class FlightDataLoader {

    private static final Logger log = LoggerFactory.getLogger(FlightDataLoader.class);

    @Value("${skypath.flights-data:classpath:flights.json}")
    private Resource flightsResource;

    private List<Airport> airports = Collections.emptyList();
    private Map<String, Airport> airportsByCode = Collections.emptyMap();
    private List<Flight> flights = Collections.emptyList();
    /** Flights indexed by (departureDate at origin, origin code) for fast search. */
    private Map<LocalDate, Map<String, List<Flight>>> flightsByDateAndOrigin = new HashMap<>();

    @PostConstruct
    public void load() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        try (InputStream is = flightsResource.getInputStream()) {
            FlightsDataset dataset = mapper.readValue(is, FlightsDataset.class);
            this.airports = dataset.getAirports() != null ? dataset.getAirports() : List.of();
            this.airportsByCode = this.airports.stream()
                    .collect(Collectors.toMap(Airport::getCode, a -> a, (a, b) -> a));

            List<Flight> rawFlights = dataset.getFlights() != null ? dataset.getFlights() : List.of();
            this.flights = rawFlights.stream()
                    .filter(f -> airportsByCode.containsKey(f.getOrigin()) && airportsByCode.containsKey(f.getDestination()))
                    .filter(f -> f.getDepartureTime() != null && f.getArrivalTime() != null && f.getPrice() != null)
                    .collect(Collectors.toList());

            if (rawFlights.size() != this.flights.size()) {
                log.info("Excluded {} flight(s) with unknown airport code or missing data", rawFlights.size() - this.flights.size());
            }

            indexFlightsByDateAndOrigin();
            log.info("Loaded {} airports and {} flights", airports.size(), flights.size());
        }
    }

    private void indexFlightsByDateAndOrigin() {
        flightsByDateAndOrigin.clear();
        for (Flight f : flights) {
            LocalDate depDate = f.getDepartureTime().toLocalDate();
            flightsByDateAndOrigin
                    .computeIfAbsent(depDate, d -> new HashMap<>())
                    .computeIfAbsent(f.getOrigin(), o -> new ArrayList<>())
                    .add(f);
        }
    }

    public List<Airport> getAirports() { return airports; }
    public Map<String, Airport> getAirportsByCode() { return airportsByCode; }
    public List<Flight> getFlights() { return flights; }

    /** Get flights departing from {@code origin} on the given date (in origin's local date). */
    public List<Flight> getFlightsDepartingFrom(LocalDate date, String origin) {
        Map<String, List<Flight>> byOrigin = flightsByDateAndOrigin.get(date);
        if (byOrigin == null) return List.of();
        List<Flight> list = byOrigin.get(origin);
        return list != null ? list : List.of();
    }
}
