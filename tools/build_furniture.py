#!/usr/bin/env python3
"""Genera mecedora, cama colonial, armario, nevera, televisor y lámpara: texturas, modelos y datos.

Uso, desde la carpeta del mod: python3 tools/build_furniture.py
Las cajas de los modelos se escriben a mano aquí; las de colisión están en core/FurnitureBoxes. Es determinista.
"""
import random

from build_variants import ASSETS, DATA, ID, RES, dump, load, tag, write_png


class Canvas:
    def __init__(self, seed, w=16, h=16, base=None):
        self.rng, self.w, self.h = random.Random(seed), w, h
        self.px = [[(0, 0, 0, 0)] * w for _ in range(h)]
        if base:
            self.rect(0, 0, w, h, base)

    def rect(self, x, y, w, h, color, noise=3):
        for j in range(y, y + h):
            for i in range(x, x + w):
                d = self.rng.randint(-noise, noise)
                self.px[j][i] = (*(max(0, min(255, c + d)) for c in color), 255)

    def panel(self, x, y, w, h, base):
        """Tablero con luz arriba a la izquierda, sombra abajo a la derecha y contorno oscuro."""
        self.rect(x, y, w, h, shade(base, .5))
        self.rect(x + 1, y + 1, w - 2, h - 2, shade(base, 1.22))
        self.rect(x + 2, y + 2, w - 3, h - 3, shade(base, .76))
        self.rect(x + 2, y + 2, w - 4, h - 4, base)

    def save(self, name):
        write_png('block/' + name, self.px)


def shade(color, f):
    return tuple(max(0, min(255, round(c * f))) for c in color)


def box(frm, to, tex, uv=None, faces=None, **extra):
    """uv: una sola zona para todas las caras o un diccionario por cara; sin uv, la del propio bloque."""
    out = {}
    for f in faces or ('north', 'east', 'south', 'west', 'up', 'down'):
        face = {'texture': '#' + (tex if isinstance(tex, str) else tex.get(f, tex['*']))}
        zone = uv.get(f, uv.get('*')) if isinstance(uv, dict) else uv
        if zone:
            face['uv'] = zone
        out[f] = face
    return {'from': frm, 'to': to, 'faces': out, **extra}


def model(name, textures, elements, **extra):
    dump(f'{ASSETS}models/block/{name}.json', {'parent': 'minecraft:block/block', **extra, 'textures': {
        k: f'{ID}:block/{v}' for k, v in textures.items()}, 'elements': elements})


def states(name, options):
    """options: lista de (condición extra, modelo)."""
    variants = {}
    for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        for extra, ref in options:
            variants[f'facing={facing}' + extra] = {'model': f'{ID}:block/{ref}', **({'y': y} if y else {})}
    dump(f'{ASSETS}blockstates/{name}.json', {'variants': variants})


def item(name, ref):
    dump(f'{ASSETS}items/{name}.json', {'model': {'type': 'minecraft:model', 'model': f'{ID}:block/{ref}'}})


def loot(name, **state):
    entry = {'type': 'minecraft:item', 'name': f'{ID}:{name}'}
    if state:
        entry['condition'] = {'type': 'minecraft:match_block', 'blocks': f'{ID}:{name}', 'state': state}
    dump(f'{DATA}loot_table/blocks/{name}.json', {
        'type': 'minecraft:block', 'random_sequence': f'{ID}:blocks/{name}',
        'pools': [{'rolls': 1, 'condition': {'type': 'minecraft:survives_explosion'}, 'entries': [entry]}]})


def shaped(name, pattern, **key):
    dump(f'{DATA}recipe/{name}.json', {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': pattern,
                                      'key': key, 'result': {'id': f'{ID}:{name}', 'count': 1}})


WOOD = (124, 74, 40)


