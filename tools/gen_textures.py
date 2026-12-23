#!/usr/bin/env python3
import os, random, struct, zlib

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', 'src', 'generated', 'resources', 'assets', 'bobmod', 'textures'))
ENT = os.path.join(ROOT, 'entity')
ITM = os.path.join(ROOT, 'item')
os.makedirs(ENT, exist_ok=True)
os.makedirs(ITM, exist_ok=True)


def write_png(path, w, h, px):
    raw = bytearray()
    for row in px:
        raw.append(0)
        for r, g, b, a in row:
            raw += bytes((r, g, b, a))

    def chunk(tag, data):
        body = tag + data
        return struct.pack('>I', len(data)) + body + struct.pack('>I', zlib.crc32(body) & 0xffffffff)

    sig = bytes([137, 80, 78, 71, 13, 10, 26, 10])
    ihdr = struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)
    with open(path, 'wb') as f:
        f.write(sig + chunk(b'IHDR', ihdr) + chunk(b'IDAT', zlib.compress(bytes(raw), 9)) + chunk(b'IEND', b''))


def clamp(v):
    return max(0, min(255, v))


def fill(px, x0, y0, w, h, col, rnd=None, jitter=0):
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            if 0 <= y < len(px) and 0 <= x < len(px[0]):
                d = rnd.randint(-jitter, jitter) if (rnd and jitter) else 0
                px[y][x] = (clamp(col[0] + d), clamp(col[1] + d), clamp(col[2] + d), 255)


def box(px, u, v, w, h, d, col, rnd, jitter):
    fill(px, u, v, 2 * d + 2 * w, d + h, col, rnd, jitter)


