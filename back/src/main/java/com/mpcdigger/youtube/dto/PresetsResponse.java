package com.mpcdigger.youtube.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * 장르 프리셋 목록 및 YouTube API 키 설정 여부 응답 DTO.
 */
@Schema(description = "장르 프리셋 및 YouTube API 연동 상태 응답")
public record PresetsResponse(
        @Schema(description = "서버에 YOUTUBE_API_KEY가 설정되어 있는지 여부", example = "true")
        boolean youtubeApiConfigured,

        @Schema(description = "지원하는 샘플 디깅 장르 프리셋 목록")
        List<GenrePreset> presets
) {
    /** 개별 장르 프리셋 정보. */
    @Schema(description = "개별 장르 프리셋 정보")
    public record GenrePreset(
            @Schema(description = "장르 코드", example = "JAZZ")
            String genre,

            @Schema(description = "장르 표시명", example = "70s Jazz / Rhodes")
            String label,

            @Schema(description = "기본 YouTube 검색어", example = "70s jazz piano rhodes vinyl rip")
            String defaultQuery
    ) {
    }
}
