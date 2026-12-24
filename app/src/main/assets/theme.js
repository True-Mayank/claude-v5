// theme.js - Complete Theme System
"use strict";

import { $, $$, LS, openOverlay, closeOverlay, paintRange, reducedMotion } from "./utils.js";

const THEME_KEYS = {
  UI_STYLE: "luxe_ui_style",
  ACCENT_THEME: "luxe_theme",
  FONT_FAMILY: "luxe_font",
  WALLPAPER: "luxe_wallpaper",
  DYNAMIC_COLORS: "luxe_dyn_art",
};

const UI_STYLES = ["default", "neumorphism", "glassmorphism", "liquid-glass", "spatial"];
const ACCENT_THEMES = { deluxe: ["#D7B56D", "#F2D79C"], truck: ["#C98B4B", "#F0C18B"], sport: ["#D65C5C", "#FFAAAA"] };
const WALLPAPERS = { wall1: "radial-gradient(circle at 50% 0,#29241b,#09090b)", wall2: "linear-gradient(135deg,#4a3317,#111)", wall3: "linear-gradient(135deg,#151e38,#080a12)", wall4: "linear-gradient(135deg,#143d36,#171026)" };
const FONTS = new Set(["sans-serif", "sans-serif-condensed", "sans-serif-light", "serif", "monospace", "cursive"]);

export function initTheme() {
  applyUiStyle(LS.get(THEME_KEYS.UI_STYLE, "default"), false);
  applyAccentTheme(LS.get(THEME_KEYS.ACCENT_THEME, "deluxe"), false);
  applyFont(LS.get(THEME_KEYS.FONT_FAMILY, "sans-serif"), false);
  applyWallpaper(LS.get(THEME_KEYS.WALLPAPER, "wall1"), false);
  applyDynamicColors(LS.get(THEME_KEYS.DYNAMIC_COLORS, false), false);
  
  bindThemeControls();
}

function applyUiStyle(style, persist = true) {
  const selected = UI_STYLES.includes(style) ? style : "default";
  document.documentElement.dataset.uiStyle = selected === "default" ? "" : selected;
  $$("[data-ui-style]").forEach(btn => { if (btn.tagName === "BUTTON") { const active = btn.dataset.uiStyle === selected; btn.classList.toggle("active", active); btn.setAttribute("aria-pressed", active); } });
  if (persist) LS.set(THEME_KEYS.UI_STYLE, selected);
}

function applyAccentTheme(choice, persist = true) {
  const [primary, secondary] = ACCENT_THEMES[choice] || ACCENT_THEMES.deluxe;
  document.documentElement.style.setProperty("--accent", primary);
  document.documentElement.style.setProperty("--accent2", secondary);
  if (persist) LS.set(THEME_KEYS.ACCENT_THEME, choice);
}

function applyFont(font, persist = true) {
  const selected = FONTS.has(font) ? font : "sans-serif";
  document.documentElement.style.setProperty("--font", selected);
  document.body.style.fontFamily = selected;
  if ($("#fontSelect")) $("#fontSelect").value = selected;
  if (persist) LS.set(THEME_KEYS.FONT_FAMILY, selected);
}

function applyWallpaper(name, persist = true) {
  const bg = WALLPAPERS[name] || "none";
  document.documentElement.style.setProperty("--wallpaper", bg);
  if (persist) LS.set(THEME_KEYS.WALLPAPER, name);
}

function applyDynamicColors(enabled, persist = true) {
  document.documentElement.dataset.dynamicColors = enabled ? "true" : "false";
  if (persist) LS.set(THEME_KEYS.DYNAMIC_COLORS, enabled);
}

function bindThemeControls() {
  $$(".ui-style-option[data-ui-style]").forEach(btn => btn.addEventListener("click", () => applyUiStyle(btn.dataset.uiStyle)));
  $$("[data-theme-choice]").forEach(btn => btn.addEventListener("click", () => applyAccentTheme(btn.dataset.themeChoice)));
  $$("[data-wallpaper]").forEach(btn => btn.addEventListener("click", () => applyWallpaper(btn.dataset.wallpaper)));
  $("#fontSelect")?.addEventListener("change", e => applyFont(e.target.value));
  
  const dyn = $("#dynArtSwitch");
  if (dyn) { dyn.checked = LS.get(THEME_KEYS.DYNAMIC_COLORS, false); dyn.addEventListener("change", () => applyDynamicColors(dyn.checked)); }
}

export const Theme = { applyUiStyle, applyAccentTheme, applyFont, applyWallpaper, applyDynamicColors };