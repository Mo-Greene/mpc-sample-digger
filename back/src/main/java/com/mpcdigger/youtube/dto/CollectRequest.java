package com.mpcdigger.youtube.dto;

import com.mpcdigger.track.model.SampleGenre;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * YouTube 희귀 샘플 수집 요청 DTO.
 */
@Schema(description = "YouTube 희귀 샘플 수집 요청")
public record CollectRequest(
        @Schema(description = "수집 대상 장르 프리셋 (미지정 시 CUSTOM)", example = "JAZZ")
        SampleGenre genre,

        @Schema(description = "직접 입력 검색 키워드 (비워두면 장르 프리셋 기본 검색어 사용)", example = "70s japanese jazz vinyl rip")
        String keyword,

        @Schema(description = "최대 조회수 상한 필터 (초과 영상 제외)", example = "50000")
        @Min(0) Long maxViewCount,

        @Schema(description = "최소 영상 길이 필터 (초)", example = "30")
        @Min(0) Integer minDurationSec,

        @Schema(description = "최대 영상 길이 필터 (초)", example = "600")
        @Min(1) Integer maxDurationSec,

        @Schema(description = "YouTube 검색 요청 건수 (1~50)", example = "25")
        @Min(1) @Max(50) Integer maxResults
) {
}
