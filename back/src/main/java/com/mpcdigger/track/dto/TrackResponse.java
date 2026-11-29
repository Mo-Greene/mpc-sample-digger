package com.mpcdigger.track.dto;

import com.mpcdigger.track.model.SampleGenre;
import com.mpcdigger.track.model.SampleTrack;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

/**
 * 샘플 트랙 응답 DTO.
 */
@Schema(description = "샘플 트랙 상세 응답")
public record TrackResponse(
        @Schema(description = "트랙 고유 ID", example = "1")
        Long id,

        @Schema(description = "YouTube 영상 ID", example = "HMnrl0tmd3k")
        String youtubeVideoId,

        @Schema(description = "영상 제목", example = "Bill Evans - Peace Piece (Vinyl Jazz Piano)")
        String title,

        @Schema(description = "YouTube 채널명", example = "Jazz Vinyl Archive")
        String channelTitle,

        @Schema(description = "썸네일 이미지 URL", example = "https://i.ytimg.com/vi/HMnrl0tmd3k/hqdefault.jpg")
        String thumbnailUrl,

        @Schema(description = "샘플 장르 코드", example = "JAZZ")
        SampleGenre genre,

        @Schema(description = "샘플 장르 표시명", example = "70s Jazz / Rhodes")
        String genreLabel,

        @Schema(description = "수집 시 사용된 검색 키워드 태그", example = "70s jazz piano rhodes vinyl rip")
        String queryTag,

        @Schema(description = "영상 길이 (초)", example = "402")
        Integer durationSeconds,

        @Schema(description = "YouTube 조회수", example = "18400")
        Long viewCount,

        @Schema(description = "조회수 기반 희귀도 배지 (ULTRA_RARE, RARE, DIG, CLASSIC, UNKNOWN)", example = "RARE")
        String rarityBadge,

        @Schema(description = "YouTube 영상 게시 시각")
        OffsetDateTime publishedAt,

        @Schema(description = "즐겨찾기 여부", example = "false")
        boolean favorite,

        @Schema(description = "스킵(제외) 여부", example = "false")
        boolean skipped,

        @Schema(description = "저장된 루프 시작 지점 A (초)", example = "12.0")
        Double loopStartSec,

        @Schema(description = "저장된 루프 종료 지점 B (초)", example = "28.0")
        Double loopEndSec,

        @Schema(description = "트랙 적재 시각")
        OffsetDateTime createdAt
) {
    /** 도메인 모델(SampleTrack)을 응답 DTO로 변환한다. */
    public static TrackResponse from(SampleTrack track) {
        return new TrackResponse(
                track.getId(),
                track.getYoutubeVideoId(),
                track.getTitle(),
                track.getChannelTitle(),
                track.getThumbnailUrl(),
                track.getGenre(),
                track.getGenre().getLabel(),
                track.getQueryTag(),
                track.getDurationSeconds(),
                track.getViewCount(),
                computeRarityBadge(track.getViewCount()),
                track.getPublishedAt(),
                track.isFavorite(),
                track.isSkipped(),
                track.getLoopStartSec(),
                track.getLoopEndSec(),
                track.getCreatedAt()
        );
    }

    private static String computeRarityBadge(Long viewCount) {
        if (viewCount == null) {
            return "UNKNOWN";
        }
        if (viewCount < 5_000) {
            return "ULTRA_RARE";
        }
        if (viewCount < 50_000) {
            return "RARE";
        }
        if (viewCount < 250_000) {
            return "DIG";
        }
        return "CLASSIC";
    }
}
