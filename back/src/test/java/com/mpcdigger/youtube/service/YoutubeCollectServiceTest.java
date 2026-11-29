package com.mpcdigger.youtube.service;

import com.mpcdigger.common.config.YoutubeApiProperties;
import com.mpcdigger.track.model.SampleGenre;
import com.mpcdigger.track.model.SampleTrack;
import com.mpcdigger.track.repository.InMemoryTrackRepository;
import com.mpcdigger.youtube.client.YoutubeApiClient;
import com.mpcdigger.youtube.dto.CollectRequest;
import com.mpcdigger.youtube.dto.CollectResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class YoutubeCollectServiceTest {

    @Mock
    private YoutubeApiClient youtubeApiClient;

    @Test
    void filtersDuplicatesViewsAndDurationBeforeSaving() {
        YoutubeApiProperties props = new YoutubeApiProperties();
        InMemoryTrackRepository repository = new InMemoryTrackRepository();
        repository.save(SampleTrack.builder()
                .youtubeVideoId("existing01")
                .title("Already Saved")
                .genre(SampleGenre.JAZZ)
                .viewCount(1000L)
                .build());
        YoutubeCollectService service = new YoutubeCollectService(youtubeApiClient, props, repository);

        when(youtubeApiClient.searchAndFetchDetails(anyString(), anyInt())).thenReturn(List.of(
                new YoutubeApiClient.YoutubeVideoMeta("existing01", "Duplicate Track", "Ch", null, 120, 1000L, OffsetDateTime.now()),
                new YoutubeApiClient.YoutubeVideoMeta("newRare01", "Rare Sample", "Ch", null, 180, 12000L, OffsetDateTime.now()),
                new YoutubeApiClient.YoutubeVideoMeta("tooPopular", "Too Many Views", "Ch", null, 180, 900000L, OffsetDateTime.now()),
                new YoutubeApiClient.YoutubeVideoMeta("tooShort", "Too Short", "Ch", null, 10, 1000L, OffsetDateTime.now())
        ));

        CollectResponse result = service.collect(new CollectRequest(
                SampleGenre.JAZZ,
                "70s jazz",
                50000L,
                30,
                600,
                10
        ));

        assertThat(result.fetched()).isEqualTo(4);
        assertThat(result.saved()).isEqualTo(1);
        assertThat(result.skippedDuplicate()).isEqualTo(1);
        assertThat(result.filteredOut()).isEqualTo(2);
        assertThat(repository.existsByYoutubeVideoId("newRare01")).isTrue();
    }
}
