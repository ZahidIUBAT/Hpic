/*
 * HotPic Browser - page introspection.
 *
 * Runs inside the hidden engine WebView (top frame, HotPic hosts only) and turns a
 * page into JSON for the native UI:
 *   - albums: album cards for the home feed (url, title, cover, count)
 *   - nav:    the site's own section links (Albums / Recent / Random ...)
 *   - media:  pictures and videos of the current album
 *   - pages:  item links, used to resolve full resolution
 *
 * __hotpicPage()        -> JSON string
 * __hotpicScroll(n)     -> scrolls the page to trigger lazy loading / infinite scroll
 */
(function () {
  'use strict';

  if (window.top !== window) return;
  var SITE = /(^|\.)(hotpic\d*\.(cc|com|net)|kiwi99\.space)$/i;
  if (!SITE.test(location.hostname)) return;

  var IMG_EXT = /^(jpe?g|png|webp|gif|avif|bmp|heic)$/i;
  var VID_EXT = /^(mp4|webm|mov|m4v|mkv|ts)$/i;
  var STREAM_EXT = /^(m3u8|mpd)$/i;
  // Item routes: /i/<id> and /v/<id> on the live site, plus the longer aliases.
  var ITEM_PATH = /\/(?:i|x|v|image|photo|photos|picture|pictures|images|video|videos|watch|post|posts|p|pic|view)\/[A-Za-z0-9_-]{2,}/i;
  var ALBUM_PATH = /\/album\//i;
  var JUNK_PATH = /\/(?:static|assets|theme|themes|logo|logos|icon|icons|avatar|avatars|emoji|smilies|banner|banners|sponsor|ads?)\//i;
  var THUMB_HINT = /(?:thumb|thumbnail|small|tiny|preview|lowres)/i;
  var MAX_MEDIA = 1500;
  var MAX_ALBUMS = 150;

  function isSiteUrl(value) {
    try {
      var url = new URL(value, location.href);
      return (url.protocol === 'https:' || url.protocol === 'http:') && SITE.test(url.hostname);
    } catch (error) {
      return false;
    }
  }

  function normalize(raw) {
    if (typeof raw !== 'string') return null;
    var text = raw.trim();
    if (!text || text.length > 2048) return null;
    if (/^(data|blob|javascript|about):/i.test(text)) return null;
    var url;
    try {
      url = new URL(text, location.href);
    } catch (error) {
      return null;
    }
    if (url.protocol === 'http:') url.protocol = 'https:';
    if (url.protocol !== 'https:' || !SITE.test(url.hostname)) return null;
    return url;
  }

  function extensionOf(url) {
    var match = url.pathname.match(/\.([a-z0-9]{2,5})$/i);
    return match ? match[1].toLowerCase() : '';
  }

  function kindOf(url) {
    var ext = extensionOf(url);
    if (IMG_EXT.test(ext)) return 'image';
    if (VID_EXT.test(ext) || STREAM_EXT.test(ext)) return 'video';
    return null;
  }

  function looksJunk(url) {
    if (JUNK_PATH.test(url.pathname)) return true;
    return /\.(svg|ico)$/i.test(url.pathname);
  }

  function textOf(node) {
    if (!node) return '';
    var value = node.textContent || '';
    return value.replace(/\s+/g, ' ').trim();
  }

  function firstFromSrcset(value) {
    if (!value) return null;
    var parts = String(value).split(',');
    for (var i = 0; i < parts.length; i++) {
      var candidate = parts[i].trim().split(/\s+/)[0];
      if (candidate) return candidate;
    }
    return null;
  }

  // ------------------------------------------------------------ media store

  function makeStore() {
    return { found: {}, order: [], count: 0 };
  }

  function addMedia(store, raw, kind, extra) {
    var url = normalize(raw);
    if (!url || looksJunk(url)) return;
    var finalKind = kindOf(url) || kind;
    if (!finalKind) return;
    var options = extra || {};
    var page = null;
    if (options.page && isSiteUrl(options.page)) page = String(options.page);
    var poster = options.poster ? normalize(options.poster) : null;
    var key = finalKind + '|' + url.pathname.toLowerCase();
    var existing = store.found[key];
    if (!existing) {
      if (store.count >= MAX_MEDIA) return;
      store.count++;
      store.found[key] = {
        url: url.href,
        kind: finalKind,
        poster: poster ? poster.href : null,
        page: page,
        title: options.title || null
      };
      store.order.push(key);
      return;
    }
    if (!existing.poster && poster) existing.poster = poster.href;
    if (!existing.page && page) existing.page = page;
    if (!existing.title && options.title) existing.title = options.title;
  }

  function collapseVariants(items) {
    var groups = {};
    var order = [];
    for (var i = 0; i < items.length; i++) {
      var item = items[i];
      var pathname = '';
      try { pathname = new URL(item.url).pathname; } catch (error) { pathname = item.url; }
      var key = item.kind + '|' + stripVariant(pathname);
      if (!groups[key]) {
        groups[key] = item;
        order.push(key);
        continue;
      }
      var existing = groups[key];
      var winner = quality(item) > quality(existing) ? item : existing;
      var loser = winner === item ? existing : item;
      groups[key] = {
        url: winner.url,
        kind: winner.kind,
        poster: winner.poster || loser.poster || null,
        page: winner.page || loser.page || null,
        title: winner.title || loser.title || null
      };
    }
    var result = [];
    for (var o = 0; o < order.length; o++) {
      if (groups[order[o]]) result.push(groups[order[o]]);
    }
    return result;
  }

  function stripVariant(pathname) {
    var name = String(pathname || '').toLowerCase();
    name = name.replace(/[-_](\d{2,4})x(\d{2,4})(?=\.[a-z0-9]{2,5}$)/, '');
    name = name.replace(/[-_](?:thumb|thumbnail|small|tiny|preview|lowres)(?=[-_.])/g, '');
    return name;
  }

  function quality(item) {
    var score = 0;
    if (!THUMB_HINT.test(item.url)) score += 4;
    if (item.page) score += 2;
    if (item.poster) score += 1;
    return score;
  }

  function dropPosters(items) {
    var posters = {};
    for (var i = 0; i < items.length; i++) {
      if (items[i].kind === 'video' && items[i].poster) posters[items[i].poster] = true;
    }
    var result = [];
    for (var j = 0; j < items.length; j++) {
      var item = items[j];
      if (item.kind === 'image' && posters[item.url]) continue;
      result.push(item);
    }
    return result;
  }

  // --------------------------------------------------------------- collectors

  function collectJsonLd(store) {
    var scripts = document.querySelectorAll('script[type="application/ld+json"]');
    for (var i = 0; i < scripts.length; i++) {
      var text = scripts[i].textContent || '';
      if (!text || text.length > 1500000) continue;
      var data;
      try { data = JSON.parse(text); } catch (error) { continue; }
      walkJsonLd(data, false, store, 0);
    }
  }

  function walkJsonLd(node, inCollection, store, depth) {
    if (!node || typeof node !== 'object' || depth > 12) return;
    if (Object.prototype.toString.call(node) === '[object Array]') {
      for (var i = 0; i < node.length; i++) walkJsonLd(node[i], inCollection, store, depth + 1);
      return;
    }
    var types = Array.isArray(node['@type']) ? node['@type'] : [node['@type']];
    var lowered = [];
    for (var t = 0; t < types.length; t++) {
      if (types[t]) lowered.push(String(types[t]).toLowerCase());
    }
    var isCollection = inCollection ||
      lowered.indexOf('collection') >= 0 ||
      lowered.indexOf('itemlist') >= 0 ||
      lowered.indexOf('imagegallery') >= 0 ||
      lowered.indexOf('mediagallery') >= 0;
    var isVideo = lowered.indexOf('videoobject') >= 0;
    var isImage = lowered.indexOf('imageobject') >= 0;

    if (isVideo || isImage) {
      var rawUrl = node.contentUrl || node.contentURL || node.embedUrl || node.url;
      var poster = node.thumbnailUrl || node.thumbnail || node.image || null;
      if (poster && typeof poster === 'object') poster = poster.url || poster.contentUrl || null;
      addMedia(store, rawUrl, isVideo ? 'video' : 'image', {
        poster: typeof poster === 'string' ? poster : null,
        title: typeof node.name === 'string' ? node.name : (typeof node.caption === 'string' ? node.caption : null),
        page: typeof node.mainEntityOfPage === 'string' ? node.mainEntityOfPage : null
      });
    }

    for (var key in node) {
      if (!Object.prototype.hasOwnProperty.call(node, key)) continue;
      if (key === '@context' || key === '@type') continue;
      var child = node[key];
      if (!child || typeof child !== 'object') continue;
      var follow = key === 'hasPart' || key === 'itemListElement' || key === 'associatedMedia' ||
        key === 'image' || key === 'video' || key === '@graph' || isCollection;
      if (follow) walkJsonLd(child, isCollection, store, depth + 1);
    }
  }

  function collectDom(store) {
    var images = document.querySelectorAll('img');
    for (var i = 0; i < images.length; i++) {
      var img = images[i];
      if (img.width > 0 && img.height > 0 && img.width < 48 && img.height < 48) continue;
      var link = img.closest ? img.closest('a[href]') : null;
      var page = link ? link.getAttribute('href') : null;
      var title = img.getAttribute('alt') || null;
      var candidates = [
        img.getAttribute('data-original'),
        img.getAttribute('data-full'),
        img.getAttribute('data-large'),
        img.getAttribute('data-src'),
        img.getAttribute('data-lazy-src'),
        img.currentSrc,
        img.getAttribute('src'),
        firstFromSrcset(img.getAttribute('srcset'))
      ];
      for (var c = 0; c < candidates.length; c++) {
        if (!candidates[c]) continue;
        addMedia(store, candidates[c], 'image', { poster: null, title: title, page: page });
      }
    }

    var videos = document.querySelectorAll('video');
    for (var v = 0; v < videos.length; v++) {
      var video = videos[v];
      var poster = video.getAttribute('poster');
      var anchor = video.closest ? video.closest('a[href]') : null;
      var pageForVideo = anchor ? anchor.getAttribute('href') : null;
      var sources = video.querySelectorAll('source');
      for (var s = 0; s < sources.length; s++) {
        addMedia(store, sources[s].getAttribute('src'), 'video', { poster: poster, page: pageForVideo, title: null });
      }
      addMedia(store, video.getAttribute('data-src'), 'video', { poster: poster, page: pageForVideo, title: null });
      addMedia(store, video.getAttribute('src'), 'video', { poster: poster, page: pageForVideo, title: null });
    }

    var dataNodes = document.querySelectorAll('[data-video],[data-file],[data-media],[data-play]');
    for (var d = 0; d < dataNodes.length; d++) {
      var node = dataNodes[d];
      var attrs = ['data-video', 'data-file', 'data-media', 'data-play'];
      for (var a = 0; a < attrs.length; a++) {
        var value = node.getAttribute(attrs[a]);
        if (!value) continue;
        var normalized = normalize(value);
        if (!normalized) continue;
        var kind = kindOf(normalized);
        if (kind) addMedia(store, value, kind, { poster: node.getAttribute('data-poster'), page: null, title: null });
      }
    }

    var styled = document.querySelectorAll('[style*="background-image"]');
    for (var b = 0; b < styled.length && b < 400; b++) {
      var style = styled[b].getAttribute('style') || '';
      var match = style.match(/url\((['"]?)([^'")]+)\1\)/i);
      if (match) addMedia(store, match[2], 'image', { poster: null, title: null, page: null });
    }
  }

  function collectMeta(store) {
    var props = [
      'og:image', 'og:image:secure_url', 'og:video', 'og:video:url',
      'og:video:secure_url', 'twitter:image', 'twitter:player:stream'
    ];
    for (var i = 0; i < props.length; i++) {
      var meta = document.querySelector('meta[property="' + props[i] + '"], meta[name="' + props[i] + '"]');
      if (!meta) continue;
      var content = meta.getAttribute('content');
      if (!content) continue;
      var isVideo = (i >= 2 && i <= 4) || i === 6;
      addMedia(store, content, isVideo ? 'video' : 'image', { poster: null, title: null, page: null });
    }
    var preloads = document.querySelectorAll('link[rel="preload"][as="video"], link[rel="preload"][as="image"]');
    for (var p = 0; p < preloads.length; p++) {
      var href = preloads[p].getAttribute('href');
      var preloadKind = preloads[p].getAttribute('as') === 'video' ? 'video' : 'image';
      addMedia(store, href, preloadKind, { poster: null, title: null, page: null });
    }
  }

  function collectScripts(store) {
    var scripts = document.querySelectorAll('script:not([src])');
    var budget = 4000000;
    var absolute = /(?:https?:)?\/\/[a-z0-9.\-]+(?::\d+)?\/[^"'\\\s<>()]+?\.(?:jpe?g|png|webp|gif|avif|mp4|webm|m3u8)(?:\?[^"'\\\s<>()]*)?/gi;
    var relative = /["'](\/(?!\/)[^"']+?\.(?:jpe?g|png|webp|gif|avif|mp4|webm|m3u8))(?:["'])/gi;
    for (var i = 0; i < scripts.length && budget > 0; i++) {
      var text = scripts[i].textContent || '';
      budget -= text.length;
      if (text.length < 8) continue;
      if (text.indexOf('\\/') >= 0) text = text.split('\\/').join('/');
      var match;
      absolute.lastIndex = 0;
      while ((match = absolute.exec(text)) !== null) {
        addMedia(store, match[0], null, { poster: null, title: null, page: null });
        if (store.count >= MAX_MEDIA) break;
      }
      relative.lastIndex = 0;
      while ((match = relative.exec(text)) !== null) {
        addMedia(store, match[1], null, { poster: null, title: null, page: null });
        if (store.count >= MAX_MEDIA) break;
      }
    }
  }

  // ------------------------------------------------------------ album cards

  function coverOf(anchor) {
    var img = anchor.querySelector('img');
    if (!img) {
      var parent = anchor.parentElement;
      if (parent) img = parent.querySelector('img');
    }
    if (!img) return null;
    var raw = img.getAttribute('data-src') || img.getAttribute('data-original') ||
      img.currentSrc || img.getAttribute('src') || firstFromSrcset(img.getAttribute('srcset'));
    var url = raw ? normalize(raw) : null;
    return url ? url.href : null;
  }

  function cleanTitle(value) {
    return String(value || '')
      .replace(/\s+/g, ' ')
      .replace(/^[\s·•|\-–—]+|[\s·•|\-–—]+$/g, '')
      .trim();
  }

  function countFrom(text) {
    var match = String(text || '').match(/(\d+)\s*(?:photos?|pics?|pictures?|images?|files?|videos?|items?|media)/i);
    if (match) return parseInt(match[1], 10) || 0;
    return 0;
  }

  function collectAlbums() {
    var found = {};
    var order = [];
    var anchors = document.querySelectorAll('a[href]');
    for (var i = 0; i < anchors.length && order.length < MAX_ALBUMS; i++) {
      var anchor = anchors[i];
      var href = anchor.getAttribute('href');
      if (!href || href.indexOf('/album/') < 0) continue;
      var url = normalize(href);
      if (!url || !ALBUM_PATH.test(url.pathname)) continue;
      if (url.pathname === location.pathname) continue;

      var heading = anchor.querySelector('h1,h2,h3,h4,h5,[class*="title"],[class*="name"]');
      var title = cleanTitle(
        anchor.getAttribute('title') ||
        textOf(heading) ||
        (anchor.querySelector('img') ? anchor.querySelector('img').getAttribute('alt') : '') ||
        textOf(anchor)
      );
      if (!title) title = 'Album';

      var label = textOf(anchor);
      var count = countFrom(label) || countFrom(title);
      var cover = coverOf(anchor);
      var key = url.pathname.toLowerCase();
      if (!found[key]) {
        found[key] = { url: url.href, title: title, cover: cover, count: count };
        order.push(key);
      } else {
        if (!found[key].cover && cover) found[key].cover = cover;
        if (found[key].count === 0 && count > 0) found[key].count = count;
        if ((!found[key].title || found[key].title === 'Album') && title !== 'Album') found[key].title = title;
      }
    }
    var albums = [];
    for (var o = 0; o < order.length; o++) albums.push(found[order[o]]);
    return albums;
  }

  function collectNav() {
    var wanted = /^(home|albums?|all|recent|latest|new|popular|trending|random|search|explore|gallery)$/i;
    var out = {};
    var anchors = document.querySelectorAll('a[href]');
    for (var i = 0; i < anchors.length; i++) {
      var label = cleanTitle(textOf(anchors[i]));
      if (!label || label.length > 24 || !wanted.test(label)) continue;
      var url = normalize(anchors[i].getAttribute('href'));
      if (!url) continue;
      var key = label.toLowerCase();
      if (!out[key]) out[key] = { label: label, url: url.href };
    }
    return out;
  }

  function pageTitle() {
    var heading = document.querySelector('.hp-album-head__title h1, main.hp-album-main h1, main h1, h1');
    var fromHeading = textOf(heading);
    if (fromHeading) return fromHeading;
    return cleanTitle(document.title || 'HotPic');
  }

  /**
   * Album grids link to item pages and only show a thumbnail. That link list is the
   * album's real table of contents, so the app reads each item page for the file.
   */
  function collectAlbumItems() {
    if (!ALBUM_PATH.test(location.pathname)) return [];
    var gallery = document.querySelector('main.hp-album-main .hp-album-grid') ||
      document.querySelector('.hp-album-main .hp-album-grid') ||
      document.querySelector('#album-grid, .album-grid, #album-images, .album-gallery');
    if (!gallery) return [];
    var out = [];
    var seen = {};
    var anchors = gallery.querySelectorAll('a[href]');
    for (var i = 0; i < anchors.length && out.length < 1500; i++) {
      var anchor = anchors[i];
      var url = normalize(anchor.getAttribute('href'));
      if (!url || !ITEM_PATH.test(url.pathname)) continue;
      if (seen[url.pathname]) continue;
      seen[url.pathname] = true;
      var img = anchor.querySelector('img');
      var thumb = null;
      if (img) {
        var nodes = [
          img.getAttribute('data-src'),
          img.getAttribute('data-original'),
          img.getAttribute('data-lazy-src'),
          img.currentSrc,
          img.getAttribute('src'),
          firstFromSrcset(img.getAttribute('srcset'))
        ];
        for (var c = 0; c < nodes.length; c++) {
          if (!nodes[c]) continue;
          var candidate = normalize(nodes[c]);
          if (candidate) { thumb = candidate.href; break; }
        }
      }
      out.push({
        page: url.href,
        thumb: thumb,
        kind: /^\/(v|video)\//i.test(url.pathname) ? 'video' : 'image',
        title: img ? (img.getAttribute('alt') || null) : null
      });
    }
    return out;
  }

  /**
   * Item links anywhere on the page.
   *
   * Album grids are handled by collectAlbumItems(), but a search result, a tag page or
   * a "related" strip lists item pages outside any grid. Those are still results, and
   * without this they were invisible to the app.
   */
  function collectAnyItems() {
    var out = [];
    var seen = {};
    var anchors = document.querySelectorAll('a[href]');
    for (var i = 0; i < anchors.length && out.length < 600; i++) {
      var anchor = anchors[i];
      var url = normalize(anchor.getAttribute('href'));
      if (!url) continue;
      if (!ITEM_PATH.test(url.pathname)) continue;
      if (seen[url.pathname]) continue;
      seen[url.pathname] = true;
      var img = anchor.querySelector('img');
      var thumb = null;
      if (img) {
        var nodes = [
          img.getAttribute('data-src'),
          img.getAttribute('data-original'),
          img.getAttribute('data-lazy-src'),
          img.currentSrc,
          img.getAttribute('src'),
          firstFromSrcset(img.getAttribute('srcset'))
        ];
        for (var c = 0; c < nodes.length; c++) {
          if (!nodes[c]) continue;
          var candidate = normalize(nodes[c]);
          if (candidate) { thumb = candidate.href; break; }
        }
      }
      out.push({
        page: url.href,
        thumb: thumb,
        kind: /^\/(v|video|watch)\//i.test(url.pathname) ? 'video' : 'image',
        title: cleanTitle(
          anchor.getAttribute('title') ||
          (img ? img.getAttribute('alt') : '') ||
          textOf(anchor)
        ) || null
      });
    }
    return out;
  }

  /** Tag / category links: the site's own filters, whatever route it uses. */
  function collectTags() {
    var out = [];
    var seen = {};
    var anchors = document.querySelectorAll('a[href]');
    for (var i = 0; i < anchors.length && out.length < 120; i++) {
      var anchor = anchors[i];
      var url = normalize(anchor.getAttribute('href'));
      if (!url) continue;
      var path = url.pathname.toLowerCase();
      var isTag = /^\/t\/[a-z0-9_-]+\/?$/.test(path) ||
        /^\/tags?\/[a-z0-9_-]+\/?$/.test(path) ||
        /\/tag\//.test(path);
      if (!isTag) continue;
      if (seen[path]) continue;
      seen[path] = true;
      var label = cleanTitle(anchor.getAttribute('title') || textOf(anchor));
      if (!label) label = path.split('/').filter(Boolean).pop();
      out.push({ label: label, url: url.href });
    }
    return out;
  }

  function collectMedia() {
    var store = makeStore();
    try { collectJsonLd(store); } catch (error) { }
    try { collectDom(store); } catch (error) { }
    try { collectMeta(store); } catch (error) { }
    try { collectScripts(store); } catch (error) { }
    var media = [];
    for (var o = 0; o < store.order.length; o++) {
      var value = store.found[store.order[o]];
      if (value) media.push(value);
    }
    return dropPosters(collapseVariants(media));
  }

  var cache = null;
  var cachedAt = 0;

  window.__hotpicPage = function () {
    var now = Date.now();
    if (cache && now - cachedAt < 1200) return JSON.stringify(cache);
    var media = [];
    var items = [];
    var albums = [];
    var nav = {};
    try { media = collectMedia(); } catch (error) { }
    try { items = collectAlbumItems(); } catch (error) { }
    if (!items.length) {
      // Not an album page: a search or tag page lists items directly.
      try { items = collectAnyItems(); } catch (error) { }
    }
    try { albums = collectAlbums(); } catch (error) { }
    try { nav = collectNav(); } catch (error) { }
    var tags = [];
    try { tags = collectTags(); } catch (error) { }

    // A list page shows album cards whose covers look like media; an album page
    // shows many media files that are not covers of other albums.
    var coverSet = {};
    for (var a = 0; a < albums.length; a++) {
      if (albums[a].cover) coverSet[albums[a].cover] = true;
    }
    var nonCoverMedia = 0;
    for (var m = 0; m < media.length; m++) {
      if (!coverSet[media[m].url]) nonCoverMedia++;
    }

    var type = 'other';
    if (ALBUM_PATH.test(location.pathname)) {
      type = 'album';
    } else if (albums.length >= 2 && nonCoverMedia <= albums.length) {
      type = 'list';
    } else if (media.length > 0) {
      type = 'album';
    } else if (albums.length > 0) {
      type = 'list';
    }

    var pages = [];
    if (type === 'album') {
      var seen = {};
      for (var i = 0; i < media.length && pages.length < 400; i++) {
        var page = media[i].page;
        if (!page) continue;
        var url = normalize(page);
        if (!url || url.pathname === location.pathname) continue;
        if (!ITEM_PATH.test(url.pathname) && !/\d/.test(url.pathname)) continue;
        if (seen[url.pathname]) continue;
        seen[url.pathname] = true;
        pages.push(url.href);
      }
    }

    cache = {
      pageType: type,
      url: location.href,
      title: pageTitle(),
      albums: albums,
      nav: nav,
      tags: tags,
      media: media,
      items: items,
      pages: pages,
      albumUrl: location.href
    };
    cachedAt = now;
    return JSON.stringify(cache);
  };

  /** Drops the short-lived extraction cache (used after a search is submitted). */
  window.__hotpicReset = function () {
    cache = null;
    cachedAt = 0;
    return true;
  };

  window.__hotpicCount = function () {
    try {
      var data = JSON.parse(window.__hotpicPage());
      return String(data.media.length);
    } catch (error) {
      return '0';
    }
  };

  window.__hotpicScroll = function (toEnd) {
    var target = toEnd === false ? 0 : 1;
    var best = null;
    var candidates = [document.scrollingElement, document.documentElement, document.body];
    var divs = document.querySelectorAll('div,main,section');
    for (var i = 0; i < divs.length && i < 600; i++) {
      candidates.push(divs[i]);
    }
    for (var c = 0; c < candidates.length; c++) {
      var node = candidates[c];
      if (!node || typeof node.scrollHeight !== 'number') continue;
      if (node.scrollHeight <= node.clientHeight + 4) continue;
      if (!best || node.scrollHeight > best.scrollHeight) best = node;
    }
    var height = 0;
    if (best) {
      best.scrollTop = target ? best.scrollHeight : 0;
      height = best.scrollHeight;
    }
    try { window.scrollTo(0, target ? document.body.scrollHeight : 0); } catch (error) { }
    return height;
  };

  window.__hotpicReady = true;
})();
