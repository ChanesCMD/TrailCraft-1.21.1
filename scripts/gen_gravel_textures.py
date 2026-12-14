"""
Текстуры гравия пород TrailCraft: 8 вариантов на каждую породу — 4 на основе ванильного гравия, 4 на основе гравия TFC.

Цвета берутся только из текстуры самой породы: пиксели породы сортируются по яркости, из них получается палитра
(у ванильных вариантов 8 тонов, у TFC — столько же, сколько у исходной текстуры TFC, обычно 5–6). Исходный рисунок
гравия сохраняется: его тона по порядку яркости заменяются тонами породы. Варианты:
  1–4 (ванильные): 1 — как есть, 2 — мягче, 3 — контрастнее, 4 — четыре тона;
  5–8 (TFC):       5 — как есть, 6 — мягче, 7 — контрастнее, 8 — четыре тона.
У TFC в 1.21.x гравий — та же раскладка, что у ванильного, но перекрашенная в цвет породы; поэтому TFC-варианты
отличаются числом тонов и приглушённостью, а не отдельным рисунком. Для серого гранита берётся гравий TFC granite,
для песчаника — TFC claystone.

Исходники — в scripts/templates/gravel/: vanilla.png (ванильный гравий) и tfc/<порода>.png (гравий TFC).
Соответствие породы TrailCraft исходнику TFC — TFC_DONOR.

Превью (листы «сейчас / порода / варианты»):  python scripts/gen_gravel_textures.py --preview
  чтобы не показывать автору старую картинку из кеша, задать новое имя:  --out build/tmp/gravel_variants_<версия>
Выбранный вариант:  python scripts/gen_gravel_textures.py --pick <1..8> [--rock <порода>]
  без --rock вариант ставится всем породам; файл пишется в textures/block/<порода>_gravel.png.
"""
import argparse
import os

from PIL import Image, ImageDraw, ImageFont

from gen_create_compat import rock_image

NS = "trailcraft"
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, "..", "src", "main", "resources")
TEX = os.path.join(ROOT, "assets", NS, "textures", "block")
TEMPLATES = os.path.join(HERE, "templates", "gravel")
TMP = os.path.join(HERE, "..", "build", "tmp")
ROCKS = ["andesite", "basalt", "chalk", "diorite", "dolomite", "gabbro", "granite", "gray_granite", "limestone",
         "marble", "sandstone", "shale"]
TFC_DONOR = {"andesite": "andesite", "basalt": "basalt", "chalk": "chalk", "diorite": "diorite",
             "dolomite": "dolomite", "gabbro": "gabbro", "granite": "granite", "gray_granite": "granite",
             "limestone": "limestone", "marble": "marble", "sandstone": "claystone", "shale": "shale"}
# (исходник, подпись на превью, режим перекладки тонов)
VANILLA_VARIANTS = [("vanilla", "как есть", "natural"), ("vanilla", "мягче", "soft"),
                    ("vanilla", "контрастнее", "contrast"), ("vanilla", "4 тона", "few")]
TFC_VARIANTS = [("tfc", "как есть", "natural"), ("tfc", "мягче", "soft"),
                ("tfc", "контрастнее", "contrast"), ("tfc", "4 тона", "few")]
VARIANTS = VANILLA_VARIANTS + TFC_VARIANTS


