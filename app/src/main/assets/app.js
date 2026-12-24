// app.js - Main Application Entry Point
"use strict";

import { $, $$, LS, openOverlay, closeOverlay, toast, initTheme } from "./utils.js";
import { initPlayer, isPlayingNow, currentSong } from "./player.js";
import { initVisualizer } from "./visualizer.js";
import { initEqualizer } from "./equalizer.js";
import { initGestures } from "./gestures.js";
import { initSettings } from "./settings.js";
import { Theme } from "./theme.js";
import { songs, favorites, recent, playlists, playlistPreferences, luxeSortMode, luxePlayCounts, luxeAddedAt, renderHome, render, updateStats, getSearchResults, getCurrentVisibleQueue, playSong, startQueue, toggleFavorite, setArt, rememberSongMetadata, sortSongs, nativeLibraryLoaded, nativeFolderMode } from "./library.js";

// Dummy handlers to satisfy references
function onFolderSelected(payload) {}
function onNativeArtworkUpdated(id, artwork) {}
function onNativeSongMetadataUpdated(songData) {}
function onNativeStatus(message) {}
function onError(message) {}
function onFolderCleared() {}
function onSongRenamed(payload) {}
function onSongsDeleted(payload) {}
function onAudioPermission(granted) {}
function handleBackPress() {}

// App state & UI stubs
function restoreAppearance() {
  const style = LS.get("luxe_ui_style", "default");
  document.documentElement.dataset.uiStyle = style;
}
function updateViewButtons() {}
function confirmCreatePlaylist() {}
function saveAddedSongs() {}
function openAddSongs() {}
function playPlaylist() {}
function openRename() {}
function confirmDelete() {}
function saveRename() {}
function doDelete() {}
function openSongMenu() {}
function renderSpeed() {}
function renderSlow() {}
function renderDuplicates() {}
function spinRoulette() {}
function setLibraryView(view) { libraryView = view; render(); }
function updateTabs() {}
function openPlaylist() {}
function renderPlaylistSongs() {}
function currentPlaylist() { return null; }
function playlistSongs() { return []; }
function getSongById() { return null; }
function renderAddSongChoices() {}
function toggleSongSelection() {}
function openAnchoredMenu(menuId, btnId) { $(`#${menuId}`)?.classList.remove("hidden"); }
function updateMenuActiveStates() {}
function applyMainSetting(setting, value) {
  if (setting === "view") {
    LS.set("luxe_view_mode", value);
    document.documentElement.dataset.viewMode = value;
    toggleMenu("sortMenu", false);
    render();
  } else if (setting === "sort") {
    LS.set("luxe_sort_mode", value);
    toggleMenu("sortMenu", false);
    render();
  } else if (setting === "playing") {
    LS.set("luxe_playing_order", value);
    toggleMenu("sortMenu", false);
  }
}
function applyPlaylistSetting() {}
function toggleMenu(menuId, show) {
  const el = $(`#${menuId}`);
  if (!el) return;
  if (show === true) el.classList.remove("hidden");
  else if (show === false) el.classList.add("hidden");
  else el.classList.toggle("hidden");
}
function createPlaylist() {}
function removeSongFromPlaylist() {}
function loadFilesFromDatabase() { return Promise.resolve([]); }
function buildLibrary() {}


// Expose globals for inline handlers & native callbacks
window.LUXEAndroid = window.LUXEAndroid || {};
window.LUXEAndroid.onFolderSelected = onFolderSelected;
window.LUXEAndroid.onNativeArtworkUpdated = onNativeArtworkUpdated;
window.LUXEAndroid.onNativeSongMetadataUpdated = onNativeSongMetadataUpdated;
window.LUXEAndroid.onNativeStatus = onNativeStatus;
window.LUXEAndroid.onError = onError;
window.LUXEAndroid.onFolderCleared = onFolderCleared;
window.LUXEAndroid.onSongRenamed = onSongRenamed;
window.LUXEAndroid.onSongsDeleted = onSongsDeleted;
window.LUXEAndroid.onAudioPermission = onAudioPermission;
window.LuxeBack = handleBackPress;
window.LuxeVisualizerFrame = window.LuxeVisualizerFrame;
window.LuxeAndroidNativeState = window.LuxeAndroidNativeState;
window.isPlayingNow = isPlayingNow;
window.currentSong = currentSong;
window.playNext = window.playNext;
window.playPrevious = window.playPrevious;
window.togglePlayback = window.togglePlayback;
window.startQueue = window.startQueue;

