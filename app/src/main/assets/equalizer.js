// equalizer.js - 10-Band Equalizer
"use strict";

import { $, clamp, paintRange, LS } from "./utils.js";

const EQ_PRESETS = [
  { name: "Flat", bands: [0,0,0,0,0,0,0,0,0,0] },
  { name: "Bass Boost", bands: [6,4,2,1,0,-1,-2,-3,-4,-5] },
  { name: "Treble Boost", bands: [-5,-4,-3,-2,-1,0,1,2,4,6] },
  { name: "Vocal", bands: [-3,-2,-1,0,2,4,3,1,-1,-2] },
  { name: "Rock", bands: [4,2,0,-2,-4,-4,-2,0,2,4] },
  { name: "Electronic", bands: [5,3,1,-1,-2,-2,-1,1,3,5] },
  { name: "Classical", bands: [2,1,0,-1,-2,-2,-1,0,1,2] },
  { name: "Pop", bands: [3,2,1,0,-1,-2,-2,-1,1,3] },
];

let eq = { enabled: false, bands: new Array(10).fill(0), preset: "Flat" };

export function initEqualizer() {
  eq = LS.get("luxe_eq", { enabled: false, bands: new Array(10).fill(0), preset: "Flat" });
  bindEqualizerControls();
  renderEqualizer();
}

export function getEqualizerState() { return { ...eq }; }

export function setEqualizerBands(bands) { eq.bands = bands.map(b => clamp(b, -12, 12)); renderEqualizer(); pushEqualizer(); }
export function setEqualizerPreset(name) { const p = EQ_PRESETS.find(p => p.name === name); if (p) { eq.bands = [...p.bands]; eq.preset = name; renderEqualizer(); pushEqualizer(); } }
export function toggleEqualizer(enabled) { eq.enabled = enabled; renderEqualizer(); pushEqualizer(); }

function renderEqualizer() {
  const container = $("#eqBands"); if (!container) return;
  const freqs = [31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000];
  container.innerHTML = freqs.map((freq, i) => `
    <div class="eq-band">
      <input type="range" min="-12" max="12" step="1" value="${eq.bands[i]}" data-band="${i}" ${!eq.enabled ? "disabled" : ""}>
      <span class="eq-freq">${freq >= 1000 ? (freq/1000) + "k" : freq + "Hz"}</span>
      <span class="eq-gain">${eq.bands[i] > 0 ? "+" : ""}${eq.bands[i]} dB</span>
    </div>
  `).join("");
  $("#eqPreset")?.textContent = eq.preset;
  $("#eqEnable")?.checked = eq.enabled;
  container.querySelectorAll("input[type=range]").forEach(input => {
    input.addEventListener("input", e => { const i = +e.target.dataset.band; eq.bands[i] = +e.target.value; renderEqualizer(); pushEqualizer(); });
    paintRange(input);
  });
}

function pushEqualizer() { LS.set("luxe_eq", eq); window.LuxeAndroid?.nativeSetEffects?.(JSON.stringify({ eq })); }

function bindEqualizerControls() {
  $("#eqEnable")?.addEventListener("change", e => toggleEqualizer(e.target.checked));
  $("#eqPreset")?.addEventListener("click", () => { /* show preset picker */ });
}