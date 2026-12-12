/*
 * HotPic Browser - album media extractor.
 *
 * Runs in the page (top frame only, HotPic hosts only) and gathers every picture
 * and video it can prove exists:
 *   1. schema.org JSON-LD (Collection / ImageObject / VideoObject)
 *   2. live DOM (img, video, source, data-* attributes, CSS backgrounds)
 *   3. links to item pages, so the native side can resolve full resolution
 *   4. inline <script> URL literals (many galleries ship a JSON blob)
 *   5. og:/twitter: meta tags
 *
 * The result is posted to Kotlin through the HotPicNative bridge, which
 * re-validates every host before anything is shown or downloaded.
 */
(function () {
  'use strict';

  if (window.top !== window) return;
  var SITE = /(^|\.)(hotpic\d*\.(cc|com|net)|kiwi99\.space)$/i;
  if (!SITE.test(location.hostname)) return;

  var IMG_EXT = /^(jpe?g|png|webp|gif|avif|bmp|heic)$/i;
  var VID_EXT = /^(mp4|webm|mov|m4v|mkv|ts)$/i;
  var STREAM_EXT = /^(m3u8|mpd)$/i;
  var ITEM_PATH = /\/(?:photo|photos|picture|pictures|image|images|video|videos|watch|post|posts|p|pic|album|view)\//i;
  var JUNK_PATH = /\/(?:static|assets|theme|themes|logo|logos|icon|icons|avatar|avatars|emoji|smilies|banner|banners|sponsor|ads?)\//i;
  var THUMB_HINT = /(?:thumb|thumbnail|small|tiny|preview|lowres)/i;
  var MAX_MEDIA = 1200;
  var MAX_PAGES = 400;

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
    if (url.protocol !== 'https:') return null;
    if (!SITE.test(url.hostname)) return null;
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
    if (/\.(svg|ico)$/i.test(url.pathname)) return true;
    return false;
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

  function collectJsonLd(store, pages) {
    var scripts = document.querySelectorAll('script[type="application/ld+json"]');
    for (var i = 0; i < scripts.length; i++) {
      var text = scripts[i].textContent || '';
      if (!text || text.length > 1500000) continue;
      var data;
      try { data = JSON.parse(text); } catch (error) { continue; }
      walkJsonLd(data, false, store, pages, 0);
    }
  }

  function walkJsonLd(node, inCollection, store, pages, depth) {
    if (!node || typeof node !== 'object' || depth > 12) return;
    if (Object.prototype.toString.call(node) === '[object Array]') {
      for (var i = 0; i < node.length; i++) walkJsonLd(node[i], inCollection, store, pages, depth + 1);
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
      if (follow) walkJsonLd(child, isCollection, store, pages, depth + 1);
    }
  }

  function addMedia(store, raw, kind, extra) {
    var url = normalize(raw);
    if (!url) return;
    if (looksJunk(url)) return;
    var detected = kindOf(url);
    var finalKind = detected || kind;
    if (!finalKind) return;
    var options = extra || {};
    var page = null;
    if (options.page && isSiteUrl(options.page)) page = String(options.page);
    var key = finalKind + '|' + url.pathname.toLowerCase();
    var poster = options.poster ? normalize(options.poster) : null;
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

  function addPage(pages, raw, title) {
    if (!isSiteUrl(raw)) return;
    var url;
    try { url = new URL(raw, location.href); } catch (error) { return; }
    if (url.pathname === location.pathname) return;
    if (!ITEM_PATH.test(url.pathname)) return;
    var last = url.pathname.split('/').filter(Boolean).pop() || '';
    if (last.length < 2 && !/\d/.test(last)) return;
    var key = url.pathname.toLowerCase();
    if (pages.seen[key]) return;
    if (pages.list.length >= MAX_PAGES) return;
    pages.seen[key] = true;
    pages.list.push({ url: url.href, title: title || null });
  }

  function collectDom(store, pages) {
    var images = document.querySelectorAll('img');
    for (var i = 0; i < images.length; i++) {
      var img = images[i];
      if (img.width > 0 && img.height > 0 && img.width < 48 && img.height < 48) continue;
      var link = img.closest ? img.closest('a[href]') : null;
      var page = null;
      var title = img.getAttribute('alt') || null;
      if (link) {
        page = link.getAttribute('href');
        if (page) addPage(pages, page, title);
      }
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
        addMedia(store, candidates[c], 'image', {
          poster: null,
          title: title,
          page: page
        });
      }
    }

    var videos = document.querySelectorAll('video');
    for (var v = 0; v < videos.length; v++) {
      var video = videos[v];
      var poster = video.getAttribute('poster');
      var pageForVideo = null;
      var anchor = video.closest ? video.closest('a[href]') : null;
      if (anchor) {
        pageForVideo = anchor.getAttribute('href');
        if (pageForVideo) addPage(pages, pageForVideo, null);
      }
      var sources = video.querySelectorAll('source');
      for (var s = 0; s < sources.length; s++) {
        addMedia(store, sources[s].getAttribute('src'), 'video', { poster: poster, page: pageForVideo, title: null });
      }
      addMedia(store, video.getAttribute('data-src'), 'video', { poster: poster, page: pageForVideo, title: null });
      addMedia(store, video.getAttribute('src'), 'video', { poster: poster, page: pageForVideo, title: null });
    }

    var dataNodes = document.querySelectorAll('[data-video],[data-file],[data-media],[data-play],[data-href]');
    for (var d = 0; d < dataNodes.length; d++) {
      var node = dataNodes[d];
      var attrs = ['data-video', 'data-file', 'data-media', 'data-play', 'data-href'];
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
      var kind = i >= 2 && i <= 4 || i === 6 ? 'video' : 'image';
      addMedia(store, content, kind, { poster: null, title: null, page: null });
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
      // JSON blobs usually escape slashes: "https:\/\/host\/file.jpg"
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

  function stripVariant(pathname) {
    var name = String(pathname || '').toLowerCase();
    name = name.replace(/[-_](?:\d{2,4})x(?:\d{2,4})(?=\.[a-z0-9]{2,5}$)/, '');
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

  // "_thumb" and "300x300" copies of the same picture are one album entry.
  function collapseVariants(items) {
    var groups = {};
    var order = [];
    for (var i = 0; i < items.length; i++) {
      var item = items[i];
      var pathname = '';
      try { pathname = new URL(item.url).pathname; } catch (error) { pathname = item.url; }
      var key = item.kind + '|' + stripVariant(pathname);
      var existing = groups[key];
      if (!existing) {
        groups[key] = item;
        order.push(key);
        continue;
      }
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

  // A video poster is a thumbnail of the video, not a separate album item.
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

  var cache = null;
  var cachedAt = 0;

  function collect() {
    var now = Date.now();
    if (cache && now - cachedAt < 1500) return cache;
    var store = { found: {}, order: [], count: 0 };
    var pages = { list: [], seen: {} };
    try { collectJsonLd(store, pages); } catch (error) { }
    try { collectDom(store, pages); } catch (error) { }
    try { collectMeta(store); } catch (error) { }
    try { collectScripts(store); } catch (error) { }

    var media = [];
    for (var o = 0; o < store.order.length; o++) {
      var value = store.found[store.order[o]];
      if (!value) continue;
      media.push(value);
    }
    media = collapseVariants(media);
    media = dropPosters(media);
    cache = {
      media: media,
      pages: pages.list,
      albumTitle: (document.title || '').trim(),
      albumUrl: location.href
    };
    cachedAt = now;
    return cache;
  }

  function pageTitle() {
    var heading = document.querySelector('.hp-album-head__title h1, main.hp-album-main h1, main h1, h1');
    if (heading && heading.textContent && heading.textContent.trim()) {
      return heading.textContent.trim();
    }
    return (document.title || 'HotPic album').trim();
  }

  window.__hotpicExtract = function (post) {
    var data = collect();
    var payload = {
      type: 'album',
      albumTitle: pageTitle(),
      albumUrl: data.albumUrl,
      media: data.media.slice(0, MAX_MEDIA),
      pages: data.pages.slice(0, MAX_PAGES)
    };
    if (post !== false && window.HotPicNative && typeof window.HotPicNative.post === 'function') {
      try {
        window.HotPicNative.post(JSON.stringify(payload));
        return 'posted:' + payload.media.length;
      } catch (error) {
        return 'error';
      }
    }
    return JSON.stringify(payload);
  };

  window.__hotpicCount = function () {
    try {
      return String(collect().media.length);
    } catch (error) {
      return '0';
    }
  };

  // Keep the count fresh for pages that build the gallery after load.
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', function () {
      cache = null;
      window.__hotpicExtract(false);
    }, { once: true });
  }
})();
