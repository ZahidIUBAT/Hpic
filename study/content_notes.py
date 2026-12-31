"""Part II: the syllabus content — fundamentals, velocity, acceleration, Coriolis, analysis."""

from reportlab.lib.units import mm
from reportlab.platypus import KeepTogether, PageBreak, Spacer

import figures
from doc_kit import (BODY, BODY_LEFT, H1, H2, H3, SMALL, Figure, P, Rule, box, bullets, eq,
                     numbered, table)


def fundamentals():
    story = [P("Part II. The syllabus content", H1)]
    story.append(P(
        "Everything in this part exists to answer the questions in Part I. The order is the "
        "order of the book, because that is the order of the exam: definitions, then velocity by "
        "construction, then instantaneous centres, then acceleration, then the Coriolis case, "
        "then the closed forms.", BODY))

    story.append(P("8. Fundamentals and notation", H2))
    story.append(P(
        "A mechanism is a set of rigid bodies connected so that the motion of one determines "
        "the motion of all. Two facts carry the whole chapter:", BODY))
    story.append(bullets([
        "<b>A rigid body keeps its shape.</b> The distance between any two of its points is "
        "constant, so the velocity of one point relative to another can only be perpendicular "
        "to the line joining them.",
        "<b>Motion of a rigid body</b> = translation of one chosen point + rotation about that "
        "point. That is why one velocity and one angular velocity describe a whole link.",
    ]))
    story.append(P(
        "Notation used throughout. Angles are measured from the fixed link, counter-clockwise "
        "positive. \u03b8 is the input angle, \u03c6 the obliquity of a connecting rod (the angle "
        "between the rod and the line of stroke, positive when the rod leans forward), "
        "\u03c9 = d\u03b8/dt, \u03b1 = d\u03c9/dt. A point is named by a capital letter, its "
        "velocity by v with the point as subscript, and an image of that point on a velocity "
        "diagram by the lower-case letter: B and b, C and c.", BODY))
    story.append(P(
        "Degrees of freedom, which the examiner asks for in the same breath. For a planar "
        "mechanism with n links (the frame counted) and j<sub>1</sub> single joints and "
        "j<sub>2</sub> double joints, the Kutzbach criterion is", BODY))
    story.append(eq("F = 3(n \u2212 1) \u2212 2j<sub>1</sub> \u2212 j<sub>2</sub>"))
    story.append(P(
        "A four-bar has n = 4, j<sub>1</sub> = 4, so F = 1: one input. A slider-crank has "
        "n = 4, j<sub>1</sub> = 4 (three turning pairs and one sliding pair), so F = 1 again. "
        "If a question gives you a mechanism with F = 2, the answer begins by saying which two "
        "coordinates must be given before any polygon can be drawn.", BODY))

    story.append(box("What a written answer must contain", [
        P("The criterion with the counts written in — <i>n</i>, <i>j</i><sub>1</sub>, "
          "<i>j</i><sub>2</sub> — not just the number. Half the marks for a degrees-of-freedom "
          "question are in the counting.", SMALL),
    ]))

    story.append(P("Velocity and angular velocity: the one relation everything starts from", H3))
    story.append(P(
        "For two points A and B on the same rigid link, with \u03c9 the angular velocity of the "
        "link,", BODY))
    story.append(eq("v<sub>B</sub> = v<sub>A</sub> + v<sub>BA</sub>,&nbsp;&nbsp;&nbsp; "
                    "v<sub>BA</sub> = \u03c9 \u00d7 AB,&nbsp;&nbsp;&nbsp; "
                    "|v<sub>BA</sub>| = \u03c9\u00b7AB,&nbsp;&nbsp; v<sub>BA</sub> \u22a5 AB"))
    story.append(P(
        "The direction is the part candidates lose: v<sub>BA</sub> is perpendicular to AB and "
        "its sense is the sense in which B would move if the link turned about A. Draw the link, "
        "draw the perpendicular at B, and choose the side the rotation takes it to. If your "
        "polygon fails to close, this is nearly always why.", BODY))


    return story

