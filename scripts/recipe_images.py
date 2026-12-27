#!/usr/bin/env python3
"""Draws the recipes of the plugins as small pictures for the docs.

Shape and ingredients come from the Java code, so a picture is never wrong. All icons are drawn here, none is taken
from Minecraft. Run it after a recipe has changed: python3 scripts/recipe_images.py
"""

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SPACE = ROOT / "other/minecraft-cyberente-space"
JAVA = "src/main/java/de/datenente/cyberente"

SLOT = 56
GAP = 6
STEP = SLOT + GAP
PAD = 16
LINE = 20

NAMES = {
    "GLASS": "Glas", "IRON_BLOCK": "Eisenblock", "ENDER_PEARL": "Enderperle", "DIAMOND": "Diamant (einzeln)",
    "REDSTONE_BLOCK": "Redstoneblock", "AMETHYST_SHARD": "Amethystscherbe", "IRON_INGOT": "Eisenbarren",
    "LEATHER": "Leder", "SUGAR": "Zucker", "POTION": "Wasserflasche", "BREAD": "Brot", "APPLE": "Apfel",
    "halfBread": "half bread", "quarterBread": "quarter bread", "X": "Zutat je Modell",
    "WHITE_WOOL": "Weiße Wolle", "crystal": "Mondkristall", "armor": "Netherit-Teil", "extra": "Zutat je Teil",
}


def block(top, left, right):
    return (f'<path d="M24 6 42 15 24 24 6 15Z" fill="{top}"/><path d="M6 15 24 24V43L6 34Z" fill="{left}"/>'
            f'<path d="M42 15 24 24V43L42 34Z" fill="{right}"/>')


def ingot(light, dark):
    return (f'<path d="M12 20 36 14 44 27 20 34Z" fill="{light}"/><path d="M12 20 20 34V40L6 28Z" fill="{dark}"/>'
            f'<path d="M20 34 44 27V33L20 40Z" fill="{dark}"/>')


def bread(width, extra=""):
    return (f'<rect x="{24 - width / 2}" y="15" width="{width}" height="20" rx="9" fill="#b9772f"/>'
            f'<rect x="{26 - width / 2}" y="17" width="{width - 4}" height="8" rx="4" fill="#e0a551"/>{extra}')