def lum(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def resample(colors, n):
    """Палитра из n тонов по отсортированным цветам породы (между соседними цветами — плавный переход)."""
    if len(colors) == 1:
        return [colors[0]] * n
    out = []
    for i in range(n):
        t = i * (len(colors) - 1) / (n - 1)
        a = int(t)
        b = min(a + 1, len(colors) - 1)
        f = t - a
        out.append(tuple(round(colors[a][j] * (1 - f) + colors[b][j] * f) for j in range(3)))
    return out


def palette(rock, n):
    colors = sorted(set(rock_image(rock).convert("RGB").get_flattened_data()), key=lum)
    return resample(colors, n)


def source(kind, rock):
    if kind == "vanilla":
        return Image.open(os.path.join(TEMPLATES, "vanilla.png")).convert("RGB")
    return Image.open(os.path.join(TEMPLATES, "tfc", f"{TFC_DONOR[rock]}.png")).convert("RGB")


def texture(rock, variant):
    """Текстура варианта: тона исходника по яркости заменяются тонами породы (то же расположение камней)."""
    kind, _, mode = VARIANTS[variant - 1]
    img = source(kind, rock)
    colors = sorted(set(img.get_flattened_data()), key=lum)
    rank = {c: i for i, c in enumerate(colors)}
    tone_count = len(colors)
    if kind == "vanilla":
        pal = palette(rock, 4 if mode == "few" else 8)
    else:
        pal = palette(rock, 4 if mode == "few" else tone_count)
    m = len(pal)
    out = Image.new("RGB", (16, 16))
    for y in range(16):
        for x in range(16):
            t = rank[img.getpixel((x, y))] / (tone_count - 1) if tone_count > 1 else 0.5
            if mode == "soft":
                t = 0.5 + (t - 0.5) * 0.72
            elif mode == "contrast":
                t = 0.5 + (t - 0.5) * 1.28
            out.putpixel((x, y), pal[round(max(0.0, min(1.0, t)) * (m - 1))])
    return out


def font(size):
    for p in ("C:/Windows/Fonts/segoeui.ttf", "C:/Windows/Fonts/arial.ttf"):
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()


def wall(img, scale):
    """2×2 плитки, как стена из гравия."""
    out = Image.new("RGB", (32, 32))
    for ty in range(2):
        for tx in range(2):
            out.paste(img, (tx * 16, ty * 16))
    return out.resize((scale, scale), Image.NEAREST)


def preview(prefix):
    cell, pad, top = 128, 8, 26
    head_font, name_font = font(14), font(14)
    for kind, variants, prefix_ru in (("vanilla", VANILLA_VARIANTS, "В"), ("tfc", TFC_VARIANTS, "Т")):
        cols = ["сейчас", "порода"] + [f"{prefix_ru}{i + 1} {variants[i][1]}" for i in range(4)]
        sheet = Image.new("RGB", (150 + len(cols) * (cell + pad),
                                   top + len(ROCKS) * (cell + pad)), (48, 48, 48))
        draw = ImageDraw.Draw(sheet)
        for j, name in enumerate(cols):
            x = 150 + j * (cell + pad)
            draw.text((x + 2, 5), name, font=head_font, fill=(242, 242, 242))
        for i, rock in enumerate(ROCKS):
            y = top + i * (cell + pad)
            cells = [Image.open(os.path.join(TEX, f"{rock}_gravel.png")).convert("RGB"),
                     rock_image(rock).convert("RGB")]
            cells += [texture(rock, n) for n in range(1 if kind == "vanilla" else 5,
                                                       5 if kind == "vanilla" else 9)]
            for j, img in enumerate(cells):
                sheet.paste(wall(img, cell), (150 + j * (cell + pad), y))
            draw.text((8, y + cell // 2 - 8), rock, font=name_font, fill=(242, 242, 242))
        out = f"{prefix}_{'vanilla' if kind == 'vanilla' else 'tfc'}.png"
        sheet.save(out)
        print(out, sheet.size)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--preview", action="store_true")
    ap.add_argument("--out", default=os.path.join(TMP, "gravel_variants"))
    ap.add_argument("--pick", type=int, choices=range(1, 9))
    ap.add_argument("--rock", choices=ROCKS)
    args = ap.parse_args()
    if args.pick:
        for rock in (args.rock,) if args.rock else ROCKS:
            texture(rock, args.pick).save(os.path.join(TEX, f"{rock}_gravel.png"))
            print(f"{rock}_gravel.png <- вариант {args.pick} ({VARIANTS[args.pick - 1][1]})")
    if args.preview:
        preview(args.out)


if __name__ == "__main__":
    main()