def mecedora():
    c = Canvas('mecedora', base=WOOD)
    for y in range(0, 16, 4):
        c.rect(0, y, 16, 1, shade(WOOD, 1.25))
        c.rect(0, y + 3, 16, 1, shade(WOOD, .72))
    c.save('mecedora')
    # Tejido de mimbre: cruces claras sobre huecos oscuros
    c = Canvas('mimbre', base=(214, 178, 112))
    for y in range(16):
        for x in range(16):
            if x % 2 and y % 2:
                c.rect(x, y, 1, 1, (164, 124, 70))
            elif (x + y) % 4 == 0:
                c.rect(x, y, 1, 1, (234, 204, 144))
    c.save('mecedora_mimbre')
    parts = []
    for x in (2, 12.5):
        far = x + 1.5
        parts += [box([x, .5, 2.5], [far, 1.5, 13.5], 'wood'), box([x, 1, 0], [far, 2, 2.75], 'wood'), box([x, 1, 13.25], [far, 2, 16], 'wood'),
                  box([x, 1.5, 2.5], [far, 12, 4], 'wood'), box([x, 1.5, 11.5], [far, 16, 13], 'wood'),
                  box([x - .25, 12, 2], [far + .25, 13, 12], 'wood')]
    parts += [box([3.5, 7, 2.5], [12.5, 8, 4], 'wood'), box([3.5, 7, 11.5], [12.5, 8, 13], 'wood'),
              box([3, 8, 2.5], [13, 9, 12], 'cane'), box([3.5, 9.5, 12], [12.5, 14.5, 12.5], 'cane'),
              box([3.5, 14.5, 11.5], [12.5, 16, 13], 'wood'), box([3.5, 3, 7], [12.5, 4, 8], 'wood')]
    model('mecedora', {'particle': 'mecedora', 'wood': 'mecedora', 'cane': 'mecedora_mimbre'}, parts)
    states('mecedora', [('', 'mecedora')])
    item('mecedora', 'mecedora')
    loot('mecedora')
    shaped('mecedora', ['P  ', 'PCP', 'S S'], P='#minecraft:planks', C='minecraft:sugar_cane', S='minecraft:stick')


