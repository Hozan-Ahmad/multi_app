"""Erzeugt Held, Tiere und Symbole der App als Android-Vektorbilder (app/src/main/res/drawable).

Dieselben Formen wie im Entwurf in Claude Design. Aufruf: python3 tools/zeichnungen.py
Mit --uebersicht datei.html entsteht zusätzlich eine Seite mit allen Tieren und aller Kleidung zum Prüfen,
mit --welten datei.html eine Seite mit den Welten der Abenteuer, mit --zimmer datei.html das Zimmer des Tiers, mit --monster datei.html die Monster, mit --raenge datei.html die Ränge, mit --karten datei.html die Schatzkarten, mit --wachsen datei.html die Stufen des Tiers.
"""
import math, os, sys

OUT = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'res', 'drawable')
INK, BLUE, PINK, PINK2, YEL, YEL2 = '#1B2559', '#2C55E0', '#C2257A', '#8C1656', '#FFC53D', '#D9980A'
W = '#FFFFFF'


def circle(cx, cy, r): return ellipse(cx, cy, r, r)


def ellipse(cx, cy, rx, ry):
    return f'M{cx - rx},{cy} a{rx},{ry} 0 1,0 {2 * rx},0 a{rx},{ry} 0 1,0 {-2 * rx},0 Z'


def poly(pts): return 'M' + ' L'.join(f'{x:.1f},{y:.1f}' for x, y in pts) + ' Z'


def fill(d, color): return dict(d=d, fill=color)


def line(d, color, w, join='round'): return dict(d=d, stroke=color, w=w, join=join)


def write(name, size, parts, dp=None, transform=None, height=None):
    out = [f'<?xml version="1.0" encoding="utf-8"?>\n<!-- Erzeugt von tools/zeichnungen.py – dort ändern. -->\n'
           f'<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
           f'    android:width="{dp or size}dp" android:height="{height or dp or size}dp"\n'
           f'    android:viewportWidth="{size}" android:viewportHeight="{height or size}">']
    pad = '    '
    if transform:  # (Faktor, x, y): alles verkleinert an diese Stelle setzen
        k, x, y = transform
        out.append(f'    <group android:scaleX="{k}" android:scaleY="{k}" android:translateX="{x:.2f}" android:translateY="{y:.2f}">')
        pad = '        '
    for p in parts:
        a = [f'android:pathData="{p["d"]}"']
        if 'fill' in p: a.append(f'android:fillColor="{p["fill"]}"')
        if 'stroke' in p:
            a += [f'android:strokeColor="{p["stroke"]}"', f'android:strokeWidth="{p["w"]}"',
                  'android:strokeLineCap="round"', f'android:strokeLineJoin="{p.get("join", "round")}"']
        out.append(pad + '<path\n' + pad + '    ' + ('\n' + pad + '    ').join(a) + ' />')
    if transform: out.append('    </group>')
    out.append('</vector>\n')
    with open(os.path.join(OUT, name + '.xml'), 'w') as f: f.write('\n'.join(out))


# --- Held: Stern mit Maske und Umhang ---
star_pts = [(60 + (44 if i % 2 == 0 else 26) * math.cos(-math.pi / 2 + i * math.pi / 5),
             58 + (44 if i % 2 == 0 else 26) * math.sin(-math.pi / 2 + i * math.pi / 5)) for i in range(10)]
hero = [
    fill('M36,46 L14,108 Q37,98 60,108 Q83,98 106,108 L84,46 Z', PINK),
    line('M36,46 L14,108 Q37,98 60,108 Q83,98 106,108 L84,46 Z', PINK2, 3),
    dict(d=poly(star_pts), fill=YEL, stroke=YEL, w=14),
    fill('M30,47 Q60,38 90,47 Q90,66 74,66 Q65,66 60,58 Q55,66 46,66 Q30,66 30,47 Z', BLUE),
    fill(circle(46, 54, 7) + ' ' + circle(74, 54, 7), W),
    fill(circle(47, 55, 3.6) + ' ' + circle(73, 55, 3.6), INK),
    line('M50,73 Q60,83 70,73', INK, 4),
]
write('hero', 120, hero, dp=120)
# App-Symbol: der Held passt in den inneren Kreis (66 von 108), den Android immer zeigt.
K_ICON = 0.66
write('ic_launcher_foreground', 108, hero, transform=(K_ICON, 54 - 60 * K_ICON, 54 - 61 * K_ICON))

# --- Sterne und Flamme ---
STAR = 'M12,2.8 L14.8,8.7 L21.2,9.6 L16.6,14.1 L17.7,20.5 L12,17.4 L6.3,20.5 L7.4,14.1 L2.8,9.6 L9.2,8.7 Z'
write('star_on', 24, [dict(d=STAR, fill=YEL, stroke=YEL2, w=1.6)])
write('star_off', 24, [dict(d=STAR, fill=W, stroke='#9FB0DC', w=1.6)])
write('flame', 24, [
    fill('M12.5,2 C13.1,6 18,8 18,14 A6,6 0 0,1 6,14 C6,11.4 7.3,9.8 8.5,8.5 C8.8,10 9.4,10.8 10.3,11.3 C10,8 10.5,5 12.5,2 Z', '#E8590C'),
    fill('M12,12.5 C13.6,14 14.5,15.1 14.5,16.7 A2.5,2.5 0 0,1 9.5,16.7 C9.5,15.1 10.4,14 12,12.5 Z', YEL)])

# --- Symbole (einfarbig, werden im Code eingefärbt) ---
K = '#FF000000'
icons = {
    'ic_back': ['M15,5 L8,12 L15,19'],
    'ic_close': ['M6,6 L18,18 M18,6 L6,18'],
    'ic_times': ['M6,6 L18,18 M18,6 L6,18'],
    'ic_plus': ['M12,5 L12,19 M5,12 L19,12'],
    'ic_normal': ['M3.5,19 L20.5,19 M11,19 L11,4 M11,14 L16,14 L16,19'],
    'ic_ruler': ['M3,7.5 L21,7.5 L21,16.5 L3,16.5 Z M7.5,7.5 L7.5,11 M12,7.5 L12,12.5 M16.5,7.5 L16.5,11'],
    'ic_numberline': ['M3,16 L21,16 M5,13 L5,19 M12,13 L12,19 M19,13 L19,19 M12,3.5 L12,9.5 M9.5,7.2 L12,9.7 L14.5,7.2'],
    'ic_calc': ['M7,4 L7,10 M4,7 L10,7 M14,7 L20,7 M4.8,14.8 L9.2,19.2 M9.2,14.8 L4.8,19.2 M14,15.2 L20,15.2 M14,18.8 L20,18.8'],
    'ic_fraction': [circle(12, 12, 8.5), 'M12,3.5 L12,20.5 M3.5,12 L20.5,12'],
    'ic_percent': ['M18.5,5.5 L5.5,18.5', circle(7.5, 7.5, 2.6), circle(16.5, 16.5, 2.6)],
    'ic_clock': [circle(12, 12, 8.8), 'M12,7 L12,12 L15.5,14'],
    'ic_euro': ['M18,6.5 A7,7 0 1,0 18,17.5 M4,10.3 L13.5,10.3 M4,13.7 L13.5,13.7'],
    'ic_area': ['M3.5,6 L20.5,6 L20.5,18 L3.5,18 Z', 'M6.5,18 L12.5,6 M12,18 L18,6'],
    'ic_meter': ['M8,3 L16,3 L16,21 L8,21 Z', 'M8,7.5 L12.5,7.5 M8,12 L11,12 M8,16.5 L12.5,16.5'],
    'ic_thermo': ['M9.5,13.5 L9.5,5.5 A2.5,2.5 0 0,1 14.5,5.5 L14.5,13.5 A4.3,4.3 0 1,1 9.5,13.5 Z', 'M12,9 L12,17'],
    'ic_triangle': ['M5,4.5 L5,19 L19.5,19 Z', 'M5,15 L9,15 L9,19'],
    'ic_speak': ['M4,4.500 H20 V16 H12 L7.500,20 V16 H4 Z', 'M8,8.700 H16 M8,12 H13'],
    'ic_duel': [circle(7, 7, 3), circle(17, 7, 3), 'M2.5,19 V17.500 Q2.5,13.500 7,13.500 Q11,13.500 11,17.500 V19 M13,19 V17.500 Q13,13.500 17,13.500 Q21.5,13.500 21.5,17.500 V19'],
    'ic_monster': ['M12,6.500 C17,6.500 19.500,11 19.500,15 V20.500 L17,18.500 L14.500,20.500 L12,18.500 L9.500,20.500 L7,18.500 L4.500,20.500 V15 C4.500,11 7,6.500 12,6.500 Z M8.500,7.500 L6.500,3.500 M15.500,7.500 L17.500,3.500', circle(9.5, 13, .9), circle(14.5, 13, .9)],
    'ic_cylinder': [ellipse(12, 6.2, 7, 2.9), 'M5,6.2 V17.8 A7,2.9 0 0 0 19,17.8 V6.2'],
    'ic_circle': [circle(12, 12, 8.5), 'M12,12 H20.5', circle(12, 12, .8)],
    'ic_map': ['M3.5,6 L9,4 L15,6 L20.5,4 V18 L15,20 L9,18 L3.5,20 Z', 'M9,4 V18 M15,6 V20'],
    'ic_mixed': [circle(6.8, 12, 4.4), 'M17.2,12 L17.2,7.6 A4.4,4.4 0 1,1 12.8,12 Z'],
    'ic_fraction_calc': ['M4,12 L13,12', 'M6.3,3.7 L10.7,3.7 L10.7,8 L6.3,8 Z', 'M6.3,16 L10.7,16 L10.7,20.300 L6.3,20.300 Z', 'M16.300,12 L21.700,12 M19,9.300 L19,14.700'],
    'ic_cart': ['M2.5,4 H5.5 L8,15.5 H18.5 L21,7 H6.2', circle(9.5, 19.5, 1.4), circle(17, 19.5, 1.4)],
    'ic_cuboid': ['M3.5,9 H15 V20 H3.5 Z M3.5,9 L8.5,4 H20.5 L15,9 M20.5,4 V15 L15,20'],
    'ic_power': ['M4.5,10 L13,20 M13,10 L4.5,20', 'M16,5.5 A2.300,2.300 0 0,1 20.300,6.600 L16,12 H20.800'],
    'ic_divisor': ['M12,3.5 L12,9 M12,9 L5.5,14 M12,9 L18.5,14 M5.5,14 L5.5,20 M18.5,14 L18.5,20'],
    'ic_data': ['M5,19.5 L5,13 M12,19.5 L12,5 M19,19.5 L19,9.5'],
    'ic_equation': ['M3.5,8 L10,16 M10,8 L3.5,16', 'M13.5,10 L20.5,10 M13.5,14.2 L20.5,14.2'],
    'ic_angle': ['M19.5,19 L4.5,19 L15,5', 'M12.5,19 A8,8 0 0,0 9.3,12.6'],
    'ic_roman': ['M4,5 L20,5 M4,19 L20,19', 'M7.5,5 L7.5,19', 'M11,5 L14.200,19 L17.5,5'],
    'ic_calendar': ['M4,6 L20,6 L20,20 L4,20 Z M4,10.8 L20,10.8', 'M8.5,3.5 L8.5,7 M15.5,3.5 L15.5,7', 'M8.5,15.3 L8.5,15.31 M12,15.3 L12,15.31 M15.5,15.3 L15.5,15.31'],
    'ic_shapes': [circle(7.5, 16.5, 4), 'M14,12.5 L21,12.5 L21,20.5 L14,20.5 Z', 'M12,3 L17,9.5 L7,9.5 Z'],
    'ic_weight': ['M7,9 L17,9 L20,20 L4,20 Z', circle(12, 6, 2.8)],
    'ic_long_divide': ['M12,4.6 L12,4.61 M12,11 L12,11.01', 'M4,16 L20,16', 'M12,20.5 L20,20.5'],
    'ic_written': ['M7,4 L15,12 M15,4 L7,12', 'M4,16 L20,16', 'M12,20.5 L20,20.5'],
    'ic_big': ['M5,19 L5,15 M12,19 L12,10.5 M19,19 L19,5'],
    'ic_remainder': ['M5.5,9 L5.5,9.01 M5.5,15 L5.5,15.01', 'M11,18.5 L11,5.5 L15.3,5.5 A3.4,3.4 0 0,1 15.3,12.3 L11,12.3 M15,12.3 L19,18.5'],
    'ic_double': ['M12,7 L12,18', 'M12,12.5 C10,5.5 3.5,3.5 3.5,8 C3.5,11.5 8,12.5 12,12.5 C7.5,12.5 5,15 6.5,17.8 C8.3,20.5 11.5,17 12,12.5', 'M12,12.5 C14,5.5 20.5,3.5 20.5,8 C20.5,11.5 16,12.5 12,12.5 C16.5,12.5 19,15 17.5,17.8 C15.7,20.5 12.5,17 12,12.5'],
    'ic_compare': ['M18,5 L6,12 L18,19'],
    'ic_chevron': ['M9,5 L16,12 L9,19'],
    'ic_gear': [circle(12, 12, 3.2), 'M12,3 L12,6 M12,18 L12,21 M3,12 L6,12 M18,12 L21,12 M5.6,5.6 L7.8,7.8 M16.2,16.2 L18.4,18.4 M18.4,5.6 L16.2,7.8 M7.8,16.2 L5.6,18.4'],
    'ic_mix': ['M4,7 L8,7 L16,17 L20,17 M4,17 L8,17 L10,14.5 M14,9.5 L16,7 L20,7 M18,4.5 L20.5,7 L18,9.5 M18,14.5 L20.5,17 L18,19.5'],
    'ic_grid': ['M4,4 L20,4 L20,20 L4,20 Z M4,9.3 L20,9.3 M4,14.6 L20,14.6 M9.3,4 L9.3,20 M14.6,4 L14.6,20'],
    'ic_check': ['M5,12.5 L10,17.5 L19,7'],
    'ic_homework': ['M5,3.5 L19,3.5 L19,20.5 L5,20.5 Z', 'M8.5,12.5 L11,15 L15.5,9'],
    'ic_riddle': ['M4,8 L8.6,8 A2.6,2.6 0 1,1 13.4,8 L18,8 L18,12.2 A2.4,2.4 0 1,1 18,16.8 L18,21 L4,21 L4,16.8 A2.4,2.4 0 1,0 4,12.2 Z'],
    'ic_wall': ['M8.7,4 L15.3,4 L15.3,9.3 L8.7,9.3 Z', 'M5.5,9.3 L18.5,9.3 L18.5,14.6 L5.5,14.6 Z M12,9.3 L12,14.6', 'M2.5,14.6 L21.5,14.6 L21.5,20 L2.5,20 Z M8.8,14.6 L8.8,20 M15.2,14.6 L15.2,20'],
    'ic_memory': ['M3.5,7 L12,7 L12,20.5 L3.5,20.5 Z', 'M12,16.5 L20.5,16.5 L20.5,3.5 L12,3.5 L12,7', circle(16.2, 10, 1.6)],
    'ic_again': ['M19,12 A7,7 0 1,1 16.8,6.9 M19,4 L19,8 L15,8'],
    'ic_bulb': ['M9,18 L15,18 M10,21 L14,21 M8.5,14.5 A6,6 0 1,1 15.5,14.5 C14.9,15 14.7,15.5 14.7,16 L9.3,16 C9.3,15.5 9.1,15 8.5,14.5 Z'],
    'ic_sound': ['M4,9.5 L4,14.5 L7.5,14.5 L12,18.5 L12,5.5 L7.5,9.5 Z M15.5,9 A4.2,4.2 0 0,1 15.5,15 M18,6.5 A8,8 0 0,1 18,17.5'],
    'ic_vibrate': ['M8,4 L16,4 L16,20 L8,20 Z', 'M11,17 L13,17', 'M4.5,8 L4.5,16 M19.5,8 L19.5,16 M1.5,10.5 L1.5,13.5 M22.5,10.5 L22.5,13.5'],
    'ic_kids': [circle(9, 8.5, 3.5), 'M3,19.5 C3,16 5.6,14 9,14 C12.4,14 15,16 15,19.5 M16,5.3 A3.5,3.5 0 0,1 16,11.7 M17.5,14.4 C19.7,15.1 21,16.9 21,19.5'],
    'ic_eye': ['M2.5,12 C2.5,12 6,5.5 12,5.5 C18,5.5 21.5,12 21.5,12 C21.5,12 18,18.5 12,18.5 C6,18.5 2.5,12 2.5,12 Z', circle(12, 12, 2.8)],
}
for name, ds in icons.items():
    write(name, 24, [line(d, K, 3.4 if name == 'ic_times' else 2.6) for d in ds])
write('ic_divide', 24, [fill(circle(12, 6.5, 2.8) + ' ' + circle(12, 17.5, 2.8), K), line('M4.5,12 L19.5,12', K, 2.8)])

# --- Tiere (Reihenfolge wie ProfileRules.AVATARS) ---
eyes = lambda y=33, dx=10, r=3.4: fill(circle(32 - dx, y, r) + ' ' + circle(32 + dx, y, r), INK)
smile = lambda y=46, w=5: line(f'M{32 - w},{y} Q32,{y + 4} {32 + w},{y}', INK, 2.4)
animals = {
    'animal_fox': [fill('M10,8 L27,18 L12,34 Z M54,8 L37,18 L52,34 Z', '#B9480F'),
                   fill('M32,14 C50,14 56,28 54,38 C51,50 40,57 32,57 C24,57 13,50 10,38 C8,28 14,14 32,14 Z', '#F07A2B'),
                   fill('M11,39 C20,36 28,42 32,50 C36,42 44,36 53,39 C50,50 40,57 32,57 C24,57 14,50 11,39 Z', W),
                   eyes(), fill(ellipse(32, 49, 4.4, 3.4), INK)],
    'animal_panda': [fill(circle(14, 16, 9) + ' ' + circle(50, 16, 9), INK),
                     dict(d=circle(32, 34, 24), fill=W, stroke='#CBD8F5', w=2),
                     fill(ellipse(22, 32, 6.5, 8) + ' ' + ellipse(42, 32, 6.5, 8), INK),
                     fill(circle(23, 31, 2.6) + ' ' + circle(41, 31, 2.6), W),
                     fill(ellipse(32, 43, 4, 3), INK), smile(49)],
    'animal_unicorn': [fill('M27,16 L32,1 L37,16 Z', YEL), line('M29,11 L35,9 M30,6.5 L34,5', YEL2, 1.6),
                       dict(d='M14,22 L17,7 L26,17 Z M50,22 L47,7 L38,17 Z', fill=W, stroke='#CBD8F5', w=2),
                       dict(d=circle(32, 36, 22), fill=W, stroke='#CBD8F5', w=2),
                       fill('M20,18 C26,10 40,12 44,20 C38,18 32,21 28,26 C27,22 24,19 20,18 Z', '#E85FA6'),
                       fill('M44,20 C50,24 52,32 50,40 C47,34 44,30 40,28 Z', '#9B6BE0'),
                       eyes(36, 9, 3), fill(circle(22, 45, 3.2) + ' ' + circle(42, 45, 3.2), '#FFC2DD'), smile(47, 4)],
    'animal_frog': [fill(circle(18, 17, 11) + ' ' + circle(46, 17, 11) + ' ' + ellipse(32, 38, 27, 20), '#3FA85F'),
                    fill(circle(18, 16, 6.5) + ' ' + circle(46, 16, 6.5), W), eyes(17, 13.5, 3.2),
                    line('M16,40 Q32,54 48,40', INK, 3)],
    'animal_tiger': [fill(circle(14, 15, 8) + ' ' + circle(50, 15, 8), '#E9782A'), fill(circle(14, 15, 4) + ' ' + circle(50, 15, 4), '#FFD9B8'),
                     fill(circle(32, 35, 24), '#F28C28'),
                     fill('M26,12 L29,20 L32,13 L35,20 L38,12 Z M9,30 L18,32 L10,36 Z M55,30 L46,32 L54,36 Z', INK),
                     fill(ellipse(32, 46, 13, 10), W), eyes(32, 10, 3.2), fill(ellipse(32, 42, 4, 3), '#C2257A'),
                     line('M32,45 L32,48 M27,50 Q32,53 37,50', INK, 2.2)],
    'animal_penguin': [fill(circle(32, 34, 25), '#2B3570'),
                       fill('M32,22 C38,14 50,18 50,30 C50,44 42,54 32,54 C22,54 14,44 14,30 C14,18 26,14 32,22 Z', W),
                       eyes(31, 8, 3.4), fill('M26,38 L38,38 L32,46 Z', '#F59E0B')],
    'animal_lion': [fill(circle(32, 34, 28), '#C9731E'), fill(circle(17, 17, 6) + ' ' + circle(47, 17, 6), '#F6B94A'),
                    fill(circle(32, 36, 19), '#F6B94A'), fill(ellipse(32, 45, 9, 7), '#FFE3A8'), eyes(33, 8, 3),
                    fill('M28,40 L36,40 L32,44 Z', INK), line('M32,44 L32,46 M28,48 Q32,51 36,48', INK, 2.2)],
    'animal_koala': [fill(circle(12, 24, 11) + ' ' + circle(52, 24, 11), '#8E9AAF'), fill(circle(12, 24, 6) + ' ' + circle(52, 24, 6), '#E6E9F0'),
                     fill(circle(32, 36, 21), '#A3AEC2'), eyes(32, 9, 3.2), fill(ellipse(32, 41, 6, 8), INK), smile(51, 4)],
    'animal_rabbit': [dict(d=ellipse(23, 16, 6, 15) + ' ' + ellipse(41, 16, 6, 15), fill=W, stroke='#CBD8F5', w=2),
                      fill(ellipse(23, 16, 2.6, 10) + ' ' + ellipse(41, 16, 2.6, 10), '#FFB3CF'),
                      dict(d=circle(32, 40, 20), fill=W, stroke='#CBD8F5', w=2), eyes(37, 8, 3.2),
                      fill(ellipse(32, 45, 3.4, 2.6), '#E85FA6'), line('M32,47 L32,50 M28,51 Q32,54 36,51', INK, 2.2)],
    'animal_dolphin': [fill('M30,14 L38,4 L42,16 Z', '#2E7CD6'),
                       fill('M8,40 C8,22 22,12 38,14 C52,16 58,28 58,36 C58,42 52,44 46,42 C40,52 26,56 16,52 C10,50 8,46 8,40 Z', '#4F9BEA'),
                       fill('M14,44 C24,50 38,48 46,42 C40,52 26,56 16,52 C12,50 12,47 14,44 Z', '#D8ECFF'),
                       fill(circle(36, 28, 3.4), INK), line('M44,36 Q50,39 56,36', INK, 2.2)],
    'animal_unknown': [fill(circle(32, 32, 24), YEL), eyes(28, 8, 3.4), line('M22,38 Q32,48 42,38', INK, 3)],
}
for name, parts in animals.items(): write(name, 64, parts)

# --- Kleidung und Zuhause ---
# Brillen: Mitte bei (32,32). Hüte: unterer Rand bei (32,60). Beide werden an die Ankerpunkte des Tieres gesetzt.
# Umhänge und Zuhause füllen den ganzen Kreis (96 breit, das Tier belegt davon 72).
def small_star(cx, cy, r):
    return poly([(cx + (r if i % 2 == 0 else r * .48) * math.cos(-math.pi / 2 + i * math.pi / 5),
                  cy + (r if i % 2 == 0 else r * .48) * math.sin(-math.pi / 2 + i * math.pi / 5)) for i in range(10)])


CAPE = 'M30,58 C18,64 10,78 4,98 L92,98 C86,78 78,64 66,58 Z'
FOLDS = 'M30,76 L25,96 M66,76 L71,96'
flower = lambda x, y, c: [fill(' '.join(circle(x + 2.6 * math.cos(a), y + 2.6 * math.sin(a), 2.1) for a in [k * math.tau / 5 for k in range(5)]), c),
                          fill(circle(x, y, 1.7), YEL)]
wear64 = {
    'wear_glasses': [dict(d=circle(22, 32, 7.6) + ' ' + circle(42, 32, 7.6), fill='#40FFFFFF', stroke=PINK, w=2.8),
                     line('M29.6,31 Q32,29 34.4,31', PINK, 2.8)],
    'wear_sunglasses': [dict(d='M12.5,26 L30,26 C30,36 27,40 21.5,40 C15.5,40 12.5,35 12.5,26 Z M34,26 L51.5,26 C51.5,35 48.5,40 42.5,40 C37,40 34,36 34,26 Z',
                             fill='#111733', stroke=YEL, w=2),
                        line('M12.5,26 L51.5,26', YEL, 2.8), line('M17,30 L20,34 M38.5,30 L41.5,34', '#8DA2DB', 2)],
    'wear_party_hat': [dict(d='M32,33 L45,58 Q32,62 19,58 Z', fill='#19A7A0', stroke='#0B7285', w=1.6),
                       line('M28,42 L38.5,46.5 M23.5,50.5 L42,56', YEL, 3.2),
                       fill(circle(32, 32, 4.4), PINK)],
    'wear_crown': [dict(d='M18,59 L15,41 L24,49 L32,37 L40,49 L49,41 L46,59 Z', fill=YEL, stroke=YEL2, w=2),
                   fill(circle(32, 53, 2.8), PINK), fill(circle(24, 54, 2) + ' ' + circle(40, 54, 2), BLUE)],
}
wear96 = {
    'wear_meadow': [fill('M0,0 L96,0 L96,96 L0,96 Z', '#BFE6FF'), fill(circle(79, 21, 8), YEL),
                    fill('M0,60 Q24,46 52,60 Q76,50 96,58 L96,96 L0,96 Z', '#8FD694'),
                    fill('M0,74 Q40,62 96,76 L96,96 L0,96 Z', '#5DBB6A')]
                   + flower(12, 67, PINK) + flower(84, 68, W) + flower(24, 84, W) + flower(72, 85, PINK) + flower(48, 90, '#9B6BE0'),
    'wear_space': [fill('M0,0 L96,0 L96,96 L0,96 Z', '#6A5BD0'), fill(circle(78, 24, 8), '#FF9F5A'),
                   line('M66,28 Q78,31 90,19', '#FFE3A8', 2.6),
                   fill(circle(12, 74, 13), '#8E80EA'), fill(circle(9, 70, 3) + ' ' + circle(17, 78, 2.2), '#6A5BD0'),
                   fill(' '.join(small_star(x, y, r) for x, y, r in [(18, 24, 4), (34, 9, 2.6), (62, 9, 3), (7, 46, 2.6), (89, 50, 3.2), (80, 76, 4), (50, 91, 3)]), '#FFE08A')],
    'wear_red_cape': [dict(d=CAPE, fill='#D92D3A', stroke='#9C1823', w=2), line(FOLDS, '#9C1823', 2), fill(circle(48, 82, 4), YEL)],
    'wear_star_cape': [dict(d=CAPE, fill=BLUE, stroke='#1C3AA6', w=2), line(FOLDS, '#1C3AA6', 2),
                       fill(' '.join(small_star(x, y, r) for x, y, r in [(48, 84, 5), (19, 80, 3.6), (77, 80, 3.6), (34, 91, 2.8), (62, 91, 2.8)]), YEL)],
}
for name, parts in wear64.items(): write(name, 64, parts)
for name, parts in wear96.items(): write(name, 96, parts)

