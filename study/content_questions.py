"""Front matter and the question bank for Question 1."""

from reportlab.lib.units import mm
from reportlab.platypus import PageBreak, Spacer

import figures
from doc_kit import (BODY, BODY_LEFT, CAPTION, EQ, H1, H2, H3, KICKER, SMALL, SUBTITLE,
                     TINY, TITLE, Figure, P, Rule, box, bullets, eq, numbered, table)


def cover():
    story = []
    story.append(Spacer(1, 26 * mm))
    story.append(P("THEORY OF MACHINES", KICKER))
    story.append(P("Question 1<br/>Velocity and Acceleration Analysis", TITLE))
    story.append(P("Graphical and analytical methods, with the theory the examiner asks for",
                   SUBTITLE))
    story.append(Spacer(1, 4 * mm))
    story.append(Rule(thickness=1.4, before=2, after=8))
    story.append(P(
        "A complete preparation set for the first question of the paper: the question bank "
        "first, then the syllabus content needed to answer every one of those questions, six "
        "worked examples with numbers checked against their own formulas, a formula sheet, and "
        "the marking habits that decide where the marks are lost. It is the first of four "
        "documents; Q2 (dynamic balancing), Q3 (cams) and Q4 (turning moment) follow in the "
        "same pattern.", BODY))
    story.append(Spacer(1, 5 * mm))

    story.append(P("The paper, as the pattern sheet gives it", H3))
    story.append(table([
        ["Question", "Topic", "What the syllabus note asks for"],
        ["Q1", "Velocity and acceleration",
         "Velocity: graphical and analytical, with theory. Acceleration: analytical with "
         "theory (and graphical, which is how it is examined)."],
        ["Q2", "Balancing", "Dynamic balancing of rotating masses."],
        ["Q3", "Cams", "Double dwell (cycloidal, polynomial), single dwell (polynomial), "
         "symmetry and asymmetry."],
        ["Q4", "Turning moment diagram", "Fluctuation of energy and speed; flywheel."],
    ], [20 * mm, 42 * mm, None]))
    story.append(Spacer(1, 3 * mm))
    story.append(P(
        "Q1 is the only question that can be answered almost entirely by construction: a "
        "correctly drawn polygon, a stated scale and a table of results will carry most of the "
        "marks even when the arithmetic is imperfect. That is the opposite of Q2, Q3 and Q4, "
        "where the derivation is the answer. Plan the time accordingly.", BODY))
    story.append(Spacer(1, 6 * mm))
    story.append(box("How to use this set", [
        P("<b>1.</b> Read the question bank and mark the five question types that look most "
          "familiar — the pattern repeats from year to year.", SMALL),
        P("<b>2.</b> Work through the content in order; every section ends with the statement a "
          "written answer must contain.", SMALL),
        P("<b>3.</b> Reproduce the six worked examples on paper with the book closed. If a "
          "polygon closes and the numbers agree to the last digit, the method is yours.", SMALL),
        P("<b>4.</b> Revise from the formula sheet only, in the last week.", SMALL),
    ]))
    story.append(PageBreak())
    return story


