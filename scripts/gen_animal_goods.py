"""
Шкура и кожа, мех, шерсть, жир, сухожилие, кишки, куриное яйцо: текстуры, модификаторы лута, рецепты, переводы
и превью docs/textures/animal_goods.png.

Запуск из корня проекта:  python scripts/gen_animal_goods.py   (нужен Pillow; ванильные текстуры — из jar клиента
в кэше Gradle)

Сырая шкура падает с животных вместо ванильной кожи (модификатор лута leather.json, как перо и кость), выскабливается
ножом (нож остаётся, теряет прочность — item/KnifeItem) и дубится в бочке с танином — своя кожа (c:leathers без
ванильной; танин и бочка — scripts/gen_fluids.py, block/entity/WaterBarrelBlockEntity). Курица несёт своё яйцо (TrailBird; ванильное в луте — тоже своё,
egg.json), c:eggs. Яблоко и яблоня — scripts/gen_fruit_trees.py.
Новые дропы (лут — scripts/gen_animals.py): шерсть (стрижка живой овцы), шерстяная шкура (овца и коза —
с неё ножницами или ножом срезают шерсть, остаётся сырая шкура; item/WoollyHideItem), мех пушного зверя, жир, сухожилие
и кишки. Шерсть — 4 в блок и обратно; сухожилие и кишки — в нить, жир с нитью — в свечи.
Текстуры: шкуры, кожа и мех — ванильные кожа и шкурка кролика в своих цветах; жир — ванильный шарик слизи, сухожилие —
ванильная нить, шерсть и кишки нарисованы здесь; яйцо — рыжеватое.
"""
import colorsys
import json
import math
import os
import zipfile
from io import BytesIO

from PIL import Image, ImageDraw

from gen_create_compat import find_jar, recolor

NS = "trailcraft"
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, "..", "src", "main", "resources")
TEX = os.path.join(ROOT, "assets", NS, "textures")
DOCS = os.path.join(HERE, "..", "docs", "textures")
RAW_HIDE = [(50, 34, 24), (78, 56, 38), (104, 78, 54), (128, 100, 72), (150, 124, 94), (176, 152, 122)]
SCRAPED_HIDE = [(96, 70, 56), (138, 104, 86), (176, 140, 118), (204, 172, 148), (226, 200, 176), (242, 224, 204)]
# Новые дропы с животных (gen_animals.py): шкура уже есть, это мех, шерсть, жир, сухожилие и кишки.
FUR = [(48, 32, 22), (92, 62, 40), (128, 88, 56), (166, 124, 84), (202, 164, 122)]
WOOL = [(110, 96, 70), (176, 160, 128), (214, 202, 172), (238, 230, 206), (252, 248, 236)]
FAT = [(116, 100, 68), (186, 170, 126), (222, 208, 164), (242, 232, 196), (255, 250, 226)]
SINEW = [(80, 66, 46), (150, 128, 94), (188, 168, 130), (218, 202, 166), (240, 230, 202)]
GUTS = [(84, 36, 42), (138, 62, 68), (182, 92, 98), (214, 130, 134), (238, 174, 172)]

