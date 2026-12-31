"""Makes every sound of the combined items out of noise and sine waves, and writes sounds.json for them.

    python combine/tools/sounds.py [name ...]

Nothing is sampled. Needs numpy and, for the OGG files, the libsndfile that comes with Audacity (or any other one:
set SNDFILE to its path). The finished files are in res, so nobody has to run this to build the mod.
Mono, because the game only places mono sounds in the world.
"""
import ctypes, json, os, sys, zlib
import numpy as np

RATE = 44100
HERE = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(HERE, "..", "res", "assets", "combine")
rnd = np.random.default_rng()


# ---------------------------------------------------------------- building blocks
def time(sec): return np.arange(int(sec * RATE)) / RATE
def noise(sec): return rnd.standard_normal(int(sec * RATE))
def decay(sec, half, attack=0.002):
    """Quick start, then half as loud every "half" seconds."""
    t = time(sec)
    return np.minimum(1, t / attack) * 0.5 ** (t / half)
def bell(sec, top, width):
    """Rises to its peak at "top" (0..1) and falls again: air pushed aside by a blade."""
    x = np.linspace(0, 1, int(sec * RATE))
    return np.where(x < top, np.exp(-((x - top) / (width * 0.75)) ** 2), np.exp(-((x - top) / (width * 1.3)) ** 2))
def curve(sec, *points):
    """A line through (part of the length, value), on a logarithmic scale."""
    x = np.linspace(0, 1, int(sec * RATE))
    return np.exp(np.interp(x, [p[0] for p in points], np.log([p[1] for p in points])))

def band(x, mid, q=1.5):
    """Lets through a band around "mid" (a number or one per sample). State variable filter in blocks, twice for steeper sides."""
    mid = np.broadcast_to(np.asarray(mid, float), x.shape)
    n, step = len(x), 1024
    win = np.hanning(step * 2 + 1)[:-1]
    y = np.concatenate([np.zeros(step), x, np.zeros(step * 3)])
    out = np.zeros(len(y))
    f = np.fft.rfftfreq(step * 2, 1 / RATE) + 1e-6
    for i in range(0, n + step, step):
        c = mid[min(n - 1, max(0, i))]
        r = f / c
        gain = 1 / np.sqrt(1 + (q * (r - 1 / r)) ** 2) ** 2
        out[i:i + step * 2] += np.fft.irfft(np.fft.rfft(y[i:i + step * 2] * win) * gain)
    return out[step:step + n]
def low(x, cut, order=2):
    f = np.fft.rfftfreq(len(x) * 2, 1 / RATE)
    return np.fft.irfft(np.fft.rfft(x, len(x) * 2) / np.sqrt(1 + (f / cut) ** (2 * order)))[:len(x)]
def high(x, cut, order=2):
    f = np.fft.rfftfreq(len(x) * 2, 1 / RATE) + 1e-6
    return np.fft.irfft(np.fft.rfft(x, len(x) * 2) / np.sqrt(1 + (cut / f) ** (2 * order)))[:len(x)]

def tone(sec, freq, shape="sine"):
    freq = np.broadcast_to(np.asarray(freq, float), (int(sec * RATE),))
    p = np.cumsum(freq) / RATE + rnd.random()
    if shape == "saw": return 2 * (p % 1) - 1
    if shape == "fold": return np.sin(np.sin(p * 2 * np.pi) * 2.5)
    return np.sin(p * 2 * np.pi)
def ring(sec, base, parts, half, spread=0.012):
    """Something struck that rings: bars and blades have partials that do not fit together."""
    out = np.zeros(int(sec * RATE))
    for i, (k, loud) in enumerate(parts):
        f = base * k * (1 + rnd.uniform(-spread, spread))
        if f < RATE * 0.45: out += loud * tone(sec, f) * decay(sec, half / (1 + 0.35 * i), 0.0008)
    return out
BLADE = [(1, .5), (2.76, .8), (5.40, .6), (8.93, .4), (13.3, .25)]
PLATE = [(1, 1), (1.59, .8), (2.14, .7), (2.65, .55), (3.16, .5), (4.15, .35), (5.4, .25)]
GLASS = [(1, .7), (1.52, .5), (2.32, .7), (3.41, .5), (4.6, .35)]
WOOD = [(1, 1), (2.57, .45), (4.95, .2)]
BELL = [(0.5, .5), (1, 1), (1.19, .7), (1.5, .5), (2, .6), (2.74, .35), (4.07, .2)]

