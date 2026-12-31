#!/usr/bin/env python3
"""Genera los muebles por habitación (baño, salón, cocina, dormitorio, luces y calle): texturas, modelos y datos.

Uso, desde la carpeta del mod: python3 tools/build_rooms.py
Los bloques se registran en RoomBlocks y sus cajas de colisión están en core/RoomBoxes. Es determinista.
"""
import math

from build_furniture import Canvas, item, loot, shade, shaped
from build_variants import ASSETS, DATA, ID, RES, dump, load

FACES = ('north', 'east', 'south', 'west', 'up', 'down')
NAMES, TOOLS = {}, {'axe': [], 'pickaxe': []}


# ---------- Modelos ----------
def box(frm, to, tex, faces=FACES, uv=None, **extra):
    """Caja con la textura colocada según su sitio en el bloque. {@code tex} y {@code uv} pueden ir por cara."""
    x0, y0, z0, x1, y1, z1 = *frm, *to

    def span(a, size):
        a = a if 0 <= a and a + size <= 16 else 0
        return a, a + min(size, 16)

    out = {}
    for f in faces:
        if f in ('north', 'south'):
            u, v = span(16 - x1 if f == 'north' else x0, x1 - x0), span(16 - y1, y1 - y0)
        elif f in ('east', 'west'):
            u, v = span(16 - z1 if f == 'east' else z0, z1 - z0), span(16 - y1, y1 - y0)
        else:
            u, v = span(x0, x1 - x0), span(z0 if f == 'up' else 16 - z1, z1 - z0)
        zone = [u[0], v[0], u[1], v[1]]
        if isinstance(uv, dict) and f in uv:
            zone = uv[f]
        name = tex if isinstance(tex, str) else tex.get(f, tex['*'])
        out[f] = {'texture': '#' + name, 'uv': zone}
    return {'from': list(frm), 'to': list(to), 'faces': out, **extra}


def used(elements):
    return sorted({face['texture'][1:] for e in elements for face in e['faces'].values()})


GLASS = {'agua', 'vidrio'}


def textures(elements, particle):
    ref = lambda n: {'force_translucent': True, 'sprite': f'{ID}:block/{n}'} if n in GLASS else f'{ID}:block/{n}'
    return {'particle': f'{ID}:block/{particle}', **{n: ref(n) for n in used(elements)}}


def model(name, particle, elements, **extra):
    dump(f'{ASSETS}models/block/{name}.json', {'parent': 'minecraft:block/block', **extra,
                                              'textures': textures(elements, particle), 'elements': elements})


def states(name, options):
    dump(f'{ASSETS}blockstates/{name}.json', {'variants': {
        f'facing={facing}{extra}': {'model': f'{ID}:block/{ref}', **({'y': y} if y else {})}
        for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for extra, ref in options}})


def register(name, tool, recipe, texts, count=1, **drop):
    """texts: inglés, España y, si cambian, Colombia, México y Argentina."""
    pattern, key = recipe
    shaped(name, pattern, **{k: v if ':' in v else f'minecraft:{v}' for k, v in key.items()})
    if count > 1:
        path = f'{DATA}recipe/{name}.json'
        data = load(path)
        data['result']['count'] = count
        dump(path, data)
    loot(name, **drop)
    if tool:
        TOOLS[tool].append(name)
    en, es, co, mx, ar = (*texts, None, None, None)[:5]
    NAMES[name] = {'en_us': en, 'es_es': es, 'es_co': co or es, 'es_mx': mx or es, 'es_ar': ar or es}


def simple(name, particle, elements, tool, recipe, texts, count=1, **extra):
    model(name, particle, elements, **extra)
    states(name, [('', name)])
    item(name, name)
    register(name, tool, recipe, texts, count)


def switch(name, particle, off, on, tool, recipe, texts, prop='lit', shown='on', **extra):
    model(name + '_off', particle, off, **extra)
    model(name + '_on', particle, on, **extra)
    states(name, [(f',{prop}=false', name + '_off'), (f',{prop}=true', name + '_on')])
    item(name, f'{name}_{shown}')
    register(name, tool, recipe, texts)


def moved(elements, y=0, z=0):
    return [{**e, 'from': [e['from'][0], e['from'][1] + y, e['from'][2] + z], 'to': [e['to'][0], e['to'][1] + y, e['to'][2] + z]}
            for e in elements]


def glow(elements, light=15):
    return [{**e, 'light_emission': light} for e in elements]


# ---------- Texturas ----------
WALNUT, OAK, BRASS = (108, 70, 44), (188, 148, 98), (214, 176, 88)
CHROME, WHITE, BLACK = (186, 194, 202), (234, 237, 238), (44, 46, 52)


def alpha(canvas, value):
    canvas.px = [[(*p[:3], value(x, y, p)) for x, p in enumerate(row)] for y, row in enumerate(canvas.px)]


def boards(name, base):
    c = Canvas(name, base=base)
    for y in range(0, 16, 4):
        c.rect(0, y, 16, 1, shade(base, 1.14))
        c.rect(0, y + 3, 16, 1, shade(base, .78))
        c.rect((y * 5 + 3) % 16, y + 1, 1, 2, shade(base, .84))
    c.save(name)


