"""Вода менее прозрачная: копии ванильных текстур воды с поднятой непрозрачностью.

Ванильная вода имеет альфу 180 из 255 (около 0,71) — сквозь неё слишком хорошо видно дно.
Скрипт берёт ванильные water_still и water_flow и поднимает альфу до ALPHA, цвет не трогает.
Рядом кладётся ванильный .mcmeta: без него игра считает текстуру статичной и показывает
всю полосу кадров сжатой в один блок.

Запуск из корня проекта:  python scripts/gen_water.py   (нужен Pillow)
"""
import io
import os
import sys
import zipfile

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_create_compat import find_jar  # noqa: E402

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
MC_DST = os.path.join(ROOT, "src", "main", "resources", "assets", "minecraft", "textures", "block")
SEA_DST = os.path.join(ROOT, "src", "main", "resources", "assets", "trailcraft", "textures", "block")
# Пресная вода плотнее ванильной, а морская — заметно прозрачнее: у неё своя текстура
# (trailcraft:block/sea_water_still/flow), чтобы сквозь море было видно дно.
ALPHA = 230         # было 180 у ванили; больше — вода плотнее
SEA_ALPHA = 140     # морская вода: 55 % непрозрачности, дно хорошо видно
NAMES = ("water_still", "water_flow")


def write_texture(jar, name, alpha, dst, target_name):
    im = Image.open(io.BytesIO(jar.read(f"assets/minecraft/textures/block/{name}.png"))).convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            px[x, y] = (r, g, b, alpha if a else 0)
    im.save(os.path.join(dst, target_name + ".png"))
    # без .mcmeta в том же пакете анимация не работает — текстура показывается одним кадром
    mcmeta = jar.read(f"assets/minecraft/textures/block/{name}.png.mcmeta").decode("utf-8")
    with open(os.path.join(dst, target_name + ".png.mcmeta"), "w", encoding="utf-8", newline="\n") as f:
        f.write(mcmeta)


def main():
    jar = zipfile.ZipFile(find_jar("minecraft_1.21.1_client.jar"))
    os.makedirs(MC_DST, exist_ok=True)
    os.makedirs(SEA_DST, exist_ok=True)
    for name in NAMES:
        write_texture(jar, name, ALPHA, MC_DST, name)
        sea_name = name.replace("water_", "sea_water_")
        write_texture(jar, name, SEA_ALPHA, SEA_DST, sea_name)
    print("ok")


if __name__ == "__main__":
    main()