# --- Abenteuer: Welten (360 × 120, der Weg liegt auf y = 100), Ziele und Truhe (64, Boden bei y = 62) ---
def rect(x, y, w, h): return f'M{x},{y} h{w} v{h} h{-w} Z'


def box(d, color, edge, w=1.6): return dict(d=d, fill=color, stroke=edge, w=w)


def tree(x, y, k=1.0, c='#5DBB6A', dark='#48A65A'):
    return [fill(rect(x - 3 * k, y - 20 * k, 6 * k, 20 * k), '#A9764A'),
            fill(' '.join([circle(x - 9 * k, y - 25 * k, 10 * k), circle(x + 9 * k, y - 25 * k, 10 * k), circle(x, y - 36 * k, 13 * k)]), c),
            fill(circle(x - 4 * k, y - 38 * k, 3 * k) + ' ' + circle(x + 8 * k, y - 26 * k, 3 * k), dark)]


def fir(x, y, k=1.0, c='#3F9A6B'):
    return [fill(rect(x - 2.5 * k, y - 8 * k, 5 * k, 8 * k), '#A9764A'),
            fill(f'M{x},{y - 52 * k} L{x + 13 * k},{y - 30 * k} L{x - 13 * k},{y - 30 * k} Z M{x},{y - 40 * k} L{x + 17 * k},{y - 8 * k} L{x - 17 * k},{y - 8 * k} Z', c)]


def snow_fir(x, y, k):  # Tanne mit Schnee auf den Ästen
    snow = f'M{x},{y - 52 * k} L{x + 6 * k},{y - 42 * k} L{x + 2 * k},{y - 44 * k} L{x - 2 * k},{y - 41 * k} L{x - 6 * k},{y - 42 * k} Z'
    for a, b, bottom, h in ((13, 9.5, 30, 6), (17, 12.8, 8, 8)):
        for side in (-1, 1):
            snow += f' M{x + side * a * k},{y - bottom * k} L{x + side * b * k},{y - (bottom + h) * k} L{x + side * (b - 3) * k},{y - bottom * k} Z'
    return fir(x, y, k, '#3C8C74') + [fill(snow, W)]


def cloud(x, y, k=1.0): return fill(' '.join([circle(x, y, 7 * k), circle(x + 9 * k, y - 4 * k, 9 * k), circle(x + 19 * k, y, 7 * k), f'M{x},{y} v{7 * k} h{19 * k} v{-7 * k} Z']), W)  # gleiche Drehrichtung wie die Kreise, sonst entstehen Löcher


def house(x, w, h, c, roof):
    top = 78 - h
    return [fill(rect(x, top, w, h), c), fill(f'M{x - 3},{top} L{x + w / 2},{top - 13} L{x + w + 3},{top} Z', roof),
            fill(' '.join(rect(x + w * f - 3, top + 7, 6, 8) for f in (.28, .72)), '#FFF6DC')]


def awning(x, y, w, n, a, b, h=9):
    s = w / n
    return [fill(f'M{x + i * s:.1f},{y} h{s:.1f} v{h} a{s / 2:.1f},{s / 2:.1f} 0 0,1 {-s:.1f},0 Z', a if i % 2 == 0 else b) for i in range(n)]


def sheep(x, y, k=1.0):
    return [line(f'M{x - 5 * k},{y - 6 * k} v{6 * k} M{x + 5 * k},{y - 6 * k} v{6 * k}', INK, 2 * k),
            fill(' '.join(circle(x + a * k, y - b * k, c * k) for a, b, c in ((-7, 10, 5), (0, 12, 6.5), (7, 10, 5), (0, 8, 5.5))), W),
            fill(ellipse(x - 12 * k, y - 11 * k, 3.6 * k, 4.6 * k), INK), fill(circle(x - 13 * k, y - 12 * k, 1 * k), W)]


def palm(x, y, k=1.0):
    tx, ty = x + 7 * k, y - 40 * k
    leaves = [(24, 2, 13, -13, 11, -4), (-22, 2, -11, -13, -10, -4), (19, 15, 17, -3, 9, 4), (-17, 15, -16, -3, -8, 4), (5, -15, -3, -9, 6, -5)]
    return [line(f'M{x},{y} Q{x + 1 * k},{y - 22 * k} {tx},{ty}', '#A9764A', 5 * k),
            fill(' '.join(f'M{tx},{ty} Q{tx + a * k},{ty + b * k} {tx + ex * k},{ty + ey * k} Q{tx + c * k},{ty + d * k} {tx},{ty} Z' for ex, ey, a, b, c, d in leaves), '#3FA563'),
            fill(circle(tx - 2 * k, ty + 3 * k, 2.6 * k) + ' ' + circle(tx + 3 * k, ty + 3.5 * k, 2.6 * k), '#7B4F2C')]


def fish(x, y, k, c, dark):  # schwimmt nach rechts
    return [fill(f'M{x - 8 * k},{y} L{x - 17 * k},{y - 6 * k} L{x - 17 * k},{y + 6 * k} Z', dark), fill(ellipse(x, y, 11 * k, 7 * k), c),
            line(f'M{x - 1 * k},{y - 5 * k} Q{x + 2 * k},{y} {x - 1 * k},{y + 5 * k}', W, 1.8 * k), fill(circle(x + 6 * k, y - 1.5 * k, 1.5 * k), INK)]


def weed(x, y, h, c):
    return line(' '.join(f'M{x + a},{y} q{-5 * v},{-h * f / 4:.1f} 0,{-h * f / 2:.1f} t0,{-h * f / 2:.1f}' for a, f, v in ((0, 1, 1), (7, .7, -1), (-7, .6, -1))), c, 4)


def coral(x, y, k, c):
    return line(f'M{x},{y} v{-24 * k} M{x},{y - 8 * k} q{-10 * k},0 {-10 * k},{-12 * k} M{x},{y - 12 * k} q{10 * k},0 {10 * k},{-14 * k}', c, 5 * k)


def cone(x, y): return [fill(f'M{x - 5},{y} L{x - 1.5},{y - 13} h3 L{x + 5},{y} Z', '#F26B21'), line(f'M{x - 2.4},{y - 6} h4.8', W, 2.6), line(f'M{x - 6.5},{y} h13', '#C9510F', 2.4)]


def pizza(x, y, r, parts=8, missing=0):
    """Pizza in [parts] Stücken; die ersten [missing] ab oben im Uhrzeigersinn fehlen."""
    at = lambda i, k=1.0: (x + r * k * math.sin(2 * math.pi * i / parts), y - r * k * math.cos(2 * math.pi * i / parts))
    out = [fill(circle(x, y, r), '#F6E3C0')]
    for i in range(missing, parts):
        (ax, ay), (bx, by), (cx, cy), (dx, dy) = at(i), at(i + 1), at(i, .8), at(i + 1, .8)
        px, py = at(i + .5, .55)
        out += [fill(f'M{x},{y} L{ax:.1f},{ay:.1f} A{r},{r} 0 0,1 {bx:.1f},{by:.1f} Z', '#D08B45'),
                fill(f'M{x},{y} L{cx:.1f},{cy:.1f} A{r * .8:.1f},{r * .8:.1f} 0 0,1 {dx:.1f},{dy:.1f} Z', '#FFD35E'), fill(circle(round(px, 1), round(py, 1), r * .13), '#D9483B')]
    return out + [line(' '.join(f'M{x},{y} L{at(i)[0]:.1f},{at(i)[1]:.1f}' for i in range(missing, parts + (1 if missing else 0))), '#B06F30', max(r * .06, .8))]


def liana(x, y, bow, drop, c='#2F8F4E'):
    """Hängende Liane von (x, y) nach rechts, mit Blättern."""
    mid = x + bow / 2
    return [line(f'M{x},{y} Q{mid},{y + 2 * drop} {x + bow},{y}', c, 2.2),
            fill(' '.join(ellipse(round(x + bow * t, 1), round(y + 4 * drop * t * (1 - t) + 3, 1), 2.2, 3.8) for t in (.2, .35, .5, .65, .8)), c)]


def fern(x, y, k, c):  # Blätterbusch am Boden
    return fill(' '.join(f'M{x},{y} Q{x + a * k},{y - b * k} {x + ex * k},{y - ey * k} Q{x + c_ * k},{y - d * k} {x},{y} Z'
                         for a, b, ex, ey, c_, d in ((-14, 16, -20, 12, -8, 3), (-10, 24, -11, 26, -2, 12), (-4, 26, 1, 32, 5, 14), (4, 24, 12, 25, 9, 9), (8, 16, 21, 11, 12, 2))), c)


def sunflower(x, y, h, k=1.0):
    ty = y - h
    petals = ' '.join(circle(round(x + 6.4 * k * math.cos(i * math.tau / 9), 1), round(ty + 6.4 * k * math.sin(i * math.tau / 9), 1), 2.9 * k) for i in range(9))
    return [line(f'M{x},{y} V{ty}', '#3FA563', 2.6 * k), fill(f'M{x},{y - h * .3} q{9 * k},{-2 * k} {11 * k},{-9 * k} q{-9 * k},0 {-11 * k},{9 * k} Z', '#3FA563'),
            fill(petals, YEL), fill(circle(x, ty, 4.8 * k), '#7B4F2C')]


def tulip(x, y, h, c):
    ty = y - h
    return [line(f'M{x},{y} V{ty}', '#3FA563', 2), fill(f'M{x - 5},{ty - 9} L{x - 2},{ty - 5} L{x},{ty - 10} L{x + 2},{ty - 5} L{x + 5},{ty - 9} V{ty - 3} a5,5 0 0,1 -10,0 Z', c)]


def show_tent(x, y, w, h, a, b):  # gestreiftes Zelt mit Fahne
    top, mid, n = y - h, y - h * .5, 6
    out = [fill(rect(x + w * .06, mid, w * .88, h * .5), b), fill(' '.join(rect(round(x + w * (.06 + .88 * i / n), 1), mid, round(w * .88 / n, 1), h * .5) for i in range(0, n, 2)), a)]
    out += [fill(f'M{x + w / 2},{top} L{x + w * i / n:.1f},{mid} H{x + w * (i + 1) / n:.1f} Z', a if i % 2 == 0 else b) for i in range(n)]
    return out + awning(x, mid, w, n, a, b, 3) + [fill(f'M{x + w * .4},{y} V{y - h * .3} Q{x + w / 2},{y - h * .46} {x + w * .6},{y - h * .3} V{y} Z', '#5B2C63'),
                                                   line(f'M{x + w / 2},{top + 1} V{top - 9}', INK, 1.4), fill(f'M{x + w / 2},{top - 9} l9,3 l-9,3 Z', YEL)]


def flamingo(x, y, k=1.0):
    return [line(f'M{x - 1.5 * k},{y - 14 * k} V{y} M{x + 2 * k},{y - 14 * k} l2,{5 * k} l-3,{4 * k}', '#D6336C', 1.3), fill(ellipse(x, y - 17 * k, 8 * k, 5 * k), '#F783AC'),
            line(f'M{x + 6 * k},{y - 18 * k} q{7 * k},{-4 * k} {2 * k},{-9 * k} q{-4 * k},{-7 * k} {3 * k},{-8 * k}', '#F783AC', 2.6 * k), fill(circle(x + 11.5 * k, y - 34.5 * k, 2.8 * k), '#F783AC'),
            fill(f'M{x + 13 * k},{y - 36 * k} l{5 * k},{3 * k} l{-3 * k},{2.4 * k} Z', INK)]


def cypress(x, y, k=1.0): return [fill(rect(x - 1.6 * k, y - 8 * k, 3.2 * k, 8 * k), '#8A5A33'), fill(f'M{x},{y - 46 * k} Q{x + 11 * k},{y - 18 * k} {x + 6 * k},{y - 6 * k} H{x - 6 * k} Q{x - 11 * k},{y - 18 * k} {x},{y - 46 * k} Z', '#3E8E5A')]


def balloon(x, y, c): return [line(f'M{x},{y} q-3,8 0,16', '#8794B5', 1.1), fill(ellipse(x, y - 7, 5.6, 7), c), fill(f'M{x - 2},{y + 1.5} L{x},{y - 1} L{x + 2},{y + 1.5} Z', c), fill(ellipse(x - 2, y - 9.5, 1.2, 2), W)]


def sailboat(x, y, k, c):
    return [box(f'M{x - 15 * k},{y} H{x + 15 * k} L{x + 10 * k},{y + 7 * k} H{x - 10 * k} Z', '#8A5A33', '#5E3A1C', 1.4), line(f'M{x},{y} V{y - 28 * k}', '#5E3A1C', 1.8),
            fill(f'M{x + 1.5 * k},{y - 27 * k} L{x + 14 * k},{y - 3 * k} H{x + 1.5 * k} Z', W), fill(f'M{x - 1.5 * k},{y - 23 * k} L{x - 11 * k},{y - 3 * k} H{x - 1.5 * k} Z', c)]


def gear(x, y, r, c, hole):
    return [line(' '.join(f'M{x + (r - 1) * math.cos(a):.1f},{y + (r - 1) * math.sin(a):.1f} L{x + (r + 3) * math.cos(a):.1f},{y + (r + 3) * math.sin(a):.1f}' for a in (i * math.pi / 4 for i in range(8))), c, r * .42),
            fill(circle(x, y, r), c), fill(circle(x, y, r * .4), hole)]


def seal(x, y, k):  # schaut nach rechts
    return [box(f'M{x - 20 * k},{y - 7 * k} q{-5 * k},{-4 * k} {-3 * k},{-6 * k} q{5 * k},{0} {7 * k},{5 * k} q{12 * k},{-2 * k} {18 * k},{-10 * k} q{2 * k},{-9 * k} {10 * k},{-9 * k} q{8 * k},0 {8 * k},{8 * k} q{-1 * k},{12 * k} {-6 * k},{19 * k} H{x - 10 * k} q{-7 * k},0 {-10 * k},{-7 * k} Z', '#7F8DB0', '#46557F', 1.5),
            fill(f'M{x + 6 * k},{y - 6 * k} q{-1 * k},{6 * k} {-7 * k},{6 * k} h{10 * k} q{1 * k},{-3 * k} {-3 * k},{-6 * k} Z', '#46557F'), fill(circle(x + 14 * k, y - 20 * k, 1.3 * k) + ' ' + circle(x + 19.5 * k, y - 18.5 * k, 1.3 * k), INK)]


def iceberg(x, y, w, h): return [fill(f'M{x},{y} L{x + w * .22},{y - h * .62} L{x + w * .45},{y - h} L{x + w * .7},{y - h * .55} L{x + w},{y} Z', W), fill(f'M{x + w * .45},{y - h} L{x + w * .7},{y - h * .55} L{x + w},{y} H{x + w * .55} Z', '#BFE0F2')]


def light_chain(x, y, bow, drop):
    n = 6
    return [line(f'M{x},{y} Q{x + bow / 2},{y + 2 * drop} {x + bow},{y}', '#6A5A8C', 1.4)] + [
        fill(circle(round(x + bow * i / n, 1), round(y + 4 * drop * i / n * (1 - i / n) + 2.4, 1), 2.4), c) for i, c in zip(range(1, n), (YEL, '#F0808A', '#8FD0EE', YEL, '#9FDCAE'))]


