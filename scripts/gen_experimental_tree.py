"""
Экспериментальное дерево (init/ModTestTree.java, worldgen/ExperimentalTreeFeature.java):
одно тестовое дерево с сужающимся стволом (16→4 пикселя) и ветвями 6→4 пикселя. Обычные породы,
их саженцы и текстуры не меняются: дерево использует текстуры дуба, но свои блоки и геометрию.

Пишет модели, блокстейты, лут, теги, переводы и configured_feature. Текстуры не создаёт.
Запуск из корня проекта: python scripts/gen_experimental_tree.py
"""
import json
import os

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
RES = os.path.join(ROOT, "src", "main", "resources")
NS = "trailcraft"

LANG = {
    "block.trailcraft.experimental_tree_trunk": ("Экспериментальный ствол", "Experimental Trunk"),
    "block.trailcraft.experimental_tree_branch": ("Экспериментальная ветвь", "Experimental Branch"),
    "block.trailcraft.experimental_tree_twig": ("Экспериментальная веточка", "Experimental Twig"),
    "block.trailcraft.experimental_tree_leaves": ("Листва экспериментального дерева", "Experimental Tree Leaves"),
    "block.trailcraft.experimental_tree_sapling": ("Саженец экспериментального дерева", "Experimental Tree Sapling"),
}


def path(rel):
    return os.path.join(RES, *rel.split("/"))


def read(rel, default=None):
    p = path(rel)
    if not os.path.exists(p):
        return default
    with open(p, encoding="utf-8") as f:
        return json.load(f)


def write(rel, data):
    p = path(rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write("\n")


def tag(kind, tag_id, add=()):
    ns, name = tag_id.split(":")
    rel = f"data/{ns}/tags/{kind}/{name}.json"
    data = read(rel, {"replace": False, "values": []})
    values = data.setdefault("values", [])
    for value in add:
        if value not in values:
            values.append(value)
    write(rel, data)


def face(uv, texture):
    return {"uv": uv, "texture": texture}


# ---------- модели ствола ----------

def trunk_model(width):
    """Слои по 2 пикселя: ширина плавно идёт от width внизу до width-1 вверху."""
    layers = 8
    elements = []
    for i in range(layers):
        w = width - i / (layers - 1)
        c0, c1 = 8 - w / 2, 8 + w / 2
        y0, y1 = i * 2, (i + 1) * 2
        u0, u1 = 8 - w / 2, 8 + w / 2
        v0, v1 = 16 - (i + 1) * 2, 16 - i * 2
        side = face([u0, v0, u1, v1], "#side")
        end = face([u0, u0, u1, u1], "#end")
        elements.append({
            "from": [c0, y0, c0],
            "to": [c1, y1, c1],
            "faces": {
                "north": side, "south": side, "east": side, "west": side,
                "up": end, "down": end,
            },
        })
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "particle": f"{NS}:block/oak_log",
            "side": f"{NS}:block/oak_log",
            "end": f"{NS}:block/oak_log_top",
        },
        "elements": elements,
    }


# ---------- модели ветвей ----------

def branch_model(width, kind):
    c = 8 - width / 2
    end = 16 - c
    ext = 7.0
    side_uv = [c, 0, end, 16]
    center_uv = [c, c, end, end]
    end_uv = [c, c, end, end]
    side = lambda: face(side_uv, "#side")
    tip = lambda face_name: {face_name: face(end_uv, "#end")}

    if kind == "center":
        elements = [{
            "from": [c, c, c], "to": [end, end, end],
            "faces": {d: face(center_uv, "#side") for d in ("north", "south", "east", "west", "up", "down")},
        }]
    elif kind == "inventory":
        elements = [{
            "from": [c, 0, c], "to": [end, 16, end],
            "faces": {
                "north": side(), "south": side(), "east": side(), "west": side(),
                "up": face(end_uv, "#end"), "down": face(end_uv, "#end"),
            },
        }]
    elif kind == "up":
        elements = [{
            "from": [c, end, c], "to": [end, 16 + ext, end],
            "faces": {
                "north": side(), "south": side(), "east": side(), "west": side(),
                **tip("up"),
            },
        }]
    elif kind == "down":
        elements = [{
            "from": [c, -ext, c], "to": [end, c, end],
            "faces": {
                "north": side(), "south": side(), "east": side(), "west": side(),
                **tip("down"),
            },
        }]
    elif kind == "north":
        elements = [{
            "from": [c, c, -ext], "to": [end, end, c],
            "faces": {
                "east": side(), "west": side(), "up": side(), "down": side(),
                **tip("north"),
            },
        }]
    elif kind == "south":
        elements = [{
            "from": [c, c, end], "to": [end, end, 16 + ext],
            "faces": {
                "east": side(), "west": side(), "up": side(), "down": side(),
                **tip("south"),
            },
        }]
    elif kind == "west":
        elements = [{
            "from": [-ext, c, c], "to": [c, end, end],
            "faces": {
                "north": side(), "south": side(), "up": side(), "down": side(),
                **tip("west"),
            },
        }]
    elif kind == "east":
        elements = [{
            "from": [end, c, c], "to": [16 + ext, end, end],
            "faces": {
                "north": side(), "south": side(), "up": side(), "down": side(),
                **tip("east"),
            },
        }]
    else:
        raise ValueError(kind)
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "particle": f"{NS}:block/oak_log",
            "side": f"{NS}:block/oak_log",
            "end": f"{NS}:block/thin_oak_log_top",
        },
        "elements": elements,
    }


