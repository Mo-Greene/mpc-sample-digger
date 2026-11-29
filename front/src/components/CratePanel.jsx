import { useEffect, useRef } from "react";
import { formatDuration, formatViews } from "../utils/format.js";

export default function CratePanel({ tracks, currentTrackId, onSelectTrack }) {
  const activeRowRef = useRef(null);

  useEffect(() => {
    if (activeRowRef.current) {
      activeRowRef.current.scrollIntoView({ block: "nearest", behavior: "smooth" });
    }
  }, [currentTrackId]);

  return (
    <aside className="crate-panel">
      <div className="crate-header">
        <h3>
          SAMPLES <span className="count-text">{tracks.length}</span>
        </h3>
        <span className="shortcut-hint">Space Play · R Random · ←/→ Prev/Next</span>
      </div>

      <div className="track-list">
        {tracks.length === 0 ? (
          <p className="empty-state">No samples yet.</p>
        ) : (
          tracks.map((track) => {
            const isActive = currentTrackId === track.id;

            return (
              <button
                key={track.id}
                ref={isActive ? activeRowRef : null}
                type="button"
                className={`track-row${isActive ? " active" : ""}`}
                onClick={() => onSelectTrack(track)}
              >
                <img
                  className="track-thumb"
                  src={track.thumbnailUrl || ""}
                  alt=""
                  loading="lazy"
                />
                <div className="track-row-body">
                  <div className="track-row-title">
                    {track.favorite && <span className="fav-mark">★</span>}
                    {track.title}
                  </div>
                  <div className="track-row-sub">
                    <span>{track.genreLabel}</span>
                    <span>·</span>
                    <span>{formatViews(track.viewCount)}</span>
                    <span>·</span>
                    <span>{formatDuration(track.durationSeconds)}</span>
                  </div>
                </div>
              </button>
            );
          })
        )}
      </div>
    </aside>
  );
}
