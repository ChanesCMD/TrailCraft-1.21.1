"""
Литьё (как в TerraFirmaCraft; smelting/Mold.java, MoldItem, Molten, init/ModSmelting.java): сырые формы из слепка,
обжиг на костре в формы, головки инструментов из форм (медь и бронза), инструменты из головки и черенка; вид кувшина
с жидким металлом; щипцы для горячих форм/заготовок (две обработанные палки столбиком в сетке 2×2); свои перо и кость
(вместо ванильных: лут — loot/ReplaceItemModifier).

Пишет: модели, рецепты (крафт инструментов из головок заменяет прежний крафт из слитков у меди и бронзы), обжиг
на костре, переводы, текстуры (нужен Pillow): головки — текстура инструмента без черенка; формы — глиняная плитка
с углублением по силуэту головки (у формы слитка — прямоугольное), залитая — форма и поверх серый слой металла
(<форма>_mold_cast, в игре красится в цвет металла); превью —
docs/textures/casting.png.

Запуск из корня проекта:  python scripts/gen_casting.py   (после gen_smelting.py: берёт его кувшин и цвета глины)
"""
import json
import os

from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
RES = os.path.join(ROOT, "src", "main", "resources")
NS = "trailcraft"
TEX = os.path.join(RES, "assets", NS, "textures", "item")
DOCS = os.path.join(ROOT, "docs", "textures")

# Формы (Mold): id, ru (форма чего), en; у инструментов — головка: ru-существительное, его род, en
MOLDS = [
    ("ingot", "слитка", "Ingot", None),
    ("pickaxe", "кирки", "Pickaxe", ("головка кирки", "f", "Pickaxe Head")),
    ("axe", "топора", "Axe", ("головка топора", "f", "Axe Head")),
    ("shovel", "лопаты", "Shovel", ("головка лопаты", "f", "Shovel Head")),
    ("hoe", "тяпки", "Garden Hoe", ("головка тяпки", "f", "Garden Hoe Head")),
    ("knife", "ножа", "Knife", ("клинок ножа", "m", "Knife Blade")),
    ("spear", "копья", "Spear", ("наконечник копья", "m", "Spear Head")),
    ("saw", "пилы", "Saw", ("полотно пилы", "n", "Saw Blade")),
    ("sickle", "серпа", "Sickle", ("лезвие серпа", "n", "Sickle Blade")),
    ("scythe", "косы", "Scythe", ("лезвие косы", "n", "Scythe Blade")),
    ("cutters", "кусачек", "Cutters", ("губки кусачек", "p", "Cutter Jaws")),
    ("chisel", "зубила", "Chisel", ("головка зубила", "f", "Chisel Head")),
    ("hammer", "молотка", "Hammer", ("головка молотка", "f", "Hammer Head")),
    ("geological_hammer", "геологического молотка", "Geological Hammer",
     ("головка геологического молотка", "f", "Geological Hammer Head")),
]
# Материалы с головками инструментов (ModSmelting.HEAD_MATERIALS): прилагательное по родам, en. Медь и бронза
# отливаются в формы, у железа и стали головки пока без рецептов; кремнёвые — оббиваются кремнём о породу
# (smelting/FlintItem), только для FLINT_TOOLS
MATERIALS = {
    "copper": ({"f": "Медная", "m": "Медный", "n": "Медное", "p": "Медные"}, "Copper"),
    "bronze": ({"f": "Бронзовая", "m": "Бронзовый", "n": "Бронзовое", "p": "Бронзовые"}, "Bronze"),
    "iron": ({"f": "Железная", "m": "Железный", "n": "Железное", "p": "Железные"}, "Iron"),
    "steel": ({"f": "Стальная", "m": "Стальной", "n": "Стальное", "p": "Стальные"}, "Steel"),
    "flint": ({"f": "Кремнёвая", "m": "Кремнёвый", "n": "Кремнёвое", "p": "Кремнёвые"}, "Flint"),
}
FLINT_TOOLS = ["pickaxe", "axe", "shovel", "hoe", "knife", "spear"]
# У геологического молотка нет бронзовой головки: инструмент есть только из меди, железа и стали
MOLD_MATERIALS = {"geological_hammer": {"copper", "iron", "steel"}}
# Кремнёвая «лопата» — мотыга
FLINT_NOUNS = {"shovel": ("головка мотыги", "f", "Mattock Head")}
# Отливаются в формы (Mold.result) — только эти
CAST = ("copper", "bronze")


