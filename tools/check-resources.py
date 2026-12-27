#!/usr/bin/env python3
"""
Checks that every screen, menu action and resource the code asks for actually exists.

A missing `R.id`, a `startActivity()` for a class that is not in the manifest, or a
drawable that was renamed is not a subtle bug: it is a crash, or a button that does
nothing, on the screen that uses it. Neither the compiler nor the layout checker catches
the manifest case, and a renamed drawable only fails on the screen that shows it - which
is exactly the sort of thing that ships.

Checks:
  * every `android:name=".Something"` in the manifest has a matching Kotlin class, and
    every Activity/Service class with `setContentView`/`onStartCommand` is declared;
  * every `R.layout.x`, `R.id.x`, `R.drawable.x`, `R.string.x`, `R.color.x`, `R.style.x`,
    `R.array.x`, `R.menu.x`, `R.xml.x` in the sources resolves to a file or a value;
  * every `Intent(this, SomeActivity::class.java)` names a declared component.

Usage: python3 tools/check-resources.py
"""
from __future__ import annotations

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
APP = ROOT / "hotpic-browser-android/app/src/main"
SRC = APP / "java/cc/hotpic/browser"
RES = APP / "res"
MANIFEST = APP / "AndroidManifest.xml"
PACKAGE = "cc.hotpic.browser"

ANDROID_NS = "{http://schemas.android.com/apk/res/android}"


def declared_names() -> dict[str, set[str]]:
    """Names declared in res/values/*.xml, keyed by resource type."""
    names: dict[str, set[str]] = {}
    for path in sorted((RES / "values").glob("*.xml")):
        try:
            tree = ET.parse(path)
        except ET.ParseError as error:
            print(f"FAIL  {path.name}: {error}")
            continue
        for node in tree.getroot():
            tag = node.tag
            if tag == "item":
                kind = node.attrib.get("type")
                name = node.attrib.get("name")
            else:
                kind, name = tag, node.attrib.get("name")
            if not kind or not name:
                continue
            names.setdefault(kind, set()).add(name)
    return names


def file_resources() -> dict[str, set[str]]:
    """Names that exist as files, keyed by resource type (layout, drawable, xml, ...)."""
    out: dict[str, set[str]] = {}
    for directory in sorted(RES.iterdir()):
        if not directory.is_dir() or not directory.name.startswith(("layout", "drawable", "xml", "menu", "anim", "mipmap", "raw")):
            continue
        kind = directory.name.split("-")[0]
        for file in directory.iterdir():
            if file.is_file():
                out.setdefault(kind, set()).add(file.stem)
    return out


