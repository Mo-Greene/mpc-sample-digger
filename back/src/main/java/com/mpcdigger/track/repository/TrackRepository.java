package com.mpcdigger.track.repository;

import com.mpcdigger.track.model.SampleGenre;
import com.mpcdigger.track.model.SampleTrack;

import java.util.List;
import java.util.Optional;

public interface TrackRepository {

    SampleTrack save(SampleTrack track);

    List<SampleTrack> saveAll(List<SampleTrack> tracks);

    Optional<SampleTrack> findById(Long id);

    boolean existsByYoutubeVideoId(String youtubeVideoId);

    List<SampleTrack> findFiltered(
            SampleGenre genre,
            Long maxViews,
            boolean favoriteOnly,
            boolean includeSkipped
    );

    List<SampleTrack> findCandidatesForRandom(
            SampleGenre genre,
            Long maxViews,
            boolean favoriteOnly,
            Long excludeId
    );
}