SKY, PATH, PATH2 = '#D3EDFF', '#F3DDB0', '#DDBF85'
way = [fill('M0,89 Q180,85 360,89 L360,111 Q180,113 0,111 Z', PATH), line('M0,111 Q180,113 360,111', PATH2, 2)]
worlds = {
    'world_forest': [fill(rect(0, 0, 360, 120), SKY), fill(circle(34, 20, 10), YEL), cloud(84, 20), cloud(214, 16, .8),
                     fill('M0,62 Q60,36 130,58 Q200,34 270,56 Q320,42 360,54 L360,120 L0,120 Z', '#A9DDAF')]
                    + fir(62, 84, .8) + tree(112, 84, .85) + fir(162, 82, .95) + tree(214, 84, .8, '#7CCB72', '#5DBB6A') + fir(262, 84, .85)
                    + [fill('M0,82 Q180,74 360,82 L360,120 L0,120 Z', '#7CCB84')] + way
                    + flower(28, 85, W) + flower(136, 83, PINK) + flower(190, 82, W) + flower(240, 83, PINK),
    'world_station': [fill(rect(0, 0, 360, 120), '#DDEBFB'), cloud(40, 20), cloud(236, 18, .9)]
                     + house(8, 34, 34, '#F2C9A8', '#C96F4A') + house(48, 30, 26, '#C9D8F2', '#6C86BD') + house(232, 34, 30, '#F6DDA0', '#C98A2B')
                     + [fill(rect(92, 34, 128, 44), '#F7E7CF'), fill('M84,34 L156,12 L228,34 Z', '#B4553F'),
                        fill(' '.join(f'M{x},78 v-20 a8,8 0 0,1 16,0 v20 Z' for x in (100, 124, 172, 196)), '#8FB7E8'),
                        box(circle(156, 29, 7.5), W, INK, 2), line('M156,29 L156,24.5 M156,29 L159.5,30.5', INK, 1.8),
                        fill(rect(148, 54, 16, 24), '#8A5A3C'),
                        fill(rect(0, 78, 360, 42), '#C3CCDD'), fill(rect(0, 78, 360, 4), '#EEF2FA')] + way,
    'world_market': [fill(rect(0, 0, 360, 120), '#FFEFD2'), fill(circle(326, 17, 9), YEL), cloud(24, 18, .9), cloud(192, 14, .8)]
                    + house(4, 40, 40, '#F7C6B4', '#C4614D') + house(50, 36, 32, '#BFE3DC', '#3F9488') + house(146, 38, 36, '#D9CDF3', '#7D67C0')
                    + house(236, 40, 40, '#F9DA94', '#CC8D22')
                    + [fill(rect(0, 78, 360, 42), '#E9D3AE')]
                    + [p for x, a in ((94, '#E2574C'), (190, '#2F8FD8')) for p in
                       [line(f'M{x + 3},50 L{x + 3},82 M{x + 39},50 L{x + 39},82', '#9A6A41', 2.6), fill(rect(x, 66, 42, 16), '#C98F5B'),
                        fill(' '.join(circle(x + 7 + 7 * i, 65, 3.8) for i in range(5)), '#F28C28' if x == 94 else '#5DBB6A')] + awning(x - 3, 42, 48, 6, a, W)]
                    + way,
    'world_farm': [fill(rect(0, 0, 360, 120), SKY), fill(circle(30, 20, 10), YEL), cloud(66, 18), cloud(238, 18, .9),
                   fill('M0,60 Q70,40 150,58 Q230,42 360,56 L360,120 L0,120 Z', '#B9E3A6'),
                   fill('M222,78 Q240,54 360,52 L360,90 L222,90 Z', '#F4D67A'),
                   line('M250,80 Q262,64 290,56 M276,80 Q290,66 318,56 M304,80 Q316,68 344,56', '#DDB84A', 2)]
                  + [fill('M136,78 v-40 a9,9 0 0,1 18,0 v40 Z', '#C9D3E3'), line('M136,48 h18 M136,60 h18', '#A3B1C9', 1.6),
                     fill(rect(80, 44, 54, 36), '#D9483B'), fill('M74,46 L82,30 L107,18 L132,30 L140,46 Z', '#8E2B24'), fill('M82,46 L88,34 L107,25 L126,34 L132,46 Z', '#D9483B'),
                     box(rect(96, 56, 22, 24), '#F6E3D3', W, 2), line('M97,57 L117,79 M117,57 L97,79', '#C2705F', 2), box(rect(101, 33, 12, 10), '#5B2A22', W, 1.8)]
                  + tree(48, 82, .85) + [fill(' '.join(circle(48 + a, 82 - b, 2.4) for a, b in ((-9, 22), (3, 33), (9, 20), (-3, 26))), '#D9483B')]
                  + [fill('M0,82 Q180,74 360,82 L360,120 L0,120 Z', '#7CCB84'),
                     line('M164,70 V85 M182,70 V85 M200,70 V85 M218,70 V85 M160,74 H222 M160,80 H222', '#B98A56', 2.6)]
                  + sheep(192, 87, .95) + way + flower(24, 85, W) + flower(66, 84, PINK) + flower(238, 84, W),
    'world_island': [fill(rect(0, 0, 360, 120), SKY), fill(circle(326, 18, 10), YEL), cloud(26, 20), cloud(206, 16, .9),
                     fill(rect(0, 60, 360, 60), '#4FB3D9'), fill(rect(0, 60, 360, 5), '#7CCBE6'),
                     fill('M176,62 Q206,42 236,62 Z', '#8CCB7A'), fill('M168,64 Q206,56 244,64 Z', PATH),
                     line('M20,72 q4,-3 8,0 t8,0 M262,72 q4,-3 8,0 t8,0 M330,68 q4,-3 8,0 t8,0 M226,76 q4,-3 8,0 t8,0', W, 1.8)]
                    + palm(204, 60, .5)
                    + [fill('M0,82 Q50,70 120,76 Q220,76 268,86 Q292,92 288,104 Q282,116 256,120 L0,120 Z', '#FBEBC8')]
                    + palm(52, 84, 1.15) + palm(136, 84, .95)
                    + [box(rect(82, 64, 20, 19), '#B9793F', '#7B4F2C'), line('M82,69.5 h20 M82,77.5 h20', '#5B6B95', 2.2),
                       line('M240,86 V48', '#7B4F2C', 3), fill('M241,48 L264,55 L241,63 Z', PINK), fill(small_star(248, 55.5, 4.5), YEL)]
                    + [fill('M0,89 Q150,85 262,90 Q283,94 280,101 Q274,111 256,111 Q130,113 0,111 Z', PATH),
                       line('M0,111 Q130,113 256,111 Q274,111 280,101', PATH2, 2),
                       line('M306,110 q4,-3 8,0 t8,0 M334,115 q4,-3 8,0 t8,0', W, 1.8)],
    'world_ocean': [fill(rect(0, 0, 360, 120), '#A9DEF2'), fill('M40,0 L70,0 L30,90 L-20,90 Z M130,0 L172,0 L156,90 L96,90 Z M250,0 L282,0 L290,90 L236,90 Z', '#BDE8F7'),
                    fill('M0,70 Q40,44 86,68 Q130,50 176,70 Q230,42 282,66 Q320,52 360,64 L360,120 L0,120 Z', '#7CC3DD'),
                    fill('M0,82 Q180,74 360,82 L360,120 L0,120 Z', '#E9D3A2'),
                    weed(24, 84, 44, '#2F9E6E'), weed(168, 82, 36, '#2F9E6E'), weed(268, 84, 46, '#3FA563'),
                    coral(70, 84, 1.15, '#F0708A'), coral(206, 83, 1.0, '#F28C28'), coral(120, 82, .8, '#9B6BD3')]
                   + fish(104, 34, 1.1, '#F28C28', '#D96F10') + fish(224, 26, .9, '#F0708A', '#CF4F6B') + fish(166, 20, .65, YEL, YEL2) + fish(48, 22, .7, '#7D67C0', '#5E4A9E')
                   + [dict(d=' '.join(circle(*b) for b in ((140, 44, 3), (146, 34, 2), (138, 26, 2.4), (258, 40, 3), (264, 30, 2), (20, 32, 2.6), (14, 22, 1.8), (330, 18, 3), (338, 10, 2))), fill='#E4F6FD', stroke=W, w=1)]
                   + way + [fill(small_star(92, 84, 5), '#F2703F'), fill(small_star(238, 84, 4.5), '#F2703F')],
    'world_building': [fill(rect(0, 0, 360, 120), '#DDEBFB'), fill(circle(172, 19, 10), YEL), cloud(204, 20, .9), cloud(262, 15, .7)]
                      + house(236, 38, 34, '#C9D8F2', '#6C86BD')
                      + [fill(rect(58, 30, 74, 50), '#E08A5E'),
                         line(' '.join(f'M58,{y} h74' for y in (38, 46, 54, 62, 70)) + ' ' + ' '.join(f'M{x + (4 if (y // 8) % 2 else 10)},{y} v8' for y in (30, 38, 46, 54, 62, 70) for x in range(58, 122, 13)), '#F3C2A2', 1.3),
                         fill(rect(68, 40, 14, 14) + ' ' + rect(108, 40, 14, 14) + ' ' + rect(88, 58, 14, 22), '#8FB7E8'),
                         line('M50,82 V24 M140,82 V24 M46,56 H58 M132,56 H144 M46,30 H144', '#8794B5', 2.6), line('M46,30 H144', '#B98A56', 4),
                         line('M50,56 L58,30 M140,56 L132,30', '#8794B5', 1.8)]
                      + [box(rect(12, 26, 14, 56), '#FFE08A', YEL2, 1.6), line(' '.join(f'M12.8,{76 - 5 * i} h{8 if i % 2 == 0 else 5}' for i in range(10)), INK, 1.5)]
                      + [fill('M150,82 Q166,54 184,82 Z', '#D9B36C'),
                         fill(rect(0, 78, 360, 42), '#D8CBB4')]
                      + [box('M204,64 L208,50 h13 v14 Z', '#D8ECFF', '#B97A00', 2), box(rect(196, 62, 30, 11), YEL, '#B97A00', 1.8),
                         line('M197,64 L184,46 L175,62', '#B97A00', 4), box('M170,61 h11 l-2,9 h-8 Z', '#8794B5', INK, 1.4),
                         box('M198,74 h25 a4.5,4.5 0 0,1 0,9 h-25 a4.5,4.5 0 0,1 0,-9 Z', '#5B6B95', INK, 1.6), fill(' '.join(circle(x, 78.5, 1.8) for x in (200, 210.5, 221)), W)]
                      + cone(40, 85) + cone(240, 86) + way,
    'world_space': [fill(rect(0, 0, 360, 120), '#2B2F74'), fill('M0,40 Q90,10 190,34 Q280,54 360,20 L360,64 Q270,92 180,66 Q90,42 0,78 Z', '#383E8E'),
                    fill(' '.join(circle(x, y, r) for x, y, r in ((14, 14, 1.2), (52, 30, 1), (70, 10, 1.4), (118, 46, 1.1), (150, 12, 1), (172, 40, 1.4), (196, 20, 1),
                                                                  (252, 48, 1.2), (276, 10, 1.2), (300, 30, 1), (346, 14, 1.3), (30, 52, 1.1), (226, 58, 1), (132, 26, .9), (350, 44, 1))), W)]
                   + [fill(' '.join(small_star(*a) for a in ((36, 22, 4.5), (162, 26, 3.6), (286, 22, 4.2))), YEL)]
                   + [fill(circle(96, 30, 14), '#F28C28'), line('M85,24 Q96,28 108,24 M83,33 Q96,37 109,33', '#F9B262', 2.6), line('M82.5,33 C68,43 76,46 96,38 C116,30 124,18 108.5,24', '#FFE08A', 3),
                      fill(circle(232, 26, 13), '#4FB3D9'), fill('M224,17 q6,-4 9,1 q-1,6 -6,6 q-5,0 -3,-7 Z M234,26 q7,-3 9,2 q-2,8 -7,7 q-5,-3 -2,-9 Z M222,30 q5,0 6,4 q-1,3 -3,2 q-3,-2 -3,-6 Z', '#5DBB6A')]
                   + [fill('M178,58 a10,10 0 0,1 20,0 Z', '#BDE8F7'), box('M166,62 Q188,48 210,62 Q188,73 166,62 Z', '#8F7BD9', '#5E4A9E', 1.6), fill(circle(178, 63, 1.8) + ' ' + circle(188, 65, 1.8) + ' ' + circle(198, 63, 1.8), YEL),
                      fill(circle(188, 54, 3.6), '#5DBB6A'), fill(circle(186.6, 53.4, .9) + ' ' + circle(189.4, 53.4, .9), INK)]
                   + [fill('M0,80 Q40,68 92,78 Q150,66 214,78 Q290,66 360,80 L360,120 L0,120 Z', '#A9AFCF'),
                      fill(ellipse(60, 80, 9, 2.6) + ' ' + ellipse(162, 79, 11, 2.8) + ' ' + ellipse(268, 79, 9, 2.6) + ' ' + ellipse(330, 116, 11, 2.2) + ' ' + ellipse(110, 117, 10, 2), '#8D94BA'),
                      line('M124,84 V54', '#E4E7F5', 2.4), fill('M125,54 H146 V67 H125 Z', PINK), fill(small_star(135.5, 60.8, 4.4), YEL)]
                   + [fill('M0,89 Q180,85 360,89 L360,111 Q180,113 0,111 Z', '#D9DCEB'), line('M0,111 Q180,113 360,111', '#8D94BA', 2)],
    'world_jungle': [fill(rect(0, 0, 360, 120), '#CDEFD6'), fill(circle(196, 26, 13), '#FFE9A3'),
                     fill('M0,44 Q30,26 62,42 Q96,22 132,42 Q166,30 200,46 Q236,26 270,42 Q310,24 360,44 V90 H0 Z', '#9FDCAE'),
                     fill('M0,62 Q26,48 56,60 Q92,46 126,62 Q170,50 214,64 Q256,50 296,62 Q330,52 360,62 V92 H0 Z', '#74C68A'),
                     fill(rect(150, 40, 22, 46), '#A9DEF2'), fill(rect(155, 40, 4, 46) + ' ' + rect(164, 40, 3, 46), W),
                     fill('M140,42 Q142,34 152,36 Q161,31 170,36 Q181,34 182,42 L178,50 H172 V41 H150 V50 H144 Z', '#8794B5'),
                     fill(rect(0, 84, 360, 36), '#5DBB6A'), fill(ellipse(161, 84, 27, 4.5), '#7CCBE6'), line('M146,84 h8 M164,85.5 h9', W, 1.6)]
                    + [fill('M27,88 Q32,50 26,0 H46 Q41,50 48,88 Z M250,88 Q254,50 249,0 H267 Q262,50 270,88 Z', '#9A6A41'), line('M34,14 Q36,44 34,74 M257,14 Q258,44 257,74', '#7B4F2C', 1.8)]
                    + liana(44, 6, 74, 15) + liana(112, 2, 66, 9) + liana(176, 2, 76, 14)
                    + [fill(' '.join(circle(x, y, r) for x, y, r in ((6, 4, 16), (28, 0, 18), (52, 2, 14), (238, 2, 13), (258, 0, 18), (280, 3, 13))), '#2F9E5A'),
                       fill(' '.join(circle(x, y, r) for x, y, r in ((14, 8, 4), (38, 8, 4), (250, 8, 4), (270, 7, 4))), '#48B36E')]
                    # Papagei auf der Liane
                    + [fill('M79,34 L73,48 L80,46 Z', BLUE), fill(ellipse(83, 28, 5.5, 8.5), '#D9483B'), fill(circle(85, 19, 5), '#D9483B'), fill('M80,25 Q74,31 79,37 Q84,32 80,25 Z', YEL),
                       fill('M89,17 q5,1 3,6 q-2,-2 -4,-2 Z', INK), fill(circle(86.5, 18, 1.7), W), fill(circle(87, 18, .9), INK)]
                    + [fern(14, 89, .85, '#2F8F4E'), fern(76, 90, .8, '#3FA563'), fern(118, 90, 1, '#2F8F4E'), fern(208, 90, 1, '#3FA563'), fern(238, 90, .7, '#2F8F4E'), fern(290, 90, .8, '#3FA563')]
                    + flower(62, 83, PINK) + flower(99, 85, W) + flower(190, 82, '#F28C28') + flower(224, 85, PINK)
                    + way,
    'world_garden': [fill(rect(0, 0, 360, 120), '#FFE8F1'), fill(circle(28, 20, 10), YEL)]
                    # Regenbogen
                    + [line(f'M{180 - r},84 A{r},{r} 0 0,1 {180 + r},84', c, 5) for r, c in ((74, '#F0808A'), (69, '#F9B55E'), (64, '#FFE08A'), (59, '#9FDCAE'), (54, '#8FC4F0'), (49, '#C3A6EC'))]
                    + [cloud(88, 22, .9), cloud(232, 18, 1), fill('M0,70 Q50,54 110,68 Q180,58 250,70 Q310,56 360,68 V92 H0 Z', '#CDE8A8'), fill(rect(0, 82, 360, 38), '#8FCF7A')]
                    # Gartenzaun
                    + [fill(rect(0, 70, 296, 3.2) + ' ' + rect(0, 79, 296, 3.2), '#E9D9C6'), box(' '.join(f'M{x},87 V67 L{x + 4},62.5 L{x + 8},67 V87 Z' for x in range(4, 296, 16)), W, '#E2CFB8', 1)]
                    + sunflower(38, 88, 44) + sunflower(60, 88, 34, .85) + sunflower(238, 88, 46)
                    + tulip(94, 88, 17, PINK) + tulip(107, 88, 22, '#9B6BE0') + tulip(120, 88, 16, '#F28C28') + tulip(188, 88, 20, '#D9483B') + tulip(202, 88, 15, PINK) + tulip(264, 88, 18, '#9B6BE0')
                    # Marienkäfer: beide Hälften gleich
                    + [fill(circle(156, 73, 4), INK), box(circle(156, 80, 8), '#D9483B', INK, 1.4), line('M156,72 V88', INK, 1.4),
                       fill(' '.join(circle(x, y, 1.6) for x, y in ((152.4, 77.5), (159.6, 77.5), (152.6, 83), (159.4, 83))), INK)]
                    # Biene
                    + [fill(ellipse(140, 34, 3.4, 5) + ' ' + ellipse(146, 34, 3.4, 5), W), fill(ellipse(143, 41, 8, 5.4), YEL), line('M140,36.5 V45.5 M144.5,36 V46', INK, 2), fill(circle(149, 40, 1.1), INK)]
                    + way,
    'world_fair': [fill(rect(0, 0, 360, 120), '#DCD6FA'), fill(circle(334, 16, 9), '#FFF3C4'),
                   fill('M0,66 Q46,50 96,64 Q160,52 220,66 Q290,50 360,64 V90 H0 Z', '#BDB2EC'), fill(rect(0, 82, 360, 38), '#8CCB7A')]
                  + [cloud(226, 30, .8)]
                  + show_tent(56, 87, 66, 56, '#D9483B', W) + show_tent(214, 87, 50, 44, BLUE, W)
                  # Popcornwagen
                  + [fill(rect(142, 62, 3, 24) + ' ' + rect(179, 62, 3, 24), '#A9764A'), fill(' '.join(circle(x, y, 4) for x, y in ((150, 66), (157, 63.5), (164, 65), (171, 63.5), (175, 67))), '#FFF3C4'),
                     box(rect(144, 67, 36, 15), '#F28C28', '#A9552E', 1.4), fill(' '.join(rect(x, 68, 5, 13) for x in (149, 159, 169)), '#FFF3C4'), box(circle(153, 85, 4), YEL, INK, 1.6), box(circle(171, 85, 4), YEL, INK, 1.6)]
                  + awning(138, 54, 48, 6, '#17915B', W, 5)
                  + balloon(26, 52, '#D9483B') + balloon(38, 60, YEL) + balloon(17, 63, BLUE) + balloon(200, 62, PINK)
                  + [line('M26,68 Q27,78 28,87 M38,76 Q34,82 28,87 M17,79 Q22,84 28,87', '#8794B5', 1.1)]
                  + light_chain(0, 6, 88, 9) + light_chain(88, 6, 92, 8) + light_chain(180, 6, 92, 9)
                  + way,
    'world_harbor': [fill(rect(0, 0, 360, 120), '#D6EDFB'), fill(circle(150, 20, 10), YEL), cloud(30, 20, .9), cloud(220, 16, .8), line('M96,24 q5,-5 9,0 q5,-5 9,0 M186,32 q4,-4 7,0 q4,-4 7,0', '#5B6B95', 1.6),
                     fill('M0,58 Q60,40 120,58 Z M210,58 Q280,44 360,56 V58 Z', '#9CCB9A'), fill(rect(0, 57, 360, 26), '#4FA3D9'), line('M14,66 q6,-4 12,0 q6,4 12,0 M150,64 q6,-4 12,0 q6,4 12,0 M250,68 q6,-4 12,0 q6,4 12,0 M60,78 q6,-4 12,0 q6,4 12,0', '#A9D8F5', 1.8)]
                    + sailboat(112, 66, 1.05, '#D6336C') + sailboat(206, 68, .85, '#F28C28')
                    # Steg, Poller und Rettungsring
                    + [fill(rect(0, 80, 360, 40), '#C9A877'), line('M0,81 H360', '#8A5A33', 3), line(' '.join(f'M{x},82 V90' for x in range(12, 360, 24)), '#A9824F', 1.6)]
                    + [p for x in (62, 158, 250) for p in (fill(rect(x - 4, 70, 8, 13), '#5E3A1C'), fill(ellipse(x, 70, 5.5, 2.4), '#8A5A33'))] + [line(circle(262, 74, 6), '#E2574C', 3.6), line('M257.8,69.8 l1.600,1.600 M266.200,69.8 l-1.600,1.600 M257.8,78.2 l1.600,-1.600 M266.200,78.2 l-1.600,-1.600', W, 2.4)]
                    + way,
    'world_airport': [fill(rect(0, 0, 360, 120), '#CFE6FA'), cloud(26, 18, 1), cloud(196, 14, .8), fill('M0,76 V60 Q90,46 180,60 Q270,48 360,58 V76 Z', '#A9D3A0'), fill(rect(0, 74, 360, 46), '#9FA9BD'), line('M0,80 H360', W, 1.8),
                      # Flugzeug in der Luft
                      fill('M262,26 l24,-5 q6,0 4,3 l-24,8 z M270,25 l-5,-9 h4 l10,7 z M274,28 l2,9 h4 l3,-11 z', W), line('M222,36 L256,29', W, 1.8)]
                     # Halle mit Fenstern und Turm
                     + [box('M18,80 V52 Q64,34 110,52 V80 Z', '#EEF3FB', '#6C86BD', 1.8), fill(' '.join(rect(x, 57, 12, 11) for x in (25, 41, 57, 73, 89)), '#7FB2E5'), fill(rect(57, 71, 14, 9), '#3F5790'),
                        fill('M138,80 L141,44 H153 L156,80 Z', '#DCE4F2'), box('M132,32 H162 L157,45 H137 Z', '#7FB2E5', '#3F5790', 1.8), fill(rect(134, 27, 26, 5), '#D6336C'), line('M147,27 V18', '#3F5790', 1.8), fill(circle(147, 17, 2.2), '#D6336C')]
                     # Windsack und Koffer
                     + [line('M186,82 V46', '#54678C', 2.2), fill('M186,46 L208,49 V55 L186,58 Z', '#F28C28'), fill('M193,47 L200,48 V56 L193,57 Z', W)]
                     + [box(rect(222, 70, 18, 14), '#D6336C', '#8C1656', 1.6), line('M227,70 v-4 h8 v4', '#8C1656', 1.8), box(rect(243, 74, 14, 10), '#2C6FD1', '#1C3AA6', 1.6), line('M247,74 v-3 h6 v3', '#1C3AA6', 1.6)]
                     + way,
    'world_robots': [fill(rect(0, 0, 360, 120), '#E4E9F6'), line('M0,40 H360 M60,0 V40 M150,0 V40 M240,0 V40 M330,0 V40', '#CDD6EC', 2), fill(rect(0, 80, 360, 40), '#B9C3DC')]
                    + [line('M0,14 H116 V34 H200 V10 H360', '#8794B5', 6), line('M0,13 H116', '#C9D3EA', 1.6), line('M52,9 V19 M158,29 V39 M276,5 V15', '#54678C', 3)]
                    + gear(34, 56, 13, '#F28C28', '#E4E9F6') + gear(58, 72, 8, '#6C86BD', '#E4E9F6')
                    # Bildschirm mit Kurve, Förderband mit Teilen, Greifarm
                    + [box(rect(84, 48, 42, 28), '#27315E', '#54678C', 2.4), line('M89,67 L97,58 L104,65 L112,53 L121,61', '#5FD6A2', 2.4), line('M105,76 V84', '#54678C', 3)]
                    + [box(rect(146, 72, 112, 8), '#54678C', '#3A4568', 1.6), fill(' '.join(circle(x, 76, 2.4) for x in range(152, 256, 12)), '#C9D3EA'), line('M156,80 V87 M248,80 V87', '#3A4568', 3),
                       box(rect(154, 58, 16, 14), '#5DBB6A', '#2B8A3E', 1.6), fill(circle(159, 64, 1.7) + ' ' + circle(165, 64, 1.7), W), box(rect(186, 60, 14, 12), YEL, '#B97A00', 1.6), box(rect(232, 58, 15, 14), '#D6336C', '#8C1656', 1.6), fill(circle(237, 64, 1.6) + ' ' + circle(242.5, 64, 1.6), W),
                       line('M216,10 V34 L204,46', '#F28C28', 4.4), line('M199,53 L201,46 H207 L209,53', '#54678C', 2.6), fill(circle(216, 34, 3.6), '#54678C')]
                    + way,
    'world_stage': [fill(rect(0, 0, 360, 120), '#38205E'), fill('M96,0 L40,84 H128 L108,0 Z', '#5B3A8C'), fill('M190,0 L150,84 H236 L202,0 Z', '#5B3A8C'), fill('M268,0 L240,84 H324 L280,0 Z', '#5B3A8C'), fill(rect(0, 80, 360, 40), '#8A5A33'), line('M0,81 H360', '#C98F5B', 2.4)]
                   + [box(rect(x - 9, 0, 18, 7), c, '#1F1140', 1.4) for x, c in ((102, '#F2B632'), (196, '#D6336C'), (274, '#5FD6A2'))]
                   + [fill('M0,0 H26 Q30,42 10,82 H0 Z', '#C2255C'), line('M9,0 Q12,40 4,80 M18,0 Q21,42 9,78', '#8C1656', 1.8)]
                   # Lautsprecher, Schlagzeug, Mikrofon, Noten
                   + [p for x in (42, 236) for p in (box(rect(x, 38, 28, 46), '#27315E', '#141A38', 1.8), fill(circle(x + 14, 51, 6), '#8794B5'), fill(circle(x + 14, 51, 2.4), '#141A38'), fill(circle(x + 14, 70, 9.5), '#8794B5'), fill(circle(x + 14, 70, 4), '#141A38'))]
                   + [line('M106,84 L112,56 M160,84 L154,56', '#C9D3EA', 2), fill(ellipse(111, 55, 11, 2.2) + ' ' + ellipse(156, 55, 11, 2.2), YEL), box(rect(116, 58, 15, 11), '#E2574C', '#8C1656', 1.6), box(rect(136, 58, 15, 11), '#E2574C', '#8C1656', 1.6), box(circle(133, 74, 12), W, '#E2574C', 3)]
                   + [line('M198,86 V52 L206,46', '#C9D3EA', 2.2), fill(circle(208, 44.5, 4), '#8794B5'), line('M191,86 H205', '#C9D3EA', 2.6)]
                   + [line('M82,34 V20 L92,17 V31', W, 2), fill(ellipse(79.5, 34, 3.2, 2.4) + ' ' + ellipse(89.5, 31, 3.2, 2.4), W), line('M222,30 V17 q6,2 5,7', YEL, 2), fill(ellipse(219.5, 30, 3.2, 2.4), YEL)]
                   + way,
    'world_camp': [fill(rect(0, 0, 360, 120), '#FFE0C2'), fill(circle(206, 40, 13), '#FF9F5A'), cloud(40, 18, .8), fill('M0,70 L44,26 L84,62 L124,22 L176,70 Z', '#A8A4CF'), fill('M124,22 L113,33 L122,36 L128,32 L136,35 Z M44,26 L35,35 L43,38 L52,34 Z', W), fill('M150,70 L250,40 L360,66 V72 H150 Z', '#BDB8DB'),
                   fill(rect(0, 66, 360, 54), '#8FCB86'), fill('M128,72 Q196,60 268,72 Q240,82 196,81 Q148,82 128,72 Z', '#7CC4E8'), line('M168,72 h16 M202,76 h18', '#D6EDFB', 1.8)]
                  + fir(20, 86, 1.05) + fir(48, 82, .85) + fir(284, 82, .9) + fir(262, 78, .6)
                  # Lagerfeuer, Baumstamm, Laterne
                  + [line('M86,86 L108,79 M108,86 L86,79', '#7B4F2C', 4.4), fill('M97,54 q13,13 9,22 q-2,6 -9,6 q-8,0 -9,-6 q-2,-6 4,-11 q1,5 4,5 q3,-6 1,-16 Z', '#F2701D'), fill('M97,67 q6,6 4,10 q-1,4 -4,4 q-4,0 -4,-4 q0,-4 4,-10 Z', YEL),
                     box(rect(122, 78, 30, 8), '#A9764A', '#7B4F2C', 1.6), box(ellipse(152, 82, 3, 4), '#E9C79A', '#7B4F2C', 1.4),
                     line('M232,60 q0,-7 6,-7 q6,0 6,7', '#54678C', 2), box(rect(231, 62, 14, 18), '#FFF0A8', '#54678C', 1.8), fill('M229,58 H247 V63 H229 Z M229,79 H247 V84 H229 Z', '#54678C')]
                  + way,
    'world_cinema': [fill(rect(0, 0, 360, 120), '#4A1F3D'), box(rect(64, 8, 186, 54), '#F4F8FF', '#1F0C1A', 3), fill(rect(66, 44, 182, 16), '#8CCB74'), fill(circle(222, 22, 8), YEL), fill('M66,46 Q110,24 152,46 Z M140,46 Q190,30 248,46 Z', '#6CB07A'), cloud(92, 22, .7),
                     # Film auf der Leinwand: Rakete
                     fill('M157,18 q8,8 6,22 h-12 q-2,-14 6,-22 Z', '#D6336C'), fill(circle(157, 29, 2.6), W), fill('M153,40 h8 l-4,10 Z', '#F28C28'),
                     fill('M0,0 H46 Q56,34 40,72 H0 Z', '#C2255C'), fill('M268,0 H360 V72 H274 Q260,34 268,0 Z', '#C2255C'), line('M12,0 V72 M24,0 Q28,36 22,72 M36,0 Q43,36 32,72 M282,0 Q276,36 284,72 M298,0 V72 M316,0 V72 M334,0 V72 M350,0 V72', '#8C1656', 2)]
                    + [p for x in range(8, 292, 32) for p in (box(f'M{x},86 V69 a6,6 0 0,1 6,-6 h14 a6,6 0 0,1 6,6 V86 Z', '#E2574C', '#8C1F1F', 1.6), line(f'M{x + 5},74 H{x + 21}', '#FFB3A8', 1.6))]
                    + [fill(rect(0, 84, 360, 36), '#6B3357')] + way,
    'world_arctic': [fill(rect(0, 0, 360, 120), '#CDE9F7'), line('M0,26 Q70,4 140,22 Q210,40 280,16 Q320,6 360,18', '#9FE3C4', 9), line('M0,38 Q80,18 150,34 Q220,50 360,26', '#C6B8F0', 6), fill(rect(0, 60, 360, 24), '#5FB0DE')]
                    + iceberg(16, 66, 62, 36) + iceberg(196, 64, 70, 30) + iceberg(118, 62, 40, 18)
                    + [line('M84,72 q6,-4 12,0 q6,4 12,0 M166,74 q6,-4 12,0 q6,4 12,0 M268,72 q6,-4 12,0 q6,4 12,0', '#C9E8F8', 1.8), fill('M0,80 Q90,75 180,80 Q270,76 360,80 V120 H0 Z', '#F4FBFF')]
                    # Schwanzflosse und Robben
                    + [fill('M172,72 Q173,60 171,56 Q162,57 158,50 Q168,48 174,54 Q180,48 190,50 Q186,57 177,56 Q176,62 178,72 Z', '#3F5790')]
                    + seal(112, 86, 1) + seal(232, 86, .85)
                    + way,
    'world_egypt': [fill(rect(0, 0, 360, 120), '#FFE7B8'), fill(circle(196, 24, 13), '#FFB534'), fill('M0,78 L36,44 L70,78 Z', '#E8B867'), fill('M36,44 L70,78 H44 Z', '#CF9A49'), fill('M210,78 L240,50 L270,78 Z', '#E8B867'), fill('M240,50 L270,78 H247 Z', '#CF9A49'),
                    fill('M0,74 Q90,64 180,75 Q270,66 360,74 V120 H0 Z', '#EFCB87')]
                   + palm(94, 86, .9) + palm(276, 86, .8)
                   # Kamel
                   + [line('M138,68 V86 M144,68 V86 M160,68 V86 M166,68 V86', '#A9713A', 3.2), fill('M132,64 Q134,54 142,56 Q146,44 152,55 Q158,46 164,56 Q170,58 170,68 Q152,74 134,70 Z', '#C98F4E'), line('M168,63 Q178,62 177,48', '#C98F4E', 5.4), fill('M173,42 h9 q6,1 5,5 q-6,4 -13,2 Z', '#C98F4E'), fill(circle(179, 45, 1), INK),
                      fill('M144,55 h16 l2,9 h-20 Z', '#D6336C'), line('M144,60 H161', YEL, 1.8)]
                   # Obelisk mit Zeichen
                   + [box('M206,86 L208.500,42 L213,34 L217.500,42 L220,86 Z', '#F3DCA8', '#A97F3C', 1.6), line('M211,50 h4 M211,57 l2,-3 l2,3 M211,64 h4 M213,68 v5 M211,79 q2,-4 4,0', '#A97F3C', 1.5)]
                   + way,
    'world_city': [fill(rect(0, 0, 360, 120), '#D3E9FA'), fill(circle(196, 16, 10), YEL), cloud(26, 15, .8), cloud(232, 14, .8),
                   fill('M0,78 V44 H22 V34 H44 V50 H112 V30 H134 V46 H196 V36 H222 V26 H240 V44 H300 V32 H326 V46 H360 V78 Z', '#B4C8E4'), fill(rect(0, 78, 360, 42), '#C3CAD9')]
                  # drei Geschäfte mit Fenstern und Markisen: Obst, Handys, Kleidung
                  + [box(rect(10, 26, 72, 54), '#F6D9A8', '#B98545'), box(rect(94, 20, 74, 60), '#F3B7A6', '#B05B45'), box(rect(180, 28, 72, 52), '#BFE3CF', '#4C8F6C')]
                  + [box(rect(x, y, 11, 10), '#EAF6FF', '#6C87AE', 1.2) for x, y in ((18, 31), (40, 31), (62, 31), (102, 26), (125, 26), (148, 26), (188, 33), (210, 33), (232, 33))]
                  + [box(rect(16, 55, 38, 18), '#EAF6FF', '#6C87AE', 1.4), box(rect(60, 55, 16, 25), '#8A5A33', '#5E3A1E', 1.4), box(rect(100, 53, 40, 20), '#EAF6FF', '#6C87AE', 1.4), box(rect(146, 53, 16, 27), '#5E4B8B', '#3F315F', 1.4), box(rect(186, 55, 38, 18), '#EAF6FF', '#6C87AE', 1.4), box(rect(230, 55, 16, 25), '#2F6F8F', '#1C4A61', 1.4)]
                  + [fill(circle(23, 69, 3.4) + ' ' + circle(30, 69, 3.4), '#E03A4E'), fill(circle(38, 69, 3.4) + ' ' + circle(45, 69, 3.4), '#F28C28')]
                  + [box(rect(x, 57, 7, 13), '#2B3553', '#1B2559', 1) for x in (105, 116, 127)] + [fill(rect(x + 1.5, 59, 4, 8), c) for x, c in ((105, '#5FD6A2'), (116, '#4FC3E8'), (127, '#F2B632'))]
                  + [fill('M192,59 l4,-2 h4 l4,2 l-2,4 l-1.5,-.8 V71 h-5 v-8.8 l-1.5,.8 Z', '#D6336C'), fill('M208,58 h9 l1.500,13 h-4 l-2,-8 l-2,8 h-4 Z', '#2C6FD1')]
                  + awning(12, 45, 68, 6, '#E0455A', W) + awning(96, 42, 70, 6, '#5E4B8B', W) + awning(182, 45, 68, 6, '#2FA08F', W)
                  + [line('M262,82 V40 Q262,34 268,34 H272', '#54678C', 2.6), fill(ellipse(274, 36, 5, 3), YEL)] + way,
    'world_chocolate': [fill(rect(0, 0, 360, 120), '#FBE9D7'), fill(rect(0, 78, 360, 42), '#D9B08C'), line('M0,78 H360', '#A9744A', 2.4), line(' '.join(f'M{x},0 V78' for x in range(30, 360, 60)), '#F2D6BB', 2)]
                       # Rohre, Kessel mit Schokolade und ein Fließband mit Pralinen
                       + [line('M0,14 H64 V28 M150,28 V14 H232 V34', '#8794B5', 6), line('M0,14 H64 V28 M150,28 V14 H232 V34', '#C9D3E8', 3)]
                       + [q for x in (64, 150) for q in (box(f'M{x - 30},34 H{x + 30} V56 Q{x + 30},76 {x + 12},76 H{x - 12} Q{x - 30},76 {x - 30},56 Z', '#C9D3E8', '#6C7A99', 2), box(ellipse(x, 34, 30, 7), '#7B4527', '#4E2A15', 2), line(f'M{x - 15},34 q7,-3 14,0 q7,3 14,0', '#A8673F', 2), box(circle(x, 56, 7), W, '#6C7A99', 1.6), line(f'M{x},56 l3.500,-3.500', '#D92D3A', 1.8))]
                       + [box('M222,34 H242 L238,46 H226 Z', '#C9D3E8', '#6C7A99', 1.8), line('M232,47 V56', '#7B4527', 4), box(rect(196, 66, 84, 8), '#54678C', '#2F3D60', 1.6), fill(' '.join(circle(x, 74, 3.2) for x in range(204, 280, 12)), '#2F3D60')]
                       + [box(f'M{x - 7},66 V61 Q{x},53 {x + 7},61 V66 Z', c, '#4E2A15', 1.4) for x, c in ((208, '#7B4527'), (232, '#A8673F'), (256, '#F3E0C8'))] + way,
    'world_festival': [fill(rect(0, 0, 360, 120), '#4B3F85'), fill(rect(0, 34, 360, 86), '#7A5AA6'), fill('M0,62 Q90,46 180,60 T360,56 V120 H0 Z', '#4F8F6A'), fill('M0,78 Q120,68 240,78 T360,76 V120 H0 Z', '#3F7F5A')]
                      + [fill(circle(x, y, 1.2), '#FFF3C4') for x, y in ((18, 26), (66, 34), (150, 30), (206, 36), (262, 28), (318, 30), (344, 40))]
                      # Bühne mit Scheinwerfern und Boxen, Imbisswagen, Zelt
                      + [fill('M92,30 L74,76 H102 Z M108,30 L98,76 H126 Z M124,30 L122,76 H148 Z', '#8F78C4'), box(rect(66, 72, 92, 13), '#5E3A1E', '#3B2412', 1.6), line('M70,72 V28 H154 V72', '#C9CFDE', 3), fill(' '.join(rect(x, 27, 8, 6) for x in (88, 104, 120, 136)), YEL)]
                      + [box(rect(x, 50, 13, 22), '#2B3350', '#141A33', 1.4) for x in (74, 137)] + [box(circle(x, y, r), '#8794B5', '#141A33', 1) for x in (80.500, 143.500) for y, r in ((56, 2.4), (65, 4))]
                      + [line('M112,72 V56 M107,72 H117', '#C9CFDE', 1.8), fill(circle(112, 54.500, 2.6), '#1B2559')]
                      + show_tent(12, 87, 44, 40, '#E07B39', W)
                      + [box(rect(186, 54, 54, 28), '#E4572E', '#8E2F14', 1.8), box(rect(192, 60, 30, 12), '#FFF3C4', '#8E2F14', 1.4), box('M240,62 H250 L256,72 V82 H240 Z', '#F2B632', '#9A6A08', 1.6)] + awning(189, 56, 36, 6, '#FFFFFF', '#F2B632', 4) + [box(circle(x, 83, 5), '#2B3350', '#141A33', 1.4) for x in (198, 244)]
                      + light_chain(0, 6, 120, 8) + light_chain(120, 6, 120, 8) + light_chain(240, 6, 120, 8) + way,
    'world_biketour': [fill(rect(0, 0, 360, 120), '#D6EEFB'), fill(circle(30, 20, 11), YEL), cloud(96, 16, .9), cloud(232, 18, .8), fill('M0,62 Q70,42 150,60 Q240,40 360,58 V120 H0 Z', '#B5DFA0'), fill('M0,76 Q120,66 220,76 T360,74 V120 H0 Z', '#8CCB7C')]
                      # Windmühle, Blumen, Bäume und eine Tafel für den Radweg
                      + [box('M74,82 L80,40 H96 L102,82 Z', '#F4E3C8', '#A97C46', 1.8), box('M78,40 Q88,28 98,40 Z', '#B4502F', '#75301A', 1.6), box(rect(83.500, 68, 9, 14), '#8A5A33', '#5E3A1E', 1.2), box(circle(88, 54, 3), '#EAF6FF', '#A97C46', 1.2)]
                      + [line('M88,38 L68,18 M88,38 L108,58 M88,38 L108,18 M88,38 L68,58', '#8A5A33', 2), box('M86,36 L70,20 L65,25 L81,41 Z M90,36 L106,20 L111,25 L95,41 Z M86,40 L70,56 L65,51 L81,35 Z M90,40 L106,56 L111,51 L95,35 Z', W, '#A97C46', 1.2), fill(circle(88, 38, 3), '#5E3A1E')]
                      + tree(140, 82, .75) + tree(164, 80, .9, '#7CCB72', '#5DBB6A') + sunflower(20, 84, 26, .8) + sunflower(40, 86, 22, .7) + tulip(196, 84, 14, '#E03A4E') + tulip(208, 86, 12, '#F2B632') + tulip(220, 84, 14, '#D6336C')
                      + [line('M250,84 V40', '#54678C', 3), box(circle(250, 36, 13), '#2C6FD1', W, 2), line(circle(244.500, 39, 3.6) + ' ' + circle(255.500, 39, 3.6) + ' M244.5,39 L248,32 H253 L255.5,39', W, 1.5)] + way,
    'world_mountains': [fill(rect(0, 0, 360, 120), '#CFE9FA'), fill(circle(322, 18, 10), YEL), cloud(30, 16, .8), cloud(196, 14, .7), fill(rect(0, 74, 360, 46), '#A9D69A')]
                       # Berge mit Schnee, Wanderkarte, Hütte, Seilbahn und Wegweiser
                       + [p for x, w, h, c, d in ((-20, 130, 52, '#A9B8D0', '#93A4C0'), (178, 150, 50, '#A9B8D0', '#93A4C0'), (66, 160, 68, '#8D9DBB', '#7688A9')) for p in (fill(f'M{x},78 L{x + w / 2},{78 - h} L{x + w},78 Z', c), fill(f'M{x + w / 2},{78 - h} L{x + w},78 H{x + w * .58} Z', d), fill(f'M{x + w / 2},{78 - h} L{x + w * .62},{78 - h * .76} L{x + w * .55},{78 - h * .68} L{x + w * .5},{78 - h * .78} L{x + w * .44},{78 - h * .68} L{x + w * .38},{78 - h * .76} Z', W))]
                       + [fill('M0,76 Q90,60 180,74 Q270,62 360,74 V90 H0 Z', '#8CC983'), line('M30,60 L148,14', '#54678C', 1.6), line('M88,37.400 V44', '#54678C', 1.6), box(rect(80, 44, 17, 12), '#D92D3A', '#8C1F30', 1.6), fill(rect(83, 46.500, 11, 4.500), '#EAF6FF')]
                       + fir(24, 86, .7) + fir(42, 88, .55) + fir(176, 86, .6)
                       + [box(rect(196, 60, 44, 22), '#B9804C', '#6F4522', 1.8), box('M190,62 L218,44 L246,62 Z', '#8C3B2A', '#5C2317', 1.8), box(rect(203, 68, 9, 14), '#6F4522', '#4A2D15', 1.2), box(rect(220, 66, 12, 9), '#EAF6FF', '#6F4522', 1.4)]
                       + [line('M134,86 V56', '#6F4522', 3.4), box('M124,56 H146 L151,60.500 L146,65 H124 Z', YEL, '#B97A00', 1.5), box('M144,67 H124 L119,71.500 L124,76 H144 Z', W, '#8794B5', 1.5)] + way,
    'world_icecream': [fill(rect(0, 0, 360, 120), '#FDEBF1'), fill(rect(0, 78, 360, 42), '#CFE8E2'), fill(' '.join(rect(x, 0, 15, 78) for x in range(0, 360, 30)), '#FBDDE7'), line('M0,78 H360', '#7FB8AC', 2.4)]
                      # Tafel, Theke mit Eissorten, Lampen und ein großes Eis als Schild
                      + [box(rect(14, 22, 50, 40), '#2F4858', '#8A5A33', 3), line('M22,32 H42 M22,41 H46 M22,50 H38', W, 2), fill(circle(54, 32, 2.6), '#E85D8E'), fill(circle(54, 41, 2.6), '#F2B632'), fill(circle(54, 50, 2.6), '#5FD6A2')]
                      + [q for x in (104, 152, 200) for q in (line(f'M{x},0 V14', '#54678C', 1.8), box(f'M{x - 9},22 Q{x},6 {x + 9},22 Z', '#F2B632', '#B97A00', 1.4))]
                      + [box(circle(x, 53, 8), c, e, 1.4) for x, c, e in ((94, '#F7A1BE', '#C25A80'), (114, '#8A5637', '#5E3A1E'), (134, '#FFF3D0', '#CDAE62'), (154, '#A6DFC0', '#5A9E7B'), (174, '#F6C453', '#B98A1E'), (194, '#C9A5E3', '#8A63A8'), (214, '#E4525F', '#9E2835'))]
                      + [box(rect(82, 53, 144, 7), '#EAF6FF', '#6C87AE', 1.4), box(rect(80, 60, 148, 20), '#A81E6C', '#6F1047', 1.8), line('M104,62 V79 M129,62 V79 M154,62 V79 M179,62 V79 M204,62 V79', '#C95A98', 1.6)]
                      + [box('M260,44 L272,80 L284,44 Z', '#E8B36A', '#A9743A', 1.8), line('M264,54 L277,66 M280,54 L267,66', '#A9743A', 1.2), box(circle(264, 38, 9), '#F7A1BE', '#C25A80', 1.6), box(circle(280, 38, 9), '#FFF3D0', '#CDAE62', 1.6), box(circle(272, 26, 9), '#8A5637', '#5E3A1E', 1.6), fill(circle(272, 15, 3.2), '#D92D3A')] + way,
    'world_pool': [fill(rect(0, 0, 360, 120), '#CDEBFB'), fill(circle(152, 18, 11), YEL), cloud(34, 18, .9), cloud(228, 16, .8), fill('M0,60 Q40,44 92,58 Q150,40 210,58 Q280,44 360,58 V66 H0 Z', '#8CCB8A'),
                  # Becken mit Bahnen
                  fill(rect(0, 62, 360, 58), '#EAD9B8'), fill('M66,64 H262 L280,83 H48 Z', '#35A7DB'), line('M66,64 H262 L280,83 H48 Z', W, 3), line('M96,71 q5,-3 10,0 q5,3 10,0 M186,69 q5,-3 10,0 q5,3 10,0 M136,79 q5,-3 10,0 q5,3 10,0 M226,79 q5,-3 10,0 q5,3 10,0', '#BFE6F8', 1.7),
                  line('M59,73.500 H271', '#F28C28', 1.8)]
                 # Sprungturm
                 + [line('M84,64 V24 M96,64 V24', '#54678C', 3), line(' '.join(f'M84,{y} H96' for y in range(32, 62, 7)), '#8794B5', 2), box(rect(80, 20, 40, 5), '#F2B632', '#B97A00', 1.4), box(rect(80, 42, 32, 4), '#5FD6A2', '#2FA08F', 1.4)]
                 # Schwimmreifen, Ball, Schirm mit Liege
                 + [line(ellipse(150, 73, 9, 4), '#D6336C', 4.6), line('M143,70.500 l2.400,1.800 M157,70.500 l-2.400,1.800 M150,77 v-3', W, 2), fill(circle(214, 72, 6), W), fill('M214,66 A6,6 0 0,1 220,72 L214,72 Z M214,78 A6,6 0 0,1 208,72 L214,72 Z', '#E03A4E')]
                 + [line('M24,84 V38', '#8A5A33', 2.4), fill('M2,46 Q24,22 46,46 Z', '#D6336C'), fill('M16,46 Q18,34 24,34 Q30,34 32,46 Z', W), line('M28,82 H50 L56,72 M32,82 V87 M48,82 V87', '#2C6FD1', 2.8)]
                 + [box(rect(270, 60, 12, 9), '#F28C28', '#A64B08', 1.4)] + way,
    'world_lab': [fill(rect(0, 0, 360, 120), '#E3F1F4'), line('M0,30 H360 M0,56 H360 M40,0 V82 M120,0 V82 M200,0 V82 M280,0 V82', '#D0E4E9', 1.6), fill(rect(0, 82, 360, 38), '#9FB8C4')]
                 # Tafel mit Kurve und Atom
                 + [box(rect(20, 10, 66, 34), '#2F6B57', '#8A5A33', 2.6), line('M28,36 V16 M28,36 H52 M28,34 Q42,34 50,18', '#DDF3E8', 1.7), line(ellipse(69, 27, 11, 4.4), '#FFD98A', 1.6), line('M63,17.500 Q73,22 75,36.500 Q65,32 63,17.500 Z', '#FFD98A', 1.6), fill(circle(69, 27, 2.2), '#F28C28')]
                 # Regal mit Gläsern
                 + [line('M112,38 H212', '#8A5A33', 4)] + [p for x, c in ((120, '#F28C28'), (138, '#5FD6A2'), (156, '#D6336C'), (174, '#7FB2E5'), (192, '#B08BE0')) for p in (box(rect(x, 20, 12, 16), W, '#6C86BD', 1.4), fill(rect(x + 1, 27, 10, 8), c), fill(rect(x + 1.5, 17, 9, 3.4), '#54678C'))]
                 # Tisch
                 + [fill(rect(74, 72, 200, 6), '#54678C'), line('M84,78 V90 M264,78 V90', '#54678C', 4)]
                 # Kolben, Reagenzgläser, Brenner mit Kugelkolben
                 + [box('M100,46 H110 V54 L121,71 H89 L100,54 Z', W, '#6C86BD', 1.8), fill('M96.500,61 H113.500 L119,70 H91 Z', '#5FD6A2'), fill(circle(102, 66, 1.6) + ' ' + circle(108, 63.5, 1.3) + ' ' + circle(106, 40, 2) + ' ' + circle(110, 34.5, 1.4), '#2FA08F')]
                 + [p for x, c in ((140, '#D6336C'), (150, '#F2B632'), (160, '#2C6FD1')) for p in (box(f'M{x},50 h6 v15 a3,3 0 0,1 -6,0 Z', W, '#6C86BD', 1.4), fill(f'M{x + .8},57 h4.400 v8 a2.200,2.200 0 0,1 -4.400,0 Z', c))] + [line('M135,60 H171 M137,60 V72 M169,60 V72', '#8A5A33', 2.4)]
                 + [line('M192,72 V44 M192,46 H206', '#54678C', 2.4), box('M210,34 h7 v7 a9.500,9.500 0 1,1 -7,0 Z', W, '#6C86BD', 1.6), fill('M205,50 H222 A9,9 0 0,1 205,50 Z', '#B08BE0'), fill('M213.500,60 q5,6 0,11 q-5,-5 0,-11 Z', '#F2701D')]
                 # Bücher
                 + [box(rect(238, 60, 28, 6), '#2C6FD1', '#1C3AA6', 1.4), box(rect(241, 66, 24, 6), '#F28C28', '#A64B08', 1.4), box(rect(244, 54, 20, 6), '#D6336C', '#8C1656', 1.4)]
                 + way,
    'world_race': [fill(rect(0, 0, 360, 120), '#D3EAFB'), cloud(112, 16, .9), cloud(262, 18, .7), fill('M0,70 Q80,40 170,62 Q260,44 360,62 V80 H0 Z', '#A5D49B'), fill(rect(0, 74, 360, 46), '#6D7690')]
                  # Tribüne mit Dach
                  + [fill('M14,74 V46 L92,34 V74 Z', '#EEF3FB'), fill('M8,42 L98,26 V33 L8,49 Z', '#D6336C'), line('M20,46 V74 M88,36 V74', '#8794B5', 2.2)]
                  + [fill(' '.join(circle(x + k * 6, 70 - row * 9, 2.5) for row in range(3) for x in range(28 + row % 2 * 3, 78, 18)), c) for k, c in enumerate(('#F28C28', '#2C6FD1', '#3F9A6B'))]
                  # Randstein
                  + [fill(rect(0, 76, 360, 7), W), fill(' '.join(rect(x, 76, 14, 7) for x in range(0, 360, 28)), '#E03A4E')]
                  # Startbogen mit Karomuster
                  + [line('M128,80 V28 M220,80 V28', '#54678C', 4), box(rect(122, 18, 104, 18), W, '#27315E', 2), fill(' '.join(rect(124 + 10 * i, 20 + 7 * (i % 2), 10, 7) for i in range(10)), '#27315E')]
                  # Ampel, Reifenstapel, Hütchen
                  + [line('M174,36 V42', '#27315E', 2.4), box(rect(160, 42, 28, 11), '#27315E', '#141A38', 1.4), fill(circle(166, 47.5, 3), '#E03A4E'), fill(circle(174, 47.5, 3), YEL), fill(circle(182, 47.5, 3), '#5FD6A2')]
                  + [box(ellipse(x, y, 9, 4.2), '#27315E', '#8794B5', 1.4) for x, n in ((246, 3), (266, 2)) for y in (82 - 6 * i for i in range(n))]
                  + cone(104, 86) + cone(144, 86) + way,
    'world_stadium': [fill(rect(0, 0, 360, 120), '#CFE8FB'), cloud(60, 14, .8), cloud(250, 12, .7),
                      # Tribüne mit Zuschauern
                      fill('M0,32 Q180,20 360,32 V76 H0 Z', '#6C86BD'), fill('M0,27 Q180,15 360,27 V34 Q180,22 0,34 Z', '#3F5790'), line('M0,48 Q180,38 360,48 M0,62 Q180,54 360,62', '#54699F', 2)]
                     + [fill(' '.join(circle(x + (5 if row % 2 else 0) + k * 4, y - 9 * (1 - ((x - 180) / 180) ** 2), 2.7) for row, y in enumerate((43, 57, 70)) for x in range(6 + k * 4, 356, 40)), c)
                        for k, c in enumerate(('#FFD98A', '#D6336C', '#FFFFFF', '#F28C28', '#8FD3B0'))]
                     # Bande und Rasen
                     + [fill(rect(0, 72, 360, 8), W), fill(' '.join(rect(x, 72, 24, 8) for x in range(0, 360, 48)), '#D6336C'), fill(rect(0, 80, 360, 40), '#5DBB6A'), fill(' '.join(rect(x, 80, 30, 40) for x in range(0, 360, 60)), '#6CC878')]
                     # Flutlicht
                     + [p for x in (26, 262) for p in (line(f'M{x},80 V14', '#5B6B95', 3), box(rect(x - 11, 5, 22, 12), '#3F4F7A', INK, 1.4), fill(' '.join(circle(x + dx, y, 1.9) for dx in (-6.5, 0, 6.5) for y in (8.5, 13.5)), '#FFF3B8'))]
                     # Tor und Ball
                     + [line(' '.join(f'M{x},52 V84' for x in range(104, 160, 8)) + ' ' + ' '.join(f'M98,{y} H164' for y in (58, 65, 72, 79)), '#E8F0FB', 1), line('M98,86 V50 H164 V86', W, 3.6),
                        box(circle(190, 82, 5.5), W, INK, 1.4), fill(circle(190, 82, 1.9), INK)]
                     + way,
    'world_detective': [fill(rect(0, 0, 360, 120), '#3B3F7F'), fill(circle(196, 20, 11), '#FFF0C7'), fill(circle(201, 17, 9.5), '#3B3F7F'),
                        fill(' '.join(circle(x, y, 1.2) for x, y in ((14, 12), (52, 8), (92, 18), (130, 9), (166, 14), (232, 10), (262, 24), (300, 9), (342, 16))), '#FFF0C7'),
                        fill('M0,88 V40 H34 V28 H66 V50 H92 V36 H124 V56 H150 V42 H182 V52 H206 V34 H238 V48 H262 V30 H296 V44 H328 V34 H360 V88 Z', '#565BA6'),
                        fill(' '.join(rect(x, y, 5, 7) for x, y in ((8, 48), (20, 48), (8, 62), (42, 36), (54, 36), (42, 50), (54, 64), (100, 44), (112, 44), (100, 58), (158, 50), (170, 50), (170, 64), (214, 42), (226, 56), (270, 38), (282, 38), (270, 52), (304, 52), (314, 66))), YEL),
                        fill(rect(0, 80, 360, 40), '#7C80B8')]
                       # Detektivbüro mit Tür und Lupe als Schild
                       + [box(rect(62, 38, 58, 48), '#B4553F', '#7B3527', 1.8), fill(rect(58, 34, 66, 6), '#7B3527'), box(rect(98, 58, 15, 28), '#5E3A1C', '#3E2410', 1.4), fill(circle(110, 72, 1.3), YEL),
                          box(rect(69, 58, 20, 15), '#FFE9A8', '#7B3527', 1.6), line('M79,58 V73', '#7B3527', 1.4), box(circle(88, 47, 4.4), '#D8ECFF', W, 1.8), line('M91.4,50.4 L95,54', W, 2.4)]
                       # Laterne mit Lichtkegel und Fußspuren
                       + [fill('M148,42 L134,86 H168 L156,42 Z', '#8E90C9'), line('M152,86 V38', '#23265C', 3), fill('M145,42 L148,33 H156 L159,42 Z', YEL), line('M147,33 H157', '#23265C', 2.4)]
                       + [fill(' '.join(ellipse(x, y, 2.8, 1.6) + ' ' + ellipse(x + 4.6, y, 1.4, 1.3) for x, y in ((186, 82), (198, 86), (210, 82), (222, 86))), '#3B3F7F')]
                       # Kisten
                       + [box(rect(240, 66, 20, 20), '#C98F5B', '#7B4F2C', 1.6), line('M240,66 L260,86', '#7B4F2C', 1.6), box(rect(262, 72, 14, 14), '#DDA872', '#7B4F2C', 1.6), box(rect(243, 53, 13, 13), '#DDA872', '#7B4F2C', 1.6)]
                       + way,
    'world_skate': [fill(rect(0, 0, 360, 120), '#D9F0FA'), cloud(24, 18, .9), cloud(214, 15, .8), fill(circle(180, 18, 9), YEL),
                    # Häuser weit hinten
                    fill('M0,84 V44 H22 V34 H44 V50 H62 V28 H86 V46 H112 V38 H134 V54 H160 V32 H184 V48 H210 V36 H236 V52 H262 V30 H288 V46 H316 V38 H360 V84 Z', '#B9CBE6'),
                    fill(' '.join(rect(x, y, 4, 5) for x, y in ((27, 40), (35, 40), (68, 35), (76, 35), (68, 45), (118, 44), (126, 44), (166, 39), (174, 39), (216, 43), (226, 43), (268, 37), (277, 37), (268, 47))), '#E8F0FB'),
                    fill(rect(0, 76, 360, 44), '#C9CFDD')]
                   # Mauer mit Graffiti
                   + [box(rect(150, 52, 78, 30), '#EFE3D3', '#B9A78F', 1.6), line('M158,72 q6,-16 12,0 q6,14 12,-2', '#D6336C', 4), line('M192,73 L200,59 L208,73 Z', '#2C6FD1', 3.4), fill(circle(217, 66, 5), '#F2B632')]
                   # Halfpipe mit Geländer
                   + [box('M10,86 V46 H24 Q30,78 66,80 Q102,78 108,46 H122 V86 Z', '#8FA3C4', '#54678C', 1.8), line('M24,46 Q30,78 66,80 Q102,78 108,46', '#F28C28', 3), line('M12,46 V34 H22 V46 M110,46 V34 H120 V46', '#54678C', 2)]
                   # Rampe und Laterne
                   + [box('M240,86 L278,62 V86 Z', '#F2B632', '#B97A00', 1.8), line('M250,82 L272,68', '#FFE08A', 2.4), line('M138,84 V30 H146', '#54678C', 2.4), fill('M142,30 h10 l-2,5 h-6 Z', YEL)]
                   + way,
    'world_rome': [fill(rect(0, 0, 360, 120), '#FFE9C9'), fill(circle(322, 20, 11), '#FFC53D'), cloud(30, 20, .9), cloud(230, 16, .8),
                   fill('M0,64 Q70,46 150,62 Q240,46 360,62 V120 H0 Z', '#DDD79A'), fill(rect(0, 82, 360, 38), '#C5C777')]
                  # Aquädukt im Hintergrund
                  + [fill('M176,40 H288 V84 H280 V60 A8,8 0 0,0 264,60 V84 H256 V60 A8,8 0 0,0 240,60 V84 H232 V60 A8,8 0 0,0 216,60 V84 H208 V60 A8,8 0 0,0 192,60 V84 H176 Z', '#D9B382'), line('M174,40 H290 M176,46 H288', '#B98F5C', 2)]
                  # Tempel
                  + [box('M66,40 L111,18 L156,40 Z', '#FFF6E4', '#C9A877', 1.8), fill(circle(111, 32, 4), '#E3C08F'), box(rect(68, 40, 86, 6), '#FFF6E4', '#C9A877', 1.6),
                     box(' '.join(rect(x, 46, 8, 34) for x in (73, 90, 107, 124, 141)), '#FFF6E4', '#C9A877', 1.6), box(rect(66, 80, 90, 7), '#F2E2C4', '#C9A877', 1.6)]
                  + cypress(22, 87, 1.05) + cypress(46, 87, .85) + cypress(172, 87, .9) + cypress(274, 87, .95)
                  # Amphore
                  + [box('M206,68 H214 L213,72 Q221,78 212,88 H208 Q199,78 207,72 Z', '#D0693B', '#8F3F1C', 1.5), line('M203.5,79 H216.5', '#FFE0B8', 2)]
                  + way,
    'world_party': [fill(rect(0, 0, 360, 120), '#E4DBFB'), fill('M0,60 Q90,42 180,60 Q270,44 360,58 V120 H0 Z', '#BFE3A6'), fill(rect(0, 80, 360, 40), '#8CCB74')]
                   + tree(16, 86, .85) + tree(270, 86, .8, '#7CCB72', '#5DBB6A')
                   # Wimpelkette
                   + [line('M0,8 Q90,34 180,12 Q270,34 360,8', '#5B6B95', 1.6)]
                   + [fill(f'M{x - 6},{y} h12 l-6,12 Z', c) for x, y, c in ((24, 14, '#D6336C'), (50, 19.5, '#2C6FD1'), (78, 22, YEL), (106, 21, '#2B8A3E'), (134, 17.5, '#E07B00'), (160, 14, '#7C6BD6'),
                                                                            (204, 15, '#2C6FD1'), (230, 19.5, '#D6336C'), (258, 21.5, '#2B8A3E'), (286, 21, YEL), (314, 17.5, '#7C6BD6'), (340, 12.5, '#E07B00'))]
                   + balloon(56, 58, '#D6336C') + balloon(70, 50, '#2C6FD1') + balloon(82, 60, '#F2B632')
                   # Tisch mit Geschenken
                   + [line('M112,72 V88 M172,72 V88', '#8A5A33', 4), fill(rect(104, 66, 76, 9), W), fill(' '.join(f'M{x},75 h12.6 q-6.3,8 -12.6,0 Z' for x in (104, 116.7, 129.4, 142, 154.7, 167.4)), W),
                      fill(rect(112, 48, 20, 18), '#7C6BD6'), fill(rect(120, 48, 4, 18), YEL), line('M122,48 q-7,-8 -8,-1 M122,48 q7,-8 8,-1', '#E0A100', 2),
                      fill(rect(138, 54, 15, 12), '#D6336C'), fill(rect(144, 54, 3.4, 12), W), fill(rect(158, 50, 14, 16), '#2B8A3E'), fill(rect(158, 56, 14, 3.4), YEL)]
                   # Limo und Hocker
                   + [fill(rect(206, 72, 22, 4), '#A9764A'), line('M210,76 V88 M224,76 V88', '#8A5A33', 3), box('M211,58 H223 L221,72 H213 Z', '#FFD98A', '#E0A100', 1.4), line('M218,60 L221,50', '#D6336C', 2)]
                   + way,
    'world_playroom': [fill(rect(0, 0, 360, 120), '#FFF0DA'), fill(' '.join(rect(x, 0, 12, 82) for x in range(0, 360, 24)), '#FFE7C7'), fill(rect(0, 82, 360, 38), '#D9A066'), line('M0,82 H360', W, 4)]
                      # Fenster
                      + [box(rect(96, 10, 46, 38), SKY, '#A9764A', 3), fill(circle(130, 20, 5), YEL), fill('M97.5,46.5 V38 Q108,30 119,38 Q130,32 140.5,38 V46.5 Z', '#9ED58A'), line('M119,10 V48 M96,29 H142', '#A9764A', 2)]
                      # Regal mit Büchern
                      + [line('M196,38 H254', '#8A5A33', 4), fill(rect(200, 18, 6, 18), '#D6336C'), fill(rect(207, 22, 6, 14), '#2C6FD1'), fill(rect(214, 16, 7, 20), '#2B8A3E'), fill(rect(222, 21, 5, 15), '#E07B00'),
                         fill('M230,36 L236,20 L241,22 L236,36 Z', '#7C6BD6'), box(circle(247, 30, 5.5), '#8FD0EE', '#2C6FD1', 1.4)]
                      # Turm aus Bausteinen
                      + [fill(rect(40, 70, 16, 16), '#2C6FD1'), fill(rect(58, 70, 16, 16), '#E07B00'), fill(rect(46, 56, 22, 13), '#2B8A3E'), fill('M46,55 L57,38 L68,55 Z', '#D6336C'), fill(circle(83, 78.5, 7.5), YEL)]
                      # Ball und Kreisel
                      + [box(circle(160, 75, 11), W, '#C93A4B', 1.6), fill('M160,64 Q152,75 160,86 Q168,75 160,64 Z', '#C93A4B'), fill('M149,75 Q152,66 157,64.4 Q150,74 157,85.6 Q151,83 149,75 Z', '#2C6FD1')]
                      + [fill('M204,70 H232 L218,87 Z', '#7C6BD6'), fill(rect(207, 66, 22, 5), YEL), line('M218,66 V58', '#8A5A33', 3)]
                      # Bausteine rechts
                      + [fill(rect(256, 72, 14, 14), '#D6336C'), fill('M271,86 L279,70 L287,86 Z', '#2B8A3E')]
                      + way,
    'world_zoo': [fill(rect(0, 0, 360, 120), '#D5F0F7'), fill(circle(330, 18, 10), YEL), cloud(38, 18, .9), cloud(228, 16, .8),
                  fill('M0,62 Q80,42 170,60 Q260,44 360,58 V120 H0 Z', '#C4E5A3'), fill(rect(0, 80, 360, 40), '#93CC6E')]
                 + tree(18, 85, .8) + tree(172, 84, .7, '#7CCB72', '#5DBB6A') + tree(276, 85, .75)
                 # Teich mit Flamingos
                 + [fill(ellipse(226, 82, 34, 6), '#7CC7E8')] + flamingo(212, 83, .95) + flamingo(236, 84, .8)
                 # Giraffe
                 + [line('M99,62 V86 M106,62 V86 M119,62 V86 M126,62 V86', '#E8A93C', 4), fill('M95,66 V54 Q96,48 104,48 H118 L128,17 H136 L131,56 Q130,66 122,66 Z', '#F6C453'),
                    fill('M126,20 Q126,11 134,11 L146,15 Q149,19 145,21 L134,22 Z', '#F6C453'), line('M130,12 V6 M135,12 V6', '#A9764A', 1.8), fill(circle(130, 5.5, 1.7) + ' ' + circle(135, 5.5, 1.7), '#A9764A'),
                    fill(' '.join(circle(x, y, r) for x, y, r in ((101, 54, 2.6), (109, 57, 3), (117, 53, 2.6), (123, 60, 2.6), (125, 44, 2.4), (128, 34, 2.2), (131, 25, 2), (103, 62, 2.2))), '#B4702A'),
                    fill(circle(136, 16, 1.3), INK), line('M95,55 Q90,62 92,70', '#B4702A', 1.8)]
                 # Zaun
                 + [line('M34,72 H84 M34,80 H84', '#A9764A', 2.6), line('M38,67 V88 M54,67 V88 M70,67 V88 M84,67 V88', '#8A5A33', 3.2)]
                 + way,
    'world_knights': [fill(rect(0, 0, 360, 120), SKY), fill(circle(26, 18, 10), YEL), cloud(60, 20, .9), cloud(206, 15, .8),
                      fill('M0,64 Q70,40 150,64 Q230,44 300,62 Q340,54 360,60 V120 H0 Z', '#BFE3A6'), fill(rect(0, 80, 360, 40), '#8CCB74')]
                     + tree(20, 86, .75) + tree(186, 84, .7, '#7CCB72', '#5DBB6A') + tree(268, 86, .8)
                     + show_tent(44, 87, 46, 40, '#2C6FD1', W) + show_tent(206, 87, 46, 40, '#C93A4B', W)
                     # Zaun mit Schilden
                     + [line('M104,68 H172 M104,78 H172', '#A9764A', 3), line('M108,62 V87 M138,62 V87 M168,62 V87', '#8A5A33', 3.6)]
                     + [box(f'M{x - 7},64 Q{x},67 {x + 7},64 V73 Q{x + 6},81 {x},84 Q{x - 6},81 {x - 7},73 Z', c, INK, 1.4) for x, c in ((123, '#F2B632'), (153, '#7C6BD6'))]
                     + [line('M123,66 V82 M117.5,72 H128.5', '#C93A4B', 2.4), fill(small_star(153, 73, 5), YEL)]
                     + way,
    'world_winter': [fill(rect(0, 0, 360, 120), '#CFE3F8'), fill(circle(318, 20, 10), '#FFF3C4'), cloud(56, 18, .9), cloud(214, 16, .8),
                     fill('M88,84 L136,26 L168,62 L190,40 L232,84 Z', '#9DB4DA'), fill('M136,26 L118,48 L127,45 L134,52 L142,45 L153,45 Z M190,40 L177,52 L185,51 L191,57 L197,51 L201,51 Z', W),
                     fill('M0,66 Q50,50 110,66 Q190,54 250,68 Q310,54 360,64 V120 H0 Z', '#E6F0FC'), fill(rect(0, 84, 360, 36), '#F6FAFF')]
                    + snow_fir(22, 86, .85) + snow_fir(62, 84, .7) + snow_fir(204, 85, .8) + snow_fir(262, 86, .9)
                    # Iglu
                    + [box('M112,86 A25,25 0 0,1 162,86 Z', W, '#8FB4DC', 1.6), line('M115,75 H159 M122,66 H152 M137,61 V66 M128,66 V75 M146,66 V75 M121,75 V86 M153,75 V86', '#A9C6E8', 1.3),
                       box('M128,86 V80 A9,9 0 0,1 146,80 V86 Z', '#4C6FA8', '#8FB4DC', 1.6)]
                    # Schneeflocken
                    + [fill(' '.join(circle(x, y, r) for x, y, r in ((12, 34, 1.6), (40, 48, 1.3), (92, 30, 1.7), (108, 52, 1.3), (164, 16, 1.6), (178, 32, 1.3), (238, 40, 1.7), (252, 24, 1.3), (284, 44, 1.6), (300, 12, 1.3), (344, 40, 1.7))), W)]
                    + way,
    'world_dino': [fill(rect(0, 0, 360, 120), '#FFDCC8'), fill(circle(30, 22, 11), '#FFF3C4')]
                  # Vulkan mit Rauch
                  + [fill(' '.join(circle(x, y, r) for x, y, r in ((168, 16, 6), (176, 11, 8), (187, 8, 6), (163, 23, 4))), '#CDBFC9'),
                     fill('M116,86 L154,30 H176 L216,86 Z', '#A5705C'), fill('M154,30 H176 L181,37 Q176,45 172,39 Q169,55 164,42 Q159,49 149,37 Z', '#F26B21'), fill('M158,30 H172 L173,34 Q166,38 157,34 Z', YEL)]
                  + [fill('M0,68 Q40,54 84,68 Q130,60 164,74 Q220,58 268,70 Q320,56 360,68 V90 H0 Z', '#C9D68A'), fill(rect(0, 82, 360, 38), '#A3C065')]
                  # Flugsaurier
                  + [fill('M92,30 Q104,18 118,27 Q128,14 144,24 Q132,25 126,33 Q120,39 113,34 Q104,28 92,30 Z', '#8794B5'), fill('M124,32 L138,35 L127,37 Z M121,30 L112,24 L118,33 Z', '#5B6B95'), fill(circle(125, 33.5, 1), W)]
                  + palm(48, 88, 1.1) + palm(232, 88, 1.15)
                  + [fern(20, 90, .8, '#4E9A4A'), fern(84, 90, .75, '#6BAF55'), fern(196, 90, .8, '#4E9A4A'), fern(262, 90, .75, '#6BAF55')]
                  # Nest mit Eiern
                  + [box(' '.join(ellipse(x, 79, 5, 6.6) for x in (107, 125)), '#FFF6DC', '#D9B98A', 1.2), box(ellipse(116, 77, 5.4, 7.4), '#E3F0FF', '#8FB4DC', 1.2),
                     fill(circle(114.5, 75, 1.3) + ' ' + circle(118, 79, 1.3) + ' ' + circle(106, 78, 1.1) + ' ' + circle(126, 77, 1.1), '#D08B45'), fill('M97,81 Q116,88 135,81 Q133,91 116,91 Q99,91 97,81 Z', '#A9764A'), line('M101,85 L112,88 M118,86 L130,84', '#7B4F2C', 1.4)]
                  + way,
    'world_pizzeria': [fill(rect(0, 0, 360, 120), '#FFE9CC'), fill(rect(0, 0, 360, 7), '#C4614D'),
                       fill(rect(0, 78, 360, 42), '#F3E4D0'), fill(' '.join(rect(20 * i, 78 + 10 * j, 20, 12 if j == 3 else 10) for i in range(18) for j in range(4) if (i + j) % 2 == 0), '#E3B9A4')]
                      + [box(rect(10, 22, 42, 34), '#BFE3F5', '#A9764A', 3), line('M31,22 V56 M10,39 H52', '#A9764A', 2)] + awning(5, 14, 52, 6, '#17915B', W, 6)
                      + [box(rect(68, 13, 74, 32), '#3A4468', '#A9764A', 3)] + pizza(87, 29, 12, 4, 1) + pizza(123, 29, 12, 2, 1)
                      + [p for x in (166, 212, 258) for p in [line(f'M{x},7 V18', INK, 1.6), fill(f'M{x - 10},28 a10,10 0 0,1 20,0 Z', '#D9483B'), fill(circle(x, 28.5, 3), '#FFE08A')]]
                      + [fill(rect(156, 41, 58, 3), '#A9764A')]
                      + [p for x, c in ((160, '#D9483B'), (172, '#5DBB6A'), (184, YEL), (196, '#D9483B')) for p in [box(rect(x, 32, 8, 9), c, W, 1), fill(rect(x + .5, 29.5, 7, 2.5), '#7B4F2C')]]
                      + [box(rect(66, 62, 156, 20), '#C98F5B', '#7B4F2C', 1.6), fill(rect(62, 58, 164, 5), '#7B4F2C'),
                         line(' '.join(f'M{x},66 V79' for x in range(86, 220, 20)), '#A9764A', 1.8)]
                      + [p for x in (86, 122, 196) for p in [fill(ellipse(x, 56.5, 15, 3), W), fill(ellipse(x, 54.8, 13, 3), '#D08B45'), fill(ellipse(x, 54, 11, 2.2), '#FFD35E'),
                                                            fill(ellipse(x - 5, 54, 2, .9) + ' ' + ellipse(x + 1, 53.4, 2, .9) + ' ' + ellipse(x + 6, 54.3, 2, .9), '#D9483B')]]
                      + [fill('M152,58 L154,44 h9 L165,58 Z', '#5DBB6A'), fill(circle(158.5, 43, 3), '#48A65A')]
                      + [box(rect(238, 44, 26, 38), '#F6E3D3', '#A9764A', 2.4), fill(rect(243, 50, 16, 10), '#BFE3F5'), fill(circle(259, 66, 1.8), '#A9764A')]
                      + way,
}
goals = {
    'goal_treehouse': [fill('M27,62 L29,30 L37,30 L40,62 Z', '#9A6A41'),
                       fill(' '.join([circle(14, 22, 12), circle(50, 22, 12), circle(32, 13, 13), circle(22, 28, 9), circle(44, 28, 9)]), '#48A65A'),
                       fill(rect(12, 41, 40, 4), '#7B4F2C'), box(rect(17, 23, 30, 18), '#F0B665', '#B97A2C'),
                       box('M13,24 L32,9 L51,24 Z', '#D9483B', '#A32C22'), fill('M28,41 v-9 a4,4 0 0,1 8,0 v9 Z', '#7B4F2C'),
                       fill(circle(22.5, 32, 2.8) + ' ' + circle(41.5, 32, 2.8), '#FFF3C4'),
                       line('M44,45 L44,62 M51,45 L51,62 M44,50 L51,50 M44,56 L51,56', '#7B4F2C', 2)],
    'goal_train': [fill(circle(15, 9, 4) + ' ' + circle(22, 5, 3), '#B7C3DA'), fill('M10,14 h10 l-2,14 h-6 Z', INK),
                   box(rect(6, 27, 32, 23), '#D9483B', '#A32C22'), box(rect(36, 15, 24, 35), BLUE, '#1C3AA6'),
                   fill(rect(33, 11, 30, 5), INK), box(rect(41, 21, 14, 12), '#D8ECFF', '#1C3AA6', 1.4),
                   fill(rect(6, 36, 30, 4), YEL), fill(circle(7, 32, 3), '#FFF3C4'), fill('M6,48 L6,58 L0,58 Z', INK), fill(rect(4, 48, 58, 4), INK),
                   box(circle(15, 55, 6.5) + ' ' + circle(31, 55, 6.5) + ' ' + circle(50, 55, 6.5), '#5B6B95', INK, 2.4),
                   fill(circle(15, 55, 2) + ' ' + circle(31, 55, 2) + ' ' + circle(50, 55, 2), YEL)],
    'goal_stand': [line('M9,20 L9,60 M55,20 L55,60', '#7B4F2C', 3.4), fill(rect(9, 26, 46, 16), '#FFF6DC'),
                   fill(circle(17, 38, 4.4) + ' ' + circle(25, 38, 4.4) + ' ' + circle(21, 32.5, 4.4), '#D9483B'),
                   fill(circle(39, 38, 4.4) + ' ' + circle(47, 38, 4.4) + ' ' + circle(43, 32.5, 4.4), '#F28C28'),
                   box(rect(5, 42, 54, 20), '#C98F5B', '#7B4F2C'), box(circle(32, 52, 7), YEL, YEL2, 1.8),
                   line('M35,49.2 A4,4 0 1,0 35,54.8 M27,51 L32.5,51 M27,53.4 L32.5,53.4', '#7A5200', 1.5)]
                  + awning(3, 6, 58, 6, '#17915B', W, 12) + [fill(rect(3, 4, 58, 4), '#0F6E44')],
    'goal_tractor': [line('M17,30 V15', INK, 4), box('M31,30 L34,11 H56 L58,30 Z', '#D8ECFF', '#1D6B3A', 2.4), fill(rect(29, 6, 32, 6), '#1D6B3A'),
                     box('M7,46 V34 a4,4 0 0,1 4,-4 H60 V46 Z', '#2F9E4F', '#1D6B3A'), line('M12,36 h13 M12,41 h13', '#1D6B3A', 2), fill(circle(8, 34, 2.8), '#FFF3C4'),
                     box(circle(45, 46, 14.5), '#3A4468', INK, 2.4), box(circle(45, 46, 7), YEL, YEL2, 2), box(circle(14, 53, 7.8), '#3A4468', INK, 2.4), fill(circle(14, 53, 3.4), YEL)],
    'goal_ship': [line('M32,46 V4', '#7B4F2C', 3), fill('M33,3 L46,7 L33,11 Z', PINK), box('M12,14 H50 Q57,25 50,37 H12 Q19,25 12,14 Z', W, '#C9B78F', 1.6),
                  fill('M14.6,19 H53 Q54,22 54,25 H16 Q15.8,22 14.6,19 Z M15.6,29 H53.5 Q52.6,33 51,36 H13.2 Q14.8,33 15.6,29 Z', '#D9483B'),
                  fill(' '.join(circle(x, y, 3.6) for x, y in ((22, 42), (28, 40), (34, 39), (40, 40), (46, 42))), YEL),
                  box('M3,38 L10,43 H50 L61,34 L54,59 H12 Z', '#A9683A', '#6E4323', 2), line('M8,50 H56', '#6E4323', 1.8),
                  fill(' '.join(circle(x, 47, 2.4) for x in (20, 32, 44)), '#FFE08A'),
                  fill('M0,57 q5,-5 10.7,0 t10.7,0 t10.7,0 t10.7,0 t10.7,0 t10.5,0 V63 H0 Z', '#4FB3D9')],
    'goal_submarine': [line('M34,22 V8 H42', '#B97A00', 4), fill(rect(41, 5, 4, 6), '#8FD0EE'), box('M23,30 L26,18 H42 L45,30 Z', YEL, '#B97A00', 2),
                       fill('M54,41 L61,32 V50 Z', '#D9483B'), box(ellipse(30, 41, 26, 15), YEL, '#B97A00', 2.4),
                       box(' '.join(circle(x, 39, 5.2) for x in (15, 30, 45)), '#BDE8F7', '#D9483B', 2.6), fill(' '.join(circle(x - 1.6, 37.4, 1.4) for x in (15, 30, 45)), W),
                       line('M18,55 V61 M44,55 V61 M10,61 H52', '#B97A00', 3)],
    'goal_crane': [line('M22,60 V15 M34,60 V15 M22,60 L34,51 L22,42 L34,33 L22,24 L34,15', '#E0A100', 2.8), line('M28,3 L8,12 M28,3 L58,12 M28,3 V12', '#8794B5', 1.8),
                   line('M4,12 H61 M12,18 H58 M12,18 L18,12 L24,18 L30,12 L36,18 L42,12 L48,18 L54,12 L58,18', '#E0A100', 2.6), fill(rect(3, 11, 9, 11), '#5B6B95'),
                   box(rect(20, 18, 16, 12), '#D8ECFF', BLUE, 2.2), line('M52,18 V34', INK, 1.8), line('M46,40 L52,34 L58,40', INK, 1.8),
                   box(rect(43, 40, 18, 12), '#E08A5E', '#A9552E', 2), line('M43,46 H61 M52,40 V46 M48,46 V52 M57,46 V52', '#A9552E', 1.4), fill(rect(14, 57, 28, 5), '#5B6B95')],
    'goal_rocket': [fill('M26,50 Q22,58 32,63 Q42,58 38,50 Z', '#F28C28'), fill('M28.5,50 Q27,56 32,59 Q37,56 35.5,50 Z', YEL),
                    box('M20,32 L8,46 V56 L21,48 Z M44,32 L56,46 V56 L43,48 Z', '#D9483B', '#A32C22', 1.8),
                    box('M32,2 Q48,16 46,36 Q45,46 42,51 H22 Q19,46 18,36 Q16,16 32,2 Z', '#F4F6FC', '#8794B5', 2),
                    fill('M32,2 Q40.5,9.5 44,19 H20 Q23.5,9.5 32,2 Z', '#D9483B'), box(circle(32, 29, 7), '#8FD0EE', BLUE, 2.6), fill(circle(29.6, 26.8, 2), W),
                    fill('M19.4,43 H44.6 Q43.8,47 42,51 H22 Q20.2,47 19.4,43 Z', BLUE), line('M32,43 V57', '#A32C22', 3)],
    'goal_butterfly': [box('M30,30 Q22,4 9,6 Q-1,10 5,25 Q9,35 30,34 Z M34,30 Q42,4 55,6 Q65,10 59,25 Q55,35 34,34 Z', '#F28C28', '#A9552E', 2),
                       box('M30,34 Q10,34 9,47 Q11,60 21,57 Q29,53 31,38 Z M34,34 Q54,34 55,47 Q53,60 43,57 Q35,53 33,38 Z', PINK, '#8C1656', 2),
                       fill(' '.join(circle(x, y, r) for a, y, r in ((18, 15, 4), (15.5, 25, 2.8), (13, 47, 3.4)) for x in (32 - a, 32 + a)), '#FFF3C4'),
                       fill(ellipse(32, 36, 4, 17), INK), fill(circle(32, 18, 5.4), INK), line('M30,14 Q27,7 23,5 M34,14 Q37,7 41,5', INK, 2), fill(circle(23, 5, 1.8) + ' ' + circle(41, 5, 1.8), INK),
                       fill(circle(30, 17.4, 1.5) + ' ' + circle(34, 17.4, 1.5), W), line('M30,20.6 Q32,22.4 34,20.6', W, 1.2)],
    'goal_wheel': [line('M32,30 L16,60 M32,30 L48,60', '#5B6B95', 4), line('M10,61 H54', '#5B6B95', 4),
                   line(circle(32, 28, 21), BLUE, 3), line(circle(32, 28, 13), '#8FA8F0', 1.8),
                   line(' '.join(f'M32,28 L{32 + 21 * math.cos(i * math.tau / 8):.1f},{28 + 21 * math.sin(i * math.tau / 8):.1f}' for i in range(8)), BLUE, 1.6)]
                  + [p for i, c in enumerate(('#D9483B', YEL, '#17915B', PINK, '#F28C28', '#9B6BE0', '#D9483B', '#17915B')) for x, y in [(round(32 + 21 * math.cos(i * math.tau / 8), 1), round(28 + 21 * math.sin(i * math.tau / 8), 1))]
                     for p in [box(f'M{x - 5},{y} H{x + 5} V{y + 3} a5,4 0 0,1 -10,0 Z', c, INK, 1.3), line(f'M{x - 5},{y} Q{x},{y - 7} {x + 5},{y}', INK, 1.3)]]
                  + [box(circle(32, 28, 4.4), YEL, YEL2, 1.8)],
    'goal_lighthouse': [fill('M8,60 Q10,48 22,50 Q32,42 42,50 Q54,48 56,60 Z', '#8794B5'), box('M24,24 H40 L44,54 H20 Z', W, '#54678C', 2), fill('M23.300,30 H40.700 L41.600,37 H22.400 Z M21.400,44 H42.600 L43.500,51 H20.500 Z', '#D6336C'),
                        fill('M41,17 L62,9 V25 Z', '#FFE9A8'), box(rect(25, 12, 14, 12), '#FFE08A', '#54678C', 1.8), fill('M22,12.500 L32,3 L42,12.500 Z', '#D6336C'), line('M21,24 H43', '#54678C', 2.6), fill('M29,54 v-6 a3,3 0 0,1 6,0 v6 Z', '#54678C')],
    'goal_plane': [line('M22,46 V56 M42,46 V56', '#54678C', 2.6), fill(circle(22, 56.500, 3.600) + ' ' + circle(42, 56.500, 3.600), INK), box('M8,34 L3,14 H11 L20,28 H46 Q60,29 61,37 Q60,46 46,47 H18 Q9,45 8,34 Z', W, '#3F5790', 2.2), fill('M8,34 L3,14 H11 L20,28 Z', '#D6336C'),
                   fill('M50,31 Q56,32 58,36 H49 Z', '#7FB2E5'), fill(' '.join(circle(x, 35, 2.1) for x in (24, 31, 38, 44.5)), '#7FB2E5'), box('M26,40 H40 L28,53 H20 Z', '#2C6FD1', '#1C3AA6', 1.8), line('M12,41 H58', '#D6336C', 1.8)],
    'goal_robot': [line('M32,11 V5', '#54678C', 2.4), fill(circle(32, 4.500, 3), '#D6336C'), line('M14,34 L7,42 M50,34 L57,42', '#54678C', 4), fill(circle(7, 43, 3.600) + ' ' + circle(57, 43, 3.600), '#F28C28'), line('M25,50 V57 M39,50 V57', '#54678C', 5), box(rect(18, 56, 12, 4.500) + ' ' + rect(34, 56, 12, 4.500), '#F28C28', '#B4530C', 1.4),
                   box('M17,11 H47 a3,3 0 0,1 3,3 V26 a3,3 0 0,1 -3,3 H17 a3,3 0 0,1 -3,-3 V14 a3,3 0 0,1 3,-3 Z', '#8FC7EE', '#3F5790', 2.2), fill(circle(25, 19, 4) + ' ' + circle(39, 19, 4), W), fill(circle(25.6, 19, 2) + ' ' + circle(38.4, 19, 2), INK), line('M27,25.500 H37', '#3F5790', 2),
                   box(rect(16, 31, 32, 20), '#6CA9DB', '#3F5790', 2.2), fill(circle(23, 38, 2.4), '#D6336C'), fill(circle(30, 38, 2.4), YEL), fill(circle(37, 38, 2.4), '#5FD6A2'), line('M21,45.500 H43', '#3F5790', 2)],
    'goal_guitar': [line('M32,34 V8', '#8A5A33', 5.400), box('M28,2 H36 L35,11 H29 Z', '#5E3A1C', '#3E2410', 1.2), fill(' '.join(circle(x, y, 1.3) for x in (26.5, 37.5) for y in (4.5, 8.5)), '#C9D3EA'),
                    box('M32,27 Q42,24 42,32 Q42,37 40,39 Q48,43 46,52 Q43,61 32,61 Q21,61 18,52 Q16,43 24,39 Q22,37 22,32 Q22,24 32,27 Z', '#F28C28', '#A64B08', 2.2), fill(circle(32, 41, 4.8), '#5E3A1C'), line('M26,52.500 H38', '#5E3A1C', 3), line('M30.600,10 V52 M33.400,10 V52', '#FFF0C7', .9)],
    'goal_tent': [box('M32,10 L60,58 H4 Z', '#2FA08F', '#14665A', 2.400), fill('M32,10 L42,27.100 H22 Z', YEL), fill('M32,28 L45,58 H19 Z', '#14463F'), fill('M32,28 L25,58 H19 Z M32,28 L39,58 H45 Z', '#8FE0D2'), line('M32,10 L36,4 M32,10 L28,4', '#5E3A1C', 2.400), line('M2,59 H62', '#8A5A33', 2.600)],
    'goal_popcorn': [box(' '.join(circle(x, y, r) for x, y, r in ((28, 12, 7), (38, 12, 7), (19, 18, 6.5), (46, 18, 6.5), (24, 22, 6), (41, 22, 6), (32, 19, 7.500))), '#FFFFFF', '#C98A2B', 1.8), fill(' '.join(circle(x, y, 1.8) for x, y in ((18, 17), (29, 10), (39, 11), (32, 18), (46, 18))), YEL),
                     box('M12,24 H52 L47,60 H17 Z', W, '#A61E4D', 2.2), fill('M12,24 H20 L23,60 H17 Z M28,24 H36 L35,60 H29 Z M44,24 H52 L47,60 H41 Z', '#E03A4E'), fill(circle(32, 42, 7), YEL), fill('M32,37 L33.500,40.200 L37,40.700 L34.500,43.100 L35.100,46.600 L32,45 L28.900,46.600 L29.500,43.100 L27,40.700 L30.500,40.200 Z', W)],
    'goal_igloo': [box('M4,58 Q4,18 32,18 Q60,18 60,58 Z', '#EAF6FE', '#5B8DB8', 2.400), line('M8,40 H56 M14,28 H50 M4.500,50 H18 M46,50 H59.500 M32,18 V28 M21,28 V40 M43,28 V40 M12,40 V50 M52,40 V50 M32,28 V34', '#9CC3DE', 1.8), box('M18,58 V48 Q18,36 32,36 Q46,36 46,48 V58 Z', W, '#5B8DB8', 2.200), fill('M24,58 V49 Q24,42 32,42 Q40,42 40,49 V58 Z', '#27466E'),
                   line('M46,20 V6', '#8A5A33', 2), fill('M46,6 L58,10 L46,14 Z', '#D6336C')],
    'goal_pyramid': [box('M32,8 L62,59 H2 Z', '#F0C063', '#A97428', 2.200), fill('M32,8 L61,58 H40 Z', '#D9A145'), fill('M32,8 L39.100,20 H24.900 Z', '#FFE27A'), line('M20,29 H34 M14,39 H37 M8,49 H22 M27,20 V29 M22,29 V39 M30,29 V39 M17,39 V49', '#A97428', 1.4), fill('M24,59 L26,47 H36 L38,59 Z', '#5E3A1C')],
    'goal_chocolate': [box(rect(12, 4, 40, 40), '#7B4527', '#4E2A15', 2.4)] + [box(rect(x, y, 10, 9), '#965833', '#5E3319', 1.4) for x in (15, 27, 39) for y in (7, 19, 31)]
                      + [box('M8,34 L14,30 L20,34 L26,30 L32,34 L38,30 L44,34 L50,30 L56,34 V61 H8 Z', '#D92D3A', '#8C1F30', 2.2), fill(rect(8, 41, 48, 3), YEL), fill(small_star(32, 52.500, 7), W)],
    'goal_drums': [line('M10,56 L15,24 M54,56 L49,24', '#8794B5', 2.2), box(ellipse(14, 22, 11, 3), '#F2B632', '#9A6A08', 1.6), box(ellipse(50, 22, 11, 3), '#F2B632', '#9A6A08', 1.6),
                   box('M17,28 V37 A7.5,3 0 0 0 32,37 V28 Z', '#D92D3A', '#7E1420', 1.6), box(ellipse(24.500, 28, 7.5, 3), W, '#7E1420', 1.6), box('M33,28 V37 A7.5,3 0 0 0 48,37 V28 Z', '#D92D3A', '#7E1420', 1.6), box(ellipse(40.500, 28, 7.5, 3), W, '#7E1420', 1.6),
                   box(circle(32, 46, 14), '#D92D3A', '#7E1420', 2.4), box(circle(32, 46, 10.500), W, '#7E1420', 1.4), fill(small_star(32, 46, 6), '#F2B632'), line('M21,57 L17,61 M43,57 L47,61', '#54678C', 2.6)],
    'goal_bike': [box(circle(15, 42, 12.500), '#EAF6FF', '#1B2559', 3), box(circle(49, 42, 12.500), '#EAF6FF', '#1B2559', 3), line(' '.join(f'M{x - 8},{34} L{x + 8},{50} M{x + 8},{34} L{x - 8},{50} M{x},30.5 V53.5 M{x - 11.5},42 H{x + 11.5}' for x in (15, 49)), '#8794B5', 1),
                  line('M15,42 L24,22 H43 L30,42 Z M24,22 L30,42 M41,14 L49,42', '#D92D3A', 3.6), line('M22,17 L24,22', '#54678C', 3), line('M17,16 H27', '#1B2559', 4.6), line('M36,13 H42 Q47,13 46,18', '#1B2559', 3.2), fill(circle(30, 42, 4), '#F2B632'), fill(circle(15, 42, 2.4) + ' ' + circle(49, 42, 2.4), '#1B2559')],
    'goal_compass': [box(circle(32, 8, 5), '#F2B632', '#8A5A00', 2.2), box(circle(32, 36, 25), '#F2B632', '#8A5A00', 2.4), box(circle(32, 36, 19.500), W, '#8A5A00', 1.6), line('M32,19 V23 M32,49 V53 M15,36 H19 M45,36 H49', '#1B2559', 2.2),
                     fill('M41,22 L35.500,38 L28.500,34 Z', '#D92D3A'), fill('M23,50 L28.500,34 L35.500,38 Z', '#54678C'), fill(circle(32, 36, 2.6), '#1B2559')],
    'goal_sundae': [box('M40,20 L52,3 L56,6 L46,23 Z', '#E8B36A', '#A9743A', 1.6), box(circle(22, 22, 9.5), '#F7A1BE', '#C25A80', 1.8), box(circle(41, 22, 9.5), '#FFF3D0', '#CDAE62', 1.8), box(circle(31.500, 14, 9.5), '#8A5637', '#5E3A1E', 1.8), fill(circle(31, 4, 3.6), '#D92D3A'),
                    box('M10,26 H54 L43,48 Q32,53 21,48 Z', '#D9F1FB', '#5B8DB8', 2.2), fill('M15.500,32 H48.500 L45,39 H19 Z', '#F7A1BE'), line('M32,50 V57', '#5B8DB8', 3.4), box(ellipse(32, 59, 13, 3), '#D9F1FB', '#5B8DB8', 1.8)],
    'goal_scooter': [line('M46,50 L39,11', '#54678C', 5), line('M28,12 L39,10 L48,13', '#1B2559', 4.4), line('M26,12.500 L31,11.500', '#D6336C', 5.4), fill(circle(44, 19, 3.4), YEL),
                     box('M12,43 Q20,43 24,46 H44 L47,40 L51,42 L48,52 H20 Q14,50 10,48 Z', '#5FD6A2', '#2FA08F', 1.8), line('M25,49 H42', W, 2)]
                    + [p for x in (13, 51) for p in (fill(circle(x, 53, 8), '#2B3553'), fill(circle(x, 53, 3.6), '#C9D3E8'))],
    'goal_slide': [line('M10,58 V12 M22,58 V12', '#54678C', 3), line(' '.join(f'M10,{y} H22' for y in range(20, 56, 8)), '#8794B5', 2.4), box('M6,10 H28 V15 H6 Z', '#F2B632', '#B97A00', 1.6), fill('M4,7 L17,0.5 L30,7 Z', '#D6336C'), line('M8,7 V11 M26,7 V11', '#54678C', 1.8),
                   line('M28,14 C46,14 44,28 34,31 C22,35 26,48 44,49 H54', '#1F6F8B', 10), line('M28,14 C46,14 44,28 34,31 C22,35 26,48 44,49 H54', '#4FC3E8', 7), line('M28,13 C44,13 42,27 33,30 C21,34 25,47 44,48 H54', '#C9EFFB', 2),
                   fill('M30,60 Q34,52 40,55 Q46,49 51,54 Q58,50 62,60 Z', '#35A7DB'), fill(circle(58, 45, 1.8) + ' ' + circle(61, 50, 1.4) + ' ' + circle(53, 42, 1.3), '#35A7DB')],
    'goal_microscope': [box('M12,54 H52 V60 H12 Z', '#3F5790', '#27315E', 2), line('M40,53 Q57,42 47,24 L38,18', '#3F5790', 6), box('M16,43 H40 V47.500 H16 Z', '#6C86BD', '#27315E', 1.6), box('M22,40 H34 V43 H22 Z', '#5FD6A2', '#2FA08F', 1.2),
                        box('M31.500,5 L43,10.700 L32,33 L20.500,27.300 Z', W, '#27315E', 2.200), fill('M29,14 L39,19 L36.500,24 L26.500,19 Z', '#F2B632'), box('M34,1.500 L45.500,7.200 L43,11.700 L31.500,6 Z', '#27315E', '#141A38', 1.2), box('M23,29 L29.500,32.200 L26.500,38.500 L20,35.300 Z', '#8794B5', '#27315E', 1.6), fill(circle(48, 38, 4), '#D6336C')],
    'goal_racecar': [box('M2,24 H14 V29 H10 L12,38 H6 L5,29 H2 Z', '#1C3AA6', '#141A38', 1.6), box('M6,46 L8,36 Q20,30 26,33 L30,24 H37 L40,33 Q54,34 62,44 V49 H8 Z', '#E03A4E', '#8C1F1F', 2.2), fill(circle(33.5, 24, 6), YEL), fill('M33,22 h7 v4 h-7 Z', '#27315E'),
                     box(circle(24, 41, 5.4), W, '#8C1F1F', 1.4), line('M22.600,39.200 L24.600,37.900 V44', '#27315E', 2), line('M31,45 H52', YEL, 2.4),
                     box(circle(15, 50, 9), '#27315E', '#141A38', 1.6), fill(circle(15, 50, 4), '#C9D3EA'), box(circle(49, 51, 8), '#27315E', '#141A38', 1.6), fill(circle(49, 51, 3.4), '#C9D3EA')],
    'goal_cup': [line('M17,12 H8 Q7,27 20,30 M47,12 H56 Q57,27 44,30', '#E0A100', 4), box('M15,6 H49 Q49,34 36,39 V46 H28 V39 Q15,34 15,6 Z', YEL, '#B97A00', 2.2), fill('M20,10 h5 q0,14 5,22 q-10,-6 -10,-22 Z', '#FFE9A8'),
                 fill('M34,12.500 L36.300,17.300 L41.500,18 L37.700,21.600 L38.600,26.800 L34,24.300 L29.400,26.800 L30.300,21.600 L26.500,18 L31.700,17.300 Z', '#E8590C'),
                 box('M22,46 H42 V51 H22 Z', '#E0A100', '#B97A00', 1.6), box('M16,51 H48 V60 H16 Z', '#8A5A33', '#5E3A1C', 2), fill(rect(25, 53.5, 14, 4), YEL)],
    'goal_safe': [fill(rect(11, 54, 8, 6) + ' ' + rect(45, 54, 8, 6), '#3A4568'), box('M6,10 a4,4 0 0,1 4,-4 h44 a4,4 0 0,1 4,4 v42 a4,4 0 0,1 -4,4 h-44 a4,4 0 0,1 -4,-4 Z', '#8794B5', '#3A4568', 2.4),
                  box(rect(13, 13, 38, 36), '#C9D3EA', '#3A4568', 2), line('M11,20 V26 M11,36 V42', '#3A4568', 3.4), box(circle(30, 31, 10.5), YEL, '#B97A00', 2.2), fill(circle(30, 31, 3), '#7B4F2C'),
                  line('M30,23 V25.500 M30,36.500 V39 M22,31 H24.500 M35.500,31 H38 M24.400,25.400 L26.100,27.100 M35.600,25.400 L33.900,27.100 M24.400,36.600 L26.100,34.900 M35.600,36.600 L33.900,34.900', '#7B4F2C', 1.6), line('M46,25 V37', '#3A4568', 3.4)],
    'goal_skateboard': [line('M16,16 H48 M16,49 H48', '#8794B5', 4), box(' '.join(f'M{x},{y} h3 a2,2 0 0,1 2,2 v7 a2,2 0 0,1 -2,2 h-3 a2,2 0 0,1 -2,-2 v-7 a2,2 0 0,1 2,-2 Z' for x in (11.5, 49.5) for y in (10.5, 43.5)), YEL, '#B97A00', 1.6),
                        box('M20,15 A12,12 0 0,1 44,15 V49 A12,12 0 0,1 20,49 Z', '#D6336C', '#8C1656', 2.2), fill('M21.2,22 L42.8,14 V20 L21.2,28 Z M21.2,44 L42.8,36 V42 L21.2,50 Z', '#7C6BD6'),
                        fill('M32,23 L34.700,28.600 L40.800,29.400 L36.300,33.600 L37.400,39.700 L32,36.800 L26.600,39.700 L27.700,33.600 L23.200,29.400 L29.300,28.600 Z', YEL),
                        fill(' '.join(circle(x, y, 1.1) for x in (29.5, 34.5) for y in (9, 12.5, 52.5, 56)), W)],
    'goal_colosseum': [box('M4,60 V24 Q18,17 34,17 V8 Q50,9 60,16 V60 Z', '#EBCB9A', '#9A7142', 2), line('M4,36 Q32,29 60,33 M4,48 Q32,44 60,46', '#9A7142', 1.8), line('M34,17 V30', '#9A7142', 1.4),
                       fill(' '.join(f'M{x},{y + 7} V{y + 2.5} A2.6,2.6 0 0,1 {x + 5.2},{y + 2.5} V{y + 7} Z' for x, y in ((8, 26.500), (17, 24.5), (26, 23), (37, 22.5), (45, 22.8), (53, 23.5), (37, 12), (45, 13), (53, 15))), '#7B4F2C'),
                       fill(' '.join(f'M{x},{y + 7.5} V{y + 2.5} A2.6,2.6 0 0,1 {x + 5.2},{y + 2.5} V{y + 7.5} Z' for x, y in ((8, 38), (17, 36.8), (26, 36), (37, 36), (45, 36), (53, 36.5))), '#7B4F2C'),
                       fill(' '.join(f'M{x},59 V52.5 A2.800,2.800 0 0,1 {x + 5.6},52.5 V59 Z' for x in (8, 17, 26, 36.500, 45, 53)), '#5E3A1C')],
    'goal_cake': [line('M20,20 V12 M32,18 V10 M44,20 V12', '#2C6FD1', 3), fill(' '.join(f'M{x},{y} q3.6,4.4 0,7 q-3.6,-2.6 0,-7 Z' for x, y in ((20, 4.5), (32, 2.5), (44, 4.5))), '#F28C28'),
                  box('M13,22 A3,3 0 0,1 16,19 H48 A3,3 0 0,1 51,22 V38 H13 Z', '#F9C6DA', '#A61E4D', 2), fill('M14,22 Q14,20 16,20 H48 Q50,20 50,22 V26 Q47,31 44,26 Q41,32 38,26 Q35,31 32,26 Q29,32 26,26 Q23,31 20,26 Q17,30 14,26 Z', W),
                  box('M6,41 A3,3 0 0,1 9,38 H55 A3,3 0 0,1 58,41 V58 H6 Z', '#C58A4E', '#7B4F2C', 2), fill('M7,41 Q7,39 9,39 H55 Q57,39 57,41 V44 Q53.5,50 50,44 Q46.5,50 43,44 Q39.5,50 36,44 Q32.500,50 29,44 Q25.5,50 22,44 Q18.5,50 15,44 Q11,50 7,44 Z', '#F9C6DA'),
                  fill(' '.join(circle(x, 53, 1.8) for x in (13, 22.5, 32, 41.5, 51)), YEL), line('M2,60 H62', '#8794B5', 3.4)],
    'goal_teddy': [box(' '.join(circle(x, 9, 6.5) for x in (18, 46)), '#C58A4E', '#7B4F2C', 2), fill(' '.join(circle(x, 9.5, 3.2) for x in (18, 46)), '#F3D3A6'),
                   box(ellipse(13, 42, 6, 9.5) + ' ' + ellipse(51, 42, 6, 9.5), '#C58A4E', '#7B4F2C', 2), box(ellipse(32, 46, 16, 15), '#C58A4E', '#7B4F2C', 2), fill(ellipse(32, 47, 9.5, 10), '#F3D3A6'),
                   box(circle(20, 57, 6.3) + ' ' + circle(44, 57, 6.3), '#C58A4E', '#7B4F2C', 2), fill(circle(20, 57, 3) + ' ' + circle(44, 57, 3), '#F3D3A6'),
                   box(ellipse(32, 20, 17, 14.5), '#C58A4E', '#7B4F2C', 2), fill(ellipse(32, 25.5, 7.5, 6), '#F3D3A6'),
                   fill(circle(25, 17.5, 2) + ' ' + circle(39, 17.5, 2), INK), fill(ellipse(32, 22.5, 2.8, 2), INK), line('M32,24.5 V26.5 M28.5,27 Q32,30 35.5,27', INK, 1.5),
                   fill('M32,36.5 L22,32 V41 Z M32,36.5 L42,32 V41 Z', '#D6336C'), fill(circle(32, 36.5, 2.6), '#A61E4D')],
    'goal_elephant': [line('M58,30 Q63,36 60,44', '#5F6F8C', 2.4), box('M24,38 V61 H33 V50 H45 V61 H54 V46 Q60,40 59,31 Q56,15 38,15 Q24,15 22,28 Z', '#9DB0CC', '#5F6F8C', 2),
                      box('M24,12 Q10,10 7,22 Q5,30 6,40 Q7,52 2.5,54 Q3,60 9,59 Q15,57 14.5,42 Q24,44 29,36 Q34,20 24,12 Z', '#9DB0CC', '#5F6F8C', 2),
                      box('M27,13 Q42,10 43,25 Q43,38 33,38 Q25,36 26,26 Z', '#C3D1E6', '#5F6F8C', 2), fill('M14,41 Q14,48 20,49 Q18,44 19,41 Z', W),
                      fill(circle(15.5, 24, 2), INK), line('M7,46 h5 M7.4,41 h5', '#7F92B2', 1.4), line('M26,60.5 h5 M47,60.5 h5', '#E8EEF8', 2)],
    'goal_castle': [line('M12,12 V3 M52,12 V3', INK, 1.6), fill('M12,2.5 l8,2.7 l-8,2.7 Z M52,2.5 l8,2.7 l-8,2.7 Z', '#F2B632'),
                    box('M17,61 V29 H22 V33 H27 V29 H37 V33 H42 V29 H47 V61 Z', '#C3CCDE', '#5B6B95', 2),
                    box('M5,61 V25 H19 V61 Z M45,61 V25 H59 V61 Z', '#DCE3F0', '#5B6B95', 2), box('M2.5,25 L12,9 L21.5,25 Z M42.5,25 L52,9 L61.5,25 Z', '#C93A4B', '#8A1F2E', 2),
                    fill('M10,39 V34 A2,2 0 0,1 14,34 V39 Z M50,39 V34 A2,2 0 0,1 54,34 V39 Z', '#2B2F74'),
                    box('M25,61 V49 A7,7 0 0,1 39,49 V61 Z', '#8A5A33', '#5E3A1C', 2), line('M32,43 V60', '#5E3A1C', 1.4), line('M8,46 h4 M51,49 h4 M9,54 h4 M50,56 h4 M21,39 h4 M38,38 h4', '#9AA7C4', 1.6)],
    'goal_snowman': [line('M17,36 L5,26 M8,28.5 L4,30 M47,36 L59,26 M56,28.5 L60,30', '#7B4F2C', 2.6),
                     box(circle(32, 47, 15), W, '#7F9CC9', 2), box(circle(32, 25, 11), W, '#7F9CC9', 2),
                     fill(circle(28, 23, 1.7) + ' ' + circle(36, 23, 1.7), INK), fill('M32,25 L42,27.5 L32,29 Z', '#F28C28'), line('M27.5,30 Q32,33 36,31', INK, 1.6),
                     fill(circle(32, 46, 1.7) + ' ' + circle(32, 53, 1.7), INK), line('M23,35.5 Q32,40 41,35.5', '#D6336C', 4.6), line('M39,37 L42,46', '#D6336C', 4.6),
                     fill(rect(24, 3, 16, 11), '#2B2F74'), fill(rect(24, 10, 16, 3.4), '#D6336C'), line('M19.5,14.5 H44.5', '#2B2F74', 3.4)],
    'goal_dino': [fill('M27,28 l1,-6 l5,5 l3,-5 l4,6 l5,-3 l2,7 l6,-1 l0,7 Z M22,14 l6,-1 l-3,5 l5,1 l-4,5 Z', '#F28C28'),
                  box('M24,46 Q15,34 14,21 Q7,22 4,17 Q2,8 12,6 Q23,5 24,16 Q25,27 36,29 Q52,29 56,43 Q58,51 63,51 Q58,59 50,54 V61 H41 V55 H34 V61 H25 Z', '#7C6BD6', '#4B3C9E', 2),
                  fill('M26,45 Q36,51 48,49 L48,53 H27 Z', '#B4A8F0'), fill(circle(40, 37, 2.6) + ' ' + circle(47, 42, 2) + ' ' + circle(33, 39, 1.8) + ' ' + circle(20, 27, 1.5), '#5A49B8'),
                  fill(circle(14, 11.5, 2.9), W), fill(circle(13.3, 11.7, 1.6), INK), line('M5,17 Q9,19 13,17', '#4B3C9E', 1.5)],
    'goal_croc': [box('M42,42 Q56,46 62,28 Q64,52 48,59 L38,59 Z', '#3FA563', '#1D6B3A', 2), box(ellipse(38, 47, 15, 13), '#3FA563', '#1D6B3A', 2),
                  fill('M42,15 l5,-4 l0,7 l6,-2 l-2,7 l6,0 l-4,7 Z', '#2F8F4E'),
                  fill('M36,32 L7,20 L9,45 L36,40 Z', '#B3344A'), fill('M33,37 Q22,33 13,41 L16,45 L34,42 Z', '#F08A9B'),
                  box('M49,34 Q50,15 36,14 Q28,14 24,17 L9,11 Q2,10 2,17 Q2,22 8,24 L35,34 Z', '#3FA563', '#1D6B3A', 2),
                  box('M49,32 L36,36 L12,43 Q4,45 6,51 Q8,55 15,54 L36,51 Q49,48 49,32 Z', '#4DB673', '#1D6B3A', 2),
                  fill('M9,24 l5,1.8 l-4,5 Z M17,27 l5,1.8 l-4,5 Z M25,30 l5,1.8 l-4,4.6 Z M13,43 l5,-1.5 l-3.6,-4.6 Z M21,40.7 l5,-1.5 l-3.6,-4.6 Z', W),
                  fill(circle(5.5, 15, 1.3), '#1D6B3A'),
                  box(circle(34, 14, 6.6), '#3FA563', '#1D6B3A', 2), fill(circle(33, 14, 4.4), W), fill(circle(31.8, 14.4, 2.3), INK), fill(circle(31, 13.4, .8), W),
                  box('M26,52 h9 v7 a3,3 0 0,1 -3,3 h-9 a3,3 0 0,1 0,-5 h3 Z M42,53 h9 v6 a3,3 0 0,1 -3,3 h-9 a3,3 0 0,1 0,-5 h3 Z', '#3FA563', '#1D6B3A', 2)],
    'goal_oven': [box(rect(36, 2, 11, 18), '#B4553F', '#8A3B2A', 1.8), fill(rect(33, 1, 17, 4), '#8A3B2A'),
                  box('M4,48 V36 a28,26 0 0,1 56,0 V48 Z', '#E08A5E', '#A9552E', 2.2),
                  line('M9,26 H20 M44,26 H55 M6,36 H12 M52,36 H58 M24,14 V20 M14,18 V26 M50,18 V26 M9,36 V44 M55,36 V44 M32,11 V17', '#F3C2A2', 1.6),
                  fill('M14,48 V38 a18,17 0 0,1 36,0 V48 Z', '#4A2A22'), fill('M18,48 Q15,40 21,34 Q22,38 25,36 Q25,30 30,26 Q31,32 35,33 Q38,31 38,29 Q44,34 43,40 Q46,39 46,37 Q48,43 46,48 Z', '#F26B21'),
                  fill('M24,48 Q22,42 27,39 Q28,42 31,38 Q33,42 36,41 Q41,44 38,48 Z', YEL), fill(ellipse(32, 47, 13, 3.2), '#D08B45'), fill(ellipse(32, 46, 11, 2.2), '#FFD35E'),
                  fill(ellipse(27, 46, 2, .9) + ' ' + ellipse(33, 45.6, 2, .9) + ' ' + ellipse(38, 46.2, 2, .9), '#D9483B'),
                  box(rect(2, 48, 60, 14), '#C9D3E3', '#8794B5', 2), line('M2,55 H62 M17,48 V55 M32,48 V55 M47,48 V55 M10,55 V62 M25,55 V62 M40,55 V62 M54,55 V62', '#8794B5', 1.4)],
}
chests = {
    'chest_closed': [box('M8,36 v-4 a14,14 0 0,1 14,-14 h20 a14,14 0 0,1 14,14 v4 Z', '#C9853F', '#7B4F2C', 3), box(rect(8, 36, 48, 25), '#B06F30', '#7B4F2C', 3),
                     fill(rect(15, 20, 6, 40) + ' ' + rect(43, 20, 6, 40), YEL), box(rect(26, 31, 12, 13), YEL, YEL2, 2), fill(circle(32, 37, 2.4), INK)],
    'chest_open': [box('M8,28 L12,8 a4,4 0 0,1 4,-3 h32 a4,4 0 0,1 4,3 L56,28 Z', '#8A5527', '#7B4F2C', 3),
                   fill(' '.join(circle(x, y, 7) for x, y in ((18, 32), (32, 28), (46, 32))), YEL), fill(small_star(32, 20, 10), '#FFE08A'),
                   box(rect(8, 36, 48, 25), '#B06F30', '#7B4F2C', 3), fill(rect(15, 37, 6, 23) + ' ' + rect(43, 37, 6, 23), YEL), box(rect(26, 38, 12, 11), YEL, YEL2, 2)],
}
for name, parts in worlds.items(): write(name, 360, parts, height=120)
for name, parts in {**goals, **chests}.items(): write(name, 64, parts)