def thump(sec, start, end, half):
    """A blow felt in the belly: a sine that drops."""
    t = time(sec)
    return np.sin(2 * np.pi * np.cumsum(end + (start - end) * np.exp(-t / 0.028)) / RATE) * decay(sec, half, 0.001)
def crackle(sec, per_second, lo, hi, half=0.006):
    out = np.zeros(int(sec * RATE))
    for _ in range(int(per_second * sec)):
        d = rnd.uniform(0.004, 0.03)
        g = band(noise(d), np.exp(rnd.uniform(np.log(lo), np.log(hi))), 3) * decay(d, half, 0.0003)
        i = int(rnd.random() * max(1, len(out) - len(g)))
        out[i:i + len(g)] += g * rnd.uniform(0.2, 1)
    return out
def shards(sec, count, lo, hi, half=0.05, late=0.5):
    """Splinters that fall one after the other."""
    out = np.zeros(int(sec * RATE))
    for _ in range(count):
        d = min(sec, half * 5)
        g = ring(d, np.exp(rnd.uniform(np.log(lo), np.log(hi))), GLASS, half * rnd.uniform(0.5, 1.4))
        i = int(rnd.random() ** 1.7 * late * sec * RATE)
        g = g[:len(out) - i]
        out[i:i + len(g)] += g * rnd.uniform(0.15, 0.7) * (1 - 0.6 * i / len(out))
    return out
def room(x, size=0.25, wet=0.2, dark=3500):
    """A short echo, so that it does not sound glued to the ear."""
    tail = low(noise(size), dark) * decay(size, size / 5, 0.004)
    n = len(x) + len(tail)
    y = np.fft.irfft(np.fft.rfft(x, n * 2) * np.fft.rfft(tail, n * 2))[:n]
    dry = np.concatenate([x, np.zeros(len(tail))])
    return dry + y * wet * (np.sqrt(np.mean(x ** 2)) / (np.sqrt(np.mean(y ** 2)) + 1e-9))
def drive(x, by):
    x = x / (np.abs(x).max() + 1e-9)
    return np.tanh(x * by) / np.tanh(by)
def norm(x): return x / (np.abs(x).max() + 1e-9)
def mix(*layers):
    """(sound, loudness, start in seconds) ..."""
    n = max(int(l[2] * RATE) + len(l[0]) for l in layers)
    out = np.zeros(n)
    for s, loud, at in layers:
        i = int(at * RATE)
        out[i:i + len(s)] += norm(s) * loud
    return out


# ---------------------------------------------------------------- layers with a meaning
def whoosh(sec, lo, peak, top=0.55, width=0.22, q=1.3):
    return band(noise(sec), curve(sec, (0, lo), (top, peak), (1, lo * 1.2)), q) * bell(sec, top, width)
def boom(sec, deep=48, half=0.16):
    return drive(mix((thump(sec, deep * 3.4, deep, half), 1, 0), (low(noise(sec), 420) * decay(sec, half * 0.8), .8, 0), (band(noise(sec), 1500, .7) * decay(sec, 0.035), .5, 0)), 2.2)
def fire(sec, half=0.2):
    return mix((low(noise(sec), 900, 1) * decay(sec, half, 0.02) * (1 + 0.5 * low(noise(sec), 14) / 0.02 * 0.05), 1, 0), (crackle(sec, 90, 1200, 6000), .55, 0))
def water(sec, half=0.18):
    out = low(high(noise(sec), 300), 3200, 1) * decay(sec, half, 0.01)
    for _ in range(int(sec * 34)):
        d = rnd.uniform(0.03, 0.09)
        f = rnd.uniform(350, 1300)
        g = tone(d, curve(d, (0, f), (1, f * rnd.uniform(1.3, 2.1)))) * bell(d, .3, .3)
        i = int(rnd.random() * max(1, len(out) - len(g)))
        out[i:i + len(g)] += g * rnd.uniform(.05, .3) * (1 - i / len(out))
    return out
def spark(sec, half=0.08):
    gate = low(np.sign(tone(sec, 118 + 40 * low(noise(sec), 20) / 0.03)), 6000)
    return high(noise(sec) * (0.35 + 0.65 * (gate > 0)), 1800) * decay(sec, half, 0.0005) + 0.5 * crackle(sec, 130, 2500, 9000)
