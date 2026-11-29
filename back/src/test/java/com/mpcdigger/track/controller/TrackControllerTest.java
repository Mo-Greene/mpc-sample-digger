package com.mpcdigger.track.controller;

import com.mpcdigger.track.model.SampleGenre;
import com.mpcdigger.track.model.SampleTrack;
import com.mpcdigger.track.service.TrackService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TrackController.class)
class TrackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TrackService trackService;

    @Test
    void listTracks_returnsTrackResponses() throws Exception {
        SampleTrack track = SampleTrack.builder()
                .id(1L)
                .youtubeVideoId("abc123")
                .title("70s Dusty Jazz")
                .genre(SampleGenre.JAZZ)
                .viewCount(4500L)
                .build();

        when(trackService.findTracks(any(), any(), anyBoolean(), anyBoolean()))
                .thenReturn(List.of(track));

        mockMvc.perform(get("/api/tracks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].youtubeVideoId").value("abc123"))
                .andExpect(jsonPath("$[0].rarityBadge").value("ULTRA_RARE"));
    }

    @Test
    void randomTrack_returns204WhenEmpty() throws Exception {
        when(trackService.findRandomTrack(any(), any(), anyBoolean(), any()))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/tracks/random"))
                .andExpect(status().isNoContent());
    }

    @Test
    void updateLoop_returns400OnInvalidRange() throws Exception {
        when(trackService.updateLoop(1L, 30.0, 10.0))
                .thenThrow(new IllegalArgumentException("루프 종료 지점(B)은 시작 지점(A)보다 커야 합니다."));

        mockMvc.perform(patch("/api/tracks/1/loop")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loopStartSec\":30.0,\"loopEndSec\":10.0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
