"""
Генерирует JSON для земледелия: тяпки, грядки, ягодные кусты и ягоды, дикие морковь и картофель, джут и верёвку,
а также новые травы (просо, крапива, подорожник, полынь, водосбор, рогоз) — модели, блокстейты, лут, тэги,
рецепты, генерацию в мире и переводы.
Блоки и предметы те же, что в ModBlocks / ModItems / ModTools — меняя список, меняйте в обоих местах.

Запуск из корня проекта:  python scripts/gen_farm.py
Скрипт перезаписывает только свои файлы; в общие тэги и переводы добавляет свои строки, не трогая чужие.
Текстуры рисует scripts/gen_farm_textures.py.
"""
import json
import os

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
NS = "trailcraft"

# Тяпки: материал, чем крафтится (предмет или #тэг; None — рецепта нет), узор, названия ru / en
HOES = [
    # кремнёвая, медная, бронзовая, железная, стальная — из головки тяпки (рецепт пишет gen_casting.py)
    ("flint", None, None, "Кремнёвая тяпка", "Flint Garden Hoe"),
    ("bone", "minecraft:bone", ["MM", " S"], "Костяная тяпка", "Bone Garden Hoe"),
    ("copper", None, None, "Медная тяпка", "Copper Garden Hoe"),
    ("bronze", None, None, "Бронзовая тяпка", "Bronze Garden Hoe"),
    ("iron", None, None, "Железная тяпка", "Iron Garden Hoe"),
    ("steel", None, None, "Стальная тяпка", "Steel Garden Hoe"),
]

# Грядки: почва, названия ru / en
FARMLANDS = [
    ("zheltozem", "Грядка из жёлтозёма", "Zheltozem Farmland"),
    ("burozem", "Грядка из бурозёма", "Burozem Farmland"),
    ("chernozem", "Грядка из чернозёма", "Chernozem Farmland"),
]

# Ягодные кусты: ягода, куст ru / en, ягода ru / en
BERRIES = [
    ("currant", "Куст смородины", "Currant Bush", "Смородина", "Currants"),
    ("cloudberry", "Куст морошки", "Cloudberry Bush", "Морошка", "Cloudberries"),
    ("gooseberry", "Куст крыжовника", "Gooseberry Bush", "Крыжовник", "Gooseberries"),
    ("blackberry", "Куст ежевики", "Blackberry Bush", "Ежевика", "Blackberries"),
]

