/*
 * HotPic Browser - the site's own search box.
 *
 * The one rule this file exists to keep: a query may only ever be typed into a field
 * that is really a search box. "The first visible text input on the page" was the old
 * rule, and on the upload form that input is called "Album title" - so a search filled
 * in an album title and submitted the upload form.
 *
 * So an input is scored, and the best one is only used when the score says search:
 *
 *   input[type=search]                       50
 *   form action mentions search/find/query   40
 *   name/id/placeholder says q, query, ...   30
 *   inside [role=search], header or nav      20
 *   inside .search / [class*=search]         15
 *
 * Anything below SEARCH_MIN is refused, and so is every field inside an upload, create,
 * edit, settings, account, profile or login page, inside a form that carries a file
 * input, a textarea or a multipart body, or whose own label says title, description,
 * caption, comment, email, password or username. When nothing qualifies nothing is
 * typed anywhere and the answer is "none" (or "skip" on a form page).
 *
 * window.__hotpicSearch(query) returns:
 *   'submit'   - the box's form was submitted
 *   'navigate' - Enter/button pressed instead (a box without a form)
 *   'none'     - no search box on this page (nothing was touched)
 *   'skip'     - this page is a form, not a list (nothing was touched)
 *   'error'    - the script itself failed
 */
(function () {
  'use strict';

  var SEARCH_MIN = 25;

  /** How many plausible fields get the expensive visibility and form checks. */
  var MAX_CHECKS = 6;

  var FORM_PAGES = [
    'upload', 'create', 'edit', 'settings', 'account', 'profile',
    'login', 'register', 'signup', 'submit', 'new'
  ];

  var CONTENT_WORDS = /(title|description|caption|comment|email|password|passwd|username|login|album-name|album_title)/i;
  var SEARCH_WORDS = /(search|find|query|keyword|buscar|recherche|szukaj)/i;
  var SEARCH_NAMES = /^(q|s|query|keyword|keywords|k|term|search|searchterm|search_term|search-query|search_query|words|text)$/i;

  window.__hotpicSearchLast = null;

  function onFormPage() {
    var path = (location.pathname || '').toLowerCase();
    for (var i = 0; i < FORM_PAGES.length; i++) {
      var word = FORM_PAGES[i];
      if (path.indexOf('/' + word) >= 0 || path.indexOf(word + '/') === 0) return true;
    }
    return false;
  }

  function hiddenStyle(node) {
    if (!node) return false;
    if (node.hidden) return true;
    if ((node.getAttribute && node.getAttribute('aria-hidden')) === 'true') return true;
    var style = null;
    try {
      style = window.getComputedStyle ? window.getComputedStyle(node) : null;
    } catch (error) {
      style = null;
    }
    if (!style) return false;
    if (style.display === 'none') return true;
    if (style.visibility === 'hidden' || style.visibility === 'collapse') return true;
    if (style.opacity === '0') return true;
    return false;
  }

  /**
   * Whether a person could tap this field.
   *
   * Deliberately no layout metrics: a WebView reports offsetWidth/offsetHeight as 0
   * until the page has been laid out, and a `position: fixed` element has no offsetParent
   * at all - so the old "is it laid out yet" test called real header search boxes
   * invisible. What is left is the CSS that actually decides it, checked on the field and
   * on every ancestor (a field inside a collapsed panel is not usable).
   */
  function visible(el) {
    if (!el) return false;
    for (var node = el; node && node.nodeType === 1; node = node.parentElement) {
      if (hiddenStyle(node)) return false;
    }
    return true;
  }

  function usable(el) {
    if (!el) return false;
    var type = (el.type || 'text').toLowerCase();
    if (type !== 'text' && type !== 'search' && type !== '') return false;
    if (el.disabled || el.readOnly) return false;
    if (!visible(el)) return false;
    var form = el.form || el.closest('form');
    if (form) {
      var action = (form.getAttribute('action') || '').toLowerCase();
      for (var i = 0; i < FORM_PAGES.length; i++) {
        if (action.indexOf(FORM_PAGES[i]) >= 0) return false;
      }
      if (form.querySelector('input[type=file]')) return false;
      if (form.querySelector('textarea')) return false;
      var enctype = (form.getAttribute('enctype') || '').toLowerCase();
      if (enctype.indexOf('multipart') >= 0) return false;
    }
    var own = [
      el.name, el.id, el.className, el.getAttribute('placeholder'),
      el.getAttribute('aria-label'), el.getAttribute('title'), el.getAttribute('autocomplete')
    ].join(' ');
    if (CONTENT_WORDS.test(own) && !SEARCH_WORDS.test(own)) return false;
    return true;
  }

  /** The attributes that say what a field is, in one lowercase string. */
  function hintsOf(el) {
    return [
      el.name, el.id, el.className, el.getAttribute('placeholder'),
      el.getAttribute('aria-label'), el.getAttribute('title'), el.getAttribute('autocomplete')
    ].join(' ').toLowerCase();
  }

  /**
   * The cheap half of the score: attributes only.
   *
   * Nothing here touches layout or the selector engine, because this runs for *every*
   * input on the page - a busy page has hundreds. Measured at 344 ms for 500 inputs when
   * the expensive checks were done first (a `getComputedStyle` walk per input per
   * ancestor, plus two `closest()` calls with attribute selectors); at 2-5 ms this way.
   * Anything scoring 0 is not worth a second look.
   */
  function quickScore(el) {
    var type = (el.type || 'text').toLowerCase();
    if (type !== 'text' && type !== 'search' && type !== '') return 0;
    if (el.disabled || el.readOnly) return 0;
    var points = 0;
    if (type === 'search') points += 50;
    if (SEARCH_NAMES.test((el.name || '').trim())) points += 30;
    if (SEARCH_WORDS.test(hintsOf(el))) points += 30;
    var form = el.form;
    if (form) {
      var action = (form.getAttribute('action') || '').toLowerCase();
      if (SEARCH_WORDS.test(action) || action.indexOf('/search') >= 0) points += 40;
      if ((form.getAttribute('role') || '').toLowerCase() === 'search') points += 30;
    }
    return points;
  }

  /** The expensive half: is it near the search box, the header or the navigation? */
  function containerBonus(el) {
    var points = 0;
    if (el.closest('[role=search], [role=searchbox], header, nav')) points += 20;
    if (el.closest('.search, [class*=search], [id*=search], [class*=Search], [id*=Search]')) points += 15;
    return points;
  }

  function describe(el) {
    if (!el) return null;
    var form = el.form || el.closest('form');
    return {
      name: el.name || '',
      id: el.id || '',
      type: (el.type || 'text'),
      placeholder: el.getAttribute('placeholder') || '',
      action: form ? (form.getAttribute('action') || '') : ''
    };
  }

  function submit(el, query) {
    try { el.focus(); } catch (error) { /* not focusable, fine */ }
    el.value = query;
    try { el.dispatchEvent(new Event('input', { bubbles: true })); } catch (error) { /* older engines */ }
    try { el.dispatchEvent(new Event('change', { bubbles: true })); } catch (error) { /* older engines */ }
    var form = el.form || el.closest('form');
    if (form) {
      try {
        if (form.requestSubmit) {
          form.requestSubmit();
          return 'submit';
        }
      } catch (error) { /* fall through to submit() */ }
      try {
        form.submit();
        return 'submit';
      } catch (error) { /* fall through to the key events */ }
    }
    var keys = ['keydown', 'keypress', 'keyup'];
    for (var i = 0; i < keys.length; i++) {
      try {
        el.dispatchEvent(new KeyboardEvent(keys[i], {
          key: 'Enter', code: 'Enter', keyCode: 13, which: 13, bubbles: true
        }));
      } catch (error) { /* ignore */ }
    }
    var scope = el.closest('[role=search], form, header, nav, .search, [class*=search]') || document.body;
    var button = scope.querySelector(
      'button[type=submit], button.search, [class*=search] button, input[type=submit], button'
    );
    if (button) {
      try {
        button.click();
        return 'navigate';
      } catch (error) { /* ignore */ }
    }
    // The query is in the box and Enter was pressed: that is the box's own answer.
    return 'navigate';
  }

  window.__hotpicSearch = function (query) {
    try {
      var q = (query === null || query === undefined) ? '' : String(query);
      if (q.trim() === '') return 'none';
      if (onFormPage()) return 'skip';
      var inputs = document.querySelectorAll('input');
      var shortlist = [];
      for (var i = 0; i < inputs.length; i++) {
        var points = quickScore(inputs[i]);
        if (points > 0) shortlist.push({ el: inputs[i], points: points });
      }
      shortlist.sort(function (a, b) { return b.points - a.points; });
      var best = null;
      var bestScore = 0;
      var examined = 0;
      for (var k = 0; k < shortlist.length && examined < MAX_CHECKS; k++) {
        var el = shortlist[k].el;
        if (!usable(el)) continue;
        examined++;
        var total = shortlist[k].points + containerBonus(el);
        if (total > bestScore) {
          bestScore = total;
          best = el;
        }
      }
      if (!best || bestScore < SEARCH_MIN) return 'none';
      window.__hotpicSearchLast = describe(best);
      return submit(best, q);
    } catch (error) {
      return 'error';
    }
  };
})();
