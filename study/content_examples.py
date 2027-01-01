"""Part III: worked examples, formula sheet and examination strategy."""

from reportlab.lib.units import mm
from reportlab.platypus import KeepTogether, PageBreak, Spacer

import figures
from doc_kit import (BODY, H1, H2, H3, SMALL, Figure, P, Rule, box, bullets, eq, numbered,
                     table)


def examples():
    story = [P("Part III. Practice and revision", H1)]
    story.append(P(
        "Six examples, in the order they should be learned: two constructions on a slider-crank, "
        "one four-bar by instantaneous centres and checked by the loop equation, one four-bar by "
        "acceleration, one Coriolis case, and one purely analytical question of the kind that "
        "asks for a maximum. Every number below was computed twice — once from the construction "
        "and once from the formula — and the two agree to the figures printed. Where they differ "
        "in the third figure, the difference is shown, because that is the honest answer.", BODY))

    # ------------------------------------------------------------------ Example 1
    story.append(P("14.1  Example 1 — velocity polygon, slider-crank", H2))
    story.append(P(
        "<b>Given.</b> Crank O B = r = 50 mm, connecting rod B C = l = 200 mm, crank angle "
        "\u03b8 = 60\u00b0 from the outer dead centre, \u03c9 = 10 rad/s anticlockwise. "
        "<b>Find</b> the piston velocity, the angular velocity of the rod, and the velocity of "
        "the rod's midpoint.", BODY))
    story.append(P("<b>Solution.</b>", BODY))
    story.append(numbered([
        "Draw the mechanism at 1 : 1 (or 1 mm = 2 mm) with \u03b8 = 60\u00b0; the rod then makes "
        "\u03c6 = 12.5\u00b0 with the line of stroke, from sin\u03c6 = sin60\u00b0/4.",
        "v<sub>B</sub> = \u03c9r = 10 \u00d7 0.050 = 0.500 m/s, perpendicular to OB. Take the "
        "polygon scale as 1 mm = 10 mm/s, so ob is 50 mm long.",
        "From b, the velocity of C relative to B is perpendicular to BC. From o, the velocity of "
        "C is along the line of stroke. The two lines meet at c — that is the whole construction.",
        "Scale: oc = 48.8 mm \u2192 0.488 m/s; bc = 25.6 mm \u2192 0.256 m/s.",
        "\u03c9<sub>rod</sub> = bc/BC = 0.256/0.200 = 1.28 rad/s, anticlockwise.",
    ]))
    story.append(KeepTogether(table([
        ["Quantity", "Construction", "Closed form", "Difference"],
        ["Piston velocity", "0.488 m/s, towards O", "0.4885 m/s", "0.1 %"],
        ["Velocity of C relative to B", "0.256 m/s", "0.2561 m/s", "0.04 %"],
        ["Rod angular velocity", "1.28 rad/s, anticlockwise", "1.280 rad/s", "0.02 %"],
        ["Obliquity \u03c6", "12.5\u00b0 by construction", "12.53\u00b0", "0.2 %"],
    ], [42 * mm, 52 * mm, 40 * mm, None])))
    story.append(P(
        "<b>Comment.</b> The construction is only as good as the drawing: at 1 mm = 10 mm/s, one "
        "millimetre of drawing error is 10 mm/s, which is 2 % of the answer. State the scale and "
        "the reading, and the marker accepts the construction as a valid answer; quote the closed "
        "form as the check, and the two together are worth full marks even when they differ in "
        "the third figure.", BODY))

    # ------------------------------------------------------------------ Example 2
    story.append(P("14.2  Example 2 — acceleration polygon, same mechanism", H2))
    story.append(P(
        "<b>Given.</b> The same slider-crank at \u03b8 = 60\u00b0, \u03c9 = 10 rad/s constant. "
        "<b>Find</b> the piston acceleration and the angular acceleration of the rod.", BODY))
    story.append(P("<b>Solution.</b>", BODY))
    story.append(numbered([
        "The velocity polygon of Example 1 must be finished first: the radial components are "
        "built from its lengths.",
        "a<sub>B</sub> = \u03c9\u00b2r = 100 \u00d7 0.050 = 5.0 m/s\u00b2, directed from B to O.",
        "Radial part of C relative to B: v<sub>CB</sub>\u00b2/BC = 0.256\u00b2/0.200 = "
        "0.328 m/s\u00b2, directed from C to B. Draw it from the image of B, parallel to BC.",
        "From the end of that vector, the tangential part of C relative to B is perpendicular to "
        "BC; from o<sub>1</sub>, the acceleration of C is along the line of stroke. Intersect: "
        "that is c<sub>1</sub>.",
        "Scale: o<sub>1</sub>c<sub>1</sub> = 1.88 m/s\u00b2, directed towards O; the tangential "
        "side gives \u03b1<sub>rod</sub> = a<sup>t</sup>/BC = 4.54/0.200 = 22.7 rad/s\u00b2, "
        "clockwise.",
    ]))
    story.append(KeepTogether(table([
        ["Quantity", "Construction", "Closed form", "Difference"],
        ["Piston acceleration", "1.88 m/s\u00b2 towards O", "1.8756 m/s\u00b2", "0.2 %"],
        ["Rod angular acceleration", "22.7 rad/s\u00b2 clockwise", "22.72 rad/s\u00b2", "0.1 %"],
        ["Radial part of a<sub>CB</sub>", "0.33 m/s\u00b2", "0.3279 m/s\u00b2", "0.6 %"],
        ["Tangential part of a<sub>CB</sub>", "4.54 m/s\u00b2", "4.543 m/s\u00b2", "0.07 %"],
    ], [42 * mm, 52 * mm, 40 * mm, None])))
    story.append(P(
        "<b>Comment.</b> Notice how small the radial part is: 0.33 against 5.0. That is why the "
        "slider-crank polygon is drawn with a large scale and why the piston acceleration is "
        "almost exactly \u03c9\u00b2r cos\u03b8. The series form gives \u03c9\u00b2r(cos\u03b8 + "
        "cos2\u03b8/n) = 5.0 \u00d7 (0.5 \u2212 0.125) = 1.875 m/s\u00b2, and the exact form "
        "differs from it by 0.03 % — the size of the term dropped in the binomial expansion.", BODY))

    # ------------------------------------------------------------------ Example 3
    story.append(P("14.3  Example 3 — four-bar by instantaneous centres", H2))
    story.append(P(
        "<b>Given.</b> O<sub>2</sub>O<sub>4</sub> = 90 mm (frame), O<sub>2</sub>A = 30 mm, "
        "AB = 90 mm, O<sub>4</sub>B = 60 mm, \u03b8<sub>2</sub> = 60\u00b0, \u03c9<sub>2</sub> = "
        "10 rad/s anticlockwise. <b>Find</b> \u03c9<sub>3</sub>, \u03c9<sub>4</sub> and the "
        "velocity of B.", BODY))
    story.append(P("<b>Solution.</b>", BODY))
    story.append(numbered([
        "From the loop equation the two unknown angles come out as \u03b8<sub>3</sub> = 21.8\u00b0 "
        "and \u03b8<sub>4</sub> = 81.8\u00b0, so A = (15.0, 25.98) mm and B = (98.57, 59.39) mm.",
        "v<sub>A</sub> = \u03c9<sub>2</sub> \u00b7 O<sub>2</sub>A = 10 \u00d7 0.030 = 0.300 m/s, "
        "perpendicular to O<sub>2</sub>A.",
        "<b>Locate I<sub>24</sub></b>: the coupler AB produced meets the frame line at "
        "x = \u221250 mm, i.e. 50 mm from O<sub>2</sub> and 140 mm from O<sub>4</sub>.",
        "The point I<sub>24</sub> belongs to links 2 and 4, so \u03c9<sub>2</sub> \u00b7 50 = "
        "\u03c9<sub>4</sub> \u00b7 140, giving \u03c9<sub>4</sub> = 3.57 rad/s anticlockwise.",
        "<b>Locate I<sub>13</sub></b>: O<sub>2</sub>A and O<sub>4</sub>B produced meet at "
        "(120, 207.9) mm, 210 mm from A. Then \u03c9<sub>3</sub> = v<sub>A</sub>/I<sub>13</sub>A "
        "= 0.300/0.210 = 1.43 rad/s, clockwise.",
        "v<sub>B</sub> = \u03c9<sub>4</sub> \u00b7 O<sub>4</sub>B = 3.57 \u00d7 0.060 = "
        "0.214 m/s, perpendicular to O<sub>4</sub>B.",
    ]))
    story.append(KeepTogether(table([
        ["Quantity", "IC method", "Loop equation", "Polygon reading"],
        ["\u03c9<sub>3</sub>", "1.43 rad/s clockwise", "\u22121.429 rad/s", "1.43 rad/s"],
        ["\u03c9<sub>4</sub>", "3.57 rad/s anticlockwise", "+3.571 rad/s", "3.57 rad/s"],
        ["v<sub>B</sub>", "0.214 m/s", "0.2143 m/s", "0.214 m/s"],
    ], [30 * mm, 50 * mm, 42 * mm, None])))
    story.append(P(
        "<b>Comment.</b> The IC distances here are deliberately clean — 50, 140, 210, 150 — "
        "which is why the ratio 50/140 reproduces the loop result exactly. On a real drawing the "
        "distances are read with a rule, and the centre farthest from the mechanism carries the "
        "largest error. The examiner accepts the construction if the distances are written on the "
        "figure and the division is shown.", BODY))

    # ------------------------------------------------------------------ Example 4
    story.append(P("14.4  Example 4 — the same four-bar for acceleration", H2))
    story.append(P(
        "<b>Given.</b> The data of Example 3, with \u03c9<sub>2</sub> constant. <b>Find</b> the "
        "angular accelerations of the coupler and the rocker, and the acceleration of B.", BODY))
    story.append(P("The two loop equations, differentiated twice, are", BODY))
    story.append(eq("\u03b1<sub>3</sub>(83.571) \u2212 \u03b1<sub>4</sub>(8.571) = 100(30)(0.866) "
                    "+ 2.041(33.404) \u2212 12.755(59.385) = 1908.9"))
    story.append(eq("\u03b1<sub>3</sub>(33.404) \u2212 \u03b1<sub>4</sub>(59.385) = "
                    "\u2212100(30)(0.5) \u2212 2.041(83.571) + 12.755(8.571) = \u22121561.3"))
    story.append(P(
        "Eliminating \u03b1<sub>4</sub> gives \u03b1<sub>3</sub> = 27.1 rad/s\u00b2 and back "
        "substitution gives \u03b1<sub>4</sub> = 41.5 rad/s\u00b2, both anticlockwise. The "
        "acceleration of B is then the vector sum of the normal and tangential parts about "
        "O<sub>4</sub>:", BODY))
    story.append(eq("a<sub>B</sub> = \u03c9<sub>4</sub>\u00b2\u00b7O<sub>4</sub>B (towards "
                    "O<sub>4</sub>) + \u03b1<sub>4</sub>\u00b7O<sub>4</sub>B (\u22a5 "
                    "O<sub>4</sub>B)"))
    story.append(P(
        "which is 12.755 \u00d7 0.060 = 0.765 m/s\u00b2 towards O<sub>4</sub> combined with "
        "41.53 \u00d7 0.060 = 2.49 m/s\u00b2 perpendicular to it: a<sub>B</sub> = 2.61 "
        "m/s\u00b2 at 189\u00b0 from the frame direction.", BODY))
    story.append(P(
        "<b>Comment.</b> Two checks are worth writing down, because they take one line each and "
        "they catch the classic sign error. First, the coefficient matrix is the same as for "
        "velocity, so if the velocity solution is right the matrix is right. Second, the "
        "tangential part of a<sub>BA</sub> must be perpendicular to AB: recompute it as "
        "\u03b1<sub>3</sub> \u00d7 AB = 27.1 \u00d7 0.090 = 2.44 m/s\u00b2 and check that it "
        "appears at right angles to the coupler on the polygon.", BODY))

    # ------------------------------------------------------------------ Example 5
    story.append(P("14.5  Example 5 — the Coriolis component", H2))
    story.append(P(
        "<b>Given.</b> A Whitworth quick-return mechanism: crank OA = 100 mm turning at "
        "20 rad/s, the slotted lever pivoted at C, 300 mm from the crank centre O. At the "
        "instant shown \u03b8 = 60\u00b0. <b>Find</b> the sliding velocity of the crank pin in "
        "the slot, the angular velocity of the lever, and the Coriolis acceleration of the pin.",
        BODY))
    story.append(P("<b>Solution.</b>", BODY))
    story.append(numbered([
        "v<sub>A</sub> = 20 \u00d7 0.100 = 2.00 m/s, perpendicular to OA (at 150\u00b0 to the "
        "frame direction).",
        "The lever CA makes 77.2\u00b0 with the frame line; resolve v<sub>A</sub> along the slot "
        "and across it.",
        "Along the slot: v<sub>s</sub> = 1.369 m/s (towards C). Across the slot: 1.458 m/s, "
        "which is \u03c9<sub>lever</sub> \u00d7 CA, so \u03c9<sub>lever</sub> = "
        "1.458/0.2192 = 6.65 rad/s clockwise.",
        "Coriolis: 2\u03c9v<sub>s</sub> = 2 \u00d7 6.65 \u00d7 1.369 = 18.2 m/s\u00b2, "
        "perpendicular to the slot, in the sense obtained by turning v<sub>s</sub> through "
        "90\u00b0 clockwise (the sense of \u03c9).",
        "Compare: the pin's own centripetal term, \u03c9<sub>lever</sub>\u00b2 \u00d7 CA = "
        "44.3 \u00d7 0.219 = 9.7 m/s\u00b2, is only half the Coriolis term. In a quick-return "
        "mechanism the Coriolis acceleration usually dominates the diagram.",
    ]))
    story.append(box("Why this is the question candidates lose", [
        P("The Coriolis term belongs to the <i>point that slides</i>, not to the slot. Write the "
          "closure as a<sub>pin</sub> = a<sub>slot point</sub> + a<sub>rel</sub> + "
          "a<sub>Coriolis</sub>, with each term's direction named. Adding 2\u03c9v to the wrong "
          "body, or forgetting it, changes the answer by a factor of two or more, and the "
          "examiner can see which was done from the polygon's shape.", SMALL),
    ]))

    # ------------------------------------------------------------------ Example 6
    story.append(P("14.6  Example 6 — the analytical maximum", H2))
    story.append(P(
        "<b>Given.</b> An in-line slider-crank with r = 50 mm, l = 200 mm, \u03c9 = 10 rad/s. "
        "<b>Find</b> the crank angle of maximum piston velocity, that velocity, and the "
        "acceleration at the dead centre; compare with the value at \u03b8 = 60\u00b0.", BODY))
    story.append(P("With n = l/r = 4, the series velocity is", BODY))
    story.append(eq("v = \u03c9r(sin\u03b8 + sin2\u03b8/8)  [m/s]"))
    story.append(P("and its derivative vanishes when", BODY))
    story.append(eq("cos\u03b8 + cos2\u03b8/4 = 0 \u2192 2cos\u00b2\u03b8 + 4cos\u03b8 \u2212 1 = 0 "
                    "\u2192 cos\u03b8 = 0.2247"))
    story.append(P(
        "so \u03b8 = 77.0\u00b0 from the series expression. Substituting back gives "
        "v<sub>max</sub> = 0.5 \u00d7 1.030 = 0.515 m/s. The exact expression, maximised "
        "numerically, puts the peak at 76.7\u00b0 with the same value 0.515 m/s — a difference of "
        "0.3\u00b0, which is the price of the two-term series and is negligible for design.", BODY))
    story.append(table([
        ["Position", "Piston velocity", "Piston acceleration"],
        ["\u03b8 = 0\u00b0 (outer dead centre, 250 mm from O)", "0", "6.25 m/s\u00b2 towards O"],
        ["\u03b8 = 60\u00b0", "0.488 m/s", "1.88 m/s\u00b2 towards O"],
        ["\u03b8 = 76.7\u00b0 (maximum velocity)", "0.515 m/s", "0 \u2014 acceleration is zero here"],
        ["\u03b8 = 90\u00b0", "0.500 m/s", "\u22121.25 m/s\u00b2 (away from O)"],
        ["\u03b8 = 180\u00b0 (inner dead centre, 150 mm from O)", "0", "3.75 m/s\u00b2 away from O"],
    ], [55 * mm, 40 * mm, None]))
    story.append(P(
        "<b>Comment.</b> The table is the answer to a dozen short questions at once. The velocity "
        "is greatest at 77\u00b0, not 90\u00b0; the acceleration is greatest at the dead centres, "
        "where the velocity is zero; and the two dead centres do not have equal acceleration "
        "magnitudes once the series is truncated asymmetrically — here 6.25 at the outer dead centre against 3.75 at the inner, the "
        "primary parts adding and subtracting the secondary part. A candidate who writes that "
        "sentence has understood the chapter, and examiners mark it.", BODY))
    story.append(PageBreak())
    return story


