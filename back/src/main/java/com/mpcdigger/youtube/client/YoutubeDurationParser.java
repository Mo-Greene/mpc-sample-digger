package com.mpcdigger.youtube.client;

import java.time.Duration;
import java.time.format.DateTimeParseException;

public final class YoutubeDurationParser {

    private YoutubeDurationParser() {
    }

    public static Integer parseToSeconds(String isoDuration) {
        if (isoDuration == null || isoDuration.isBlank()) {
            return null;
        }
        try {
            long seconds = Duration.parse(isoDuration.trim()).getSeconds();
            return seconds >= 0 ? (int) Math.min(seconds, Integer.MAX_VALUE) : null;
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