def tools(material):
    """Инструменты материала, у которых есть головка."""
    result = []
    for tool, _ru, _en, h in MOLDS:
        if not h:
            continue
        if material == "flint" and tool not in FLINT_TOOLS:
            continue
        if material not in MOLD_MATERIALS.get(tool, MATERIALS):
            continue
        result.append((tool, h))
    return result
# Инструмент из головки: копьё и коса — на длинной палке по диагонали, остальные — головка над обработанной палкой
LONG_HANDLE = {"spear", "scythe"}
# Металлы (Smelting.Metal): ru (название), ru (жидкий), en
METALS = {
    "copper": ("медь", "Жидкая медь", "Copper"),
    "tin": ("олово", "Жидкое олово", "Tin"),
    "zinc": ("цинк", "Жидкий цинк", "Zinc"),
    "bismuth": ("висмут", "Жидкий висмут", "Bismuth"),
    "lead": ("свинец", "Жидкий свинец", "Lead"),
    "gold": ("золото", "Жидкое золото", "Gold"),
    "tin_bronze": ("оловянная бронза", "Жидкая оловянная бронза", "Tin Bronze"),
    "bismuth_bronze": ("висмутовая бронза", "Жидкая висмутовая бронза", "Bismuth Bronze"),
    "brass": ("латунь", "Жидкая латунь", "Brass"),
}
LANG = {
    "tooltip.trailcraft.molten": ("%s, %s mB", "%s, %s mB"),
    "tooltip.trailcraft.molten.amount": ("%s mB", "%s mB"),
    "gui.trailcraft.jug.mold": ("Форма", "Mold"),
    "tooltip.trailcraft.mold.cast": ("Залито: %s", "Cast: %s"),
    "tooltip.trailcraft.mold.take": ("ПКМ — достать отливку; форма уцелеет с шансом 10%",
                                     "Right-click to take the casting out; the mold survives with a 10% chance"),
    "gui.trailcraft.jug.mold_mismatch": ("Эта форма не принимает этот металл", "This mold doesn't accept this metal"),
    "tooltip.trailcraft.mold.empty": ("Положить в слот формы в окне кувшина с жидким металлом",
                                      "Put into the mold slot of a jug with molten metal"),
    "item.trailcraft.tongs": ("Щипцы", "Tongs"),
    "tooltip.trailcraft.tongs": ("Держите в другой руке, чтобы брать горячие формы и заготовки; хватает на 5 минут",
                                 "Hold in the other hand to handle hot molds and blanks; lasts 5 minutes"),
    "tooltip.trailcraft.item_heat": ("Температура: %s °C", "Temperature: %s °C"),
    "tooltip.trailcraft.item_hot": ("Горячее — держать только щипцами", "Hot — handle with tongs only"),
    "gui.trailcraft.hot_tongs": ("Горячо! Нужны щипцы", "Too hot! Use tongs"),
    "gui.trailcraft.inventory_full": ("Инвентарь полон — отливка выпала на землю",
                                      "Inventory full — the casting dropped on the ground"),
    "item.trailcraft.feather": ("Перо", "Feather"),
    "item.trailcraft.bone": ("Кость", "Bone"),
    "gui.trailcraft.flint_knapping": ("Оббивка кремня", "Flint Knapping"),
    "gui.trailcraft.flint_knapping.hint": ("Выберите головку", "Choose a head"),
    "tooltip.trailcraft.flint": ("ПКМ по породе — оббить в головку инструмента",
                                 "Right-click a rock to knap a tool head"),
}

