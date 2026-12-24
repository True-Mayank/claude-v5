// player.js - Player Core Logic
"use strict";

import { $, $$, LS, esc, formatTime, clamp, paintRange, toast } from "./utils.js";
import { currentQueue, queuePosition, current, repeat, songs, currentPlaylistId, updatePlayer, updatePlayerArtwork, setPlayButtonState } from "./library.js";

export let luxeNativePlaying = false;
export let luxeNativePosition = 0;
export let luxeNativeDuration = 0;
export let luxeNativeCurrentId = '';
export let luxeProgressSeeking = false;
export let luxeObjectUrl = '';
export let luxeActivePlaylistId = null;

const audio = $("#audio");

export function initPlayer() {
  bindPlayerControls();
  bindProgressControls();
  bindVolumeControl();
  setupAudioEvents();
  window.LuxeAndroidNativeState = handleNativeState;
}

function bindPlayerControls() {
  $("#miniPlay")?.addEventListener("click", e => { e.stopPropagation(); togglePlayback(); });
  $("#bigPlay")?.addEventListener("click", togglePlayback);
  $("#nextBtn")?.addEventListener("click", playNext);
  $("#prevBtn")?.addEventListener("click", playPrevious);
  $("#repeatBtn")?.addEventListener("click", cycleRepeat);
  $("#shuffleBtn")?.addEventListener("click", toggleShuffle);
  $("#miniPrevious")?.addEventListener("click", e => { e.preventDefault(); e.stopPropagation(); playPrevious(); });
  $("#miniNext")?.addEventListener("click", e => { e.preventDefault(); e.stopPropagation(); playNext(); });
  $("#miniSeekRing")?.addEventListener("click", e => { e.stopPropagation(); seekMiniFromPointer(e); });
  $("#miniSeekRing")?.addEventListener("keydown", handleMiniSeekKeydown);
  $("#miniPlayer")?.addEventListener("click", e => { if (e.target.closest("#miniPlay, #miniPrevious, #miniNext, #miniSeekRing")) return; openOverlay("#playerModal"); });
}

function bindProgressControls() {
  $("#progress")?.addEventListener("pointerdown", () => { luxeProgressSeeking = true; });
  $("#progress")?.addEventListener("touchstart", () => { luxeProgressSeeking = true; }, { passive: true });
  $("#progress")?.addEventListener("input", e => { const value = clamp(+e.target.value / 100, 0, 1); const duration = window.LuxeAndroid?.isNative?.() ? luxeNativeDuration : (audio?.duration || 0); const preview = value * duration; if ($("#currentTime")) $("#currentTime").textContent = formatTime(preview); e.target.style.setProperty("--range-progress", `${value * 100}%`); });
  const commit = e => { const value = clamp(+e.target.value / 100, 0, 1); if (window.LuxeAndroid?.isNative?.() && window.LuxeAndroid.nativeSeek && luxeNativeDuration > 0) window.LuxeAndroid.nativeSeek(Math.round(value * luxeNativeDuration * 1000)); else if (audio?.duration) audio.currentTime = value * audio.duration; luxeProgressSeeking = false; };
  $("#progress")?.addEventListener("change", commit);
  $("#progress")?.addEventListener("pointerup", commit);
  $("#progress")?.addEventListener("touchend", commit, { passive: true });
}

function bindVolumeControl() {
  $("#volume")?.addEventListener("input", e => { if (audio) audio.volume = +e.target.value; paintRange(e.target); });
}

function setupAudioEvents() {
  if (!audio) return;
  audio.addEventListener("play", () => setPlayButtonState(true));
  audio.addEventListener("pause", () => setPlayButtonState(false));
  audio.addEventListener("loadedmetadata", () => { if ($("#duration")) $("#duration").textContent = formatTime(audio.duration); });
  audio.addEventListener("timeupdate", () => { if ($("#currentTime")) $("#currentTime").textContent = formatTime(audio.currentTime); if ($("#duration")) $("#duration").textContent = formatTime(audio.duration); if ($("#progress") && audio.duration) $("#progress").value = (audio.currentTime / audio.duration) * 100; updateMiniProgress(audio.currentTime, audio.duration); });
  audio.addEventListener("ended", () => { if (queuePosition + 1 < currentQueue.length) playNext(); else if (repeat) startQueue(currentQueue, 0); else setPlayButtonState(false); });
  audio.addEventListener("error", () => { if (!window.LuxeAndroid?.isNative?.() && audio.src) toast("This audio file could not be decoded. Try another format."); });
}

function handleNativeState(state) {
  if (typeof state === "string") { try { state = JSON.parse(state); } catch { return; } }
  if (!state) return;
  luxeNativePlaying = !!state.playing; luxeNativePosition = (state.position || 0) / 1000; luxeNativeDuration = (state.duration || 0) / 1000; luxeNativeCurrentId = state.id || "";
  const matched = songs.find(s => s.id === state.id); if (matched) { current = songs.indexOf(matched); const qi = currentQueue.findIndex(s => s.id === matched.id); if (qi >= 0) queuePosition = qi; updatePlayer(); }
  setPlayButtonState(luxeNativePlaying);
  if (!luxeProgressSeeking) { if ($("#currentTime")) $("#currentTime").textContent = formatTime(luxeNativePosition); if ($("#progress") && luxeNativeDuration) $("#progress").value = (luxeNativePosition / luxeNativeDuration) * 100; }
  if ($("#duration")) $("#duration").textContent = formatTime(luxeNativeDuration);
  updateMiniProgress(luxeNativePosition, luxeNativeDuration);
  if (state.title) $("#miniPlayer")?.classList.remove("hidden");
}

