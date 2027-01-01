"""Exact kinematics for the mechanisms used in this chapter.

Every number printed in the document comes from here, and every closed form is checked
against a finite-difference derivative before the note is built: a worked example that does
not agree with its own formula is worse than no example.
"""

import math


# ------------------------------------------------------------------ slider-crank

def slider_crank_position(theta, r, l):
    """Piston displacement from the crank centre and the rod's obliquity, both exact."""
    phi = math.asin((r / l) * math.sin(theta))
    return r * math.cos(theta) + l * math.cos(phi), phi


def slider_crank_velocity(theta, r, l, omega):
    """Piston velocity (mm/s, positive away from O) and rod angular velocity (rad/s)."""
    _, phi = slider_crank_position(theta, r, l)
    v = -omega * r * math.sin(theta + phi) / math.cos(phi)
    omega_rod = omega * r * math.cos(theta) / (l * math.cos(phi))
    return v, omega_rod


def slider_crank_acceleration(theta, r, l, omega):
    """Piston acceleration (mm/s^2) and rod angular acceleration (rad/s^2)."""
    _, phi = slider_crank_position(theta, r, l)
    a = -omega ** 2 * r * (math.cos(theta) - math.sin(theta) * math.tan(phi)
                           + (r / l) * math.cos(theta) ** 2 / math.cos(phi) ** 3)
    alpha_rod = -omega ** 2 * (r / l) * math.sin(theta) / math.cos(phi) ** 2
    return a, alpha_rod


def slider_crank_approx(theta, r, l, omega):
    """The two-term series every textbook quotes (valid to order r/l)."""
    n = l / r
    v = -omega * r * (math.sin(theta) + math.sin(2 * theta) / (2 * n))
    a = -omega ** 2 * r * (math.cos(theta) + math.cos(2 * theta) / n)
    return v, a


# ------------------------------------------------------------------ four-bar

def circle_intersection(p1, r1, p2, r2):
    """The upper intersection of two circles: where the coupler meets the rocker."""
    (x1, y1), (x2, y2) = p1, p2
    d = math.hypot(x2 - x1, y2 - y1)
    if d > r1 + r2 or d < abs(r1 - r2) or d == 0:
        raise ValueError("the links cannot be assembled at this angle")
    a = (r1 ** 2 - r2 ** 2 + d ** 2) / (2 * d)
    h = math.sqrt(max(0.0, r1 ** 2 - a ** 2))
    xm = x1 + a * (x2 - x1) / d
    ym = y1 + a * (y2 - y1) / d
    first = (xm - (y2 - y1) * h / d, ym + (x2 - x1) * h / d)
    second = (xm + (y2 - y1) * h / d, ym - (x2 - x1) * h / d)
    return first if first[1] >= second[1] else second


class FourBar:
    """Planar four-bar O2-A-B-O4, crank O2A driven at a constant omega2.

    The closed vector loop is  r2 e^{i th2} + r3 e^{i th3} = r1 + r4 e^{i th4}.  Dividing the
    differentiated loop by i turns it into two real equations whose 2 x 2 matrix is the same
    for velocity and for acceleration; only the right-hand side changes.
    """

    def __init__(self, o2, o4, crank, coupler, rocker, theta2):
        self.o2 = o2
        self.o4 = o4
        self.crank = crank
        self.coupler = coupler
        self.rocker = rocker
        self.theta2 = theta2

    def points(self, theta2=None):
        theta = self.theta2 if theta2 is None else theta2
        a = (self.o2[0] + self.crank * math.cos(theta),
             self.o2[1] + self.crank * math.sin(theta))
        b = circle_intersection(a, self.coupler, self.o4, self.rocker)
        return a, b

    def angles(self):
        a, b = self.points()
        return (math.atan2(b[1] - a[1], b[0] - a[0]),
                math.atan2(b[1] - self.o4[1], b[0] - self.o4[0]))

    def _matrix(self):
        theta3, theta4 = self.angles()
        r3, r4 = self.coupler, self.rocker
        return (r3 * math.cos(theta3), -r4 * math.cos(theta4),
                r3 * math.sin(theta3), -r4 * math.sin(theta4))

    def velocities(self, omega2):
        theta3, theta4 = self.angles()
        m11, m12, m21, m22 = self._matrix()
        rhs1 = -omega2 * self.crank * math.cos(self.theta2)
        rhs2 = -omega2 * self.crank * math.sin(self.theta2)
        det = m11 * m22 - m12 * m21
        if abs(det) < 1e-9:
            raise ValueError("singular linkage")
        omega3 = (rhs1 * m22 - m12 * rhs2) / det
        omega4 = (m11 * rhs2 - rhs1 * m21) / det
        return omega3, omega4

    def accelerations(self, omega2):
        theta2 = self.theta2
        theta3, theta4 = self.angles()
        omega3, omega4 = self.velocities(omega2)
        r2, r3, r4 = self.crank, self.coupler, self.rocker
        m11, m12, m21, m22 = self._matrix()
        s2, c2 = math.sin(theta2), math.cos(theta2)
        s3, c3 = math.sin(theta3), math.cos(theta3)
        s4, c4 = math.sin(theta4), math.cos(theta4)
        rhs1 = (omega2 ** 2 * r2 * s2 + omega3 ** 2 * r3 * s3 - omega4 ** 2 * r4 * s4)
        rhs2 = (-omega2 ** 2 * r2 * c2 - omega3 ** 2 * r3 * c3 + omega4 ** 2 * r4 * c4)
        det = m11 * m22 - m12 * m21
        if abs(det) < 1e-9:
            raise ValueError("singular linkage")
        alpha3 = (rhs1 * m22 - m12 * rhs2) / det
        alpha4 = (m11 * rhs2 - rhs1 * m21) / det
        return alpha3, alpha4