def velocity_relative():
    story = [P("9. Velocity: the relative velocity method", H2)]
    story.append(P(
        "This is the general method: it works for any planar mechanism, it produces a diagram "
        "that can be marked, and it gives every link's angular velocity in one construction. The "
        "procedure is fixed, and so is the order of the work.", BODY))
    story.append(numbered([
        "<b>Draw the mechanism to scale</b> at the given position, and write the scale under "
        "the figure (for example 1 mm = 2 mm).",
        "<b>Choose the velocity scale</b> so the largest vector is 60–100 mm long. Write it "
        "beside the polygon: 1 mm = 20 mm/s.",
        "<b>Fix the points of known velocity.</b> A point on a fixed pivot has zero velocity: "
        "that is the pole <i>o</i> of the polygon.",
        "<b>Draw the first vector</b> from <i>o</i> for the point whose velocity is known "
        "completely in magnitude and direction — normally the crank pin, v = \u03c9r.",
        "<b>Solve each unknown point by two directions.</b> A point on a rotating link has its "
        "velocity perpendicular to that link; a point on a slider has its velocity along the "
        "guide. Two directions fix the point; draw the two perpendiculars and intersect them.",
        "<b>Scale the result</b>, convert to m/s, and find each angular velocity from "
        "v/link length. Mark the sense on the mechanism, not only on the polygon.",
    ]))
    story.append(Figure(figures.draw_slider_crank, height=44 * mm,
                        caption="Fig. 1  Slider-crank at \u03b8 = 60\u00b0 with r = 50 mm, "
                                "l = 200 mm. The obliquity \u03c6 = 12.5\u00b0; the foot x is "
                                "where B would be if the rod were horizontal."))

    story.append(P("The velocity image theorem", H3))
    story.append(P(
        "Any point C rigidly attached to a link AB has an image c on the velocity diagram such "
        "that triangle abc is similar to triangle ABC and turned through 90\u00b0. The proof is "
        "two lines: v<sub>CA</sub> = \u03c9 \u00d7 CA and v<sub>CB</sub> = \u03c9 \u00d7 CB, so "
        "both are perpendicular to their links and their lengths are in the ratio CA : CB. The "
        "triangle is therefore the link triangle rotated by 90\u00b0 and magnified by \u03c9.", BODY))
    story.append(P(
        "The theorem is what makes a coupler point cheap: locate the two end points on the "
        "polygon, then construct the third vertex as a similar triangle — no extra perpendiculars "
        "and no extra unknowns. It is also the basis of the acceleration image in section 11, "
        "which is the same statement one derivative later.", BODY))
    story.append(Figure(figures.draw_velocity_polygon, height=46 * mm,
                        caption="Fig. 2  The velocity polygon for Fig. 1, drawn to scale: "
                                "ob = 0.50 m/s, oc = 0.488 m/s, bc = 0.256 m/s. The rod's "
                                "\u03c9 = bc/l = 1.28 rad/s."))

    story.append(P("Micro-example: reading the polygon", H3))
    story.append(P(
        "With \u03c9<sub>2</sub> = 10 rad/s and r = 50 mm, v<sub>B</sub> = 0.50 m/s. The polygon "
        "closes with oc along the line of stroke. Scaling the drawing gives oc = 0.488 m/s, so "
        "the piston speed is 0.488 m/s towards O, and bc = 0.256 m/s, so "
        "\u03c9<sub>3</sub> = 0.256/0.200 = 1.28 rad/s. The same numbers come out of the closed "
        "form in section 13 — which is the check the examiner wants to see, in one line.", BODY))

    story.append(P("Angular velocity of a link, and rubbing velocity at a pin", H3))
    story.append(P(
        "Once two points of a link are on the polygon, the link's angular velocity is the "
        "relative velocity divided by the link length, \u03c9 = v<sub>BA</sub>/AB, and its sense "
        "is found by asking which way the image of B travelled about the image of A. For a "
        "slider, the slider itself has no angular velocity; the link driving it does.", BODY))
    story.append(P(
        "At a pin joint connecting two links whose angular velocities are \u03c9<sub>1</sub> and "
        "\u03c9<sub>2</sub>, the surfaces rub at", BODY))
    story.append(eq("v<sub>rub</sub> = (\u03c9<sub>1</sub> \u2212 \u03c9<sub>2</sub>) r,"
                    "&nbsp;&nbsp;&nbsp; r = radius of the pin"))
    story.append(P(
        "The relative angular velocity, not the absolute one, causes the wear: two links turning "
        "together at the same speed rub nowhere. That is why a four-bar's rocker pin wears faster "
        "than its frame pin at some crank positions, and why the expression is asked as a short "
        "question rather than as a construction.", BODY))

    story.append(box("What a written answer must contain", [
        P("<b>Scale</b> stated for both the mechanism and the polygon; the <b>pole</b> named; "
          "each unknown found by two <b>directions</b> written as words (\u201cbc \u22a5 BC, oc "
          "along the line of stroke\u201d); a <b>table</b> of results with units; and the "
          "<b>senses</b> marked on the mechanism. A polygon without a scale and a table is worth "
          "about half its marks.", SMALL),
    ]))


    return story