def materials():
    c = Canvas('porcelana', base=WHITE)
    c.rect(0, 0, 16, 1, (250, 251, 252), 1)
    c.rect(0, 14, 16, 2, shade(WHITE, .92), 2)
    c.save('porcelana')
    c = Canvas('cromo', base=CHROME)
    for y in range(0, 16, 4):
        c.rect(0, y, 16, 1, shade(CHROME, 1.26))
        c.rect(0, y + 2, 16, 1, shade(CHROME, .74))
    c.save('cromo')
    c = Canvas('metal_negro', base=BLACK)
    c.rect(0, 0, 16, 1, shade(BLACK, 1.6))
    c.rect(0, 15, 16, 1, shade(BLACK, .6))
    c.save('metal_negro')
    boards('nogal', WALNUT)
    boards('roble_claro', OAK)

    c = Canvas('agua', base=(72, 150, 214))
    for x, y in ((2, 3), (3, 3), (9, 2), (10, 2), (11, 3), (5, 8), (6, 8), (13, 9), (1, 12), (2, 12), (8, 13), (9, 13)):
        c.rect(x, y, 1, 1, (150, 206, 244))
    alpha(c, lambda x, y, p: 170)
    c.save('agua')
    c = Canvas('vidrio', base=(206, 232, 238))
    alpha(c, lambda x, y, p: 200 if x in (0, 15) or y in (0, 15) else 120 if (x + y) % 16 in (6, 7) else 46)
    c.save('vidrio')

    c = Canvas('espejo', base=(172, 208, 222))
    for y in range(16):
        for x in range(16):
            if (x + y) in (11, 12, 13, 20):
                c.rect(x, y, 1, 1, (226, 242, 248), 1)
            elif x + y > 24:
                c.rect(x, y, 1, 1, (142, 182, 200))
    for edge in ((1, 1, 14, 1), (1, 1, 1, 14)):
        c.rect(*edge, shade(CHROME, 1.2))
    for edge in ((1, 14, 14, 1), (14, 1, 1, 14)):
        c.rect(*edge, shade(CHROME, .7))
    c.save('espejo')

    c = Canvas('toalla', base=(74, 154, 158))
    for y in (2, 3, 11, 13):
        c.rect(0, y, 16, 1, (238, 240, 234))
    for y in range(16):
        c.rect((y * 7) % 16, y, 1, 1, (58, 130, 136))
    c.save('toalla')
    c = Canvas('alfombra_bano', base=(96, 168, 176))
    for y in range(16):
        for x in range(16):
            if (x + y) % 2:
                c.rect(x, y, 1, 1, (80, 148, 158))
    c.rect(1, 3, 14, 1, (232, 236, 230))
    c.rect(1, 12, 14, 1, (232, 236, 230))
    c.rect(1, 3, 1, 10, (232, 236, 230))
    c.rect(14, 3, 1, 10, (232, 236, 230))
    c.save('alfombra_bano')

    # Frentes: puertas lacadas, cajones de nogal y de roble
    c = Canvas('frente_blanco')
    for x in (0, 8):
        c.panel(x, 0, 8, 16, (226, 228, 224))
        c.rect(x + (5 if x == 0 else 2), 6, 1, 4, shade(CHROME, .75))
    c.save('frente_blanco')
    for name, base in (('cajones_nogal', WALNUT), ('cajones_roble', OAK)):
        c = Canvas(name)
        for y in (0, 8):
            c.panel(0, y, 16, 8, base)
            c.rect(6, y + 3, 4, 1, BRASS)
            c.rect(6, y + 4, 4, 1, shade(BRASS, .6))
        c.save(name)
    c = Canvas('marmol', base=(208, 208, 204))
    for x in range(16):
        c.rect(x, int(5 + 3 * math.sin(x / 2.4)) % 16, 1, 1, (164, 166, 168))
        c.rect(x, (12 - x // 3) % 16, 1, 1, (180, 180, 180))
    c.save('marmol')
    c = Canvas('acero', base=(170, 176, 182))
    for y in range(0, 16, 2):
        c.rect(0, y, 16, 1, (182, 188, 194))
    c.save('acero')

    c = Canvas('libros', base=shade(WALNUT, .5))
    spines = ((178, 54, 50), (52, 100, 158), (222, 178, 74), (70, 130, 84), (226, 218, 198), (120, 70, 130), (60, 60, 70))
    for top in (1, 9):
        x, i = 1, top
        while x < 15:
            w, h = 1 + (i * 5 + x) % 2, 4 + (i * 3 + x) % 3
            w = min(w, 15 - x)
            c.rect(x, top + 6 - h, w, h, spines[(i + x) % 7])
            c.rect(x, top + 7 - h, w, 1, shade(spines[(i + x) % 7], 1.35))
            x, i = x + w, i + 1
        c.rect(0, top + 6, 16, 1, shade(WALNUT, 1.2))
    c.rect(0, 0, 16, 1, WALNUT)
    c.rect(0, 0, 1, 16, WALNUT)
    c.rect(15, 0, 1, 16, shade(WALNUT, .8))
    c.rect(0, 15, 16, 1, WALNUT)
    c.save('libros')

    for name, color in (('off', (212, 200, 174)), ('on', (255, 236, 184))):
        c = Canvas('pantalla', base=color)
        for x in range(0, 16, 3):
            c.rect(x, 0, 1, 16, shade(color, .93))
        c.rect(0, 0, 16, 1, shade(color, .82))
        c.rect(0, 15, 16, 1, shade(color, .82))
        c.save('pantalla_' + name)

    c = Canvas('tele_off', base=(22, 24, 30))
    for x in range(16):
        c.rect(x, max(0, 9 - x), 1, 1, (48, 54, 64))
    c.save('tele_off')
    frames = 4
    c = Canvas('tele_on', 16, 16 * frames)
    for f in range(frames):                         # playa al atardecer: las olas se mueven
        top = f * 16
        for y in range(16):
            sky = (250 - y * 6, 160 - y * 5, 96 + y * 7)
            c.rect(0, top + y, 16, 1, sky if y < 9 else (38, 104, 150), 0)
        c.rect(10, top + 5, 3, 3, (255, 232, 150), 0)
        for y in (10, 11, 12):
            for x in range(16):
                if (x + y * 3 + f * 2) % 8 < 2:
                    c.rect(x, top + y, 1, 1, (150, 206, 226), 0)
        c.rect(0, top + 13, 16, 3, (226, 198, 142), 0)
    c.save('tele_on')
    dump(f'{ASSETS}textures/block/tele_on.png.mcmeta', {'animation': {'frametime': 16}})

    c = Canvas('paisaje', base=(150, 204, 226))
    c.rect(10, 3, 3, 3, (252, 226, 120), 1)
    for x in range(16):
        peak = 5 + abs(x - 5)
        for y in range(max(4, peak), 12):
            c.rect(x, y, 1, 1, (236, 240, 242) if y < 7 else (108, 128, 146))
        c.rect(x, 11 + (x % 5 == 0), 1, 4, (92, 152, 78))
    c.rect(4, 12, 4, 2, (178, 70, 54))
    c.rect(5, 11, 2, 1, (120, 48, 40))
    frame(c, BRASS)
    c.save('cuadro_paisaje')
    c = Canvas('abstracto', base=(238, 232, 218))
    for zone, color in (((2, 2, 6, 5), (206, 62, 52)), ((9, 2, 5, 3), (44, 88, 150)), ((2, 8, 4, 6), (232, 184, 62)), ((8, 7, 6, 4), (40, 42, 48)), ((7, 12, 5, 2), (84, 150, 128))):
        c.rect(*zone, color)
    frame(c, BLACK)
    c.save('cuadro_abstracto')

    # Hojas de costilla de Adán: manchas alargadas sobre transparente
    c = Canvas('hojas')
    leaf = (58, 130, 62)
    for cx, cy, rx, ry in ((4, 4, 3.4, 2.4), (11, 3, 3.4, 2.4), (8, 8, 3, 2.4), (2.5, 9, 2.4, 2), (13, 9, 2.4, 2)):
        for y in range(16):
            for x in range(16):
                d = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2
                if d <= 1:
                    c.rect(x, y, 1, 1, shade(leaf, 1.35 if y < cy else .85))
        c.rect(round(cx), round(cy), 1, 1, shade(leaf, 1.6))
    for x, y in ((6, 9), (6, 10), (7, 11), (7, 12), (8, 11), (8, 12), (8, 13), (7, 13), (7, 14), (8, 14), (7, 15), (8, 15), (9, 10), (10, 6), (9, 9), (5, 7)):
        c.rect(x, y, 1, 1, (74, 104, 50))
    c.save('hojas')
    c = Canvas('tierra', base=(74, 52, 36), )
    c.save('tierra')

    brick = (150, 78, 60)
    c = Canvas('ladrillo', base=(188, 176, 162))
    for row in range(4):
        for x in range(-4 if row % 2 else 0, 16, 8):
            a, b = max(0, x), min(16, x + 7)
            c.rect(a, row * 4, b - a, 3, shade(brick, .9 + (row * 3 + x) % 3 * .08))
            c.rect(a, row * 4, b - a, 1, shade(brick, 1.2))
    c.save('ladrillo')
    c = Canvas('hollin', base=(48, 42, 40))
    c.save('hollin')
    c = Canvas('lena', base=(104, 70, 42))
    for y in range(0, 16, 3):
        c.rect(0, y, 16, 1, (76, 50, 32))
    c.save('lena')
    c = Canvas('fuego', 16, 16 * frames)
    for f in range(frames):
        for x in range(1, 15):
            h = 6 + (x * 7 + f * 5) % 6 - abs(x - 7) // 2
            for y in range(max(1, h)):
                heat = y / max(1, h)
                color = (255, 236, 140) if heat < .3 else (252, 168, 54) if heat < .65 else (222, 84, 32)
                c.rect(x, f * 16 + 15 - y, 1, 1, color, 4)
    c.save('fuego')
    dump(f'{ASSETS}textures/block/fuego.png.mcmeta', {'animation': {'frametime': 4}})

    for state in ('off', 'on'):
        c = Canvas('horno', base=(196, 200, 204))
        c.rect(0, 0, 16, 4, (60, 62, 68))
        for x in (2, 5, 9, 12):
            c.rect(x, 1, 2, 2, (206, 210, 214))
        c.rect(2, 5, 12, 1, shade(CHROME, .6))
        c.rect(2, 7, 12, 7, BLACK)
        c.rect(3, 8, 10, 5, (242, 142, 48) if state == 'on' else (70, 74, 84))
        c.rect(3, 8, 10, 1, (255, 196, 92) if state == 'on' else (96, 102, 112))
        c.rect(0, 15, 16, 1, (120, 124, 128))
        c.save('horno_' + state)
        c = Canvas('placa', base=(36, 38, 44))
        c.rect(0, 0, 16, 1, (92, 96, 102))
        c.rect(0, 0, 1, 16, (92, 96, 102))
        for x, y in ((2, 2), (9, 2), (2, 9), (9, 9)):
            ring = (238, 84, 40) if state == 'on' else (98, 102, 110)
            c.rect(x, y, 5, 5, ring)
            c.rect(x + 1, y + 1, 3, 3, (36, 38, 44))
            c.rect(x + 2, y + 2, 1, 1, ring)
        c.save('placa_' + state)


def frame(c, color):
    for x, y, w, h, f in ((1, 1, 14, 1, 1.25), (1, 1, 1, 14, 1.1), (1, 14, 14, 1, .7), (14, 1, 1, 14, .75)):
        c.rect(x, y, w, h, shade(color, f))


# ---------- Muebles ----------
LONG = {'gui': {'rotation': [30, 160, 0], 'translation': [-1.5, -.5, 0], 'scale': [.45, .45, .45]},
        'ground': {'rotation': [0, 180, 0], 'translation': [0, 1, 2], 'scale': [.25, .25, .25]},
        'fixed': {'rotation': [270, 180, 0], 'translation': [0, 4, -2], 'scale': [.5, .5, .5]},
        'thirdperson_righthand': {'rotation': [30, 160, 0], 'translation': [0, 3, -2], 'scale': [.23, .23, .23]},
        'firstperson_righthand': {'rotation': [30, 160, 0], 'translation': [0, 3, 0], 'scale': [.375, .375, .375]}}
W, I, N, P, G = 'white_concrete', 'iron_ingot', 'iron_nugget', '#minecraft:planks', 'glass_pane'


def bathroom():
    p, m = 'porcelana', 'cromo'
    head = [box([0, 1, 0], [16, 3, 16], p), box([0, 3, 0], [16, 11, 2], p), box([0, 3, 2], [2, 11, 16], p), box([14, 3, 2], [16, 11, 16], p),
            box([1, 0, 2], [4, 1, 5], m), box([12, 0, 2], [15, 1, 5], m)]
    foot = [box([0, 1, 0], [16, 3, 16], p), box([0, 3, 14], [16, 11, 16], p), box([0, 3, 0], [2, 11, 14], p), box([14, 3, 0], [16, 11, 14], p),
            box([1, 0, 11], [4, 1, 14], m), box([12, 0, 11], [15, 1, 14], m),
            box([7, 11, 14.25], [9, 15, 15.75], m), box([7, 13.5, 10.5], [9, 15, 14.25], m),
            box([4, 11, 14.25], [5.5, 12.5, 15.75], m), box([10.5, 11, 14.25], [12, 12.5, 15.75], m)]
    model('banera_head', p, head)
    model('banera_foot', p, foot)
    model('banera_head_llena', p, head + [box([2, 3, 2], [14, 8.5, 16], 'agua', ('up',))])
    model('banera_foot_llena', p, foot + [box([2, 3, 0], [14, 8.5, 14], 'agua', ('up',))])
    model('banera_inventory', p, head + moved(foot, z=16), display=LONG)
    states('banera', [(f',filled={f},part={part}', f'banera_{part}' + ('_llena' if f == 'true' else ''))
                      for part in ('head', 'foot') for f in ('false', 'true')])
    item('banera', 'banera_inventory')
    register('banera', 'pickaxe', (['I  ', 'W W', 'WWW'], {'I': I, 'W': W}), ('Bathtub', 'Bañera', 'Tina', 'Tina', 'Bañadera'), part='head')

    simple('inodoro', p, [box([5, 0, 5], [11, 3, 14], p), box([4, 3, 4], [12, 6, 13], p),
                          box([3, 6, 2], [5, 8, 12], p), box([11, 6, 2], [13, 8, 12], p), box([5, 6, 2], [11, 8, 4], p), box([5, 6, 10], [11, 8, 12], p),
                          box([5, 5.9, 4], [11, 6.5, 10], 'agua', ('up',)), box([3, 6, 12], [13, 8, 13], p),
                          box([3, 8, 11], [13, 15, 12], p), box([2, 6, 13], [14, 14, 16], p), box([1.5, 14, 12.5], [14.5, 15, 16], p),
                          box([7, 15, 14], [9, 15.5, 15], m)],
           'pickaxe', (['W  ', 'WIW', ' W '], {'W': W, 'I': I}), ('Toilet', 'Inodoro'))

    basin = [box([6, 0, 8], [10, 1, 13], p), box([6.5, 1, 9], [9.5, 10, 12.5], p), box([1, 10, 3], [15, 11, 16], p),
             box([1, 11, 3], [15, 14, 5], p), box([1, 11, 12], [15, 14, 16], p), box([1, 11, 5], [3, 14, 12], p), box([13, 11, 5], [15, 14, 12], p),
             box([7.25, 14, 13], [8.75, 17, 14.5], m), box([7.25, 15.5, 9], [8.75, 17, 13], m),
             box([4, 14, 13], [5.5, 15, 14.5], m), box([10.5, 14, 13], [12, 15, 14.5], m)]
    switch('lavabo', p, basin, basin + [box([3, 11, 5], [13, 12.5, 12], 'agua', ('up',)), box([7.6, 12.5, 9.2], [8.4, 15.5, 10], 'agua')],
           'pickaxe', ([' I ', 'WWW', ' W '], {'I': I, 'W': W}), ('Washbasin', 'Lavabo', 'Lavamanos', 'Lavabo', 'Lavatorio'), 'running', 'off')
    shower = [box([7, 0, 14.5], [9, 14, 16], m), box([7.25, 12.5, 6], [8.75, 14, 14.5], m), box([5, 11, 4], [11, 12, 10], m), box([7, 12, 6], [9, 12.5, 8], m),
              box([5, 1, 14], [6.5, 2.5, 16], m), box([9.5, 1, 14], [11, 2.5, 16], m)]
    switch('ducha', m, shower, shower, 'pickaxe', (['III', '  N'], {'I': I, 'N': N}), ('Shower', 'Ducha', 'Ducha', 'Regadera', 'Ducha'), 'running', 'off')
    simple('plato_ducha', p, [box([0, 0, 0], [16, 1, 16], p), box([0, 1, 0], [16, 2, 1], p), box([0, 1, 15], [16, 2, 16], p), box([0, 1, 1], [1, 2, 15], p),
                              box([15, 1, 1], [16, 2, 15], p), box([7, 1, 7], [9, 1.1, 9], m, ('up',))],
           'pickaxe', (['NWN'], {'N': N, 'W': W}), ('Shower Tray', 'Plato de ducha', 'Base de ducha', 'Base de regadera', 'Receptáculo de ducha'))
    simple('mampara_ducha', 'vidrio', [box([0, 0, 14.5], [16, 16, 15.5], 'vidrio'), box([0, 0, 14], [1, 16, 16], m), box([15, 0, 14], [16, 16, 16], m)],
           'pickaxe', (['NGN', 'NGN'], {'N': N, 'G': G}), ('Shower Screen', 'Mampara de ducha', 'División de ducha', 'Cancel de baño', 'Mampara de ducha'), 4)
    simple('espejo', 'espejo', [box([1, 1, 15], [15, 15, 16], {'*': m, 'north': 'espejo'})],
           'pickaxe', (['NGN', 'NPN'], {'N': N, 'G': G, 'P': P}), ('Mirror', 'Espejo'), 2)
    simple('toallero', m, [box([1, 13, 12.5], [15, 14, 13.5], m), box([1.5, 13, 13.5], [2.5, 14, 16], m), box([13.5, 13, 13.5], [14.5, 14, 16], m),
                           box([3, 2, 12], [13, 14.25, 12.5], 'toalla'), box([3, 5, 13.5], [13, 14.25, 14], 'toalla'), box([3, 14, 12.5], [13, 14.5, 13.5], 'toalla')],
           'pickaxe', (['NNN', 'L L'], {'N': N, 'L': '#minecraft:wool'}), ('Towel Rail', 'Toallero'))
    simple('alfombra_bano', 'alfombra_bano', [box([1, 0, 3], [15, 1, 13], 'alfombra_bano')],
           None, (['CC', 'SS'], {'C': '#minecraft:wool_carpets', 'S': 'string'}), ('Bath Mat', 'Alfombrilla de baño', 'Tapete de baño', 'Tapete de baño', 'Alfombra de baño'))
    simple('armario_bano', p, [box([0, 1, 9], [16, 16, 16], p), box([0, 1, 8], [16, 16, 9], {'*': p, 'north': 'espejo'})],
           'axe', (['PWP', 'PCP'], {'P': P, 'W': W, 'C': 'chest'}), ('Bathroom Cabinet', 'Armario de baño', 'Gabinete de baño', 'Gabinete de baño', 'Botiquín de baño'))


def living_room():
    n, o, k = 'nogal', 'roble_claro', 'metal_negro'
    simple('mesa_centro', n, [box([0, 6, 2], [16, 7, 14], 'vidrio'), box([0, 5, 2], [16, 6, 4], n), box([0, 5, 12], [16, 6, 14], n),
                              box([1, 1.5, 3], [15, 2.5, 13], n)] + [box([x, 0, z], [x + 2, 6, z + 2], n) for x in (0, 14) for z in (2, 12)],
           'axe', (['GGG', 'P P'], {'G': G, 'P': P}), ('Coffee Table', 'Mesa de centro'))
    simple('estanteria', n, [box([0, 0, 5], [16, 16, 16], {'*': n, 'north': 'libros'})],
           'axe', (['PBP', 'PCP', 'PBP'], {'P': P, 'B': 'book', 'C': 'chest'}), ('Shelving Unit', 'Estantería', 'Biblioteca', 'Librero', 'Biblioteca'))
    simple('mueble_tv', o, [box([0, 2, 2], [16, 8, 16], {'*': o, 'north': 'cajones_roble'}, uv={'north': [0, 0, 16, 8]}), box([0, 8, 1.5], [16, 9, 16], o)]
           + [box([x, 0, z], [x + 1.5, 2, z + 1.5], k) for x in (1, 13.5) for z in (3, 13)],
           'axe', (['PPP', 'PCP', 'S S'], {'P': P, 'C': 'chest', 'S': 'stick'}), ('TV Unit', 'Mueble para la tele', 'Mesa de televisor', 'Mueble para la tele', 'Mesa para la tele'))

    def tv(state):
        screen = box([.5, 3, 13.4], [15.5, 12.5, 13.4], 'tele_' + state, ('north',), {'north': [0, 0, 16, 16]})
        return [box([0, 2.5, 13.5], [16, 13, 14.5], k), box([5, 5, 14.5], [11, 10, 16], k), *(glow([screen]) if state == 'on' else [screen])]
    switch('televisor_plano', k, tv('off'), tv('on'), 'pickaxe', (['NNN', 'GRG', 'NNN'], {'N': N, 'G': G, 'R': 'redstone'}), ('Flat TV', 'Televisor plano', None, 'Televisión plana', None))

    def lamp(state):
        cloth = [box([3, 5, 3], [13, 14, 13], 'pantalla_' + state)]
        return [box([7.25, 0, 7.25], [8.75, 6, 8.75], k), *(glow(cloth) if state == 'on' else cloth)]
    lower = [box([4, 0, 4], [12, 1, 12], k), box([7.25, 1, 7.25], [8.75, 16, 8.75], k)]
    model('lampara_pie_lower', k, lower)
    for state in ('off', 'on'):
        model('lampara_pie_upper_' + state, k, lamp(state))
    model('lampara_pie_inventory', k, lower + moved(lamp('on'), y=16), display={
        'gui': {'rotation': [30, 225, 0], 'translation': [0, -3, 0], 'scale': [.45, .45, .45]},
        'ground': {'translation': [0, 1, 0], 'scale': [.2, .2, .2]}, 'fixed': {'translation': [0, -4, 0], 'scale': [.4, .4, .4]},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 1.5, 0], 'scale': [.28, .28, .28]},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, -1, 0], 'scale': [.3, .3, .3]}})
    states('lampara_pie', [(f',half=lower,lit={v}', 'lampara_pie_lower') for v in ('false', 'true')]
           + [(f',half=upper,lit={v}', 'lampara_pie_upper_' + s) for v, s in (('false', 'off'), ('true', 'on'))])
    item('lampara_pie', 'lampara_pie_inventory')
    register('lampara_pie', 'pickaxe', (['L', 'T', 'I'], {'L': '#minecraft:wool', 'T': 'torch', 'I': I}), ('Floor Lamp', 'Lámpara de pie'), half='lower')

    for name, dye, texts in (('cuadro_paisaje', 'green_dye', ('Landscape Picture', 'Cuadro de paisaje')), ('cuadro_abstracto', 'red_dye', ('Abstract Picture', 'Cuadro abstracto'))):
        simple(name, n, [box([1, 1, 15], [15, 15, 16], {'*': n, 'north': name})],
               'axe', (['SSS', 'SDS', 'SSS'], {'S': 'stick', 'D': dye}), texts)
    leaves = [box([0, 6, 8], [16, 22, 8], 'hojas', ('north', 'south'), {'north': [0, 0, 16, 16], 'south': [0, 0, 16, 16]}, shade=False,
                  rotation={'origin': [8, 8, 8], 'axis': 'y', 'angle': a}) for a in (45, -45)]
    simple('planta_interior', 'porcelana', [box([4.5, 0, 4.5], [11.5, 6, 11.5], 'porcelana'), box([4, 5, 4], [12, 7, 12], {'*': 'porcelana', 'up': 'tierra'})] + leaves,
           'pickaxe', (['V', 'M'], {'V': '#minecraft:saplings', 'M': 'flower_pot'}), ('Houseplant', 'Planta de interior', 'Mata de interior', None, None),
           display={'gui': {'rotation': [30, 225, 0], 'translation': [0, -2, 0], 'scale': [.5, .5, .5]}})

    b, s = 'ladrillo', 'hollin'
    hearth = [box([0, 0, 0], [16, 2, 16], b), box([0, 2, 4], [3, 13, 16], b), box([13, 2, 4], [16, 13, 16], b), box([3, 2, 14], [13, 13, 16], s),
              box([0, 13, 4], [16, 14.5, 16], b), box([0, 14.5, 2], [16, 16, 16], n), box([4, 2, 7], [12, 4, 9], 'lena'), box([5, 2, 10], [11, 4, 12], 'lena'), box([4.5, 4, 8.5], [11.5, 5.5, 10.5], 'lena')]
    fire = glow([box([3, 2, z], [13, 12, z], 'fuego', ('north', 'south'), {'north': [0, 4, 16, 16], 'south': [0, 4, 16, 16]}, shade=False) for z in (6.9, 9.5, 12.5)])
    switch('chimenea', b, hearth, hearth + fire, 'pickaxe', (['BBB', 'BKB', 'BBB'], {'B': 'brick', 'K': 'campfire'}), ('Fireplace', 'Chimenea', None, None, 'Hogar a leña'))


