"""Build the Question 1 preparation document (velocity and acceleration).

Output: /home/user/Hpic/Q1_velocity_acceleration.pdf
"""

import re
import sys

from reportlab.lib.pagesizes import A4
from reportlab.lib.units import mm
from reportlab.platypus import BaseDocTemplate, Frame, NextPageTemplate, PageTemplate

sys.path.insert(0, "/home/user/Hpic/study")

import content_examples
import content_notes
import content_questions
from doc_kit import (H1, MARGIN_B, MARGIN_L, MARGIN_R, MARGIN_T, P, Rule)

OUT = "/home/user/Hpic/Q1_velocity_acceleration.pdf"
TITLE = "Theory of Machines \u2014 Question 1: Velocity and Acceleration"


class Doc(BaseDocTemplate):
    """Records the printed page of every numbered section heading."""

    def __init__(self, *args, **kwargs):
        self.section_pages = {}
        BaseDocTemplate.__init__(self, *args, **kwargs)

    def afterFlowable(self, flowable):
        text = getattr(flowable, "text", "")
        style = getattr(flowable, "style", None)
        if style is None or style.name not in ("H1", "H2"):
            return
        plain = re.sub(r"<[^>]+>", "", text)
        m = re.match(r"^(\d+)\.", plain.strip())
        if m:
            self.section_pages.setdefault(m.group(1), self.page)


def footer(canvas, doc):
    canvas.saveState()
    width, height = A4
    canvas.setFont("Body", 7.6)
    canvas.setFillGray(0.35)
    canvas.drawString(MARGIN_L, MARGIN_B - 8 * mm,
                      "Theory of Machines \u2014 Question 1: velocity and acceleration")
    canvas.drawRightString(width - MARGIN_R, MARGIN_B - 8 * mm, str(doc.page))
    canvas.setStrokeGray(0.75)
    canvas.setLineWidth(0.4)
    canvas.line(MARGIN_L, MARGIN_B - 5.6 * mm, width - MARGIN_R, MARGIN_B - 5.6 * mm)
    canvas.restoreState()


def cover_footer(canvas, doc):
    canvas.saveState()
    canvas.setFont("Body", 7.6)
    canvas.setFillGray(0.35)
    canvas.drawString(MARGIN_L, MARGIN_B - 8 * mm, "Prepared for the Q1 study set \u00b7 2026")
    canvas.restoreState()


def run(pages=None, out=OUT):
    doc = Doc(out, pagesize=A4, leftMargin=MARGIN_L, rightMargin=MARGIN_R,
              topMargin=MARGIN_T, bottomMargin=MARGIN_B, title=TITLE,
              author="Study set", subject="Theory of machines, Question 1")
    frame = Frame(MARGIN_L, MARGIN_B, A4[0] - MARGIN_L - MARGIN_R,
                  A4[1] - MARGIN_T - MARGIN_B, id="body",
                  leftPadding=0, rightPadding=0, topPadding=0, bottomPadding=0)
    doc.addPageTemplates([
        PageTemplate(id="cover", frames=[frame], onPage=cover_footer),
        PageTemplate(id="body", frames=[frame], onPage=footer),
    ])

    story = []
    cover = content_questions.cover()
    assert cover[-1].__class__.__name__ == "PageBreak"
    story += cover[:-1]
    story.append(NextPageTemplate("body"))
    story.append(cover[-1])
    story += content_questions.contents_page(pages)
    story += content_questions.question_bank()
    story += content_notes.fundamentals()
    story += content_notes.velocity_relative()
    story += content_notes.velocity_ic()
    story += content_notes.acceleration()
    story += content_notes.coriolis()
    story += content_notes.analytical()
    story += content_examples.examples()
    story += content_examples.formula_sheet()
    story += content_examples.strategy()

    doc.build(story)
    return doc.section_pages


def main():
    # pass 1 writes a scratch file and collects the real folios; pass 2 prints them
    pages = run(pages=None, out="/tmp/q1_pass1.pdf")
    pages = run(pages=pages, out=OUT)
    print("written", OUT, "with", len(pages), "section folios")


if __name__ == "__main__":
    main()
