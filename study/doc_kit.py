"""Typographic kit for the Theory of Machines study documents.

Everything here is monochrome by construction: black text, black rules, grey fills. The fonts
are DejaVu (Serif for body, Sans for headings) because the standard PDF fonts carry no Greek,
and a mechanism note without theta, omega and phi is not a mechanism note.
"""

import os

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY, TA_LEFT, TA_RIGHT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (Flowable, Paragraph, Table, TableStyle)

FONT_DIR = "/usr/share/fonts/truetype/dejavu"
INK = colors.HexColor("#000000")
GREY = colors.HexColor("#4f4f4f")
RULE = colors.HexColor("#8a8a8a")
LIGHT = colors.HexColor("#d4d4d4")
WASH = colors.HexColor("#f2f2f2")

PAGE_W = A4[0]
PAGE_H = A4[1]
MARGIN_L = 22 * mm
MARGIN_R = 20 * mm
MARGIN_T = 20 * mm
MARGIN_B = 18 * mm
TEXT_W = PAGE_W - MARGIN_L - MARGIN_R


def register_fonts():
    pdfmetrics.registerFont(TTFont("Body", os.path.join(FONT_DIR, "DejaVuSerif.ttf")))
    pdfmetrics.registerFont(TTFont("Body-Bold", os.path.join(FONT_DIR, "DejaVuSerif-Bold.ttf")))
    pdfmetrics.registerFont(TTFont("Head", os.path.join(FONT_DIR, "DejaVuSans.ttf")))
    pdfmetrics.registerFont(TTFont("Head-Bold", os.path.join(FONT_DIR, "DejaVuSans-Bold.ttf")))
    pdfmetrics.registerFont(TTFont("Mono", os.path.join(FONT_DIR, "DejaVuSansMono.ttf")))
    pdfmetrics.registerFontFamily("Body", normal="Body", bold="Body-Bold",
                                  italic="Body", boldItalic="Body-Bold")
    pdfmetrics.registerFontFamily("Head", normal="Head", bold="Head-Bold",
                                  italic="Head", boldItalic="Head-Bold")


register_fonts()

_styles = getSampleStyleSheet()

BODY = ParagraphStyle(
    "BodyText2", parent=_styles["BodyText"], fontName="Body", fontSize=9.4, leading=13.4,
    alignment=TA_JUSTIFY, textColor=INK, spaceAfter=4.5,
)
BODY_LEFT = ParagraphStyle("BodyLeft", parent=BODY, alignment=TA_LEFT)
SMALL = ParagraphStyle("Small", parent=BODY, fontSize=8.5, leading=11.8, alignment=TA_LEFT)
TINY = ParagraphStyle("Tiny", parent=SMALL, fontSize=7.8, leading=10.6)
CAPTION = ParagraphStyle("Caption2", parent=BODY, fontName="Body", fontSize=7.9, leading=10.4,
                         alignment=TA_CENTER, textColor=GREY, spaceBefore=2, spaceAfter=8)
H1 = ParagraphStyle("H1", parent=_styles["Heading1"], fontName="Head-Bold", fontSize=15.0,
                    leading=19, textColor=INK, spaceBefore=2, spaceAfter=7, alignment=TA_LEFT)
H2 = ParagraphStyle("H2", parent=_styles["Heading2"], fontName="Head-Bold", fontSize=11.4,
                    leading=15, textColor=INK, spaceBefore=11, spaceAfter=4)
H3 = ParagraphStyle("H3", parent=_styles["Heading3"], fontName="Head-Bold", fontSize=9.6,
                    leading=13, textColor=INK, spaceBefore=8, spaceAfter=3)
EQ = ParagraphStyle("Eq", parent=BODY, alignment=TA_CENTER, fontSize=9.8, leading=15,
                    spaceBefore=3, spaceAfter=5)
TITLE = ParagraphStyle("Title2", parent=_styles["Title"], fontName="Head-Bold", fontSize=26,
                       leading=31, textColor=INK, alignment=TA_LEFT, spaceAfter=8)
SUBTITLE = ParagraphStyle("Sub", parent=BODY, fontName="Head", fontSize=12.5, leading=17,
                          textColor=GREY, alignment=TA_LEFT, spaceAfter=4)
KICKER = ParagraphStyle("Kicker", parent=BODY, fontName="Head", fontSize=8.4, leading=11,
                        textColor=GREY, alignment=TA_LEFT, spaceAfter=3)


def P(text, style=BODY):
    return Paragraph(text, style)


