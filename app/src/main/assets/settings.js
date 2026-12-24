// settings.js - Settings Panel Logic
"use strict";

import { $, $$, LS, paintRange, openOverlay, closeOverlay } from "./utils.js";

const SETTINGS = {
  crossfade: { enabled: false, duration: 4 },
  gestures: true,
  dynamicArt: false,
  playingOrder: "consecutive",
  repeatMode: 0,
  volume: 0.85,
  keepScreenOn: false,
};

export function initSettings() {
  loadSettings();
  bindSettingsControls();
}

function loadSettings() {
  SETTINGS.crossfade.enabled = LS.get("luxe_crossfade_on", false);
  SETTINGS.crossfade.duration = LS.get("luxe_crossfade_sec", 4);
  SETTINGS.gestures = LS.get("luxe_gestures", true);
  SETTINGS.dynamicArt = LS.get("luxe_dyn_art", false);
  SETTINGS.playingOrder = LS.get("luxe_playing_order", "consecutive");
  SETTINGS.repeatMode = LS.get("luxe_repeat_mode", 0);
  SETTINGS.volume = LS.get("luxe_volume", 0.85);
  SETTINGS.keepScreenOn = LS.get("luxe_keep_screen_on", false);
  syncSettingsUI();
}

function syncSettingsUI() {
  const cfSwitch = $("#cfSwitch"), cfRange = $("#cfSeconds"), cfLabel = $("#cfLabel");
  if (cfSwitch && cfRange) { cfSwitch.checked = SETTINGS.crossfade.enabled; cfRange.value = SETTINGS.crossfade.duration; paintRange(cfRange); cfRange.disabled = !SETTINGS.crossfade.enabled; cfLabel.textContent = SETTINGS.crossfade.duration + " s"; }
  const gesture = $("#gestureSwitch"); if (gesture) gesture.checked = SETTINGS.gestures;
  const dyn = $("#dynArtSwitch"); if (dyn) dyn.checked = SETTINGS.dynamicArt;
  const vol = $("#volume"); if (vol) { vol.value = SETTINGS.volume; paintRange(vol); }
  const keepOn = $("#keepScreenOnSwitch"); if (keepOn) keepOn.checked = SETTINGS.keepScreenOn;
  updateRepeatButton(); updateShuffleButton();
}

function bindSettingsControls() {
  const cfSwitch = $("#cfSwitch"), cfRange = $("#cfSeconds"), cfLabel = $("#cfLabel");
  if (cfSwitch) cfSwitch.addEventListener("change", () => { SETTINGS.crossfade.enabled = cfSwitch.checked; LS.set("luxe_crossfade_on", SETTINGS.crossfade.enabled); syncSettingsUI(); pushSettings(); });
  if (cfRange) cfRange.addEventListener("input", () => { SETTINGS.crossfade.duration = +cfRange.value; LS.set("luxe_crossfade_sec", SETTINGS.crossfade.duration); cfLabel.textContent = SETTINGS.crossfade.duration + " s"; paintRange(cfRange); pushSettings(); });
  
  const gesture = $("#gestureSwitch"); if (gesture) gesture.addEventListener("change", () => { SETTINGS.gestures = gesture.checked; LS.set("luxe_gestures", SETTINGS.gestures); document.documentElement.classList.toggle("gestures-on", SETTINGS.gestures); });
  const dyn = $("#dynArtSwitch"); if (dyn) dyn.addEventListener("change", () => { SETTINGS.dynamicArt = dyn.checked; LS.set("luxe_dyn_art", SETTINGS.dynamicArt); document.documentElement.dataset.dynamicColors = SETTINGS.dynamicArt; });
  
  const vol = $("#volume"); if (vol) vol.addEventListener("input", () => { SETTINGS.volume = +vol.value; LS.set("luxe_volume", SETTINGS.volume); paintRange(vol); window.LuxeAndroid?.setSystemVolume?.(SETTINGS.volume); });
  const keepOn = $("#keepScreenOnSwitch"); if (keepOn) keepOn.addEventListener("change", () => { SETTINGS.keepScreenOn = keepOn.checked; LS.set("luxe_keep_screen_on", SETTINGS.keepScreenOn); window.LuxeAndroid?.keepScreenOn?.(SETTINGS.keepScreenOn); });
  
  // Repeat/Shuffle
  $("#repeatBtn")?.addEventListener("click", cycleRepeat);
  $("#shuffleBtn")?.addEventListener("click", toggleShuffle);
  
  // Crossfade note
  const cfNote = $("#cfNote");
  if (cfNote) cfNote.textContent = window.LuxeAndroid?.isNative?.() ? "The end of one song fades out while the next fades in." : "Crossfade plays in the Android app. A browser plays songs one after another.";
}

function cycleRepeat() { SETTINGS.repeatMode = (SETTINGS.repeatMode + 1) % 3; LS.set("luxe_repeat_mode", SETTINGS.repeatMode); window.LuxeAndroid?.nativeSetRepeat?.(SETTINGS.repeatMode === 1); updateRepeatButton(); }
function toggleShuffle() { SETTINGS.playingOrder = SETTINGS.playingOrder === "consecutive" ? "random" : "consecutive"; LS.set("luxe_playing_order", SETTINGS.playingOrder); window.LuxeAndroid?.nativeSetShuffle?.(SETTINGS.playingOrder === "random"); updateShuffleButton(); }

function updateRepeatButton() { const btn = $("#repeatBtn"); if (!btn) return; const modes = ["off", "one", "all"]; btn.textContent = modes[SETTINGS.repeatMode] === "off" ? "↻" : modes[SETTINGS.repeatMode] === "one" ? "↻1" : "↻"; btn.classList.toggle("active", SETTINGS.repeatMode !== 0); btn.title = ["Repeat Off", "Repeat One", "Repeat All"][SETTINGS.repeatMode]; }
function updateShuffleButton() { const btn = $("#shuffleBtn"); if (!btn) return; btn.classList.toggle("active", SETTINGS.playingOrder === "random"); btn.title = SETTINGS.playingOrder === "random" ? "Shuffle On" : "Shuffle Off"; }

function pushSettings() { window.LuxeAndroid?.nativeSetEffects?.(JSON.stringify({ crossfadeMs: SETTINGS.crossfade.enabled ? SETTINGS.crossfade.duration * 1000 : 0 })); }