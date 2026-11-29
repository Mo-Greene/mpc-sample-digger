package com.mpcdigger.youtube.client;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class YoutubeDurationParserTest {

    @Test
    void parsesIso8601Durations() {
        assertThat(YoutubeDurationParser.parseToSeconds("PT4M13S")).isEqualTo(253);
        assertThat(YoutubeDurationParser.parseToSeconds("PT1H2M5S")).isEqualTo(3725);
        assertThat(YoutubeDurationParser.parseToSeconds("PT45S")).isEqualTo(45);
        assertThat(YoutubeDurationParser.parseToSeconds("invalid")).isNull();
        assertThat(YoutubeDurationParser.parseToSeconds(null)).isNull();
    }
}