def contents_page(pages=None):
    """Contents with real folios. `pages` maps a section number to its printed page."""
    pages = pages or {}
    story = [P("Contents", H1), Rule(before=0, after=10)]
    rows = [
        ["Part I", "The question bank", ""],
        ["", "1. How Q1 is set, and what each part is worth", "3"],
        ["", "2. Section A — theory and short answers", "4"],
        ["", "3. Section B — velocity, graphical", "4"],
        ["", "4. Section C — acceleration, graphical", "5"],
        ["", "5. Section D — analytical methods", "6"],
        ["", "6. Section E — full-length questions", "6"],
        ["", "7. Which method for which mechanism", "7"],
        ["Part II", "The syllabus content", ""],
        ["", "8. Fundamentals and notation", "8"],
        ["", "9. Velocity: the relative velocity method", "9"],
        ["", "10. Velocity: instantaneous centres", "12"],
        ["", "11. Acceleration: the polygon and its images", "14"],
        ["", "12. The Coriolis component", "17"],
        ["", "13. Analytical methods", "19"],
        ["Part III", "Practice and revision", ""],
        ["", "14. Six worked examples", "22"],
        ["", "15. Formula sheet", "27"],
        ["", "16. Examination strategy and common errors", "29"],
    ]
    data = []
    for part, title, page in rows:
        key = title.split(".")[0].strip() if not part else ""
        folio = str(pages.get(key, "\u2013")) if key else ""
        if part:
            data.append([P(f"<b>{part}</b>", SMALL), P(f"<b>{title}</b>", SMALL),
                         P(f"<b>{folio}</b>", SMALL)])
        else:
            data.append([P("", SMALL), P(f"&nbsp;&nbsp;&nbsp;{title}", SMALL), P(folio, SMALL)])
    story.append(table(data, [18 * mm, None, 12 * mm], header=False, font_size=9))
    story.append(Spacer(1, 6 * mm))
    story.append(P(
        "Page numbers are the printed folios. Figures are numbered in order through the "
        "document; every figure is a line drawing, so the set prints legibly in black and "
        "white.", TINY))
    story.append(PageBreak())
    return story


