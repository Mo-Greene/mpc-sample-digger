package com.mpcdigger.track.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * A-B 루프 구간 저장 요청 DTO.
 */
@Schema(description = "A-B 루프 구간 수정 요청")
public record LoopUpdateRequest(
        @Schema(description = "루프 시작 지점(A, 초 단위). 초기화 시 null", example = "12.5")
        Double loopStartSec,

        @Schema(description = "루프 종료 지점(B, 초 단위). A보다 커야 하며 초기화 시 null", example = "28.0")
        Double loopEndSec
) {
}
