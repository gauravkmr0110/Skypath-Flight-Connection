package com.skypath.api.dto;

import java.math.BigDecimal;
import java.util.List;

public class ItineraryDto {
    private List<FlightSegmentDto> segments;
    private List<LayoverDto> layovers;
    private String totalDuration;  // e.g. "5h 45m"
    private BigDecimal totalPrice;

    public List<FlightSegmentDto> getSegments() { return segments; }
    public void setSegments(List<FlightSegmentDto> segments) { this.segments = segments; }
    public List<LayoverDto> getLayovers() { return layovers; }
    public void setLayovers(List<LayoverDto> layovers) { this.layovers = layovers; }
    public String getTotalDuration() { return totalDuration; }
    public void setTotalDuration(String totalDuration) { this.totalDuration = totalDuration; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
}
