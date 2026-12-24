// visualizer.js - Full-Screen Visualizer
"use strict";

import { $, reducedMotion, clamp } from "./utils.js";

const VIZ_STYLES = ["bars", "wave", "circle"];
const VIZ_LABELS = { bars: "Bars", wave: "Wave", circle: "Circle" };

const viz = {
  open: false, raf: 0, style: "bars",
  bars: new Float32Array(32), target: new Float32Array(32),
  lastNative: 0, analyser: null, fftBuf: null, uiTimer: 0, frame: 0,
  colors: null, colorsAt: 0, canvas: null, ctx: null
};

export function initVisualizer() {
  viz.canvas = $("#vizCanvas");
  viz.ctx = viz.canvas?.getContext("2d");
  bindVisualizerControls();
}

window.LuxeVisualizerFrame = function(levels) {
  if (!Array.isArray(levels)) return;
  for (let i = 0; i < 32; i++) viz.target[i] = clamp((levels[i] || 0) / 100, 0, 1);
  viz.lastNative = performance.now();
};

function vizColors() {
  const now = performance.now();
  if (viz.colors && now - viz.colorsAt < 800) return viz.colors;
  const cs = getComputedStyle(document.documentElement);
  const dyn = document.documentElement.classList.contains("dyn-art-on");
  viz.colors = {
    a: (dyn ? cs.getPropertyValue("--dyn-a") : cs.getPropertyValue("--accent")).trim() || "#D7B56D",
    b: (dyn ? cs.getPropertyValue("--dyn-b") : cs.getPropertyValue("--accent2")).trim() || "#F2D79C"
  };
  viz.colorsAt = now;
  return viz.colors;
}

function browserBars() {
  if (!viz.analyser || !viz.fftBuf) return null;
  viz.analyser.getByteFrequencyData(viz.fftBuf);
  const n = viz.fftBuf.length, out = new Float32Array(32);
  for (let b = 0; b < 32; b++) {
    const from = Math.floor(Math.pow(n - 1, b / 32)), to = Math.max(from + 1, Math.floor(Math.pow(n - 1, (b + 1) / 32)));
    let peak = 0; for (let k = from; k < to && k < n; k++) peak = Math.max(peak, viz.fftBuf[k]);
    out[b] = Math.sqrt(peak / 255);
  }
  return out;
}

function simulatedBars(t) {
  const out = new Float32Array(32), playing = window.isPlayingNow?.() ?? false;
  for (let i = 0; i < 32; i++) {
    if (!playing) { out[i] = 0.04; continue; }
    const base = (1 - i / 44) * 0.62 + 0.1;
    out[i] = base * (0.5 + 0.5 * Math.abs(Math.sin(t / 260 + i * 0.7) * Math.cos(t / 410 + i * 0.31)));
  }
  return out;
}

function resizeViz() {
  if (!viz.canvas) return;
  const dpr = Math.min(window.devicePixelRatio || 1, 2);
  const w = Math.max(1, Math.round(viz.canvas.clientWidth * dpr)), h = Math.max(1, Math.round(viz.canvas.clientHeight * dpr));
  if (viz.canvas.width !== w || viz.canvas.height !== h) { viz.canvas.width = w; viz.canvas.height = h; }
}

function drawViz(ctx, w, h) {
  const { a, b } = vizColors();
  const bars = viz.bars;
  ctx.clearRect(0, 0, w, h);
  const cy = h * 0.46;

  if (viz.style === "bars") {
    const n = 32, slot = w / n, bw = slot * 0.62;
    const grad = ctx.createLinearGradient(0, h * 0.2, 0, h * 0.8);
    grad.addColorStop(0, b); grad.addColorStop(1, a);
    ctx.fillStyle = grad;
    for (let i = 0; i < n; i++) {
      const v = bars[i], bh = Math.max(bw * 0.5, v * h * 0.34);
      const x = i * slot + (slot - bw) / 2, r = bw / 2;
      ctx.beginPath(); ctx.roundRect?.(x, cy - bh, bw, bh * 2, r) ?? ctx.rect(x, cy - bh, bw, bh * 2); ctx.fill();
    }
  } else if (viz.style === "wave") {
    ctx.lineWidth = Math.max(3, w * 0.006); ctx.lineCap = "round"; ctx.lineJoin = "round";
    ctx.shadowColor = a; ctx.shadowBlur = 24;
    const grad = ctx.createLinearGradient(0, 0, w, 0); grad.addColorStop(0, b); grad.addColorStop(1, a); ctx.strokeStyle = grad;
    for (const dir of [1, -1]) {
      ctx.beginPath();
      for (let i = 0; i < 32; i++) {
        const x = (i / 31) * w, y = cy - dir * bars[i] * h * 0.3;
        if (i === 0) ctx.moveTo(x, y); else { const px = ((i - 1) / 31) * w, py = cy - dir * bars[i - 1] * h * 0.3; ctx.quadraticCurveTo(px, py, (px + x) / 2, (py + y) / 2); }
      }
      ctx.stroke();
    }
    ctx.shadowBlur = 0;
  } else {
    const cx = w / 2, cyy = h * 0.44, base = Math.min(w, h) * 0.17;
    const bass = (bars[0] + bars[1] + bars[2] + bars[3]) / 4;
    const radius = base * (1 + bass * 0.18);
    ctx.lineCap = "round"; ctx.lineWidth = Math.max(3, base * 0.06);
    const grad = ctx.createRadialGradient(cx, cyy, 0, cx, cyy, radius * 2);
    grad.addColorStop(0, b); grad.addColorStop(1, a); ctx.strokeStyle = grad;
    for (let i = 0; i < 64; i++) {
      const idx = i < 32 ? i : 63 - i, angle = (i / 64) * Math.PI * 2 - Math.PI / 2;
      const len = base * 0.12 + bars[idx] * base * 1.1;
      ctx.beginPath();
      ctx.moveTo(cx + Math.cos(angle) * radius, cyy + Math.sin(angle) * radius);
      ctx.lineTo(cx + Math.cos(angle) * (radius + len), cyy + Math.sin(angle) * (radius + len));
      ctx.stroke();
    }
    ctx.lineWidth = 2; ctx.globalAlpha = 0.6; ctx.beginPath(); ctx.arc(cx, cyy, radius * 0.92, 0, Math.PI * 2); ctx.stroke(); ctx.globalAlpha = 1;
  }
}