def formula_sheet():
    story = [P("15. Formula sheet", H1)]
    story.append(P(
        "Everything needed for Q1, on one spread. Symbols: r crank radius, l connecting rod, "
        "n = l/r, \u03b8 crank angle, \u03c6 obliquity, \u03c9 angular velocity, \u03b1 angular "
        "acceleration, \u03c9<sub>2</sub> input.", BODY))

    story.append(P("Kinematics of a rigid link", H2))
    story.append(table([
        ["Quantity", "Relation", "Note"],
        ["Relative velocity", "v<sub>B</sub> = v<sub>A</sub> + v<sub>BA</sub>",
         "v<sub>BA</sub> \u22a5 AB, magnitude \u03c9\u00b7AB"],
        ["Velocity image", "\u25b3abc \u223c \u25b3ABC, rotated 90\u00b0",
         "Any point rigidly on the link"],
        ["Relative acceleration", "a<sub>B</sub> = a<sub>A</sub> + a<sup>r</sup><sub>BA</sub> + "
         "a<sup>t</sup><sub>BA</sub>", "radial towards A, tangential \u22a5 AB"],
        ["Radial part", "v<sub>BA</sub>\u00b2/AB = \u03c9\u00b2\u00b7AB", "Known from the "
         "velocity polygon"],
        ["Tangential part", "\u03b1\u00b7AB", "Direction known, magnitude unknown"],
        ["Acceleration image", "Similar to the link, not rotated", "Same construction as the "
         "velocity image"],
        ["Coriolis", "2\u03c9v, perpendicular to the slot", "Rotate v through 90\u00b0 in the "
         "sense of \u03c9"],
        ["Rubbing velocity", "(\u03c9<sub>1</sub> \u2212 \u03c9<sub>2</sub>)r", "r = pin radius"],
        ["Degrees of freedom", "3(n \u2212 1) \u2212 2j<sub>1</sub> \u2212 j<sub>2</sub>",
         "Kutzbach"],
        ["Instantaneous centres", "n(n \u2212 1)/2", "Four-bar: six"],
    ], [36 * mm, 60 * mm, None]))

    story.append(P("Instantaneous centres", H2))
    story.append(table([
        ["Quantity", "Relation"],
        ["Kennedy's theorem", "Three bodies in relative motion: their three ICs are collinear"],
        ["Velocity from a centre", "v = \u03c9 \u00d7 (distance from the centre)"],
        ["Four-bar rocker", "\u03c9<sub>4</sub>/\u03c9<sub>2</sub> = "
         "(I<sub>24</sub>O<sub>2</sub>)/(I<sub>24</sub>O<sub>4</sub>)"],
        ["Shared point", "v<sub>A</sub> = \u03c9<sub>2</sub>\u00b7O<sub>2</sub>A = "
         "\u03c9<sub>3</sub>\u00b7I<sub>13</sub>A"],
        ["Slider pair", "I<sub>13</sub> at infinity, perpendicular to the guide"],
    ], [42 * mm, None]))

    story.append(P("Slider-crank, in line", H2))
    story.append(table([
        ["Quantity", "Exact", "Series (two terms)"],
        ["Obliquity", "sin\u03c6 = sin\u03b8/n", "same"],
        ["Position", "r cos\u03b8 + l cos\u03c6", "r[(1 + 1/n) \u2212 cos\u03b8 \u2212 "
         "cos2\u03b8/4n]"],
        ["Velocity", "\u2212\u03c9r sin(\u03b8+\u03c6)/cos\u03c6", "\u2212\u03c9r(sin\u03b8 + "
         "sin2\u03b8/2n)"],
        ["Acceleration", "\u2212\u03c9\u00b2r[cos\u03b8 \u2212 sin\u03b8tan\u03c6 + "
         "(r/l)cos\u00b2\u03b8/cos\u00b3\u03c6]", "\u2212\u03c9\u00b2r(cos\u03b8 + "
         "cos2\u03b8/n)"],
        ["Rod \u03c9", "\u03c9r cos\u03b8/(l cos\u03c6)", "\u03c9(r/l) cos\u03b8"],
        ["Rod \u03b1", "\u2212\u03c9\u00b2(r/l) sin\u03b8/cos\u00b2\u03c6", "\u2212\u03c9\u00b2"
         "(r/l) sin\u03b8"],
        ["Dead-centre acceleration", "\u03c9\u00b2r(1 + 1/n)", "same (series is exact there)"],
        ["Maximum velocity angle", "cos\u03b8 = [\u221an + \u221a(n\u00b2 + 8)]/4",
         "\u03b8 \u2248 77\u00b0 for n = 4"],
        ["Maximum velocity", "\u2248 \u03c9r\u221a(1 + 1/n\u00b2)", "1.03\u03c9r for n = 4"],
    ], [36 * mm, 62 * mm, None]))

    story.append(P("Four-bar, loop equations", H2))
    story.append(table([
        ["Step", "Equation"],
        ["Position", "r<sub>2</sub>e<sup>i\u03b8\u2082</sup> + r<sub>3</sub>e<sup>i\u03b8\u2083"
         "</sup> = r<sub>1</sub> + r<sub>4</sub>e<sup>i\u03b8\u2084</sup>"],
        ["Velocity", "\u03c9<sub>2</sub>r<sub>2</sub>e<sup>i\u03b8\u2082</sup> + "
         "\u03c9<sub>3</sub>r<sub>3</sub>e<sup>i\u03b8\u2083</sup> = \u03c9<sub>4</sub>r<sub>4"
         "</sub>e<sup>i\u03b8\u2084</sup>"],
        ["Acceleration", "\u03b1<sub>3</sub>r<sub>3</sub>e<sup>i\u03b8\u2083</sup> \u2212 "
         "\u03b1<sub>4</sub>r<sub>4</sub>e<sup>i\u03b8\u2084</sup> = "
         "\u03c9\u2082\u00b2r<sub>2</sub>e<sup>i\u03b8\u2082</sup> + "
         "\u03c9\u2083\u00b2r<sub>3</sub>e<sup>i\u03b8\u2083</sup> \u2212 "
         "\u03c9\u2084\u00b2r<sub>4</sub>e<sup>i\u03b8\u2084</sup>"],
        ["Practically", "Take real and imaginary parts: two linear equations for the two "
         "unknowns at each step"],
    ], [30 * mm, None]))
    story.append(PageBreak())
    return story


