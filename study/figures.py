"""Monochrome line drawings for the velocity and acceleration chapter.

Every figure is drawn from the same numbers as the worked examples (see mech.py), to scale,
in a viewport with equal units on both axes: perpendiculars look perpendicular and the
velocity polygons close, which is the whole point of a polygon.
"""

import math

from reportlab.lib import colors

import mech

INK = colors.HexColor("#000000")
DASH = colors.HexColor("#5f5f5f")
FAINT = colors.HexColor("#a8a8a8")


class Pen:
    """A drawing surface with a model viewport (model units, y up, equal scale on both axes)."""

    def __init__(self, canvas, width, height, vx0, vy0, vx1, vy1, pad=8):
        self.c = canvas
        self.pad = pad
        self.vw = max(1e-6, vx1 - vx0)
        self.vh = max(1e-6, vy1 - vy0)
        self.s = min((width - 2 * pad) / self.vw, (height - 2 * pad) / self.vh)
        self.ox = pad + ((width - 2 * pad) - self.vw * self.s) / 2 - vx0 * self.s
        self.oy = pad + ((height - 2 * pad) - self.vh * self.s) / 2 - vy0 * self.s

    def xy(self, x, y):
        return (self.ox + x * self.s, self.oy + y * self.s)

    def line(self, p, q, width=1.1, color=INK, dash=None):
        self.c.saveState()
        self.c.setStrokeColor(color)
        self.c.setLineWidth(width)
        if dash:
            self.c.setDash(dash, 2)
        a, b = self.xy(*p), self.xy(*q)
        self.c.line(a[0], a[1], b[0], b[1])
        self.c.restoreState()

    def circle(self, centre, r, width=0.8, color=DASH, dash=(2.4, 2.2)):
        self.c.saveState()
        self.c.setStrokeColor(color)
        self.c.setLineWidth(width)
        if dash:
            self.c.setDash(list(dash), 0)
        cx, cy = self.xy(*centre)
        rr = r * self.s
        self.c.ellipse(cx - rr, cy - rr, cx + rr, cy + rr, stroke=1, fill=0)
        self.c.restoreState()

    def dot(self, p, size=1.9):
        self.c.saveState()
        self.c.setFillColor(INK)
        cx, cy = self.xy(*p)
        self.c.circle(cx, cy, size, stroke=0, fill=1)
        self.c.restoreState()

    def open_dot(self, p, size=2.5):
        self.c.saveState()
        self.c.setStrokeColor(INK)
        self.c.setFillColor(colors.white)
        self.c.setLineWidth(0.9)
        cx, cy = self.xy(*p)
        self.c.circle(cx, cy, size, stroke=1, fill=1)
        self.c.restoreState()

    def label(self, x, y, text, size=6.8, bold=True, anchor="c", color=INK):
        self.c.saveState()
        self.c.setFillColor(color)
        self.c.setFont("Head-Bold" if bold else "Head", size)
        px, py = self.xy(x, y)
        if anchor == "c":
            self.c.drawCentredString(px, py, text)
        elif anchor == "l":
            self.c.drawString(px, py, text)
        else:
            self.c.drawRightString(px, py, text)
        self.c.restoreState()

    def arrow(self, p, q, width=1.0, color=INK, head=0.055):
        a, b = self.xy(*p), self.xy(*q)
        self.c.saveState()
        self.c.setStrokeColor(color)
        self.c.setLineWidth(width)
        self.c.line(a[0], a[1], b[0], b[1])
        angle = math.atan2(b[1] - a[1], b[0] - a[0])
        head_px = max(4.0, head * self.s * 20)
        for turn in (math.radians(22), -math.radians(22)):
            self.c.line(b[0], b[1],
                        b[0] - head_px * math.cos(angle + turn),
                        b[1] - head_px * math.sin(angle + turn))
        self.c.restoreState()

    def block(self, centre, half_w, half_h):
        cx, cy = centre
        self.line((cx - half_w, cy - half_h), (cx + half_w, cy - half_h), width=1.0)
        self.line((cx + half_w, cy - half_h), (cx + half_w, cy + half_h), width=1.0)
        self.line((cx + half_w, cy + half_h), (cx - half_w, cy + half_h), width=1.0)
        self.line((cx - half_w, cy + half_h), (cx - half_w, cy - half_h), width=1.0)

    def angle(self, centre, r, a1, a2, width=0.7, color=DASH):
        if abs(a2 - a1) < 1e-6:
            return
        self.c.saveState()
        self.c.setStrokeColor(color)
        self.c.setLineWidth(width)
        cx, cy = self.xy(*centre)
        rr = r * self.s
        self.c.arc(cx - rr, cy - rr, cx + rr, cy + rr, a1, a2 - a1)
        self.c.restoreState()


# ------------------------------------------------------------------ the example's numbers

R, L, OMEGA = 50.0, 200.0, 10.0
THETA = math.radians(60)
N = L / R


def slider_crank_points():
    _, phi = mech.slider_crank_position(THETA, R, L)
    b = (R * math.cos(THETA), R * math.sin(THETA))
    c = (b[0] + L * math.cos(phi), 0.0)
    return (0.0, 0.0), b, c, phi