LANG = {
    "item.trailcraft.raw_hide": ("Сырая шкура", "Raw Hide"),
    "tooltip.trailcraft.raw_hide": ("С ножом в другой руке ПКМ — оскоблить", "Right-click with a knife in the other hand to scrape"),
    "item.trailcraft.woolly_hide": ("Шерстяная шкура", "Woolly Hide"),
    "tooltip.trailcraft.woolly_hide": ("ПКМ ножницами или ножом — срезать шерсть",
                                       "Right-click with shears or a knife to cut the wool"),
    "item.trailcraft.scraped_hide": ("Выскобленная шкура", "Scraped Hide"),
    "item.trailcraft.leather": ("Кожа", "Leather"),
    "item.trailcraft.small_raw_hide": ("Мелкая сырая шкура", "Small Raw Hide"),
    "item.trailcraft.small_scraped_hide": ("Мелкая выскобленная шкура", "Small Scraped Hide"),
    "item.trailcraft.small_leather": ("Мелкая кожа", "Small Leather"),
    "item.trailcraft.wool": ("Шерсть", "Wool"),
    "item.trailcraft.fur": ("Мех", "Fur"),
    "item.trailcraft.fat": ("Жир", "Fat"),
    "item.trailcraft.sinew": ("Сухожилие", "Sinew"),
    "item.trailcraft.guts": ("Кишки", "Guts"),
    "gui.trailcraft.hide_scraping": ("Оскобление шкуры", "Scraping the Hide"),
    "gui.trailcraft.hide_scraping.hint": ("Снимай мездру, не режь шкуру", "Scrape the flesh, don't cut the hide"),
    "gui.trailcraft.hide_scraping.controls": ("ЛКМ — скоблить, Shift — шире", "LMB — scrape, Shift — wider"),
    "gui.trailcraft.hide_scraping.progress": ("Снято: %s%%", "Scraped: %s%%"),
    "gui.trailcraft.hide_scraping.cuts": ("Порезы: %s", "Cuts: %s"),
    "gui.trailcraft.hide_scraping.perfect": ("Без порезов — жир впридачу", "No cuts — extra fat"),
    "gui.trailcraft.hide_scraping.damaged": ("С порезами — жира нет", "Cut — no fat"),
    "gui.trailcraft.hide_scraping.done": ("Готово — ЛКМ или пробел", "Done — LMB or Space"),
    "item.trailcraft.egg": ("Яйцо", "Egg"),
}


def path(rel):
    return os.path.join(ROOT, *rel.split("/"))


def read(rel, default):
    try:
        with open(path(rel), encoding="utf-8") as f:
            return json.load(f)
    except FileNotFoundError:
        return default


def write(rel, data):
    p = path(rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write("\n")


def hsv_map(img, fn):
    img = img.convert("RGBA")
    out = Image.new("RGBA", img.size)
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = img.getpixel((x, y))
            if a:
                h, s, v = fn(*colorsys.rgb_to_hsv(r / 255, g / 255, b / 255))
                r, g, b = colorsys.hsv_to_rgb(h % 1.0, max(0, min(1, s)), max(0, min(1, v)))
                out.putpixel((x, y), (round(r * 255), round(g * 255), round(b * 255), a))
    return out


def palette_of(img):
    colors = {p[:3] for p in img.convert("RGBA").getdata() if p[3]}
    return sorted(colors, key=lambda c: 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2])


def recolor_from(img, palette):
    img = img.convert("RGBA")
    px = img.load()
    levels = [0.299 * px[x, y][0] + 0.587 * px[x, y][1] + 0.114 * px[x, y][2]
              for y in range(img.height) for x in range(img.width) if px[x, y][3]]
    lo, hi = min(levels), max(levels)
    colors = sorted(palette, key=lambda c: 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2])
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if not a:
                continue
            lum = 0.299 * r + 0.587 * g + 0.114 * b
            rank = 0 if hi == lo else round((lum - lo) / (hi - lo) * (len(colors) - 1))
            c = colors[max(0, min(len(colors) - 1, rank))]
            px[x, y] = (c[0], c[1], c[2], a)
    return img


