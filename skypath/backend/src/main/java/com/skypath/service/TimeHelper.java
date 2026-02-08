package com.skypath.service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Converts local times to UTC for duration calculations and formats durations.
 */
public final class TimeHelper {

    private static final int MIN_LAYOVER_DOMESTIC_MINUTES = 45;
    private static final int MIN_LAYOVER_INTERNATIONAL_MINUTES = 90;
    private static final int MAX_LAYOVER_MINUTES = 6 * 60;

    private TimeHelper() {}

    public static ZonedDateTime toZoned(LocalDateTime local, String timezoneId) {
        ZoneId zone = ZoneId.of(timezoneId);
        return local.atZone(zone);
    }

    public static Instant toInstant(LocalDateTime local, String timezoneId) {
        return toZoned(local, timezoneId).toInstant();
    }

    public static long layoverMinutes(Instant arrival, Instant departure) {
        return Duration.between(arrival, departure).toMinutes();
    }

    public static long totalTravelMinutes(Instant firstDeparture, Instant lastArrival) {
        return Duration.between(firstDeparture, lastArrival).toMinutes();
    }

    public static boolean isDomesticConnection(String arrivalOriginCountry, String connectionCountry, String departureDestCountry) {
        return connectionCountry != null
                && connectionCountry.equals(arrivalOriginCountry)
                && connectionCountry.equals(departureDestCountry);
    }

    public static int getMinLayoverMinutes(boolean domestic) {
        return domestic ? MIN_LAYOVER_DOMESTIC_MINUTES : MIN_LAYOVER_INTERNATIONAL_MINUTES;
    }

    public static int getMaxLayoverMinutes() {
        return MAX_LAYOVER_MINUTES;
    }

    public static String formatDuration(long totalMinutes) {
        long hours = totalMinutes / 60;
        long mins = totalMinutes % 60;
        if (hours > 0 && mins > 0) return hours + "h " + mins + "m";
        if (hours > 0) return hours + "h";
        return mins + "m";
    }

    public static String formatDuration(Duration d) {
        return formatDuration(d.toMinutes());
    }
}