# Цвета черенка (обработанная палка) — их нет у головки
HANDLE = {(69, 48, 26), (107, 76, 40), (143, 106, 58), (184, 148, 90), (212, 176, 122)}
# Формы: сырая глина (как сырой кувшин) и обожжённая (как кувшин) — gen_smelting.RAW_CLAY, FIRED_JUG
RAW_CLAY = (160, 150, 140)
FIRED = (184, 102, 64)
# Застывший металл в залитой форме — отдельный серый слой (<форма>_mold_cast), игра красит его в цвет металла
# (Metal.color, client/ClientCasting): тень у верхнего и левого края, основной, искорки, блик у нижнего и правого
CAST_GRAYS = [120, 210, 238, 255]
# Цвета металлов — как Metal.color в smelting/Smelting.java (здесь — только для превью)
METAL_COLORS = {
    "copper": (232, 132, 84), "tin": (210, 214, 218), "zinc": (176, 190, 190), "bismuth": (200, 170, 190),
    "lead": (130, 138, 160), "gold": (248, 204, 74), "tin_bronze": (214, 160, 80),
    "bismuth_bronze": (190, 150, 100), "brass": (226, 190, 82),
}
# Жидкий металл в горлышке кувшина
MOLTEN_GLOW = [(255, 214, 90), (255, 160, 40), (226, 96, 24)]


def write(rel, data):
    p = os.path.join(RES, *rel.split("/"))
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write("\n")


def read(rel):
    with open(os.path.join(RES, *rel.split("/")), encoding="utf-8") as f:
        return json.load(f)


def shade(c, k):
    return tuple(max(0, min(255, round(v * k))) for v in c[:3]) + (255,)


# ---------- текстуры ----------

def load(name):
    return Image.open(os.path.join(TEX, name + ".png")).convert("RGBA")


def largest_part(pixels):
    """Самый большой связный (по 8 соседям) кусок множества пикселей: у копья отпадают торец и лишние точки."""
    left, best = set(pixels), set()
    while left:
        start = left.pop()
        part, stack = {start}, [start]
        while stack:
            x, y = stack.pop()
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1):
                    n = (x + dx, y + dy)
                    if n in left:
                        left.remove(n)
                        part.add(n)
                        stack.append(n)
        if len(part) > len(best):
            best = part
    return best


def centered(img, pixels):
    """Пиксели pixels из img, сдвинутые в середину 16×16."""
    xs, ys = [x for x, _ in pixels], [y for _, y in pixels]
    dx = (16 - (max(xs) - min(xs) + 1)) // 2 - min(xs)
    dy = (16 - (max(ys) - min(ys) + 1)) // 2 - min(ys)
    out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for x, y in pixels:
        out.putpixel((x + dx, y + dy), img.getpixel((x, y)))
    return out


def texture_name(material, tool):
    """Текстура инструмента: медный геологический молоток называется просто geological_hammer."""
    if tool == "geological_hammer" and material == "copper":
        return "geological_hammer"
    return f"{material}_{tool}"


def tool_id(material, tool):
    """id инструмента: у меди геологический молоток — geological_hammer, без приставки copper_."""
    if tool == "geological_hammer" and material == "copper":
        return f"{NS}:geological_hammer"
    return f"{NS}:{material}_{tool}"


def head(material, tool):
    """Головка: текстура инструмента без черенка, посередине."""
    img = load(texture_name(material, tool))
    # без черенка и без серых пикселей (обмотка и торец у копья)
    gray = material in ("iron", "steel")  # серые сами — серое у них не обмотка
    spread = lambda c: max(c[:3]) - min(c[:3])
    pixels = [(x, y) for y in range(16) for x in range(16)
              if img.getpixel((x, y))[3] and img.getpixel((x, y))[:3] not in HANDLE
              # у кремня черенок — ветка (бурая, с листьями), а сам кремень серый
              and (spread(img.getpixel((x, y))) <= 24 if material == "flint"
                   else gray or spread(img.getpixel((x, y))) > 8)]
    return centered(img, largest_part(pixels))


