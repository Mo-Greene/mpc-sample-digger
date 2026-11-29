import { useCallback, useEffect, useRef, useState } from "react";
import {
  fetchPresets,
  fetchRandomTrack,
  fetchTracks,
  skipTrack,
  toggleTrackFavorite
} from "./api/client.js";
import TopBar from "./components/TopBar.jsx";
import DeckPanel from "./components/DeckPanel.jsx";
import CratePanel from "./components/CratePanel.jsx";
import CollectModal from "./components/CollectModal.jsx";
import { formatTime } from "./utils/format.js";

const EMPTY_CUES = [null, null, null, null];

export default function App() {
  const [presets, setPresets] = useState([]);
  const [youtubeApiConfigured, setYoutubeApiConfigured] = useState(true);
  const [filters, setFilters] = useState({
    genre: "",
    maxViews: "",
    favoriteOnly: false
  });
  const [tracks, setTracks] = useState([]);
  const [currentTrack, setCurrentTrack] = useState(null);

  const [currentTime, setCurrentTime] = useState(0);
  const [duration, setDuration] = useState(0);
  const [cueMap, setCueMap] = useState({});
  const [bpm, setBpm] = useState(null);
  const [playbackRate, setPlaybackRate] = useState(1);

  const [collectOpen, setCollectOpen] = useState(false);
  const [toastMsg, setToastMsg] = useState("");
  const [activePad, setActivePad] = useState(null);
  const [theme, setTheme] = useState(() => localStorage.getItem("mpc-digger-theme") || "dark");

  useEffect(() => {
    document.documentElement.dataset.theme = theme;
    localStorage.setItem("mpc-digger-theme", theme);
  }, [theme]);

  const playerContainerRef = useRef(null);
  const playerRef = useRef(null);
  const playerReadyRef = useRef(false);
  const pendingVideoIdRef = useRef(null);
  const playbackRateRef = useRef(playbackRate);
  const tapTimesRef = useRef([]);
  const toastTimerRef = useRef(null);
  const padTimerRef = useRef(null);

  const historyRef = useRef([]);
  const historyIdxRef = useRef(-1);
  const onEndedRef = useRef(null);
  const onErrorRef = useRef(null);
  const consecutiveErrorRef = useRef(0);

  playbackRateRef.current = playbackRate;

  const currentCues = currentTrack ? cueMap[currentTrack.id] || EMPTY_CUES : EMPTY_CUES;

  const showToast = useCallback((msg) => {
    setToastMsg(msg);
    if (toastTimerRef.current) {
      clearTimeout(toastTimerRef.current);
    }
    toastTimerRef.current = setTimeout(() => {
      setToastMsg("");
    }, 2400);
  }, []);

  const loadVideoOnPlayer = useCallback((videoId) => {
    const player = playerRef.current;
    if (playerReadyRef.current && player && typeof player.loadVideoById === "function") {
      player.loadVideoById(videoId);
      setTimeout(() => {
        if (playerRef.current && typeof playerRef.current.setPlaybackRate === "function") {
          playerRef.current.setPlaybackRate(playbackRateRef.current);
        }
      }, 400);
    } else {
      pendingVideoIdRef.current = videoId;
    }
  }, []);

  useEffect(() => {
    let cancelled = false;
    let pollTimer = null;

    function createPlayer() {
      if (cancelled || playerRef.current || !window.YT?.Player || !playerContainerRef.current) {
        return;
      }
      const container = playerContainerRef.current;
      container.innerHTML = "";
      const target = document.createElement("div");
      container.appendChild(target);

      playerRef.current = new window.YT.Player(target, {
        height: "100%",
        width: "100%",
        playerVars: {
          rel: 0,
          modestbranding: 1,
          playsinline: 1
        },
        events: {
          onReady: () => {
            if (cancelled) return;
            playerReadyRef.current = true;
            if (pendingVideoIdRef.current) {
              const videoId = pendingVideoIdRef.current;
              pendingVideoIdRef.current = null;
              loadVideoOnPlayer(videoId);
            }
          },
          onStateChange: (event) => {
            if (cancelled) return;
            const YTState = window.YT?.PlayerState;
            if (!YTState) return;
            if (event.data === YTState.PLAYING) {
              consecutiveErrorRef.current = 0;
            } else if (event.data === YTState.ENDED && typeof onEndedRef.current === "function") {
              onEndedRef.current();
            }
          },
          onError: (event) => {
            if (cancelled) return;
            if (typeof onErrorRef.current === "function") {
              onErrorRef.current(event.data);
            }
          }
        }
      });
    }

    if (window.YT?.Player) {
      createPlayer();
    } else {
      const prevReady = window.onYouTubeIframeAPIReady;
      window.onYouTubeIframeAPIReady = () => {
        if (typeof prevReady === "function") prevReady();
        createPlayer();
      };
    }

    pollTimer = setInterval(() => {
      const player = playerRef.current;
      if (!playerReadyRef.current || !player || typeof player.getCurrentTime !== "function") {
        return;
      }
      setCurrentTime(player.getCurrentTime() || 0);
      setDuration(player.getDuration() || 0);
    }, 100);

    return () => {
      cancelled = true;
      clearInterval(pollTimer);
      playerReadyRef.current = false;
      if (playerRef.current && typeof playerRef.current.destroy === "function") {
        playerRef.current.destroy();
      }
      playerRef.current = null;
      if (playerContainerRef.current) {
        playerContainerRef.current.innerHTML = "";
      }
    };
  }, [loadVideoOnPlayer]);

  useEffect(() => {
    fetchPresets()
      .then((data) => {
        setPresets(data.presets || []);
        setYoutubeApiConfigured(Boolean(data.youtubeApiConfigured));
      })
      .catch((err) => showToast(err.message));
  }, [showToast]);

  const reloadTracks = useCallback(
    async (activeFilters = filters) => {
      try {
        const data = await fetchTracks(activeFilters);
        setTracks(data);
      } catch (err) {
        showToast(err.message);
      }
    },
    [filters, showToast]
  );

  useEffect(() => {
    reloadTracks(filters);
  }, [filters, reloadTracks]);

  const playTrack = useCallback(
    (track, pushHistory = true) => {
      if (pushHistory) {
        const currentAtIdx = historyRef.current[historyIdxRef.current];
        if (!currentAtIdx || currentAtIdx.id !== track.id) {
          const nextHistory = historyRef.current.slice(0, historyIdxRef.current + 1);
          nextHistory.push(track);
          historyRef.current = nextHistory;
          historyIdxRef.current = nextHistory.length - 1;
        }
      }
      setCurrentTrack(track);
      tapTimesRef.current = [];
      setBpm(null);
      loadVideoOnPlayer(track.youtubeVideoId);
    },
    [loadVideoOnPlayer]
  );

  const selectTrack = useCallback(
    (track) => {
      playTrack(track, true);
    },
    [playTrack]
  );

  const handleRandomDig = useCallback(async () => {
    try {
      const track = await fetchRandomTrack(filters, currentTrack?.id);
      if (!track) {
        showToast("No matching tracks found.");
        return;
      }
      playTrack(track, true);
    } catch (err) {
      showToast(err.message);
    }
  }, [filters, currentTrack?.id, playTrack, showToast]);

  const handlePrevTrack = useCallback(() => {
    if (historyIdxRef.current > 0) {
      historyIdxRef.current -= 1;
      playTrack(historyRef.current[historyIdxRef.current], false);
      return;
    }
    if (tracks.length === 0) {
      showToast("No tracks available.");
      return;
    }
    const idx = currentTrack ? tracks.findIndex((t) => t.id === currentTrack.id) : 0;
    const prevIdx = idx <= 0 ? tracks.length - 1 : idx - 1;
    playTrack(tracks[prevIdx], true);
  }, [tracks, currentTrack, playTrack, showToast]);

  const handleNextTrack = useCallback(() => {
    if (historyIdxRef.current >= 0 && historyIdxRef.current < historyRef.current.length - 1) {
      historyIdxRef.current += 1;
      playTrack(historyRef.current[historyIdxRef.current], false);
      return;
    }
    if (tracks.length === 0) {
      showToast("No tracks available.");
      return;
    }
    const idx = currentTrack ? tracks.findIndex((t) => t.id === currentTrack.id) : -1;
    const nextIdx = (idx + 1) % tracks.length;
    playTrack(tracks[nextIdx], true);
  }, [tracks, currentTrack, playTrack, showToast]);

  onEndedRef.current = handleNextTrack;
  onErrorRef.current = (code) => {
    consecutiveErrorRef.current += 1;
    if (consecutiveErrorRef.current > 5) {
      showToast(`Video unavailable (error ${code}). Please select another track.`);
      return;
    }
    showToast("Embed disabled on this video. Skipping to next track.");
    setTimeout(() => {
      if (typeof onEndedRef.current === "function") {
        onEndedRef.current();
      }
    }, 600);
  };

  const handleSeekRelative = useCallback((deltaSec) => {
    const player = playerRef.current;
    if (!playerReadyRef.current || !player || typeof player.getCurrentTime !== "function") {
      return;
    }
    const cur = player.getCurrentTime() || 0;
    const dur = player.getDuration() || 0;
    const next = Math.max(0, dur > 0 ? Math.min(dur - 0.5, cur + deltaSec) : cur + deltaSec);
    player.seekTo(next, true);
  }, []);

  const handleSeekRatio = useCallback((ratio) => {
    const player = playerRef.current;
    if (!playerReadyRef.current || !player || typeof player.getDuration !== "function") {
      return;
    }
    const dur = player.getDuration() || 0;
    if (dur <= 0) return;
    player.seekTo(dur * ratio, true);
    player.playVideo();
  }, []);

  const flashPad = useCallback((index) => {
    setActivePad(index);
    if (padTimerRef.current) {
      clearTimeout(padTimerRef.current);
    }
    padTimerRef.current = setTimeout(() => {
      setActivePad(null);
    }, 200);
  }, []);

  const handleTriggerCue = useCallback(
    (index) => {
      if (!currentTrack) return;
      const player = playerRef.current;
      if (!playerReadyRef.current || !player || typeof player.getCurrentTime !== "function") {
        return;
      }

      flashPad(index);

      const trackCues = cueMap[currentTrack.id] || EMPTY_CUES;
      const existing = trackCues[index];

      if (existing != null) {
        player.seekTo(existing, true);
        player.playVideo();
        return;
      }

      const now = Number((player.getCurrentTime() || 0).toFixed(1));
      const nextCues = [...trackCues];
      nextCues[index] = now;
      setCueMap((prev) => ({ ...prev, [currentTrack.id]: nextCues }));
      showToast(`PAD ${index + 1} set: ${formatTime(now)}`);
    },
    [currentTrack, cueMap, flashPad, showToast]
  );

  const handleClearCue = useCallback(
    (index) => {
      if (!currentTrack) return;
      setCueMap((prev) => {
        const nextCues = [...(prev[currentTrack.id] || EMPTY_CUES)];
        nextCues[index] = null;
        return { ...prev, [currentTrack.id]: nextCues };
      });
    },
    [currentTrack]
  );

  const handleClearAllCues = useCallback(() => {
    if (!currentTrack) return;
    setCueMap((prev) => ({ ...prev, [currentTrack.id]: [...EMPTY_CUES] }));
    showToast("Cue pads cleared.");
  }, [currentTrack, showToast]);

  const handleTapTempo = useCallback(() => {
    const now = performance.now();
    const taps = tapTimesRef.current;

    if (taps.length > 0 && now - taps[taps.length - 1] > 2200) {
      tapTimesRef.current = [now];
      setBpm(null);
      return;
    }

    taps.push(now);
    if (taps.length > 8) {
      taps.shift();
    }

    if (taps.length >= 2) {
      let sum = 0;
      for (let i = 1; i < taps.length; i++) {
        sum += taps[i] - taps[i - 1];
      }
      const avgMs = sum / (taps.length - 1);
      if (avgMs > 0) {
        setBpm(Math.round(60000 / avgMs));
      }
    }
  }, []);

  const handleResetBpm = useCallback(() => {
    tapTimesRef.current = [];
    setBpm(null);
  }, []);

  const handleTogglePlayPause = useCallback(() => {
    const player = playerRef.current;
    if (!playerReadyRef.current || !player || typeof player.getPlayerState !== "function") {
      return;
    }
    const YTState = window.YT?.PlayerState;
    if (YTState && player.getPlayerState() === YTState.PLAYING) {
      player.pauseVideo();
    } else {
      player.playVideo();
    }
  }, []);

  const handleChangeRate = useCallback((rate) => {
    setPlaybackRate(rate);
    if (playerReadyRef.current && playerRef.current && typeof playerRef.current.setPlaybackRate === "function") {
      playerRef.current.setPlaybackRate(rate);
    }
  }, []);

  const handleToggleFavorite = useCallback(async () => {
    if (!currentTrack) return;
    try {
      const updated = await toggleTrackFavorite(currentTrack.id);
      setCurrentTrack(updated);
      await reloadTracks();
      showToast(updated.favorite ? "Added to favorites." : "Removed from favorites.");
    } catch (err) {
      showToast(err.message);
    }
  }, [currentTrack, reloadTracks, showToast]);

  const handleSkip = useCallback(async () => {
    if (!currentTrack) return;
    try {
      await skipTrack(currentTrack.id);
      showToast("Track skipped.");
      await reloadTracks();
      const nextTrack = await fetchRandomTrack(filters, currentTrack.id);
      if (nextTrack) {
        playTrack(nextTrack, true);
      } else {
        showToast("No matching tracks found.");
      }
    } catch (err) {
      showToast(err.message);
    }
  }, [currentTrack, filters, reloadTracks, playTrack, showToast]);

  useEffect(() => {
    function onKeyDown(e) {
      const tag = document.activeElement?.tagName;
      if (tag && ["INPUT", "TEXTAREA", "SELECT"].includes(tag)) {
        return;
      }
      if (e.code === "Space") {
        e.preventDefault();
        handleTogglePlayPause();
      } else if (e.key.toLowerCase() === "r") {
        handleRandomDig();
      } else if (e.key === "ArrowLeft") {
        e.preventDefault();
        if (e.shiftKey) {
          handleSeekRelative(-10);
        } else {
          handlePrevTrack();
        }
      } else if (e.key === "ArrowRight") {
        e.preventDefault();
        if (e.shiftKey) {
          handleSeekRelative(10);
        } else {
          handleNextTrack();
        }
      } else if (["1", "2", "3", "4"].includes(e.key)) {
        const idx = Number(e.key) - 1;
        if (e.shiftKey) {
          handleClearCue(idx);
        } else {
          handleTriggerCue(idx);
        }
      } else if (e.key.toLowerCase() === "t") {
        handleTapTempo();
      } else if (e.key.toLowerCase() === "f") {
        handleToggleFavorite();
      } else if (e.key.toLowerCase() === "s") {
        handleSkip();
      }
    }

    document.addEventListener("keydown", onKeyDown);
    return () => document.removeEventListener("keydown", onKeyDown);
  }, [
    handleTogglePlayPause,
    handleRandomDig,
    handlePrevTrack,
    handleNextTrack,
    handleTriggerCue,
    handleClearCue,
    handleTapTempo,
    handleSeekRelative,
    handleToggleFavorite,
    handleSkip
  ]);

  return (
    <>
      <TopBar
        presets={presets}
        filters={filters}
        theme={theme}
        onToggleTheme={() => setTheme((prev) => (prev === "dark" ? "light" : "dark"))}
        onFilterChange={(patch) => setFilters((prev) => ({ ...prev, ...patch }))}
        onOpenCollect={() => setCollectOpen(true)}
        onRandomDig={handleRandomDig}
      />

      <main className="workspace">
        <DeckPanel
          playerContainerRef={playerContainerRef}
          currentTrack={currentTrack}
          currentTime={currentTime}
          duration={duration}
          cues={currentCues}
          activePad={activePad}
          bpm={bpm}
          playbackRate={playbackRate}
          onTriggerCue={handleTriggerCue}
          onClearCue={handleClearCue}
          onClearAllCues={handleClearAllCues}
          onSeekRelative={handleSeekRelative}
          onSeekRatio={handleSeekRatio}
          onTapTempo={handleTapTempo}
          onResetBpm={handleResetBpm}
          onChangeRate={handleChangeRate}
          onToggleFavorite={handleToggleFavorite}
          onSkip={handleSkip}
        />

        <CratePanel
          tracks={tracks}
          currentTrackId={currentTrack?.id ?? null}
          onSelectTrack={selectTrack}
        />
      </main>

      <CollectModal
        open={collectOpen}
        presets={presets}
        youtubeApiConfigured={youtubeApiConfigured}
        onClose={() => setCollectOpen(false)}
        onCollected={() => reloadTracks()}
        onError={showToast}
      />

      {toastMsg && <div className="toast">{toastMsg}</div>}
    </>
  );
}
