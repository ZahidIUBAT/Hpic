#!/usr/bin/env node
/*
 * Smoke tests for the HotPic page introspection script.
 *
 * Loads hotpic-page.js into two synthetic HotPic pages with jsdom:
 *   fixtures/album.html -> album media extraction
 *   fixtures/list.html  -> album cards, nav links, page type
 *
 * Usage: npm install && node run.js
 */
const fs = require('fs');
const path = require('path');
const { JSDOM, VirtualConsole } = require('jsdom');

const assetPath = path.resolve(__dirname, '../../hotpic-browser-android/app/src/main/assets/hotpic-page.js');
const script = fs.readFileSync(assetPath, 'utf8');

function load(fixture, url) {
  const html = fs.readFileSync(path.resolve(__dirname, 'fixtures', fixture), 'utf8');
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', (error) => console.error('jsdom error:', error.message));
  const dom = new JSDOM(html, {
    url,
    runScripts: 'dangerously',
    pretendToBeVisual: true,
    virtualConsole
  });
  const element = dom.window.document.createElement('script');
  element.textContent = script;
  dom.window.document.body.appendChild(element);
  const raw = dom.window.__hotpicPage();
  if (typeof raw !== 'string') throw new Error('__hotpicPage did not return a string');
  return JSON.parse(raw);
}

let failed = 0;
function check(name, ok) {
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}`);
  if (!ok) failed++;
}

// ---------------------------------------------------------------- album page
const album = load('album.html', 'https://hotpic.cc/album/4242');
const albumUrls = album.media.map((item) => item.url);
const has = (needle) => albumUrls.some((url) => url.includes(needle));

console.log('album page: ' + album.media.length + ' media, ' + album.pages.length + ' item pages');
album.media.forEach((item) => console.log(`  ${item.kind.padEnd(5)} ${item.url}`));

check('album page type', album.pageType === 'album');
check('json-ld image', has('aaa111.jpg'));
check('json-ld video', has('bbb222.mp4'));
check('dom image (cdn)', has('ccc333.jpg'));
check('data-video attribute', has('ddd444.mp4'));
check('css background image', has('eee555.webp'));
check('inline script image', has('ggg777.jpg'));
check('hls manifest', has('index.m3u8'));
check('og:image', has('cover_1200.jpg'));
check('item pages collected', album.pages.some((page) => page.includes('/photo/99812')));
check('logo ignored', !has('logo.png'));
check('icon ignored', !has('icon-heart.png'));
check('video poster kept', album.media.some((item) => item.kind === 'video' && item.poster && item.poster.includes('bbb222.jpg')));
check('album title', album.title === 'Sunset collection');
check('no duplicate media', new Set(albumUrls).size === albumUrls.length);

// ------------------------------------------------------- album grid with item pages
const grid = load('grid.html', 'https://hotpic.cc/album/4242');
console.log('\ngrid album: ' + grid.items.length + ' item links');
grid.items.forEach((item) => console.log(`  ${item.kind.padEnd(5)} ${item.page} thumb=${item.thumb}`));

check('grid items found', grid.items.length === 3);
check('grid item page', grid.items[0].page === 'https://hotpic.cc/i/4242aaa111');
check('grid item thumb from data-src', (grid.items[0].thumb || '').includes('thumb_aaa111.webp'));
check('grid item thumb from src', (grid.items[1].thumb || '').includes('thumb_bbb222.webp'));
check('grid item thumb from data-lazy-src', (grid.items[2].thumb || '').includes('thumb_ccc333.webp'));
check('grid item kind for video route', grid.items[2].kind === 'video');
check('grid items deduplicated', new Set(grid.items.map((item) => item.page)).size === grid.items.length);
check('grid item title kept', grid.items[0].title === 'First picture');
check('related album links excluded', !grid.items.some((item) => item.page.includes('/album/')));
check('grid page type', grid.pageType === 'album');

// ----------------------------------------------------------------- list page
const list = load('list.html', 'https://hotpic.cc/albums');
console.log('\nlist page: ' + list.albums.length + ' albums, nav: ' + Object.keys(list.nav).join(', '));
list.albums.forEach((item) => console.log(`  ${item.title} (${item.count}) ${item.cover}`));

check('list page type', list.pageType === 'list');
check('albums deduplicated by url', list.albums.length === 2);
check('album title from attribute', list.albums[0].title === 'Sunset collection');
check('album title from heading', list.albums[1].title === 'Night walk');
check('album cover from src', (list.albums[0].cover || '').includes('cover-one.jpg'));
check('album cover from data-src', (list.albums[1].cover || '').includes('cover-two.jpg'));
check('album counts parsed', list.albums[0].count === 24 && list.albums[1].count === 8);
check('photo links are not albums', !list.albums.some((item) => item.url.includes('/photo/')));
check('nav links found', ['albums', 'random', 'search', 'home'].every((key) => list.nav[key]));
check('nav albums url', (list.nav.albums || {}).url === 'https://hotpic.cc/albums');

if (failed) {
  console.error(`\n${failed} check(s) failed`);
  process.exit(1);
}
console.log('\nAll checks passed');
