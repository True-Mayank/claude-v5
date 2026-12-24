// gestures.js - Gesture Control System
"use strict";

import { $, clamp, LS, hud } from "./utils.js";

let lastSwipeAt = 0;

export function initGestures() {
  const enabled = LS.get("luxe_gestures", true);
  document.documentElement.classList.toggle("gestures-on", enabled);
  bindGestures($("#bigArt"), true);
  bindGestures($("#miniPlayer"), false);
  guardMiniClick();
}

function bindGestures(el, full) {
  if (!el) return;
  let s = null, lastTap = 0;
  el.addEventListener("pointerdown", e => { if (!LS.get("luxe_gestures", true) || (e.pointerType === "mouse" && e.button !== 0)) return; if (!full && e.target.closest("button, #miniSeekRing")) return; const r = el.getBoundingClientRect(); s = { x: e.clientX, y: e.clientY, t: Date.now(), mode: null, left: (e.clientX - r.left) < r.width / 2, h: r.height, start: 0 }; }, { passive: true });
  el.addEventListener("pointermove", e => { if (!s) return; const dx = e.clientX - s.x, dy = e.clientY - s.y; if (!s.mode) { if (Math.abs(dx) > 16 && Math.abs(dx) > Math.abs(dy) * 1.2) s.mode = "h"; else if (full && Math.abs(dy) > 16 && Math.abs(dy) > Math.abs(dx) * 1.2) { s.mode = s.left ? "bright" : "vol"; s.start = s.left ? window.LuxeAndroid?.getScreenBrightness?.() ?? 0.5 : window.LuxeAndroid?.getSystemVolume?.() ?? 1; } else return; try { el.setPointerCapture(e.pointerId); } catch {} } if (s.mode === "bright") window.LuxeAndroid?.setScreenBrightness?.(clamp(s.start - dy / (s.h * 0.8), 0.02, 1)); else if (s.mode === "vol") window.LuxeAndroid?.setSystemVolume?.(clamp(s.start - dy / (s.h * 0.8), 0, 1)); }, { passive: true });
  const finish = e => { if (!s) return; const dx = e.clientX - s.x, dy = e.clientY - s.y, dt = Date.now() - s.t, mode = s.mode; s = null; if (mode === "h") { lastSwipeAt = Date.now(); if (Math.abs(dx) > 56) { if (dx < 0) { hud("⏭", "Next song"); window.playNext?.(); } else { hud("⏮", "Previous song"); window.playPrevious?.(); } } return; } if (mode) return; if (full && dt < 300 && Math.hypot(dx, dy) < 10) { const now = Date.now(); if (now - lastTap < 320) { lastTap = 0; const wasPlaying = window.isPlayingNow?.(); window.togglePlayback?.(); hud(wasPlaying ? "⏸" : "▶", wasPlaying ? "Paused" : "Playing"); } else lastTap = now; } };
  el.addEventListener("pointerup", finish); el.addEventListener("pointercancel", () => { s = null; });
}

function guardMiniClick() {
  const mini = $("#miniPlayer"); if (!mini) return;
  mini.addEventListener("click", e => { if (Date.now() - lastSwipeAt < 450) { e.stopImmediatePropagation(); e.preventDefault(); } }, true);
}

function getVolume() { return window.LuxeAndroid?.getSystemVolume?.() ?? (audio?.volume ?? 1); }
function setVolume(v) { v = clamp(v, 0, 1); window.LuxeAndroid?.setSystemVolume?.(v); const slider = $("#volume"); if (slider) { slider.value = v; paintRange(slider); } hud(v <= 0.01 ? "🔇" : "🔊", "Volume " + Math.round(v * 100) + "%", v); }
function getBrightness() { return window.LuxeAndroid?.getScreenBrightness?.() ?? 0.5; }
function setBrightness(v) { if (!window.LuxeAndroid?.isNative?.()) { hud("☀", "Brightness is set by your phone in the browser"); return; } v = clamp(v, 0.02, 1); window.LuxeAndroid?.setScreenBrightness?.(v); hud("☀", "Brightness " + Math.round(v * 100) + "%", v); }