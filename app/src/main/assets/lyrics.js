// lyrics.js - LRC Parser & Display
"use strict";

export class LyricsParser {
  static parse(lrcText) {
    if (!lrcText) return [];
    const lines = lrcText.split(/\r?\n/);
    const timeRegex = /\[(\d{2}):(\d{2})[.:](\d{2,3})\]/g;
    const lyrics = [];
    
    for (const line of lines) {
      let match; const timestamps = [];
      while ((match = timeRegex.exec(line)) !== null) {
        const min = +match[1], sec = +match[2], ms = match[3].length === 3 ? +match[3] : +match[3] * 10;
        timestamps.push(min * 60000 + sec * 1000 + ms);
      }
      const text = line.replace(timeRegex, "").trim();
      if (text && timestamps.length) timestamps.forEach(t => lyrics.push({ time: t, text }));
    }
    return lyrics.sort((a, b) => a.time - b.time);
  }
}

export class LyricsDisplay {
  constructor(containerId = "lyricsContainer") {
    this.container = document.getElementById(containerId);
    this.lyrics = [];
    this.currentLine = -1;
  }
  
  load(lrcText) { this.lyrics = LyricsParser.parse(lrcText); this.currentLine = -1; this.render(); }
  
  update(currentTimeMs) {
    if (!this.lyrics.length) return;
    let newLine = -1;
    for (let i = this.lyrics.length - 1; i >= 0; i--) { if (currentTimeMs >= this.lyrics[i].time) { newLine = i; break; } }
    if (newLine !== this.currentLine) { this.currentLine = newLine; this.render(); }
  }
  
  render() {
    if (!this.container || !this.lyrics.length) return;
    const start = Math.max(0, this.currentLine - 2);
    const end = Math.min(this.lyrics.length, this.currentLine + 3);
    this.container.innerHTML = this.lyrics.slice(start, end).map((line, i) => `
      <div class="lyric-line ${i + start === this.currentLine ? "current" : ""}" data-time="${line.time}">
        ${line.text}
      </div>
    `).join("");
    const currentEl = this.container.querySelector(".lyric-line.current");
    if (currentEl) currentEl.scrollIntoView({ behavior: "smooth", block: "center" });
  }
  
  clear() { this.lyrics = []; this.currentLine = -1; if (this.container) this.container.innerHTML = ""; }
}