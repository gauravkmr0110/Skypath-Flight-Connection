package com.skypath.service;

import com.skypath.api.dto.FlightSegmentDto;
import com.skypath.api.dto.ItineraryDto;
import com.skypath.api.dto.LayoverDto;
import com.skypath.config.FlightDataLoader;
import com.skypath.model.Airport;
import com.skypath.model.Flight;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.skypath.service.TimeHelper.*;

/**
 * Finds valid itineraries (direct, 1-stop, 2-stop) with layover rules and timezone-aware durations.
 */
@Service
public class ItinerarySearchService {

    private final FlightDataLoader dataLoader;

    public ItinerarySearchService(FlightDataLoader dataLoader) {
        this.dataLoader = dataLoader;
    }

    public List<ItineraryDto> search(String origin, String destination, LocalDate date) {
        Map<String, Airport> airports = dataLoader.getAirportsByCode();
        if (!airports.containsKey(origin) || !airports.containsKey(destination)) {
            return List.of();
        }
        if (origin.equals(destination)) {
            return List.of();
        }

        List<List<Flight>> paths = new ArrayList<>();
        // Direct
        for (Flight f : dataLoader.getFlightsDepartingFrom(date, origin)) {
            if (f.getDestination().equals(destination)) {
                paths.add(List.of(f));
            }
        }
        // 1-stop (connection may depart same day or next day in connection's timezone)
        for (Flight f1 : dataLoader.getFlightsDepartingFrom(date, origin)) {
            String conn = f1.getDestination();
            if (conn.equals(destination)) continue;
            for (Flight f2 : connectionFlights(conn, date)) {
                if (!f2.getDestination().equals(destination)) continue;
                if (validLayover(f1, f2, airports)) {
                    paths.add(List.of(f1, f2));
                }
            }
        }
        // 2-stop
        for (Flight f1 : dataLoader.getFlightsDepartingFrom(date, origin)) {
            String c1 = f1.getDestination();
            if (c1.equals(destination)) continue;
            for (Flight f2 : connectionFlights(c1, date)) {
                String c2 = f2.getDestination();
                if (c2.equals(destination) || c2.equals(origin) || c2.equals(c1)) continue;
                for (Flight f3 : connectionFlights(c2, date)) {
                    if (!f3.getDestination().equals(destination)) continue;
                    if (validLayover(f1, f2, airports) && validLayover(f2, f3, airports)) {
                        paths.add(List.of(f1, f2, f3));
                    }
                }
            }
        }

        List<ItineraryDto> itineraries = paths.stream()
                .map(path -> toItinerary(path, airports))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(this::totalDurationMinutes))
                .collect(Collectors.toList());
        return itineraries;
    }

    private List<Flight> connectionFlights(String from, LocalDate searchDate) {
        List<Flight> out = new ArrayList<>();
        out.addAll(dataLoader.getFlightsDepartingFrom(searchDate, from));
        out.addAll(dataLoader.getFlightsDepartingFrom(searchDate.plusDays(1), from));
        return out;
    }

    private boolean validLayover(Flight arrival, Flight departure, Map<String, Airport> airports) {
        String connAirport = arrival.getDestination();
        if (!departure.getOrigin().equals(connAirport)) return false;
        Airport conn = airports.get(connAirport);
        if (conn == null) return false;
        Instant arrInstant = toInstant(arrival.getArrivalTime(), conn.getTimezone());
        Instant depInstant = toInstant(departure.getDepartureTime(), conn.getTimezone());
        if (!depInstant.isAfter(arrInstant)) return false;
        long layoverMins = layoverMinutes(arrInstant, depInstant);
        boolean domestic = isDomesticConnection(
                airports.get(arrival.getOrigin()).getCountry(),
                conn.getCountry(),
                airports.get(departure.getDestination()).getCountry()
        );
        int minMins = getMinLayoverMinutes(domestic);
        int maxMins = getMaxLayoverMinutes();
        return layoverMins >= minMins && layoverMins <= maxMins;
    }

    private ItineraryDto toItinerary(List<Flight> path, Map<String, Airport> airports) {
        ItineraryDto dto = new ItineraryDto();
        List<FlightSegmentDto> segments = new ArrayList<>();
        List<LayoverDto> layovers = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (int i = 0; i < path.size(); i++) {
            Flight f = path.get(i);
            FlightSegmentDto seg = new FlightSegmentDto();
            seg.setFlightNumber(f.getFlightNumber());
            seg.setAirline(f.getAirline());
            seg.setOrigin(f.getOrigin());
            seg.setDestination(f.getDestination());
            seg.setDepartureTime(f.getDepartureTime());
            seg.setArrivalTime(f.getArrivalTime());
            seg.setPrice(f.getPrice());
            seg.setAircraft(f.getAircraft());
            Airport origAir = airports.get(f.getOrigin());
            Airport destAir = airports.get(f.getDestination());
            if (origAir != null && destAir != null) {
                long mins = Duration.between(
                        toInstant(f.getDepartureTime(), origAir.getTimezone()),
                        toInstant(f.getArrivalTime(), destAir.getTimezone())
                ).toMinutes();
                seg.setDuration(formatDuration(mins));
            }
            segments.add(seg);
            totalPrice = totalPrice.add(f.getPrice());

            if (i < path.size() - 1) {
                Flight next = path.get(i + 1);
                String connCode = f.getDestination();
                Airport conn = airports.get(connCode);
                if (conn == null) return null;
                Instant arrInst = toInstant(f.getArrivalTime(), conn.getTimezone());
                Instant depInst = toInstant(next.getDepartureTime(), conn.getTimezone());
                LayoverDto lay = new LayoverDto();
                lay.setAirport(connCode);
                lay.setArrivalTime(f.getArrivalTime());
                lay.setDepartureTime(next.getDepartureTime());
                lay.setDuration(formatDuration(layoverMinutes(arrInst, depInst)));
                layovers.add(lay);
            }
        }
        dto.setSegments(segments);
        dto.setLayovers(layovers);
        dto.setTotalPrice(totalPrice);
        Flight first = path.get(0);
        Flight last = path.get(path.size() - 1);
        Airport firstOrig = airports.get(first.getOrigin());
        Airport lastDest = airports.get(last.getDestination());
        if (firstOrig != null && lastDest != null) {
            long totalMins = totalTravelMinutes(
                    toInstant(first.getDepartureTime(), firstOrig.getTimezone()),
                    toInstant(last.getArrivalTime(), lastDest.getTimezone())
            );
            dto.setTotalDuration(formatDuration(totalMins));
        }
        return dto;
    }

    private long totalDurationMinutes(ItineraryDto dto) {
        if (dto.getSegments().isEmpty()) return 0;
        String dur = dto.getTotalDuration();
        if (dur == null) return Long.MAX_VALUE;
        long total = 0;
        String[] parts = dur.split("\\s+");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].endsWith("h")) {
                total += 60 * Long.parseLong(parts[i].replace("h", ""));
            } else if (parts[i].endsWith("m")) {
                total += Long.parseLong(parts[i].replace("m", ""));
            }
        }
        return total;
    }
}