ICONS = {
    "GLASS": '<rect x="7" y="7" width="34" height="34" rx="2" fill="#d8f1f8" fill-opacity=".45" stroke="#eafaff" '
             'stroke-width="3"/><path d="M13 25 25 13M14 33 33 14" stroke="#fff" stroke-width="3"/>',
    "IRON_BLOCK": block("#f4f4f4", "#c9c9c9", "#aeaeae"),
    "REDSTONE_BLOCK": block("#ff4a32", "#c21a0b", "#960f05"),
    "ENDER_PEARL": '<circle cx="24" cy="24" r="16" fill="#0f5f55"/><circle cx="24" cy="24" r="10" fill="#2ba58f"/>'
                   '<circle cx="19" cy="18" r="4" fill="#a7f0df"/>',
    "DIAMOND": '<path d="M14 9H34L43 20 24 42 5 20Z" fill="#35c9c0"/><path d="M14 9H34L30 20H18Z" fill="#a9fff6"/>'
               '<path d="M18 20H30L24 42Z" fill="#6fece2"/>',
    "AMETHYST_SHARD": '<path d="M30 5 38 16 22 43 11 34Z" fill="#8e5fd6"/><path d="M30 5 22 43 11 34Z" fill="#c9a5ff"/>',
    "IRON_INGOT": ingot("#f1f1f1", "#a8a8a8"),
    "LEATHER": '<path d="M10 8 20 12H28L38 8 42 18 36 24 40 38 28 41H20L8 38 12 24 6 18Z" fill="#b0592c"/>',
    "SUGAR": '<path d="M6 36 16 22 24 13 33 23 42 36Z" fill="#fff"/><path d="M6 36H42L33 30H16Z" fill="#cfd8dd"/>',
    "POTION": '<path d="M20 8H28V18L38 32A9 9 0 0 1 31 42H17A9 9 0 0 1 10 32L20 18Z" fill="#cfe6ee"/>'
              '<path d="M14 28H34L37 33A7 7 0 0 1 31 40H17A7 7 0 0 1 11 33Z" fill="#3b6fe0"/>'
              '<rect x="18" y="5" width="12" height="5" fill="#8a5a33"/>',
    "APPLE": '<path d="M24 15C34 8 43 16 40 28 37 40 29 43 24 40 19 43 11 40 8 28 5 16 14 8 24 15Z" fill="#df2a26"/>'
             '<path d="M23 15 26 5" stroke="#6b3f1f" stroke-width="3"/><ellipse cx="16" cy="22" rx="3" ry="5" fill="#ff8b83"/>',
    "BREAD": bread(38),
    "halfBread": bread(26),
    "quarterBread": bread(16),
    "X": '<text x="24" y="35" font-size="32" font-weight="bold" fill="#ffd45e" text-anchor="middle">X</text>',
    "WHITE_WOOL": block("#ffffff", "#dfe3e6", "#c6ccd1"),
    "crystal": '<path d="M24 4 34 16 30 42H18L14 16Z" fill="#7fd8ff"/><path d="M24 4 24 42H18L14 16Z" fill="#c9f1ff"/>',
    "armor": '<path d="M10 10H18L24 14 30 10H38L44 20 37 24V42H11V24L4 20Z" fill="#4a4046"/><path d="M11 24H37V28H11Z" '
             'fill="#6d5f66"/>',
    "extra": '<text x="24" y="35" font-size="32" font-weight="bold" fill="#ffd45e" text-anchor="middle">X</text>',
    "suit": '<path d="M10 14H18L24 17 30 14H38L44 23 37 27V43H11V27L4 23Z" fill="#f2f5f8"/><path d="M4 21 11 25 9 28 3 '
            '25ZM44 21 37 25 39 28 45 25Z" fill="#f07c1e"/><rect x="18" y="26" width="12" height="9" fill="#2c313a"/>'
            '<rect x="21" y="28" width="6" height="5" fill="#3ee0f0"/><circle cx="24" cy="9" r="7" fill="#f6b73c" '
            'stroke="#f2f5f8" stroke-width="3"/>',
    "ufo": '<path d="M14 23A10 11 0 0 1 34 23Z" fill="#a9ecff"/><ellipse cx="24" cy="27" rx="21" ry="8" fill="#b9c2cc"/>'
           '<ellipse cx="24" cy="25" rx="21" ry="6" fill="#e5ebf0"/><circle cx="10" cy="29" r="2" fill="#ffd45e"/>'
           '<circle cx="24" cy="32" r="2" fill="#ffd45e"/><circle cx="38" cy="29" r="2" fill="#ffd45e"/>',
    "moon_laser": '<rect x="12" y="30" width="24" height="12" fill="#6e7780"/><path d="M19 30 30 12 37 16 28 30Z" '
                  'fill="#c3ccd4"/><path d="M34 13 44 3" stroke="#ff4a5c" stroke-width="4"/>',
    "car": '<path d="M5 28 10 26 16 16H32L39 26 44 28V36H5Z" fill="#e53a35"/><path d="M14 26 18 19H23V26ZM26 19H31L35 '
           '26H26Z" fill="#bfeaff"/><circle cx="14" cy="36" r="5" fill="#22262b"/><circle cx="35" cy="36" r="5" fill="#22262b"/>',
    "half_bread": bread(26),
    "quarter_bread": bread(16),
    "rett_bread": bread(38, '<rect x="21" y="16" width="6" height="18" fill="#e53a35"/><rect x="15" y="22" width="18" '
                            'height="6" fill="#e53a35"/>'),
    "drill_bread": bread(30, '<path d="M37 15 46 25 37 35Z" fill="#a9b2ba"/>'),
    "bire_bread": bread(38, '<circle cx="24" cy="25" r="6" fill="#df2a26"/>'),
    "cola_potion": '<path d="M20 8H28V18L33 26V42H15V26L20 18Z" fill="#4a1f10"/><rect x="15" y="28" width="18" height="8" '
                   'fill="#e53a35"/><rect x="19" y="5" width="10" height="5" fill="#e53a35"/>',
}


def recipes(file):
    """All recipes of a Java file: key, rows of the grid and what the letters mean."""
    text = file.read_text(encoding="utf-8")
    for part in text.split("CustomShapedRecipe.of()")[1:]:
        key = re.search(r'\.key\("(\w+)"', part).group(1).rstrip("_")
        rows = re.findall(r'"([^"]{3})"', re.search(r"\.shape\(([^)]*)\)", part).group(1))
        ingredients = {}
        for letter, value in re.findall(r"\.ingredient\(\s*'(.)',\s*([\w.]+(?:\(Material\.\w+)?)", part):
            material = re.search(r"Material\.(\w+)", value)
            ingredients[letter] = material.group(1) if material else ("X" if "model" in value else value)
        yield key, rows, ingredients


