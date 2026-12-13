"""
Опоры (block/SupportBlock.java, item/SupportItem.java, обвалы — collapse/Collapse.java), молоток штейгера
(item/SteigerHammerItem.java) и геологический молоток (item/GeologicalHammerItem.java): модели, блокстейты, модели
предметов, лут, рецепты, тэги (#trailcraft:can_collapse — что обваливается, #trailcraft:collapsible_soils — какие почвы
осыпаются, кирка/топор), текстуры молотков и переводы.

Запуск из корня проекта:  python scripts/gen_supports.py   (нужен Pillow)

Стойка — брус 6×6 во всю высоту блока, перекладина — брус 6×6 у верха блока (y 10–16); плечи north/east/south/west
тянутся от середины к краю блока, к соседней опоре (одна модель плеча на север, блокстейт поворачивает). Меняя формы
здесь, менять и SupportBlock (POST, CORE, ARM_SHAPES). Текстуры опор пока ванильные: окорённый дуб и железный блок.
Молоток штейгера (каменный молоток + кремень) — scripts/templates/hammer_steiger.png (железная головка на общем
черенке), геологический (медный слиток над обработанной палкой) — scripts/templates/hammer_geological.png (медная
головка). Молотки из металлов — scripts/templates/hammer_base.png, головка красится в оттенки материала с готовых
инструментов (копья, *_spear.png), черенок общий; каменный молоток — старый рисунок автора, его скрипт не трогает.
Деревянная опора — 2 тонких бревна и пила (пила остаётся, SawItem).
"""
import json
import os

from tool_textures import load, recolor_head

NS = "trailcraft"
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
TEMPLATES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "templates")

# материал → (текстура бока, текстура торца, рецепт: ингредиент столбиком, сколько выходит, инструмент справа или None)
MATERIALS = {
    "wooden": (f"{NS}:block/stripped_oak_log", f"{NS}:block/stripped_oak_log_top", {"tag": f"{NS}:thin_logs"}, 4,
               {"tag": f"{NS}:saws"}),
    "iron": ("minecraft:block/iron_block", "minecraft:block/iron_block", {"item": "minecraft:iron_ingot"}, 2, None),
}
SOILS = ["zheltozem", "burozem", "chernozem", "loam", "clay_white", "clay_blue", "clay_red", "clay_gray", "peat"]
ARM_Y = {"north": 0, "east": 90, "south": 180, "west": 270}