# Wo Brille (x, y, Größe) und Hut (x, y, Größe, Drehung) sitzen – in den Maßen des Tierbilds (64).
ANKER = {
    'animal_fox': ((32, 33, 1.0), (32, 18, .75, 0)),
    'animal_panda': ((32, 31, 1.0), (32, 16, .75, 0)),
    'animal_unicorn': ((32, 36, .95), (45, 19, .7, 24)),
    'animal_frog': ((32, 17, 1.35), (32, 18, .5, 0)),
    'animal_tiger': ((32, 32, 1.0), (32, 17, .75, 0)),
    'animal_penguin': ((32, 31, .9), (32, 15, .75, 0)),
    'animal_lion': ((32, 33, .9), (32, 17, .75, 0)),
    'animal_koala': ((32, 32, .95), (32, 20, .75, 0)),
    'animal_rabbit': ((32, 37, .9), (32, 24, .7, 0)),
    'animal_dolphin': ((44, 28, .8), (40, 17, .75, 12)),
    'animal_unknown': ((32, 28, .9), (32, 15, .75, 0)),
}


# --- Übersicht zum Prüfen ---
# --- Zimmer des Tiers: 360 × 270, Wand bis 186. Plätze (x, y, Breite, Höhe) wie RoomSlot in Room.kt ---
PLACES = {'wall': (0, 0, 360, 186), 'picture': (128, 18, 104, 74), 'shelf': (266, 64, 88, 140), 'bed': (6, 108, 136, 100), 'lamp': (226, 84, 36, 118),
          'rug': (90, 208, 180, 54), 'plant': (8, 206, 48, 62), 'toy': (286, 204, 66, 58)}