def bullets(items, style=SMALL, marker="\u2022"):
    rows = [[Paragraph(marker, style), Paragraph(item, style)] for item in items]
    table_ = Table(rows, colWidths=[6 * mm, None], hAlign="LEFT")
    table_.setStyle(TableStyle([
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (0, -1), 1),
        ("LEFTPADDING", (1, 0), (1, -1), 0),
        ("RIGHTPADDING", (0, 0), (-1, -1), 0),
        ("TOPPADDING", (0, 0), (-1, -1), 0.8),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 2.2),
    ]))
    return table_


def numbered(items, style=SMALL, start=1, label_width=8 * mm):
    rows = [[Paragraph(f"{index}.", style), Paragraph(item, style)]
            for index, item in enumerate(items, start=start)]
    table_ = Table(rows, colWidths=[label_width, None], hAlign="LEFT")
    table_.setStyle(TableStyle([
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (0, -1), 1),
        ("LEFTPADDING", (1, 0), (1, -1), 0),
        ("RIGHTPADDING", (0, 0), (-1, -1), 0),
        ("TOPPADDING", (0, 0), (-1, -1), 0.8),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 2.2),
    ]))
    return table_


def eq(text):
    return Paragraph(text, EQ)


class Rule(Flowable):
    def __init__(self, thickness=0.8, color=INK, before=4, after=6):
        Flowable.__init__(self)
        self.thickness = thickness
        self.color = color
        self.before = before
        self.after = after
        self._avail = TEXT_W

    def wrap(self, avail_width, avail_height):
        self._avail = avail_width
        return (avail_width, self.before + self.after + self.thickness)

    def draw(self):
        self.canv.setStrokeColor(self.color)
        self.canv.setLineWidth(self.thickness)
        self.canv.line(0, self.after, self._avail, self.after)


def box(title, body_flowables, fill=None, border=INK, width=None):
    """A bordered callout: grey wash, black rules, legible from any printer."""
    content = []
    if title:
        content.append(Paragraph(title, ParagraphStyle(
            "BoxTitle", parent=H3, fontSize=8.8, spaceBefore=0, spaceAfter=3)))
    content.extend(body_flowables)
    table_ = Table([[content]], colWidths=[width or None], hAlign="LEFT")
    table_.setStyle(TableStyle([
        ("BOX", (0, 0), (-1, -1), 0.8, border),
        ("BACKGROUND", (0, 0), (-1, -1), fill or WASH),
        ("LEFTPADDING", (0, 0), (-1, -1), 7),
        ("RIGHTPADDING", (0, 0), (-1, -1), 7),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ]))
    return table_


def table(rows, widths, header=True, align="LEFT", font_size=8.2, leading=10.8):
    """A ruled table; the first row is a grey-washed bold header when header is true."""
    base = ParagraphStyle("Cell", fontName="Body", fontSize=font_size, leading=leading,
                          alignment={"LEFT": TA_LEFT, "CENTER": TA_CENTER,
                                     "RIGHT": TA_RIGHT}.get(align, TA_LEFT))
    head = ParagraphStyle("CellHead", parent=base, fontName="Head-Bold", fontSize=font_size - 0.1)
    data = []
    for r_index, row in enumerate(rows):
        line = []
        for cell in row:
            if isinstance(cell, str):
                line.append(Paragraph(cell, head if (header and r_index == 0) else base))
            else:
                line.append(cell)
        data.append(line)
    out = Table(data, colWidths=widths, repeatRows=1 if header else 0, hAlign="LEFT")
    commands = [
        ("GRID", (0, 0), (-1, -1), 0.5, INK),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 4),
        ("RIGHTPADDING", (0, 0), (-1, -1), 4),
        ("TOPPADDING", (0, 0), (-1, -1), 2.6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 2.6),
    ]
    if header:
        commands.append(("BACKGROUND", (0, 0), (-1, 0), LIGHT))
    out.setStyle(TableStyle(commands))
    return out


class Figure(Flowable):
    """A monochrome line drawing with a caption, drawn in a local coordinate box."""

    def __init__(self, draw, height=52 * mm, caption=None):
        Flowable.__init__(self)
        self.draw_fn = draw
        self.height = height
        self.caption = caption
        self.fig_width = TEXT_W

    def wrap(self, avail_width, avail_height):
        self.fig_width = min(avail_width, TEXT_W)
        caption_h = 22 if self.caption else 0
        return (self.fig_width, self.height + caption_h + 4)

    def draw(self):
        # The caption owns the bottom of the box; the drawing sits above it, not below the
        # page origin. Without the translate the caption was painted outside its own flowable.
        caption_space = 0
        para = None
        if self.caption:
            para = Paragraph(self.caption, CAPTION)
            _, caption_space = para.wrap(self.fig_width, 40)
        self.canv.saveState()
        try:
            self.canv.translate(0, caption_space + 3)
            self.draw_fn(self.canv, self.fig_width, self.height)
        finally:
            self.canv.restoreState()
        if para is not None:
            para.drawOn(self.canv, 0, 0)
