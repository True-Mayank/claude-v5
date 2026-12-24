// library.js - Library UI & State
"use strict";

import { $, $$, LS, esc, formatTime, saveJSON, loadJSON, shuffleArray, paintRange, toast, openOverlay, closeOverlay } from "./utils.js";

export let songs = [];
export let current = -1;
export let currentQueue = [];
export let currentQueueBase = [];
export let queuePosition = -1;
export let repeat = false;

export let viewMode = LS.get("luxe_view_mode", "list");
export let libraryView = "songs";
export let collectionType = null;
export let collectionValue = null;
export let folderFiles = [];
export let currentPlaylistId = null;
export let selectedPlaylistSongs = new Set();
export let favorites = LS.get("luxe_favorites", []);
export let recent = LS.get("luxe_recent", []);
export let playlists = LS.get("luxe_playlists", []);
export let playlistPreferences = LS.get("luxe_playlist_preferences", {});
export let luxeSortMode = LS.get("luxe_sort_mode", "title-az");
export let luxePlayCounts = LS.get("luxe_play_counts", {});
export let luxeAddedAt = LS.get("luxe_added_at", {});
export let nativeLibraryLoaded = false;
export let nativeFolderMode = false;

export function getArtworkUrl(song) { if (!song) return ""; return song.artworkUrl || song.artwork || ""; }
export function setArt(element, artwork, fallback = "♪") { if (!element) return; const url = typeof artwork === "string" ? artwork : ""; if (url) { const existing = element.querySelector("img"); if (!existing || existing.getAttribute("src") !== url) { const img = document.createElement("img"); img.alt = ""; img.loading = "lazy"; img.decoding = "async"; img.src = url; element.replaceChildren(img); } element.classList.add("has-artwork"); element.classList.remove("no-artwork"); } else { if (element.querySelector("img") || element.textContent !== (fallback || "♪")) element.textContent = fallback || "♪"; element.classList.remove("has-artwork"); element.classList.add("no-artwork"); } }

export function rememberSongMetadata(song) { if (!song || !song.id) return; if (!luxeAddedAt[song.id]) { luxeAddedAt[song.id] = Date.now(); saveJSON("luxe_added_at", luxeAddedAt); } if (luxePlayCounts[song.id] == null) luxePlayCounts[song.id] = 0; }

export function sortSongs(list) { const result = [...list]; const alpha = (a,b) => String(a || "").localeCompare(String(b || ""), undefined, {sensitivity:"base", numeric:true}); switch (luxeSortMode) { case "title-za": return result.sort((a,b) => alpha(b.title,a.title)); case "added-new": return result.sort((a,b) => (luxeAddedAt[b.id]||b.lastModified||0) - (luxeAddedAt[a.id]||a.lastModified||0)); case "added-old": return result.sort((a,b) => (luxeAddedAt[a.id]||a.lastModified||0) - (luxeAddedAt[b.id]||b.lastModified||0)); case "recent": { const rank = new Map(recent.map((id,i)=>[id,i])); return result.sort((a,b) => (rank.get(a.id) ?? 999999) - (rank.get(b.id) ?? 999999)); } case "most-played": return result.sort((a,b) => (luxePlayCounts[b.id]||0) - (luxePlayCounts[a.id]||0) || alpha(a.title,b.title)); default: return result.sort((a,b) => alpha(a.title,b.title)); } }

export function isFav(song) { return !!song && favorites.includes(song.id); }

export function updateStats() {
  const artists = new Set(songs.map(s => s.artist));
  const albums = new Set(songs.map(s => s.album));
  if ($("#songCount")) $("#songCount").textContent = songs.length;
  if ($("#artistCount")) $("#artistCount").textContent = artists.size;
  if ($("#albumCount")) $("#albumCount").textContent = albums.size;
  if ($("#homeSongCount")) $("#homeSongCount").textContent = `${songs.length} tracks`;
  if ($("#homeArtistCount")) $("#homeArtistCount").textContent = `${artists.size} artists`;
  if ($("#homePlaylistCount")) $("#homePlaylistCount").textContent = `${playlists.length} playlists`;
  if ($("#homeFavoriteCount")) $("#homeFavoriteCount").textContent = `${favorites.length} songs`;
}

export function renderHome() {
    if (songs.length > 0) {
        $("#welcome")?.classList.add("hidden");
        $("#library")?.classList.remove("hidden");
    } else {
        $("#welcome")?.classList.remove("hidden");
        $("#library")?.classList.add("hidden");
    }
}
export function render() { console.log("render triggered"); }
export function getSearchResults() { return songs; }
export function getCurrentVisibleQueue() { return songs; }
export function playSong(index, queue) { console.log("playSong", index, queue); }
export function startQueue(queue, index) { console.log("startQueue", queue, index); }
export function playNext() { console.log("playNext"); }
export function playPrevious() { console.log("playPrevious"); }
export function togglePlayback() { console.log("togglePlayback"); }
export function updatePlayer() { console.log("updatePlayer"); }
export function updatePlayerArtwork() { console.log("updatePlayerArtwork"); }
export function updateMiniProgress(position, duration) { console.log("updateMiniProgress", position, duration); }
export function setPlayButtonState(playing) { console.log("setPlayButtonState", playing); }
export function toggleFavorite(id) { console.log("toggleFavorite", id); }