BOOKS = ['#D6336C', '#2C6FD1', '#F2B632', '#2FA08F', '#6C3FD1', '#F28C28']


def books(x, y, heights, start=0):
    return [fill(rect(x + 9 * i, y - h, 8, h), BOOKS[(start + i) % 6]) for i, h in enumerate(heights)]


def bead(cx, cy, rx, ry, colors):  # ineinander liegende Ringe
    return [fill(ellipse(cx, cy, rx * (1 - i / len(colors)), ry * (1 - i / len(colors))), c) for i, c in enumerate(colors)]


room = {
    'room_base': [fill(rect(0, 0, 360, 186), '#FFEFD9'), fill(rect(0, 186, 360, 84), '#D9A871'), line('M0,206 H360 M0,230 H360 M0,254 H360', '#C08F58', 1.6),
                  line('M70,188 V206 M190,188 V206 M300,188 V206 M30,206 V230 M130,206 V230 M250,206 V230 M80,230 V254 M210,230 V254 M320,230 V254 M150,254 V270 M280,254 V270', '#C08F58', 1.6)],
    'room_window': [box(rect(28, 22, 74, 66), '#BFE6FF', '#A9713F', 5), fill(circle(84, 40, 8), YEL), cloud(44, 48, .8), fill('M31,85 V74 Q50,62 68,74 Q84,64 99,72 V85 Z', '#8CCB8A'),
                    line('M65,24 V86 M30,56 H100', '#A9713F', 3.4), box(rect(22, 88, 86, 6), '#C98A4B', '#8A5A33', 1.6), fill(rect(0, 180, 360, 7), '#FFFFFF'), line('M0,187 H360', '#B98A56', 2)],
}
furniture = {
    'room_basket': ('bed', [box('M8,66 Q8,46 68,46 Q128,46 128,66 L120,92 Q68,102 16,92 Z', '#C98A4B', '#8A5A33', 2.4), box(ellipse(68, 66, 54, 14), '#F7B7CF', '#D6336C', 2),
                            fill(ellipse(68, 64, 38, 7), '#FCDCE8'), line('M14,80 Q68,96 122,80 M34,86 V94 M56,89 V97 M80,89 V97 M102,86 V94', '#8A5A33', 2)]),
    'room_bed': ('bed', [box(rect(6, 26, 11, 70), '#A9713F', '#6E4524', 2), box(rect(120, 48, 10, 48), '#A9713F', '#6E4524', 2), box(rect(16, 66, 105, 20), '#C98A4B', '#6E4524', 2),
                         box(rect(17, 52, 104, 17), W, '#9FB0DC', 1.6), box('M20,54 Q18,40 32,41 H42 Q52,41 49,54 Z', '#EAF1FF', '#9FB0DC', 1.6), box('M50,48 H120 V78 Q86,84 50,78 Z', '#5B8DEF', '#1C3AA6', 2),
                         fill(' '.join(small_star(x, y, 5) for x, y in ((64, 62), (84, 68), (104, 60))), YEL), fill(circle(11.5, 24, 6) + ' ' + circle(125, 46, 5.5), YEL)]),
    'room_ship_bed': ('bed', [line('M70,68 V6', '#7B4F2C', 4), box('M74,10 Q104,24 100,54 H74 Z', W, '#9FB0DC', 1.8), fill('M74,24 Q90,24 98,30 L100,40 H74 Z', '#E0455A'), box('M66,16 Q46,28 44,54 H66 Z', W, '#9FB0DC', 1.8),
                              fill('M70,4 H90 L84,9 L90,14 H70 Z', INK), box('M4,56 L22,64 H116 L132,54 Q128,90 106,96 H32 Q10,92 4,56 Z', '#B9713A', '#6E4524', 2.4), line('M12,74 H124 M20,86 H116', '#6E4524', 1.6),
                              box(rect(26, 57, 86, 10), '#5B8DEF', '#1C3AA6', 1.8), fill(ellipse(38, 57, 11, 5), W), *[box(circle(x, 79, 5), '#BFE6FF', YEL2, 2) for x in (44, 68, 92)]]),
    'room_round_rug': ('rug', bead(90, 27, 88, 25, ['#2C6FD1', '#EAF1FF', '#5B8DEF', '#EAF1FF'])),
    'room_rainbow_rug': ('rug', bead(90, 27, 88, 25, ['#E0455A', '#F28C28', YEL, '#4FB477', '#3FA3DB', '#8A63D2'])),
    'room_lamp': ('lamp', [fill('M6,34 L30,34 L36,112 H0 Z', '#33FFD966'), line('M18,34 V110', '#54678C', 3.4), box('M9,6 H27 L34,36 H2 Z', YEL, YEL2, 2), box(ellipse(18, 111, 13, 4.5), '#54678C', '#2F3D60', 1.6)]),
    'room_moon_lamp': ('lamp', [fill(circle(18, 26, 17.5), '#44FFE9A3'), line('M18,40 V110', '#6A5BD0', 3.4), box('M23,8 A18,18 0 1,0 33,36 A15,15 0 0,1 23,8 Z', '#FFE9A3', YEL2, 1.8), box(ellipse(18, 111, 13, 4.5), '#6A5BD0', '#3D3192', 1.6),
                                line('M28,18 V24', '#6A5BD0', 1.2), fill(small_star(28, 27, 4), YEL)]),
    'room_bookshelf': ('shelf', [box(rect(4, 6, 80, 130), '#C98A4B', '#6E4524', 2.6), fill(rect(9, 11, 70, 34) + ' ' + rect(9, 51, 70, 34) + ' ' + rect(9, 91, 70, 40), '#8A5A33'),
                                 *books(11, 45, [26, 30, 22, 28]), *books(28, 85, [28, 22, 30, 26, 24], 2), *books(11, 131, [30, 34, 28], 4),
                                 fill(circle(64, 37, 8), '#3FA3DB'), fill('M58,33 q6,-5 9,0 q-1,6 -6,5 Z', '#4FB477'), fill(rect(60, 44, 8, 2), YEL2), box(rect(46, 108, 28, 23), '#F2B632', '#B97A00', 1.6), line('M46,117 H74', '#B97A00', 1.6)]),
    'room_aquarium': ('shelf', [box(rect(6, 92, 76, 44), '#A9713F', '#6E4524', 2.4), line('M44,94 V134', '#6E4524', 2), fill(circle(38, 114, 2.4) + ' ' + circle(50, 114, 2.4), YEL), box(rect(4, 34, 80, 58), '#8FD8F2', '#3B6EA8', 2.8),
                                fill(rect(6, 36, 76, 8), '#DDF4FC'), fill('M6,90 V82 Q24,76 44,82 Q64,86 82,80 V90 Z', '#F0D08A'), weed(16, 84, 28, '#3F9A6B'), weed(74, 84, 22, '#3F9A6B'),
                                *fish(34, 60, .9, '#F28C28', '#A64B08'), *fish(58, 72, .7, '#D6336C', '#8C1656'), line(circle(54, 54, 2) + ' ' + circle(58, 48, 1.5) + ' ' + circle(24, 52, 1.8), W, 1.3)]),
    'room_sun_picture': ('picture', [box(rect(5, 5, 94, 64), '#BFE6FF', YEL2, 6), fill('M8,66 V50 Q34,34 56,50 Q78,38 96,48 V66 Z', '#6FBF73'), fill(circle(72, 26, 10), YEL),
                                     line('M72,11 V13 M58,26 H56 M88,26 H86 M62,16 l-1.5,-1.500 M83,16 l1.5,-1.500', YEL, 2.4), box(rect(24, 38, 18, 16), W, '#8A5A33', 1.4), fill('M21,39 L33,28 L45,39 Z', '#E0455A')]),
    'room_map': ('picture', [box(rect(4, 6, 96, 62), '#9AD3F0', '#8A5A33', 4), fill('M12,18 Q26,10 38,18 L32,30 L26,34 L20,26 Z M30,38 Q40,38 40,46 L34,60 L29,48 Z', '#5DBB6A'),
                             fill('M50,18 Q60,12 66,18 L62,28 H52 Z M52,32 Q64,30 68,38 L60,56 L54,44 Z', '#F2B632'), fill('M68,16 Q84,10 94,20 L88,34 L78,38 L70,28 Z M80,48 Q90,44 93,52 L86,58 Z', '#E9782A'),
                             line('M36,24 Q48,10 60,40', '#E03A4E', 1.8), fill(circle(36, 24, 2.6) + ' ' + circle(60, 40, 2.6), '#E03A4E')]),
    'room_stripes': ('wall', [fill(rect(0, 0, 360, 186), '#D6F1EC')] + [fill(' '.join(rect(x, 0, 18, 186) for x in range(0, 360, 36)), '#B8E3DA')]),
    'room_stars': ('wall', [fill(rect(0, 0, 360, 186), '#3A3F8F'), fill(' '.join(small_star(12 + 40 * i + (20 if r % 2 else 0), 16 + 30 * r, 5 if (i + r) % 3 else 8) for r in range(6) for i in range(9)), '#FFE08A')]),
    'room_flower': ('plant', [line('M24,42 V20', '#3F9A6B', 3), fill('M24,34 Q12,32 10,24 Q22,22 24,34 Z M24,38 Q36,36 38,28 Q26,26 24,38 Z', '#5DBB6A'),
                              fill(' '.join(circle(24 + 8.5 * math.cos(k * math.pi / 3), 14 + 8.5 * math.sin(k * math.pi / 3), 5) for k in range(6)), '#F06A9B'), fill(circle(24, 14, 5.4), YEL), box('M10,40 H38 L34,60 H14 Z', '#E9782A', '#A64B08', 2)]),
    'room_cactus': ('plant', [box('M17,44 V16 Q17,6 24,6 Q31,6 31,16 V44 Z', '#4FB477', '#23764A', 2), box('M17,32 H11 Q6,32 6,26 V22 Q6,18 9,18 Q12,18 12,22 V26 H17 Z M31,28 H36 V20 Q36,16 39,16 Q42,16 42,20 V28 Q42,34 36,34 H31 Z', '#4FB477', '#23764A', 1.8),
                              line('M24,14 V17 M24,23 V26 M24,32 V35', W, 1.6), fill(circle(24, 5, 4), '#F06A9B'), box('M10,42 H38 L34,60 H14 Z', '#3FA3DB', '#1C5F8A', 2)]),
    'room_ball': ('toy', [fill(ellipse(33, 53, 20, 4), '#33000000'), box(circle(33, 32, 21), W, '#8794B5', 2), fill('M33,32 L33,11 A21,21 0 0,1 51.2,21.500 Z M33,32 L51.2,42.500 A21,21 0 0,1 33,53 Z M33,32 L14.8,42.500 A21,21 0 0,1 14.8,21.500 Z', '#E03A4E'), fill(circle(33, 32, 4.500), YEL)]),
    'room_train': ('toy', [box(rect(6, 26, 24, 20), '#2C6FD1', '#1C3AA6', 2), fill(rect(11, 31, 13, 8), '#DDF4FC'), box(rect(4, 20, 28, 6), YEL, YEL2, 1.6), box(rect(30, 32, 26, 14), '#E0455A', '#8C1F30', 2), box(rect(43, 20, 8, 12), INK, '#0D1433', 1),
                           fill(circle(48, 12, 4) + ' ' + circle(56, 7, 3), '#C9D5EE'), *[box(circle(x, 49, 5.500), YEL, YEL2, 2) for x in (14, 30, 48)]]),
}
# Regenbogen, Wasserpflanzen und Fische kommen teils als Liste, teils einzeln zurück.
furniture = {n: (p, [q for d in ds for q in (d if isinstance(d, list) else [d])]) for n, (p, ds) in furniture.items()}
for name, parts in room.items(): write(name, 360, parts, height=270)
for name, (place, parts) in furniture.items(): write(name, PLACES[place][2], parts, height=PLACES[place][3])
# Familien-Glas: Innenraum x 26 bis 174, y 56 bis 206, wie in JarView.kt; die Murmeln zeichnet die App.
JAR = 'M36,34 H164 Q164,46 172,52 Q182,60 182,74 V192 Q182,212 162,212 H38 Q18,212 18,192 V74 Q18,60 28,52 Q36,46 36,34 Z'
write('jar', 200, [dict(d=JAR, fill='#2E8FD8F2', stroke='#5B8DB8', w=5), line('M34,78 V176', '#B3FFFFFF', 7), box(rect(28, 12, 144, 24), '#E0455A', '#8C1F30', 3), line('M48,18 V30 M68,18 V30 M88,18 V30 M108,18 V30 M128,18 V30 M148,18 V30', '#8C1F30', 2)], height=220)
write('jar_small', 64, [dict(d='M14,16 H50 Q56,20 56,28 V52 Q56,60 48,60 H16 Q8,60 8,52 V28 Q8,20 14,16 Z', fill='#DDF4FC', stroke='#5B8DB8', w=3), box(rect(12, 6, 40, 10), '#E0455A', '#8C1F30', 2)]
      + [fill(circle(x, y, 7), c) for x, y, c in ((18, 50, '#2C6FD1'), (32, 50, '#F2B632'), (46, 50, '#2FA08F'), (25, 38, '#F06A9B'), (39, 38, '#8A63D2'))])