def kitchen():
    f, t, a, k = 'frente_blanco', 'marmol', 'acero', 'metal_negro'
    base = [box([0, 2, 2], [16, 14, 16], {'*': 'porcelana', 'north': f}, uv={'north': [0, 0, 16, 16]}), box([0, 0, 4], [16, 2, 16], k)]
    simple('encimera', t, base + [box([0, 14, 1], [16, 16, 16], t)],
           'axe', (['SSS', 'PCP'], {'S': 'smooth_stone', 'P': P, 'C': 'chest'}), ('Kitchen Counter', 'Encimera', 'Mesón de cocina', 'Cubierta de cocina', 'Mesada'))
    sink = base + [box([0, 14, 1], [16, 16, 4], t), box([0, 14, 13], [16, 16, 16], t), box([0, 14, 4], [2, 16, 13], t), box([14, 14, 4], [16, 16, 13], t),
                   box([2, 14, 4], [14, 14.2, 13], a, ('up',)), box([7.25, 16, 13.5], [8.75, 21, 15], 'cromo'), box([7.25, 19.5, 8], [8.75, 21, 13.5], 'cromo')]
    shrink = {'display': {'gui': {'rotation': [30, 225, 0], 'translation': [0, -1, 0], 'scale': [.55, .55, .55]}}}
    switch('fregadero', t, sink, sink + [box([2, 14.2, 4], [14, 15.2, 13], 'agua', ('up',)), box([7.6, 15.2, 8.2], [8.4, 19.5, 9], 'agua')],
           'axe', (['SIS', 'PIP'], {'S': 'smooth_stone', 'I': I, 'P': P}), ('Kitchen Sink', 'Fregadero', 'Lavaplatos', 'Tarja', 'Pileta de cocina'), 'running', 'off', **shrink)
    for state in ('off', 'on'):
        model('cocina_' + state, a, [box([0, 0, 1], [16, 15.5, 16], {'*': a, 'north': 'horno_' + state}, uv={'north': [0, 0, 16, 16]}),
                                     box([0, 15.5, 1], [16, 16, 16], {'*': k, 'up': 'placa_' + state}, uv={'up': [0, 0, 16, 16]}),
                                     box([2, 10, 0], [14, 11, 1], 'cromo')])
    states('cocina', [(',lit=false', 'cocina_off'), (',lit=true', 'cocina_on')])
    item('cocina', 'cocina_off')
    register('cocina', 'pickaxe', (['IRI', 'IFI', 'III'], {'I': I, 'R': 'redstone', 'F': 'smoker'}), ('Cooker', 'Cocina', 'Estufa', 'Estufa', 'Cocina'))

    def hood(state):
        lamp = [box([3, -.05, 6], [13, 0, 13], 'pantalla_' + state, ('down',))]
        return [box([0, 0, 3], [16, 3, 16], a), box([2, 3, 6], [14, 5, 16], a), box([4, 5, 8], [12, 16, 16], a), *(glow(lamp) if state == 'on' else lamp)]
    switch('campana_extractora', a, hood('off'), hood('on'), 'pickaxe', ([' I ', ' I ', 'IRI'], {'I': I, 'R': 'redstone'}),
           ('Extractor Hood', 'Campana extractora', None, None, 'Campana de cocina'))
    simple('armario_cocina', 'porcelana', [box([0, 1, 8], [16, 16, 16], {'*': 'porcelana', 'north': f}, uv={'north': [0, 0, 16, 16]})],
           'axe', (['PPP', 'PCP', 'NNN'], {'P': P, 'C': 'chest', 'N': N}), ('Kitchen Cabinet', 'Armario de cocina', 'Gabinete de cocina', 'Gabinete de cocina', 'Alacena'))
    simple('taburete', 'roble_claro', [box([4, 10, 4], [12, 12, 12], 'roble_claro'), box([5, 4, 5.5], [11, 5, 6.5], k), box([5, 4, 9.5], [11, 5, 10.5], k)]
           + [box([x, 0, z], [x + 1, 10, z + 1], k) for x in (4.5, 10.5) for z in (4.5, 10.5)],
           'axe', (['PPP', ' S ', 'S S'], {'P': P, 'S': 'stick'}), ('Stool', 'Taburete', 'Butaco', 'Banco de cocina', 'Banqueta'))


