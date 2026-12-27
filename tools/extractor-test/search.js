#!/usr/bin/env node
/*
 * Tests for the two page scripts that decide what a tap on "search" does and what the
 * site's own page is allowed to look like.
 *
 * These run against the real asset files, not copies: `hotpic-search.js` and
 * `hotpic-guard.js` are exactly what the app ships, so a regression shows up here
 * instead of on a phone.
 *
 * The awkward case is the upload form. The site names its album-title field
 * `input[name=title]`, and the old script typed the query into "the first visible text
 * input" - which was that field. Every test below that says "title untouched" is the
 * same bug: a search must never write into a form that is not a search form.
 */
const fs = require('fs');
const path = require('path');
const { JSDOM, VirtualConsole } = require('jsdom');

const ASSETS = path.resolve(__dirname, '../../hotpic-browser-android/app/src/main/assets');
const searchScript = fs.readFileSync(path.join(ASSETS, 'hotpic-search.js'), 'utf8');
const guardScript = fs.readFileSync(path.join(ASSETS, 'hotpic-guard.js'), 'utf8');

function page(html, url) {
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', (error) => console.error('jsdom error:', error.message));
  const dom = new JSDOM(html, {
    url,
    runScripts: 'dangerously',
    pretendToBeVisual: true,
    virtualConsole
  });
  return dom;
}

function withSearch(html, url, query) {
  const dom = page(html, url);
  // jsdom has no navigation: record the submit instead of pretending a page load.
  const proto = dom.window.HTMLFormElement.prototype;
  proto.requestSubmit = function () { this.setAttribute('data-submitted', 'yes'); };
  proto.submit = function () { this.setAttribute('data-submitted', 'yes'); };
  const script = dom.window.document.createElement('script');
  script.textContent = searchScript;
  dom.window.document.body.appendChild(script);
  const outcome = dom.window.__hotpicSearch(query);
  const doc = dom.window.document;
  const form = doc.querySelector('form');
  return { outcome, doc, dom, submitted: form != null && form.getAttribute('data-submitted') === 'yes' };
}

let failed = 0;
function check(name, ok) {
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}`);
  if (!ok) failed++;
}

function untouched(result, selector) {
  const field = result.doc.querySelector(selector);
  return field != null && field.value === '';
}

// ------------------------------------------------------------------ the upload form
const upload = `<html><body>
  <header><a href="/">HotPic</a></header>
  <main class="hp-upload">
    <h1>Upload an album</h1>
    <p class="warning">Fake content is removed.</p>
    <form action="/upload" method="post" enctype="multipart/form-data" id="upload-form">
      <input type="hidden" name="csrf" value="tok">
      <input type="text" name="title" id="title" placeholder="Album title" maxlength="200" required>
      <textarea name="description" placeholder="Description"></textarea>
      <select name="category"><option>Photos</option></select>
      <input type="file" name="files" multiple>
      <button type="submit">Upload</button>
    </form>
  </main>
</body></html>`;

const onUpload = withSearch(upload, 'https://hotpic.cc/upload', 'sunset');
check('upload page is refused', onUpload.outcome === 'skip');
check('upload page: album title untouched', untouched(onUpload, 'input[name=title]'));

// The same upload form on a page that is NOT an upload page (a panel, a modal, a
// leftover template) must still never receive the query - but the header's real search
// box on that page must.
const homeWithUploadPanel = `<html><body>
  <header>
    <form action="/search" method="get" class="header-search">
      <input type="text" name="q" placeholder="Search albums">
    </form>
  </header>
  <main>
    <div class="hp-album-grid"><a href="/album/abc">One</a></div>
    <section class="upload-panel hidden">
      <form action="/upload" method="post" enctype="multipart/form-data">
        <input type="text" name="title" placeholder="Album title">
        <input type="file" name="files">
      </form>
    </section>
  </main>
</body></html>`;

const home = withSearch(homeWithUploadPanel, 'https://hotpic.cc/', 'sunset');
check('home: search box found and submitted', home.outcome === 'submit' && home.submitted);
check('home: query went into the search box', home.doc.querySelector('input[name=q]').value === 'sunset');
check('home: upload title untouched', untouched(home, 'input[name=title]'));
check('home: the box is reported for diagnostics', (() => {
  const last = home.dom.window.__hotpicSearchLast;
  return last != null && last.name === 'q' && last.action === '/search';
})());

// ------------------------------------------------------------------- search shapes
const roles = `<html><body>
  <div role="search"><input type="text" id="site-search"></div>