write('coin', 24, [box(circle(12, 12, 10), YEL, YEL2, 2), fill(small_star(12, 12.3, 6), '#FFF0C7')])


def svg_paths(parts):
    out = []
    for p in parts:
        f, op = p.get('fill', 'none'), ''
        if len(f) == 9: f, op = '#' + f[3:], f' fill-opacity="{int(f[1:3], 16) / 255:.2f}"'
        out.append(f'<path d="{p["d"]}" fill="{f}"{op} stroke="{p.get("stroke", "none")}" stroke-width="{p.get("w", 0)}" '
                   'stroke-linecap="round" stroke-linejoin="round"/>')
    return ''.join(out)


def dressed(animal, wear, color):
    (ex, ey, es), (hx, hy, hs, hr) = ANKER[animal]
    s = f'<svg viewBox="0 0 96 96"><clipPath id="k"><circle cx="48" cy="48" r="48"/></clipPath><g clip-path="url(#k)"><rect width="96" height="96" fill="{color}"/>'
    s += ''.join(svg_paths(wear96[w]) for w in wear if w in wear96) + '</g>'
    s += '<g transform="translate(12 12) scale(1.125)">' + svg_paths(animals[animal])
    for w in wear:
        if 'glasses' in w: s += f'<g transform="translate({ex} {ey}) scale({es}) translate(-32 -32)">{svg_paths(wear64[w])}</g>'
    for w in wear:
        if w in ('wear_party_hat', 'wear_crown'):
            s += f'<g transform="translate({hx} {hy}) rotate({hr}) scale({hs}) translate(-32 -60)">{svg_paths(wear64[w])}</g>'
    return s + '</g></svg>'