def bedroom_and_study():
    n, k = 'nogal', 'metal_negro'
    simple('mesita_noche', n, [box([2, 2, 4], [14, 10, 16], {'*': n, 'north': 'cajones_nogal'}, uv={'north': [0, 0, 16, 16]}), box([1.5, 10, 3], [14.5, 11, 16], n)]
           + [box([x, 0, z], [x + 1.5, 2, z + 1.5], k) for x in (2.5, 12) for z in (4.5, 14)],
           'axe', (['PPP', 'PCP'], {'P': P, 'C': 'chest'}), ('Nightstand', 'Mesita de noche', 'Mesa de noche', 'Buró', 'Mesa de luz'))
    simple('escritorio', n, [box([0, 14, 1], [16, 16, 16], n), box([10, 4, 2], [16, 14, 16], {'*': n, 'north': 'cajones_nogal'}, uv={'north': [0, 0, 16, 16]}),
                             box([0, 0, 2], [1.5, 14, 3.5], k), box([0, 0, 14.5], [1.5, 14, 16], k), box([10.5, 0, 2.5], [12, 4, 4], k), box([14, 0, 2.5], [15.5, 4, 4], k),
                             box([10.5, 0, 14], [12, 4, 15.5], k), box([14, 0, 14], [15.5, 4, 15.5], k), box([1.5, 9, 14.5], [10, 14, 15], n)],
           'axe', (['PPP', 'SCS', 'S S'], {'P': P, 'S': 'stick', 'C': 'chest'}), ('Desk', 'Escritorio'))


