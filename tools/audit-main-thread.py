#!/usr/bin/env python3
"""
Static audit for the two things a phone feels but a unit test cannot: work on the main
thread, and unbounded per-frame work.

It is deliberately conservative. "Hard" rules are the ones that are always a bug and are
currently at zero across the whole app, so CI can fail on them. Everything else is printed
as a finding with the line that caused it, and does not fail the build - a static check
that cries wolf gets switched off, and a check that is switched off catches nothing.

Usage:
    python3 tools/audit-main-thread.py            # report + fail on hard rules
    python3 tools/audit-main-thread.py --all      # include every finding
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "hotpic-browser-android/app/src/main/java/cc/hotpic/browser"

# Calls that reach the network or the file system.
BLOCKING = [
    "Http.get(", "Http.client", "Http.imageClient", "Http.downloadClient",
    "FeedFetcher.fetch(", "AlbumFetcher.fetch(", "ItemResolver.resolve(",
    "MediaTypes.probe(", "HostResolver.systemOnly(", "HostResolver.diagnose(",
    "Dns.SYSTEM", "InetAddress.getByName(", "URL(", "Thread.sleep(",
    ".readText()", ".writeText(", ".readBytes()", ".byteStream()",
    "BitmapFactory.decodeFile(", "MediaMetadataRetriever(",
    "getExternalFilesDir", "Environment.getExternalStorage",
]

# Functions that run on the main thread by definition.
MAIN_THREAD_FUNCS = re.compile(
    r"\b(?:override\s+)?fun\s+"
    r"(onCreate|onCreateView|onStart|onResume|onRestart|onNewIntent|onBind|onBindViewHolder|"
    r"getView|onDraw|onMeasure|onLayout|onScroll|onScrolled|onClick|onLongClick|"
    r"onPageSelected|onScrollStateChanged|onItemClick|onPrepareOptionsMenu|"
    r"onOptionsItemSelected|onActivityResult|onRequestPermissionsResult|"
    r"onSaveInstanceState|onKeyDown|onTouchEvent|onBackPressed)\s*\("
)

# Markers that the work was moved off the main thread inside this function.
OFFLOAD = re.compile(r"(Thread\s*\{|\.execute\s*\{|resolver\.execute|\.post\s*\{|postDelayed\s*\{|"
                     r"runOnUiThread|Thread\s*\(\s*\)|Executors\.)")

# Thread.sleep is not always wrong - a backoff on a worker thread is fine - so it is judged
# by *where* it is (see BLOCKING below, which reports it only inside main-thread functions).
HARD_RULES = [
    (re.compile(r"\brunBlocking\s*[\({]"), "runBlocking blocks the calling thread"),
]

SOFT_RULES = [
    (re.compile(r"notifyDataSetChanged\(\)"), "notifyDataSetChanged rebinds every row"),
    (re.compile(r"BitmapFactory\.decode(ByteArray|File|Stream)\("), "check for inSampleSize"),
    (re.compile(r"SimpleDateFormat\("), "SimpleDateFormat allocation - cache it or use a ThreadLocal"),
]


def functions(text: str):
    """Yields (name, start_line, body) for every `fun` with a brace body."""
    for match in re.finditer(r"\bfun\s+([A-Za-z_][A-Za-z0-9_]*)\s*\(", text):
        index = match.end() - 1
        depth = 0
        start = None
        while index < len(text):
            char = text[index]
            if char == "(":
                depth += 1
            elif char == ")":
                depth -= 1
                if depth == 0:
                    start = index
                    break
            index += 1
        if start is None:
            continue
        body_start = text.find("{", start)
        if body_start < 0:
            continue
        # A signature with `=` and no brace is an expression body.
        between = text[start:body_start]
        if "=" in between and "->" not in between:
            continue
        depth = 0
        index = body_start
        while index < len(text):
            if text[index] == "{":
                depth += 1
            elif text[index] == "}":
                depth -= 1
                if depth == 0:
                    break
            index += 1
        line = text.count("\n", 0, match.start()) + 1
        yield match.group(1), line, text[body_start:index]


def strip_comments(text: str) -> str:
    text = re.sub(r"/\*.*?\*/", lambda m: "\n" * m.group(0).count("\n"), text, flags=re.S)
    text = re.sub(r"//[^\n]*", "", text)
    return text


def main() -> int:
    verbose = "--all" in sys.argv
    hard: list[str] = []
    soft: list[str] = []
    files = sorted(SRC.glob("*.kt"))
    if not files:
        print(f"no sources under {SRC}")
        return 1

    for path in files:
        raw = path.read_text(encoding="utf-8")
        text = strip_comments(raw)
        name = path.name

        for pattern, message in HARD_RULES:
            for match in pattern.finditer(text):
                line = text.count("\n", 0, match.start()) + 1
                hard.append(f"{name}:{line}  {message}")

        for pattern, message in SOFT_RULES:
            for match in pattern.finditer(text):
                line = text.count("\n", 0, match.start()) + 1
                soft.append(f"{name}:{line}  {message}")

        for func, line, body in functions(text):
            if not MAIN_THREAD_FUNCS.search(f"fun {func}("):
                continue
            if OFFLOAD.search(body):
                # Work happens on another thread somewhere in here; check the blocking
                # calls only when they appear *before* the offload marker.
                first = OFFLOAD.search(body).start()
                body = body[:first]
            for call in BLOCKING:
                if call in body:
                    where = line + body[: body.index(call)].count("\n")
                    soft.append(f"{name}:{where}  {call} inside main-thread fun {func}()")

    def show(items, title):
        if not items:
            return
        print(f"\n{title} ({len(items)}):")
        for item in items:
            print("  " + item)

    print(f"audited {len(files)} Kotlin sources")
    show(hard, "HARD - always a bug")
    if verbose:
        show(soft, "findings")
    else:
        print(f"\nfindings: {len(soft)} (run with --all to list them)")

    if hard:
        print("\nFAILED: hard rules above must be fixed")
        return 1
    print("\nno hard violations")
    return 0


if __name__ == "__main__":
    sys.exit(main())
