package com.mpcdigger.youtube.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mpcdigger.common.config.YoutubeApiProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class YoutubeApiClient {

    private final YoutubeApiProperties properties;
    private final RestClient restClient;
    private final Map<String, String> nextPageTokens = new ConcurrentHashMap<>();

    public YoutubeApiClient(YoutubeApiProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .build();
    }

    public boolean isConfigured() {
        return properties.hasKey();
    }

    public List<YoutubeVideoMeta> searchAndFetchDetails(String query, int maxResults) {
        if (!properties.hasKey()) {
            throw new IllegalStateException("YOUTUBE_API_KEY가 설정되지 않았습니다.");
        }

        int boundedMax = Math.max(1, Math.min(maxResults, 50));
        String tokenKey = query.trim().toLowerCase(Locale.ROOT);
        String pageToken = nextPageTokens.get(tokenKey);

        SearchResponse searchResponse = restClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path("/search")
                            .queryParam("part", "snippet")
                            .queryParam("type", "video")
                            .queryParam("videoEmbeddable", "true")
                            .queryParam("maxResults", boundedMax)
                            .queryParam("q", query)
                            .queryParam("key", properties.getKey());
                    if (pageToken != null && !pageToken.isBlank()) {
                        builder.queryParam("pageToken", pageToken);
                    }
                    return builder.build();
                })
                .retrieve()
                .body(SearchResponse.class);

        if (searchResponse != null && searchResponse.nextPageToken() != null && !searchResponse.nextPageToken().isBlank()) {
            nextPageTokens.put(tokenKey, searchResponse.nextPageToken());
        } else {
            nextPageTokens.remove(tokenKey);
        }

        if (searchResponse == null || searchResponse.items() == null || searchResponse.items().isEmpty()) {
            return Collections.emptyList();
        }

        List<String> videoIds = searchResponse.items().stream()
                .map(item -> item.id() != null ? item.id().videoId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (videoIds.isEmpty()) {
            return Collections.emptyList();
        }

        String joinedIds = String.join(",", videoIds);

        VideosResponse videosResponse = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/videos")
                        .queryParam("part", "snippet,contentDetails,statistics")
                        .queryParam("id", joinedIds)
                        .queryParam("key", properties.getKey())
                        .build())
                .retrieve()
                .body(VideosResponse.class);

        if (videosResponse == null || videosResponse.items() == null) {
            return Collections.emptyList();
        }

        return videosResponse.items().stream()
                .map(this::toVideoMeta)
                .filter(Objects::nonNull)
                .toList();
    }

    private YoutubeVideoMeta toVideoMeta(VideoItem item) {
        if (item == null || item.id() == null || item.snippet() == null) {
            return null;
        }
        String thumbnailUrl = extractThumbnail(item.snippet().thumbnails());
        Integer durationSec = item.contentDetails() != null
                ? YoutubeDurationParser.parseToSeconds(item.contentDetails().duration())
                : null;
        Long viewCount = parseLongSafe(item.statistics() != null ? item.statistics().viewCount() : null);
        OffsetDateTime publishedAt = parseDateSafe(item.snippet().publishedAt());

        return new YoutubeVideoMeta(
                item.id(),
                item.snippet().title(),
                item.snippet().channelTitle(),
                thumbnailUrl,
                durationSec,
                viewCount,
                publishedAt
        );
    }

    private String extractThumbnail(Thumbnails thumbnails) {
        if (thumbnails == null) {
            return null;
        }
        if (thumbnails.high() != null && thumbnails.high().url() != null) {
            return thumbnails.high().url();
        }
        if (thumbnails.medium() != null && thumbnails.medium().url() != null) {
            return thumbnails.medium().url();
        }
        if (thumbnails.defaultThumb() != null) {
            return thumbnails.defaultThumb().url();
        }
        return null;
    }

    private Long parseLongSafe(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private OffsetDateTime parseDateSafe(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(raw.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public record YoutubeVideoMeta(
            String videoId,
            String title,
            String channelTitle,
            String thumbnailUrl,
            Integer durationSeconds,
            Long viewCount,
            OffsetDateTime publishedAt
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SearchResponse(String nextPageToken, List<SearchItem> items) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SearchItem(SearchId id) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SearchId(String videoId) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record VideosResponse(List<VideoItem> items) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record VideoItem(String id, Snippet snippet, ContentDetails contentDetails, Statistics statistics) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Snippet(String title, String channelTitle, String publishedAt, Thumbnails thumbnails) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Thumbnails(
            Thumbnail high,
            Thumbnail medium,
            @JsonProperty("default") Thumbnail defaultThumb
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Thumbnail(String url) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ContentDetails(String duration) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Statistics(String viewCount) {
    }
}
