import { formatTime, formatViews } from "../utils/format.js";

const PLAYBACK_RATES = [0.5, 0.75, 0.85, 1, 1.15, 1.25, 1.5];
const JUMP_PERCENTS = [
  { label: "25%", ratio: 0.25 },
  { label: "50%", ratio: 0.5 },
  { label: "75%", ratio: 0.75 }
];

export default function DeckPanel({
  playerContainerRef,
  currentTrack,
  currentTime,
  duration,
  cues,
  activePad,
  bpm,
  playbackRate,
  onTriggerCue,
  onClearCue,
  onClearAllCues,
  onSeekRelative,
  onSeekRatio,
  onTapTempo,
  onResetBpm,
  onChangeRate,
  onToggleFavorite,
  onSkip
}) {
  const hasTrack = Boolean(currentTrack);
  const hasAnyCue = cues.some((c) => c != null);

  return (
    <section className="deck-panel">
      <div className="player-frame">
        <div id="ytPlayer" ref={playerContainerRef} />
        {!hasTrack && (
          <div className="player-placeholder">
            <p>Select a track or press <kbd>R</kbd></p>
          </div>
        )}
      </div>

      <div className="track-header">
        <div className="track-meta">
          <h2>{currentTrack?.title || "No track loaded"}</h2>
          <p className="meta-line">
            {hasTrack ? (
              <>
                <span>{currentTrack.channelTitle || "-"}</span>
                <span className="dot">·</span>
                <span>{currentTrack.genreLabel}</span>
                <span className="dot">·</span>
                <span>{formatViews(currentTrack.viewCount)} views</span>
              </>
            ) : (
              <span>-</span>
            )}
          </p>
        </div>

        <div className="track-actions">
          <button
            type="button"
            className={`btn btn-secondary${currentTrack?.favorite ? " is-fav" : ""}`}
            disabled={!hasTrack}
            title="Favorite (F)"
            onClick={onToggleFavorite}
          >
            {currentTrack?.favorite ? "★ Saved" : "☆ Save"}
          </button>
          <button
            type="button"
            className="btn btn-secondary"
            disabled={!hasTrack}
            title="Skip & next random (S)"
            onClick={onSkip}
          >
            Skip
          </button>
        </div>
      </div>

      <div className="dig-deck">
        <div className="deck-bar">
          <div className="time-readout">
            <span>{formatTime(currentTime)}</span>
            <span className="time-sep">/</span>
            <span className="time-total">{formatTime(duration)}</span>
          </div>

          <div className="quick-jump">
            <button
              type="button"
              className="btn btn-mini"
              disabled={!hasTrack}
              title="Back 10s (Shift + ←)"
              onClick={() => onSeekRelative(-10)}
            >
              -10s
            </button>
            <button
              type="button"
              className="btn btn-mini"
              disabled={!hasTrack}
              title="Forward 10s (Shift + →)"
              onClick={() => onSeekRelative(10)}
            >
              +10s
            </button>
            <span className="inline-divider" />
            {JUMP_PERCENTS.map((item) => (
              <button
                key={item.label}
                type="button"
                className="btn btn-mini"
                disabled={!hasTrack || duration <= 0}
                onClick={() => onSeekRatio(item.ratio)}
              >
                {item.label}
              </button>
            ))}
          </div>

          <div className="bpm-group">
            <button
              type="button"
              className="btn btn-secondary btn-tap"
              title="Tap tempo (T)"
              onClick={onTapTempo}
            >
              TAP <kbd>T</kbd>
            </button>
            <span className={`bpm-readout${bpm ? " active" : ""}`}>
              {bpm ? `${bpm} BPM` : "-- BPM"}
            </span>
            {bpm && (
              <button
                type="button"
                className="btn btn-ghost btn-xs"
                title="Reset BPM"
                onClick={onResetBpm}
              >
                ✕
              </button>
            )}
          </div>
        </div>

        <div className="cue-section">
          <div className="cue-header">
            <span className="field-label">CUE PADS</span>
            {hasAnyCue && (
              <button
                type="button"
                className="btn btn-ghost btn-xs"
                onClick={onClearAllCues}
              >
                Clear
              </button>
            )}
          </div>

          <div className="cue-grid">
            {cues.map((sec, idx) => {
              const assigned = sec != null;
              const isHit = activePad === idx;
              return (
                <div key={idx} className={`cue-pad-wrap${assigned ? " assigned" : ""}`}>
                  <button
                    type="button"
                    className={`btn cue-pad${assigned ? " assigned" : ""}${isHit ? " is-hit" : ""}`}
                    disabled={!hasTrack}
                    onClick={() => onTriggerCue(idx)}
                  >
                    <span className="cue-pad-top">
                      <span className="cue-pad-name">
                        <span className="pad-led" />
                        PAD {idx + 1}
                      </span>
                      <kbd>{idx + 1}</kbd>
                    </span>
                    <span className="cue-pad-time">
                      {assigned ? formatTime(sec) : "—"}
                    </span>
                  </button>
                  {assigned && (
                    <button
                      type="button"
                      className="cue-clear-btn"
                      title={`Clear PAD ${idx + 1}`}
                      onClick={() => onClearCue(idx)}
                    >
                      ✕
                    </button>
                  )}
                </div>
              );
            })}
          </div>
        </div>

        <div className="speed-row">
          <span className="field-label">SPEED</span>
          <div className="speed-buttons">
            {PLAYBACK_RATES.map((rate) => (
              <button
                key={rate}
                type="button"
                className={`btn btn-speed${playbackRate === rate ? " active" : ""}`}
                onClick={() => onChangeRate(rate)}
              >
                {rate === 1 ? "1.0x" : `${rate}x`}
              </button>
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}
