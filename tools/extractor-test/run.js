#!/usr/bin/env node
/*
 * Smoke test for the album extractor.
 *
 * Loads the extractor into a synthetic HotPic-style album page with jsdom and
 * asserts that pictures, videos, stream manifests and item pages are found while
 * UI chrome (logo, like-icon) is ignored.
 *
 * Usage: npm install && node run.js
 */
const fs = require('fs');
const path = require('path');
const { JSDOM, VirtualConsole } = require('jsdom');

const assetPath = path.resolve(__dirname, '../../hotpic-browser-android/app/src/main/assets/hotpic-extract.js');
const fixturePath = path.resolve(__dirname, 'fixtures/album.html');

const extractor = fs.readFileSync(assetPath, 'utf8');
const html = fs.readFileSync(fixturePath, 'utf8');

const virtualConsole = new VirtualConsole();
virtualConsole.on('jsdomError', (error) => {
  console.error('jsdom error:', error.message);
});

const dom = new JSDOM(html, {
  url: 'https://hotpic.cc/album/4242',
  runScripts: 'dangerously',
  pretendToBeVisual: true,
  virtualConsole
});

const { window } = dom;
const script = window.document.createElement('script');
script.textContent = extractor;
window.document.body.appendChild(script);

const raw = window.__hotpicExtract(false);
let payload;
try {
  payload = JSON.parse(raw);
} catch (error) {
  console.error('Extractor did not return JSON:', raw);
  process.exit(1);
}

const urls = payload.media.map((item) => item.url);
const find = (needle) => urls.some((url) => url.includes(needle));

const checks = [
  ['json-ld image', find('aaa111.jpg')],
  ['json-ld video', find('bbb222.mp4') && find('bbb222.mp4')],
  ['dom image (cdn)', find('ccc333.jpg')],
  ['data-video attribute', find('ddd444.mp4')],
  ['css background image', find('eee555.webp')],
  ['inline script image', find('ggg777.jpg')],
  ['hls manifest', find('index.m3u8')],
  ['og:image', find('cover_1200.jpg')],
  ['item page link', payload.pages.some((page) => page.url.includes('/photo/99812'))],
  ['logo ignored', !find('logo.png')],
  ['icon ignored', !find('icon-heart.png')],
  ['video poster kept', payload.media.some((item) => item.kind === 'video' && item.poster && item.poster.includes('bbb222.jpg'))],
  ['album title', payload.albumTitle === 'Sunset collection'],
  ['no duplicates', new Set(urls).size === urls.length]
];

let failed = 0;
for (const [name, ok] of checks) {
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}`);
  if (!ok) failed++;
}

console.log(`\n${payload.media.length} media, ${payload.pages.length} item pages`);
payload.media.forEach((item) => console.log(`  ${item.kind.padEnd(5)} ${item.url}`));

if (failed > 0) {
  console.error(`\n${failed} check(s) failed`);
  process.exit(1);
}
console.log('\nAll extractor checks passed');
