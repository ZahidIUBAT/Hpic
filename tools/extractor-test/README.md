# Extractor test

The album extractor (`hotpic-browser-android/app/src/main/assets/hotpic-extract.js`)
runs inside the WebView, so it is the one piece of the app that can be tested on a
plain desktop. This harness loads it into a synthetic HotPic-style album page with
[jsdom](https://github.com/jsdom/jsdom) and asserts that:

* JSON-LD, DOM images, `<video>` sources, `data-*` attributes, CSS backgrounds,
  inline JSON blobs and `og:` meta tags are all found;
* thumbnails (`_thumb`, `300x300`) collapse into a single album entry;
* video posters are not reported as separate photos;
* site chrome (`/static/logo.png`, 16x16 icons) is ignored;
* item-page links are collected for full-resolution resolving.

```bash
cd tools/extractor-test
npm install
node run.js
```

`fixtures/album.html` is the page under test; extend it whenever a new media
pattern needs support.
