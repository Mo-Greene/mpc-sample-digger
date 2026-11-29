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
  if (!res.ok) throw new Error("Failed to load presets.");
  return res.json();
}

export async function fetchTracks(filters) {
  const query = buildFilterParams(filters);
  const res = await fetch(`/api/tracks${query ? `?${query}` : ""}`);
  if (!res.ok) throw new Error("Failed to load tracks.");
  return res.json();
}

export async function fetchRandomTrack(filters, excludeId) {
  const query = buildFilterParams(filters, { excludeId });
  const res = await fetch(`/api/tracks/random${query ? `?${query}` : ""}`);
  if (res.status === 204) return null;
  if (!res.ok) throw new Error("Failed to load random track.");
  return res.json();
}

export async function updateTrackLoop(trackId, loopStartSec, loopEndSec) {
  const res = await fetch(`/api/tracks/${trackId}/loop`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ loopStartSec, loopEndSec })
  });
  const data = await res.json();
  if (!res.ok) throw new Error(data.message || "Failed to save loop.");
  return data;
}

export async function toggleTrackFavorite(trackId) {
  const res = await fetch(`/api/tracks/${trackId}/favorite`, { method: "PATCH" });
  if (!res.ok) throw new Error("Failed to update favorite.");
  return res.json();
}

export async function skipTrack(trackId) {
  const res = await fetch(`/api/tracks/${trackId}/skip`, { method: "PATCH" });
  if (!res.ok) throw new Error("Failed to skip track.");
}

export async function collectYoutubeTracks(payload) {
  const res = await fetch("/api/collect", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });
  const data = await res.json();
  if (!res.ok) throw new Error(data.message || "Collection request failed.");
  return data;
}