def hollow(sec, f, half=0.3):
    """The void: a low cluster that beats against itself, and swallows its own start."""
    x = sum(tone(sec, f * k * (1 + 0.012 * tone(sec, rnd.uniform(3, 7)))) for k in (1, 1.06, 1.5, 2.12))
    return x * np.minimum(1, time(sec) / 0.05) * 0.5 ** (time(sec) / half)
def chime(sec, *notes, half=0.35, gap=0.05): return mix(*[(ring(sec, n, BELL, half), 1 - 0.1 * i, i * gap) for i, n in enumerate(notes)])
def stone(sec, half=0.09): return mix((boom(sec, 60, half), 1, 0), (crackle(sec, 160, 250, 2400, 0.012) * decay(sec, half * 1.6), .8, 0.01))


# ---------------------------------------------------------------- the sounds: name -> (variants, function of the variant, subtitle)
S = {}
def sound(name, variants, subtitle, volume=1.0):
    def put(f): S[name] = (variants, f, subtitle, volume); return f
    return put
def u(a, b): return rnd.uniform(a, b)

# The game plays a swing at the moment of the hit, so the rush of air peaks early.
@sound("swing.blade", 3, "swing")
def _(i): return mix((whoosh(.34, 500, u(2100, 2600), .24), 1, 0), (whoosh(.3, 2600, 6200, .24, .14, 2), .35, .01), (ring(.3, u(1500, 1700), BLADE, .05) * bell(.3, .25, .3), .1, 0))
@sound("swing.heavy", 3, "swing")
def _(i): return mix((whoosh(.52, 160, u(620, 800), .28, .26, 1), 1, 0), (whoosh(.46, 700, 2300, .26, .18), .5, .04), (tone(.5, curve(.5, (0, 55), (.28, 95), (1, 50))) * bell(.5, .28, .25), .5, 0))
@sound("swing.scythe", 3, "swing")
def _(i): return mix((whoosh(.5, 420, u(3000, 3600), .27, .24, 2.2), 1, 0), (ring(.5, u(980, 1080), BLADE, .16) * bell(.5, .32, .35), .28, 0), (hollow(.45, 130) * bell(.45, .3, .3), .25, 0))
@sound("swing.spear", 3, "swing")
def _(i): return mix((whoosh(.26, 900, u(3300, 4200), .24, .18, 1.8), 1, 0), (whoosh(.22, 250, 900, .24, .2), .5, 0))
@sound("swing.anchor", 3, "swing")
def _(i):
    links = sum(np.pad(norm(ring(.12, u(1700, 3200), PLATE, .02)), (int(k * .055 * RATE + u(0, 500)), 40000))[:int(.62 * RATE)] * u(.4, 1) for k in range(8))
    return mix((whoosh(.62, 110, u(430, 560), .3, .28, .9), 1, 0), (links, .3, 0), (whoosh(.5, 500, 1700, .28, .2), .4, .05))
@sound("swing.saw", 3, "swing")
def _(i): return mix((whoosh(.36, 400, u(1700, 2100), .25), 1, 0), (crackle(.34, 120, 900, 3600, .004) * bell(.34, .28, .3), .55, 0))