def velocity_ic():
    story = [P("10. Velocity: instantaneous centres", H2)]
    story.append(P(
        "An instantaneous centre is the point about which one body appears to rotate at this "
        "instant, as seen from another. For two bodies i and j the centre is written "
        "I<sub>ij</sub>; for n bodies there are n(n\u22121)/2 of them, so a four-bar has six and "
        "a six-link chain has fifteen. This is the method that answers \u201cfind the velocity "
        "ratio\u201d in one line and a division.", BODY))

    story.append(P("The three kinds", H3))
    story.append(bullets([
        "<b>Fixed</b> centres: between a moving link and the frame — I<sub>12</sub> and "
        "I<sub>14</sub> of a four-bar, at the two pivots.",
        "<b>Permanent</b> centres: between two links pinned together — the pin itself, "
        "I<sub>23</sub> at B and I<sub>34</sub> at the rocker pin.",
        "<b>Neither</b> (the ones you have to find): between links that are not directly "
        "connected — I<sub>13</sub> and I<sub>24</sub> of a four-bar.",
    ]))
    story.append(P(
        "A sliding pair is the special case: the instantaneous centre lies on the perpendicular "
        "to the sliding direction, at infinity — which is the formal way of saying the slider "
        "does not rotate. In a slider-crank, I<sub>13</sub> is at infinity on the perpendicular "
        "through the slider; that single fact turns the four-bar formula into the slider-crank "
        "one.", BODY))

    story.append(P("Kennedy's theorem", H3))
    story.append(P(
        "If three bodies move relative to one another, their three instantaneous centres lie on "
        "a straight line. Proof: let I<sub>12</sub> and I<sub>23</sub> be two of them. The "
        "common point of bodies 1 and 2 can only move perpendicular to the line joining it to "
        "I<sub>12</sub>; the same point, as part of body 3, can only move perpendicular to the "
        "line joining it to I<sub>23</sub>. Both statements describe the velocity of one point, "
        "so the two perpendiculars must be the same line — the centres and the point are "
        "collinear. Applying the theorem to (1, 2, 3) fixes I<sub>13</sub>; applying it to "
        "(1, 2, 4) fixes I<sub>24</sub>.", BODY))
    story.append(Figure(lambda c, w, h: figures.draw_four_bar(c, w, h, True), height=50 * mm,
                        caption="Fig. 3  The four-bar of Example 3. I<sub>24</sub> is where the "
                                "coupler AB, produced, meets the frame line O<sub>2</sub>O<sub>4"
                                "</sub>; I<sub>13</sub> is where O<sub>2</sub>A and "
                                "O<sub>4</sub>B, produced, meet — here far above the frame. "
                                "Both come from Kennedy's theorem, with no velocity drawing."))

    story.append(P("Velocity from a centre, and the velocity ratio", H3))
    story.append(P(
        "A point P on body i has velocity \u03c9<sub>i</sub> \u00d7 (distance from I<sub>ij</sub> "
        "to P), perpendicular to that distance. Written for the common point I<sub>ij</sub>, the "
        "same velocity belongs to both bodies, so", BODY))
    story.append(eq("\u03c9<sub>i</sub> \u00b7 (I<sub>ij</sub>P)<sub>i</sub> = "
                    "\u03c9<sub>j</sub> \u00b7 (I<sub>ij</sub>P)<sub>j</sub>"))
    story.append(P(
        "For a four-bar with I<sub>24</sub> found, the rocker's speed follows at once:", BODY))
    story.append(eq("\u03c9<sub>4</sub> / \u03c9<sub>2</sub> = "
                    "(I<sub>24</sub>O<sub>2</sub>) / (I<sub>24</sub>O<sub>4</sub>)"))
    story.append(P(
        "Both distances are measured on the same drawing, so the ratio is read off with a rule "
        "and carries the drawing's precision. That is the method's strength and its weakness: one "
        "line of arithmetic, but every millimetre of a long extrapolation is an error. When "
        "I<sub>24</sub> falls far outside the frame, scale the drawing up or use the polygon.", BODY))

    story.append(table([
        ["Situation", "IC method", "Velocity polygon"],
        ["Velocity ratio of two links", "One ratio of measured distances", "Two perpendiculars "
         "and a scale"],
        ["Velocity of one point", "One distance and an \u03c9", "A closed polygon"],
        ["Six-link chain", "Fifteen centres; slow but possible", "The general tool; one image "
         "per link"],
        ["Accuracy", "Depends on the furthest extrapolation", "Depends on the smallest angle "
         "between the two directions"],
        ["Best for", "Ratios, quick checks, toggle positions", "Any mechanism, and everything "
         "with acceleration"],
    ], [42 * mm, None, None]))
    story.append(Spacer(1, 3 * mm))

    story.append(box("What a written answer must contain", [
        P("The centre you are locating, the theorem you used to locate it, the two distances "
          "with their lengths written on the drawing, and the ratio with its direction of "
          "rotation. A bare number without the construction is not an IC answer.", SMALL),
    ]))


    return story

