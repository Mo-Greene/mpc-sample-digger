package com.mpcdigger.track.repository;

import com.mpcdigger.track.model.SampleGenre;
import com.mpcdigger.track.model.SampleTrack;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryTrackRepositoryTest {

    @Test
    void startsEmptyAndFiltersByGenreAndMaxViews() {
        InMemoryTrackRepository repository = new InMemoryTrackRepository();
        assertThat(repository.findFiltered(null, null, false, false)).isEmpty();

        repository.saveAll(List.of(
                SampleTrack.builder().youtubeVideoId("v1").title("Rare Jazz").genre(SampleGenre.JAZZ).viewCount(3200L).build(),
                SampleTrack.builder().youtubeVideoId("v2").title("Popular Jazz").genre(SampleGenre.JAZZ).viewCount(40000L).build(),
                SampleTrack.builder().youtubeVideoId("v3").title("Rare Funk").genre(SampleGenre.SOUL_FUNK).viewCount(2500L).build()
        ));

        List<SampleTrack> ultraRareJazz = repository.findFiltered(SampleGenre.JAZZ, 5000L, false, false);
        assertThat(ultraRareJazz).hasSize(1);
        assertThat(ultraRareJazz.getFirst().getYoutubeVideoId()).isEqualTo("v1");

        List<SampleTrack> all = repository.findFiltered(null, null, false, false);
        assertThat(all)
                .extracting(SampleTrack::getYoutubeVideoId)
                .containsExactly("v3", "v2", "v1");
    }

    @Test
    void excludesSkippedAndSpecifiedIdInRandomCandidates() {
        InMemoryTrackRepository repository = new InMemoryTrackRepository();
        SampleTrack first = repository.save(SampleTrack.builder().youtubeVideoId("v1").title("T1").genre(SampleGenre.JAZZ).viewCount(1000L).build());
        SampleTrack second = repository.save(SampleTrack.builder().youtubeVideoId("v2").title("T2").genre(SampleGenre.JAZZ).viewCount(2000L).build());
        SampleTrack third = repository.save(SampleTrack.builder().youtubeVideoId("v3").title("T3").genre(SampleGenre.JAZZ).viewCount(3000L).build());
        first.toggleSkipped();

        List<SampleTrack> candidates = repository.findCandidatesForRandom(null, null, false, second.getId());
        assertThat(candidates)
                .extracting(SampleTrack::getId)
                .containsExactly(third.getId());
    }
}