def outline(img, color):
    """Обводка непрозрачного силуэта в 1 пиксель снаружи (как у шкур и остальных предметов)."""
    px = img.load()
    add = []
    for y in range(16):
        for x in range(16):
            if px[x, y][3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < 16 and 0 <= ny < 16 and px[nx, ny][3]:
                    add.append((x, y))
                    break
    for x, y in add:
        px[x, y] = color
    return img


def wool_icon():
    """Шерсть: облачко-прядь с рваным краем, завитками и бликами (как клубок шерсти, а не камень)."""
    mask = set()
    for cx, cy, r in ((4.2, 9.0, 2.7), (6.0, 6.2, 2.9), (9.2, 5.4, 2.9), (11.8, 7.2, 2.7),
                      (12.2, 10.2, 2.6), (9.4, 12.2, 2.7), (6.2, 12.0, 2.5), (3.8, 11.2, 2.2)):
        for y in range(16):
            for x in range(16):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                    mask.add((x, y))
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for x, y in mask:
        t = (x - 2) / 12.0 + (y - 4) / 12.0
        c = WOOL[3] if t < 0.7 else WOOL[2] if t < 1.25 else WOOL[1]
        px[x, y] = (*c, 255)
    for x, y in ((5, 7), (6, 8), (7, 9), (9, 7), (10, 8), (8, 11), (11, 10), (5, 11), (12, 8)):
        if (x, y) in mask:
            px[x, y] = (*WOOL[1], 255)
    for x, y in ((6, 6), (9, 6), (10, 7), (7, 10), (11, 9), (4, 9), (8, 12)):
        if (x, y) in mask:
            px[x, y] = (*WOOL[4], 255)
    return outline(img, (*WOOL[0], 255))


def guts_icon():
    """Кишки: восьмёрка из двух петель-трубок с бликом сверху и тенью снизу."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((2, 2, 10, 10), outline=(*GUTS[2], 255), width=2)
    d.ellipse((5, 5, 13, 13), outline=(*GUTS[2], 255), width=2)
    d.arc((2, 2, 10, 10), 180, 300, fill=(*GUTS[4], 255), width=1)
    d.arc((5, 5, 13, 13), 0, 120, fill=(*GUTS[4], 255), width=1)
    px = img.load()
    for y in range(16):
        for x in range(16):
            if px[x, y][3] and y > 10:
                px[x, y] = (*GUTS[1], 255)
    return outline(img, (*GUTS[0], 255))


def woolly_hide_icon(hide):
    """Шерстяная шкура: та же шкура, но верх (около двух третей) закрыт слоем шерсти с рваным краем и клочками."""
    img = hide.copy()
    px = img.load()

    def bound(x):
        return 7 + round(1.4 * math.sin(x / 1.7 + 0.6))

    for x in range(16):
        b = bound(x)
        for y in range(0, min(b + 1, 16)):
            if not px[x, y][3]:
                continue
            t = (y + (x % 4) * 0.4) / 11.0
            c = WOOL[4] if t < 0.4 else WOOL[3] if t < 0.7 else WOOL[2] if t < 1.0 else WOOL[1]
            px[x, y] = (*c, 255)
    for x, dy in ((4, 2), (8, 1), (12, 2), (5, 1)):  # клочки шерсти свисают на шкуру
        b = bound(x)
        for y in range(b + 1, b + 1 + dy):
            if 0 <= y < 16 and px[x, y][3]:
                px[x, y] = (*WOOL[2], 255)
    for x in range(16):  # тёмная кромка слоя
        b = bound(x)
        if 0 <= b < 16 and px[x, b][3]:
            px[x, b] = (*WOOL[1], 255)
    for x, y in ((4, 3), (6, 2), (9, 4), (12, 4), (5, 5), (10, 5), (7, 6), (3, 4), (13, 5)):
        if px[x, y][3]:
            px[x, y] = (*WOOL[4], 255)
    for x, y in ((5, 4), (8, 3), (11, 5), (3, 5), (12, 6), (6, 5)):
        if px[x, y][3]:
            px[x, y] = (*WOOL[2], 255)
    return img


def textures(client):
    vanilla = lambda name: Image.open(BytesIO(client.read(f"assets/minecraft/textures/item/{name}.png")))
    raw = recolor(vanilla("leather"), RAW_HIDE)
    scraped = recolor(vanilla("leather"), SCRAPED_HIDE)
    leather = hsv_map(vanilla("leather"), lambda h, s, v: (h - 0.015, min(1, s * 1.1), v * 0.9))
    rabbit = vanilla("rabbit_hide")
    items = {
        "raw_hide": raw,
        "woolly_hide": woolly_hide_icon(raw),
        "scraped_hide": scraped,
        "leather": leather,
        "small_raw_hide": recolor_from(rabbit, palette_of(raw)),
        "small_scraped_hide": recolor_from(rabbit, palette_of(scraped)),
        "small_leather": recolor_from(rabbit, palette_of(leather)),
        "wool": wool_icon(),
        "fur": recolor(rabbit, FUR),
        "fat": recolor(vanilla("slime_ball"), FAT),
        "sinew": recolor(vanilla("string"), SINEW),
        "guts": guts_icon(),
        "egg": hsv_map(vanilla("egg"), lambda h, s, v: (0.08, min(1, s + 0.22), v * 0.93)),
    }
    for name, img in items.items():
        img.save(os.path.join(TEX, "item", f"{name}.png"))
        write(f"assets/{NS}/models/item/{name}.json",
              {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{name}"}})
    return list(items.values())


def loot():
    mods = read("data/neoforge/loot_modifiers/global_loot_modifiers.json", {"replace": False, "entries": []})
    for name, vanilla, ours in (("leather", "minecraft:leather", f"{NS}:raw_hide"),
                                ("small_hide", "minecraft:rabbit_hide", f"{NS}:small_raw_hide"),
                                ("egg", "minecraft:egg", f"{NS}:egg")):
        write(f"data/{NS}/loot_modifiers/{name}.json",
              {"type": f"{NS}:replace_item", "conditions": [], "from": vanilla, "to": ours})
        if f"{NS}:{name}" not in mods["entries"]:
            mods["entries"].append(f"{NS}:{name}")
    write("data/neoforge/loot_modifiers/global_loot_modifiers.json", mods)


def recipes():
    # шерсть: 4 в блок и обратно (блок любой шерсти распускается в свою шерсть)
    write(f"data/{NS}/recipe/wool_block.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [{"item": f"{NS}:wool"}] * 4,
        "result": {"id": "minecraft:white_wool", "count": 1}})
    write(f"data/{NS}/recipe/wool_from_block.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [{"tag": "minecraft:wool"}],
        "result": {"id": f"{NS}:wool", "count": 4}})
    # жир, сухожилия и кишки — сразу в дело: свечи и нити
    write(f"data/{NS}/recipe/string_from_sinew.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [{"item": f"{NS}:sinew"}],
        "result": {"id": "minecraft:string", "count": 2}})
    write(f"data/{NS}/recipe/string_from_guts.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [{"item": f"{NS}:guts"}],
        "result": {"id": "minecraft:string", "count": 1}})
    write(f"data/{NS}/recipe/candles_from_fat.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [{"item": f"{NS}:fat"}] + [{"item": "minecraft:string"}] * 4,
        "result": {"id": "minecraft:candle", "count": 4}})


def lang():
    for code, k in (("ru_ru", 0), ("en_us", 1)):
        rel = f"assets/{NS}/lang/{code}.json"
        data = read(rel, {})
        for key, texts in LANG.items():
            data[key] = texts[k]
        write(rel, data)


def preview(images):
    scale, pad = 6, 6
    sheet = Image.new("RGBA", (pad + len(images) * (16 * scale + pad), 16 * scale + 2 * pad), (60, 60, 60, 255))
    for i, img in enumerate(images):
        sheet.alpha_composite(img.resize((16 * scale, 16 * scale), Image.NEAREST), (pad + i * (16 * scale + pad), pad))
    os.makedirs(DOCS, exist_ok=True)
    sheet.save(os.path.join(DOCS, "animal_goods.png"))


if __name__ == "__main__":
    client = zipfile.ZipFile(find_jar("minecraft_1.21.1_client.jar"))
    images = textures(client)
    loot()
    recipes()
    lang()
    preview(images)
    print("ok")