def shade_bottom(px, x0, y0, w, h, amount=22):
    rows = max(1, h // 3)
    for y in range(y0 + h - rows, y0 + h):
        for x in range(x0, x0 + w):
            if 0 <= y < len(px) and 0 <= x < len(px[0]) and px[y][x][3] > 0:
                r, g, b, a = px[y][x]
                px[y][x] = (clamp(r - amount), clamp(g - amount), clamp(b - amount), a)


def outline(px, color=(12, 10, 10, 255)):
    h, w = len(px), len(px[0])
    edits = []
    for y in range(h):
        for x in range(w):
            if px[y][x][3] != 0:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h and px[ny][nx][3] != 0:
                    edits.append((x, y))
                    break
    for x, y in edits:
        px[y][x] = color


def chicken(name, body, accent, beak=(235, 165, 35), wattle=(205, 40, 40), leg=(235, 165, 35),
            eye=(10, 10, 10), comb=None, deco=None):
    rnd = random.Random(name)
    px = [[(0, 0, 0, 0)] * 64 for _ in range(32)]
    box(px, 0, 0, 4, 6, 3, body, rnd, 5)
    box(px, 14, 0, 4, 2, 2, beak, rnd, 3)
    box(px, 14, 4, 2, 2, 2, wattle, rnd, 3)
    box(px, 0, 9, 6, 8, 6, body, rnd, 5)
    box(px, 26, 0, 3, 5, 3, leg, rnd, 3)
    box(px, 24, 13, 1, 4, 6, accent, rnd, 5)

    # Two-tone shading so the body/wings read as something other than a flat block.
    shade_bottom(px, 0, 9, 6, 8, amount=22)
    shade_bottom(px, 0, 0, 4, 6, amount=14)
    dark_wing = tuple(clamp(c - 35) for c in body)
    fill(px, 1, 11, 3, 4, dark_wing, rnd, 5)

    # Small comb on the head; species can override with their own color or disable it.
    comb_col = comb if comb is not None else (200, 35, 35)
    if comb_col is not False:
        fill(px, 2, 0, 2, 1, comb_col)
        fill(px, 1, 0, 1, 1, tuple(clamp(c - 25) for c in comb_col))

    # White-backed eyes read far better at mob scale than a single flat pixel.
    for ex in (3, 6):
        px[4][ex] = (250, 250, 250, 255)
        px[5][ex] = (eye[0], eye[1], eye[2], 255)

    if deco:
        deco(px)

    outline(px)
    write_png(os.path.join(ENT, name + '.png'), 64, 32, px)


def deco_guide(px):
    fill(px, 3, 0, 4, 3, (250, 210, 60))
    fill(px, 8, 15, 2, 8, (250, 210, 60))


def deco_mole(px):
    fill(px, 3, 0, 4, 3, (250, 205, 40))
    fill(px, 0, 3, 3, 2, (250, 205, 40))
    fill(px, 7, 3, 3, 2, (250, 205, 40))
    fill(px, 3, 3, 4, 2, (250, 205, 40))


def deco_manager(px):
    fill(px, 8, 15, 2, 8, (190, 30, 30))
    fill(px, 3, 4, 4, 1, (30, 30, 30))


def deco_demonic(px):
    fill(px, 3, 0, 4, 3, (15, 15, 15))
    for y in (16, 19):
        fill(px, 6, y, 6, 1, (20, 5, 5))
    px[5][3] = (255, 220, 0, 255)
    px[5][6] = (255, 220, 0, 255)


def deco_bell(px):
    fill(px, 7, 16, 4, 4, (255, 235, 120))
    fill(px, 8, 20, 2, 1, (90, 60, 20))


def deco_hera(px):
    for x in (3, 4, 5, 6):
        px[5][x] = (255, 255, 255, 255)


def deco_ripper(px):
    for y in (16, 18, 20):
        fill(px, 6, y, 6, 1, (170, 20, 20))
    px[5][3] = (255, 40, 40, 255)
    px[5][6] = (255, 40, 40, 255)


def deco_wise(px):
    fill(px, 7, 15, 4, 6, (242, 242, 248))


def deco_farmer(px):
    fill(px, 2, 0, 8, 2, (90, 130, 60))
    fill(px, 24, 13, 2, 4, (120, 90, 50))


def deco_box(px):
    fill(px, 8, 9, 2, 6, (215, 195, 145))
    fill(px, 6, 17, 6, 1, (120, 85, 45))
    fill(px, 6, 21, 6, 2, (120, 85, 45))


chicken('bob', (245, 235, 210), (228, 218, 188))
chicken('mole', (125, 88, 58), (95, 62, 40), wattle=(60, 40, 30), deco=deco_mole)
chicken('manager', (150, 152, 165), (110, 112, 125), deco=deco_manager)
chicken('guide', (150, 200, 240), (235, 245, 255), deco=deco_guide)
chicken('demonic', (115, 20, 25), (30, 8, 8), beak=(60, 20, 20), wattle=(255, 90, 0), leg=(60, 20, 20), comb=(20, 5, 5), deco=deco_demonic)
chicken('bell', (240, 200, 60), (220, 175, 40), deco=deco_bell)
chicken('hera', (14, 14, 18), (6, 6, 8), beak=(40, 40, 46), wattle=(20, 20, 24), leg=(30, 30, 34), comb=False, deco=deco_hera)
chicken('ripper', (62, 62, 68), (35, 35, 40), beak=(90, 90, 96), leg=(90, 90, 96), deco=deco_ripper)
chicken('wise', (226, 226, 236), (200, 200, 216), wattle=(240, 240, 245), deco=deco_wise)
chicken('box', (172, 128, 78), (130, 92, 52), deco=deco_box)
chicken('farmer', (210, 190, 140), (160, 130, 80), wattle=(90, 130, 60), deco=deco_farmer)


def item_phone():
    px = [[(0, 0, 0, 0)] * 16 for _ in range(16)]
    fill(px, 4, 1, 8, 14, (40, 40, 46))
    fill(px, 5, 2, 6, 10, (120, 200, 230))
    fill(px, 6, 13, 4, 1, (20, 20, 24))
    fill(px, 7, 4, 2, 2, (255, 235, 120))
    write_png(os.path.join(ITM, 'bob_phone.png'), 16, 16, px)


def item_injection():
    px = [[(0, 0, 0, 0)] * 16 for _ in range(16)]
    fill(px, 6, 2, 4, 7, (210, 225, 235))
    fill(px, 7, 3, 2, 5, (200, 60, 70))
    fill(px, 6, 1, 4, 1, (150, 150, 150))
    fill(px, 7, 9, 2, 3, (150, 150, 150))
    fill(px, 6, 12, 1, 3, (120, 120, 120))
    write_png(os.path.join(ITM, 'bob_injection.png'), 16, 16, px)


def item_book():
    px = [[(0, 0, 0, 0)] * 16 for _ in range(16)]
    fill(px, 2, 2, 12, 12, (150, 95, 50))
    fill(px, 3, 3, 10, 10, (235, 220, 190))
    fill(px, 5, 5, 6, 1, (90, 60, 30))
    fill(px, 5, 7, 6, 1, (90, 60, 30))
    fill(px, 5, 9, 4, 1, (90, 60, 30))
    write_png(os.path.join(ITM, 'bob_book.png'), 16, 16, px)


def item_axe():
    px = [[(0, 0, 0, 0)] * 16 for _ in range(16)]
    for i in range(10):
        x, y = 2 + i, 13 - i
        px[y][x] = (125, 85, 45, 255)
        if x + 1 < 16:
            px[y][x + 1] = (92, 60, 30, 255)
    edge, light, dark = (175, 180, 188, 255), (232, 237, 242, 255), (110, 115, 124, 255)
    rows = {
        2: [(11, edge), (12, light), (13, edge)],
        3: [(10, edge), (11, light), (12, light), (13, light), (14, edge)],
        4: [(9, edge), (10, light), (11, light), (12, light), (13, light), (14, dark)],
        5: [(9, edge), (10, light), (11, light), (12, light), (13, dark)],
        6: [(9, edge), (10, light), (11, dark), (12, dark)],
        7: [(9, edge), (10, dark)],
    }
    for y, cells in rows.items():
        for x, c in cells:
            px[y][x] = c
    write_png(os.path.join(ITM, 'prisekatel_axe.png'), 16, 16, px)


def item_box():
    px = [[(0, 0, 0, 0)] * 16 for _ in range(16)]
    fill(px, 2, 7, 12, 8, (172, 128, 78))
    fill(px, 2, 7, 12, 1, (130, 92, 52))
    fill(px, 2, 14, 12, 1, (120, 85, 45))
    fill(px, 7, 7, 2, 8, (215, 195, 145))
    fill(px, 5, 2, 5, 5, (245, 235, 210))
    px[4][6] = (8, 8, 8, 255)
    px[4][8] = (8, 8, 8, 255)
    fill(px, 10, 4, 2, 1, (235, 165, 35))
    fill(px, 6, 1, 3, 1, (205, 40, 40))
    write_png(os.path.join(ITM, 'bob_in_box.png'), 16, 16, px)


item_axe()
item_box()
item_phone()
item_injection()
item_book()
print('textures generated in', ROOT)
