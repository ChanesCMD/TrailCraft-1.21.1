"""Фоны вкладок и плашек в стиле кнопки-образца: тёмно-серая плашка, чёрная рамка,
белая рамка при наведении, светлый блик сверху-слева и тёмная тень снизу-справа.

Текстуры 16×16 рассчитаны на nine-slice с рамкой 2 px: из них рисуются и квадратные
вкладки 14×14, и плашки 72×13 (UiDraw.tabBackground).
Запуск из корня проекта: python scripts/gen_tab_textures.py
"""
from PIL import Image
import os

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
TEX = os.path.join(ROOT, "assets", "trailcraft", "textures", "gui")
SIZE = 16
BORDER = 2

# Значения как на кнопке-образце: обычная — #6F6F6F с рамкой #000000,
# наведение — #757575 с рамкой #FFFFFF.
NORMAL = {"fill": 111, "light": 170, "shadow": 86, "border": 0}
HOVER = {"fill": 117, "light": 175, "shadow": 92, "border": 255}

# Небольшая неравномерность заливки, как у ванильной кнопки.
NOISE = (
    (0, -1, 0, 0),
    (-1, 0, 0, 1),
    (0, 0, 1, 0),
    (0, 1, 0, -1),
)


def make(palette):
    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    px = img.load()

    # Заливка.
    for y in range(BORDER, SIZE - BORDER):
        for x in range(BORDER, SIZE - BORDER):
            v = palette["fill"] + NOISE[(y - BORDER) % 4][(x - BORDER) % 4]
            px[x, y] = (v, v, v, 255)

    # Внутренняя фаска.
    for i in range(1, SIZE - 1):
        px[i, 1] = (palette["light"],) * 3 + (255,)
        px[i, SIZE - 2] = (palette["shadow"],) * 3 + (255,)
        px[1, i] = (palette["light"],) * 3 + (255,)
        px[SIZE - 2, i] = (palette["shadow"],) * 3 + (255,)

    # Внешняя рамка.
    for i in range(SIZE):
        px[i, 0] = (palette["border"],) * 3 + (255,)
        px[i, SIZE - 1] = (palette["border"],) * 3 + (255,)
        px[0, i] = (palette["border"],) * 3 + (255,)
        px[SIZE - 1, i] = (palette["border"],) * 3 + (255,)
    return img


def main():
    os.makedirs(TEX, exist_ok=True)
    make(NORMAL).save(os.path.join(TEX, "tab_normal.png"))
    make(HOVER).save(os.path.join(TEX, "tab_hover.png"))
    print("ok")


if __name__ == "__main__":
    main()
