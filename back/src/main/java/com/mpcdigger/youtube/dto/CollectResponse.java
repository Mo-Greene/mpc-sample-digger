package com.mpcdigger.youtube.dto;

import com.mpcdigger.track.model.SampleGenre;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * YouTube 샘플 수집 결과 응답 DTO.
 */
@Schema(description = "YouTube 샘플 수집 결과 응답")
public record CollectResponse(
        @Schema(description = "실제 YouTube 검색에 사용된 키워드", example = "70s jazz piano rhodes vinyl rip")
        String query,

        @Schema(description = "저장된 장르 코드", example = "JAZZ")
        SampleGenre genre,

        @Schema(description = "YouTube API에서 조회된 전체 건수", example = "25")
        int fetched,

        @Schema(description = "필터를 통과해 신규 저장된 건수", example = "12")
        int saved,

        @Schema(description = "이미 존재하여 건너뛴 중복 건수", example = "3")
        int skippedDuplicate,

        @Schema(description = "조회수·길이 필터 조건으로 제외된 건수", example = "10")
        int filteredOut
) {
}
