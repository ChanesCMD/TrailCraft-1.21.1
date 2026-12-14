"""
Текстуры пород TrailCraft — процедурные, 16×16, в одном стиле с ванильным камнем.

Порода — зерно из тайлящегося шума (2–5 оттенков палитры) плюс свой рисунок: у мрамора — извилистые прожилки,
у песчаника и сланца — горизонтальные слои (bedded), у сланца ещё блёстки слюды.

Порода выбирается --rock: marble, sandstone, shale. У каждой три серии по три варианта — 1–3 ванильный стиль,
4–6 крупные пятна/пласты в духе TFC, 7–9 перекраска прежней текстуры (её рисунок из scripts/templates/<порода>.png,
меняются цвет и контраст).

Смотреть варианты:  python scripts/gen_rock_textures.py --rock <порода> --preview [--out build/tmp/....png]
Выбранный вариант (--pick N) пишется в src/main/resources/.../textures/block/<порода>.png; после этого заново
собрать производные текстуры:  python scripts/gen_cobblestone.py  и  python scripts/gen_stone_bricks.py.
"""
import argparse
import math
import os
import random

from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
TEX = os.path.join(HERE, "..", "src", "main", "resources", "assets", "trailcraft", "textures", "block")
TMP = os.path.join(HERE, "..", "build", "tmp")
SIZE = 16


# --- шум -----------------------------------------------------------------------------------------------------------------

def _smooth(t):
    return t * t * (3 - 2 * t)


def value_noise(period, rnd):
    """Тайлящийся шум: решётка period × period, билинейно растянутая на 16×16 (period делит 16)."""
    lat = [[rnd.random() for _ in range(period)] for _ in range(period)]
    out = [[0.0] * SIZE for _ in range(SIZE)]
    step = SIZE / period
    for y in range(SIZE):
        fy = y / step
        iy, ty = int(fy), _smooth(fy - int(fy))
        y0, y1 = iy % period, (iy + 1) % period
        for x in range(SIZE):
            fx = x / step
            ix, tx = int(fx), _smooth(fx - int(fx))
            x0, x1 = ix % period, (ix + 1) % period
            top = lat[y0][x0] + (lat[y0][x1] - lat[y0][x0]) * tx
            bot = lat[y1][x0] + (lat[y1][x1] - lat[y1][x0]) * tx
            out[y][x] = top + (bot - top) * ty
    return out


def fbm(octaves, rnd):
    """Сумма шумов с периодами 8, 4, 2… — от крупных облаков к мелкому зерну."""
    total = [[0.0] * SIZE for _ in range(SIZE)]
    norm = 0.0
    for period, weight in octaves:
        n = value_noise(period, rnd)
        for y in range(SIZE):
            row, add = total[y], n[y]
            for x in range(SIZE):
                row[x] += add[x] * weight
        norm += weight
    for y in range(SIZE):
        for x in range(SIZE):
            total[y][x] /= norm
    return total


# --- палитры (от тёмного к светлому) ------------------------------------------------------------------------------------

MARBLE_SOFT = [(186, 188, 190), (199, 201, 201), (211, 212, 209), (222, 223, 219), (233, 233, 229), (243, 243, 239)]
MARBLE_TFC = [(172, 176, 181), (188, 191, 194), (203, 206, 207), (217, 219, 218), (232, 232, 229), (243, 243, 239)]
MARBLE_IVORY = [(182, 170, 144), (199, 188, 163), (215, 205, 181), (229, 221, 200), (241, 235, 217), (249, 244, 232)]
MARBLE_BLUE = [(164, 175, 191), (183, 193, 206), (201, 209, 219), (218, 224, 232), (233, 237, 243), (245, 247, 251)]


