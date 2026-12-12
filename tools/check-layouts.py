#!/usr/bin/env python3
"""Fail the build when a layout view has no usable layout_width/layout_height.

LayoutParams are read from the tag's attributes (and from the view's style when
one is set). HotPic 1.1.0-1.1.3 shipped a Button whose size lived only in a
style that forgot those attributes, and the app died on every launch with
android.view.InflateException: "You must supply a layout_width attribute".

Usage: python3 tools/check-layouts.py
"""

import glob
import os
import re
import sys
import xml.etree.ElementTree as ET

ANDROID = "{http://schemas.android.com/apk/res/android}"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "hotpic-browser-android", "app", "src", "main", "res")


def style_sizes():
    sizes = {}
    for path in glob.glob(os.path.join(RES, "values", "*.xml")):
        text = open(path, encoding="utf-8").read()
        for name, body in re.findall(r'<style name="([\w.]+)"[^>]*>(.*?)</style>', text, re.S):
            sizes[name] = (
                "android:layout_width" in body,
                "android:layout_height" in body,
            )
    return sizes


def main():
    if not os.path.isdir(RES):
        print(f"no res directory at {RES}", file=sys.stderr)
        return 2
    styles = style_sizes()
    problems = []
    for path in sorted(glob.glob(os.path.join(RES, "layout", "*.xml"))):
        tree = ET.parse(path)
        for element in tree.getroot().iter():
            tag = element.tag.split("}")[-1]
            if tag in ("item", "requestFocus", "include", "merge"):
                continue
            has_width = ANDROID + "layout_width" in element.attrib
            has_height = ANDROID + "layout_height" in element.attrib
            style = (element.get("style") or "").replace("@style/", "")
            style_width, style_height = styles.get(style, (False, False))
            if not ((has_width or style_width) and (has_height or style_height)):
                problems.append(
                    (
                        os.path.basename(path),
                        tag,
                        element.get(ANDROID + "id") or "(no id)",
                        style or "(no style)",
                        has_width,
                        has_height,
                    )
                )
    if problems:
        print("Views without a usable layout_width/layout_height:", file=sys.stderr)
        for name, tag, ident, style, width, height in problems:
            print(
                f"  {name}: <{tag} {ident}> style={style} "
                f"width={'ok' if width else 'missing'} height={'ok' if height else 'missing'}",
                file=sys.stderr,
            )
        return 1
    print(f"layout check passed ({len(glob.glob(os.path.join(RES, 'layout', '*.xml')))} layouts)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
