#!/usr/bin/env python3
"""Writes SOURCE.md: the whole repository as one markdown file.

Every text file, complete and verbatim, with a table of contents and one fenced block
per file. Binaries are listed at the end instead of being pasted (the signing keystore
cannot be represented as text).

    python3 tools/build-source.py            # writes SOURCE.md at the repository root
    python3 tools/build-source.py --check    # fails if SOURCE.md is out of date

`--check` is what CI runs: a stale dump is a red build rather than a file that quietly
claims to be the source of an older version.
"""
from __future__ import annotations

import os
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "SOURCE.md"

SKIP_DIRS = {".git", "node_modules", "build", ".gradle", ".idea", "__pycache__"}
SKIP_NAMES = {"SOURCE.md", "package-lock.json"}
BINARY_EXT = {".p12", ".jar", ".png", ".jpg", ".jpeg", ".webp", ".gif", ".ico", ".ttf", ".so", ".zip", ".apk"}
LANG = {
    ".kt": "kotlin", ".kts": "kotlin", ".xml": "xml", ".js": "javascript",
    ".py": "python", ".yml": "yaml", ".yaml": "yaml", ".json": "json",
    ".md": "markdown", ".html": "html", ".properties": "properties",
    ".txt": "text", ".pro": "text", ".gitignore": "text",
}

# Explicit order; anything unlisted falls into a category below, so nothing appears twice.
FIRST = [
    ("Build, signing and version", [
        "hotpic-browser-android/BUILD_VERSION.txt",
        "hotpic-browser-android/settings.gradle.kts",
        "hotpic-browser-android/build.gradle.kts",
        "hotpic-browser-android/gradle.properties",
        "hotpic-browser-android/app/build.gradle.kts",
        "hotpic-browser-android/app/proguard-rules.pro",
        "hotpic-browser-android/gradle/wrapper/gradle-wrapper.properties",
        "hotpic-browser-android/.gitignore",
        ".gitignore",
    ]),
]

CATEGORIES = [
    ("Manifest", lambda r: r.endswith("AndroidManifest.xml")),
    ("Kotlin sources", lambda r: r.endswith(".kt")),
    ("Layouts", lambda r: "/res/layout/" in r),
    ("Drawables", lambda r: "/res/drawable/" in r),
    ("Values, animations and XML resources",
     lambda r: "/res/values/" in r or "/res/anim/" in r or "/res/xml/" in r or "/res/mipmap" in r),
    ("In-WebView scripts", lambda r: r.endswith(".js") and "/assets/" in r),
    ("Repository tools", lambda r: r.startswith("tools/") and not r.startswith("tools/extractor-test/")),
    ("Page-script tests (jsdom)", lambda r: r.startswith("tools/extractor-test/")),
    ("Continuous integration", lambda r: r.startswith(".github/")),
    ("Project documentation", lambda r: r.endswith(".md") and not r.startswith("tools/extractor-test/")),
]


def git(*args: str) -> str:
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True).stdout.strip()


def collect() -> tuple[list[str], list[tuple[str, int]]]:
    files: list[str] = []
    binaries: list[tuple[str, int]] = []
    for base, dirs, names in os.walk(ROOT):
        dirs[:] = sorted(d for d in dirs if d not in SKIP_DIRS)
        for name in sorted(names):
            path = Path(base) / name
            rel = path.relative_to(ROOT).as_posix()
            if name in SKIP_NAMES:
                continue
            if path.suffix.lower() in BINARY_EXT:
                binaries.append((rel, path.stat().st_size))
                continue
            files.append(rel)
    return files, binaries


def line_count(rel: str) -> int:
    with open(ROOT / rel, encoding="utf-8", errors="replace") as handle:
        return sum(1 for _ in handle)


def render() -> str:
    files, binaries = collect()
    placed: set[str] = set()
    sections: list[tuple[str, list[str]]] = []
    for title, wanted in FIRST:
        present = [r for r in wanted if r in files and r not in placed]
        placed.update(present)
        if present:
            sections.append((title, present))
    for title, test in CATEGORIES:
        present = [r for r in files if r not in placed and test(r)]
        placed.update(present)
        if present:
            sections.append((title, present))
    leftover = [r for r in files if r not in placed]
    if leftover:
        sections.append(("Other", leftover))
    # Documentation last: its own headings are part of the quoted file.
    docs = [(t, items) for t, items in sections if t == "Project documentation"]
    sections = [(t, items) for t, items in sections if t != "Project documentation"] + docs

    total_lines = sum(line_count(r) for r in files)
    total_bytes = sum((ROOT / r).stat().st_size for r in files)
    commit = git("rev-parse", "--short", "HEAD")
    branch = git("rev-parse", "--abbrev-ref", "HEAD")
    version = (ROOT / "hotpic-browser-android/BUILD_VERSION.txt").read_text().split()

    out: list[str] = []
    out.append("# HotPic Browser — complete source\n\n")
    out.append("| | |\n|---|---|\n")
    out.append(f"| branch | `{branch}` |\n")
    out.append(f"| commit | `{commit}` |\n")
    out.append(f"| version | {version[0]} (build {version[1]}) |\n")
    out.append(f"| contents | {len(files)} text files · {total_lines:,} lines · {total_bytes / 1024:.0f} KB |\n\n")
    out.append("Every text file in the repository, complete and verbatim — build files, manifest, all "
               "Kotlin sources, layouts, drawables, values, the in-WebView scripts, the test harnesses, "
               "the tools, CI and the documentation. Nothing is elided or abbreviated. Binary files are "
               "listed at the end rather than pasted.\n\n")
    out.append("Generated by `tools/build-source.py`; run it again after changing anything.\n\n")

    out.append("## Contents\n\n")
    for index, (title, items) in enumerate(sections, start=1):
        out.append(f"**{index}. {title}** — {len(items)} file{'s' if len(items) != 1 else ''}\n\n")
        for rel in items:
            out.append(f"- `{rel}` — {line_count(rel):,} lines\n")
        out.append("\n")

    for index, (title, items) in enumerate(sections, start=1):
        out.append(f"---\n\n## {index}. {title}\n\n")
        for rel in items:
            text = (ROOT / rel).read_text(encoding="utf-8", errors="replace")
            longest = max((len(run) for run in re.findall(r"`+", text)), default=0)
            fence = "`" * max(3, longest + 1)
            lang = LANG.get(Path(rel).suffix.lower(), "text")
            out.append(f"### `{rel}`\n\n{fence}{lang}\n{text.rstrip()}\n{fence}\n\n")

    if binaries:
        out.append("---\n\n## Binary files (not pasted)\n\n")
        out.append("| path | bytes | what it is |\n|---|---|---|\n")
        for rel, size in sorted(binaries):
            what = "APK signing keystore (alias `hotpic`)" if rel.endswith(".p12") else "binary asset"
            out.append(f"| `{rel}` | {size:,} | {what} |\n")
    return "".join(out)


def main() -> int:
    rendered = render()
    check = "--check" in sys.argv[1:]
    if check:
        current = OUT.read_text(encoding="utf-8") if OUT.is_file() else ""
        # Compare everything except the branch/commit header, which changes with every commit.
        strip = lambda text: re.sub(r"^\| (branch|commit) \|.*\n", "", text, flags=re.M)
        if strip(current) != strip(rendered):
            print("SOURCE.md is out of date — run: python3 tools/build-source.py")
            return 1
        print("SOURCE.md is up to date")
        return 0
    OUT.write_text(rendered, encoding="utf-8")
    print(f"wrote {OUT} ({OUT.stat().st_size / 1024:.0f} KB)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