def velocity_values():
    v, w_rod = mech.slider_crank_velocity(THETA, R, L, OMEGA)
    return v, w_rod


# ------------------------------------------------------------------ figures

def draw_slider_crank(canvas, width, height):
    o, b, c, phi = slider_crank_points()
    pen = Pen(canvas, width, height, -70, -55, 275, 95)
    pen.line((-64, 0), (268, 0), width=0.7, color=DASH, dash=[5, 2, 1, 2])
    pen.circle(o, R)
    pen.line(o, b, width=1.7)
    pen.line(b, c, width=1.7)
    pen.block(c, 12, 12)
    pen.open_dot(o)
    pen.dot(b)
    foot = (b[0], 0)
    pen.dot(foot, 1.2)
    pen.line(foot, b, width=0.6, color=FAINT, dash=[2, 2])
    pen.angle(o, 24, 0, 60)
    pen.label(o[0] + 33, o[1] + 11, "\u03b8", size=7.6)
    pen.label((o[0] + b[0]) / 2 - 13, (o[1] + b[1]) / 2 + 3, "r", size=7.6)
    pen.label((b[0] + c[0]) / 2 + 2, (b[1] + c[1]) / 2 + 9, "l", size=7.6)
    pen.label(o[0] - 13, o[1] - 15, "O", size=7.2)
    pen.label(b[0] - 3, b[1] + 11, "B", size=7.2)
    pen.label(c[0] + 1, c[1] + 22, "C", size=7.2)
    pen.label(foot[0] + 5, -14, "x", size=6.4, anchor="l")
    pen.label(c[0] - 42, 9, "\u03c6", size=7.4)


def draw_velocity_polygon(canvas, width, height):
    v, _ = velocity_values()
    pen = Pen(canvas, width, height, -540, -55, 55, 300)
    o = (0.0, 0.0)
    b = (-OMEGA * R * math.sin(THETA), OMEGA * R * math.cos(THETA))
    c = (v, 0.0)
    pen.line((-525, 0), (40, 0), width=0.5, color=FAINT)
    pen.line(o, b, width=1.0, color=FAINT, dash=[3, 2])
    pen.arrow(o, b, width=1.6)
    pen.arrow(b, c, width=1.6)
    pen.arrow(o, c, width=1.6)
    pen.open_dot(o)
    pen.dot(b)
    pen.dot(c)
    pen.label(o[0] + 14, o[1] + 10, "o", size=7.2)
    pen.label(b[0] + 15, b[1] + 6, "b", size=7.2)
    pen.label(c[0] - 15, c[1] - 17, "c", size=7.2)
    pen.label((o[0] + b[0]) / 2 - 34, (o[1] + b[1]) / 2 - 12, "vB", size=6.8)
    pen.label((b[0] + c[0]) / 2 + 16, (b[1] + c[1]) / 2 + 20, "vCB", size=6.8)
    pen.label((o[0] + c[0]) / 2, o[1] - 17, "vC", size=6.8)


def draw_acceleration_polygon(canvas, width, height):
    v, w_rod = velocity_values()
    a, _ = mech.slider_crank_acceleration(THETA, R, L, OMEGA)
    _, b, c, _ = slider_crank_points()
    ab = (-OMEGA ** 2 * R * math.cos(THETA), -OMEGA ** 2 * R * math.sin(THETA))
    ux, uy = (b[0] - c[0]) / L, (b[1] - c[1]) / L
    radial = w_rod ** 2 * L
    mid = (ab[0] + radial * ux, ab[1] + radial * uy)
    end = (a, 0.0)
    pen = Pen(canvas, width, height, -3050, -5650, 200, 300, pad=12)
    pen.arrow((0, 0), ab, width=1.4)
    pen.arrow(ab, mid, width=1.4)
    pen.arrow(mid, end, width=1.4)
    pen.arrow((0, 0), end, width=1.4)
    pen.open_dot((0, 0))
    pen.dot(ab)
    pen.dot(mid, 1.3)
    pen.dot(end)
    pen.label(80, 40, "o\u2081", size=6.9, anchor="l")
    pen.label(end[0] - 50, 40, "c\u2081", size=6.9, anchor="r")
    # b1 and x nearly coincide: circle the pair and label it once, with a leader
    cx, cy = (ab[0] + mid[0]) / 2, (ab[1] + mid[1]) / 2
    pen.circle((cx, cy), 330, width=0.6, color=FAINT, dash=(1.6, 1.8))
    pen.line((cx + 240, cy - 240), (cx + 620, cy - 500), width=0.5, color=FAINT)
    pen.label(cx + 640, cy - 520, "b\u2081 and x", size=6.6, anchor="l", bold=False)
    pen.label(cx + 640, cy - 800, "(0.33 m/s\u00b2 apart)", size=5.6, anchor="l", bold=False)