document.addEventListener("DOMContentLoaded", async () => {
  // Initialize all systems
  initTheme();
  initPlayer();
  initVisualizer();
  initEqualizer();
  initGestures();
  initSettings();
  
  // Restore library
  await tryRestoreLibrary();
  
  // Setup UI event listeners
  setupEventListeners();
  
  // Apply initial state
  restoreAppearance();
  updateStats();
  renderHome();
  render();
  updateViewButtons();
  
  // Hide loading
  document.body.classList.add("loaded");
});

function setupEventListeners() {
  // Folder picker
  $("#chooseFolderBtn")?.addEventListener("click", e => { e.preventDefault(); e.stopPropagation(); window.LuxeAndroid?.pickMusicFolder?.(); });
  
  // Theme panel
  $("#themeBtn")?.addEventListener("click", () => openOverlay("#themePanel"));
  $("#closeTheme")?.addEventListener("click", () => closeOverlay("#themePanel"));
  $("#themePanel")?.addEventListener("click", e => { if (e.target === $("#themePanel")) closeOverlay("#themePanel"); });
  
  // Player modal
  $("#closePlayer")?.addEventListener("click", () => closeOverlay("#playerModal"));
  $("#playerModal")?.addEventListener("click", e => { if (e.target === $("#playerModal")) closeOverlay("#playerModal"); });
  
  // Playlist create
  $("#closePlaylistCreate")?.addEventListener("click", () => closeOverlay("#playlistCreatePanel"));
  $("#createPlaylistConfirm")?.addEventListener("click", confirmCreatePlaylist);
  $("#playlistNameInput")?.addEventListener("keydown", e => { if (e.key === "Enter") confirmCreatePlaylist(); });
  
  // Add songs
  $("#closeAddSongs")?.addEventListener("click", () => closeOverlay("#addSongsPanel"));
  $("#doneAddSongs")?.addEventListener("click", saveAddedSongs);
  
  // Playlist panel
  $("#closePlaylistPanel")?.addEventListener("click", () => closeOverlay("#playlistPanel"));
  $("#playlistPanel")?.addEventListener("click", e => { if (e.target === $("#playlistPanel")) closeOverlay("#playlistPanel"); });
  $("#playlistAddBtn")?.addEventListener("click", openAddSongs);
  $("#playlistPlayBtn")?.addEventListener("click", playPlaylist);
  
  // Song menu
  $("#closeSongMenu")?.addEventListener("click", () => closeOverlay("#songMenuPanel"));
  $("#menuRename")?.addEventListener("click", () => { const id = window.menuSongId; closeOverlay("#songMenuPanel"); openRename(id); });
  $("#menuDelete")?.addEventListener("click", () => { const id = window.menuSongId; closeOverlay("#songMenuPanel"); confirmDelete([id]); });
  
  // Rename
  $("#closeRename")?.addEventListener("click", () => closeOverlay("#renamePanel"));
  $("#renameSave")?.addEventListener("click", saveRename);
  ["#renameTitle", "#renameArtist"].forEach(id => $(id)?.addEventListener("keydown", e => { if (e.key === "Enter") saveRename(); }));
  
  // Delete
  $("#closeDelete")?.addEventListener("click", () => closeOverlay("#deletePanel"));
  $("#deleteCancel")?.addEventListener("click", () => closeOverlay("#deletePanel"));
  $("#deleteConfirm")?.addEventListener("click", () => { const ids = window.pendingDeleteIds; window.pendingDeleteIds = []; closeOverlay("#deletePanel"); doDelete(ids); });
  
  // Player more
  $("#playerMoreBtn")?.addEventListener("click", () => { const song = currentSong(); if (song) openSongMenu(song.id); });
  
  // Speed panel
  $("#speedBtn")?.addEventListener("click", () => { renderSpeed(); openOverlay("#speedPanel"); });
  $("#closeSpeed")?.addEventListener("click", () => closeOverlay("#speedPanel"));
  
  // Slow panel
  $("#slowBtn")?.addEventListener("click", () => { renderSlow(); openOverlay("#slowPanel"); });
  $("#closeSlow")?.addEventListener("click", () => closeOverlay("#slowPanel"));
  
  // Duplicates
  $("#dupFinderBtn")?.addEventListener("click", () => { closeOverlay("#themePanel"); renderDuplicates(); openOverlay("#duplicatesPanel"); });
  $("#closeDuplicates")?.addEventListener("click", () => closeOverlay("#duplicatesPanel"));
  
  // Roulette
  $("#rouletteBtn")?.addEventListener("click", spinRoulette);
  $("#rouletteAgain")?.addEventListener("click", spinRoulette);
  $("#rouletteDone")?.addEventListener("click", () => closeOverlay("#roulettePanel"));
  $("#closeRoulette")?.addEventListener("click", () => { if (!window.rouletteBusy?.()) closeOverlay("#roulettePanel"); });
  
  // Visualizer
  $("#vizBtn")?.addEventListener("click", window.openViz);
  
  // Home actions
  $$(".library-action").forEach(btn => btn.addEventListener("click", e => { e.preventDefault(); const target = btn.dataset.library; collectionType = null; collectionValue = null; setLibraryView(target); window.scrollTo({ top: 0, behavior: "smooth" }); }));
  $("#seeRecentBtn")?.addEventListener("click", () => { collectionType = null; collectionValue = null; setLibraryView("recent"); window.scrollTo({ top: 0, behavior: "smooth" }); });
  $("#shuffleAllBtn")?.addEventListener("click", () => { if (!songs.length) return; const queue = shuffleArray([...songs]); playSong(songs.indexOf(queue[0]), queue); });
  $("#playAllBtn")?.addEventListener("click", () => { if (!songs.length) return; const queue = [...songs]; if (LS.get("luxe_playing_order") === "random") shuffleArray(queue); playSong(songs.indexOf(queue[0]), queue); });
  
  // Library tabs
  $$(".library-tab").forEach(btn => btn.addEventListener("click", () => { collectionType = null; collectionValue = null; setLibraryView(btn.dataset.library); window.scrollTo({ top: 0, behavior: "smooth" }); }));
  
  // Search
  $("#search")?.addEventListener("input", () => { if (libraryView === "home") { libraryView = "songs"; updateTabs(); } render(); });
  
  // Breadcrumbs
  $("#breadcrumb")?.addEventListener("click", e => { if (e.target.closest("[data-back-library]")) { collectionType = null; collectionValue = null; render(); } });
  
  // Collection grid
  $("#collectionGrid")?.addEventListener("click", e => { const card = e.target.closest("[data-collection]"); if (!card) return; collectionType = card.dataset.type; collectionValue = card.dataset.collection; libraryView = card.dataset.type === "artist" ? "artists" : "albums"; updateTabs(); render(); });
  
  // Playlist grid
  $("#playlistGrid")?.addEventListener("click", e => { if (e.target.closest("[data-create-playlist]")) { createPlaylist(); return; } const card = e.target.closest("[data-open-playlist]"); if (card) openPlaylist(card.dataset.openPlaylist); });
  
  // Playlist panel
  $("#playlistSongSearch")?.addEventListener("input", renderPlaylistSongs);
  $("#playlistSongs")?.addEventListener("click", e => { const remove = e.target.closest("[data-remove-playlist-song]"); if (remove) { e.stopPropagation(); removeSongFromPlaylist(remove.dataset.removePlaylistSong); return; } const row = e.target.closest("[data-playlist-song]"); if (row) { const p = currentPlaylist(); let q = playlistSongs(p); currentQueueBase = [...q]; if (getPlaylistPreferences(p?.id).playing === "random") shuffleArray(q); const song = getSongById(row.dataset.playlistSong); const i = q.findIndex(s => s.id === song?.id); startQueue(q, Math.max(0, i)); } });
  
  // Add songs
  $("#addSongSearch")?.addEventListener("input", renderAddSongChoices);
  $("#addSongList")?.addEventListener("click", e => { const toggle = e.target.closest("[data-toggle-add]"); const row = e.target.closest("[data-add-choice]"); const id = toggle?.dataset.toggleAdd || row?.dataset.addChoice; if (id) toggleSongSelection(id); });
  
  // Song list
  $("#songList")?.addEventListener("click", e => { const fav = e.target.closest("[data-fav]"); if (fav) { toggleFavorite(fav.dataset.fav); return; } const play = e.target.closest("[data-play]"); if (play) { const song = songs.find(item => item.id === play.dataset.play); if (song) playSong(songs.indexOf(song), getCurrentVisibleQueue()); return; } const row = e.target.closest(".song"); if (row) { const song = songs.find(item => item.id === row.dataset.songId); if (song) playSong(songs.indexOf(song), getCurrentVisibleQueue()); } const more = e.target.closest("[data-song-menu]"); if (more) { e.stopPropagation(); e.preventDefault(); openSongMenu(more.dataset.songMenu); } });
  
  // Sort menus
  $("#sortBtn")?.addEventListener("click", e => { e.preventDefault(); e.stopPropagation(); openAnchoredMenu("sortMenu", "sortBtn"); updateMenuActiveStates(); });
  $("#sortMenu")?.addEventListener("click", e => { e.stopPropagation(); const b = e.target.closest("[data-setting]"); if (b) applyMainSetting(b.dataset.setting, b.dataset.value); });
  $("#playlistSortBtn")?.addEventListener("click", e => { e.preventDefault(); e.stopPropagation(); openAnchoredMenu("playlistSortMenu", "playlistSortBtn"); updateMenuActiveStates(); });
  $("#playlistSortMenu")?.addEventListener("click", e => { e.stopPropagation(); const b = e.target.closest("[data-playlist-setting]"); if (b) applyPlaylistSetting(b.dataset.playlistSetting, b.dataset.value); });
  document.addEventListener("click", e => { if (!e.target.closest("#sortMenu, #sortBtn")) toggleMenu("sortMenu", false); if (!e.target.closest("#playlistSortMenu, #playlistSortBtn")) toggleMenu("playlistSortMenu", false); });
  document.addEventListener("keydown", e => { if (e.key === "Escape") { toggleMenu("sortMenu", false); toggleMenu("playlistSortMenu", false); } });
}

async function tryRestoreLibrary() {
  if (window.LuxeAndroid?.isNative?.()) return false;
  const storedFiles = await loadFilesFromDatabase();
  if (!storedFiles.length) return false;
  await buildLibrary(storedFiles);
  return true;
}

// Define native callbacks
function onFolderSelected(payload) { console.log("onFolderSelected", payload); }
function onNativeArtworkUpdated(id, artwork) { console.log("onNativeArtworkUpdated", id, artwork); }
function onNativeSongMetadataUpdated(songData) { console.log("onNativeSongMetadataUpdated", songData); }
function onNativeStatus(message) { console.log("onNativeStatus", message); }
function onError(message) { console.log("onError", message); }
function onFolderCleared() { console.log("onFolderCleared"); }
function onSongRenamed(payload) { console.log("onSongRenamed", payload); }
function onSongsDeleted(payload) { console.log("onSongsDeleted", payload); }
function onAudioPermission(granted) { console.log("onAudioPermission", granted); }
function handleBackPress() { console.log("handleBackPress"); }