def acceleration():
    story = [P("11. Acceleration: the polygon and its images", H2)]
    story.append(P(
        "Acceleration is where Q1 becomes a drawing with consequences. The relative "
        "acceleration of two points on a link has two parts, and only one of them was in the "
        "velocity chapter.", BODY))
    story.append(eq("a<sub>B</sub> = a<sub>A</sub> + a<sub>BA</sub>,&nbsp;&nbsp;&nbsp; "
                    "a<sub>BA</sub> = a<sup>r</sup><sub>BA</sub> + "
                    "a<sup>t</sup><sub>BA</sub>"))
    story.append(bullets([
        "<b>Radial</b> (normal, centripetal): magnitude v<sub>BA</sub>\u00b2/AB = "
        "\u03c9\u00b2\u00b7AB, directed <i>from B towards A</i> along the link. It is known "
        "completely once the velocity polygon is finished — which is why velocity comes first.",
        "<b>Tangential</b>: magnitude \u03b1\u00b7AB, perpendicular to the link. Its direction "
        "is known (perpendicular) but its magnitude is not: it is one of the unknowns the polygon "
        "solves.",
    ]))
    story.append(P(
        "So the construction is the same two-direction rule as for velocity, with the radial part "
        "already drawn as a known length. The order is fixed:", BODY))
    story.append(numbered([
        "Finish the velocity polygon. Without v<sub>BA</sub> there is no radial component and no "
        "acceleration polygon.",
        "Choose the acceleration scale so the largest vector is 60–100 mm.",
        "Start at the pole o<sub>1</sub>: the acceleration of a point on a fixed pivot is the "
        "centripetal one only, directed to the pivot.",
        "From the image of A, lay off the radial part of a<sub>BA</sub> parallel to BA, towards "
        "A; its length is v<sub>BA</sub>\u00b2/AB.",
        "From that point draw the tangential direction, perpendicular to AB.",
        "Impose the second condition (a slider's acceleration is along its guide; a point on a "
        "fixed pivot has only a radial part) and intersect.",
        "Scale, convert, and get each link's angular acceleration from "
        "\u03b1 = a<sup>t</sup>/link length.",
    ]))
    story.append(Figure(figures.draw_acceleration_polygon, height=74 * mm,
                        caption="Fig. 4  Acceleration polygon for the mechanism of Fig. 1 at "
                                "\u03b8 = 60\u00b0, drawn to scale. o<sub>1</sub>b<sub>1</sub> = "
                                "\u03c9\u00b2r = 5.0 m/s\u00b2, b<sub>1</sub>x = v\u00b2(BC)/BC "
                                "= 0.33 m/s\u00b2, and o<sub>1</sub>c<sub>1</sub> = 1.88 "
                                "m/s\u00b2 towards O."))

    story.append(P("The acceleration image", H3))
    story.append(P(
        "The images of the points of a link form a triangle similar to the link itself — not "
        "rotated this time, but with each side equal to the corresponding relative acceleration. "
        "The radial parts are along the links and the tangential parts are perpendicular to them, "
        "so the image of the link is the link scaled by \u03c9\u00b2 and \u03b1 together. For a "
        "coupler point, construct the similar triangle on the two end images; do not try to "
        "intersect directions for it.", BODY))

    story.append(P("Angular acceleration, and the sign that decides the sense", H3))
    story.append(P(
        "\u03b1 = a<sup>t</sup>/L. Its sense is the sense in which the tangential arrow turns the "
        "link: if the arrow at B points so as to increase \u03b8, \u03b1 is positive. Write the "
        "sense next to the value; a bare 22.7 rad/s\u00b2 is worth two marks less than "
        "\u201c22.7 rad/s\u00b2 clockwise\u201d.", BODY))
    story.append(P(
        "Two consequences worth stating in an answer, because they are asked as theory:", BODY))
    story.append(bullets([
        "<b>At a dead centre</b> the piston velocity is zero but its acceleration is a maximum, "
        "\u03c9\u00b2r(1 + 1/n). Nothing about the velocity polygon predicts this; the "
        "acceleration expression does.",
        "<b>A link with zero angular velocity can still have angular acceleration.</b> In a "
        "parallelogram linkage the coupler never rotates, yet its angular acceleration is "
        "non-zero at every instant, because its two ends have different accelerations. This is a "
        "favourite short question.",
    ]))

    story.append(box("What a written answer must contain", [
        P("The velocity polygon first (with its scale), then the acceleration scale, then the "
          "radial lengths written as calculations — v<sub>BA</sub>\u00b2/AB = … — and finally "
          "the tangential intersection. Marks are lost at the step where a candidate draws the "
          "radial part from the wrong end of the link.", SMALL),
    ]))


    return story