def lum(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


# --- прожилки -----------------------------------------------------------------------------------------------------------

def curved_veins(rnd, count, length, jitter=0.18):
    """Извилистые прожилки: точка идёт по направлению theta, оно плавно дрожит — линия без прямых углов.
    Координаты по модулю 16, поэтому на стыке плиток прожилка продолжается."""
    mask = set()
    for _ in range(count):
        x, y = rnd.uniform(0, SIZE), rnd.uniform(0, SIZE)
        theta = rnd.uniform(0, math.tau)
        for _ in range(rnd.randint(*length)):
            px, py = int(x) % SIZE, int(y) % SIZE
            mask.add((px, py))
            theta += rnd.uniform(-jitter, jitter)
            nx, ny = x + math.cos(theta), y + math.sin(theta)
            # диагональный шаг даёт дырку — добить соседний пиксель, линия должна быть целой
            if int(nx) != px and int(ny) != py:
                mask.add((int(nx) % SIZE, py))
            x, y = nx, ny
    return mask


def dilate(mask, rnd, chance=0.5):
    """Прожилка в 2 пикселя (для крупных серий): у части пикселей закрашивается сосед."""
    out = set(mask)
    for x, y in mask:
        if rnd.random() < chance:
            out.add(((x + 1) % SIZE, y))
    return out


def recolor(src, palette, contrast=1.0):
    """Тот же рисунок, другая палитра: пиксели исходника по яркости раскладываются по палитре,
    contrast растягивает (или сжимает) разброс вокруг середины."""
    img = src.convert("RGBA")
    colors = sorted({p[:3] for p in img.get_flattened_data()}, key=lum)
    rank = {c: (i / (len(colors) - 1) if len(colors) > 1 else 0.5) for i, c in enumerate(colors)}
    steps = len(palette) - 1
    out = img.copy()
    for y in range(SIZE):
        for x in range(SIZE):
            r = 0.5 + (rank[img.getpixel((x, y))[:3]] - 0.5) * contrast
            out.putpixel((x, y), palette[round(max(0.0, min(1.0, r)) * steps)] + (255,))
    return out


# --- мрамор -------------------------------------------------------------------------------------------------------------

def marble(seed, palette, cloud=(3, 5), octaves=((8, 0.45), (4, 0.35), (2, 0.2)), veins=(3, (20, 26)),
           vein_shift=3, thick=0, grain=0.05, speckles=0, patches=None):
    """Мрамор: светлый фон из облаков шума, извилистые прожилки темнее на vein_shift ступеней и мягкая тень у них.
    patches=(порог, ступеней) — крупные тёмные пятна из отдельного шума периода 8 (серия «крупные пятна»)."""
    rnd = random.Random(seed)
    field = fbm(list(octaves), rnd)
    steps = len(palette) - 1
    lo, hi = cloud
    base = [[max(0, min(steps, lo + int(round(field[y][x] * (hi - lo))))) for x in range(SIZE)] for y in range(SIZE)]
    count, length = veins
    mask = curved_veins(rnd, count, length)
    if thick:
        mask = dilate(mask, rnd, thick)
    patch_field = fbm([(2, 0.6), (4, 0.4)], random.Random(seed + 3)) if patches else None
    img = Image.new("RGBA", (SIZE, SIZE))
    for y in range(SIZE):
        for x in range(SIZE):
            idx = base[y][x]
            if patch_field:
                # мягкий край пятна: сила растёт на 0.08 шума, иначе пятна выглядят телевизионным шумом
                strength = max(0.0, min(1.0, (patch_field[y][x] - patches[0]) / 0.08))
                idx -= round(patches[1] * strength)
            if grain and rnd.random() < grain:
                idx += rnd.choice((-1, 1))
            if (x, y) in mask:
                idx -= vein_shift
            elif any(((x + dx) % SIZE, (y + dy) % SIZE) in mask for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                idx -= 1  # тень у прожилки
            img.putpixel((x, y), palette[max(0, min(steps, idx))] + (255,))
    for _ in range(speckles):
        x, y = rnd.randrange(SIZE), rnd.randrange(SIZE)
        img.putpixel((x, y), palette[max(0, min(steps, base[y][x] - 2))] + (255,))
    return img


def rot90(img):
    """Поворот текстуры на 90° по часовой стрелке (тайлится так же: рисунок целый на стыках)."""
    return img.transpose(Image.Transpose.ROTATE_270)


def mix(a, b, t):
    """Смесь двух текстур: t — доля второй (0 — первая, 1 — вторая)."""
    a, b = a.convert("RGBA"), b.convert("RGBA")
    out = a.copy()
    for y in range(SIZE):
        for x in range(SIZE):
            ca, cb = a.getpixel((x, y)), b.getpixel((x, y))
            out.putpixel((x, y), tuple(round(ca[i] * (1 - t) + cb[i] * t) for i in range(3)) + (255,))
    return out


def smooth(src, center=4, passes=1):
    """Сглаживание готовой текстуры: среднее по соседям 3×3 с весом центра; края заворачиваются, тайлится.
    Убирает одиночные пиксели и резкие ступеньки, оставляя общий рисунок."""
    cur = src.convert("RGBA")
    for _ in range(passes):
        px = cur.load()
        out = Image.new("RGBA", (SIZE, SIZE))
        for y in range(SIZE):
            for x in range(SIZE):
                r = g = b = 0
                weight = 0
                for dy in (-1, 0, 1):
                    for dx in (-1, 0, 1):
                        w = center if dx == 0 and dy == 0 else 1
                        c = px[(x + dx) % SIZE, (y + dy) % SIZE]
                        r += c[0] * w
                        g += c[1] * w
                        b += c[2] * w
                        weight += w
                out.putpixel((x, y), (round(r / weight), round(g / weight), round(b / weight), 255))
        cur = out
    return cur


def marble_variants():
    """9 вариантов мрамора: 1–3 ванильный стиль, 4–6 крупные пятна (TFC; выбранный 6 повёрнут на 90°),
    7–9 перекраска прежней текстуры (её рисунок из scripts/templates/marble.png, меняются цвет и контраст)."""
    soft = dict(palette=MARBLE_SOFT, cloud=(3, 5), veins=(3, (20, 26)), vein_shift=3, grain=0.05)
    patchy = dict(palette=MARBLE_SOFT, cloud=(4, 5), octaves=((2, 0.6), (4, 0.4)), veins=(2, (24, 30)),
                  vein_shift=3, grain=0.04, patches=(0.7, 2))
    old = Image.open(os.path.join(HERE, "templates", "marble.png")).convert("RGBA")
    return [
        ("1. облака + прожилки", marble(11, **soft)),
        ("2. больше прожилок", marble(12, **{**soft, "veins": (4, (16, 22)), "vein_shift": 2})),
        ("3. редкие длинные прожилки", marble(13, **{**soft, "veins": (2, (28, 34)), "vein_shift": 3})),
        ("4. крупные пятна (TFC)", marble(21, **patchy)),
        ("5. пятна, сильный контраст", marble(22, **{**patchy, "patches": (0.6, 3), "thick": 0.4})),
        ("6. пятна и крапины, поворот 90°", rot90(marble(23, **{**patchy, "speckles": 8, "veins": (3, (18, 24))}))),
        ("7. прежняя: тёплый (кость)", recolor(old, MARBLE_IVORY)),
        ("8. прежняя: холодный (голубой)", recolor(old, MARBLE_BLUE)),
        ("9. прежняя: контрастнее", recolor(old, MARBLE_SOFT, contrast=1.6)),
    ]


# --- песчаник -----------------------------------------------------------------------------------------------------------

SAND = [(176, 146, 106), (190, 160, 118), (203, 173, 131), (215, 185, 143), (227, 199, 157), (239, 214, 174)]
SAND_STRONG = [(150, 120, 84), (168, 136, 96), (188, 155, 113), (207, 174, 132), (226, 196, 156), (242, 216, 180)]
SAND_ORANGE = [(158, 106, 72), (176, 122, 84), (194, 139, 98), (212, 156, 114), (228, 174, 132), (241, 193, 155)]
SAND_PALE = [(190, 178, 158), (202, 190, 170), (214, 202, 182), (226, 214, 194), (238, 226, 206), (248, 238, 220)]


def strata(rnd, octaves):
    """Профиль слоёв: сумма 1D-шумов по высоте, одна и та же для всех столбцов, — пласты ложатся горизонтально."""
    total = [0.0] * SIZE
    norm = 0.0
    for period, weight in octaves:
        lat = [rnd.random() for _ in range(period)]
        step = SIZE / period
        for y in range(SIZE):
            fy = y / step
            iy, ty = int(fy), _smooth(fy - int(fy))
            a, b = lat[iy % period], lat[(iy + 1) % period]
            total[y] += (a + (b - a) * ty) * weight
        norm += weight
    return [v / norm for v in total]


def bedded(seed, palette, octaves=((2, 0.5), (4, 0.5)), cloud=(2, 4), grain=0.45, grit=0.0, seams=0, seam_shift=2,
           slants=0, warp=0, speckles=0, flecks=0):
    """Слоистая порода (песчаник, сланец): горизонтальные пласты (профиль strata, слегка волнистые — warp),
    мелкое зерно кусками (grain) и отдельными пикселями (grit), тёмные швы между пластами, наклонные пласты
    (slants), вкрапления (speckles) и светлые блёстки слюды (flecks)."""
    rnd = random.Random(seed)
    prof = strata(rnd, list(octaves))
    field = fbm([(8, 0.6), (4, 0.4)], rnd)
    steps = len(palette) - 1
    lo, hi = cloud
    warp_y = [[0] * SIZE for _ in range(SIZE)]
    if warp:
        wobble = fbm([(2, 0.5), (4, 0.5)], random.Random(seed + 5))
        for y in range(SIZE):
            for x in range(SIZE):
                warp_y[y][x] = round((wobble[y][x] - 0.5) * 2 * warp)
    base = [[0] * SIZE for _ in range(SIZE)]
    for y in range(SIZE):
        for x in range(SIZE):
            p = prof[(y + warp_y[y][x]) % SIZE]
            idx = lo + int(round(p * (hi - lo)))
            if rnd.random() < grain:
                d = 1 if field[y][x] > 0.58 else -1 if field[y][x] < 0.42 else 0
                idx += d
            if grit and rnd.random() < grit:
                idx += rnd.choice((-1, 1))  # отдельные песчинки
            base[y][x] = max(0, min(steps, idx))
    seam_rows = set(rnd.sample(range(SIZE), min(seams, SIZE))) if seams else set()
    slant_px = set()
    for _ in range(slants):
        x0, y0 = rnd.randrange(SIZE - 4), rnd.randrange(SIZE)
        dy = rnd.choice((-1, 1))
        for i in range(rnd.randint(5, 9)):
            slant_px.add(((x0 + i) % SIZE, (y0 + dy * i) % SIZE))
    img = Image.new("RGBA", (SIZE, SIZE))
    for y in range(SIZE):
        for x in range(SIZE):
            idx = base[y][x]
            dy = warp_y[y][x]
            if (x, y) in slant_px:
                idx -= seam_shift  # наклонный пласт
            elif (y - dy) % SIZE in seam_rows:
                idx -= seam_shift
            elif (y - dy - 1) % SIZE in seam_rows:
                idx += 1  # светлая кромка над швом
            img.putpixel((x, y), palette[max(0, min(steps, idx))] + (255,))
    for _ in range(speckles):
        x, y = rnd.randrange(SIZE), rnd.randrange(SIZE)
        img.putpixel((x, y), palette[max(0, base[y][x] - 2)] + (255,))
    for _ in range(flecks):
        x, y = rnd.randrange(SIZE), rnd.randrange(SIZE)
        for i in range(rnd.randint(1, 3)):
            img.putpixel(((x + i) % SIZE, y), palette[min(steps, base[y][(x + i) % SIZE] + 2)] + (255,))
    return img


def sandstone_variants():
    """9 вариантов песчаника: 1–3 ванильный стиль (горизонтальные пласты и зерно), 4–6 крупные пласты (TFC),
    7–9 перекраска прежней текстуры (её рисунок из scripts/templates/sandstone.png)."""
    soft = dict(palette=SAND, octaves=((2, 0.5), (4, 0.5)), cloud=(3, 5), grain=0.45, seams=1, seam_shift=1, warp=1)
    big = dict(palette=SAND_STRONG, octaves=((2, 0.7), (4, 0.3)), cloud=(1, 4), grain=0.35, seams=1, seam_shift=1,
               slants=1, warp=1)
    patchy = {**big, "palette": SAND, "octaves": ((2, 0.6), (4, 0.4)), "speckles": 10}
    old = Image.open(os.path.join(HERE, "templates", "sandstone.png")).convert("RGBA")
    return [
        ("1. слои и зерно", bedded(31, **soft)),
        ("2. тонкие слои", bedded(32, **{**soft, "octaves": ((4, 0.6), (8, 0.4)), "seams": 2, "grain": 0.5})),
        ("3. ровный, как ванильный",
         bedded(33, **{**soft, "seams": 0, "grain": 0.3, "warp": 0, "speckles": 6})),
        ("4. крупные пласты (TFC)", bedded(41, **big)),
        ("5. пласты, сильный контраст", bedded(42, **{**big, "cloud": (0, 4), "slants": 2})),
        ("6. пласты и вкрапления", bedded(43, **patchy)),
        ("7. прежняя: тёплый (оранжевый)", recolor(old, SAND_ORANGE)),
        ("8. прежняя: светлый", recolor(old, SAND_PALE)),
        ("9. прежняя: контрастнее", recolor(old, SAND_STRONG, contrast=1.5)),
        ("10. чуть грубее",
         bedded(44, **{**patchy, "grain": 0.5, "speckles": 12, "flecks": 10})),
        ("11. заметно грубее",
         bedded(45, **{**patchy, "grain": 0.6, "grit": 0.15, "speckles": 18, "flecks": 12})),
        ("12. сильно грубее",
         bedded(46, **{**patchy, "cloud": (0, 4), "grain": 0.7, "grit": 0.3, "speckles": 26})),
    ]


# --- сланец -------------------------------------------------------------------------------------------------------------

SHALE = [(56, 60, 68), (70, 74, 82), (84, 88, 96), (98, 102, 110), (112, 116, 124), (126, 130, 138)]
SHALE_STRONG = [(44, 48, 54), (58, 62, 69), (72, 76, 84), (90, 94, 102), (110, 114, 122), (134, 138, 146)]
SHALE_BLUE = [(44, 52, 68), (56, 64, 82), (70, 78, 96), (86, 94, 112), (104, 112, 130), (124, 132, 150)]
SHALE_BROWN = [(56, 50, 46), (70, 62, 56), (86, 76, 68), (102, 92, 82), (120, 108, 96), (140, 126, 112)]


def aniso_noise(period_x, period_y, rnd):
    """Тайлящийся шум с разными периодами по осям: period_x < period_y растягивает пятна по горизонтали."""
    lat = [[rnd.random() for _ in range(period_x)] for _ in range(period_y)]
    out = [[0.0] * SIZE for _ in range(SIZE)]
    sx, sy = SIZE / period_x, SIZE / period_y
    for y in range(SIZE):
        fy = y / sy
        iy, ty = int(fy), _smooth(fy - int(fy))
        y0, y1 = iy % period_y, (iy + 1) % period_y
        for x in range(SIZE):
            fx = x / sx
            ix, tx = int(fx), _smooth(fx - int(fx))
            x0, x1 = ix % period_x, (ix + 1) % period_x
            top = lat[y0][x0] + (lat[y0][x1] - lat[y0][x0]) * tx
            bot = lat[y1][x0] + (lat[y1][x1] - lat[y1][x0]) * tx
            out[y][x] = top + (bot - top) * ty
    return out


def aniso_fbm(octaves, rnd):
    total = [[0.0] * SIZE for _ in range(SIZE)]
    norm = 0.0
    for (px, py), weight in octaves:
        n = aniso_noise(px, py, rnd)
        for y in range(SIZE):
            row, add = total[y], n[y]
            for x in range(SIZE):
                row[x] += add[x] * weight
        norm += weight
    for y in range(SIZE):
        for x in range(SIZE):
            total[y][x] /= norm
    return total


def shale(seed, palette, octaves=(((4, 8), 0.6), ((2, 4), 0.4)), cloud=(2, 4), grain=0.4, seams=2, seam_shift=2,
          flecks=0, speckles=0):
    """Сланец: пятна, вытянутые вдоль слоёв (анизотропный шум), редкие тонкие швы, блёстки слюды и сколы."""
    rnd = random.Random(seed)
    field = aniso_fbm(list(octaves), rnd)
    steps = len(palette) - 1
    lo, hi = cloud
    base = [[0] * SIZE for _ in range(SIZE)]
    for y in range(SIZE):
        for x in range(SIZE):
            idx = lo + int(round(field[y][x] * (hi - lo)))
            if rnd.random() < grain:
                idx += rnd.choice((-1, 1))
            base[y][x] = max(0, min(steps, idx))
    seam_rows = set(rnd.sample(range(SIZE), min(seams, SIZE))) if seams else set()
    img = Image.new("RGBA", (SIZE, SIZE))
    for y in range(SIZE):
        for x in range(SIZE):
            idx = base[y][x]
            if y in seam_rows:
                idx -= seam_shift
            elif (y - 1) % SIZE in seam_rows:
                idx += 1  # светлая кромка над швом
            img.putpixel((x, y), palette[max(0, min(steps, idx))] + (255,))
    for _ in range(speckles):
        x, y = rnd.randrange(SIZE), rnd.randrange(SIZE)
        img.putpixel((x, y), palette[max(0, base[y][x] - 2)] + (255,))
    for _ in range(flecks):
        x, y = rnd.randrange(SIZE), rnd.randrange(SIZE)
        for i in range(rnd.randint(1, 3)):
            xi = (x + i) % SIZE
            img.putpixel((xi, y), palette[min(steps, base[y][xi] + 2)] + (255,))
    return img


def shale_variants():
    """9 вариантов сланца: 1–3 ванильный стиль (вытянутые вдоль слоёв пятна, блёстки слюды), 4–6 крупные слойки
    (TFC), 7–9 перекраска прежней текстуры (её рисунок из scripts/templates/shale.png)."""
    soft = dict(palette=SHALE, octaves=(((4, 8), 0.6), ((2, 4), 0.4)), cloud=(2, 4), grain=0.25, seams=2, flecks=4)
    big = dict(palette=SHALE_STRONG, octaves=(((2, 4), 0.6), ((4, 8), 0.4)), cloud=(1, 4), grain=0.25, seams=1,
               flecks=4)
    old = Image.open(os.path.join(HERE, "templates", "shale.png")).convert("RGBA")
    return [
        ("1. слоистая рябь", shale(51, **soft)),
        ("2. слюда", shale(52, **{**soft, "flecks": 12, "grain": 0.35})),
        ("3. ровный сланец", shale(53, **{**soft, "cloud": (3, 4), "seams": 0, "flecks": 2})),
        ("4. крупные слойки (TFC)", shale(61, **big)),
        ("5. контрастные слойки", shale(62, **{**big, "cloud": (0, 4), "seams": 2, "flecks": 6})),
        ("6. слойки и сколы", shale(63, **{**big, "palette": SHALE, "speckles": 8, "flecks": 10})),
        ("7. прежняя: холоднее (синий)", recolor(old, SHALE_BLUE)),
        ("8. прежняя: теплее (коричневый)", recolor(old, SHALE_BROWN)),
        ("9. прежняя: контрастнее", recolor(old, SHALE_STRONG, contrast=1.5)),
        ("10. прежняя: сглаженная мягче", mix(old, smooth(old), 0.65)),
    ]


# --- мел ----------------------------------------------------------------------------------------------------------------

CHALK = [(206, 205, 198), (217, 216, 209), (227, 226, 220), (236, 235, 230), (244, 243, 239), (251, 250, 247)]
CHALK_STRONG = [(192, 191, 184), (205, 204, 197), (218, 217, 210), (231, 230, 224), (242, 241, 236), (252, 251, 248)]
CHALK_WARM = [(208, 201, 186), (219, 212, 197), (230, 223, 209), (240, 233, 220), (247, 241, 231), (253, 248, 241)]
CHALK_GRAY = [(198, 198, 198), (210, 210, 210), (222, 222, 221), (233, 233, 232), (243, 243, 242), (251, 251, 250)]


def chalk_variants():
    """9 вариантов мела: 1–3 ванильный стиль (ровный, крапины, прослойки), 4–6 пятна крепкого мела (TFC),
    7–9 перекраска прежней текстуры (её рисунок из scripts/templates/chalk.png)."""
    none = (0, (1, 1))
    soft = dict(palette=CHALK, cloud=(3, 5), octaves=((8, 0.5), (4, 0.4), (2, 0.1)), veins=none, grain=0.35)
    patchy = dict(palette=CHALK_STRONG, cloud=(4, 5), octaves=((2, 0.6), (4, 0.4)), veins=none, grain=0.2,
                  patches=(0.7, 2))
    old = Image.open(os.path.join(HERE, "templates", "chalk.png")).convert("RGBA")
    return [
        ("1. ровный мел", marble(71, **soft, speckles=4)),
        ("2. мел с крапинами", marble(72, **{**soft, "grain": 0.2}, speckles=14)),
        ("3. мел с прослойками",
         bedded(73, palette=CHALK, octaves=((2, 0.5), (4, 0.5)), cloud=(3, 5), grain=0.35, seams=1, seam_shift=1,
                warp=1)),
        ("4. пятна крепкого мела (TFC)", marble(81, **patchy)),
        ("5. пятна, контраст", marble(82, **{**patchy, "patches": (0.6, 3)})),
        ("6. пятна и крапины", marble(83, **{**patchy, "patches": (0.65, 2), "speckles": 12})),
        ("7. прежняя: тёплая (кремовая)", recolor(old, CHALK_WARM)),
        ("8. прежняя: серая", recolor(old, CHALK_GRAY)),
        ("9. прежняя: контрастнее", recolor(old, CHALK_STRONG, contrast=1.5)),
    ]


# --- превью -------------------------------------------------------------------------------------------------------------

def font(size):
    for p in ("C:/Windows/Fonts/segoeui.ttf", "C:/Windows/Fonts/arial.ttf"):
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()


def preview(variants, out, tile=5, columns=3, first=None):
    """Превью: каждый вариант 2×2 плиткой (как стена) плюс одна плитка крупно, подпись под клеткой.
    first=(подпись, картинка) — дополнительная клетка первой (текущая текстура «было»), на выбор не влияет."""
    items = ([(first[0], first[1])] if first else []) + list(variants)
    cell, small, pad, label_h = SIZE * 2 * tile, SIZE * tile, 12, 24
    f = font(15)
    text_w = max(f.getbbox(name)[2] for name, _ in items)
    cell_w = max(cell + 6 + small, text_w + 8)
    rows = (len(items) + columns - 1) // columns
    sheet = Image.new("RGBA", (pad + columns * (cell_w + pad), pad + rows * (cell + label_h + pad)), (44, 44, 44, 255))
    d = ImageDraw.Draw(sheet)
    for i, (name, img) in enumerate(items):
        cx, cy = i % columns, i // columns
        x = pad + cx * (cell_w + pad)
        y = pad + cy * (cell + label_h + pad)
        wall = Image.new("RGBA", (SIZE * 2, SIZE * 2))
        for ty in range(2):
            for tx in range(2):
                wall.alpha_composite(img, (tx * SIZE, ty * SIZE))
        sheet.alpha_composite(wall.resize((cell, cell), Image.NEAREST), (x, y))
        sheet.alpha_composite(img.resize((small, small), Image.NEAREST), (x + cell + 6, y))
        d.text((x, y + cell + 4), name, font=f, fill=(235, 235, 235, 255))
    os.makedirs(os.path.dirname(out), exist_ok=True)
    sheet.save(out)
    print(out, sheet.size)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--rock", choices=("marble", "sandstone", "shale", "chalk"), default="marble")
    ap.add_argument("--preview", action="store_true")
    ap.add_argument("--out", default=None)
    ap.add_argument("--pick", type=int)
    args = ap.parse_args()
    variants = {"marble": marble_variants, "sandstone": sandstone_variants, "shale": shale_variants,
                "chalk": chalk_variants}[args.rock]()
    if args.preview:
        current = Image.open(os.path.join(TEX, f"{args.rock}.png")).convert("RGBA")
        out = args.out or os.path.join(TMP, f"{args.rock}_variants.png")
        preview(variants, out, first=("сейчас (в моде)", current))
    if args.pick:
        name, img = variants[args.pick - 1]
        img.save(os.path.join(TEX, f"{args.rock}.png"))
        print(f"{args.rock}.png <-", name)


if __name__ == "__main__":
    main()