def _intersect(p1, d1, p2, d2):
    """Intersection of two lines given as point plus direction."""
    det = d1[0] * (-d2[1]) - d1[1] * (-d2[0])
    if abs(det) < 1e-12:
        return None
    rx, ry = p2[0] - p1[0], p2[1] - p1[1]
    t = (rx * (-d2[1]) - ry * (-d2[0])) / det
    return (p1[0] + t * d1[0], p1[1] + t * d1[1])


def four_bar_points():
    fb = mech.FourBar((0, 0), (90, 0), 30, 90, 60, THETA)
    a, b = fb.points()
    return fb, (0, 0), a, b, (90, 0)


def draw_four_bar(canvas, width, height, with_ic=False):
    fb, o2, a, b, o4 = four_bar_points()
    if with_ic:
        pen = Pen(canvas, width, height, -105, -34, 135, 92)
    else:
        pen = Pen(canvas, width, height, -16, -18, 110, 76)
    pen.line((-13, 0), (107, 0), width=0.9, color=DASH, dash=[6, 2, 1, 2])
    pen.line(o2, o4, width=1.5)
    pen.line(o2, a, width=1.8)
    pen.line(a, b, width=1.8)
    pen.line(b, o4, width=1.8)
    pen.dot(a)
    pen.dot(b)
    pen.open_dot(o2)
    pen.dot(o4)
    pen.label(o2[0] - 7, o2[1] - 11, "O\u2082", size=7.0)
    pen.label(o4[0] + 7, o4[1] - 11, "O\u2084", size=7.0)
    pen.label(a[0] - 9, a[1] + 4, "A", size=7.0)
    pen.label(b[0] + 5, b[1] + 5, "B", size=7.0)
    pen.label(o2[0] + 26, o2[1] + 9, "\u03b8\u2082", size=6.6, bold=False)
    if with_ic:
        # I24: the coupler line AB produced meets the frame line O2O4 (Kennedy, bodies 1-2-4).
        i24 = _intersect(a, (b[0] - a[0], b[1] - a[1]), (0, 0), (1, 0))
        # I13: the two lines of O2A and O4B produced meet, far above the frame.
        i13 = _intersect(o2, (a[0] - o2[0], a[1] - o2[1]), o4, (b[0] - o4[0], b[1] - o4[1]))
        if i24:
            pen.line(a, i24, width=0.7, color=DASH, dash=[3, 2.5])
            pen.open_dot(i24, 2.3)
            pen.label(i24[0] - 3, i24[1] - 9, "I\u2082\u2084", size=6.6, anchor="r")
        if i13:
            # clip the two rays to the drawing area: the meet itself is far off the figure
            def clip(p, q, xmax=112.0, ymax=86.0):
                t = 1.0
                if q[0] > xmax:
                    t = min(t, (xmax - p[0]) / (q[0] - p[0]))
                if q[1] > ymax:
                    t = min(t, (ymax - p[1]) / (q[1] - p[1]))
                return (p[0] + t * (q[0] - p[0]), p[1] + t * (q[1] - p[1]))
            pen.line(a, clip(a, i13), width=0.7, color=DASH, dash=[3, 2.5])
            pen.line(b, clip(b, i13), width=0.7, color=DASH, dash=[3, 2.5])
            pen.label(78, 82, "to I\u2081\u2083", size=6.0, bold=False)


def draw_coriolis(canvas, width, height):
    pen = Pen(canvas, width, height, -170, -125, 300, 340)
    o = (0.0, 0.0)
    c = (0.0, 300.0)
    a = (100 * math.cos(THETA), 100 * math.sin(THETA))
    # the slot, drawn as two parallel lines about the lever axis
    ux, uy = c[0] - a[0], c[1] - a[1]
    length = math.hypot(ux, uy)
    ux, uy = ux / length, uy / length
    px, py = -uy * 7, ux * 7
    pen.line((c[0] + px, c[1] + py), (a[0] + px - ux * 45, a[1] + py - uy * 45), width=0.8)
    pen.line((c[0] - px, c[1] - py), (a[0] - px - ux * 45, a[1] - py - uy * 45), width=0.8)
    pen.circle(o, 100)
    pen.line(o, a, width=1.6)
    pen.dot(a, 2.1)
    pen.open_dot(o)
    pen.dot(c, 1.6)
    pen.label(o[0] + 9, o[1] - 17, "O", size=7.0)
    pen.label(a[0] + 14, a[1] - 12, "A", size=7.0, anchor="l")
    pen.label(c[0] + 10, c[1] + 4, "C", size=7.0, anchor="l")
    pen.arrow(a, (a[0] - 235, a[1] + 98), width=1.0)
    pen.label(a[0] - 243, a[1] + 78, "v\u209b", size=6.6, anchor="r", bold=False)
    pen.angle(c, 40, 248, 268)
    pen.label(c[0] + 58, c[1] - 26, "\u03c9", size=7.4)
    pen.arrow(a, (a[0] + 120, a[1] + 40), width=1.2, color=DASH)
    pen.label(a[0] + 128, a[1] + 34, "2\u03c9v\u209b", size=6.6, anchor="l", bold=False)
