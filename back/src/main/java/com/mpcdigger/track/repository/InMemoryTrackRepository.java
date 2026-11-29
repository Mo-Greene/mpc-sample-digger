package com.mpcdigger.track.repository;

import com.mpcdigger.track.model.SampleGenre;
import com.mpcdigger.track.model.SampleTrack;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryTrackRepository implements TrackRepository {

    private final AtomicLong sequence = new AtomicLong(0);
    private final Map<Long, SampleTrack> store = new ConcurrentHashMap<>();
    private final Set<String> videoIds = ConcurrentHashMap.newKeySet();

    @Override
    public SampleTrack save(SampleTrack track) {
        if (track.getId() == null) {
            track.assignId(sequence.incrementAndGet());
        }
        store.put(track.getId(), track);
        if (track.getYoutubeVideoId() != null) {
            videoIds.add(track.getYoutubeVideoId());
        }
        return track;
    }

    @Override
    public List<SampleTrack> saveAll(List<SampleTrack> tracks) {
        return tracks.stream().map(this::save).toList();
    }

    @Override
    public Optional<SampleTrack> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public boolean existsByYoutubeVideoId(String youtubeVideoId) {
        return youtubeVideoId != null && videoIds.contains(youtubeVideoId);
    }

    @Override
    public List<SampleTrack> findFiltered(
            SampleGenre genre,
            Long maxViews,
            boolean favoriteOnly,
            boolean includeSkipped
    ) {
        return store.values().stream()
                .filter(t -> genre == null || t.getGenre() == genre)
                .filter(t -> maxViews == null || (t.getViewCount() != null && t.getViewCount() <= maxViews))
                .filter(t -> !favoriteOnly || t.isFavorite())
                .filter(t -> includeSkipped || !t.isSkipped())
                .sorted(Comparator.comparing(SampleTrack::getId, Comparator.reverseOrder()))
                .toList();
    }

    @Override
    public List<SampleTrack> findCandidatesForRandom(
            SampleGenre genre,
            Long maxViews,
            boolean favoriteOnly,
            Long excludeId
    ) {
        return store.values().stream()
                .filter(t -> !t.isSkipped())
                .filter(t -> genre == null || t.getGenre() == genre)
                .filter(t -> maxViews == null || (t.getViewCount() != null && t.getViewCount() <= maxViews))
                .filter(t -> !favoriteOnly || t.isFavorite())
                .filter(t -> excludeId == null || !excludeId.equals(t.getId()))
                .toList();
    }
}
