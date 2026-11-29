package com.mpcdigger.youtube.service;

import com.mpcdigger.common.config.YoutubeApiProperties;
import com.mpcdigger.track.model.SampleGenre;
import com.mpcdigger.track.model.SampleTrack;
import com.mpcdigger.track.repository.TrackRepository;
import com.mpcdigger.youtube.client.YoutubeApiClient;
import com.mpcdigger.youtube.dto.CollectRequest;
import com.mpcdigger.youtube.dto.CollectResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class YoutubeCollectService {

    private final YoutubeApiClient youtubeApiClient;
    private final YoutubeApiProperties properties;
    private final TrackRepository repository;

    public boolean isApiKeyConfigured() {
        return youtubeApiClient.isConfigured();
    }

    public CollectResponse collect(CollectRequest request) {
        SampleGenre genre = request.genre() != null ? request.genre() : SampleGenre.CUSTOM;
        String query = (request.keyword() != null && !request.keyword().isBlank())
                ? request.keyword().trim()
                : genre.getDefaultQuery();
        int maxResults = request.maxResults() != null
                ? request.maxResults()
                : properties.getDefaultMaxResults();

        List<YoutubeApiClient.YoutubeVideoMeta> fetched = youtubeApiClient.searchAndFetchDetails(query, maxResults);

        int savedCount = 0;
        int skippedDuplicate = 0;
        int filteredOut = 0;
        List<SampleTrack> toSave = new ArrayList<>();

        for (YoutubeApiClient.YoutubeVideoMeta meta : fetched) {
            if (repository.existsByYoutubeVideoId(meta.videoId())) {
                skippedDuplicate++;
                continue;
            }
            if (!passesFilters(meta, request.maxViewCount(), request.minDurationSec(), request.maxDurationSec())) {
                filteredOut++;
                continue;
            }

            SampleTrack track = SampleTrack.builder()
                    .youtubeVideoId(meta.videoId())
                    .title(truncate(meta.title(), 300))
                    .channelTitle(truncate(meta.channelTitle(), 200))
                    .thumbnailUrl(truncate(meta.thumbnailUrl(), 500))
                    .genre(genre)
                    .queryTag(truncate(query, 150))
                    .durationSeconds(meta.durationSeconds())
                    .viewCount(meta.viewCount())
                    .publishedAt(meta.publishedAt())
                    .build();

            toSave.add(track);
            savedCount++;
        }

        if (!toSave.isEmpty()) {
            repository.saveAll(toSave);
        }

        return new CollectResponse(query, genre, fetched.size(), savedCount, skippedDuplicate, filteredOut);
    }

    private boolean passesFilters(
            YoutubeApiClient.YoutubeVideoMeta meta,
            Long maxViewCount,
            Integer minDurationSec,
            Integer maxDurationSec
    ) {
        if (maxViewCount != null && meta.viewCount() != null && meta.viewCount() > maxViewCount) {
            return false;
        }
        if (minDurationSec != null && meta.durationSeconds() != null && meta.durationSeconds() < minDurationSec) {
            return false;
        }
        if (maxDurationSec != null && meta.durationSeconds() != null && meta.durationSeconds() > maxDurationSec) {
            return false;
        }
        return true;
    }

    private String truncate(String value, int maxLen) {
        if (value == null || value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, maxLen);
    }
}