def cama_colonial():
    base = (112, 64, 34)
    c = Canvas('cama_madera', base=base)
    for y in range(0, 16, 4):
        c.rect(0, y, 16, 1, shade(base, 1.28))
        c.rect(0, y + 3, 16, 1, shade(base, .7))
    c.save('cama_colonial')
    # Tablero tallado: marco, dos cuarterones y una flor en el centro
    c = Canvas('cama_tallada', base=base)
    c.panel(0, 0, 16, 16, base)
    c.panel(1, 2, 4, 12, shade(base, 1.08))
    c.panel(11, 2, 4, 12, shade(base, 1.08))
    dark, light, gold = shade(base, .58), shade(base, 1.5), (206, 158, 74)
    c.rect(5, 2, 6, 12, shade(base, .86))
    for x, y in ((7, 4), (8, 4), (5, 7), (5, 8), (10, 7), (10, 8), (7, 11), (8, 11)):
        c.rect(x, y, 1, 1, light)
    for x, y in ((6, 5), (9, 5), (6, 10), (9, 10)):
        c.rect(x, y, 1, 1, dark)
    c.rect(6, 6, 4, 4, light)
    c.rect(7, 7, 2, 2, gold)
    c.save('cama_colonial_tallada')
    # Colcha de lino con puntadas en rombo
    linen = (238, 230, 212)
    c = Canvas('cama_colcha', base=linen)
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 == 0 or (x - y) % 8 == 0:
                c.rect(x, y, 1, 1, shade(linen, .88))
    c.save('cama_colonial_colcha')
    # Manta tejida a rayas; la última fila es el fleco
    c = Canvas('cama_manta')
    stripes = [(176, 38, 40)] * 3 + [(238, 184, 52)] * 2 + [(30, 74, 130)] * 3 + [(240, 232, 214)] + [(44, 118, 74)] * 3 + [(238, 184, 52)] * 2 + [(176, 38, 40)] * 2
    for y, color in enumerate(stripes):
        for x in range(16):
            c.rect(x, y, 1, 1, shade(color, 1 if (x + y) % 2 else .88))
    c.save('cama_colonial_manta')

    tex = {'particle': 'cama_colonial', 'wood': 'cama_colonial', 'carved': 'cama_colonial_tallada',
           'linen': 'cama_colonial_colcha', 'blanket': 'cama_colonial_manta'}
    post, bar, board = {'*': [0, 0, 3, 16], 'up': [0, 0, 3, 3], 'down': [0, 0, 3, 3]}, {'*': [0, 0, 16, 4]}, ('north', 'south')

    def posts(z, top):
        out = []
        for x in (0, 13.5):
            out += [box([x, 0, z], [x + 2.5, top, z + 2.5], 'wood', post),
                    box([x + .5, top, z + .5], [x + 2, top + 1, z + 2], 'wood', {'*': [0, 3, 2, 4]}),
                    box([x + .25, top + 1, z + .25], [x + 2.25, top + 3, z + 2.25], 'wood', {'*': [0, 0, 2, 2]})]
        return out

    def carved(z, top):
        edge = {'*': [0, 0, 11, 1.5]}
        return [box([2.5, 3, z], [13.5, top, z + 1.5], {'*': 'wood', 'north': 'carved', 'south': 'carved'},
                    {**edge, **{f: [0, 0, 16, 16] for f in board}}),
                box([4, top, z], [12, top + 1.5, z + 1.5], 'wood', {'*': [0, 0, 8, 1.5]}),
                box([6, top + 1.5, z], [10, top + 2.5, z + 1.5], 'wood', {'*': [0, 0, 4, 1]})]

    def bedding(z0, z1):
        long = {'*': [0, 0, 14, 4], 'east': [z0, 0, z1, 4], 'west': [z0, 0, z1, 4], 'up': [1, z0, 15, z1], 'down': [1, z0, 15, z1]}
        rail = {'*': [0, 0, 1, 4], 'east': [z0, 0, z1, 4], 'west': [z0, 0, z1, 4], 'up': [0, 0, 1, 14], 'down': [0, 0, 1, 14]}
        return [box([1, 4, z0], [15, 8, z1], 'linen', long)] + [box([x, 3, z0], [x + 1, 7, z1], 'wood', rail) for x in (0, 15)]

    head = posts(0, 17) + carved(.5, 16) + bedding(2.5, 16) + [
        box([2, 8, 3], [7.5, 10, 7.5], 'linen', {'*': [0, 0, 5.5, 2], 'up': [1, 1, 6.5, 5.5]}),
        box([8.5, 8, 3], [14, 10, 7.5], 'linen', {'*': [0, 0, 5.5, 2], 'up': [1, 1, 6.5, 5.5]})]
    foot = posts(13.5, 11) + carved(14, 9) + bedding(0, 13.5) + [
        box([-.25, 5, 3], [16.25, 8.5, 12], 'blanket',
            {'*': [0, 0, 16, 3], 'up': [0, 0, 16, 16]}, ('north', 'south', 'up'))]
    # Los lados de la manta siguen las rayas del paño: la textura va girada
    for face in ('east', 'west'):
        foot[-1]['faces'][face] = {'texture': '#blanket', 'uv': [12, 0, 16, 16], 'rotation': 90 if face == 'west' else 270}
    model('cama_colonial_head', tex, head)
    model('cama_colonial_foot', tex, foot)
    move = lambda e: {**e, 'from': [*e['from'][:2], e['from'][2] + 16], 'to': [*e['to'][:2], e['to'][2] + 16]}
    model('cama_colonial_inventory', tex, head + [move(e) for e in foot], display={
        'gui': {'rotation': [30, 160, 0], 'translation': [-1.5, -.5, 0], 'scale': [.45, .45, .45]},
        'ground': {'rotation': [0, 180, 0], 'translation': [0, 1, 2], 'scale': [.25, .25, .25]},
        'fixed': {'rotation': [270, 180, 0], 'translation': [0, 4, -2], 'scale': [.5, .5, .5]},
        'thirdperson_righthand': {'rotation': [30, 160, 0], 'translation': [0, 3, -2], 'scale': [.23, .23, .23]},
        'firstperson_righthand': {'rotation': [30, 160, 0], 'translation': [0, 3, 0], 'scale': [.375, .375, .375]}})
    states('cama_colonial', [(f',part={p}', f'cama_colonial_{p}') for p in ('foot', 'head')])
    item('cama_colonial', 'cama_colonial_inventory')
    loot('cama_colonial', part='head')
    shaped('cama_colonial', ['P  ', 'WWW', 'PPP'], P='#minecraft:planks', W='#minecraft:wool')