def lights():
    k = 'metal_negro'

    def ceiling(state):
        cloth = [box([3, 4, 3], [13, 9, 13], 'pantalla_' + state)]
        return [box([5, 15, 5], [11, 16, 11], k), box([7.5, 9, 7.5], [8.5, 15, 8.5], k), box([2.75, 9, 2.75], [13.25, 9.5, 13.25], k), *(glow(cloth) if state == 'on' else cloth)]
    switch('lampara_techo', k, ceiling('off'), ceiling('on'), 'pickaxe', (['I', 'T', 'G'], {'I': I, 'T': 'torch', 'G': G}), ('Ceiling Lamp', 'Lámpara de techo'))

    def wall(state):
        cloth = [box([5, 6, 9], [11, 13, 14], 'pantalla_' + state)]
        return [box([6, 4, 15], [10, 12, 16], k), box([7.25, 4.5, 11], [8.75, 6, 15], k), *(glow(cloth) if state == 'on' else cloth)]
    switch('aplique', k, wall('off'), wall('on'), 'pickaxe', (['IG', 'IT'], {'I': I, 'G': G, 'T': 'torch'}), ('Wall Lamp', 'Aplique de pared', 'Lámpara de pared', 'Lámpara de pared', 'Aplique de pared'))


def street():
    o, k = 'roble_claro', 'metal_negro'
    slats = [box([0, 7, z], [16, 8, z + 2.5], o) for z in (3, 6, 9)] + [box([0, y, 12.5], [16, y + 2.5, 13.5], o) for y in (9.5, 13)]
    simple('banco_parque', o, slats + [box([x, 0, 3.5], [x + 1.5, 7, 5], k) for x in (1.5, 13)] + [box([x, 0, 11.5], [x + 1.5, 15.5, 12.5], k) for x in (1.5, 13)]
           + [box([x, 6, 3.5], [x + 1.5, 7, 12], k) for x in (1.5, 13)],
           'axe', (['PPP', 'I I'], {'P': P, 'I': I}), ('Park Bench', 'Banco de parque', 'Banca de parque', 'Banca de parque', 'Banco de plaza'), 2)
    simple('papelera', k, [box([3.5, 1, 3.5], [12.5, 13, 12.5], k), box([3, 13, 3], [13, 14, 13], 'cromo'), box([4.5, 14, 4.5], [11.5, 15, 11.5], k), box([5, 0, 5], [11, 1, 11], 'cromo'),
                           box([3.25, 8, 3.25], [12.75, 9, 12.75], 'cromo')],
           'pickaxe', (['N N', 'NCN', 'NNN'], {'N': N, 'C': 'chest'}), ('Litter Bin', 'Papelera', 'Caneca', 'Bote de basura', 'Cesto de basura'))


def build():
    materials()
    for make in (bathroom, living_room, kitchen, bedroom_and_study, lights, street):
        make()
    tags = f'{RES}data/minecraft/tags/block/'
    for path, blocks in ((f'{tags}mineable/axe.json', TOOLS['axe']), (f'{tags}mineable/pickaxe.json', TOOLS['pickaxe']),
                         (f'{tags}blocks_motion_no_leaves.json', sorted(NAMES))):
        data = load(path)
        data['values'] += [f'{ID}:{b}' for b in blocks if f'{ID}:{b}' not in data['values']]
        dump(path, data)
    for lang in ('en_us', 'es_es', 'es_co', 'es_mx', 'es_ar'):
        path = f'{ASSETS}lang/{lang}.json'
        texts = load(path)
        texts.update({f'block.{ID}.{block}': names[lang] for block, names in NAMES.items()})
        dump(path, texts)
    print(len(NAMES), 'muebles:', ' '.join(NAMES))


if __name__ == '__main__':
    build()