@sound("impact.blade", 3, "impact")
def _(i): return room(mix((band(noise(.2), u(2300, 2900), .8) * decay(.2, .022), 1, 0), (thump(.24, 210, 85, .045), .9, 0), (ring(.5, u(1150, 1400), BLADE, .075), .4, .002)), .18, .14)
@sound("impact.heavy", 3, "impact")
def _(i): return room(drive(mix((thump(.45, 170, u(46, 54), .1), 1, 0), (low(noise(.3), 1400) * decay(.3, .03), .9, 0), (ring(.6, u(280, 330), PLATE, .1), .45, 0)), 1.8), .25, .18)
@sound("impact.hammer", 3, "impact")
def _(i): return room(drive(mix((boom(.5, u(42, 48), .13), 1, 0), (stone(.4), .65, .01), (ring(.5, u(190, 215), PLATE, .09), .35, 0)), 2), .3, .2)
@sound("impact.scythe", 3, "impact")
def _(i): return room(mix((band(noise(.28), curve(.28, (0, 4200), (1, 1100)), 1) * decay(.28, .04), 1, 0), (thump(.25, 190, 70, .05), .8, 0), (ring(.6, u(860, 960), BLADE, .12), .45, 0)), .2, .16)
@sound("impact.spear", 3, "impact")
def _(i): return room(mix((band(noise(.12), 3400, 1) * decay(.12, .012), 1, 0), (thump(.2, 260, 110, .035), .9, 0), (ring(.4, u(1900, 2200), BLADE, .06), .35, 0)), .15, .12)
@sound("impact.anchor", 3, "impact")
def _(i): return room(drive(mix((boom(.6, 40, .15), 1, 0), (ring(1.1, u(145, 160), PLATE, .24), .7, 0), (ring(.5, u(1700, 2300), PLATE, .04), .2, .03)), 1.6), .35, .2)
@sound("impact.bone", 3, "impact")
def _(i): return room(mix((ring(.2, u(520, 640), WOOD, .03), 1, 0), (crackle(.22, 220, 700, 3200, .008) * decay(.22, .05), .8, 0), (thump(.22, 190, 80, .045), .8, 0)), .15, .12)

@sound("wave", 3, "wave")
def _(i): return room(mix((whoosh(.6, 300, u(1300, 1600), .28, .3, 1), 1, 0), (tone(.55, curve(.55, (0, 420), (1, 120))) * decay(.55, .12, .02), .5, 0), (ring(.6, u(640, 720), BELL, .14), .22, 0)), .3, .2)
@sound("ghosts", 3, "blades")
def _(i): return room(mix(*[(ring(.5, f * u(.97, 1.03), BLADE, .09), .5, k * .045) for k, f in enumerate((880, 1050, 1320))], (whoosh(.42, 900, 3600, .35, .24), .9, 0)), .35, .25)
@sound("ember", 2, "fire")
def _(i): return room(mix((boom(.5, 58, .1), .9, 0), (fire(.75, .16), 1, 0)), .25, .18)
@sound("chill", 2, "ice")
def _(i): return room(mix((shards(.8, 22, 1800, 5200, .045), 1, 0), (band(noise(.2), 3800, .8) * decay(.2, .02), .7, 0), (thump(.3, 200, 90, .05), .5, 0)), .3, .2)
@sound("bleed", 2, "bleed")
def _(i): return room(mix((band(noise(.3), curve(.3, (0, 1500), (1, 380)), 1.2) * decay(.3, .05), 1, 0), (thump(.35, 150, 52, .08), .9, 0), (water(.35, .06), .45, .02)), .2, .14)
@sound("chain", 3, "spark")
def _(i): return mix((spark(.38, .07), 1, 0), (tone(.3, curve(.3, (0, u(1900, 2400)), (1, 500)), "fold") * decay(.3, .05), .35, 0), (chime(.5, u(1250, 1400), half=.09), .3, 0))
@sound("thunder", 3, "thunder")
def _(i): return room(mix((spark(.3, .035), 1, 0), (boom(1.1, u(38, 44), .24), .95, .012), (low(noise(1.3), 260) * decay(1.3, .3, .05), .6, .05)), .6, .25, 1800)
@sound("roots", 2, "earth")
def _(i): return room(mix((stone(.6, .12), 1, 0), (crackle(.6, 90, 300, 1500, .02) * bell(.6, .25, .35), .8, 0)), .25, .16)
@sound("splash", 2, "water")
def _(i): return room(mix((water(.8, .16), 1, 0), (thump(.35, 130, 55, .08), .7, 0)), .3, .16)
@sound("void", 2, "void")
def _(i): return room(mix((hollow(.9, u(70, 78), .2), 1, 0), (whoosh(.5, 2400, 300, .2, .3), .5, 0), (thump(.5, 95, 34, .15), .8, .05)), .5, .3, 1600)
@sound("shards", 2, "bone")
def _(i): return room(mix((crackle(.45, 160, 500, 2600, .012) * decay(.45, .1), 1, 0), (ring(.25, u(430, 520), WOOD, .035), .8, 0), (whoosh(.4, 600, 2600, .4, .25), .5, 0)), .2, .15)

