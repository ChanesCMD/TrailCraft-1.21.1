"""Текстуры зубил (медь, бронза, железо, сталь) — из scripts/templates/chisel_base.png: форма одна,
головка красится в оттенки материала с готовых инструментов (копья, *_spear.png), черенок остаётся деревянным."""
import json
import os

from tool_textures import load, recolor_head

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
TEMPLATES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "templates")
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "trailcraft")
TEX = os.path.join(ASSETS, "textures", "item")
MODELS = os.path.join(ASSETS, "models", "item")

# Оттенки головки — как у копий этого материала (от тёмного к светлому): см. *_spear.png
PALETTES = {
    "copper": [(78, 36, 22), (148, 70, 42), (192, 106, 62), (224, 140, 92), (246, 184, 142)],
    "bronze": [(62, 40, 8), (126, 84, 32), (168, 118, 50), (204, 154, 78), (238, 200, 130)],
    "iron": [(53, 53, 53), (134, 134, 134), (188, 188, 188), (218, 218, 218), (255, 255, 255)],
    "steel": [(30, 34, 40), (82, 90, 102), (124, 135, 148), (166, 178, 191), (224, 233, 242)],
}

NAMES = {
    "copper": ("Медное зубило", "Copper Chisel"),
    "bronze": ("Бронзовое зубило", "Bronze Chisel"),
    "iron": ("Железное зубило", "Iron Chisel"),
    "steel": ("Стальное зубило", "Steel Chisel"),
}

base = load(os.path.join(TEMPLATES, "chisel_base.png"))
for material, palette in PALETTES.items():
    recolor_head(base, palette).save(os.path.join(TEX, f"{material}_chisel.png"))
    with open(os.path.join(MODELS, f"{material}_chisel.json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump({"parent": "minecraft:item/handheld", "textures": {"layer0": f"trailcraft:item/{material}_chisel"}}, f, indent=2)
        f.write("\n")

for code, idx in (("ru_ru", 0), ("en_us", 1)):
    path = os.path.join(ASSETS, "lang", f"{code}.json")
    with open(path, encoding="utf-8") as f:
        data = json.load(f)
    for material, names in NAMES.items():
        data[f"item.trailcraft.{material}_chisel"] = names[idx]
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write("\n")
print("ok")