if '--uebersicht' in sys.argv:
    cols = [('Ohne', []), ('Brille', ['wear_glasses']), ('Partyhut', ['wear_party_hat']), ('Wiese', ['wear_meadow']), ('Umhang', ['wear_red_cape']),
            ('Sonnenbrille', ['wear_sunglasses']), ('Krone', ['wear_crown']), ('Weltraum', ['wear_space']), ('Sternen-Umhang', ['wear_star_cape']),
            ('Alles 1', ['wear_meadow', 'wear_red_cape', 'wear_glasses', 'wear_party_hat']),
            ('Alles 2', ['wear_space', 'wear_star_cape', 'wear_sunglasses', 'wear_crown'])]
    colors = dict(zip(animals, ['#FFE6D3', '#DCE6FB', '#F6E3F9', '#D6F5E3', '#FFE6CC', '#DCE9F7', '#FFF0C7', '#E6E9F0', '#FCE4EE', '#D8ECFF', '#FFF0C7']))
    rows = '<tr>' + ''.join(f'<th>{t}</th>' for t, _ in cols) + '</tr>'
    for a in animals: rows += '<tr>' + ''.join(f'<td>{dressed(a, w, colors[a])}</td>' for _, w in cols) + '</tr>'
    with open(sys.argv[sys.argv.index('--uebersicht') + 1], 'w') as f:
        f.write('<!DOCTYPE html><meta charset="utf-8"><style>body{margin:16px;background:#EEF4FF;font:bold 15px sans-serif;color:#1B2559}'
                'svg{width:116px;display:block}td{padding:5px}</style><table>' + rows + '</table>')


def scene(world, goal, field, animal, wear, color):
    """Eine Welt mit Weg, Truhe, Ziel und Tier auf [field] – dieselben Maße wie später in der App."""
    x = lambda k: 24 + 25 * k
    s = f'<svg viewBox="0 0 360 120" class="welt">{svg_paths(worlds[world])}<g transform="translate(290 34) scale(1.09)">{svg_paths(goals[goal])}</g>'
    for k in range(10):
        if k == 5:
            s += f'<g transform="translate({x(k) - 13} 82) scale(.41)">{svg_paths(chests["chest_open" if field >= 5 else "chest_closed"])}</g>'
        elif k == 0:
            s += svg_paths([fill(circle(x(k), 100, 5), PATH2)])
        elif k <= field:
            s += svg_paths([box(circle(x(k), 100, 8), '#17915B', W, 2), line(f'M{x(k) - 3.4},100.4 l2.4,2.6 l4.6,-5', W, 2)])
        else:
            s += svg_paths([box(circle(x(k), 100, 8), W, '#8A6D3B', 2)])
    return s + f'<svg x="{x(field) - 21}" y="52" width="42" height="42"><circle cx="21" cy="21" r="21" fill="#FFFFFF"/><svg x="2" y="2" width="38" height="38">{dressed(animal, wear, color)}</svg></svg></svg>'