@sound("orbit", 2, "ability")
def _(i): return room(mix((whoosh(.95, 160, 900, .45, .35, 1), 1, 0), (hollow(1.1, 98, .3), .6, 0), (ring(1, 392, BELL, .3), .3, .08)), .5, .28)
@sound("orbit.pass", 3, "swing", .8)
def _(i): return mix((whoosh(.4, 350, u(1400, 1900), .5, .2, 1.8), 1, 0), (ring(.4, u(700, 800), BLADE, .07) * bell(.4, .5, .3), .2, 0))
@sound("grind", 4, "saw")
def _(i): return mix((band(noise(.26), u(1500, 2100), 1.4) * (0.5 + 0.5 * (tone(.26, u(52, 60), "saw") > 0)) * bell(.26, .4, .4), 1, 0), (crackle(.26, 150, 2500, 7000, .004), .5, 0), (tone(.26, u(110, 125), "saw") * bell(.26, .4, .4), .25, 0))
@sound("fissure.fire", 3, "fire")
def _(i): return room(mix((stone(.4, .07), .9, 0), (fire(.55, .12), 1, .02)), .2, .14)
@sound("fissure.ice", 3, "ice")
def _(i): return room(mix((stone(.3, .05), .7, 0), (shards(.55, 14, 1500, 4600, .05), 1, 0), (hollow(.5, 174, .12), .3, 0)), .3, .2)
@sound("nova", 2, "ice")
def _(i): return room(mix((boom(.6, 52, .13), .7, 0), (shards(1.1, 34, 1300, 5600, .07, .7), 1, 0), (whoosh(.8, 500, 5200, .2, .35, .8), .6, 0)), .5, .25)
@sound("rite", 2, "blood")
def _(i): return room(mix((thump(.35, 90, 44, .09), 1, 0), (thump(.4, 80, 40, .11), .85, .2), (hollow(1, 87, .28), .45, 0), (water(.7, .16), .3, .1)), .4, .25, 1800)
@sound("dash", 2, "ability")
def _(i): return room(mix((whoosh(.5, 600, 4200, .25, .24, 1.2), 1, 0), (tone(.45, curve(.45, (0, 300), (.4, 1200), (1, 700))) * bell(.45, .3, .3), .3, 0), (chime(.6, 1175, 1568, half=.13, gap=.04), .25, .03)), .3, .22)
@sound("vortex", 2, "wind")
def _(i): return room(mix((band(noise(1.3), curve(1.3, (0, 200), (.5, 900), (1, 350)), 2) * bell(1.3, .4, .4), 1, 0), (tone(1.3, curve(1.3, (0, 60), (.5, 110), (1, 70)), "fold") * bell(1.3, .4, .4), .35, 0)), .4, .2)
@sound("vortex.wind", 3, "wind", .8)
def _(i): return band(noise(.95), curve(.95, (0, 260), (.5, u(600, 800)), (1, 260)), 2.4) * bell(.95, .5, .4)
@sound("vortex.water", 3, "water", .8)
def _(i): return mix((water(.95, .6) * bell(.95, .5, .4), 1, 0), (band(noise(.95), 240, 2) * bell(.95, .5, .4), .7, 0))
@sound("vortex.end", 2, "wind")
def _(i): return room(mix((boom(.7, 50, .15), .8, 0), (whoosh(.8, 300, 2400, .15, .35, .8), 1, 0)), .4, .2)
@sound("leap", 2, "ability")
def _(i): return mix((whoosh(.55, 180, 1500, .35, .3, 1), 1, 0), (stone(.25, .04), .5, 0))
@sound("slam", 3, "slam")
def _(i): return room(drive(mix((boom(1, u(34, 39), .24), 1, 0), (stone(.8, .16), .8, 0), (ring(.8, 122, PLATE, .14), .3, 0)), 1.9), .55, .22, 2200)
@sound("blink", 2, "teleport")
def _(i): return room(mix((whoosh(.36, 400, 3800, .75, .3, 1.6), .8, 0), (hollow(.6, 146, .13), .7, .16), (tone(.3, curve(.3, (0, 1500), (1, 240))) * decay(.3, .06), .45, .2)), .4, .28)
@sound("spin", 3, "swing")
def _(i): return room(mix((whoosh(.62, 260, u(1500, 1800), .35, .28, 1.2), 1, 0), (whoosh(.5, 1500, 4400, .4, .2, 2), .4, .06), (ring(.7, u(560, 620), BLADE, .16), .22, .05)), .25, .16)
@sound("anchor.throw", 2, "ability")
def _(i): return mix((whoosh(.7, 130, 800, .3, .32, .9), 1, 0), (sum(np.pad(norm(ring(.1, u(1500, 2900), PLATE, .018)), (int(k * .04 * RATE), 60000))[:int(.7 * RATE)] * (1 - k / 17) for k in range(16)), .4, .03))
@sound("anchor.land", 2, "slam")
def _(i): return room(drive(mix((boom(.9, 38, .2), 1, 0), (ring(1.4, 131, PLATE, .32), .75, 0), (water(.9, .2), .5, .03)), 1.6), .5, .22)
@sound("meteor.call", 2, "fire")
def _(i): return room(mix((low(noise(1.4), 500) * curve(1.4, (0, .05), (.7, 1), (1, .1)), 1, 0), (tone(1.4, curve(1.4, (0, 70), (1, 150)), "fold") * bell(1.4, .65, .35), .4, 0), (fire(1.2, .5), .5, .1)), .5, .24)
@sound("blast", 3, "explosion")
def _(i): return room(drive(mix((boom(1.1, u(36, 42), .22), 1, 0), (fire(1, .2), .65, .02), (band(noise(.2), 2600, .6) * decay(.2, .018), .7, 0)), 2), .6, .22, 2400)
@sound("storm.call", 2, "thunder")
def _(i): return room(mix((low(noise(1.8), 180) * bell(1.8, .4, .35), 1, 0), (spark(.5, .1), .5, .25), (tone(1.4, curve(1.4, (0, 180), (1, 720))) * bell(1.4, .6, .35), .2, 0)), .7, .25, 1600)
@sound("converge.call", 1, "ability")
def _(i): return room(mix((chime(1.6, 294, 440, 587, 880, half=.5, gap=.14), 1, 0), (whoosh(1.5, 200, 2600, .8, .4, 1), .55, 0), (hollow(1.5, 73, .7), .4, 0)), .7, .3)
@sound("converge.end", 1, "slam")
def _(i): return room(drive(mix((boom(1.4, 32, .32), 1, 0), (chime(1.6, 147, 294, 440, half=.45, gap=0), .6, 0), (shards(1.3, 26, 900, 4200, .09, .6), .4, 0), (fire(1.1, .22), .35, 0)), 1.6), .8, .26)