LANG = {
    "block.trailcraft.wooden_support": ("Деревянная опора", "Wooden Support"),
    "block.trailcraft.wooden_support_beam": ("Деревянная перекладина", "Wooden Support Beam"),
    "block.trailcraft.iron_support": ("Железная опора", "Iron Support"),
    "block.trailcraft.iron_support_beam": ("Железная перекладина", "Iron Support Beam"),
    "item.trailcraft.support.frame": ("В раме держит породу и почву %s×%s×%s вокруг себя",
                                      "In a frame holds rock and soil %s×%s×%s around it"),
    "item.trailcraft.support.lone": ("Одна стойка — только %s×%s×%s", "A lone post holds only %s×%s×%s"),
    "item.trailcraft.support.column": ("Ставится столбом до %s стоек; до соседней стойки (не дальше %s блоков) "
                                       "сама ставится перекладина — получается рама",
                                       "Places a column of up to %s posts and a beam to a post up to %s blocks away, "
                                       "making a frame"),
    "item.trailcraft.support.beam": ("ПКМ по боку опоры — перекладина",
                                     "Right-click the side of a support to place a beam"),
    "item.trailcraft.steiger_hammer": ("Молоток штейгера", "Steiger's Hammer"),
    "item.trailcraft.geological_hammer": ("Геологический молоток", "Geological Hammer"),
    "item.trailcraft.iron_geological_hammer": ("Железный геологический молоток", "Iron Geological Hammer"),
    "item.trailcraft.steel_geological_hammer": ("Стальной геологический молоток", "Steel Geological Hammer"),
    "item.trailcraft.copper_hammer": ("Медный молоток", "Copper Hammer"),
    "item.trailcraft.bronze_hammer": ("Бронзовый молоток", "Bronze Hammer"),
    "item.trailcraft.iron_hammer": ("Железный молоток", "Iron Hammer"),
    "item.trailcraft.hammer.desc": ("Дробит кусок руды в чистую шихту (остаётся в сетке, теряет прочность)",
                                    "Crushes an ore chunk into pure mix (stays in the grid, loses durability)"),
    "item.trailcraft.geological_hammer.desc": ("ПКМ по блоку — какой руды больше всего в %s блоках вокруг",
                                               "Right-click a block: which ore is most common within %s blocks"),
    "item.trailcraft.geological_hammer.desc_iron": ("ПКМ по блоку — все руды в %s блоках вокруг и куда копать",
                                                    "Right-click a block: all ores within %s blocks and which way to dig"),
    "item.trailcraft.geological_hammer.desc_steel": ("ПКМ по блоку — все руды в %s блоках вокруг; блоки руды "
                                                     "отмечаются иконками",
                                                     "Right-click a block: all ores within %s blocks; ore blocks are "
                                                     "marked with icons"),
    "item.trailcraft.geological_hammer.found": ("%s: %s", "%s: %s"),
    "item.trailcraft.geological_hammer.this": ("%s (%s)", "%s (%s)"),
    "item.trailcraft.geological_hammer.nothing": ("Руды поблизости нет", "No ore nearby"),
    "item.trailcraft.geological_hammer.header": ("Руда в %s блоках:", "Ores within %s blocks:"),
    "item.trailcraft.geological_hammer.line": ("%s ×%s", "%s ×%s"),
    "item.trailcraft.geological_hammer.line_dir": ("%s ×%s — %s", "%s ×%s — %s"),
    "item.trailcraft.geological_hammer.dir.north": ("север", "north"),
    "item.trailcraft.geological_hammer.dir.south": ("юг", "south"),
    "item.trailcraft.geological_hammer.dir.east": ("восток", "east"),
    "item.trailcraft.geological_hammer.dir.west": ("запад", "west"),
    "item.trailcraft.geological_hammer.dir.up": ("вверх", "up"),
    "item.trailcraft.geological_hammer.dir.down": ("вниз", "down"),
    "item.trailcraft.geological_hammer.dir.here": ("здесь", "here"),
    "item.trailcraft.geological_hammer.traces": ("Следы", "Traces"),
    "item.trailcraft.geological_hammer.small": ("Немного", "Small amount"),
    "item.trailcraft.geological_hammer.medium": ("Средне", "Medium amount"),
    "item.trailcraft.geological_hammer.large": ("Много", "Large amount"),
    "item.trailcraft.geological_hammer.very_large": ("Очень много", "Very large amount"),
    "item.trailcraft.steiger_hammer.desc": ("В руке: под нависающей породой зелёные точки — держит опора, красные — "
                                            "может обвалиться", "In hand: green dots under overhanging rock are "
                                            "supported, red ones may collapse"),
    "item.trailcraft.steiger_hammer.desc2": ("Посмотрите на опору — видно, что она держит",
                                             "Look at a support to see what it holds"),
    "item.trailcraft.steiger_hammer.framed": ("Опора в раме: держит %s×%s×%s", "Framed support: holds %s×%s×%s"),
    "item.trailcraft.steiger_hammer.lone": ("Опора без рамы: держит только %s×%s×%s — поставьте вторую стойку и перекладину",
                                            "Lone support: holds only %s×%s×%s — add a second post and a beam"),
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


def tag(kind, tag_id, values):
    ns, name = tag_id.split(":")
    rel = f"data/{ns}/tags/{kind}/{name}.json"
    data = read(rel, {"replace": False, "values": []})
    for v in values:
        if v not in data["values"]:
            data["values"].append(v)
    write(rel, data)


def faces(side_uv, end_uv, skip=(), rotate=()):
    out = {}
    for f in ("north", "south", "east", "west", "up", "down"):
        if f in skip:
            continue
        face = {"uv": end_uv if f in ("up", "down") else side_uv, "texture": "#end" if f in ("up", "down") else "#side"}
        if f in rotate:
            face["rotation"] = 90
        out[f] = face
    return out


def templates():
    """Общие модели с текстурами #side и #end; у материалов — только текстуры."""
    write(f"assets/{NS}/models/block/support_post.json", {
        "parent": "minecraft:block/block", "textures": {"particle": "#side"},
        "elements": [{"from": [5, 0, 5], "to": [11, 16, 11], "faces": faces([5, 0, 11, 16], [5, 5, 11, 11])}]})
    write(f"assets/{NS}/models/block/support_core.json", {
        "parent": "minecraft:block/block", "textures": {"particle": "#side"},
        "elements": [{"from": [5, 10, 5], "to": [11, 16, 11], "faces": faces([5, 0, 11, 6], [5, 5, 11, 11])}]})
    # плечо к северу: торец у края блока не виден — к нему примыкает соседняя крепь; волокна вдоль плеча
    arm = faces([0, 5, 5, 11], [5, 0, 11, 5], skip=("north", "south"), rotate=("east", "west"))
    for f in ("up", "down"):
        arm[f]["texture"] = "#side"
    write(f"assets/{NS}/models/block/support_arm.json", {
        "parent": "minecraft:block/block", "textures": {"particle": "#side"},
        "elements": [{"from": [5, 10, 0], "to": [11, 16, 5], "faces": arm}]})


def multipart(base, arm):
    parts = [{"apply": {"model": base}}]
    for d, y in ARM_Y.items():
        apply = {"model": arm}
        if y:
            apply["y"] = y
        parts.append({"when": {d: "true"}, "apply": apply})
    return {"multipart": parts}


def loot(block, item):
    write(f"data/{NS}/loot_table/blocks/{block}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": f"{NS}:{item}"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": f"{NS}:blocks/{block}"})


def materials():
    for mat, (side, end, ingredient, count, tool) in MATERIALS.items():
        name = f"{mat}_support"
        textures = {"side": side, "end": end, "particle": side}
        for part in ("post", "core", "arm"):
            write(f"assets/{NS}/models/block/{name}_{part}.json", {"parent": f"{NS}:block/support_{part}", "textures": textures})
        write(f"assets/{NS}/blockstates/{name}.json", multipart(f"{NS}:block/{name}_post", f"{NS}:block/{name}_arm"))
        write(f"assets/{NS}/blockstates/{name}_beam.json", multipart(f"{NS}:block/{name}_core", f"{NS}:block/{name}_arm"))
        write(f"assets/{NS}/models/item/{name}.json", {"parent": f"{NS}:block/{name}_post"})
        loot(name, name)
        loot(f"{name}_beam", name)
        key, pattern = {"M": ingredient}, ["M", "M"]
        if tool:  # пила остаётся в сетке и теряет прочность (SawItem)
            key["T"], pattern = tool, ["MT", "M "]
        write(f"data/{NS}/recipe/{name}.json", {
            "type": "minecraft:crafting_shaped", "category": "building",
            "key": key, "pattern": pattern,
            "result": {"id": f"{NS}:{name}", "count": count}})
    tag("block", "minecraft:mineable/axe", [f"{NS}:wooden_support", f"{NS}:wooden_support_beam"])
    tag("block", "minecraft:mineable/pickaxe", [f"{NS}:iron_support", f"{NS}:iron_support_beam"])


# Оттенки головки — как у копий этого материала (от тёмного к светлому): см. *_spear.png. Черенок у всех общий
# (обработанная палка), его цвета не трогаем (tool_textures.HANDLE). Каменный молоток сюда не входит: его текстура —
# старый рисунок автора, скрипт её не перерисовывает.
HAMMER_PALETTES = {
    "copper": [(78, 36, 22), (148, 70, 42), (192, 106, 62), (224, 140, 92), (246, 184, 142)],
    "bronze": [(62, 40, 8), (126, 84, 32), (168, 118, 50), (204, 154, 78), (238, 200, 130)],
    "iron": [(53, 53, 53), (134, 134, 134), (188, 188, 188), (218, 218, 218), (255, 255, 255)],
    "steel": [(30, 34, 40), (82, 90, 102), (124, 135, 148), (166, 178, 191), (224, 233, 242)],
}


def hammer_item(name, img):
    """Текстура молотка и модель в руке."""
    img.save(os.path.join(ROOT, "assets", NS, "textures", "item", f"{name}.png"))
    write(f"assets/{NS}/models/item/{name}.json",
          {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/{name}"}})


def steiger_hammer():
    """Железная головка поперёк черенка: короткий обух, маленький боёк, клюв — как в шаблоне автора."""
    hammer_item("steiger_hammer", load(os.path.join(TEMPLATES, "hammer_steiger.png")))
    write(f"data/{NS}/recipe/steiger_hammer.json", {
        "type": "minecraft:crafting_shapeless", "category": "equipment",
        "ingredients": [{"item": f"{NS}:stone_hammer"}, {"item": f"{NS}:flint"}],
        "result": {"id": f"{NS}:steiger_hammer", "count": 1}})


def geological_hammer():
    """Медная головка: толстый обух, широкий боёк — как в шаблоне автора."""
    hammer_item("geological_hammer", load(os.path.join(TEMPLATES, "hammer_geological.png")))
    write(f"data/{NS}/recipe/geological_hammer.json", {
        "type": "minecraft:crafting_shaped", "category": "equipment",
        "key": {"I": {"item": "minecraft:copper_ingot"}, "S": {"item": f"{NS}:stick_processed"}},
        "pattern": ["I", "S"],
        "result": {"id": f"{NS}:geological_hammer", "count": 1}})


def metal_geological_hammers():
    """Железный и стальной геологические молотки: форма медного, головка в оттенках материала с копий.
    Рецепт железного — два слитка над палкой, чтобы не совпасть с обычным железным молотком (слиток + палка).
    Стальной пока без рецепта (как и стальной молоток — слитка стали в моде ещё нет)."""
    base = load(os.path.join(TEMPLATES, "hammer_geological.png"))
    for material in ("iron", "steel"):
        hammer_item(f"{material}_geological_hammer", recolor_head(base, HAMMER_PALETTES[material]))
    write(f"data/{NS}/recipe/iron_geological_hammer.json", {
        "type": "minecraft:crafting_shaped", "category": "equipment",
        "key": {"I": {"item": "minecraft:iron_ingot"}, "S": {"item": f"{NS}:stick_processed"}},
        "pattern": ["II", " S"],
        "result": {"id": f"{NS}:iron_geological_hammer", "count": 1}})


def metal_hammers():
    """Молотки из металлов: одна форма, головка в цвет слитка. Ими дробят куски руды в чистую шихту (каменным —
    только самородки). Каменный молоток — старый рисунок автора, здесь не создаётся."""
    base = load(os.path.join(TEMPLATES, "hammer_base.png"))
    ingots = {
        "copper": {"item": "minecraft:copper_ingot"},
        "bronze": {"tag": "c:ingots/bronze"},
        "iron": {"item": "minecraft:iron_ingot"},
    }
    for name, palette in HAMMER_PALETTES.items():
        hammer_item(f"{name}_hammer", recolor_head(base, palette))
        if name in ingots:
            write(f"data/{NS}/recipe/{name}_hammer.json", {
                "type": "minecraft:crafting_shaped", "category": "equipment",
                "key": {"I": ingots[name], "S": {"item": f"{NS}:stick_processed"}}, "pattern": ["I", "S"],
                "result": {"id": f"{NS}:{name}_hammer", "count": 1}})


def tags():
    tag("block", f"{NS}:can_collapse", [f"#{NS}:rocks", f"#{NS}:ores"])
    tag("block", f"{NS}:collapsible_soils",
        [f"{NS}:{s}" for s in SOILS] + [f"{NS}:silt"] + [f"{NS}:{s}_grass" for s in SOILS])


def lang():
    for code, k in (("ru_ru", 0), ("en_us", 1)):
        rel = f"assets/{NS}/lang/{code}.json"
        data = read(rel, {})
        for key, texts in LANG.items():
            data[key] = texts[k]
        write(rel, data)


if __name__ == "__main__":
    templates()
    materials()
    steiger_hammer()
    geological_hammer()
    metal_geological_hammers()
    metal_hammers()
    tags()
    lang()
    print("ok")