def mask(img):
    return {(x, y) for y in range(16) for x in range(16) if img.getpixel((x, y))[3]}


def mold(shape, clay):
    """Форма: глиняная плитка со скруглёнными углами, свет сверху слева; в ней углубление по силуэту shape."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    plate = {(x, y) for y in range(1, 15) for x in range(16)
             if not ((x in (0, 15)) and (y in (1, 14)))}
    for x, y in plate:
        k = 1.0
        if (x, y - 1) not in plate or (x - 1, y) not in plate:
            k = 1.15
        elif (x, y + 1) not in plate or (x + 1, y) not in plate:
            k = 0.72
        img.putpixel((x, y), shade(clay, k * (0.97 if (x * 7 + y * 3) % 5 == 0 else 1.0)))
    for x, y in shape & plate:
        # углубление: тень сверху и слева, дно темнее плитки, нижний и правый край светлее
        if (x, y - 1) not in shape or (x - 1, y) not in shape:
            k = 0.45
        elif (x, y + 1) not in shape or (x + 1, y) not in shape:
            k = 0.85
        else:
            k = 0.62
        img.putpixel((x, y), shade(clay, k))
    return img


def cast(shape):
    """Слой залитого металла: серый по силуэту углубления (в игре красится в цвет металла)."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for x, y in shape:
        if not (0 <= x < 16 and 1 <= y < 15):
            continue
        if (x, y - 1) not in shape or (x - 1, y) not in shape:
            g = CAST_GRAYS[0]
        elif (x, y + 1) not in shape or (x + 1, y) not in shape:
            g = CAST_GRAYS[3]
        else:
            g = CAST_GRAYS[2 if (x + 2 * y) % 5 == 0 else 1]
        img.putpixel((x, y), (g, g, g, 255))
    return img