def suit(file):
    """The parts of the space suit share one shape, made in a loop."""
    text = file.read_text(encoding="utf-8")
    rows = re.findall(r'"([^"]{3})"', re.search(r"\.shape\(([^)]*)\)", text).group(1))
    values = dict(re.findall(r"\.setIngredient\('(.)', ([^;]*)\);", text))
    meaning = {"Material.WHITE_WOOL": "WHITE_WOOL", "piece.extra()": "extra", "piece.armor()": "armor"}
    return rows, {letter: meaning.get(value, "crystal") for letter, value in values.items()}


def picture(key, title, rows, ingredients):
    used = [ingredients[letter] for letter in dict.fromkeys("".join(rows)) if letter != " "]
    grid = 3 * STEP - GAP
    width = PAD * 2 + grid + 60 + SLOT + 250
    height = PAD * 2 + 26 + grid
    top = PAD + 26
    out = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {width} {height}" width="{width}" height="{height}" '
           f'font-family="sans-serif" role="img" aria-label="Rezept: {title}">',
           f'<rect width="{width}" height="{height}" rx="12" fill="#2b2f36"/>',
           f'<text x="{PAD}" y="{PAD + 12}" font-size="16" font-weight="bold" fill="#fff">{title}</text>']

    def slot(x, y, icon):
        out.append(f'<rect x="{x}" y="{y}" width="{SLOT}" height="{SLOT}" rx="4" fill="#4a505a" stroke="#1b1e23" '
                   f'stroke-width="2"/>')
        if icon:
            out.append(f'<g transform="translate({x + 4} {y + 4})">{ICONS[icon]}</g>')

    for y, row in enumerate(rows):
        for x, letter in enumerate(row):
            slot(PAD + x * STEP, top + y * STEP, ingredients.get(letter))
    middle = top + STEP + SLOT / 2
    arrow = PAD + grid + 12
    out.append(f'<path d="M{arrow} {middle - 5}h20v-9l16 14-16 14v-9h-20Z" fill="#c9d1da"/>')
    slot(PAD + grid + 60, top + STEP, key)
    legend = PAD + grid + 60 + SLOT + 20
    for line, icon in enumerate(used):
        count = sum(row.count(letter) for row in rows for letter, name in ingredients.items() if name == icon)
        y = top + line * 34
        out.append(f'<g transform="translate({legend} {y}) scale(.55)">{ICONS[icon]}</g>')
        out.append(f'<text x="{legend + 36}" y="{y + 19}" font-size="15" fill="#e6ebf0">{count}× {NAMES[icon]}</text>')
    return "\n".join(out) + "\n</svg>\n"


PICTURES = [
    (SPACE, f"{JAVA}/space/vehicles/UfoItem.java", {"ufo": "UFO"}),
    (SPACE, f"{JAVA}/space/moon/laser/LaserItem.java", {"moon_laser": "Abwehr-Laser"}),
    (SPACE, f"{JAVA}/space/vehicles/CarItem.java", {"car": "Auto"}),
    (ROOT, f"{JAVA}/recipes/BreadRecipe.java", {
        "half_bread": "half bread", "quarter_bread": "quarter bread", "rett_bread": "rett bread",
        "drill_bread": "drill", "bire_bread": "bire bread"}),
    (ROOT, f"{JAVA}/recipes/PotionRecipe.java", {"cola_potion": "cola potion"}),
]

for project, source, titles in PICTURES:
    folder = project / "docs/images/recipes"
    folder.mkdir(parents=True, exist_ok=True)
    for key, rows, ingredients in recipes(project / source):
        (folder / f"{key}.svg").write_text(picture(key, titles[key], rows, ingredients), encoding="utf-8")
        print(folder.relative_to(ROOT) / f"{key}.svg")

path = SPACE / "docs/images/recipes/suit.svg"
path.write_text(picture("suit", "Raumanzug", *suit(SPACE / f"{JAVA}/space/suit/SuitItems.java")), encoding="utf-8")
print(path.relative_to(ROOT))