# Новые дикие растения: (id, ru, en). Рогоз — двойной, водосбор — только на глине.
PLANTS = [
    ("millet", "Просо", "Millet"),
    ("nettle", "Крапива", "Nettle"),
    ("plantain", "Подорожник", "Plantain"),
    ("wormwood", "Полынь горькая", "Wormwood"),
    ("columbine", "Водосбор", "Columbine"),
    ("cattail", "Рогоз", "Cattail"),
    # Сорняки из архива weeds_textures_16x16.
    ("quackgrass", "Пырей ползучий", "Quackgrass"),
    ("annual_bluegrass", "Мятлик однолетний", "Annual bluegrass"),
    ("coltsfoot", "Мать-и-мачеха", "Coltsfoot"),
    ("ragweed", "Амброзия", "Ragweed"),
    ("mugwort", "Полынь обыкновенная", "Mugwort"),
    ("amaranth", "Амарант", "Amaranth"),
    ("horseweed", "Мелколепестник канадский", "Horseweed"),
    ("sandbur", "Ценхрус", "Sandbur"),
    ("puncturevine", "Якорцы стелющиеся", "Puncturevine"),
    ("yarrow", "Тысячелистник", "Yarrow"),
    ("chickweed", "Мокрица", "Chickweed"),
    ("pearlwort", "Мшанка", "Pearlwort"),
    ("spurge", "Молочай", "Spurge"),
    ("hydrilla", "Гидралла", "Hydrilla"),
]
# Мокрица, мшанка и молочай — ковровые растения по модели розовых лепестков; гидралла — подводная.
PETAL_PLANTS = {"chickweed", "pearlwort", "spurge"}
WATER_PLANTS = {"hydrilla"}
PLANT_BIOMES = {
    "burozem_plains": ["millet", "plantain", "quackgrass", "annual_bluegrass", "ragweed", "mugwort",
                       "amaranth", "horseweed", "yarrow", "chickweed", "pearlwort", "hydrilla"],
    "chernozem_plains": ["millet", "plantain", "wormwood", "quackgrass", "annual_bluegrass", "ragweed",
                         "mugwort", "amaranth", "horseweed", "yarrow", "chickweed", "pearlwort", "hydrilla"],
    "zheltozem_plains": ["millet", "plantain", "wormwood", "quackgrass", "annual_bluegrass", "ragweed",
                         "mugwort", "amaranth", "horseweed", "yarrow", "chickweed", "pearlwort",
                         "spurge", "puncturevine", "hydrilla"],
    "chernozem_forest_steppe": ["millet", "nettle", "wormwood", "quackgrass", "annual_bluegrass", "ragweed",
                                "mugwort", "amaranth", "horseweed", "yarrow", "chickweed", "pearlwort"],
    "burozem_forest": ["nettle", "plantain", "quackgrass", "annual_bluegrass", "mugwort", "chickweed", "pearlwort"],
    "birch_forest": ["nettle", "plantain", "quackgrass", "annual_bluegrass", "mugwort", "chickweed", "pearlwort"],
    "maple_forest": ["nettle", "annual_bluegrass", "chickweed", "pearlwort"],
    "alder_forest": ["nettle", "annual_bluegrass", "chickweed", "pearlwort"],
    "burozem_willow_forest": ["nettle", "cattail", "coltsfoot", "chickweed", "pearlwort"],
    "chernozem_willow_forest": ["cattail", "coltsfoot", "chickweed", "pearlwort"],
    "savanna": ["millet", "plantain", "wormwood", "quackgrass", "annual_bluegrass", "ragweed", "mugwort",
                "amaranth", "horseweed", "yarrow", "sandbur", "puncturevine", "spurge"],
    "burozem_river": ["cattail", "coltsfoot", "chickweed", "pearlwort", "hydrilla"],
    "chernozem_river": ["cattail", "coltsfoot", "chickweed", "pearlwort", "hydrilla"],
    "zheltozem_river": ["cattail", "coltsfoot", "chickweed", "pearlwort", "hydrilla"],
}

# Где растут дикие растения: биом -> что в нём растёт (леса — scripts/gen_forests.py). TODO: уточнить биомы.
# Смородина и крыжовник — умеренные равнины и леса (смородина — и в сырых), морошка — самая прохладная полоса,
# ежевика — тёплые и умеренные леса и опушки, картофель — умеренные равнины, морковь — равнины и светлые рощи,
# джут — жаркие и влажные места (жёлтозём), реже — равнины, лесостепь и ивняки бурозёма и чернозёма.
WILD_BY_BIOME = {
    "burozem_plains": ["currant_bush", "cloudberry_bush", "gooseberry_bush", "blackberry_bush", "wild_carrot", "wild_potato", "wild_jute"],
    "burozem_taiga": ["currant_bush", "cloudberry_bush"],
    "pine_forest": ["currant_bush", "cloudberry_bush"],
    "birch_forest": ["currant_bush", "gooseberry_bush", "wild_carrot"],
    "burozem_forest": ["currant_bush", "gooseberry_bush", "blackberry_bush"],
    "maple_forest": ["currant_bush", "gooseberry_bush", "blackberry_bush"],
    "alder_forest": ["currant_bush", "blackberry_bush"],
    "thuja_forest": ["currant_bush"],
    "burozem_willow_forest": ["currant_bush", "blackberry_bush", "wild_jute"],
    "chernozem_plains": ["currant_bush", "gooseberry_bush", "wild_carrot", "wild_potato", "wild_jute"],
    "chernozem_forest_steppe": ["currant_bush", "gooseberry_bush", "blackberry_bush", "wild_carrot", "wild_jute"],
    "walnut_grove": ["gooseberry_bush", "blackberry_bush", "wild_carrot"],
    "chernozem_willow_forest": ["currant_bush", "blackberry_bush", "wild_jute"],
    "zheltozem_plains": ["blackberry_bush", "wild_carrot", "wild_jute"],
    "sakura_grove": ["blackberry_bush", "wild_carrot"],
    "lilac_grove": ["blackberry_bush", "wild_carrot"],
    "ironwood_forest": ["blackberry_bush"],
    "savanna": ["wild_carrot", "wild_jute"],
    "eucalyptus_forest": ["wild_jute"],
    "palm_shore": ["wild_jute"],
    "ebony_forest": ["wild_jute"],
}
# Пятно: растение, попыток (столько растений максимум), разброс, раз в сколько чанков
PATCHES = {
    "currant_bush": (3, 2, 8),
    "cloudberry_bush": (3, 2, 6),
    "gooseberry_bush": (3, 2, 8),
    "blackberry_bush": (3, 2, 8),
    "wild_carrot": (4, 2, 6),
    "wild_potato": (4, 2, 8),
    "wild_jute": (8, 2, 8),
    "millet": (10, 2, 4),
    "nettle": (8, 2, 5),
    "plantain": (8, 2, 6),
    "wormwood": (6, 2, 8),
    "cattail": (12, 3, 6),
    "quackgrass": (10, 2, 5),
    "annual_bluegrass": (10, 2, 4),
    "coltsfoot": (7, 2, 7),
    "ragweed": (8, 2, 6),
    "mugwort": (7, 2, 6),
    "amaranth": (7, 2, 7),
    "horseweed": (7, 2, 7),
    "sandbur": (5, 2, 8),
    "puncturevine": (6, 2, 8),
    "yarrow": (7, 2, 6),
    "chickweed": (10, 2, 5),
    "pearlwort": (10, 2, 5),
    "spurge": (8, 2, 7),
    "hydrilla": (12, 3, 6),
}

