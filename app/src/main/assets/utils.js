// utils.js - Shared Utilities
"use strict";

export const $ = selector => document.querySelector(selector);
export const $$ = selector => document.querySelectorAll(selector);

export const esc = value => String(value ?? "")
  .replace(/[&<>"']/g, char => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[char]));

export const formatTime = seconds => {
  if (!isFinite(seconds) || seconds < 0) return "0:00";
  return Math.floor(seconds / 60) + ":" + String(Math.floor(seconds % 60)).padStart(2, "0");
};

export const clamp = (value, min, max) => Math.max(min, Math.min(max, value));
export const round2 = value => Math.round(value * 100) / 100;
export const fmtSpeed = (value, digits = 1) => round2(value).toFixed(digits === 2 ? 2 : (Math.abs(value * 10 - Math.round(value * 10)) < 0.001 ? 1 : 2));

export const debounce = (fn, delay) => {
  let timer; return (...args) => { clearTimeout(timer); timer = setTimeout(() => fn(...args), delay); };
};

export const throttle = (fn, limit) => {
  let inThrottle; return (...args) => { if (!inThrottle) { fn(...args); inThrottle = true; setTimeout(() => inThrottle = false, limit); } };
};

export const shuffleArray = array => {
  for (let i = array.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [array[i], array[j]] = [array[j], array[i]];
  }
  return array;
};

export const makeId = file => [file.name, file.size, file.lastModified].join("|");

export const isAudioFile = file => {
  if (!file) return false;
  return (file.type || "").toLowerCase().startsWith("audio/") || /\.(mp3|m4a|flac|wav|aac|ogg|opus|webm|oga)$/i.test(file.name || "");
};

export const parseName = file => {
  const name = file.name.replace(/\.[^/.]+$/, "").trim();
  const parts = name.split(/\s[-–—]\s/);
  if (parts.length >= 2) return { title: parts.slice(1).join(" - ").trim(), artist: parts[0].trim(), album: "Local Music" };
  return { title: name, artist: "Unknown Artist", album: "Local Music" };
};

export const saveJSON = (key, value) => { try { localStorage.setItem(key, JSON.stringify(value)); } catch {} };
export const loadJSON = (key, fallback) => { try { return JSON.parse(localStorage.getItem(key) ?? "null") ?? fallback; } catch { return fallback; } };

export const paintRange = el => { if (!el) return; const min = +el.min || 0, max = +el.max || 100, val = +el.value || 0; el.style.setProperty("--range-progress", ((val - min) / (max - min) * 100) + "%"); };

export const toast = (() => {
  let timer; const el = () => $("#luxeToast");
  return (msg, ms = 3600) => { const t = el(); if (!t) return; t.textContent = msg; t.classList.remove("hidden"); clearTimeout(timer); timer = setTimeout(() => t.classList.add("hidden"), ms); };
})();

export const hud = (icon, label, value) => {
  toast(`${icon ? icon + ' ' : ''}${label}`);
};

export const openOverlay = id => { const el = $(id); if (el) el.classList.remove("hidden"); };
export const closeOverlay = id => { const el = $(id); if (el) el.classList.add("hidden"); };
export const toggleOverlay = id => { const el = $(id); if (el) el.classList.toggle("hidden"); };

export const reducedMotion = () => !!(window.matchMedia && matchMedia("(prefers-reduced-motion: reduce)").matches);

// LocalStorage wrappers
export const LS = {
  get: (key, fallback) => { try { const r = localStorage.getItem(key); return r == null ? fallback : JSON.parse(r); } catch { return fallback; } },
  set: (key, value) => { try { localStorage.setItem(key, JSON.stringify(value)); } catch {} }
};