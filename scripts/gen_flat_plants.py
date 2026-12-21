"""Плоские иконки растений: база умножается на цвет травы, сверху — overlay (цветы/ягоды).
Модели блоков при этом остаются объёмными; плоскими становятся только предметы и выброшенные растения.
Кактус сюда не входит — он выпадает блоком, как ванильный."""
from PIL import Image
import json
import os

NS = 'trailcraft'
ROOT = 'src/main/resources/assets/trailcraft'
GRASS = (0x91, 0xBD, 0x59)

# item -> (текстура основы, есть ли overlay)
PLANTS = {
    'cattail': ('cattail_top', True),
    'wild_jute': ('wild_jute_top', True),
    'columbine': ('columbine', True),
    'millet': ('millet', True),
    'nettle': ('nettle', True),
    'plantain': ('plantain', True),
    'wormwood': ('wormwood', True),
    # Сорняки из архива: основа серая (красится травой), цветки/колоски — overlay.
    'quackgrass': ('quackgrass', True),
    'annual_bluegrass': ('annual_bluegrass', True),
    'coltsfoot': ('coltsfoot', False),
    'ragweed': ('ragweed', False),
    'mugwort': ('mugwort', True),
    'amaranth': ('amaranth', True),
    'horseweed': ('horseweed', True),
    'sandbur': ('sandbur', True),
    'puncturevine': ('puncturevine', True),
    'yarrow': ('yarrow', False),
    'wild_carrot': ('wild_carrot', True),
    'wild_potato': ('wild_potato', True),
    'blackberry_bush': ('blackberry_bush_stage3', True),
    'cloudberry_bush': ('cloudberry_bush_stage3', True),
    'currant_bush': ('currant_bush_stage3', True),
    'gooseberry_bush': ('gooseberry_bush_stage3', True),
}


def load(path):
    return Image.open(os.path.join(ROOT, 'textures', 'block', path + '.png')).convert('RGBA')


os.makedirs(os.path.join(ROOT, 'textures', 'item'), exist_ok=True)
for item, (tex, overlay) in PLANTS.items():
    base = load(tex)
    px = base.load()
    for y in range(base.height):
        for x in range(base.width):
            r, g, b, a = px[x, y]
            px[x, y] = (r * GRASS[0] // 255, g * GRASS[1] // 255, b * GRASS[2] // 255, a)
    if overlay:
        base.alpha_composite(load(tex + '_overlay'))
    base.save(os.path.join(ROOT, 'textures', 'item', item + '.png'))
    model = os.path.join(ROOT, 'models', 'item', item + '.json')
    with open(model, 'w', encoding='utf-8') as f:
        json.dump({"parent": "minecraft:item/generated",
                   "textures": {"layer0": f"{NS}:item/{item}"}}, f, indent=2, ensure_ascii=False)
print('ok')