for _biome, _plants in PLANT_BIOMES.items():
    WILD_BY_BIOME.setdefault(_biome, []).extend(_plants)

# Фичи, которые добавляет не gen_farm: при перезаписи модификатора их нельзя потерять.
EXTRA_BIOME_FEATURES = {
    "palm_shore": [f"{NS}:dense_grass_palm_patch"],
}

LANG = {
    "block.trailcraft.wild_carrot": ("Дикая морковь", "Wild Carrot"),
    "block.trailcraft.wild_potato": ("Дикий картофель", "Wild Potato"),
    "block.trailcraft.wild_jute": ("Дикий джут", "Wild Jute"),
    "block.trailcraft.jute_crop": ("Посевы джута", "Jute Crop"),
    "item.trailcraft.jute": ("Джут", "Jute"),
    "item.trailcraft.jute_seeds": ("Семена джута", "Jute Seeds"),
    "item.trailcraft.rope": ("Верёвка", "Rope"),
}


def path(*parts):
    return os.path.join(ROOT, *parts)


def write(rel, data):
    p = path(*rel.split("/"))
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write("\n")


def read(rel, default=None):
    p = path(*rel.split("/"))
    if not os.path.exists(p):
        return default
    with open(p, encoding="utf-8") as f:
        return json.load(f)


def tag(kind, tag_id, add=(), remove=()):
    """Добавляет (и убирает) значения в тэге, сохраняя остальные."""
    ns, name = tag_id.split(":")
    rel = f"data/{ns}/tags/{kind}/{name}.json"
    data = read(rel, {"replace": False, "values": []})
    values = [v for v in data["values"] if v not in remove]
    for v in add:
        if v not in values:
            values.append(v)
    data["values"] = values
    write(rel, data)


def ingredient(ref):
    return {"tag": ref[1:]} if ref.startswith("#") else {"item": ref}


# ============================== МОДЕЛИ И БЛОКСТЕЙТЫ ==============================

def block_model(name, parent, textures, cutout=False):
    data = {"parent": parent}
    if cutout:
        data["render_type"] = "minecraft:cutout"
    data["textures"] = textures
    write(f"assets/{NS}/models/block/{name}.json", data)


def cross(name, texture=None):
    block_model(name, "minecraft:block/cross", {"cross": f"{NS}:block/{texture or name}"}, cutout=True)


def has_overlay(name):
    return os.path.exists(os.path.join(ROOT, "assets", NS, "textures", "block", f"{name}_overlay.png"))


def tinted_cross(name, overlay=True):
    """Крест с биомным тинтом; overlay — цветы/ягоды/колосья, которые не тинтуются."""
    textures = {"tinted": f"{NS}:block/{name}"}
    if overlay:
        textures["overlay"] = f"{NS}:block/{name}_overlay"
    block_model(name, f"{NS}:block/cross_tinted_overlay" if overlay else f"{NS}:block/cross_tinted",
                textures, cutout=True)