def main() -> int:
    problems: list[str] = []

    sources = {path.stem: path for path in SRC.glob("*.kt")}

    # ---------------------------------------------------------------- manifest
    tree = ET.parse(MANIFEST)
    declared_components: list[str] = []
    for node in tree.iter():
        if node.tag not in {"activity", "service", "receiver", "provider", "application"}:
            continue
        name = node.attrib.get(ANDROID_NS + "name")
        if not name or name.startswith("android.") or name.startswith("androidx."):
            continue
        simple = name.lstrip(".").split(".")[-1]
        if simple not in sources:
            problems.append(f"AndroidManifest.xml: {name} has no Kotlin class")
        else:
            declared_components.append(simple)

    # every screen type must be declared, or startActivity throws
    for name, path in sources.items():
        text = path.read_text(encoding="utf-8")
        is_screen = re.search(r"class\s+%s\s*:\s*[A-Za-z.]*(Activity|Service)" % name, text)
        if is_screen and name not in declared_components:
            problems.append(f"{name}.kt: activity/service class is missing from AndroidManifest.xml")

    # ---------------------------------------------------------------- resources
    values = declared_names()
    files = file_resources()
    wanted = {
        "layout": files.get("layout", set()),
        "id": set(),
        "drawable": files.get("drawable", set()) | files.get("mipmap", set()),
        "mipmap": files.get("mipmap", set()),
        "xml": files.get("xml", set()) | values.get("xml", set()),
        "menu": files.get("menu", set()) | values.get("menu", set()),
        "anim": files.get("anim", set()),
        "string": values.get("string", set()),
        "color": values.get("color", set()),
        "style": values.get("style", set()) | values.get("theme", set()),
        "array": values.get("array", set()) | values.get("string-array", set()) | values.get("integer-array", set()),
        "dimen": values.get("dimen", set()),
        "integer": values.get("integer", set()),
        "bool": values.get("bool", set()),
        "plurals": values.get("plurals", set()),
    }

    # ids come from layouts and from values/ids.xml
    for path in (RES / "layout").glob("*.xml"):
        wanted["id"] |= set(re.findall(r'@\+id/([A-Za-z0-9_]+)', path.read_text(encoding="utf-8")))
    wanted["id"] |= values.get("id", set())

    # `android.R.*` and `androidx.R.*` are the platform's resources, not ours.
    use = re.compile(r"(?<!android\.)(?<!androidx\.)(?<![A-Za-z0-9_.])R\.([a-z]+)\.([A-Za-z0-9_]+)")
    for path in sorted(SRC.glob("*.kt")):
        text = path.read_text(encoding="utf-8")
        for kind, name in use.findall(text):
            if kind not in wanted:
                problems.append(f"{path.name}: unknown resource type R.{kind}.{name}")
                continue
            if name not in wanted[kind]:
                problems.append(f"{path.name}: R.{kind}.{name} does not exist")

    # ---------------------------------------------------------------- intents
    intent = re.compile(r"Intent\([^,)]*,\s*([A-Za-z0-9_]+)::class\.java")
    for path in sorted(SRC.glob("*.kt")):
        text = path.read_text(encoding="utf-8")
        for target in intent.findall(text):
            if target not in declared_components:
                problems.append(f"{path.name}: starts {target}, which is not in the manifest")

    # ------------------------------------------------- layout used by each screen
    # `findViewById(R.id.x)` on an id the screen's layout does not contain returns null,
    # and the next line (`lateinit` or `!!`) crashes on open. Ids are collected through
    # <include> too, because that is where half of a screen's views live.
    layout_ids = {path.stem: set(re.findall(r'@\+id/([A-Za-z0-9_]+)', path.read_text(encoding="utf-8")))
                  for path in (RES / "layout").glob("*.xml")}
    includes = {}
    for path in (RES / "layout").glob("*.xml"):
        includes[path.stem] = re.findall(r'<include[^>]*layout="@layout/([A-Za-z0-9_]+)"',
                                         path.read_text(encoding="utf-8"))

    def ids_of(layout: str, seen: set[str] | None = None) -> set[str]:
        seen = seen or set()
        if layout in seen:
            return set()
        seen.add(layout)
        found = set(layout_ids.get(layout, set()))
        for child in includes.get(layout, []):
            found |= ids_of(child, seen)
        return found

    for path in sorted(SRC.glob("*.kt")):
        text = path.read_text(encoding="utf-8")
        used_layouts = re.findall(r"R\.layout\.([A-Za-z0-9_]+)", text)
        if not used_layouts or len(used_layouts) > 4:
            continue
        allowed = set()
        for layout in used_layouts:
            allowed |= ids_of(layout)
        for name in re.findall(r"findViewById<[^>]*>\(R\.id\.([A-Za-z0-9_]+)\)", text):
            if name not in allowed:
                problems.append(
                    f"{path.name}: findViewById(R.id.{name}) is not in {', '.join(sorted(set(used_layouts)))}"
                )

    unique = sorted(set(problems))
    if unique:
        print(f"{len(unique)} problem(s):")
        for problem in unique:
            print("  " + problem)
        return 1
    print(f"resources ok ({len(sources)} sources, {len(declared_components)} declared components, "
          f"{len(wanted['layout'])} layouts, {len(wanted['id'])} ids)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