function vizLoop(t) {
  if (!viz.open) return;
  resizeViz();
  const ctx = viz.ctx, canvas = viz.canvas;
  let source;
  if (performance.now() - viz.lastNative < 700) source = viz.target;
  else source = browserBars() || simulatedBars(t);
  for (let i = 0; i < 32; i++) {
    const diff = source[i] - viz.bars[i];
    viz.bars[i] += diff * (diff > 0 ? 0.55 : 0.16);
  }
  drawViz(ctx, canvas.width, canvas.height);
  if ((viz.frame++ % 20) === 0) {
    const play = $("#vizPlay"); if (play) play.textContent = window.isPlayingNow?.() ? "Ⅱ" : "▶";
  }
  viz.raf = requestAnimationFrame(vizLoop);
}

function refreshVizText() {
  const song = window.currentSong?.();
  if ($("#vizTitle")) $("#vizTitle").textContent = song ? (song.title || "Unknown Title") : "Nothing playing";
  if ($("#vizArtist")) $("#vizArtist").textContent = song ? (song.artist || "") : "";
}

function showVizUi() {
  const panel = $("#visualizerPanel");
  panel.classList.remove("viz-ui-hidden");
  clearTimeout(viz.uiTimer);
  viz.uiTimer = setTimeout(() => panel.classList.add("viz-ui-hidden"), 3600);
}

export function openViz() {
  if (!window.currentSong?.()) { toast("Play a song first, then open the visualizer."); return; }
  viz.open = true; $("#visualizerPanel").classList.remove("hidden");
  $("#vizStyle").textContent = VIZ_LABELS[viz.style] || "Bars";
  refreshVizText();
  if (window.LuxeAndroid?.isNative?.()) {
    window.LuxeAndroid.setVisualizer?.(true);
    window.LuxeAndroid.keepScreenOn?.(true);
    if (!window.LuxeAndroid.hasAudioPermission?.()) window.LuxeAndroid.requestAudioPermission?.();
  } else { ensureBrowserGraph(); }
  showVizUi(); cancelAnimationFrame(viz.raf); viz.raf = requestAnimationFrame(vizLoop);
}

export function closeViz() {
  viz.open = false; cancelAnimationFrame(viz.raf); clearTimeout(viz.uiTimer);
  $("#visualizerPanel").classList.add("hidden");
  window.LuxeAndroid?.setVisualizer?.(false);
  window.LuxeAndroid?.keepScreenOn?.(false);
}

function bindVisualizerControls() {
  $("#vizBtn")?.addEventListener("click", openViz);
  $("#vizClose")?.addEventListener("click", e => { e.stopPropagation(); closeViz(); });
  $("#vizStyle")?.addEventListener("click", e => { e.stopPropagation(); viz.style = VIZ_STYLES[(VIZ_STYLES.indexOf(viz.style) + 1) % VIZ_STYLES.length]; LS.set("luxe_viz_style", viz.style); $("#vizStyle").textContent = VIZ_LABELS[viz.style]; showVizUi(); });
  $("#vizPrev")?.addEventListener("click", e => { e.stopPropagation(); window.playPrevious?.(); showVizUi(); });
  $("#vizNext")?.addEventListener("click", e => { e.stopPropagation(); window.playNext?.(); showVizUi(); });
  $("#vizPlay")?.addEventListener("click", e => { e.stopPropagation(); window.togglePlayback?.(); showVizUi(); });
  $("#vizCanvas")?.addEventListener("click", () => { const p = $("#visualizerPanel"); if (p.classList.contains("viz-ui-hidden")) showVizUi(); else { p.classList.add("viz-ui-hidden"); clearTimeout(viz.uiTimer); } });
  window.addEventListener("resize", () => { if (viz.open) resizeViz(); });
}

// Browser WebAudio fallback
let bgraph = null;
function ensureBrowserGraph() {
  if (bgraph) return bgraph;
  if (window.LuxeAndroid?.isNative?.() || typeof audio === "undefined" || !audio) return null;
  try {
    const AC = window.AudioContext || window.webkitAudioContext; if (!AC) return null;
    const ctx = new AC(); const src = ctx.createMediaElementSource(audio);
    const dry = ctx.createGain(), wet = ctx.createGain(); const conv = ctx.createConvolver(), analyser = ctx.createAnalyser();
    analyser.fftSize = 256; src.connect(dry); dry.connect(ctx.destination); src.connect(conv); conv.connect(wet); wet.connect(ctx.destination); src.connect(analyser);
    bgraph = { ctx, dry, wet, conv, analyser, room: -1 }; viz.analyser = analyser; viz.fftBuf = new Uint8Array(analyser.frequencyBinCount); return bgraph;
  } catch (e) { console.warn("WebAudio unavailable", e); return null; }
}