def coriolis():
    story = [P("12. The Coriolis component", H2)]
    story.append(P(
        "Every term so far assumed the link was rigid and its two points fixed to it. A sliding "
        "pair breaks that: the point moves <i>along</i> a line that is itself rotating. The "
        "acceleration then carries an extra term, 2\u03c9v, and in a quick-return mechanism it is "
        "often the largest term in the polygon.", BODY))
    story.append(P(
        "Derivation, shortest form. Let a point P have polar coordinates (r, \u03b8) about O. "
        "Its position vector is r e<sub>r</sub>, and differentiating twice with the unit vectors "
        "turning at \u03c9 = \u03b8\u0307 gives", BODY))
    story.append(eq("a = (r\u0308 \u2212 r\u03c9\u00b2) e<sub>r</sub> + "
                    "(r\u03b1 + 2\u1e59\u03c9) e<sub>\u03b8</sub>"))
    story.append(P(
        "The first bracket holds the radial acceleration; the second holds the tangential one, "
        "and its second term is the Coriolis component. Write \u1e59 = v, the sliding velocity:", BODY))
    story.append(eq("a<sub>c</sub> = 2\u03c9v,&nbsp;&nbsp;&nbsp; "
                    "a<sub>c</sub> = 2 \u03c9 \u00d7 v in vector form"))
    story.append(P(
        "Each term is the relative velocity v added twice: once because the direction of v turns "
        "(that gives \u03c9v), and once because the length of the radius grows while it turns "
        "(that gives the second \u03c9v). A useful way to remember the factor of two.", BODY))

    story.append(P("Direction, which is where the marks are", H3))
    story.append(P(
        "Rotate the sliding velocity through 90\u00b0 in the sense of the frame's rotation "
        "\u03c9. In the vector form, a<sub>c</sub> = 2\u03c9 \u00d7 v: with \u03c9 out of the "
        "page, the cross product turns v anticlockwise by 90\u00b0. If \u03c9 is clockwise, turn "
        "v clockwise. The result is always perpendicular to the slot, in the plane of motion.", BODY))
    story.append(Figure(figures.draw_coriolis, height=54 * mm,
                        caption="Fig. 5  A pin sliding in a slot that pivots at C. The sliding "
                                "velocity v<sub>s</sub> is along the slot; the Coriolis component "
                                "2\u03c9v<sub>s</sub> is perpendicular to it, in the sense of "
                                "\u03c9."))

    story.append(P("When it appears, and when it does not", H3))
    story.append(bullets([
        "It appears when a point slides along a path that rotates — a pin in a slotted lever, a "
        "piston in an oscillating cylinder, a block on a rotating link, a rack on a rotating "
        "pinion.",
        "It is zero when \u03c9 = 0 (the slot is not turning), when v = 0 (no sliding at this "
        "instant, which happens at the extreme positions of a slotted lever), or when the "
        "sliding is parallel to the axis of rotation (out of plane).",
        "It is <i>not</i> present in an ordinary slider-crank, where the guide is fixed: the "
        "block slides along a line that does not rotate. Candidates who add it there lose the "
        "question.",
    ]))
    story.append(P(
        "The acceleration of the pin in the slot is written as", BODY))
    story.append(eq("a<sub>pin</sub> = a<sub>slot point</sub> + a<sub>rel</sub> + "
                    "a<sub>c</sub>,&nbsp;&nbsp;&nbsp; a<sub>rel</sub> = v\u0307 along the slot"))
    story.append(P(
        "where the slot point is the point of the lever that coincides with the pin at this "
        "instant: it has a normal part \u03c9\u00b2\u00b7CP towards the pivot C and a tangential "
        "part \u03b1\u00b7CP perpendicular to CP. The polygon then closes as usual — three "
        "vectors, two known directions.", BODY))

    story.append(box("What a written answer must contain", [
        P("The magnitude 2\u03c9v, the two values substituted, and the direction stated as a "
          "sentence (\u201cperpendicular to the slot, pointing towards the crank centre\u201d). A "
          "magnitude with no direction is half an answer.", SMALL),
    ]))


    return story

