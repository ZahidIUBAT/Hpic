# Page engine test

`hotpic-browser-android/app/src/main/assets/hotpic-page.js` runs inside the hidden
WebView, so it is the one piece of the app that can be tested on a plain desktop. This
harness loads it into synthetic HotPic-style pages with
[jsdom](https://github.com/jsdom/jsdom) and checks what `__hotpicPage()` reports.

```bash
cd tools/extractor-test
npm install
node run.js
```

## `fixtures/album.html` → album page

* JSON-LD, DOM images, `<video>` sources, `data-*` attributes, CSS backgrounds, inline
  JSON blobs and `og:` meta tags are all found;
* thumbnail variants (`_thumb`, `300x300`) collapse into a single entry;
* video posters are not reported as separate photos;
* site chrome (`/static/logo.png`, 16x16 icons) is ignored;
* item-page links are collected.

## `fixtures/list.html` → home / list page

* album cards are read with title (attribute or heading), cover (`src`/`data-src`) and
  file count;
* cards are de-duplicated by URL and non-album links (`/photo/`, `/video/`) are ignored;
* the site's own nav links (`home`, `albums`, `random`, `search`) are returned as
  `{label, url}` objects;
* `pageType` distinguishes an album page from a list page.

Extend the fixtures whenever a new page pattern needs support; CI runs this suite before
building the APK.