# ------------------------------------------------------------------ verification

def check_slider_crank():
    r, l, omega = 50.0, 200.0, 10.0
    theta = math.radians(60)
    h = 1e-6
    x, _ = slider_crank_position(theta, r, l)
    x1, _ = slider_crank_position(theta + h, r, l)
    x0, _ = slider_crank_position(theta - h, r, l)
    numeric_v = omega * (x1 - x0) / (2 * h)
    numeric_a = omega ** 2 * (x1 - 2 * x + x0) / h ** 2
    v, _ = slider_crank_velocity(theta, r, l, omega)
    a, _ = slider_crank_acceleration(theta, r, l, omega)
    v_series, a_series = slider_crank_approx(theta, r, l, omega)
    assert abs(v - numeric_v) / abs(numeric_v) < 1e-6, (v, numeric_v)
    assert abs(a - numeric_a) / abs(numeric_a) < 5e-4, (a, numeric_a)
    assert abs(v_series - numeric_v) / abs(numeric_v) < 2e-2, (v_series, numeric_v)
    assert abs(a_series - numeric_a) / abs(numeric_a) < 2e-2, (a_series, numeric_a)
    return v, numeric_v, a, numeric_a, v_series, a_series


def check_four_bar():
    fb = FourBar((0, 0), (90, 0), 30, 90, 60, math.radians(60))
    omega2 = 10.0
    w3, w4 = fb.velocities(omega2)
    a3, a4 = fb.accelerations(omega2)
    h = 1e-6

    def angles_at(t):
        return FourBar(fb.o2, fb.o4, fb.crank, fb.coupler, fb.rocker, t).angles()

    th3p, th4p = angles_at(fb.theta2 + h)
    th3m, th4m = angles_at(fb.theta2 - h)
    assert abs(w3 - omega2 * (th3p - th3m) / (2 * h)) < 1e-4
    assert abs(w4 - omega2 * (th4p - th4m) / (2 * h)) < 1e-4

    def omegas_at(t):
        return FourBar(fb.o2, fb.o4, fb.crank, fb.coupler, fb.rocker, t).velocities(omega2)

    w3p, w4p = omegas_at(fb.theta2 + 1e-4)
    w3m, w4m = omegas_at(fb.theta2 - 1e-4)
    assert abs(a3 - omega2 * (w3p - w3m) / 2e-4) < 1e-2, (a3, omega2 * (w3p - w3m) / 2e-4)
    assert abs(a4 - omega2 * (w4p - w4m) / 2e-4) < 1e-2, (a4, omega2 * (w4p - w4m) / 2e-4)
    return fb, (w3, w4, a3, a4)


if __name__ == "__main__":
    v, nv, a, na, vs, as_ = check_slider_crank()
    print(f"slider-crank  v {v:9.2f} (numeric {nv:9.2f})  a {a:10.2f} (numeric {na:10.2f})")
    print(f"              series v {vs:9.2f}  series a {as_:10.2f}")
    fb, (w3, w4, a3, a4) = check_four_bar()
    print(f"four-bar      w3 {w3:7.3f}  w4 {w4:7.3f}  alpha3 {a3:8.3f}  alpha4 {a4:8.3f}")
    print("              A", [round(x, 3) for x in fb.points()[0]],
          "B", [round(x, 3) for x in fb.points()[1]])
    print("all closed forms agree with their finite differences")
