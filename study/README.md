# Q1 study set — velocity and acceleration

Source for the printable document at the repository root,
`Q1_velocity_acceleration.pdf` (18 pages, A4, monochrome).

## Files

| File | What it holds |
| --- | --- |
| `doc_kit.py` | Typographic kit: DejaVu fonts, paragraph styles, `Table`/`box`/`bullets`/`numbered`, `Rule`, and the `Figure` flowable (caption inside its own box). |
| `mech.py` | The mathematics: exact and series slider-crank kinematics, the four-bar position/velocity/acceleration solver, and finite-difference self checks. Every number printed in the document comes from here. |
| `figures.py` | Eight to-scale line drawings built on a model-unit `Pen` (equal scale on both axes), so perpendiculars look perpendicular and polygons close. |
| `content_questions.py` | Cover, contents, and the question bank (44 questions in five sections plus a method-selection table). |
| `content_notes.py` | The syllabus content: fundamentals, relative velocity, instantaneous centres and Kennedy, acceleration and images, Coriolis, analytical methods. |
| `content_examples.py` | Six worked examples, the formula sheet, and the examination strategy. |
| `build_q1.py` | Builds the PDF in two passes so the contents page carries the real folios. |

## Rebuild

```sh
python3 -m venv /home/user/.venv-doc
/home/user/.venv-doc/bin/pip install reportlab pypdfium2
cd study
/home/user/.venv-doc/bin/python mech.py     # self-check, must print "all closed forms agree"
/home/user/.venv-doc/bin/python build_q1.py # writes ../Q1_velocity_acceleration.pdf
```

No LaTeX, no browser engine, no colour: reportlab plus the DejaVu TTF files in
`/usr/share/fonts/truetype/dejavu`. The fonts are required because the standard
PDF fonts carry no Greek.

## Conventions

* A4, 22/20 mm side margins, body DejaVu Serif 9.4/13.4 justified, headings
  DejaVu Sans Bold, captions 7.9 grey centred.
* Black, white and one grey wash only. Nothing in the build sets a hue.
* Points are named by capitals and their velocity images by the matching
  lower-case letter (B, b).
* The slider-crank angle θ is measured from the dead centre at which the crank
  and rod are in line *away* from O, i.e. θ = 0 is the outer dead centre.

## Numbers quoted in the document

Slider-crank, r = 50 mm, l = 200 mm, n = 4, θ = 60°, ω = 10 rad/s:

```
v(piston) = -0.488 m/s      a(piston) = -1.876 m/s^2
w(rod)    =  1.280 rad/s    alpha(rod) = -22.7 rad/s^2
```

Four-bar, O2O4 = 90, O2A = 30, AB = 90, O4B = 60 mm, θ2 = 60°, ω2 = 10 rad/s:

```
A = (15.000, 25.981)   B = (98.571, 59.385)
w3 = -1.429   w4 = 3.571 rad/s     alpha3 = 27.10   alpha4 = 41.53 rad/s^2
I24 = (-50, 0)  ->  |I24 O2| = 50, |I24 O4| = 140   =>  w4/w2 = 0.357
I13 = (120, 207.85) -> |I13 A| = 210                =>  w3 = 0.300/0.210
```

Whitworth quick return, crank 100 mm at 20 rad/s, lever pivot 300 mm from the
crank centre, θ = 60°: sliding velocity 1.369 m/s, lever 6.65 rad/s clockwise,
Coriolis 18.2 m/s².