if '--welten' in sys.argv:
    rows = ''
    for world, goal, title, sticker in [('world_forest', 'goal_treehouse', 'Multiplizieren: Wald', 'Baumhaus'),
                                        ('world_station', 'goal_train', 'Uhrzeit: Bahnhof', 'Zug'), ('world_market', 'goal_stand', 'Euro und Cent: Markt', 'Marktstand'),
                                        ('world_farm', 'goal_tractor', 'Plus und Minus bis 20: Bauernhof', 'Traktor'), ('world_island', 'goal_ship', 'Dividieren: Pirateninsel', 'Schatzschiff'),
                                        ('world_ocean', 'goal_submarine', 'Plus und Minus bis 100: Unterwasser', 'U-Boot'), ('world_building', 'goal_crane', 'Meter und Zentimeter: Baustelle', 'Kran'),
                                        ('world_space', 'goal_rocket', 'Plus und Minus bis 1000: Weltraum', 'Rakete'), ('world_pizzeria', 'goal_oven', 'Brüche: Pizzeria', 'Pizzaofen'),
                                        ('world_jungle', 'goal_croc', 'Zahlen vergleichen: Dschungel', 'Krokodil'),
                                        ('world_garden', 'goal_butterfly', 'Verdoppeln und Halbieren: Blumengarten', 'Schmetterling'),
                                        ('world_fair', 'goal_wheel', 'Teilen mit Rest: Jahrmarkt', 'Riesenrad'),
                                        ('world_dino', 'goal_dino', 'Zahlen bis 1 Million: Dinosaurierland', 'Dinosaurier'),
                                        ('world_winter', 'goal_snowman', 'Schriftlich multiplizieren: Winterland', 'Schneemann'),
                                        ('world_knights', 'goal_castle', 'Schriftlich dividieren: Ritterland', 'Burg'),
                                        ('world_zoo', 'goal_elephant', 'Gewichte: Zoo', 'Elefant'),
                                        ('world_playroom', 'goal_teddy', 'Formen: Kinderzimmer', 'Teddybär'),
                                        ('world_party', 'goal_cake', 'Kalender: Geburtstagsfest', 'Torte'),
                                        ('world_rome', 'goal_colosseum', 'Römische Zahlen: Altes Rom', 'Kolosseum'),
                                        ('world_skate', 'goal_skateboard', 'Winkel: Skatepark', 'Skateboard'),
                                        ('world_detective', 'goal_safe', 'Gleichungen: Detektivstadt', 'Tresor'),
                                        ('world_stadium', 'goal_cup', 'Daten und Zufall: Stadion', 'Pokal'),
                                        ('world_harbor', 'goal_lighthouse', 'Normale und Parallele: Hafen', 'Leuchtturm'), ('world_airport', 'goal_plane', 'Längenmaße: Flughafen', 'Flugzeug'),
                                        ('world_robots', 'goal_robot', 'Dezimalzahlen: Roboterfabrik', 'Roboter'), ('world_stage', 'goal_guitar', 'Rechnen mit Dezimalzahlen: Konzert', 'Gitarre'),
                                        ('world_camp', 'goal_tent', 'Umfang und Fläche: Zeltplatz', 'Zelt'), ('world_cinema', 'goal_popcorn', 'Prozentrechnen: Kino', 'Popcorn'),
                                        ('world_arctic', 'goal_igloo', 'Negative Zahlen: Arktis', 'Iglu'), ('world_egypt', 'goal_pyramid', 'Satz des Pythagoras: Ägypten', 'Pyramide'),
                                        ('world_race', 'goal_racecar', 'Teilbarkeit: Rennstrecke', 'Rennauto'),
                                        ('world_lab', 'goal_microscope', 'Potenzen: Labor', 'Mikroskop'),
                                        ('world_pool', 'goal_slide', 'Volumen: Schwimmbad', 'Wasserrutsche'),
                                        ('world_city', 'goal_scooter', 'Mathe im Alltag: Stadt', 'E-Scooter'), ('world_chocolate', 'goal_chocolate', 'Rechnen mit Brüchen: Schokofabrik', 'Schokolade'), ('world_icecream', 'goal_sundae', 'Gemischte Zahlen: Eisdiele', 'Eisbecher'), ('world_mountains', 'goal_compass', 'Verhältnisse und Maßstab: Berge', 'Kompass'), ('world_biketour', 'goal_bike', 'Kreis: Radtour', 'Fahrrad'), ('world_festival', 'goal_drums', 'Zylinder: Festival', 'Schlagzeug')]:
        views = [(0, 'animal_fox', [], '#FFE6D3'), (4, 'animal_penguin', ['wear_party_hat', 'wear_glasses'], '#DCE9F7'),
                 (10, 'animal_frog', ['wear_meadow', 'wear_red_cape', 'wear_crown'], '#D6F5E3')]
        rows += f'<h2>{title}</h2><div class="reihe">' + ''.join(f'<div>{scene(world, goal, *v)}</div>' for v in views)
        rows += ''.join(f'<div class="sticker" style="opacity:{o}"><svg viewBox="-10 -10 84 84">{svg_paths([fill(circle(32, 32, 41), W), fill(circle(32, 32, 38), "#FFF0C7")])}'
                        f'<g transform="translate(6 5) scale(.8)">{svg_paths(goals[goal])}</g></svg>{sticker}</div>' for o in (1, .35)) + '</div>'
    with open(sys.argv[sys.argv.index('--welten') + 1], 'w') as f:
        f.write('<!DOCTYPE html><meta charset="utf-8"><style>body{margin:20px;background:#EEF4FF;font:bold 16px sans-serif;color:#1B2559}h2{margin:14px 0 8px}'
                '.reihe{display:flex;gap:14px;align-items:center}.welt{width:480px;border-radius:20px;display:block}.sticker{width:110px;text-align:center}</style>' + rows)


def furnished(names, animal, wear, color):
    s = '<svg viewBox="0 0 360 270" class="zimmer">' + svg_paths(room['room_base'])
    for place in PLACES:
        for n in names:
            if furniture[n][0] == place: s += f'<g transform="translate{PLACES[place][:2]}">{svg_paths(furniture[n][1])}</g>'
        if place == 'wall': s += svg_paths(room['room_window'])
    return s + f'<svg x="135" y="150" width="90" height="90">{dressed(animal, wear, color)}</svg></svg>'


if '--zimmer' in sys.argv:
    first = ['room_basket', 'room_round_rug', 'room_lamp', 'room_bookshelf', 'room_sun_picture', 'room_stripes', 'room_flower', 'room_ball']
    second = ['room_ship_bed', 'room_rainbow_rug', 'room_moon_lamp', 'room_aquarium', 'room_map', 'room_stars', 'room_cactus', 'room_train']
    third = ['room_bed', 'room_round_rug', 'room_aquarium']
    rows = furnished([], 'animal_fox', [], '#FFE6D3') + furnished(first, 'animal_penguin', ['wear_party_hat'], '#DCE9F7') + furnished(second, 'animal_frog', ['wear_crown'], '#D6F5E3') + furnished(third, 'animal_panda', [], '#DCE6FB')
    with open(sys.argv[sys.argv.index('--zimmer') + 1], 'w') as f:
        f.write('<!DOCTYPE html><meta charset="utf-8"><style>body{margin:12px;background:#EEF4FF}.zimmer{width:620px;border-radius:24px;margin:6px}</style>' + rows)

# --- Monster: jede schwierige Aufgabe ist eines. Wild schaut es grimmig, zahm lacht es. ---
def heart(x, y, k): return f'M{x},{y + 7 * k:.1f} C{x - 12 * k:.1f},{y - 1 * k:.1f} {x - 6 * k:.1f},{y - 9 * k:.1f} {x},{y - 3 * k:.1f} C{x + 6 * k:.1f},{y - 9 * k:.1f} {x + 12 * k:.1f},{y - 1 * k:.1f} {x},{y + 7 * k:.1f} Z'


def ring(cx, cy, r1, r2, n):  # Zacken rundherum
    return poly([(cx + (r1 if i % 2 else r2) * math.cos(math.pi * i / n), cy + (r1 if i % 2 else r2) * math.sin(math.pi * i / n)) for i in range(2 * n)])


EGG = 'M32,12 C48,12 54,28 54,40 C54,54 46,58 32,58 C18,58 10,54 10,40 C10,28 16,12 32,12 Z'
MONSTERS = {  # Name: (Farbe, dunkel, Körper, Augen, Mund-Höhe, hinter dem Körper, auf dem Körper)
    'blubb': ('#6CCB5F', '#2F8F4E', EGG, [(32, 31, 10)], 48, [line('M24,16 L19,6 M40,16 L45,6', '#2F8F4E', 2.6), fill(circle(19, 6, 3.6) + ' ' + circle(45, 6, 3.6), YEL)], []),
    'zottel': ('#9B7BE0', '#5E3FB0', 'M32,12 C46,12 52,24 52,36 L56,44 L50,46 L52,56 L44,52 L40,60 L32,54 L24,60 L20,52 L12,56 L14,46 L8,44 L12,36 C12,24 18,12 32,12 Z', [(24, 31, 7), (40, 31, 7)], 45,
               [fill('M18,20 Q8,14 12,4 Q18,12 26,14 Z M46,20 Q56,14 52,4 Q46,12 38,14 Z', '#F2D9A0')], []),
    'zacki': ('#F59042', '#B95413', ring(32, 35, 20, 27, 12), [(20, 33, 5), (32, 27, 6), (44, 33, 5)], 45, [], []),
    'flauschi': ('#F79AC0', '#C44B83', ' '.join(circle(32 + 14 * math.cos(k * math.pi / 4), 37 + 13 * math.sin(k * math.pi / 4), 10.5) for k in range(8)) + ' ' + circle(32, 37, 16), [(25, 34, 6), (39, 34, 6)], 47,
                 [fill('M17,24 Q10,4 20,5 Q28,10 27,22 Z M47,24 Q54,4 44,5 Q36,10 37,22 Z', '#C44B83')], []),
    'knubbel': ('#5BA8F0', '#2468B0', circle(32, 36, 23), [(32, 31, 11)], 50, [fill('M20,18 L16,5 L28,14 Z M44,18 L48,5 L36,14 Z', '#F2D9A0'), fill(ellipse(22, 59, 7, 3.5) + ' ' + ellipse(42, 59, 7, 3.5), '#2468B0')], []),
    'glupschi': ('#C3D94E', '#7C9120', 'M32,26 C48,26 56,38 56,48 C56,57 46,59 32,59 C18,59 8,57 8,48 C8,38 16,26 32,26 Z', [(20, 14, 9), (44, 14, 9)], 45, [line('M24,34 L20,18 M40,34 L44,18', '#7C9120', 6)], []),
    'grummel': ('#46B8A8', '#1E7468', 'M18,14 H46 Q54,14 54,22 V50 Q54,58 46,58 H18 Q10,58 10,50 V22 Q10,14 18,14 Z', [(23, 31, 7), (41, 31, 7)], 46, [fill(rect(5, 32, 8, 12) + ' ' + rect(51, 32, 8, 12), '#1E7468')], [line('M22,14 V20 M32,14 V21 M42,14 V20', '#1E7468', 2.6)]),
    'kicher': ('#FFD34D', '#C08A00', 'M32,8 C42,8 44,24 50,36 C56,50 50,58 32,58 C14,58 8,50 14,36 C20,24 22,8 32,8 Z', [(25, 31, 6.5), (39, 31, 6.5)], 46, [], [line('M27,13 Q32,16 37,13', '#C08A00', 2.2)]),
    'tupfi': ('#EE6A6A', '#A92F3C', circle(32, 36, 23), [(24, 32, 7), (40, 32, 7)], 48, [line('M32,14 Q32,4 40,5', '#A92F3C', 2.8)], [fill(' '.join(circle(x, y, r) for x, y, r in ((32, 19, 3), (14, 40, 2.6), (50, 40, 2.6), (20, 51, 2.4), (44, 51, 2.4))), '#FFD7D7')]),
    'wackel': ('#5CCBE8', '#1F7F9E', 'M32,12 C50,12 54,26 54,40 V58 Q49,50 43,58 Q37,50 32,58 Q27,50 21,58 Q15,50 10,58 V40 C10,26 14,12 32,12 Z', [(20, 31, 5), (32, 26, 6), (44, 31, 5)], 43, [], []),
}


def monster(name, tame):
    c, dark, body, eyes, my, behind, on = MONSTERS[name]
    parts = behind + ([fill(body, c)] if name == 'flauschi' else [box(body, c, dark, 2.2)]) + on
    for x, y, r in eyes:
        parts += [box(circle(x, y, r), W, dark, 1.4), fill(circle(x, y + (0 if tame else r * .15), r * .52), INK), fill(circle(x + r * .2, y - r * .2, r * .18), W)]
        if not tame:  # Augenlid, innen tiefer: grimmig
            tilt = 0 if len(eyes) == 1 or abs(x - 32) < 1 else (.35 if x < 32 else -.35)
            parts.append(line(f'M{x - r:.1f},{y - r * (.75 + tilt):.1f} L{x + r:.1f},{y - r * (.75 - tilt):.1f}', dark, 3.2))
    if tame:
        return parts + [box(f'M23,{my - 2} Q32,{my + 1} 41,{my - 2} Q39,{my + 7} 32,{my + 7} Q25,{my + 7} 23,{my - 2} Z', '#7A1F3D', dark, 1.2), fill(f'M27.500,{my + 5} Q32,{my + 1.5} 36.500,{my + 5} Q32,{my + 8} 27.500,{my + 5} Z', '#FF8FA8'),
                        fill(ellipse(16.5, my - 4, 3.4, 2.2) + ' ' + ellipse(47.5, my - 4, 3.4, 2.2), '#66FF5C7A')]
    return parts + [line(f'M23,{my + 3} L27,{my} L32,{my + 3} L37,{my} L41,{my + 3}', INK, 2.4), fill(f'M25.500,{my + 1} L27,{my - 3.5} L29,{my + 1.200} Z M35,{my + 1.200} L37,{my - 3.5} L38.500,{my + 1} Z', W)]


for name in MONSTERS:
    write(f'monster_{name}', 64, monster(name, True))
    write(f'monster_{name}_wild', 64, monster(name, False))
write('heart_on', 24, [box(heart(12, 12.5, 1.05), '#E8385C', '#A51C3C', 1.4)])
write('heart_off', 24, [box(heart(12, 12.5, 1.05), '#EEF2FC', '#9FB0DC', 1.4)])

if '--monster' in sys.argv:
    with open(sys.argv[sys.argv.index('--monster') + 1], 'w') as f:
        f.write('<!DOCTYPE html><meta charset="utf-8"><style>body{margin:12px;background:#fff}svg{width:150px;margin:6px}</style>' + '<br>'.join(
            ''.join(f'<svg viewBox="0 0 64 64">{svg_paths(monster(n, t))}</svg>' for n in MONSTERS) for t in (False, True)) + f'<br><svg viewBox="0 0 24 24">{svg_paths([box(heart(12, 12.5, 1.05), "#E8385C", "#A51C3C", 1.4)])}</svg>')

# --- Ränge: Abzeichen mit 1 bis 4 Winkeln, damit man sie auch ohne Farbe unterscheidet; Diamant ist ein Edelstein ---
def medal(c, light, dark, n):
    top = 32 - 4 * (n - 1)
    return [box('M32,3 L57,17 V47 L32,61 L7,47 V17 Z', c, dark, 3), fill('M32,8.500 L52,20 V32 L12,32 V20 Z', light)] + [line(f'M20,{top + 8 * i + 4:.1f} L32,{top + 8 * i - 4:.1f} L44,{top + 8 * i + 4:.1f}', dark, 4.4) for i in range(n)]


ranks = {
    'rank_bronze': medal('#CC8449', '#E3A673', '#74421D', 1), 'rank_silver': medal('#BCC6D8', '#DDE4EF', '#56627A', 2),
    'rank_gold': medal('#F9BE2E', '#FFDC7A', '#8F5D00', 3), 'rank_platinum': medal('#6CC7C0', '#A9E4DF', '#1F625E', 4),
    'rank_diamond': [box('M17,8 H47 L61,25 L32,59 L3,25 Z', '#57AEFF', '#1D4FA8', 3), fill('M17,9.500 H47 L43,25 H21 Z', '#CBE8FF'), fill('M21,25 H43 L32,56 Z', '#8CCBFF'), line('M5,25 H59 M17,9 L21,25 L32,57 L43,25 L47,9 M21,25 L32,9 L43,25', '#1D4FA8', 1.8)],
}
for name, parts in ranks.items(): write(name, 64, parts)

if '--raenge' in sys.argv:
    with open(sys.argv[sys.argv.index('--raenge') + 1], 'w') as f:
        f.write('<!DOCTYPE html><style>body{margin:12px;background:#fff}svg{width:150px;margin:8px}</style>' + ''.join(f'<svg viewBox="0 0 64 64">{svg_paths(p)}</svg>' for p in ranks.values()))

# --- Schatzkarte der Woche: 360 × 220; Felder und Wege wie in TreasureView.kt, dort werden sie auch gezeichnet ---
MAP_STATIONS = [(42, 186), (112, 176), (182, 190), (246, 158), (190, 112), (288, 84)]
MAP_BENDS = [(78, 164), (148, 196), (226, 188), (222, 124), (232, 76)]


def treasure_map(sea, wave, land, edge, decor):
    coast = 'M22,186 Q18,160 48,150 Q70,142 74,112 Q80,70 124,62 Q150,56 172,40 Q214,18 262,30 Q318,36 334,76 Q346,112 316,136 Q296,150 294,176 Q280,206 226,206 Q190,214 150,206 Q90,212 58,206 Q26,206 22,186 Z'
    waves = ' '.join(f'M{x},{y} q5,-5 10,0 q5,5 10,0' for x, y in ((14, 30), (44, 64), (16, 104), (92, 24), (318, 170), (330, 200), (306, 14), (24, 138)))
    return [fill(rect(0, 0, 360, 220), sea), line(waves, wave, 2.4), line(coast, '#D7F0FA', 12), box(coast, land, edge, 3)] + decor


def snow_hill(x, y, w, h): return [fill(f'M{x},{y} L{x + w / 2},{y - h} L{x + w},{y} Z', '#8FA6C6'), fill(f'M{x + w * .3},{y - h * .6} L{x + w / 2},{y - h} L{x + w * .7},{y - h * .6} L{x + w * .58},{y - h * .48} L{x + w / 2},{y - h * .58} L{x + w * .4},{y - h * .46} Z', W)]


treasure_maps = {
    'map_palm': treasure_map('#8FD3EE', '#5FB4DA', '#F5DFA6', '#C9A25A',
        [fill('M96,120 Q100,82 136,78 Q168,72 170,96 Q160,128 124,136 Q98,138 96,120 Z', '#A9D98B'), fill('M226,52 Q250,38 262,52 Q256,64 236,64 Z', '#A9D98B')]
        + palm(112, 128, .9) + palm(138, 118, 1.0) + palm(158, 72, .7) + palm(276, 192, .55)),
    'map_volcano': treasure_map('#7CC4DC', '#4E9FBE', '#DDC7A0', '#8A6A45',
        [fill('M84,142 L120,80 Q132,74 144,80 L176,142 Z', '#8C6A5A'), fill('M116,87 Q132,76 148,87 L156,102 L146,98 L140,116 L132,100 L124,110 L118,99 L108,101 Z', '#F2672E'), fill(ellipse(132, 82, 13, 4), YEL)]
        + [fill(' '.join([circle(134, 62, 7), circle(144, 54, 9), circle(156, 47, 7)]), '#CCFFFFFF')] + palm(92, 158, .5) + palm(212, 72, .6) + [fill(ellipse(262, 190, 8, 5) + ' ' + ellipse(274, 193, 5, 3.500), '#8C6A5A')]),
    'map_snow': treasure_map('#A9D6F0', '#7DB9DE', '#E1ECF8', '#8FAED0',
        snow_hill(88, 140, 60, 64) + snow_hill(126, 142, 48, 44) + snow_fir(214, 78, .7) + snow_fir(170, 82, .55) + snow_fir(268, 194, .55) + snow_fir(92, 160, .5)),
}
treasure_maps = {n: [q for d in ds for q in (d if isinstance(d, list) else [d])] for n, ds in treasure_maps.items()}
for name, parts in treasure_maps.items(): write(name, 360, parts, height=220)
write('map_small', 64, [box('M6,14 L24,8 L40,14 L58,8 V50 L40,56 L24,50 L6,56 Z', '#F5DFA6', '#8A6A45', 3), line('M24,9 V49 M40,15 V55', '#C9A25A', 2), dict(d='M13,44 Q20,30 29,36 Q36,41 40,32', stroke='#8A6A45', w=3), line('M44,20 L52,29 M52,20 L44,29', '#D92D3A', 4)])

if '--karten' in sys.argv:
    def map_scene(parts, step):
        s = f'<svg viewBox="0 0 360 220">{svg_paths(parts)}'
        for i, (bx, by) in enumerate(MAP_BENDS):
            (x1, y1), (x2, y2) = MAP_STATIONS[i], MAP_STATIONS[i + 1]
            s += f'<path d="M{x1},{y1} Q{bx},{by} {x2},{y2}" fill="none" stroke="{"#D92D3A" if i < step else "#8A6D3B"}" stroke-width="3.5" stroke-dasharray="7 6" stroke-linecap="round"/>'
        for i, (x, y) in enumerate(MAP_STATIONS[1:5], 1): s += f'<circle cx="{x}" cy="{y}" r="9" fill="{"#2F9E5B" if i <= step else W}" stroke="#8A6D3B" stroke-width="2"/>'
        x, y = MAP_STATIONS[5]
        s += f'<g transform="translate({x - 23} {y - 32}) scale(.72)">{svg_paths(chests["chest_open" if step == 5 else "chest_closed"])}</g>'
        x, y = MAP_STATIONS[step]
        return s + f'<circle cx="{x}" cy="{y - 24 - (26 if step == 5 else 0)}" r="22" fill="#F28C28" fill-opacity=".7"/></svg>'
    with open(sys.argv[sys.argv.index('--karten') + 1], 'w') as f:
        f.write('<!DOCTYPE html><style>body{margin:8px;background:#fff}svg{width:440px;margin:4px}</style>' + ''.join(map_scene(p, st) for p in treasure_maps.values() for st in (0, 4, 5)))

# --- Das Tier wächst: Decke, Medaille und Kranz über dem Kreis (96 × 96) ---
def leaf(a, r, k, c, edge):  # Blatt auf dem Kreis um (48, 48), Winkel in Grad ab unten
    t = math.radians(a)
    x, y = 48 + r * math.sin(t), 48 + r * math.cos(t)
    ux, uy = (math.cos(t), -math.sin(t)) if a > 0 else (-math.cos(t), math.sin(t))
    nx, ny = -uy * k * 3.6, ux * k * 3.6
    at = lambda q: (x + ux * k * q, y + uy * k * q)
    (x1, y1), (x2, y2) = at(-7), at(7)
    return box(f'M{x1:.1f},{y1:.1f} Q{x + nx * 1.5:.1f},{y + ny * 1.5:.1f} {x2:.1f},{y2:.1f} Q{x - nx * 1.5:.1f},{y - ny * 1.5:.1f} {x1:.1f},{y1:.1f} Z', c, edge, 1.4)


growth = {
    'growth_baby': [box('M5,68 Q26,60 48,70 Q70,60 91,68 Q82,95 48,95 Q14,95 5,68 Z', '#BFEBE2', '#2FA08F', 2.4), line('M48,71 Q44,82 47,93', '#2FA08F', 2),
                    fill(' '.join(small_star(x, y, 4) for x, y in ((22, 75), (34, 86), (64, 84), (76, 74))), W)],
    'growth_strong': [box('M66,60 L74,60 L80,74 L72,76 Z M90,60 L82,60 L76,74 L84,76 Z', '#D92D3A', '#8C1F30', 1.4), box(circle(78, 81, 12.500), YEL, '#8F5D00', 2.2), fill(small_star(78, 81.400, 8), W)],
    'growth_hero': [leaf(s * a, 43, 1.15, '#F9BE2E', '#8F5D00') for a in (102, 84, 66, 48, 30) for s in (-1, 1)] + [dict(d=small_star(48, 87, 10), fill='#D92D3A', stroke=W, w=2)],
}
for name, parts in growth.items(): write(name, 96, parts)

if '--wachsen' in sys.argv:
    sizes = (.54, .65, .75, .75, .75)
    fronts = ('growth_baby', None, None, 'growth_strong', 'growth_hero')
    html = '<!DOCTYPE html><style>body{margin:8px;background:#EEF4FF}svg{width:112px;margin:4px;overflow:visible}</style>'
    for animal in animals:
        for px in (112, 48):
            for k, front in zip(sizes, fronts):
                html += f'<svg style="width:{px}px" viewBox="0 0 96 96"><circle cx="48" cy="48" r="48" fill="#DCE9F7"/><g transform="translate({48 - 48 * k} {48 - 48 * k}) scale({k * 1.5})">{svg_paths(animals[animal])}</g>{svg_paths(growth[front]) if front else ""}</svg>'
        if list(animals).index(animal) % 2: html += '<br>'
    with open(sys.argv[sys.argv.index('--wachsen') + 1], 'w') as f: f.write(html)

print('geschrieben:', len(growth) + len(treasure_maps) + 1 + len(ranks) + 5 + len(icons) + 1 + len(animals) + len(wear64) + len(wear96) + len(worlds) + len(goals) + len(chests) + len(room) + len(furniture) + 2 * len(MONSTERS) + 2 + 3, 'Bilder')
