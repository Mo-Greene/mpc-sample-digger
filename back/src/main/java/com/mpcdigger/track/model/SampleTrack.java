package com.mpcdigger.track.model;

import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
public class SampleTrack {

    private Long id;
    private final String youtubeVideoId;
    private final String title;
    private final String channelTitle;
    private final String thumbnailUrl;
    private final SampleGenre genre;
    private final String queryTag;
    private final Integer durationSeconds;
    private final Long viewCount;
    private final OffsetDateTime publishedAt;
    private boolean favorite;
    private boolean skipped;
    private Double loopStartSec;
    private Double loopEndSec;
    private final OffsetDateTime createdAt;

    @Builder
    public SampleTrack(
            Long id,
            String youtubeVideoId,
            String title,
            String channelTitle,
            String thumbnailUrl,
            SampleGenre genre,
            String queryTag,
            Integer durationSeconds,
            Long viewCount,
            OffsetDateTime publishedAt,
            boolean favorite,
            boolean skipped,
            Double loopStartSec,
            Double loopEndSec,
            OffsetDateTime createdAt
    ) {
        this.id = id;
        this.youtubeVideoId = youtubeVideoId;
        this.title = title;
        this.channelTitle = channelTitle;
        this.thumbnailUrl = thumbnailUrl;
        this.genre = genre != null ? genre : SampleGenre.CUSTOM;
        this.queryTag = queryTag;
        this.durationSeconds = durationSeconds;
        this.viewCount = viewCount;
        this.publishedAt = publishedAt;
        this.favorite = favorite;
        this.skipped = skipped;
        this.loopStartSec = loopStartSec;
        this.loopEndSec = loopEndSec;
        this.createdAt = createdAt != null ? createdAt : OffsetDateTime.now();
    }

    public void assignId(Long id) {
        this.id = id;
    }

    public void toggleFavorite() {
        this.favorite = !this.favorite;
    }

    public void toggleSkipped() {
        this.skipped = !this.skipped;
    }

    public void updateLoop(Double startSec, Double endSec) {
        this.loopStartSec = startSec;
        this.loopEndSec = endSec;
    }
}
