"""
Случайный поворот текстур, как у ванильных блоков: дёрн — как трава (поворот вокруг вертикали), почвы — как земля
(поворот вокруг вертикали), песок и гравий — тоже поворот вокруг вертикали, породы — как камень (модель и её зеркальная копия, повёрнутые на 0° и 180°).
Пишет блокстейты (и зеркальные модели пород <порода>_mirrored). Мрамор не зеркалится и не поворачивается:
у прожилок направление, отражённая копия ломает рисунок.

Запуск из корня проекта:  python scripts/gen_rotations.py
"""
import json
import os
from copy import deepcopy

from PIL import Image

NS = "trailcraft"
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", NS)
TEX = os.path.join(ROOT, "textures", "block")
SOILS = ["zheltozem", "burozem", "chernozem", "loam", "clay_white", "clay_blue", "clay_red", "clay_gray", "peat"]
# у глины сама глина статичная: поворачивается только трава (верх), боковая трава тоже одна
CLAYS = {"clay_white", "clay_blue", "clay_red", "clay_gray"}
SANDS = ["sand_gray", "sand_red", "sand_white", "sand_yellow"]
GRAVELS = [f"{r}_gravel" for r in ["andesite", "basalt", "chalk", "diorite", "dolomite", "gabbro", "granite",
                                     "gray_granite", "limestone", "marble", "sandstone", "shale"]]
ROCKS = ["andesite", "chalk", "diorite", "dolomite", "gabbro", "granite", "gray_granite", "marble",
         "sandstone", "shale"]
# мрамор не зеркалится: у прожилок направление, отражённая копия и поворот на 180° ломают рисунок
NO_MIRROR = {"marble"}


def write(rel, data):
    p = os.path.join(ROOT, *rel.split("/"))
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write("\n")


def turned(model):
    """Как ванильные земля и трава: четыре поворота вокруг вертикали."""
    return {"variants": {"": [{"model": model}] + [{"model": model, "y": y} for y in (90, 180, 270)]}}


def rotate_texture(name, angle):
    src = os.path.join(TEX, f"{name}.png")
    dst = os.path.join(TEX, f"{name}_{angle // 90}.png")
    Image.open(src).convert("RGBA").rotate(-angle, expand=False).save(dst)


def soil_rotation(soil):
    """Четыре варианта дёрна: верх (turf_top) поворачивается всегда, почва — кроме глины, боковая трава — никогда."""
    with open(os.path.join(ROOT, "models", "block", f"{soil}_grass.json"), encoding="utf-8") as f:
        grass_template = json.load(f)
    static_soil = soil in CLAYS
    variants = []
    for n, angle in enumerate((0, 90, 180, 270)):
        if not static_soil:
            rotate_texture(soil, angle)
            write(f"models/block/{soil}_{n}.json",
                  {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{soil}_{n}"}})
        soil_tex = f"{NS}:block/{soil}" if static_soil else f"{NS}:block/{soil}_{n}"
        grass = deepcopy(grass_template)
        grass["textures"] = {
            "particle": soil_tex,
            "bottom": soil_tex,
            "top": f"{NS}:block/turf_top_{n}",
            "side": soil_tex,
            "overlay": f"{NS}:block/turf_side",
        }
        write(f"models/block/{soil}_grass_{n}.json", grass)
        variants.append({"model": f"{NS}:block/{soil}_{n}"})
    if static_soil:
        write(f"blockstates/{soil}.json", {"variants": {"": {"model": f"{NS}:block/{soil}"}}})
    else:
        write(f"blockstates/{soil}.json", {"variants": {"": variants}})
    write(f"blockstates/{soil}_grass.json",
          {"variants": {"": [{"model": f"{NS}:block/{soil}_grass_{n}"} for n in range(4)]}})


def main():
    # верх дёрна поворачиваем вместе с почвой, боковую траву — нет
    for n, angle in enumerate((0, 90, 180, 270)):
        rotate_texture("turf_top", angle)
        os.replace(os.path.join(TEX, f"turf_top_{angle // 90}.png"), os.path.join(TEX, f"turf_top_{n}.png"))
    for soil in SOILS:
        soil_rotation(soil)
    for block in SANDS + GRAVELS:
        write(f"blockstates/{block}.json", turned(f"{NS}:block/{block}"))
    for rock in ROCKS:
        model = f"{NS}:block/{rock}"
        if rock in NO_MIRROR:
            write(f"blockstates/{rock}.json", {"variants": {"": {"model": model}}})
            continue
        write(f"models/block/{rock}_mirrored.json",
              {"parent": "minecraft:block/cube_mirrored_all", "textures": {"all": f"{NS}:block/{rock}"}})
        mirrored = f"{NS}:block/{rock}_mirrored"
        write(f"blockstates/{rock}.json", {"variants": {"": [
            {"model": model}, {"model": mirrored}, {"model": model, "y": 180}, {"model": mirrored, "y": 180}]}})
    print("ok")


if __name__ == "__main__":
    main()