def strategy():
    story = [P("16. Examination strategy and common errors", H1)]
    story.append(P("16.1  A time plan for a 16-mark Q1", H2))
    story.append(table([
        ["Minutes", "What you do"],
        ["0–2", "Read the whole question; underline every given length and the one angular "
         "velocity. Note whether it says \u201cgraphical\u201d, \u201canalytical\u201d or "
         "both."],
        ["2–8", "Draw the mechanism to scale, large — at least 120 mm across. Write the scale "
         "under the figure now, not later."],
        ["8–20", "Velocity polygon: pole, first vector, two directions per unknown point, image "
         "for any coupler point. Table of results as you go."],
        ["20–28", "Angular velocities from the polygon, senses marked on the mechanism."],
        ["28–40", "Acceleration polygon: radial lengths calculated and written down, then the "
         "tangential intersection."],
        ["40–45", "Check one number against the closed form; write the sentence that compares "
         "them."],
    ], [22 * mm, None]))
    story.append(P(
        "If the question is split into (a) graphical and (b) analytical, do (a) first and let "
        "(b) be the check. If time runs out in the middle of the acceleration polygon, the marks "
        "already earned by a correct velocity polygon and a stated scale stay earned.", BODY))

    story.append(P("16.2  The ten errors that cost the most", H2))
    story.append(numbered([
        "No scale written on either diagram. The construction is then unmarkable.",
        "The first vector drawn in the wrong direction, because the sense of \u03c9 was not "
        "carried to the perpendicular.",
        "v<sub>BA</sub> drawn parallel to AB instead of perpendicular.",
        "The radial component of acceleration drawn from the wrong end of the link.",
        "Forgetting that the slider has no angular velocity, and trying to give it one.",
        "Adding the Coriolis term to a mechanism whose guide does not rotate — or omitting it "
        "where the guide does rotate.",
        "Using I<sub>13</sub> and I<sub>24</sub> of a four-bar interchangeably. I<sub>24</sub> "
        "lies on the frame line and gives \u03c9<sub>4</sub>; I<sub>13</sub> is the other one.",
        "Quoting an angular velocity without its sense, or an acceleration without its direction.",
        "Using the series formula where the question asks for the exact value at a large "
        "obliquity, or the reverse.",
        "No table of results: the examiner has to hunt for the answers, and marks what is easy "
        "to find.",
    ]))

    story.append(P("16.3  The one-page checklist before you hand in", H2))
    story.append(box(None, [
        P("[ ]  Mechanism drawn to scale, scale written under it", SMALL),
        P("[ ]  Velocity polygon: pole, scale, both closing conditions", SMALL),
        P("[ ]  Every angular velocity with magnitude <i>and</i> sense", SMALL),
        P("[ ]  Radial components calculated as v\u00b2/L, written down", SMALL),
        P("[ ]  Acceleration polygon closed; tangential parts identified", SMALL),
        P("[ ]  Coriolis term included where there is a sliding pair on a rotating link", SMALL),
        P("[ ]  Table of results with units", SMALL),
        P("[ ]  One sentence comparing construction with calculation", SMALL),
        P("[ ]  Answer to the question actually asked (some ask for a ratio, not a velocity)",
          SMALL),
    ]))
    story.append(Spacer(1, 3 * mm))
    story.append(P("End of the Question 1 set. Question 2 — dynamic balancing — follows in the "
                   "next document of the series, in the same pattern: questions first, then the "
                   "content needed to answer them.", SMALL))
    return story