def crop(name, texture=None):
    block_model(name, "minecraft:block/crop", {"crop": f"{NS}:block/{texture or name}"}, cutout=True)


def item_model(item_id, texture=None, parent="minecraft:item/generated"):
    write(f"assets/{NS}/models/item/{item_id}.json",
          {"parent": parent, "textures": {"layer0": texture or f"{NS}:item/{item_id}"}})


def block_item_model(item_id, model):
    """Предмет — сама модель блока, чтобы в инвентаре были видны и цветы/ягоды/колоски из overlay."""
    write(f"assets/{NS}/models/item/{item_id}.json", {"parent": f"{NS}:block/{model}"})


def blockstate(name, variants):
    write(f"assets/{NS}/blockstates/{name}.json",
          {"variants": {k: {"model": f"{NS}:block/{v}"} for k, v in variants.items()}})


def petal_models(plant):
    """Ковёр как у розовых лепестков: 4 модели flowerbed 1–4 и multipart-блокстейт."""
    for amount in range(1, 5):
        block_model(f"{plant}_{amount}", f"minecraft:block/flowerbed_{amount}",
                    {"flowerbed": f"{NS}:block/{plant}", "stem": f"{NS}:block/{plant}_stem"}, cutout=True)
    multipart = []
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for amount, when in ((1, "1|2|3|4"), (2, "2|3|4"), (3, "3|4"), (4, "4")):
            apply = {"model": f"{NS}:block/{plant}_{amount}"}
            if y:
                apply["y"] = y
            multipart.append({"apply": apply, "when": {"facing": facing, "flower_amount": when}})
    write(f"assets/{NS}/blockstates/{plant}.json", {"multipart": multipart})


def models():
    for m, *_ in HOES:
        item_model(f"{m}_hoe", parent="minecraft:item/handheld")

    for soil, *_ in FARMLANDS:
        for suffix in ("", "_moist"):
            block_model(f"{soil}_farmland{suffix}", "minecraft:block/template_farmland",
                        {"dirt": f"{NS}:block/{soil}", "top": f"{NS}:block/{soil}_farmland{suffix}"})
        blockstate(f"{soil}_farmland", {f"moisture={i}": f"{soil}_farmland" + ("_moist" if i == 7 else "")
                                        for i in range(8)})
        write(f"assets/{NS}/models/item/{soil}_farmland.json", {"parent": f"{NS}:block/{soil}_farmland"})

    for berry, *_ in BERRIES:
        for i in range(4):
            stage = f"{berry}_bush_stage{i}"
            tinted_cross(stage, overlay=has_overlay(stage))
        blockstate(f"{berry}_bush", {f"age={i}": f"{berry}_bush_stage{i}" for i in range(4)})
        item_model(f"{berry}_bush", f"{NS}:item/{berry}_bush")
        item_model(berry)

    for plant in ("wild_carrot", "wild_potato"):
        tinted_cross(plant, overlay=has_overlay(plant))
        blockstate(plant, {"": plant})
        item_model(plant, f"{NS}:item/{plant}")

    for plant, *_ in PLANTS:
        if plant in PETAL_PLANTS:
            petal_models(plant)
            item_model(plant, f"{NS}:item/{plant}")
        elif plant in WATER_PLANTS:
            cross(plant)
            blockstate(plant, {"": plant})
            item_model(plant, f"{NS}:item/{plant}")
            if plant == "hydrilla":
                cross("hydrilla_plant")
                blockstate("hydrilla_plant", {"": "hydrilla_plant"})
        elif plant == "cattail":
            tinted_cross("cattail_bottom", overlay=False)
            tinted_cross("cattail_top")
            blockstate("cattail", {
                "half=lower,waterlogged=false": "cattail_bottom",
                "half=lower,waterlogged=true": "cattail_bottom",
                "half=upper,waterlogged=false": "cattail_top",
                "half=upper,waterlogged=true": "cattail_top",
            })
            item_model("cattail", f"{NS}:item/cattail")
        else:
            tinted_cross(plant, overlay=has_overlay(plant))
            blockstate(plant, {"": plant})
            item_model(plant, f"{NS}:item/{plant}")

    tinted_cross("wild_jute_bottom", overlay=has_overlay("wild_jute_bottom"))
    tinted_cross("wild_jute_top", overlay=has_overlay("wild_jute_top"))
    blockstate("wild_jute", {"half=lower": "wild_jute_bottom", "half=upper": "wild_jute_top"})
    item_model("wild_jute", f"{NS}:item/wild_jute")

    # Посевы джута: все стадии в два блока (рисунок автора — scripts/templates/jute_stages.png), на 4-й — цветы
    variants = {}
    for age in range(5):
        for half in ("bottom", "top"):
            crop(f"jute_crop_stage{age}_{half}")
        variants[f"age={age},half=lower"] = f"jute_crop_stage{age}_bottom"
        variants[f"age={age},half=upper"] = f"jute_crop_stage{age}_top"
    for old in ("jute_crop_stage0", "jute_crop_stage1", "jute_crop_stage2", "jute_crop_bottom"):
        p = os.path.join(ROOT, "assets", NS, "models", "block", f"{old}.json")
        if os.path.exists(p):
            os.remove(p)
    blockstate("jute_crop", variants)

    for item in ("jute", "jute_seeds", "rope"):
        item_model(item)