# Each gun has its own place in what the ear hears: the Fusillade is dry and brassy, the Doomspeaker deep and iron, the Horizon clear and light.
@sound("shot.fusillade", 5, "shot", .72)
def _(i):
    four = np.zeros(int(.09 * RATE))  # four barrels that do not go off quite together
    for k in range(4):
        g = high(noise(.05), 1800) * decay(.05, .005, .0002); at = int((k * .0055 + u(0, .002)) * RATE); four[at:at + len(g)] += g * (1 - .2 * k)
    return room(mix((four, 1.3, 0), (band(noise(.2), u(1050, 1350), .8) * decay(.2, .02, .0004), .9, 0), (thump(.22, 300, 115, .03), .55, 0),
                    (ring(.16, u(1850, 2150), PLATE, .02), .22, .02), (ring(.05, u(2700, 3100), PLATE, .006), .28, .075)), .24, .2, 4200)
@sound("shot.doomspeaker", 5, "shot", .85)
def _(i):
    return room(drive(mix((thump(.42, 210, u(48, 54), .07), .6, 0), (tone(.3, curve(.3, (0, 210), (.4, 118), (1, 72)), "fold") * decay(.3, .05), .8, 0),
                          (band(noise(.26), u(620, 800), .6) * decay(.26, .035, .0005), 1.2, 0), (high(noise(.06), 2500) * decay(.06, .008, .0003), .7, 0),
                          (ring(.2, u(370, 430), PLATE, .03), .4, .045)), 2.7), .34, .22, 2200)
@sound("shot.horizon", 5, "shot", .75)
def _(i):
    f = u(.96, 1.04); down = curve(.26, (0, 2700 * f), (.18, 1250 * f), (1, 520 * f))
    pure = tone(.26, down) + .6 * tone(.26, down * 1.503) + .35 * tone(.26, down * .5, "fold")
    return room(mix((pure * decay(.26, .045, .0008), 1, 0), (ring(.5, u(1480, 1620), GLASS, .1), .45, .004), (high(noise(.05), 5200) * decay(.05, .006, .0003), .5, 0),
                    (thump(.24, 150, 70, .04), .5, 0), (whoosh(.3, 2400, 6800, .3, .2, 2), .25, .02)), .45, .3, 7000)
