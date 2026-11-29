package com.mpcdigger.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "youtube.api")
public class YoutubeApiProperties {

    private String key = "";
    private String baseUrl = "https://www.googleapis.com/youtube/v3";
    private int defaultMaxResults = 50;

    public void setKey(String key) {
        if (key == null) {
            this.key = "";
            return;
        }
        String cleaned = key.trim();
        if ((cleaned.startsWith("\"") && cleaned.endsWith("\""))
                || (cleaned.startsWith("'") && cleaned.endsWith("'"))) {
            cleaned = cleaned.substring(1, cleaned.length() - 1).trim();
        }
        this.key = cleaned;
    }

    public boolean hasKey() {
        return key != null && !key.isBlank();
    }
}
