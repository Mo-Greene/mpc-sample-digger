package com.mpcdigger.track.controller;

import com.mpcdigger.track.dto.LoopUpdateRequest;
import com.mpcdigger.track.dto.TrackResponse;
import com.mpcdigger.track.model.SampleGenre;
import com.mpcdigger.track.service.TrackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 샘플 트랙 조회, 랜덤 디깅 및 A-B 루프/즐겨찾기/스킵 상태를 관리하는 REST 컨트롤러.
 */
@Tag(name = "1. 샘플 트랙 (Tracks)", description = "샘플 크레이트 조회, 랜덤 디깅, 즐겨찾기, 스킵 및 A-B 루프 구간 저장 API")
@RestController
@RequestMapping("/api/tracks")
@RequiredArgsConstructor
public class TrackController {

    private final TrackService trackService;

    /**
     * 필터 조건에 맞는 샘플 트랙 목록을 최신순으로 조회한다.
     */
    @Operation(summary = "샘플 트랙 목록 조회", description = "장르, 최대 조회수(희귀도), 즐겨찾기 여부, 스킵 포함 여부로 크레이트 트랙을 필터링해 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    public List<TrackResponse> listTracks(
            @Parameter(description = "장르 필터 (미지정 시 전체 장르)")
            @RequestParam(required = false) SampleGenre genre,
            @Parameter(description = "최대 조회수 상한 (예: 5000=초희귀, 50000=희귀)")
            @RequestParam(required = false) Long maxViews,
            @Parameter(description = "즐겨찾기한 트랙만 조회할지 여부")
            @RequestParam(defaultValue = "false") boolean favoriteOnly,
            @Parameter(description = "스킵 처리된 트랙을 목록에 포함할지 여부")
            @RequestParam(defaultValue = "false") boolean includeSkipped
    ) {
        return trackService.findTracks(genre, maxViews, favoriteOnly, includeSkipped).stream()
                .map(TrackResponse::from)
                .toList();
    }

    /**
     * 필터 조건에 맞는 트랙 중 랜덤으로 1곡을 추천한다.
     */
    @Operation(summary = "랜덤 샘플 트랙 디깅", description = "스킵되지 않은 트랙 중 조건에 맞는 랜덤 1곡을 반환합니다. 후보가 없으면 204 No Content를 반환합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "랜덤 트랙 반환 성공"),
            @ApiResponse(responseCode = "204", description = "조건에 맞는 트랙 없음")
    })
    @GetMapping("/random")
    public ResponseEntity<TrackResponse> randomTrack(
            @Parameter(description = "장르 필터")
            @RequestParam(required = false) SampleGenre genre,
            @Parameter(description = "최대 조회수 상한")
            @RequestParam(required = false) Long maxViews,
            @Parameter(description = "즐겨찾기한 트랙에서만 뽑을지 여부")
            @RequestParam(defaultValue = "false") boolean favoriteOnly,
            @Parameter(description = "직전에 재생하던 트랙 ID (연속 중복 방지용)")
            @RequestParam(required = false) Long excludeId
    ) {
        return trackService.findRandomTrack(genre, maxViews, favoriteOnly, excludeId)
                .map(TrackResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * 지정한 트랙의 즐겨찾기 상태를 토글한다.
     */
    @Operation(summary = "트랙 즐겨찾기 토글", description = "지정한 트랙의 즐겨찾기(★) 상태를 ON/OFF 전환합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "변경 성공"),
            @ApiResponse(responseCode = "404", description = "트랙을 찾을 수 없음")
    })
    @PatchMapping("/{id}/favorite")
    public TrackResponse toggleFavorite(
            @Parameter(description = "트랙 ID", example = "1")
            @PathVariable Long id
    ) {
        return TrackResponse.from(trackService.toggleFavorite(id));
    }

    /**
     * 지정한 트랙의 스킵(제외) 상태를 토글한다.
     */
    @Operation(summary = "트랙 스킵 상태 토글", description = "지정한 트랙을 스킵 처리하여 기본 목록 및 랜덤 디깅 후보에서 제외하거나 복원합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "변경 성공"),
            @ApiResponse(responseCode = "404", description = "트랙을 찾을 수 없음")
    })
    @PatchMapping("/{id}/skip")
    public TrackResponse toggleSkip(
            @Parameter(description = "트랙 ID", example = "1")
            @PathVariable Long id
    ) {
        return TrackResponse.from(trackService.toggleSkip(id));
    }

    /**
     * 지정한 트랙의 A-B 루프 시작/종료 지점을 저장한다.
     */
    @Operation(summary = "A-B 루프 구간 저장", description = "MPC 샘플링용 A(시작) 및 B(종료) 루프 지점을 초 단위로 저장합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "루프 저장 성공"),
            @ApiResponse(responseCode = "400", description = "유효하지 않은 루프 구간 (음수 또는 B <= A)"),
            @ApiResponse(responseCode = "404", description = "트랙을 찾을 수 없음")
    })
    @PatchMapping("/{id}/loop")
    public TrackResponse updateLoop(
            @Parameter(description = "트랙 ID", example = "1")
            @PathVariable Long id,
            @RequestBody LoopUpdateRequest request
    ) {
        return TrackResponse.from(
                trackService.updateLoop(id, request.loopStartSec(), request.loopEndSec())
        );
    }
}
