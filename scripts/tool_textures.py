"""Общая перекраска инструментов: черенок остаётся деревянным, головка красится в оттенки материала.

Цвета черенка — как у остальных инструментов (обработанная палка). Головка исходной текстуры
(все непрозрачные пиксели, кроме черенка) раскладывается по яркости и перекрашивается в палитру
материала; палитры берутся с готовых инструментов — копий (scripts/gen_casting.py, *_spear.png),
чтобы у всех инструментов одного материала были одни и те же оттенки.
"""
from PIL import Image

# Цвета черенка обработанной палки — их не трогаем (как HANDLE в gen_casting.py)
HANDLE = {(69, 48, 26), (107, 76, 40), (143, 106, 58), (184, 148, 90), (212, 176, 122)}


def luma(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def load(path):
    return Image.open(path).convert("RGBA")


def recolor_head(img, palette):
    """Перекрасить головку: уникальные цвета головки по яркости → палитра материала по яркости."""
    palette = sorted(palette, key=luma)
    colors = sorted({px[:3] for px in img.get_flattened_data() if px[3] and px[:3] not in HANDLE}, key=luma)
    if not colors:
        return img.copy()
    mapping = {}
    for i, color in enumerate(colors):
        index = round(i * (len(palette) - 1) / max(1, len(colors) - 1))
        mapping[color] = palette[index]
    out = Image.new("RGBA", img.size)
    for y in range(img.height):
        for x in range(img.width):
            pixel = img.getpixel((x, y))
            if pixel[3]:
                out.putpixel((x, y), mapping.get(pixel[:3], pixel[:3]) + (255,))
    return out
