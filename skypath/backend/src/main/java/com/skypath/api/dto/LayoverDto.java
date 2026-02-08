package com.skypath.api.dto;

import java.time.LocalDateTime;

public class LayoverDto {
    private String airport;      // connection airport code
    private LocalDateTime arrivalTime;
    private LocalDateTime departureTime;
    private String duration;     // e.g. "1h 30m"

    public String getAirport() { return airport; }
    public void setAirport(String airport) { this.airport = airport; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
}
