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
    ? `기본값: ${selectedPreset.defaultQuery}`
    : "예: 70s japanese jazz vinyl rip";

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
        maxResults: maxResults !== "" ? Number(maxResults) : 25
      };

      const data = await collectYoutubeTracks(payload);
      setResultMsg(
        `수집 완료! 검색 ${data.fetched}건 중 신규 저장 ${data.saved}건 (중복 ${data.skippedDuplicate}건, 필터 제외 ${data.filteredOut}건)`
      );
      await onCollected();
    } catch (err) {
      onError(err.message || "수집 요청 실패");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="modal" role="dialog" aria-modal="true">
      <div className="modal-card">
        <div className="modal-header">
          <h3>YouTube 희귀 샘플 수집</h3>
          <button type="button" className="btn btn-ghost" onClick={onClose}>
            ✕
          </button>
        </div>

        {!youtubeApiConfigured && (
          <div className="notice-box">
            <strong>YouTube API 키가 아직 설정되지 않았습니다.</strong>
            <p>
              환경변수 <code>YOUTUBE_API_KEY</code>를 설정한 뒤 서버를 실행하면 실시간 수집이
              가능합니다. (상세 방법은 README.md 참고)
            </p>
          </div>
        )}

        <form className="collect-form" onSubmit={handleSubmit}>
          <label>
            <span>장르 프리셋</span>
            <select value={genre} onChange={(e) => setGenre(e.target.value)}>
              {presets.map((p) => (
                <option key={p.genre} value={p.genre}>
                  {p.label}
                </option>
              ))}
            </select>
          </label>

          <label>
            <span>검색 키워드 (비우면 프리셋 기본값 사용)</span>
            <input
              type="text"
              value={keyword}
              placeholder={keywordPlaceholder}
              onChange={(e) => setKeyword(e.target.value)}
            />
          </label>

          <div className="form-grid-2">
            <label>
              <span>최대 조회수 (희귀도)</span>
              <input
                type="number"
                min="0"
                step="1000"
                value={maxViewCount}
                onChange={(e) => setMaxViewCount(e.target.value)}
              />
            </label>
            <label>
              <span>수집 건수 (최대 50)</span>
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
              <span>최소 길이 (초)</span>
              <input
                type="number"
                min="0"
                value={minDurationSec}
                onChange={(e) => setMinDurationSec(e.target.value)}
              />
            </label>
            <label>
              <span>최대 길이 (초)</span>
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
              취소
            </button>
            <button type="submit" className="btn btn-mpc" disabled={submitting}>
              {submitting ? "수집 중..." : "수집 실행"}
            </button>
          </div>
        </form>

        {resultMsg && <div className="result-msg">{resultMsg}</div>}
      </div>
    </div>
  );
}