def armario():
    base = (136, 84, 46)
    c = Canvas('armario', 32, 32, base)
    for left in (0, 8):                       # frente alto (arriba) y frente bajo (abajo), dos hojas
        c.panel(left, 0, 8, 16, base)
        c.rect(left + 2, 3, 4, 6, shade(base, .62))
        c.rect(left + 3, 4, 3, 5, shade(base, 1.12))
        c.rect(left + 2, 11, 4, 4, shade(base, .7))
        c.panel(left, 16, 8, 10, base)
        c.rect(left + 2, 18, 4, 6, shade(base, .66))
        c.rect(left + 3, 19, 3, 5, shade(base, 1.12))
    c.panel(0, 26, 16, 6, base)               # cajón de abajo
    for x, y in ((6, 13), (9, 13), (4, 28), (11, 28)):
        c.rect(x, y, 1, 2, (224, 186, 92))
    for x in range(16, 32, 4):                # costado, a tablas
        c.rect(x, 0, 4, 32, shade(base, .94 if x % 8 else 1.04))
        c.rect(x, 0, 1, 32, shade(base, .68))
    c.save('armario')
    side, top = [8, 0, 16, 8], [8, 8, 16, 16]
    front = lambda y: {'*': side, 'north': [0, y, 8, y + 8], 'up': top, 'down': top}
    tex = {'particle': 'armario', 'all': 'armario'}
    lower = [box([0, 1, 1], [16, 16, 16], 'all', front(8)), box([1, 0, 2], [15, 1, 15], 'all', {'*': [8, 15, 16, 15.5]})]
    upper = [box([0, 0, 1], [16, 14, 16], 'all', front(0)), box([0, 14, 0], [16, 16, 16], 'all', {'*': [8, 0, 16, 1], 'up': top, 'down': top})]
    model('armario_lower', tex, lower)
    model('armario_upper', tex, upper)
    tall('armario', tex, lower, upper)
    shaped('armario', ['D', 'D'], D=f'#{ID}:drawers')


def tall(name, tex, lower, upper):
    """Mueble de dos bloques: estados por mitad y un modelo de inventario con las dos juntas, a media escala."""
    whole = [dict(e) for e in lower]
    for e in upper:
        whole.append({**e, 'from': [e['from'][0], e['from'][1] + 16, e['from'][2]], 'to': [e['to'][0], e['to'][1] + 16, e['to'][2]]})
    model(name + '_inventory', tex, whole, display={
        'gui': {'rotation': [30, 225, 0], 'translation': [0, -2.6, 0], 'scale': [.4, .4, .4]},
        'ground': {'translation': [0, 1, 0], 'scale': [.2, .2, .2]},
        'fixed': {'translation': [0, -4, 0], 'scale': [.4, .4, .4]},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 1.5, 0], 'scale': [.28, .28, .28]},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, -1, 0], 'scale': [.3, .3, .3]},
        'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, -1, 0], 'scale': [.3, .3, .3]}})
    states(name, [(f',half={h}', f'{name}_{h}') for h in ('lower', 'upper')])
    item(name, name + '_inventory')
    loot(name, half='lower')


def nevera():
    base, chrome = (168, 212, 200), (206, 212, 216)
    c = Canvas('nevera', 32, 32, base)
    c.panel(0, 0, 16, 9, base)                # congelador
    c.panel(0, 9, 16, 23, base)               # puerta grande, pasa de una mitad a la otra
    c.rect(4, 3, 7, 2, chrome)
    c.rect(4, 4, 7, 1, shade(chrome, .7))
    c.rect(16, 0, 16, 32, shade(base, .93))
    c.rect(16, 0, 1, 32, shade(base, 1.1))
    c.rect(31, 0, 1, 32, shade(base, .72))
    c.rect(20, 20, 8, 8, chrome)
    c.save('nevera')
    side, top, metal = [8, 0, 16, 8], [9, 1, 15, 7], [10, 10, 14, 14]
    tex = {'particle': 'nevera', 'all': 'nevera'}
    skin = {'*': side, 'up': top, 'down': top}
    lower = [box([1, 1, 2], [15, 16, 16], 'all', skin), box([1, 1, 1], [15, 16, 2], 'all', {'*': [8.5, 0, 9, 8], 'north': [0, 8, 8, 16]}),
             box([2, 0, 3], [14, 1, 15], 'all', {'*': [15.5, 0, 16, 8]}), box([12.5, 10, 0], [13.5, 16, 1], 'all', metal)]
    upper = [box([1, 0, 2], [15, 15, 16], 'all', skin), box([1, 0, 1], [15, 15, 2], 'all', {'*': [8.5, 0, 9, 8], 'north': [0, 0, 8, 8]}),
             box([12.5, 0, 0], [13.5, 5, 1], 'all', metal), box([12.5, 8.5, 0], [13.5, 13, 1], 'all', metal)]
    model('nevera_lower', tex, lower)
    model('nevera_upper', tex, upper)
    tall('nevera', tex, lower, upper)
    shaped('nevera', ['III', 'ICI', 'INI'], I='minecraft:iron_ingot', C='minecraft:chest', N='minecraft:snow_block')


