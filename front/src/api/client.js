function buildFilterParams(filters, extra = {}) {
  const params = new URLSearchParams();
  if (filters.genre) params.set("genre", filters.genre);
  if (filters.maxViews) params.set("maxViews", filters.maxViews);
  if (filters.favoriteOnly) params.set("favoriteOnly", "true");
  Object.entries(extra).forEach(([key, value]) => {
    if (value != null && value !== "") {
      params.set(key, String(value));
    }
  });
  return params.toString();
}

export async function fetchPresets() {
  const res = await fetch("/api/collect/presets");
  if (!res.ok) throw new Error("프리셋을 불러오지 못했습니다.");
  return res.json();
}

export async function fetchTracks(filters) {
  const query = buildFilterParams(filters);
  const res = await fetch(`/api/tracks${query ? `?${query}` : ""}`);
  if (!res.ok) throw new Error("트랙 목록을 불러오지 못했습니다.");
  return res.json();
}

export async function fetchRandomTrack(filters, excludeId) {
  const query = buildFilterParams(filters, { excludeId });
  const res = await fetch(`/api/tracks/random${query ? `?${query}` : ""}`);
  if (res.status === 204) return null;
  if (!res.ok) throw new Error("랜덤 트랙을 불러오지 못했습니다.");
  return res.json();
}

export async function updateTrackLoop(trackId, loopStartSec, loopEndSec) {
  const res = await fetch(`/api/tracks/${trackId}/loop`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ loopStartSec, loopEndSec })
  });
  const data = await res.json();
  if (!res.ok) throw new Error(data.message || "루프 저장 실패");
  return data;
}

export async function toggleTrackFavorite(trackId) {
  const res = await fetch(`/api/tracks/${trackId}/favorite`, { method: "PATCH" });
  if (!res.ok) throw new Error("즐겨찾기 변경에 실패했습니다.");
  return res.json();
}

export async function skipTrack(trackId) {
  const res = await fetch(`/api/tracks/${trackId}/skip`, { method: "PATCH" });
  if (!res.ok) throw new Error("트랙 스킵에 실패했습니다.");
}

export async function collectYoutubeTracks(payload) {
  const res = await fetch("/api/collect", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });
  const data = await res.json();
  if (!res.ok) throw new Error(data.message || "수집 요청 실패");
  return data;
}