</body></html>`;
const roleSearch = withSearch(roles, 'https://hotpic.cc/albums', 'sky');
check('role=search box is used', roleSearch.outcome === 'navigate');
check('role=search box has the query', roleSearch.doc.querySelector('#site-search').value === 'sky');

const plainSearchInput = `<html><body>
  <form action="/find" method="get"><input type="search" name="term"></form>
</body></html>`;
const typedSearch = withSearch(plainSearchInput, 'https://hotpic.cc/', 'rain');
check('input[type=search] without a name is used', typedSearch.outcome === 'submit');
check('input[type=search] has the query', typedSearch.doc.querySelector('input[type=search]').value === 'rain');

// A box with no form at all: the site's header box answers by navigating on Enter.
const noForm = `<html><body>
  <nav><input type="search" id="top-search" placeholder="Search"></nav>
</body></html>`;
const bare = withSearch(noForm, 'https://hotpic.cc/', 'moon');
check('box without a form still navigates', bare.outcome === 'navigate');
check('box without a form has the query', bare.doc.querySelector('#top-search').value === 'moon');

// ------------------------------------------------------------- pages with no box
const nothing = `<html><body>
  <main>
    <div><input type="text" name="nickname" placeholder="Your name"></div>
    <form action="/contact"><input type="text" name="subject"><textarea name="body"></textarea></form>
  </main>
</body></html>`;
const noBox = withSearch(nothing, 'https://hotpic.cc/album/xyz', 'sunset');
check('no search box: nothing typed', noBox.outcome === 'none');
check('no search box: nickname untouched', untouched(noBox, 'input[name=nickname]'));
check('no search box: subject untouched', untouched(noBox, 'input[name=subject]'));

// A search-looking name inside a form that also uploads a file is still not a search.
const fileForm = `<html><body>
  <form action="/x" method="post" enctype="multipart/form-data">
    <input type="text" name="q" placeholder="Search">
    <input type="file" name="f">
  </form>
</body></html>`;
const uploadish = withSearch(fileForm, 'https://hotpic.cc/', 'sunset');
check('form with a file input is refused', uploadish.outcome === 'none');
check('form with a file input: query not typed', untouched(uploadish, 'input[name=q]'));

// A hidden box is not a search box.
const hiddenBox = `<html><body>
  <form action="/search" style="display:none"><input type="text" name="q"></form>
</body></html>`;
const hidden = withSearch(hiddenBox, 'https://hotpic.cc/', 'sunset');
check('hidden box is not filled', hidden.outcome === 'none');
check('hidden box value stays empty', untouched(hidden, 'input[name=q]'));

// An empty query never touches the page.
const empty = withSearch(homeWithUploadPanel, 'https://hotpic.cc/', '   ');
check('empty query does nothing', empty.outcome === 'none');
check('empty query leaves the box alone', untouched(empty, 'input[name=q]'));

// ------------------------------------------------------------------------- guard
const guardPage = `<html><head></head><body>
  <div class="download-container" id="dl"><a id="download-button" data-media="/uploads/a.jpg">Download</a></div>
  <div class="hp-album-grid"><a href="/album/one">One</a></div>
  <div class="ad-container" id="ad1">buy</div>
  <ins class="adsbygoogle" id="ad2"></ins>
  <div class="ad-banner" id="ad3">buy</div>
  <div class="popunder" id="ad4">buy</div>
  <iframe id="ad5" src="https://ads.doubleclick.net/x"></iframe>
</body></html>`;

const guardDom = page(guardPage, 'https://hotpic.cc/album/xyz');
const guardElement = guardDom.window.document.createElement('script');
guardElement.textContent = guardScript;
guardDom.window.document.body.appendChild(guardElement);
const guardDoc = guardDom.window.document;

function shown(id) {
  const node = guardDoc.getElementById(id);
  if (node == null) return false;
  const style = guardDom.window.getComputedStyle(node);
  return style.display !== 'none' && style.visibility !== 'hidden';
}

check('guard keeps the download panel visible', shown('dl'));
check('guard keeps the download button visible', shown('download-button'));
check('guard keeps album links visible', guardDoc.querySelector('.hp-album-grid a') != null);
check('guard hides ad-container', !shown('ad1'));
check('guard hides adsbygoogle', !shown('ad2'));
check('guard hides ad-banner', !shown('ad3'));
check('guard hides popunder', !shown('ad4'));
check('guard removes the ad frame', guardDoc.getElementById('ad5') == null);

// The guard installs a 2 s interval; close the window so node can exit.
guardDom.window.close();

if (failed) {
  console.error(`\n${failed} check(s) failed`);
  process.exit(1);
}
console.log('\nAll search and guard checks passed');