# ============================== ЛУТ ==============================

def count(lo, hi):
    return {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}


SHEARS = {"condition": "minecraft:match_tool", "predicate": {"items": f"#{NS}:shears"}}


def pool(item, functions=(), conditions=()):
    entry = {"type": "minecraft:item", "name": item}
    if functions:
        entry["functions"] = list(functions)
    return {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry],
            "conditions": [{"condition": "minecraft:survives_explosion"}, *conditions]}


def state_is(block, **props):
    return {"condition": "minecraft:block_state_property", "block": f"{NS}:{block}", "properties": props}


def loot_table(block, pools):
    write(f"data/{NS}/loot_table/blocks/{block}.json",
          {"type": "minecraft:block", "pools": pools, "random_sequence": f"{NS}:blocks/{block}"})


def petal_loot(plant):
    """Дроп 1–4 по числу пучков, как у розовых лепестков."""
    functions = []
    for amount in (1, 2, 3, 4):
        functions.append({
            "function": "minecraft:set_count",
            "add": False,
            "conditions": [state_is(plant, flower_amount=str(amount))],
            "count": float(amount),
        })
    functions.append({"function": "minecraft:explosion_decay"})
    return [{"rolls": 1.0, "bonus_rolls": 0.0,
             "entries": [{"type": "minecraft:item", "name": f"{NS}:{plant}", "functions": functions}]}]


def loot():
    for soil, *_ in FARMLANDS:
        loot_table(f"{soil}_farmland", [pool(f"{NS}:{soil}")])
    # кусты — ветки
    for berry, *_ in BERRIES:
        loot_table(f"{berry}_bush", [pool(f"{NS}:stick_branch", [count(1, 2)])])
    loot_table("wild_carrot", [pool("minecraft:carrot", [count(1, 2)])])
    loot_table("wild_potato", [pool("minecraft:potato", [count(1, 2)])])
    for plant, *_ in PLANTS:
        if plant in PETAL_PLANTS:
            loot_table(plant, petal_loot(plant))
        elif plant == "cattail":
            cut = state_is("cattail", half="lower")
            loot_table("cattail", [pool(f"{NS}:cattail", [count(1, 2)], [cut])])
        else:
            if plant == "plantain":
                # ножницами — сам подорожник (для пересадки), без ножниц — только лист
                loot_table("plantain", [{
                    "rolls": 1.0, "bonus_rolls": 0.0,
                    "conditions": [{"condition": "minecraft:survives_explosion"}],
                    "entries": [{"type": "minecraft:alternatives", "children": [
                        {"type": "minecraft:item", "name": f"{NS}:plantain", "conditions": [SHEARS]},
                        {"type": "minecraft:item", "name": f"{NS}:plantain_leaf",
                         "conditions": [{"condition": "minecraft:inverted", "term": SHEARS}]},
                    ]}],
                }])
            else:
                loot_table(plant, [pool(f"{NS}:{plant}")])
    # стебель гидраллы тоже отдаёт саму гидраллу
    loot_table("hydrilla_plant", [pool(f"{NS}:hydrilla")])
    # двойные растения — только с нижней половины (верхнюю ломают — нижняя ломается следом и даёт лут)
    lower = state_is("wild_jute", half="lower")
    loot_table("wild_jute", [pool(f"{NS}:jute", [count(1, 2)], [lower]), pool(f"{NS}:jute_seeds", [], [lower])])
    lower = state_is("jute_crop", half="lower")
    ripe = state_is("jute_crop", half="lower", age="4")
    loot_table("jute_crop", [
        pool(f"{NS}:jute", [count(2, 3)], [ripe]),
        pool(f"{NS}:jute_seeds", [], [lower]),
        pool(f"{NS}:jute_seeds", [], [ripe, {"condition": "minecraft:random_chance", "chance": 0.5}]),
    ])


