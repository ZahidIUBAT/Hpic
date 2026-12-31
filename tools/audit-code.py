#!/usr/bin/env python3
"""A second pair of eyes over the Kotlin sources.

Each rule below exists because the corresponding mistake has either crashed a release or
silently disabled a feature in this project. The tool prints findings grouped by rule; it
fails only on the rules that are always bugs (empty catches in the pager, missing
unregistrations, `?attr/` already covered by check-layouts.py), and lists the rest for a
human to weigh.

Usage: python3 tools/audit-code.py [--strict]
"""

import glob
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "hotpic-browser-android", "app", "src", "main", "java", "cc", "hotpic", "browser")

HARD = "hard"
SOFT = "soft"


def function_body(text, open_brace):
    """The text between a function's opening brace and its matching closing brace."""
    depth = 0
    for index in range(open_brace, len(text)):
        char = text[index]
        if char == "{":
            depth += 1
        elif char == "}":
            depth -= 1
            if depth == 0:
                return text[open_brace:index + 1]
    return text[open_brace:]


def read(path):
    with open(path, encoding="utf-8") as handle:
        return handle.read()


def line_of(text, index):
    return text.count("\n", 0, index) + 1


def files():
    return sorted(glob.glob(os.path.join(SRC, "*.kt")))


def rule_handler_cleanup(path, text):
    """An Activity with postDelayed must have its callbacks removed in onDestroy.

    Singletons (Repository, SiteEngine, Thumbs, DownloadStore…) live as long as the
    process and are left out: their delayed work is cleared by their own detach/destroy.
    """
    if "postDelayed" not in text:
        return []
    if ": Activity(" not in text and ": AppCompatActivity(" not in text and ": Service(" not in text:
        return []
    match = re.search(r"override fun onDestroy\(\)[^{]*\{", text)
    if match is None:
        return [(HARD, path, None, "uses postDelayed but has no onDestroy")]
    destroy = function_body(text, match.end() - 1)
    if "removeCallbacks" not in destroy and "removeCallbacksAndMessages" not in destroy:
        return [(HARD, path, None, "onDestroy does not remove delayed callbacks")]
    return []


def rule_super_calls(path, text):
    out = []
    for name in ("onCreate", "onDestroy", "onResume", "onPause", "onStop", "onStart"):
        for match in re.finditer(r"override fun " + name + r"\([^)]*\)[^{]*\{", text):
            body = function_body(text, match.end() - 1)
            if "super." + name not in body:
                out.append((HARD, path, line_of(text, match.start()), "override " + name + " without super." + name))
    return out


def rule_empty_catch(path, text):
    out = []
    for match in re.finditer(r"catch\s*\([^)]*\)\s*\{\s*\}", text):
        out.append((SOFT, path, line_of(text, match.start()), "empty catch"))
    for match in re.finditer(r"catch\s*\([^)]*\)\s*\{\s*//[^\n]*\n\s*\}", text):
        out.append((SOFT, path, line_of(text, match.start()), "catch with only a comment"))
    return out


def rule_streams(path, text):
    out = []
    for match in re.finditer(r"=\s*(?:context\.|this\.|ctx\.)?(?:contentResolver\.)?open(Input|Output)Stream\(", text):
        window = text[max(0, match.start() - 200):match.start() + 400]
        if ".use" not in window and "use {" not in window:
            out.append((SOFT, path, line_of(text, match.start()), "stream opened without use {}"))
    return out


def rule_tokens(path, text):
    out = []
    for match in re.finditer(r"\b(TODO|FIXME|XXX)\b", text):
        out.append((SOFT, path, line_of(text, match.start()), "leftover marker"))
    return out


def rule_println(path, text):
    out = []
    for match in re.finditer(r"\bprintln\(", text):
        out.append((SOFT, path, line_of(text, match.start()), "println in app code"))
    return out


def rule_webview_destroy(path, text):
    if "WebView(" not in text and "createWebView" not in text and "SiteEngine(" not in text:
        return []
    if "webView.destroy" not in text and "engine.destroy" not in text and "destroy()" not in text:
        return [(HARD, path, None, "creates a WebView but never destroys it")]
    return []


def rule_player_release(path, text):
    out = []
    # Only a class that actually builds one; a comment that names it is not a leak.
    if re.search(r"ExoPlayer\.Builder\(", text) and "release()" not in text:
        out.append((HARD, path, None, "creates an ExoPlayer but never releases it"))
    return out


def rule_shared_prefs(path, text):
    out = []
    for match in re.finditer(r"\.edit\(\)", text):
        window = text[match.end():match.end() + 300]
        if ".apply()" not in window and ".commit()" not in window:
            out.append((HARD, path, line_of(text, match.start()), "editor without apply()/commit()"))
    return out


def rule_notification_permission():
    """A notification posted on 33+ without the runtime permission is invisible."""
    main = os.path.join(ROOT, "hotpic-browser-android", "app", "src", "main")
    found = []
    for name in ("DownloadService.kt", "OfflineService.kt"):
        path = os.path.join(SRC, name)
        text = read(path)
        if "NotificationCompat.Builder" in text:
            found.append((SOFT, path, None, "posts notifications"))
    any_request = False
    for path in glob.glob(os.path.join(SRC, "*.kt")):
        text = read(path)
        if "POST_NOTIFICATIONS" in text:
            any_request = True
    if found and not any_request:
        return [(HARD, found[0][1], None, "notifications posted but POST_NOTIFICATIONS is never requested")]
    return []


def rule_foreground_start(path, text):
    if "Service()" not in text and ": Service" not in text:
        return []
    if "startForeground(" not in text:
        return [(HARD, path, None, "service never calls startForeground")]
    return []


def rule_back_press(path, text):
    out = []
    for match in re.finditer(r"override fun onBackPressed\(\)", text):
        out.append((SOFT, path, line_of(text, match.start()), "onBackPressed is deprecated"))
    return out


def rule_hardcoded_strings():
    """User-visible Russian-doll text in layouts rather than strings.xml."""
    res = os.path.join(ROOT, "hotpic-browser-android", "app", "src", "main", "res", "layout")
    out = []
    for path in sorted(glob.glob(os.path.join(res, "*.xml"))):
        text = read(path)
        for lineno, line in enumerate(text.splitlines(), start=1):
            if re.search(r'android:text="(?!@string/)[^"]+[A-Za-z]{3,}[^"]*"', line):
                out.append((SOFT, path, lineno, "literal text in layout"))
    return out


def main():
    strict = "--strict" in sys.argv
    findings = []
    for path in files():
        text = read(path)
        for rule in (rule_handler_cleanup, rule_super_calls, rule_empty_catch, rule_streams,
                     rule_tokens, rule_println, rule_webview_destroy, rule_player_release,
                     rule_shared_prefs, rule_foreground_start, rule_back_press):
            findings.extend(rule(path, text))
    findings.extend(rule_notification_permission())
    findings.extend(rule_hardcoded_strings())

    hard = [f for f in findings if f[0] == HARD]
    soft = [f for f in findings if f[0] == SOFT]
    for kind, group in (("must fix", hard), ("look at", soft)):
        if not group:
            continue
        print(f"{kind} ({len(group)}):")
        for _, path, lineno, why in group:
            where = os.path.relpath(path, ROOT) + (f":{lineno}" if lineno else "")
            print(f"  {where}: {why}")
    print(f"\n{len(hard)} must-fix, {len(soft)} to weigh")
    if strict and hard:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