def question_bank():
    story = []
    story.append(P("Part I. The question bank", H1))
    story.append(P(
        "Forty-four questions, grouped by the method they test. Marks are the range the pattern "
        "sheet implies: 2–3 for a definition, 6–8 for a single polygon, 12–16 for a full "
        "question with a drawing and two parts. The grey line under each question is what the "
        "examiner is looking for — write that first, then the working.", BODY))

    story.append(P("1. How Q1 is set, and what each part is worth", H2))
    story.append(P(
        "Across the usual three-hour paper, Q1 is built from three kinds of part. The first is "
        "a short theoretical statement (why the velocity image exists, when Coriolis appears, "
        "what Kennedy's theorem says). The second is a construction: a mechanism is given with "
        "one angular velocity, and the velocities or accelerations of the remaining links are "
        "wanted. The third is analytical: derive the slider-crank expressions, or solve a "
        "four-bar by the loop equation. A typical Q1 is (a) theory 3 marks, (b) polygon 7 marks, "
        "(c) analytical check or a second position 6 marks.", BODY))
    story.append(table([
        ["Part", "What is asked", "Marks", "What earns them"],
        ["Theory", "A statement, a proof, a distinction",
         "2–4", "The exact wording: theorem, condition, direction rule, formula with symbols "
         "defined."],
        ["Construction", "Velocity or acceleration polygon for a given position",
         "6–10", "Correct scale, both closing conditions, a table of answers with units, and "
         "the angular velocities marked with their sense."],
        ["Analytical", "Derivation or a closed-form solution",
         "6–10", "The free-body vector loop, the two simultaneous equations, the substitution "
         "shown, and a numerical check against the polygon."],
        ["Combined", "Both methods on one mechanism, compared",
         "12–16", "Agreement between the two answers, and one sentence on why the polygon and "
         "the formula must agree."],
    ], [26 * mm, 52 * mm, 15 * mm, None]))

    # ---------------------------------------------------------------- Section A
    story.append(P("2. Section A — theory and short answers (2–3 marks each)", H2))
    story.append(numbered([
        "Define the velocity of a point on a rigid link and state why the velocity of a rigid "
        "link is completely described by the velocity of one point together with the angular "
        "velocity of the link.<br/><font color='#565656'>Expect: v<sub>B</sub> = v<sub>A</sub> + v<sub>BA</sub>, "
        "with v<sub>BA</sub> perpendicular to AB and equal to \u03c9\u00b7AB.</font>",
        "State the velocity image theorem for a rigid link and prove it in two lines.<br/>"
        "<font color='#565656'>Expect: the triangle of velocities is similar to the link polygon and turned "
        "through 90\u00b0; proof from v<sub>BA</sub> \u22a5 AB for every pair of points.</font>",
        "State Kennedy's theorem and prove that the three instantaneous centres of three "
        "bodies in relative motion are collinear.<br/><font color='#565656'>Expect: reduction to a contradiction "
        "with the perpendiculars to the velocities of the common point.</font>",
        "Classify instantaneous centres with examples: fixed, permanent, neither.<br/>"
        "<font color='#565656'>Expect: four-bar has two fixed (I<sub>12</sub>, I<sub>14</sub>) and one permanent "
        "(I<sub>23</sub>); the slider pair's I<sub>13</sub> is at infinity.</font>",
        "Why does a sliding pair have its instantaneous centre at infinity, and what does that "
        "mean for the velocity of the sliding body?",
        "Define rubbing velocity at a pin joint, give its expression, and explain why a larger "
        "pin is worse for a given angular velocity difference.",
        "State the condition under which the Coriolis component of acceleration is zero, and "
        "give two mechanisms in which it is not.",
        "Distinguish radial and tangential components of the acceleration of a point on a link; "
        "state the magnitude and direction of each.",
        "State the acceleration image theorem and explain why it holds for any point rigidly "
        "attached to a link.",
        "In a slider-crank, show that the piston velocity is maximum neither at \u03b8 = 90\u00b0 "
        "nor at \u03b8 = 45\u00b0, and state the exact condition for the maximum.",
        "Explain the term secondary force in a slider-crank and identify the term in the "
        "acceleration expression that produces it.",
        "Compare the relative velocity method and the instantaneous-centre method for a "
        "six-link mechanism: which is faster, which is more accurate, and why?",
    ]))

    # ---------------------------------------------------------------- Section B
    story.append(P("3. Section B — velocity by construction (6–10 marks each)", H2))
    story.append(numbered([
        "In a four-bar O<sub>2</sub>ABO<sub>4</sub>, O<sub>2</sub>A = 30 mm, AB = 90 mm, "
        "O<sub>4</sub>B = 60 mm, O<sub>2</sub>O<sub>4</sub> = 90 mm. The crank turns at "
        "10 rad/s counter-clockwise, \u03b8<sub>2</sub> = 60\u00b0. Find \u03c9<sub>3</sub>, "
        "\u03c9<sub>4</sub> and the velocity of the midpoint of AB.<br/><font color='#565656'>Expect: velocity "
        "polygon o–a<sub>1</sub>–b<sub>1</sub>, then the image point at the midpoint.</font>",
        "A slider-crank has r = 50 mm, l = 200 mm, \u03c9 = 10 rad/s. At \u03b8 = 60\u00b0 find "
        "the piston velocity and the angular velocity of the connecting rod.<br/>"
        "<font color='#565656'>Expect: 0.488 m/s and 1.28 rad/s, with the sense marked on the figure.</font>",
        "Repeat the previous question for an offset slider-crank with the line of stroke offset "
        "by 25 mm, and state how the offset changes the stroke and the velocity at the dead "
        "centres.",
        "In a Whitworth quick-return mechanism the crank is 100 mm and turns at 20 rad/s; the "
        "slotted lever pivots 300 mm from the crank centre. Find the velocity of the ram at the "
        "instant shown and the quick-return ratio.",
        "A toggle mechanism is used to press a die. At the toggle position the two links are "
        "almost collinear. Explain, with a velocity polygon, why a small slider velocity "
        "produces a very large force at the die.",
        "An oscillating-cylinder engine has the cylinder pivoted at a fixed point and the piston "
        "rod connected to the crank. Find the angular velocity of the cylinder when the crank "
        "has turned 45\u00b0 from the outer dead centre.",
        "In a beam engine the crank O<sub>1</sub>A drives a rocking beam through a connecting "
        "rod; the beam drives the piston rod through a second rod. Find the velocity of the "
        "piston for the position given, using two velocity images.",
        "A pantograph has all four pins of its two long links at the vertices of a "
        "parallelogram. Prove by velocity images that the tracing point describes a curve "
        "similar to the path of the guide point, and find the ratio of the speeds.",
        "For the four-bar of question 1, find \u03c9<sub>3</sub> and \u03c9<sub>4</sub> by the "
        "instantaneous-centre method and compare with the polygon result.<br/><font color='#565656'>Expect: "
        "\u03c9<sub>4</sub>/\u03c9<sub>2</sub> = I<sub>24</sub>O<sub>2</sub> / "
        "I<sub>24</sub>O<sub>4</sub>, both distances measured on the drawing.</font>",
    ]))

    # ---------------------------------------------------------------- Section C
    story.append(P("4. Section C — acceleration by construction (6–10 marks each)", H2))
    story.append(numbered([
        "For the slider-crank of Section B question 2, draw the acceleration polygon and find "
        "the piston acceleration and the angular acceleration of the rod at \u03b8 = 60\u00b0."
        "<br/><font color='#565656'>Expect: 1.88 m/s\u00b2 towards the crank centre and 22.7 rad/s\u00b2.</font>",
        "For the four-bar of Section B question 1, draw the acceleration polygon and find the "
        "acceleration of B and the angular accelerations of the coupler and the rocker.",
        "Repeat the offset slider-crank of Section B question 3 for acceleration, and explain "
        "why the offset mechanism has a larger acceleration at the dead centres than the "
        "in-line one.",
        "In the Whitworth quick-return mechanism of Section B question 4, find the acceleration "
        "of the ram, including the Coriolis component, and state its direction.",
        "An oscillating-cylinder engine: find the angular acceleration of the cylinder at the "
        "position given, and identify the Coriolis term in the answer.",
        "At the toggle position of a press, find the acceleration of the die for a constant "
        "crank speed, and explain why the acceleration peaks as the links become collinear.",
        "A four-bar has the crank and the rocker parallel and equal, and the coupler equal to "
        "the frame (a parallelogram linkage). Show that the coupler has no angular velocity but "
        "does have angular acceleration at every instant, and find that acceleration.",
        "A quick-return mechanism is driven at constant speed. Sketch the acceleration of the "
        "ram against crank angle over one revolution and mark the discontinuities.",
    ]))

    # ---------------------------------------------------------------- Section D
    story.append(P("5. Section D — analytical methods (6–10 marks each)", H2))
    story.append(numbered([
        "Derive the exact expressions for the displacement, velocity and acceleration of the "
        "piston of an in-line slider-crank in terms of crank angle, and reduce them to the "
        "two-term series used in design.",
        "From the series expression, find the crank angle at which the piston velocity is a "
        "maximum, and the value of that maximum for n = l/r = 4.",
        "Derive the expression for the acceleration of the piston at the dead centres and show "
        "it exceeds \u03c9\u00b2r by the factor (1 + 1/n).",
        "For an offset slider-crank with offset e, derive the piston displacement and velocity, "
        "and show that the two strokes are unequal.",
        "Write the vector loop of a four-bar and derive the two equations that give "
        "\u03c9<sub>3</sub> and \u03c9<sub>4</sub>; solve them for the numerical data of "
        "Section B question 1.",
        "Differentiate the loop equations once more and derive \u03b1<sub>3</sub> and "
        "\u03b1<sub>4</sub>; state why the matrix of coefficients is the same as in the velocity "
        "problem.",
        "Starting from acceleration in polar coordinates, derive the Coriolis component "
        "2\u03c9v and state the rule for its direction.",
        "A pin slides in a slot that rotates at \u03c9 = 6 rad/s with a sliding velocity of "
        "1.4 m/s. Find the Coriolis acceleration and its direction relative to the slot.",
        "Show that the angular velocity ratio of a four-bar, written with instantaneous centres, "
        "is identical to the ratio obtained from the vector loop.",
    ]))

    # ---------------------------------------------------------------- Section E
    story.append(P("6. Section E — full-length questions (12–16 marks)", H2))
    story.append(numbered([
        "A slider-crank has r = 100 mm, l = 400 mm and runs at 300 rev/min. For \u03b8 = 45\u00b0: "
        "(a) draw the velocity polygon and find the piston velocity; (b) draw the acceleration "
        "polygon and find the piston acceleration; (c) find the maximum piston velocity over the "
        "cycle analytically and compare with (a).",
        "A four-bar O<sub>2</sub>ABO<sub>4</sub> has O<sub>2</sub>A = 25 mm, AB = 100 mm, "
        "O<sub>4</sub>B = 75 mm, O<sub>2</sub>O<sub>4</sub> = 100 mm and \u03c9<sub>2</sub> = "
        "12 rad/s. (a) Locate all six instantaneous centres; (b) find \u03c9<sub>3</sub> and "
        "\u03c9<sub>4</sub> by the IC method; (c) check both by the velocity polygon.",
        "A Whitworth quick-return mechanism has a crank of 75 mm at 90 rev/min and a lever pivot "
        "150 mm from the crank centre. (a) Find the velocity of the ram at the two extreme "
        "positions of the lever; (b) find the acceleration of the ram at the mid-position, "
        "including Coriolis; (c) state the quick-return ratio.",
        "An engine mechanism is of the oscillating-cylinder type. The crank is 80 mm, the "
        "connecting rod 240 mm, and the cylinder pivot is 200 mm from the crank centre. For a "
        "crank angle of 60\u00b0: (a) find the angular velocity of the cylinder; (b) find its "
        "angular acceleration; (c) explain which part of (b) is the Coriolis term.",
        "Two links of equal length are pinned at their midpoints and their ends carry sliders "
        "constrained to two perpendicular guides. Show that the path of the midpoint of one "
        "link is an ellipse of semi-axes a and b, and find the velocity of the slider when the "
        "other slider is at its extreme position.",
        "A cam-driven follower is replaced by a four-bar with a quick-return ratio of 1.4. "
        "(a) Design the link lengths for the ratio; (b) find the maximum angular acceleration of "
        "the rocker; (c) state one reason the four-bar is preferred at high speed.",
    ]))

    # ---------------------------------------------------------------- method table
    story.append(P("7. Which method for which mechanism", H2))
    story.append(P(
        "The examiner does not say which method to use. This table is the decision, in one "
        "glance.", BODY))
    story.append(table([
        ["Mechanism", "Velocity", "Acceleration", "Watch for"],
        ["Four-bar", "Polygon or IC; IC is faster, polygon is safer",
         "Polygon (image theorem)", "The image point for a coupler point off the link line"],
        ["In-line slider-crank", "Formula, then polygon as check",
         "Formula or polygon", "Obliquity \u03c6; the sign of the piston acceleration"],
        ["Offset slider-crank", "Polygon", "Polygon", "The offset enters both the position and "
         "the stroke"],
        ["Quick-return (slotted lever)", "Polygon with the sliding pair",
         "Polygon with Coriolis", "2\u03c9v is often larger than every other term"],
        ["Toggle / press", "Polygon at the near-collinear position",
         "Polygon", "The drawing must be large: small angles amplify errors"],
        ["Oscillating cylinder", "Polygon", "Polygon with Coriolis", "Two rotating frames meet "
         "at the piston"],
        ["Any six-link chain", "IC if the centres can be located, else polygon",
         "Polygon only", "Six links: count the ICs, n(n\u22121)/2 = 15"],
    ], [42 * mm, 46 * mm, 38 * mm, None]))
    story.append(PageBreak())
    return story