# ============================== ТЭГИ ==============================

def tags():
    hoes = [f"{NS}:{m}_hoe" for m, *_ in HOES]
    tag("item", "minecraft:hoes", hoes)
    for t in ("minecraft:enchantable/durability", "minecraft:enchantable/mining", "minecraft:enchantable/mining_loot"):
        tag("item", t, hoes)
    tag("item", f"{NS}:shears", ["minecraft:shears", f"{NS}:flint_shears"])
    tag("block", "minecraft:mineable/shovel", [f"{NS}:{soil}_farmland" for soil, *_ in FARMLANDS])
    tag("block", "minecraft:maintains_farmland", [f"{NS}:jute_crop"])
    tag("block", "minecraft:crops", [f"{NS}:jute_crop"])
    tag("block", "minecraft:replaceable_by_trees",
        [f"{NS}:{b}_bush" for b, *_ in BERRIES]
        + [f"{NS}:wild_carrot", f"{NS}:wild_potato", f"{NS}:wild_jute"]
        + [f"{NS}:{p}" for p, *_ in PLANTS])
    tag("item", "c:seeds", [f"{NS}:jute_seeds"])
    tag("item", "c:foods/berry", [f"{NS}:{b}" for b, *_ in BERRIES])
    tag("item", "c:ropes", [f"{NS}:rope"])


# ============================== РЕЦЕПТЫ ==============================

def shaped(name, pattern, key, result, n=1):
    write(f"data/{NS}/recipe/{name}.json", {
        "type": "minecraft:crafting_shaped", "category": "equipment" if name.endswith("_hoe") else "misc",
        "key": key, "pattern": pattern, "result": {"id": result, "count": n},
    })


def recipes():
    # тяпки: материал сверху, обработанная палка — черенок
    for m, material, pattern, *_ in HOES:
        if material:
            shaped(f"{m}_hoe", pattern, {"M": ingredient(material), "S": {"item": f"{NS}:stick_processed"}}, f"{NS}:{m}_hoe")
    # верёвка — 3 джута в любом порядке, влезает в сетку 2×2 инвентаря
    write(f"data/{NS}/recipe/rope.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [{"item": f"{NS}:jute"}] * 3, "result": {"id": f"{NS}:rope", "count": 1},
    })


# ============================== ГЕНЕРАЦИЯ ==============================

def patch_state(plant):
    """Кусты появляются уже подросшими, часто с ягодами."""
    if plant.endswith("_bush"):
        return {"type": "minecraft:weighted_state_provider", "entries": [
            {"weight": w, "data": {"Name": f"{NS}:{plant}", "Properties": {"age": str(age)}}}
            for age, w in ((1, 1), (2, 1), (3, 2))]}
    if plant in PETAL_PLANTS:
        return {"type": "minecraft:weighted_state_provider", "entries": [
            {"weight": weight, "data": {"Name": f"{NS}:{plant}",
                                         "Properties": {"flower_amount": str(amount), "facing": facing}}}
            for amount, weight in ((1, 2), (2, 2), (3, 1), (4, 1))
            for facing in ("north", "east", "south", "west")]}
    return {"type": "minecraft:simple_state_provider", "state": {"Name": f"{NS}:{plant}"}}


