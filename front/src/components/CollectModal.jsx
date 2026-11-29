import { useEffect, useState } from "react";
import { collectYoutubeTracks } from "../api/client.js";

export default function CollectModal({
  open,
  presets,
  youtubeApiConfigured,
  onClose,
  onCollected,
  onError
}) {
  const [genre, setGenre] = useState("");
  const [keyword, setKeyword] = useState("");
  const [maxViewCount, setMaxViewCount] = useState("50000");
  const [maxResults, setMaxResults] = useState("50");
  const [minDurationSec, setMinDurationSec] = useState("30");
  const [maxDurationSec, setMaxDurationSec] = useState("600");
  const [submitting, setSubmitting] = useState(false);
  const [resultMsg, setResultMsg] = useState("");

  useEffect(() => {
    if (!genre && presets.length > 0) {
      setGenre(presets[0].genre);
    }
  }, [presets, genre]);

  useEffect(() => {
    if (open) {
      setResultMsg("");
    }
  }, [open]);

  if (!open) return null;

  const selectedPreset = presets.find((p) => p.genre === genre);
  const keywordPlaceholder = selectedPreset
    ? `Default: ${selectedPreset.defaultQuery}`
    : "e.g. 70s japanese jazz vinyl rip";

  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitting(true);
    setResultMsg("");

    try {
      const payload = {
        genre,
        keyword: keyword.trim() || null,
        maxViewCount: maxViewCount !== "" ? Number(maxViewCount) : null,
        minDurationSec: minDurationSec !== "" ? Number(minDurationSec) : null,
        maxDurationSec: maxDurationSec !== "" ? Number(maxDurationSec) : null,
        maxResults: maxResults !== "" ? Number(maxResults) : 50
      };

      const data = await collectYoutubeTracks(payload);
      setResultMsg(
        `Collected ${data.saved} new tracks out of ${data.fetched} fetched (${data.skippedDuplicate} duplicates, ${data.filteredOut} filtered).`
      );
      await onCollected();
    } catch (err) {
      onError(err.message || "Collection request failed.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="modal" role="dialog" aria-modal="true">
      <div className="modal-card">
        <div className="modal-header">
          <h3>Collect YouTube Samples</h3>
          <button type="button" className="btn btn-ghost" onClick={onClose}>
            ✕
          </button>
        </div>

        {!youtubeApiConfigured && (
          <div className="notice-box">
            <strong>YouTube API key is not configured.</strong>
            <p>
              Set <code>YOUTUBE_API_KEY</code> in <code>back/.env.dev</code> and restart the
              backend with the <code>dev</code> profile.
            </p>
          </div>
        )}

        <form className="collect-form" onSubmit={handleSubmit}>
          <label>
            <span>Genre Preset</span>
            <select value={genre} onChange={(e) => setGenre(e.target.value)}>
              {presets.map((p) => (
                <option key={p.genre} value={p.genre}>
                  {p.label}
                </option>
              ))}
            </select>
          </label>

          <label>
            <span>Search Keyword (leave blank for preset default)</span>
            <input
              type="text"
              value={keyword}
              placeholder={keywordPlaceholder}
              onChange={(e) => setKeyword(e.target.value)}
            />
          </label>

          <div className="form-grid-2">
            <label>
              <span>Max Views (Rarity)</span>
              <input
                type="number"
                min="0"
                step="1000"
                value={maxViewCount}
                onChange={(e) => setMaxViewCount(e.target.value)}
              />
            </label>
            <label>
              <span>Max Results (1–50)</span>
              <input
                type="number"
                min="1"
                max="50"
                value={maxResults}
                onChange={(e) => setMaxResults(e.target.value)}
              />
            </label>
          </div>

          <div className="form-grid-2">
            <label>
              <span>Min Duration (sec)</span>
              <input
                type="number"
                min="0"
                value={minDurationSec}
                onChange={(e) => setMinDurationSec(e.target.value)}
              />
            </label>
            <label>
              <span>Max Duration (sec)</span>
              <input
                type="number"
                min="10"
                value={maxDurationSec}
                onChange={(e) => setMaxDurationSec(e.target.value)}
              />
            </label>
          </div>

          <div className="modal-actions">
            <button type="button" className="btn btn-ghost" onClick={onClose}>
              Cancel
            </button>
            <button type="submit" className="btn btn-mpc" disabled={submitting}>
              {submitting ? "Collecting..." : "Collect"}
            </button>
          </div>
        </form>

        {resultMsg && <div className="result-msg">{resultMsg}</div>}
      </div>
    </div>
  );
}