@sound("shot.quiet", 4, "shot", .8)
def _(i): return room(mix((low(noise(.12), 750) * decay(.12, .014, .001), 1, 0), (thump(.16, 150, 70, .025), .7, 0), (ring(.06, u(2100, 2500), PLATE, .008), .2, .03)), .12, .1, 1500)
@sound("shot.scatter", 2, "shot")
def _(i): return room(drive(mix((boom(.5, 62, .09), 1, 0), (band(noise(.3), 1900, .5) * decay(.3, .035, .0004), 1, 0), (ring(.3, 700, PLATE, .04), .3, .02)), 2.2), .35, .2)
@sound("shot.rocket", 2, "shot")
def _(i): return room(mix((boom(.45, 55, .08), .9, 0), (band(noise(.9), curve(.9, (0, 700), (.2, 1700), (1, 500)), .8) * decay(.9, .2, .03), 1, .02)), .35, .18)
@sound("beam", 2, "beam")
def _(i): return room(mix((tone(1, curve(1, (0, 1500), (.12, 520), (1, 170)), "fold") * decay(1, .2, .002), .8, 0), (chime(1.1, 784, 1175, half=.22, gap=0), .5, 0), (band(noise(.7), curve(.7, (0, 5200), (1, 900)), .8) * decay(.7, .12), .7, 0), (boom(.6, 50, .12), .6, 0)), .55, .26)
@sound("beam.echo", 2, "beam")
def _(i): return room(mix((boom(.9, 36, .2), 1, 0), (hollow(1, 92, .24), .7, 0), (whoosh(.7, 1800, 260, .12, .3, 1), .6, 0)), .7, .34, 1500)
@sound("vent", 2, "steam")
def _(i): return high(noise(1.1), 1500, 1) * curve(1.1, (0, .6), (.06, 1), (.5, .3), (1, .01)) + 0.25 * norm(water(1.1, .3))
@sound("vent.blast", 1, "steam")
def _(i): return room(mix((boom(.7, 46, .14), 1, 0), (high(noise(1.2), 1200, 1) * decay(1.2, .22, .004), .8, 0), (ring(.6, 240, PLATE, .1), .3, 0)), .4, .2)

@sound("bow.draw", 2, "bow")
def _(i):
    creak = np.zeros(int(.75 * RATE)); at = 0.0
    while at < .7:
        g = ring(.05, u(330, 520), WOOD, .008); k = int(at * RATE); g = g[:len(creak) - k]; creak[k:k + len(g)] += g * u(.3, 1); at += u(.012, .045) * (1.3 - at)
    return mix((creak, 1, 0), (tone(.75, curve(.75, (0, 120), (1, 230))) * bell(.75, .7, .4), .3, 0))
@sound("bow.ready", 1, "bow", .7)
def _(i): return room(chime(.7, 988, 1480, half=.12, gap=.05), .3, .25)
@sound("bow.loose", 3, "bow")
def _(i): return room(mix((ring(.4, u(190, 215), [(1, 1), (2, .6), (3, .4), (4, .25)], .06), 1, 0), (band(noise(.1), 2600, .8) * decay(.1, .01, .0004), .7, 0), (whoosh(.32, 1200, 3800, .25, .2), .6, .01)), .25, .18)
@sound("echo", 2, "blades")
def _(i): return room(mix((chime(.7, u(720, 760), u(1080, 1120), half=.14, gap=.05), .8, 0), (whoosh(.4, 700, 2800, .3, .25), .7, 0)), .4, .3)

@sound("curio.ward", 1, "ward")
def _(i): return room(mix((ring(.6, 622, BELL, .13), 1, 0), (ring(.3, 1900, PLATE, .03), .4, 0)), .3, .22)
@sound("curio.bloom", 1, "ability")
def _(i): return room(mix((chime(1.3, 392, 523, 784, 1047, half=.4, gap=.07), 1, 0), (whoosh(1, 300, 2400, .5, .35), .3, 0)), .6, .3)
@sound("curio.saved", 1, "ability")
def _(i): return room(mix((boom(.8, 44, .16), .7, 0), (chime(1.5, 262, 392, 523, 1047, half=.5, gap=.03), 1, 0)), .7, .3)


