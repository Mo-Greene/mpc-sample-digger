package com.mpcdigger.track.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 샘플 디깅 장르 프리셋.
 */
@Getter
@RequiredArgsConstructor
@Schema(description = "샘플 디깅 장르 프리셋")
public enum SampleGenre {

    JAZZ("70s Jazz / Rhodes", "70s jazz piano rhodes vinyl rip"),
    SOUL_FUNK("Soul & Funk", "70s rare soul funk sample vinyl"),
    RARE_GROOVE("Rare Groove", "rare groove vinyl rip sample"),
    JAPANESE("Japanese Jazz / City Pop", "japanese jazz fusion 70s 80s vinyl"),
    LIBRARY_MUSIC("Vintage Library Music", "70s italian library music vinyl"),
    DRUM_BREAK("Drum Breaks", "vintage drum break beat sample vinyl"),
    CINEMATIC("Cinematic / OST", "70s film soundtrack sample vintage"),
    CUSTOM("Custom Dig", "vintage vinyl sample");

    /** 화면 표시용 장르 이름 */
    private final String label;

    /** YouTube 수집 시 기본으로 사용하는 검색 키워드 */
    private final String defaultQuery;
}