def worldgen():
    for plant, (tries, spread, rarity) in PATCHES.items():
        name = f"{plant}_patch"
        if plant == "cattail" or plant in WATER_PLANTS:
            # Рогоз ставится у поверхности, гидралла — на дно; оба только в пресной воде.
            state = ({"Name": f"{NS}:cattail", "Properties": {"half": "lower", "waterlogged": "true"}}
                     if plant == "cattail" else
                     {"Name": f"{NS}:{plant}", "Properties": {"age": "0", "waterlogged": "true"}})
            configured = {
                "type": "minecraft:random_patch",
                "config": {
                    "tries": tries, "xz_spread": spread, "y_spread": 1,
                    "feature": {
                        "feature": {"type": "minecraft:simple_block", "config": {
                            "to_place": {"type": "minecraft:simple_state_provider", "state": state}}},
                        "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {
                            "type": "minecraft:matching_blocks", "blocks": "minecraft:water"}}],
                    },
                },
            }
            heightmap = "OCEAN_FLOOR"
        else:
            configured = {
                "type": "minecraft:random_patch",
                "config": {
                    "tries": tries, "xz_spread": spread, "y_spread": 1,
                    "feature": {
                        "feature": {"type": "minecraft:simple_block", "config": {"to_place": patch_state(plant)}},
                        # только на воздух или на место нашей травы (не в воду)
                        "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {
                            "type": "minecraft:matching_blocks",
                            "blocks": ["minecraft:air", f"{NS}:grass_small", f"{NS}:grass_medium", f"{NS}:grass_tall"]}}],
                    },
                },
            }
            heightmap = "WORLD_SURFACE"
        write(f"data/{NS}/worldgen/configured_feature/{name}.json", configured)
        write(f"data/{NS}/worldgen/placed_feature/{name}.json", {
            "feature": f"{NS}:{name}",
            "placement": [
                {"type": "minecraft:rarity_filter", "chance": rarity},
                {"type": "minecraft:in_square"},
                # высота земли до деревьев (WORLD_SURFACE_WG в лесу уже по кронам)
                {"type": "minecraft:heightmap", "heightmap": heightmap},
                {"type": "minecraft:biome"},
            ],
        })
    # модификаторы биомов, которых больше нет в списке (биом переименован или убран), иначе мир не загрузится
    mods = path("data", NS, "neoforge", "biome_modifier")
    for name in os.listdir(mods):
        if name.startswith("wild_plants_") and name[len("wild_plants_"):-len(".json")] not in WILD_BY_BIOME:
            os.remove(os.path.join(mods, name))
    for biome, plants in WILD_BY_BIOME.items():
        write(f"data/{NS}/neoforge/biome_modifier/wild_plants_{biome}.json", {
            "type": "neoforge:add_features",
            "biomes": [f"{NS}:{biome}"],
            # во всех биомах в одном порядке (как в PATCHES), иначе игра падает с «Feature order cycle»
            "features": [f"{NS}:{p}_patch" for p in PATCHES if p in plants]
                        + EXTRA_BIOME_FEATURES.get(biome, []),
            "step": "vegetal_decoration",
        })
    # Водосбор — своим фичером: 66% чанков с глиной получают кучку 3–6 цветков.
    write(f"data/{NS}/worldgen/configured_feature/columbine_patch.json", {
        "type": f"{NS}:columbine", "config": {},
    })
    write(f"data/{NS}/worldgen/placed_feature/columbine_patch.json", {
        "feature": f"{NS}:columbine_patch",
        "placement": [
            {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE"},
            {"type": "minecraft:biome"},
        ],
    })
    # Водосбор — в любом биоме, но только на глине; 66% чанков с глиняным пятном.
    write(f"data/{NS}/neoforge/biome_modifier/columbine_all.json", {
        "type": "neoforge:add_features",
        "biomes": "#trailcraft:trailworldgen_biomes",
        "features": [f"{NS}:columbine_patch"],
        "step": "vegetal_decoration",
    })


# ============================== ПЕРЕВОДЫ ==============================

def lang():
    entries = dict(LANG)
    for m, _, _, ru, en in HOES:
        entries[f"item.{NS}.{m}_hoe"] = (ru, en)
    for soil, ru, en in FARMLANDS:
        entries[f"block.{NS}.{soil}_farmland"] = (ru, en)
    for berry, bush_ru, bush_en, ru, en in BERRIES:
        entries[f"block.{NS}.{berry}_bush"] = (bush_ru, bush_en)
        entries[f"item.{NS}.{berry}"] = (ru, en)
    for plant, ru, en in PLANTS:
        entries[f"block.{NS}.{plant}"] = (ru, en)
    for code, k in (("ru_ru", 0), ("en_us", 1)):
        rel = f"assets/{NS}/lang/{code}.json"
        data = read(rel)
        for key, names in entries.items():
            data[key] = names[k]
        write(rel, data)


if __name__ == "__main__":
    models()
    loot()
    tags()
    recipes()
    worldgen()
    lang()
    print("ok")
