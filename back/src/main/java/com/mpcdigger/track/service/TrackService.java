package com.mpcdigger.track.service;

import com.mpcdigger.track.model.SampleGenre;
import com.mpcdigger.track.model.SampleTrack;
import com.mpcdigger.track.repository.TrackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class TrackService {

    private final TrackRepository repository;

    public List<SampleTrack> findTracks(
            SampleGenre genre,
            Long maxViews,
            boolean favoriteOnly,
            boolean includeSkipped
    ) {
        return repository.findFiltered(genre, maxViews, favoriteOnly, includeSkipped);
    }

    public Optional<SampleTrack> findRandomTrack(
            SampleGenre genre,
            Long maxViews,
            boolean favoriteOnly,
            Long excludeId
    ) {
        List<SampleTrack> candidates = repository.findCandidatesForRandom(genre, maxViews, favoriteOnly, excludeId);
        if (candidates.isEmpty() && excludeId != null) {
            candidates = repository.findCandidatesForRandom(genre, maxViews, favoriteOnly, null);
        }
        if (candidates.isEmpty()) {
            return Optional.empty();
        }
        int idx = ThreadLocalRandom.current().nextInt(candidates.size());
        return Optional.of(candidates.get(idx));
    }

    public SampleTrack toggleFavorite(Long id) {
        SampleTrack track = getByIdOrThrow(id);
        track.toggleFavorite();
        return track;
    }

    public SampleTrack toggleSkip(Long id) {
        SampleTrack track = getByIdOrThrow(id);
        track.toggleSkipped();
        return track;
    }

    public SampleTrack updateLoop(Long id, Double startSec, Double endSec) {
        if (startSec != null && startSec < 0) {
            throw new IllegalArgumentException("루프 시작 지점(A)은 0초 이상이어야 합니다.");
        }
        if (endSec != null && endSec < 0) {
            throw new IllegalArgumentException("루프 종료 지점(B)은 0초 이상이어야 합니다.");
        }
        if (startSec != null && endSec != null && endSec <= startSec) {
            throw new IllegalArgumentException("루프 종료 지점(B)은 시작 지점(A)보다 커야 합니다.");
        }
        SampleTrack track = getByIdOrThrow(id);
        track.updateLoop(startSec, endSec);
        return track;
    }

    private SampleTrack getByIdOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("트랙을 찾을 수 없습니다. id=" + id));
    }
}