# ---------------------------------------------------------------- files
class Info(ctypes.Structure):
    _fields_ = [("frames", ctypes.c_int64), ("rate", ctypes.c_int), ("channels", ctypes.c_int), ("format", ctypes.c_int), ("sections", ctypes.c_int), ("seekable", ctypes.c_int)]
_lib = None
def lib():
    global _lib
    if _lib is None:
        path = os.environ.get("SNDFILE", r"C:\Program Files\Audacity\sndfile.dll")
        if os.name == "nt": os.add_dll_directory(os.path.dirname(path))
        _lib = ctypes.CDLL(path)
        _lib.sf_open.restype = ctypes.c_void_p
        _lib.sf_open.argtypes = [ctypes.c_char_p, ctypes.c_int, ctypes.POINTER(Info)]
        _lib.sf_command.argtypes = [ctypes.c_void_p, ctypes.c_int, ctypes.c_void_p, ctypes.c_int]
        _lib.sf_writef_double.argtypes = _lib.sf_readf_double.argtypes = [ctypes.c_void_p, ctypes.c_void_p, ctypes.c_int64]
        _lib.sf_writef_double.restype = _lib.sf_readf_double.restype = ctypes.c_int64
        _lib.sf_close.argtypes = [ctypes.c_void_p]
    return _lib
def write(path, x):
    info = Info(rate=RATE, channels=1, format=0x200000 | 0x0060)
    f = lib().sf_open(os.path.abspath(path).encode("mbcs" if os.name == "nt" else "utf8"), 0x20, ctypes.byref(info))
    if not f: raise SystemExit("cannot write " + path)
    q = ctypes.c_double(0.35)
    lib().sf_command(f, 0x1300, ctypes.byref(q), 8)  # SFC_SET_VBR_ENCODING_QUALITY
    for i in range(0, len(x), 4096):  # in small pieces: the encoder overflows its stack on long ones
        part = np.ascontiguousarray(x[i:i + 4096], dtype=np.float64)
        lib().sf_writef_double(f, part.ctypes.data, len(part))
    lib().sf_close(f)
def read(path):
    info = Info()
    f = lib().sf_open(os.path.abspath(path).encode("mbcs" if os.name == "nt" else "utf8"), 0x10, ctypes.byref(info))
    if not f: raise SystemExit("cannot read " + path)
    x = np.zeros(info.frames * info.channels)
    n = lib().sf_readf_double(f, x.ctypes.data, info.frames)
    lib().sf_close(f)
    return x[:n * info.channels], info

def finish(x):
    """No rumble below hearing, the quiet end cut off, soft edges, and about as loud as the game's own sounds."""
    x = norm(high(x, 28))
    loud = np.nonzero(np.abs(x) > 0.004)[0]
    x = x[:min(len(x), loud[-1] + 600)].copy()
    x[-600:] *= np.linspace(1, 0, 600)
    x[:24] *= np.linspace(0, 1, 24)
    rms = np.sqrt(np.mean(np.sort(x ** 2)[len(x) // 2:]))
    x = np.tanh(x * min(2.2, max(1, 0.26 / rms)))
    return norm(x) * 0.84

def main():
    global rnd
    want = sys.argv[1:]
    for name, (n, f, sub, vol) in S.items():
        if want and name not in want: continue
        for i in range(n):
            rnd = np.random.default_rng(zlib.crc32(f"{name}/{i}".encode()))  # the same file every time
            path = os.path.join(ASSETS, "sounds", name.replace(".", "/") + str(i + 1) + ".ogg")
            os.makedirs(os.path.dirname(path), exist_ok=True)
            write(path, finish(f(i)))
    table = {name: {"subtitle": "subtitles.combine." + sub, "sounds": [{"name": f"combine:{name.replace('.', '/')}{i + 1}", **({"volume": vol} if vol != 1 else {})} for i in range(n)]} for name, (n, f, sub, vol) in S.items()}
    with open(os.path.join(ASSETS, "sounds.json"), "w", encoding="utf8", newline="\n") as out: json.dump(table, out, indent=1)
    print(len(S), "sounds,", sum(v[0] for v in S.values()), "files")

if __name__ == "__main__": main()