def branch_blockstate(family):
    return {"multipart": [
        {"apply": {"model": f"{NS}:block/{family}/center"}},
        *[{"when": {side: "true"}, "apply": {"model": f"{NS}:block/{family}/{side}"}}
          for side in ("up", "down", "north", "south", "east", "west")],
    ]}


def assets():
    for width in range(4, 17):
        write(f"assets/{NS}/models/block/experimental_tree_trunk/thickness_{width}.json", trunk_model(width))
    write(f"assets/{NS}/blockstates/experimental_tree_trunk.json", {
        "variants": {f"thickness={w}": {"model": f"{NS}:block/experimental_tree_trunk/thickness_{w}"}
                     for w in range(4, 17)}
    })
    write(f"assets/{NS}/models/item/experimental_tree_trunk.json", {
        "parent": f"{NS}:block/experimental_tree_trunk/thickness_12"
    })

    for family, width in (("experimental_tree_branch", 6), ("experimental_tree_twig", 4)):
        for kind in ("center", "up", "down", "north", "south", "east", "west", "inventory"):
            write(f"assets/{NS}/models/block/{family}/{kind}.json", branch_model(width, kind))
        write(f"assets/{NS}/blockstates/{family}.json", branch_blockstate(family))
        write(f"assets/{NS}/models/item/{family}.json", {"parent": f"{NS}:block/{family}/inventory"})

    write(f"assets/{NS}/models/block/experimental_tree_leaves.json", {
        "parent": f"{NS}:block/leaves_with_cross",
        "render_type": "minecraft:cutout_mipped",
        "textures": {
            "all": f"{NS}:block/oak_leaves",
            "overlay": f"{NS}:block/oak_leaves_overlay",
        },
    })
    write(f"assets/{NS}/blockstates/experimental_tree_leaves.json",
          {"variants": {"": {"model": f"{NS}:block/experimental_tree_leaves"}}})
    write(f"assets/{NS}/models/item/experimental_tree_leaves.json",
          {"parent": f"{NS}:block/experimental_tree_leaves"})

    write(f"assets/{NS}/models/block/experimental_tree_sapling.json", {
        "parent": "minecraft:block/cross",
        "textures": {"cross": f"{NS}:block/oak_sapling"},
        "render_type": "minecraft:cutout",
    })
    write(f"assets/{NS}/blockstates/experimental_tree_sapling.json",
          {"variants": {"": {"model": f"{NS}:block/experimental_tree_sapling"}}})
    write(f"assets/{NS}/models/item/experimental_tree_sapling.json",
          {"parent": f"{NS}:block/experimental_tree_sapling"})


def data():
    for name in ("experimental_tree_trunk", "experimental_tree_branch", "experimental_tree_twig",
                 "experimental_tree_leaves", "experimental_tree_sapling"):
        if name == "experimental_tree_leaves":
            leaves = read(f"data/{NS}/loot_table/blocks/oak_leaves.json")
            leaves["random_sequence"] = f"{NS}:blocks/{name}"
            leaves["pools"][0]["entries"][0]["children"][0]["name"] = f"{NS}:experimental_tree_leaves"
            leaves["pools"][0]["entries"][0]["children"][1]["name"] = f"{NS}:experimental_tree_sapling"
            write(f"data/{NS}/loot_table/blocks/{name}.json", leaves)
        else:
            write(f"data/{NS}/loot_table/blocks/{name}.json", {
                "type": "minecraft:block",
                "pools": [{
                    "rolls": 1.0, "bonus_rolls": 0.0,
                    "entries": [{"type": "minecraft:item", "name": f"{NS}:{name}"}],
                    "conditions": [{"condition": "minecraft:survives_explosion"}],
                }],
                "random_sequence": f"{NS}:blocks/{name}",
            })

    write(f"data/{NS}/worldgen/configured_feature/experimental_tree.json",
          {"type": f"{NS}:experimental_tree", "config": {}})

    trunk, branch, twig, leaves, sapling = (
        f"{NS}:experimental_tree_trunk", f"{NS}:experimental_tree_branch", f"{NS}:experimental_tree_twig",
        f"{NS}:experimental_tree_leaves", f"{NS}:experimental_tree_sapling",
    )
    tag("block", "minecraft:logs", [trunk])
    tag("block", "minecraft:logs_that_burn", [trunk])
    tag("block", "minecraft:mineable/axe", [trunk, branch, twig])
    tag("item", "minecraft:logs", [trunk])
    tag("item", "minecraft:logs_that_burn", [trunk])
    tag("block", f"{NS}:thin_logs", [branch, twig])
    tag("item", f"{NS}:thin_logs", [branch, twig])
    tag("block", "minecraft:leaves", [leaves])
    tag("block", "minecraft:mineable/hoe", [leaves])
    tag("block", "minecraft:replaceable_by_trees", [leaves])
    tag("block", "minecraft:saplings", [sapling])
    tag("item", "minecraft:saplings", [sapling])


def lang():
    for code, index in (("ru_ru", 0), ("en_us", 1)):
        rel = f"assets/{NS}/lang/{code}.json"
        data = read(rel, {})
        for key, texts in LANG.items():
            data[key] = texts[index]
        write(rel, data)


if __name__ == "__main__":
    assets()
    data()
    lang()
    print("ok")