def televisor():
    base = (112, 68, 38)
    c = Canvas('televisor', base=base)
    for y in range(0, 16, 5):
        c.rect(0, y, 16, 1, shade(base, .72))
    c.rect(0, 0, 16, 1, shade(base, 1.3))
    c.rect(12, 12, 4, 4, (190, 196, 200))
    c.save('televisor')

    def front(cv, top, screen):
        cv.rect(0, top, 16, 16, base)
        cv.rect(0, top, 14, 1, shade(base, 1.3))
        cv.rect(0, top + 10, 14, 1, shade(base, .6))
        cv.rect(1, top + 1, 9, 9, (34, 32, 34))
        screen(cv, 2, top + 2, 7, 7)
        cv.rect(11, top + 2, 2, 2, (212, 206, 190))
        cv.rect(11, top + 5, 2, 2, (212, 206, 190))
        cv.rect(12, top + 3, 1, 1, (90, 84, 76))
        cv.rect(11, top + 6, 1, 1, (90, 84, 76))
        cv.rect(11, top + 8, 2, 2, (58, 42, 30))

    def off(cv, x, y, w, h):
        cv.rect(x, y, w, h, (52, 64, 62))
        cv.rect(x + 1, y + 1, 2, 1, (112, 130, 126))
    c = Canvas('televisor_off')
    front(c, 0, off)
    c.save('televisor_off')

    # Paisaje de montaña: el sol cruza despacio, sin parpadeos
    frames = 6
    c = Canvas('televisor_on', 16, 16 * frames)
    for f in range(frames):
        def scene(cv, x, y, w, h, f=f):
            cv.rect(x, y, w, h, (134, 200, 226), 0)
            cv.rect(x + f, y + 1, 2, 2, (252, 222, 104), 0)
            for i, height in enumerate((2, 3, 4, 3, 2, 3, 2)):
                cv.rect(x + i, y + h - height, 1, height, (66, 142, 84), 0)
            cv.rect(x + 2, y + h - 4, 1, 1, (238, 242, 240), 0)
            cv.rect(x, y + h - 1, w, 1, (46, 104, 64), 0)
        front(c, f * 16, scene)
    # Fuera de la pantalla todos los cuadros son iguales: solo se mueve la imagen
    for f in range(1, frames):
        for y in range(16):
            for x in range(16):
                if not (2 <= x < 9 and 2 <= y < 9):
                    c.px[f * 16 + y][x] = c.px[y][x]
    c.save('televisor_on')
    dump(f'{ASSETS}textures/block/televisor_on.png.mcmeta', {'animation': {'frametime': 30}})

    for name in ('off', 'on'):
        metal = [12, 12, 16, 16]
        parts = [box([1, 3, 4], [15, 14, 14], {'*': 'case', 'north': 'front'}, {'*': [0, 0, 14, 11]}),
                 box([3, 4, 14], [13, 12, 15.5], 'case', {'*': [0, 1, 10, 9]})]
        parts += [box([x, 0, z], [x + 1.5, 3, z + 1.5], 'case', {'*': [0, 1, 2, 4]}) for x in (2, 12.5) for z in (5, 11.5)]
        parts += [box([7, 14, 8], [9, 14.75, 10], 'case', {'*': metal})]
        parts += [box([7.75, 14, 8.75], [8.25, 22, 9.25], 'case', {'*': metal}, ('north', 'east', 'south', 'west', 'up'),
                      rotation={'origin': [8, 14, 9], 'axis': 'z', 'angle': angle}) for angle in (-22.5, 22.5)]
        if name == 'on':
            glass = box([2, 5, 3.98], [11, 14, 3.98], 'front', {'north': [1, 1, 10, 10]}, ('north',), light_emission=12)
            glass['from'], glass['to'] = [5, 4, 3.98], [14, 13, 3.98]
            parts.append(glass)
        model('televisor_' + name, {'particle': 'televisor', 'case': 'televisor', 'front': 'televisor_' + name}, parts)
    states('televisor', [(',lit=false', 'televisor_off'), (',lit=true', 'televisor_on')])
    item('televisor', 'televisor_off')
    loot('televisor')
    shaped('televisor', ['N N', 'PGP', 'PRP'], N='minecraft:iron_nugget', P='#minecraft:planks', G='minecraft:glass_pane', R='minecraft:redstone')


