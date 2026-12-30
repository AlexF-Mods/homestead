#!/usr/bin/env python3
"""Genera las variantes de madera (silla, mesa y cómoda) y de color (sofá y cortina).

Uso, desde la carpeta del mod: python3 tools/build_variants.py
Recolorea las texturas base y deriva los modelos de los originales, así que un cambio en ellos se hereda.
Las listas deben coincidir con core/FurnitureVariants. Es determinista.
"""
import json, os, struct, zlib

ID = 'homestead'
RES = 'src/main/resources/'
ASSETS, DATA = f'{RES}assets/{ID}/', f'{RES}data/{ID}/'

# ---------- PNG ----------
def read_png(name):
    raw = open(f'{ASSETS}textures/{name}.png', 'rb').read()
    w, h, depth, kind = struct.unpack('>IIBB', raw[16:26])
    assert depth == 8 and kind in (2, 6), name
    n = 4 if kind == 6 else 3
    pos, data = 8, b''
    while pos < len(raw):
        size, tag = struct.unpack('>I4s', raw[pos:pos + 8])
        if tag == b'IDAT':
            data += raw[pos + 8:pos + 8 + size]
        pos += size + 12
    data, stride, prev, rows = zlib.decompress(data), w * n, bytearray(w * n), []
    for y in range(h):
        f, line = data[y * (stride + 1)], bytearray(data[y * (stride + 1) + 1:(y + 1) * (stride + 1)])
        for i in range(stride):
            a, b, c = line[i - n] if i >= n else 0, prev[i], prev[i - n] if i >= n else 0
            p = a + b - c
            paeth = min((abs(p - a), 0, a), (abs(p - b), 1, b), (abs(p - c), 2, c))[2]
            line[i] = (line[i] + (0, a, b, (a + b) // 2, paeth)[f]) & 255
        rows.append([(*line[i:i + n], 255)[:4] for i in range(0, stride, n)])
        prev = line
    return rows


def write_png(name, rows):
    chunk = lambda tag, d: struct.pack('>I', len(d)) + tag + d + struct.pack('>I', zlib.crc32(tag + d))
    raw = b''.join(b'\0' + b''.join(bytes(p) for p in row) for row in rows)
    path = f'{ASSETS}textures/{name}.png'
    with open(path, 'wb') as out:
        out.write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', len(rows[0]), len(rows), 8, 6, 0, 0, 0))
                  + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


def recolor(source, target, color, reference):
    """Cambia el color y conserva la luz: {@code reference} es la luz del tono medio de la textura original."""
    def change(p):
        r, g, b, a = p
        if a == 0 or r > 205 and 170 < g < r and b < 150:  # tiradores de latón
            return p
        light = (max(r, g, b) / reference) ** 0.85
        return (*(max(0, min(255, round(c * light))) for c in color), a)
    write_png(target, [[change(p) for p in row] for row in read_png(source)])


def dump(path, value):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as out:
        out.write(json.dumps(value, indent='\t', ensure_ascii=False) + '\n')


def load(path):
    return json.load(open(path, encoding='utf-8'))


# id: (color, nombre en español, nombre en inglés)
WOODS = {
    'spruce': ((120, 88, 52), 'abeto', 'Spruce'), 'birch': ((204, 186, 130), 'abedul', 'Birch'),
    'jungle': ((168, 120, 86), 'jungla', 'Jungle'), 'acacia': ((178, 96, 54), 'acacia', 'Acacia'),
    'dark_oak': ((78, 52, 28), 'roble oscuro', 'Dark Oak'), 'pale_oak': ((226, 216, 210), 'roble pálido', 'Pale Oak'),
    'cherry': ((230, 180, 172), 'cerezo', 'Cherry'), 'mangrove': ((130, 58, 52), 'mangle', 'Mangrove'),
    'poplar': ((204, 158, 96), 'álamo', 'Poplar'), 'bamboo': ((204, 182, 84), 'bambú', 'Bamboo'),
    'crimson': ((124, 56, 84), 'madera carmesí', 'Crimson'), 'warped': ((48, 122, 114), 'madera distorsionada', 'Warped')}
# id: (color, masculino, femenino, nombre en inglés)
COLORS = {
    'white': ((232, 234, 234), 'blanco', 'blanca', 'White'), 'orange': ((236, 122, 28), 'naranja', 'naranja', 'Orange'),
    'magenta': ((186, 72, 178), 'magenta', 'magenta', 'Magenta'), 'light_blue': ((70, 172, 216), 'azul claro', 'azul claro', 'Light Blue'),
    'yellow': ((244, 196, 48), 'amarillo', 'amarilla', 'Yellow'), 'lime': ((122, 184, 34), 'verde lima', 'verde lima', 'Lime'),
    'pink': ((236, 146, 172), 'rosado', 'rosada', 'Pink'), 'gray': ((78, 84, 88), 'gris', 'gris', 'Gray'),
    'light_gray': ((150, 150, 144), 'gris claro', 'gris claro', 'Light Gray'), 'cyan': ((26, 142, 148), 'cian', 'cian', 'Cyan'),
    'purple': ((124, 48, 172), 'morado', 'morada', 'Purple'), 'blue': ((56, 62, 160), 'azul', 'azul', 'Blue'),
    'brown': ((118, 76, 46), 'marrón', 'marrón', 'Brown'), 'green': ((88, 112, 32), 'verde', 'verde', 'Green'),
    'red': ((172, 42, 38), 'rojo', 'roja', 'Red'), 'black': ((36, 36, 42), 'negro', 'negra', 'Black')}
# mueble: texturas {hueco del modelo: archivo}, modelos, material de su receta
FURNITURE = {
    'chair': ({'chair': 'chair'}, ['chair'], 'planks'),
    'table': ({'table': 'table'}, ['table_inventory', 'table_top', 'table_leg_ne', 'table_leg_nw', 'table_leg_se', 'table_leg_sw'], 'planks'),
    'drawer': ({'side': 'drawer', 'front': 'drawer_front'}, ['drawer'], 'planks'),
    'sofa': ({'sofa': 'sofa'}, ['sofa_' + s for s in ('single', 'straight', 'end_left', 'end_right', 'inner_left', 'inner_right', 'outer_left', 'outer_right')], 'wool'),
    'curtain': ({'curtain': 'curtain'}, ['curtain_closed', 'curtain_open'], 'wool')}
LIGHT = {'planks': 165, 'sofa': 150, 'curtain': 185}


def rename(value, kind, block):
    """Cambia {@code homestead:block/<modelo>} por el de la variante en cualquier JSON."""
    names = FURNITURE[kind][1]
    if isinstance(value, dict):
        return {k: rename(v, kind, block) for k, v in value.items()}
    if isinstance(value, list):
        return [rename(v, kind, block) for v in value]
    for name in names:
        if value == f'{ID}:block/{name}':
            return f'{ID}:block/{block}{name[len(kind):]}'
    return f'{ID}:{block}' if value == f'{ID}:{kind}' else value


def variant(kind, option, color):
    textures, models, material = FURNITURE[kind]
    block = f'{kind}_{option}'
    slots = {}
    for slot, texture in textures.items():
        target = block + texture[len(kind):]
        recolor(f'block/{texture}', f'block/{target}', color, LIGHT.get(kind, LIGHT.get(material)))
        slots[slot] = f'{ID}:block/{target}'
    slots['particle'] = f'{ID}:block/{block}'
    for name in models:
        dump(f'{ASSETS}models/block/{block}{name[len(kind):]}.json', {'parent': f'{ID}:block/{name}', 'textures': slots})
    dump(f'{ASSETS}blockstates/{block}.json', rename(load(f'{ASSETS}blockstates/{kind}.json'), kind, block))
    dump(f'{ASSETS}items/{block}.json', rename(load(f'{ASSETS}items/{kind}.json'), kind, block))
    loot = rename(load(f'{DATA}loot_table/blocks/{kind}.json'), kind, block)
    loot['random_sequence'] = f'{ID}:blocks/{block}'
    dump(f'{DATA}loot_table/blocks/{block}.json', loot)
    recipe = rename(load(f'{DATA}recipe/{kind}.json') if material == 'planks' else SOFT_RECIPES[kind], kind, block)
    recipe['key']['P' if material == 'planks' else 'W'] = f'minecraft:{option}_{material}'
    recipe['group'] = f'{ID}:{kind}'
    dump(f'{DATA}recipe/{block}.json', recipe)
    return block


SOFT_RECIPES = {
    'sofa': {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': ['W  ', 'WWW', 'P P'],
             'key': {'W': '', 'P': '#minecraft:planks'}, 'result': {'id': f'{ID}:sofa', 'count': 1}},
    'curtain': {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': ['SSS', 'WWW', 'WWW'],
                'key': {'S': 'minecraft:stick', 'W': ''}, 'result': {'id': f'{ID}:curtain', 'count': 3}}}


def dye(kind, result, ingredient, suffix=''):
    dump(f'{DATA}recipe/{result}{suffix}.json', {
        'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'group': f'{ID}:dye_{kind}',
        'ingredients': [f'#{ID}:{kind}s', ingredient], 'result': {'id': f'{ID}:{result}', 'count': 1}})


def tag(registry, name, values, namespace=ID):
    dump(f'{RES}data/{namespace}/tags/{registry}/{name}.json', {'replace': False, 'values': values})


def build():
    names, made = {}, {kind: [] for kind in FURNITURE}
    for option, (color, es, en) in WOODS.items():
        for kind, es_kind, en_kind in (('chair', 'Silla', 'Chair'), ('table', 'Mesa', 'Table'), ('drawer', 'Cómoda', 'Chest of Drawers')):
            block = variant(kind, option, color)
            made[kind].append(block)
            names[block] = (f'{es_kind} de {es}', f'{en} {en_kind}')
    for option, (color, male, female, en) in COLORS.items():
        for kind, es, en_kind in (('sofa', f'Sofá {male}', 'Sofa'), ('curtain', f'Cortina {female}', 'Curtain')):
            block = variant(kind, option, color)
            made[kind].append(block)
            names[block] = (es, f'{en} {en_kind}')
            dye(kind, block, f'minecraft:{option}_dye', '_from_dye')
    # Los originales: cualquier tablón sin variante propia, y los dos tonos que no son de tinte
    tag('item', 'variant_planks', [f'minecraft:{w}_planks' for w in WOODS])
    for kind in ('chair', 'table', 'drawer'):
        path = f'{DATA}recipe/{kind}.json'
        recipe = load(path)
        recipe['key']['P'] = {'fabric:type': 'fabric:difference', 'base': '#minecraft:planks', 'subtracted': f'#{ID}:variant_planks'}
        recipe['group'] = f'{ID}:{kind}'
        dump(path, recipe)
    for kind, ingredient in (('sofa', 'minecraft:beetroot'), ('curtain', 'minecraft:lapis_lazuli')):
        tag('item', kind + 's', [f'{ID}:{b}' for b in [kind] + made[kind]])
        dye(kind, kind, ingredient)
    path = f'{RES}data/minecraft/tags/block/mineable/axe.json'
    axe = load(path)
    axe['values'] += [v for v in (f'{ID}:{b}' for blocks in made.values() for b in blocks) if v not in axe['values']]
    dump(path, axe)
    for lang in ('en_us', 'es_co', 'es_es', 'es_ar', 'es_mx'):
        path = f'{ASSETS}lang/{lang}.json'
        texts = load(path)
        for block, pair in names.items():
            text = pair[lang == 'en_us']
            texts[f'block.{ID}.{block}'] = text.replace('marrón', 'café') if lang in ('es_co', 'es_mx') else text
        texts[f'block.{ID}.sofa'] = 'Wine Sofa' if lang == 'en_us' else 'Sofá vinotinto'
        texts[f'block.{ID}.curtain'] = 'Indigo Curtain' if lang == 'en_us' else 'Cortina índigo'
        texts[f'itemGroup.{ID}.{ID}'] = 'Homestead'
        dump(path, texts)
    print(len(names), 'variantes')


if __name__ == '__main__':
    build()
