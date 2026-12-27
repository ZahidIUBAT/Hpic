#!/usr/bin/env node
/*
 * Budgets for the three page scripts the app ships.
 *
 * "Smooth and light" is measurable, even without a phone: these scripts run on the main
 * thread of the hidden WebView (and the guard on every page, before the site's own code),
 * so the cost of one call is the cost of one frame. jsdom is several times slower than a
 * phone WebView, which is why the budgets below are generous - they catch a script that
 * went from linear to quadratic, or one that started building a copy of the DOM per node,
 * not a ten percent wobble.
 *
 * Usage: node perf.js            (another argument makes it verbose)
 */
const fs = require('fs');
const path = require('path');
const { JSDOM, VirtualConsole } = require('jsdom');

const ASSETS = path.resolve(__dirname, '../../hotpic-browser-android/app/src/main/assets');
const read = (name) => fs.readFileSync(path.join(ASSETS, name), 'utf8');

const pageScript = read('hotpic-page.js');
const guardScript = read('hotpic-guard.js');
const searchScript = read('hotpic-search.js');

let failed = 0;
const rows = [];

function check(name, ok, detail) {
  rows.push(`${ok ? 'PASS' : 'FAIL'}  ${name}${detail ? '  (' + detail + ')' : ''}`);
  if (!ok) failed++;
  console.log(rows[rows.length - 1]);
}

function dom(html, url) {
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', (error) => console.error('jsdom error:', error.message));
  return new JSDOM(html, { url, runScripts: 'dangerously', pretendToBeVisual: true, virtualConsole });
}

function install(window, script) {
  const element = window.document.createElement('script');
  element.textContent = script;
  window.document.body.appendChild(element);
}

function median(values) {
  const sorted = [...values].sort((a, b) => a - b);
  return sorted[Math.floor(sorted.length / 2)];
}

function time(runs, block) {
  const samples = [];
  let last;
  for (let i = 0; i < runs; i++) {
    const started = process.hrtime.bigint();
    last = block();
    samples.push(Number(process.hrtime.bigint() - started) / 1e6);
  }
  return { ms: median(samples), value: last };
}

// ---------------------------------------------------------------- list page, 60 cards
const cards = [];
for (let i = 0; i < 60; i++) {
  cards.push(`<a class="hp-album-card" href="/album/abc${i}" title="Album ${i}">
    <img src="https://cdn5.kiwi99.space/uploads/2024/05/cover-${i}.jpg" alt="Album ${i}">
    <span class="count">${12 + i}</span></a>`);
}
const listHtml = `<html><body><header><a href="/">HotPic</a></header>
  <main class="hp-album-main"><div class="hp-album-grid">${cards.join('\n')}</div></main>
  <nav><a href="/albums">Albums</a><a href="/search">Search</a></nav></body></html>`;

{
  const page = dom(listHtml, 'https://hotpic.cc/');
  install(page.window, pageScript);
  const result = time(5, () => page.window.__hotpicPage());
  const parsed = JSON.parse(result.value);
  check('list page: 60 albums extracted', parsed.albums.length >= 55, `${parsed.albums.length} albums`);
  check('list page: extraction under 250 ms', result.ms < 250, `${result.ms.toFixed(1)} ms`);
  check('list page: payload under 60 KB', result.value.length < 60_000, `${(result.value.length / 1024).toFixed(1)} KB`);
  page.window.close();
}

// -------------------------------------------------------------- album page, 300 items
const items = [];
for (let i = 0; i < 300; i++) {
  items.push(`<a href="/i/abc${i}"><img data-src="https://cdn5.kiwi99.space/uploads/2024/05/thumb-${i}.webp"
    alt="Item ${i}"></a>`);
}
const albumHtml = `<html><head>
  <meta property="og:image" content="https://cdn5.kiwi99.space/uploads/2024/05/cover.jpg">
  </head><body><main class="hp-album-main">
  <h1>Big album</h1>
  <div class="hp-album-grid">${items.join('\n')}</div>
  <div class="pager"><a rel="next" href="/album/big?page=2">Next</a></div></main></body></html>`;

{
  const page = dom(albumHtml, 'https://hotpic.cc/album/big');
  install(page.window, pageScript);
  const result = time(5, () => page.window.__hotpicPage());
  const parsed = JSON.parse(result.value);
  check('album page: 300 item links read', parsed.items.length >= 295, `${parsed.items.length} items`);
  check('album page: extraction under 400 ms', result.ms < 400, `${result.ms.toFixed(1)} ms`);
  check('album page: payload under 200 KB', result.value.length < 200_000, `${(result.value.length / 1024).toFixed(1)} KB`);
  check('album page: no duplicate item pages',
    new Set(parsed.items.map((item) => item.page)).size === parsed.items.length);
  page.window.close();
}

// --------------------------------------------------------------- guard on a heavy page
{
  const blocks = [];
  for (let i = 0; i < 1500; i++) blocks.push(`<div class="row"><a href="/album/x${i}">x</a></div>`);
  for (let i = 0; i < 20; i++) blocks.push(`<iframe src="https://ads${i}.doubleclick.net/frame"></iframe>`);
  const heavy = `<html><head></head><body><main>${blocks.join('\n')}</main></body></html>`;
  const page = dom(heavy, 'https://hotpic.cc/albums');
  const result = time(3, () => install(page.window, guardScript));
  const left = page.window.document.querySelectorAll('iframe').length;
  check('guard: installs under 300 ms on 1500 nodes', result.ms < 300, `${result.ms.toFixed(1)} ms`);
  check('guard: all 20 ad frames removed', left === 0, `${left} left`);
  page.window.close();
}

// ------------------------------------------------------------- search on a busy page
{
  const inputs = [];
  for (let i = 0; i < 500; i++) inputs.push(`<input type="text" name="field${i}" placeholder="Field ${i}">`);
  const busy = `<html><body><header>
    <form action="/search" method="get"><input type="search" name="q" placeholder="Search albums"></form>
    </header><main>${inputs.join('\n')}</main></body></html>`;
  const page = dom(busy, 'https://hotpic.cc/');
  page.window.HTMLFormElement.prototype.requestSubmit = function () {
    this.setAttribute('data-submitted', 'yes');
  };
  install(page.window, searchScript);
  const result = time(5, () => page.window.__hotpicSearch('sunset'));
  const box = page.window.document.querySelector('input[name=q]');
  const form = page.window.document.querySelector('form');
  check('search: 500 inputs, right box found', result.value === 'submit' && form.getAttribute('data-submitted') === 'yes');
  check('search: query in the search box', box.value === 'sunset');
  check('search: answers under 40 ms', result.ms < 40, `${result.ms.toFixed(1)} ms`);
  page.window.close();
}

if (failed) {
  console.error(`\n${failed} budget check(s) failed`);
  process.exit(1);
}
console.log('\nAll budget checks passed');
