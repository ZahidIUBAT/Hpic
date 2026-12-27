/*
 * HotPic Browser - document-start guard.
 *
 * Registered through WebViewCompat.addDocumentStartJavaScript, so it runs before
 * any page script. It removes the usual pop-up/ad surfaces by CSS (cheap, and it
 * also applies to nodes injected later) and stubs the dialog APIs that these
 * sites abuse. Real request blocking happens natively in AdBlocker.kt.
 */
(function () {
  'use strict';

  if (window.top !== window) return;            // frames are handled natively
  if (window.__hpGuardInstalled) return;
  window.__hpGuardInstalled = true;

  var noop = function () {};

  try {
    window.open = function () { return null; };
    window.alert = noop;
    window.print = noop;
    window.confirm = function () { return false; };
  } catch (error) { /* some pages freeze these; ignore */ }

  // Kill "are you sure you want to leave?" traps without breaking real navigation.
  try {
    window.onbeforeunload = null;
    window.addEventListener('beforeunload', function (event) {
      if (event && typeof event.stopImmediatePropagation === 'function') {
        event.stopImmediatePropagation();
      }
    }, true);
  } catch (error) { /* ignore */ }

  // Token-prefixed matches only (`[class^="ad-"], [class*=" ad-"]`), never a bare
  // substring: `[class*="ad-container"]` also matches "downlo**ad-container**", which
  // hid the site's own download panel - and a hidden panel is a page that looks broken.
  var HIDE = [
    '.adsbygoogle',
    'ins.adsbygoogle',
    '[data-ad-slot]',
    '[data-ad-client]',
    '[id^="google_ads"]',
    '[id*="div-gpt-ad"]',
    '[class^="advert"]', '[class*=" advert"]',
    '[id^="advert"]', '[id*=" advert"]',
    '[class^="ad-banner"]', '[class*=" ad-banner"]',
    '[class^="ad-container"]', '[class*=" ad-container"]',
    '[class^="ad-wrapper"]', '[class*=" ad-wrapper"]',
    '[class^="ad-slot"]', '[class*=" ad-slot"]',
    '[class^="ad-unit"]', '[class*=" ad-unit"]',
    '[class^="adsbygoogle"]',
    '[class^="popunder"]', '[class*=" popunder"]', '[id^="popunder"]',
    '[class^="pop-up-ad"]', '[class*=" pop-up-ad"]',
    '[class^="popup-ad"]', '[class*=" popup-ad"]',
    '[class^="sticky-ad"]', '[class*=" sticky-ad"]',
    '[class^="sponsor-box"]', '[class*=" sponsor-box"]',
    '[class^="push-notification"]', '[class*=" push-notification"]',
    '[id^="push-notification"]',
    '[class^="notification-prompt"]', '[class*=" notification-prompt"]',
    '[class^="anti-adblock"]', '[class*=" anti-adblock"]', '[id^="anti-adblock"]',
    'iframe[src*="doubleclick"]',
    'iframe[src*="googlesyndication"]',
    'iframe[src*="adsterra"]',
    'iframe[src*="popads"]',
    'iframe[src*="popcash"]',
    'iframe[src*="propellerads"]',
    'iframe[src*="exoclick"]',
    'iframe[src*="trafficjunky"]',
    'iframe[src*="onclickads"]',
    'iframe[src*="hilltopads"]',
    'iframe[src*="pushground"]',
    'iframe[src*="adnxs"]'
  ];

  var AD_FRAME = /(doubleclick|googlesyndication|googleadservices|adnxs|adsterra|popads|popcash|propellerads|propellerclick|onclickads|exoclick|exosrv|trafficjunky|hilltopads|pushground|clickadu|adcash|zedo|taboola|outbrain|mgid|revcontent)/i;

  function installStyle() {
    if (document.getElementById('hp-guard-style')) return;
    var target = document.head || document.documentElement;
    if (!target) return;
    var style = document.createElement('style');
    style.id = 'hp-guard-style';
    style.type = 'text/css';
    style.textContent = HIDE.map(function (selector) {
      return selector + '{display:none !important;visibility:hidden !important;}';
    }).join('') + 'html{overscroll-behavior-y:none;}';
    target.appendChild(style);
  }

  function scrubFrames() {
    var removed = 0;
    var nodes = document.querySelectorAll('iframe[src], frame[src]');
    for (var i = 0; i < nodes.length && removed < 120; i++) {
      var node = nodes[i];
      var src = node.getAttribute('src') || '';
      if (!AD_FRAME.test(src)) continue;
      if (node.parentNode) node.parentNode.removeChild(node);
      removed++;
    }
    return removed;
  }

  installStyle();
  scrubFrames();

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', function () {
      installStyle();
      scrubFrames();
    }, { once: true });
  }

  // Catch late-injected ad frames for the first ~20 seconds, then stop.
  var rounds = 0;
  var timer = window.setInterval(function () {
    rounds++;
    installStyle();
    scrubFrames();
    if (rounds >= 10 || !document.documentElement) {
      window.clearInterval(timer);
    }
  }, 2000);
})();