def lampara():
    for name, cloth, trim in (('off', (206, 186, 150), (150, 116, 74)), ('on', (255, 232, 170), (232, 176, 92))):
        c = Canvas('lampara', base=cloth)
        for x in range(0, 16, 3):
            c.rect(x, 0, 1, 9, shade(cloth, .9))
        c.rect(0, 0, 16, 1, trim)
        c.rect(0, 8, 16, 1, trim)
        c.rect(0, 9, 16, 7, (150, 92, 48))
        c.rect(0, 9, 16, 1, (190, 126, 70))
        c.rect(0, 13, 16, 1, (110, 64, 34))
        c.save('lampara_' + name)
        glow = {'light_emission': 15} if name == 'on' else {}
        clay, shade_uv = {'*': [2, 9, 8, 15]}, {'*': [2, 0, 12, 9], 'up': [2, 1, 10, 8], 'down': [2, 1, 10, 8]}
        model('lampara_' + name, {'particle': 'lampara_' + name, 'all': 'lampara_' + name}, [
            box([5, 0, 5], [11, 1, 11], 'all', clay), box([6, 1, 6], [10, 5, 10], 'all', clay), box([7.25, 5, 7.25], [8.75, 8, 8.75], 'all', clay),
            box([3, 7, 3], [13, 12, 13], 'all', {**shade_uv, '*': [2, 3, 12, 9]}, **glow), box([4.5, 12, 4.5], [11.5, 15, 11.5], 'all', {**shade_uv, '*': [2, 0, 9, 3]}, **glow)])
    states('lampara', [(',lit=false', 'lampara_off'), (',lit=true', 'lampara_on')])
    item('lampara', 'lampara_on')
    loot('lampara')
    shaped('lampara', ['W', 'T', 'B'], W='#minecraft:wool', T='minecraft:torch', B='minecraft:brick')


NAMES = {'mecedora': ('Mecedora', 'Rocking Chair'), 'cama_colonial': ('Cama colonial', 'Colonial Bed'), 'armario': ('Armario', 'Wardrobe'), 'nevera': ('Nevera', 'Fridge'),
         'televisor': ('Televisor viejo', 'Old Television'), 'lampara': ('Lámpara de mesa', 'Table Lamp')}


def build():
    from build_variants import WOODS
    for make in (mecedora, cama_colonial, armario, nevera, televisor, lampara):
        make()
    tag('item', 'drawers', [f'{ID}:drawer'] + [f'{ID}:drawer_{w}' for w in WOODS])
    for tool, blocks in (('axe', ('mecedora', 'cama_colonial', 'armario', 'televisor')), ('pickaxe', ('nevera', 'lampara'))):
        path = f'{RES}data/minecraft/tags/block/mineable/{tool}.json'
        try:
            values = load(path)['values']
        except FileNotFoundError:
            values = []
        dump(path, {'replace': False, 'values': values + [f'{ID}:{b}' for b in blocks if f'{ID}:{b}' not in values]})
    for registry in ('block', 'item'):
        tag(registry, 'beds', [f'{ID}:cama_colonial'], 'minecraft')
    for lang in ('en_us', 'es_co', 'es_es', 'es_ar', 'es_mx'):
        path = f'{ASSETS}lang/{lang}.json'
        texts = load(path)
        for block, pair in NAMES.items():
            texts[f'block.{ID}.{block}'] = pair[lang == 'en_us']
        dump(path, texts)
    print(' '.join(NAMES))


if __name__ == '__main__':
    build()
