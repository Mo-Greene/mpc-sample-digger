package com.mpcdigger.youtube.controller;

import com.mpcdigger.track.model.SampleGenre;
import com.mpcdigger.youtube.dto.CollectRequest;
import com.mpcdigger.youtube.dto.CollectResponse;
import com.mpcdigger.youtube.dto.PresetsResponse;
import com.mpcdigger.youtube.service.YoutubeCollectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/**
 * YouTube Data API v3를 통한 희귀 샘플 수집 및 프리셋 조회 REST 컨트롤러.
 */
@Tag(name = "2. YouTube 수집 (Collect)", description = "장르 프리셋 조회 및 YouTube Data API v3 기반 희귀 샘플 수집 API")
@RestController
@RequestMapping("/api/collect")
@RequiredArgsConstructor
public class CollectController {

    private final YoutubeCollectService collectService;

    /**
     * 지원하는 장르 프리셋 목록과 서버의 YouTube API 키 설정 여부를 반환한다.
     */
    @Operation(summary = "장르 프리셋 및 API 키 상태 조회", description = "샘플 디깅에 사용할 장르 프리셋 목록과 YOUTUBE_API_KEY 설정 여부를 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/presets")
    public PresetsResponse getPresets() {
        List<PresetsResponse.GenrePreset> presets = Arrays.stream(SampleGenre.values())
                .map(g -> new PresetsResponse.GenrePreset(g.name(), g.getLabel(), g.getDefaultQuery()))
                .toList();
        return new PresetsResponse(collectService.isApiKeyConfigured(), presets);
    }

    /**
     * YouTube Data API v3로 영상을 검색하고 희귀도(조회수)·길이 필터를 통과한 트랙을 크레이트에 적재한다.
     */
    @Operation(summary = "YouTube 희귀 샘플 수집 실행", description = "장르 프리셋 또는 사용자 키워드로 YouTube를 검색해 중복·조회수·길이 필터링 후 크레이트에 저장합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "수집 완료"),
            @ApiResponse(responseCode = "400", description = "YOUTUBE_API_KEY 미설정 또는 요청 파라미터 오류")
    })
    @PostMapping
    public CollectResponse collect(@Valid @RequestBody CollectRequest request) {
        return collectService.collect(request);
    }
}