def analytical():
    story = [P("13. Analytical methods", H2)]
    story.append(P(
        "Graphical work gives understanding and a check; the closed form gives the maximum, the "
        "trend and the exact value. The syllabus asks for both, and the examiner rewards the "
        "candidate who uses one to check the other.", BODY))

    story.append(P("Slider-crank: displacement", H3))
    story.append(P(
        "Let the crank radius be r, the connecting rod l, the crank angle \u03b8 measured from "
        "the dead centre at which the crank and the rod are in line away from O, and \u03c6 the "
        "obliquity. The piston position measured from the crank centre "
        "is", BODY))
    story.append(eq("x = r cos\u03b8 + l cos\u03c6,&nbsp;&nbsp;&nbsp; "
                    "sin\u03c6 = (r/l) sin\u03b8 = sin\u03b8 / n"))
    story.append(P(
        "with n = l/r. Expanding cos\u03c6 = \u221a(1 \u2212 sin\u00b2\u03b8/n\u00b2) by the "
        "binomial theorem gives the displacement in the form used for design:", BODY))
    story.append(eq("x = r[(1 + 1/n) \u2212 cos\u03b8 \u2212 cos2\u03b8/(4n)]"))

    story.append(P("Velocity", H3))
    story.append(P("Differentiating the exact position, with \u03c9 = d\u03b8/dt,", BODY))
    story.append(eq("v = \u2212\u03c9r \u00b7 sin(\u03b8 + \u03c6) / cos\u03c6"))
    story.append(P("and expanding to the same order, the two-term series:", BODY))
    story.append(eq("v = \u2212\u03c9r (sin\u03b8 + sin2\u03b8 / 2n)"))
    story.append(P(
        "The minus sign says the piston moves towards the crank centre as \u03b8 grows through "
        "the first quadrant; the magnitude is what a question asks for. The second term is the "
        "obliquity term: set n \u2192 \u221e and the motion becomes simple harmonic, "
        "v = \u2212\u03c9r sin\u03b8. The connecting rod's angular velocity follows from the "
        "same triangle:", BODY))
    story.append(eq("\u03c9<sub>rod</sub> = \u03c9r cos\u03b8 / (l cos\u03c6)"))

    story.append(P("Acceleration", H3))
    story.append(P("Differentiating again, exactly:", BODY))
    story.append(eq("a = \u2212\u03c9\u00b2r [cos\u03b8 \u2212 sin\u03b8\u00b7tan\u03c6 + "
                    "(r/l)\u00b7cos\u00b2\u03b8/cos\u00b3\u03c6]"))
    story.append(P("and to the same order, the form every textbook quotes:", BODY))
    story.append(eq("a = \u2212\u03c9\u00b2r (cos\u03b8 + cos2\u03b8 / n)"))
    story.append(P(
        "The first term is the primary acceleration, proportional to \u03c9\u00b2r cos\u03b8; the "
        "second is the secondary acceleration, of order 1/n and at twice the frequency. That is "
        "the term that shakes an engine at the second harmonic, and the reason a four-cylinder "
        "engine can be balanced for primary forces but not for secondary ones with a simple "
        "crankshaft.", BODY))
    story.append(P("At the dead centres \u03b8 = 0 and 180\u00b0, cos2\u03b8 = 1, so", BODY))
    story.append(eq("|a|<sub>DC</sub> = \u03c9\u00b2r (1 + 1/n)"))
    story.append(P(
        "The rod's angular acceleration, needed for the tangential part of the polygon, is", BODY))
    story.append(eq("\u03b1<sub>rod</sub> = \u2212\u03c9\u00b2 (r/l) sin\u03b8 / cos\u00b2\u03c6"))
    story.append(P(
        "These four results — position, velocity, acceleration and the rod's angular "
        "acceleration — are the whole analytical content of the in-line slider-crank. Every "
        "number in Part III comes from them, and every one has been checked against a numerical "
        "derivative before it was printed.", BODY))

    story.append(P("Where the piston velocity is maximum", H3))
    story.append(P(
        "Set the derivative of the series velocity to zero:", BODY))
    story.append(eq("cos\u03b8 + cos2\u03b8/n = 0 &nbsp;\u2192&nbsp; "
                    "2cos\u00b2\u03b8 + n cos\u03b8 \u2212 1 = 0 &nbsp;\u2192&nbsp; "
                    "cos\u03b8 = [\u221an + \u221a(n\u00b2 + 8)] / 4"))
    story.append(P(
        "For n = 4 that gives cos\u03b8 = 0.2247, \u03b8 = 77.0\u00b0 — not 90\u00b0, which is "
        "what an SHM intuition suggests, and not 45\u00b0 either. The maximum value is", BODY))
    story.append(eq("v<sub>max</sub> = \u03c9r \u00b7 \u221a(1 + 1/n\u00b2)&nbsp; approximately, "
                    "exactly at the angle above"))
    story.append(P(
        "For n = 4 this is 1.03\u03c9r; the exact calculation in Example 6 gives 1.0309\u03c9r. "
        "Stating both the angle and the reason (the obliquity term pushes the maximum towards the "
        "dead centre) is what turns a formula into an answer.", BODY))

    story.append(P("Four-bar: the loop equation", H3))
    story.append(P(
        "Write each link as a complex number and close the loop:", BODY))
    story.append(eq("r<sub>2</sub>e<sup>i\u03b8\u2082</sup> + r<sub>3</sub>e<sup>i\u03b8\u2083"
                    "</sup> = r<sub>1</sub> + r<sub>4</sub>e<sup>i\u03b8\u2084</sup>"))
    story.append(P(
        "Differentiate once, divide by i, and the two real equations are linear in the two "
        "unknown angular velocities:", BODY))
    story.append(eq("\u03c9<sub>2</sub>r<sub>2</sub>cos\u03b8<sub>2</sub> + "
                    "\u03c9<sub>3</sub>r<sub>3</sub>cos\u03b8<sub>3</sub> = "
                    "\u03c9<sub>4</sub>r<sub>4</sub>cos\u03b8<sub>4</sub>"))
    story.append(eq("\u03c9<sub>2</sub>r<sub>2</sub>sin\u03b8<sub>2</sub> + "
                    "\u03c9<sub>3</sub>r<sub>3</sub>sin\u03b8<sub>3</sub> = "
                    "\u03c9<sub>4</sub>r<sub>4</sub>sin\u03b8<sub>4</sub>"))
    story.append(P(
        "Differentiate once more and every length contributes its normal term "
        "\u03c9\u00b2r towards its own pivot. The coefficient matrix is the same as for velocity, "
        "which is why the same elimination works and why the accelerations cost one extra "
        "substitution:", BODY))
    story.append(eq("\u03b1<sub>3</sub>r<sub>3</sub>cos\u03b8<sub>3</sub> \u2212 "
                    "\u03b1<sub>4</sub>r<sub>4</sub>cos\u03b8<sub>4</sub> = "
                    "\u03c9\u2082\u00b2r<sub>2</sub>sin\u03b8<sub>2</sub> + "
                    "\u03c9\u2083\u00b2r<sub>3</sub>sin\u03b8<sub>3</sub> \u2212 "
                    "\u03c9\u2084\u00b2r<sub>4</sub>sin\u03b8<sub>4</sub>"))
    story.append(eq("\u03b1<sub>3</sub>r<sub>3</sub>sin\u03b8<sub>3</sub> \u2212 "
                    "\u03b1<sub>4</sub>r<sub>4</sub>sin\u03b8<sub>4</sub> = "
                    "\u2212\u03c9\u2082\u00b2r<sub>2</sub>cos\u03b8<sub>2</sub> \u2212 "
                    "\u03c9\u2083\u00b2r<sub>3</sub>cos\u03b8<sub>3</sub> + "
                    "\u03c9\u2084\u00b2r<sub>4</sub>cos\u03b8<sub>4</sub>"))
    story.append(P(
        "If a question asks only for the ratio \u03c9<sub>4</sub>/\u03c9<sub>2</sub>, the "
        "instantaneous-centre answer is one division; if it asks for the numbers at a particular "
        "position, this elimination is exact and needs no drawing. Both are shown side by side in "
        "Example 3.", BODY))

    story.append(P("Offset slider-crank", H3))
    story.append(P(
        "With the line of stroke offset by e from the crank centre, the geometry becomes", BODY))
    story.append(eq("x = r cos\u03b8 + \u221a(l\u00b2 \u2212 (e \u2212 r sin\u03b8)\u00b2)"))
    story.append(P(
        "and the obliquity is sin\u03c6 = (e \u2212 r sin\u03b8)/l. The velocity keeps the same "
        "structure with the modified \u03c6; the two strokes are no longer equal, and the "
        "acceleration at the two dead centres is no longer symmetric. That asymmetry is the reason "
        "an offset crank is used to reduce the side thrust on a piston.", BODY))

    story.append(table([
        ["Method", "Gives", "Effort", "Error grows with"],
        ["Velocity polygon", "Every velocity in one drawing", "One good drawing", "The smallest "
         "angle between two directions"],
        ["Instantaneous centres", "Ratios and one or two velocities", "Locating centres, one "
         "division", "The longest extrapolation to a centre"],
        ["Analytical", "Exact values, maxima, trends", "Two differentiations and the loop "
         "equations", "Algebra slip, not drawing"],
    ], [36 * mm, 46 * mm, 42 * mm, None]))
    story.append(PageBreak())
    return story