def tinted(base, layer, color):
    """Как игра рисует залитую форму: слой металла, умноженный на цвет металла, поверх формы."""
    img = base.copy()
    for y in range(16):
        for x in range(16):
            c = layer.getpixel((x, y))
            if c[3]:
                img.putpixel((x, y), tuple(c[i] * color[i] // 255 for i in range(3)) + (255,))
    return img


# Углубление формы слитка: слиток сверху, стенки скошены (верх уже низа)
INGOT_SHAPE = {(x, y) for y in range(5, 11) for x in range(3 + (y == 5), 13 - (y == 5))}


def mold_shapes():
    """Силуэт углубления каждой формы: слиток — INGOT_SHAPE, инструменты — по медной головке."""
    shapes = {"ingot": INGOT_SHAPE}
    for tool, *_ in MOLDS[1:]:
        shapes[tool] = mask(head("copper", tool))
    return shapes


def molten_jug():
    """Кувшин с жидким металлом: тёмное горлышко (строка 2) светится расплавом."""
    img = load("jug")
    mouth = [x for x in range(16) if img.getpixel((x, 2))[3] and sum(img.getpixel((x, 2))[:3]) < 260]
    for i, x in enumerate(mouth):
        edge = i in (0, len(mouth) - 1)
        img.putpixel((x, 2), MOLTEN_GLOW[2 if edge else (i % 2)] + (255,))
    return img


def tongs():
    """Щипцы: две деревянные ручки сходятся к шарниру, внизу — прихваты для горячей формы/заготовки."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    outline, wood, light, bright = (38, 25, 14, 255), (107, 76, 40, 255), (143, 106, 58, 255), (184, 148, 90, 255)
    draw.line([(6, 2), (3, 13)], fill=outline, width=4)
    draw.line([(9, 2), (12, 13)], fill=outline, width=4)
    draw.line([(6, 2), (3, 13)], fill=wood, width=2)
    draw.line([(9, 2), (12, 13)], fill=wood, width=2)
    draw.line([(5, 4), (4, 9)], fill=light, width=1)
    draw.line([(10, 4), (11, 9)], fill=light, width=1)
    # шарнир и загнутые внутрь прихваты
    draw.rectangle((6, 1, 9, 3), fill=outline)
    draw.rectangle((7, 2, 8, 2), fill=bright)
    draw.line([(3, 13), (5, 12)], fill=wood, width=2)
    draw.line([(12, 13), (10, 12)], fill=wood, width=2)
    draw.point((3, 14), fill=bright)
    draw.point((12, 14), fill=bright)
    return img


def textures():
    out = {}
    for material in MATERIALS:
        for tool, _h in tools(material):
            out[f"{material}_{tool}_head"] = head(material, tool)
    for tool, shape in mold_shapes().items():
        out[f"unfired_{tool}_mold"] = mold(shape, RAW_CLAY)
        out[f"{tool}_mold"] = mold(shape, FIRED)
        out[f"{tool}_mold_cast"] = cast(shape)
    out["jug_molten"] = molten_jug()
    for name, img in out.items():
        img.save(os.path.join(TEX, name + ".png"))
    tongs().save(os.path.join(TEX, "tongs.png"))
    preview(out)


def preview(out):
    """Превью ×6 на сером фоне: формы (сырая, обожжённая, залитая медью и бронзой), головки, форма слитка со всеми
    металлами, кувшин с жидким металлом и обычный."""
    def filled(tool, metal):
        return tinted(out[f"{tool}_mold"], out[f"{tool}_mold_cast"], METAL_COLORS[metal])

    rows = [[out[f"unfired_{t}_mold"], out[f"{t}_mold"], filled(t, "copper"), filled(t, "tin_bronze")]
            for t, *_ in MOLDS]
    rows += [[out[f"{m}_{t}_head"] for t, _h in tools(m)] for m in MATERIALS]
    rows.append([filled("ingot", metal) for metal in METAL_COLORS])
    rows.append([out["jug_molten"], load("jug")])
    scale, pad = 6, 6
    cell = 16 * scale + pad
    # формы — по две четвёрки в ряд
    lines = [rows[i] + rows[i + 1] if i + 1 < len(MOLDS) else rows[i] for i in range(0, len(MOLDS), 2)]
    lines += rows[len(MOLDS):]
    sheet = Image.new("RGBA", (max(len(r) for r in lines) * cell + pad, len(lines) * cell + pad), (60, 60, 60, 255))
    for i, row in enumerate(lines):
        for j, img in enumerate(row):
            big = img.resize((16 * scale, 16 * scale), Image.NEAREST)
            sheet.paste(big, (pad + j * cell, pad + i * cell), big)
    os.makedirs(DOCS, exist_ok=True)
    sheet.save(os.path.join(DOCS, "casting.png"))


# ---------- JSON ----------

def item_model(name, texture=None, parent="minecraft:item/generated", overrides=None):
    model = {"parent": parent, "textures": {"layer0": texture or f"{NS}:item/{name}"}}
    if overrides:
        model["overrides"] = overrides
    write(f"assets/{NS}/models/item/{name}.json", model)


def assets():
    for tool, *_ in MOLDS:
        item_model(f"unfired_{tool}_mold")
        write(f"assets/{NS}/models/item/{tool}_mold_filled.json", {"parent": "minecraft:item/generated", "textures": {
            "layer0": f"{NS}:item/{tool}_mold", "layer1": f"{NS}:item/{tool}_mold_cast"}})
        item_model(f"{tool}_mold", overrides=[
            {"predicate": {f"{NS}:filled": 1}, "model": f"{NS}:item/{tool}_mold_filled"}])
    for material in MATERIALS:
        for tool, _h in tools(material):
            item_model(f"{material}_{tool}_head")
    item_model("jug_molten")
    item_model("jug", overrides=[{"predicate": {f"{NS}:molten": 1}, "model": f"{NS}:item/jug_molten"}])
    item_model("tongs")


def data():
    for tool, *_ in MOLDS:
        write(f"data/{NS}/recipe/campfire/{tool}_mold.json", {
            "type": "minecraft:campfire_cooking", "category": "misc", "cookingtime": 600, "experience": 0.3,
            "ingredient": {"item": f"{NS}:unfired_{tool}_mold"}, "result": {"id": f"{NS}:{tool}_mold", "count": 1}})
    # инструменты — только из головок (прежние рецепты из слитков и кремня заменяются); кремнёвые — и на ветке
    for material in MATERIALS:
        for tool, _h in tools(material):
            head_item = {"item": f"{NS}:{material}_{tool}_head"}
            stick = ([{"item": f"{NS}:stick_branch"}, {"item": f"{NS}:stick_processed"}] if material == "flint"
                     else {"item": f"{NS}:stick_processed"})
            if tool in LONG_HANDLE:
                pattern, key = [" H", "L "], {"H": head_item, "L": {"item": f"{NS}:long_stick"}}
            else:
                pattern, key = ["H", "S"], {"H": head_item, "S": stick}
            write(f"data/{NS}/recipe/{material}_{tool}.json", {
                "type": "minecraft:crafting_shaped", "category": "equipment", "key": key, "pattern": pattern,
                "result": {"id": tool_id(material, tool), "count": 1}})
    # 4 стрелы: наш кремень, обработанная палка, перо (ванильный рецепт убирает RecipePruner)
    write(f"data/{NS}/recipe/arrow.json", {
        "type": "minecraft:crafting_shaped", "category": "equipment",
        "key": {"#": {"item": f"{NS}:stick_processed"}, "X": {"item": f"{NS}:flint"}, "Y": {"tag": "c:feathers"}},
        "pattern": ["X", "#", "Y"], "result": {"id": "minecraft:arrow", "count": 4}})
    # Две обработанные палки столбиком в сетке 2×2 (диагональ уже занята длинной палкой)
    write(f"data/{NS}/recipe/tongs.json", {
        "type": "minecraft:crafting_shaped", "category": "equipment",
        "key": {"S": {"item": f"{NS}:stick_processed"}}, "pattern": ["S ", "S "],
        "result": {"id": f"{NS}:tongs", "count": 1}})
    write("data/minecraft/recipe/bone_meal.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc", "group": "bonemeal",
        "ingredients": [{"tag": "c:bones"}], "result": {"id": "minecraft:bone_meal", "count": 3}})



def lang():
    for code, k in (("ru_ru", 0), ("en_us", 1)):
        rel = f"assets/{NS}/lang/{code}.json"
        data = read(rel)
        for tool, ru, en, h in MOLDS:
            data[f"item.{NS}.unfired_{tool}_mold"] = (f"Сырая форма {ru}", f"Unfired {en} Mold")[k]
            data[f"item.{NS}.{tool}_mold"] = (f"Форма {ru}", f"{en} Mold")[k]
            if h:
                for material, (adj, en_material) in MATERIALS.items():
                    if (tool, h) not in tools(material):
                        continue
                    noun, gender, en_head = FLINT_NOUNS.get(tool, h) if material == "flint" else h
                    data[f"item.{NS}.{material}_{tool}_head"] = (f"{adj[gender]} {noun}", f"{en_material} {en_head}")[k]
        for metal, (ru, ru_molten, en) in METALS.items():
            data[f"metal.{NS}.{metal}"] = (ru, en.lower())[k]
            data[f"metal.{NS}.{metal}.molten"] = (ru_molten, f"Molten {en}")[k]
        for key, texts in LANG.items():
            data[key] = texts[k]
        write(rel, data)


if __name__ == "__main__":
    textures()
    assets()
    data()
    lang()
    print("ok")