function togglePlayback() {
  if (!currentQueue.length) { const list = window.getCurrentVisibleQueue?.(); if (list?.length) window.startQueue?.(list, 0); return; }
  if (window.LuxeAndroid?.isNative?.()) { if (luxeNativePlaying && window.LuxeAndroid.nativePause) window.LuxeAndroid.nativePause(); else if (window.LuxeAndroid.nativePlay) window.LuxeAndroid.nativePlay(); } else if (audio) { if (audio.paused) audio.play().catch(err => console.error(err)); else audio.pause(); }
}

function playNext() { if (!currentQueue.length) return; if (LS.get("luxe_playing_order") === "random" && currentQueue.length > 1 && queuePosition >= 0) { const upcoming = currentQueue.slice(queuePosition + 1); if (upcoming.length) { shuffleArray(upcoming); currentQueue.splice(queuePosition + 1, currentQueue.length - queuePosition - 1, ...upcoming); } } if (queuePosition + 1 < currentQueue.length) window.startQueue?.(currentQueue, queuePosition + 1); else if (repeat) { if (LS.get("luxe_playing_order") === "random" && currentQueue.length > 1) shuffleArray(currentQueue); window.startQueue?.(currentQueue, 0); } }

function playPrevious() { if (!currentQueue.length) return; if (!window.LuxeAndroid?.isNative?.() && audio && audio.currentTime > 3) { audio.currentTime = 0; return; } window.startQueue?.(currentQueue, Math.max(0, queuePosition - 1)); }

function cycleRepeat() { repeat = !repeat; $("#repeatBtn")?.classList.toggle("active", repeat); if (window.LuxeAndroid?.nativeSetRepeat) window.LuxeAndroid.nativeSetRepeat(repeat); }

function toggleShuffle() { if (currentQueue.length > 1) { const currentSong = currentQueue[queuePosition]; if (!currentQueueBase.length) currentQueueBase = [...currentQueue]; shuffleArray(currentQueue); queuePosition = currentQueue.findIndex(s => s.id === currentSong?.id); if (window.LuxeAndroid?.isNative?.() && window.LuxeAndroid.nativePlayQueue) { const nq = currentQueue.filter(s => s.nativeUrl).map(s => ({ id: s.id, title: s.title, artist: s.artist, url: s.nativeUrl })); window.LuxeAndroid.nativePlayQueue(JSON.stringify(nq), Math.max(0, nq.findIndex(s => s.id === currentSong?.id)), repeat); } updatePlayer(); } }

function seekMiniFromPointer(e) { const ring = $("#miniSeekRing"); if (!ring) return; const rect = ring.getBoundingClientRect(), cx = rect.left + rect.width/2, cy = rect.top + rect.height/2; let angle = Math.atan2(e.clientY - cy, e.clientX - cx) * 180/Math.PI + 90; if (angle < 0) angle += 360; const pct = angle/360, duration = window.LuxeAndroid?.isNative?.() ? luxeNativeDuration : (audio?.duration || 0); if (!duration) return; if (window.LuxeAndroid?.isNative?.() && window.LuxeAndroid.nativeSeek) window.LuxeAndroid.nativeSeek(Math.round(pct * duration * 1000)); else if (audio) audio.currentTime = pct * duration; updateMiniProgress(pct * duration, duration); }

function handleMiniSeekKeydown(e) { const d = window.LuxeAndroid?.isNative?.() ? luxeNativeDuration : (audio?.duration || 0), p = window.LuxeAndroid?.isNative?.() ? luxeNativePosition : (audio?.currentTime || 0); if (!d) return; if (e.key === "ArrowRight" || e.key === "ArrowUp") { e.preventDefault(); const n = Math.min(d, p + 5); if (window.LuxeAndroid?.isNative?.() && window.LuxeAndroid.nativeSeek) window.LuxeAndroid.nativeSeek(Math.round(n * 1000)); else if (audio) audio.currentTime = n; } else if (e.key === "ArrowLeft" || e.key === "ArrowDown") { e.preventDefault(); const n = Math.max(0, p - 5); if (window.LuxeAndroid?.isNative?.() && window.LuxeAndroid.nativeSeek) window.LuxeAndroid.nativeSeek(Math.round(n * 1000)); else if (audio) audio.currentTime = n; } updateMiniProgress(n, d); }

function updateMiniProgress(position, duration) { const circle = $("#miniProgressCircle"), ring = $("#miniSeekRing"); const pct = duration > 0 ? clamp(position / duration, 0, 1) : 0; if (circle) circle.style.strokeDashoffset = String(182.21 * (1 - pct)); if (ring) ring.setAttribute("aria-valuenow", String(Math.round(pct * 100))); }

export function isPlayingNow() { if (window.LuxeAndroid?.isNative?.()) return !!luxeNativePlaying; return !!(audio && !audio.paused); }
export function currentSong() { return (currentQueue[queuePosition]) || (songs[current]) || null; }