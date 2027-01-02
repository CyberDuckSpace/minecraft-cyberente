#!/usr/bin/env python3
"""Draws the recipes of the plugins as small pictures for the docs.

Shape and ingredients come from the Java code, so a picture is never wrong. All icons are drawn here, none is taken
from Minecraft. Run it after a recipe has changed: python3 scripts/recipe_images.py
"""

import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SPACE = ROOT / "other/minecraft-cyberente-space"
JAVA_ADDON = ROOT / "other/minecraft-cyberente-java-addon"
BEDROCK_ADDON = ROOT / "other/minecraft-cyberente-bedrock-addon"
JAVA = "src/main/java/de/datenente/cyberente"

SLOT = 56
GAP = 6
STEP = SLOT + GAP
PAD = 16
LINE = 20

NAMES = {
    "PAPER": "Papier", "GUNPOWDER": "Schwarzpulver",
    "GLASS": "Glas", "IRON_BLOCK": "Eisenblock", "ENDER_PEARL": "Enderperle", "DIAMOND": "Diamant",
    "REDSTONE_BLOCK": "Redstoneblock", "AMETHYST_SHARD": "Amethystscherbe", "IRON_INGOT": "Eisenbarren",
    "LEATHER": "Leder", "SUGAR": "Zucker", "POTION": "Wasserflasche", "BREAD": "Brot", "APPLE": "Apfel",
    "halfBread": "half bread", "quarterBread": "quarter bread",
    "GOLD_INGOT": "Goldbarren", "COPPER_INGOT": "Kupferbarren", "QUARTZ": "Quarz", "CHEST": "Truhe",
    "IRON_SWORD": "Eisenschwert", "BARREL": "Fass", "OAK_BOAT": "Eichenboot",
    "WHITE_WOOL": "Weiße Wolle", "crystal": "Mondkristall", "SLIME_BALL": "Schleimball", "NETHERITE_HELMET": "Netherithelm",
    "REDSTONE": "Redstone", "SHIELD": "Schild", "COOKED_BEEF": "Steak", "GOLDEN_APPLE": "Goldener Apfel",
    "PHANTOM_MEMBRANE": "Phantomhaut", "BLAST_FURNACE": "Schmelzofen", "MINECART": "Lore",
    "DIAMOND_BLOCK": "Diamantblock", "NETHERITE_INGOT": "Netheritbarren",
    "NETHERITE_CHESTPLATE": "Netheritharnisch", "NETHERITE_LEGGINGS": "Netheritbeinschutz", "NETHERITE_BOOTS": "Netheritstiefel",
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


PARTS = {
    "HELMET": ("M10 38V22A14 12 0 0 1 38 22V38H31V28H17V38Z", "M10 20H38V24H10Z"),
    "CHESTPLATE": ("M10 10H18L24 14 30 10H38L44 20 37 24V42H11V24L4 20Z", "M11 24H37V28H11Z"),
    "LEGGINGS": ("M12 8H36V42H27V20H21V42H12Z", "M12 8H36V13H12Z"),
    "BOOTS": ("M8 14H20V40H4V32H8ZM28 14H40V32H44V40H28Z", "M4 36H20V40H4ZM28 36H44V40H28Z"),
}


def armor(part, color, trim):
    shape, stripe = PARTS[part]
    return f'<path d="{shape}" fill="{color}"/><path d="{stripe}" fill="{trim}"/>'


ICONS = {
    "PAPER": '<path d="M8 12 34 6 41 36 15 43Z" fill="#f4f1e6"/><path d="M14 18 32 14M16 25 34 21M17 32 30 29" stroke="#c9c3ae" stroke-width="2"/>',
    "GUNPOWDER": '<path d="M5 37 13 26 22 20 33 25 43 37Z" fill="#5b5b5b"/><path d="M5 37H43L34 31H15Z" fill="#3a3a3a"/>'
                 '<circle cx="20" cy="26" r="2" fill="#8d8d8d"/><circle cx="29" cy="29" r="2" fill="#8d8d8d"/>',
    "ship_rocket": '<path d="M36 5 43 12 40 19 29 8Z" fill="#d6282b"/><path d="M29 8 40 19 22 37 11 26Z" fill="#e6eaee"/>'
                   '<path d="M14 23 5 27 9 33 17 31ZM25 34 21 43 15 39 17 31Z" fill="#c2181c"/><path d="M11 32 16 37 6 42Z" fill="#ff9a2e"/>',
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
    "GOLD_INGOT": ingot("#ffe45e", "#c98a12"),
    "COPPER_INGOT": ingot("#f0936b", "#a4492c"),
    "QUARTZ": '<path d="M12 22 24 8 38 18 34 38 18 41Z" fill="#f3ece6"/><path d="M12 22 24 8 22 40 18 41Z" fill="#d3c4ba"/>',
    "CHEST": '<rect x="6" y="11" width="36" height="28" fill="#a8702c"/><path d="M6 11H42V39H6ZM6 22H42" fill="none" '
             'stroke="#4a2f12" stroke-width="3"/><rect x="21" y="18" width="6" height="9" fill="#d7dde2"/>',
    "BARREL": '<path d="M11 6H37L41 24 37 42H11L7 24Z" fill="#8a5f34"/><path d="M9 14H39M9 34H39" stroke="#4b4f55" '
              'stroke-width="4"/><path d="M19 6 17 42M29 6 31 42" stroke="#5f3f1f" stroke-width="2"/>',
    "loading_crate": '<path d="M11 6H37L41 24 37 42H11L7 24Z" fill="#8a5f34"/><path d="M9 14H39M9 34H39" stroke="#d7dde2" '
                     'stroke-width="4"/><rect x="16" y="17" width="16" height="14" fill="#f4f4f0"/>'
                     '<path d="M19 21H29M19 25H26" stroke="#c98a12" stroke-width="2"/>',
    "IRON_SWORD": '<path d="M42 4V12L20 34 14 28 36 6Z" fill="#dfe5ea"/><path d="M10 24 24 38 20 41 7 28Z" fill="#7b858e"/>'
                  '<path d="M12 33 15 36 8 43 5 40Z" fill="#7a4f26"/>',
    "OAK_BOAT": '<path d="M4 20H44L37 37H11Z" fill="#a57a42"/><path d="M4 20H44L42 26H6Z" fill="#c79a5b"/>'
                '<path d="M30 6 18 34" stroke="#6b4a24" stroke-width="3"/>',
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
    "REDSTONE": '<path d="M5 36 14 25 22 22 32 26 43 36Z" fill="#e0190c"/><path d="M5 36H43L33 31H15Z" fill="#8f0c04"/>'
                '<circle cx="21" cy="27" r="2" fill="#ff7a66"/>',
    "SHIELD": '<path d="M9 7H39V28L24 43 9 28Z" fill="#8a5f34"/><path d="M9 7H39V28L24 43 9 28Z" fill="none" stroke="#b9c2cc" '
              'stroke-width="4"/><circle cx="24" cy="22" r="5" fill="#d7dde2"/>',
    "COOKED_BEEF": '<path d="M8 18C14 6 36 6 42 20 44 32 32 42 20 40 8 38 4 28 8 18Z" fill="#7a3f22"/>'
                   '<path d="M13 20C18 12 32 12 37 21 38 29 30 35 21 34 13 33 10 27 13 20Z" fill="#a8623a"/>'
                   '<circle cx="24" cy="23" r="4" fill="#efe3cf"/>',
    "GOLDEN_APPLE": '<path d="M24 15C34 8 43 16 40 28 37 40 29 43 24 40 19 43 11 40 8 28 5 16 14 8 24 15Z" fill="#f2c21a"/>'
                    '<path d="M23 15 26 5" stroke="#6b3f1f" stroke-width="3"/><ellipse cx="16" cy="22" rx="3" ry="5" fill="#fff2a8"/>',
    "energy_blade": '<path d="M43 5 41 14 21 34 14 27 34 7Z" fill="#1fa8c8"/><path d="M41 7 19 29" stroke="#dcfbff" stroke-width="4"/>'
                    '<path d="M10 24 24 38 20 41 7 28Z" fill="#3a4152"/><path d="M12 33 15 36 8 43 5 40Z" fill="#555e73"/>',
    "energy_shield": '<path d="M9 7H39V28L24 43 9 28Z" fill="#1fa8c8"/><path d="M9 7H39V28L24 43 9 28Z" fill="none" stroke="#555e73" '
                     'stroke-width="4"/><path d="M24 13V33M16 20H32" stroke="#dcfbff" stroke-width="4"/>',
    "space_ration": '<path d="M9 6H39L36 12V36L39 42H9L12 36V12Z" fill="#d5dbe2"/><rect x="15" y="15" width="18" height="18" fill="#1fa8c8"/>'
                    '<path d="M18 22C21 17 29 18 30 23 30 29 22 31 19 28 17 26 17 24 18 22Z" fill="#a8623a"/>',
    "med_kit": '<rect x="17" y="6" width="14" height="8" rx="2" fill="#3a4152"/><rect x="5" y="11" width="38" height="29" rx="3" fill="#f4f6f8"/>'
               '<path d="M21 16H27V22H33V28H27V34H21V28H15V22H21Z" fill="#e0363c"/>',
    "laser_smg": '<path d="M40 7 43 10 31 22 28 19Z" fill="#555e73"/><path d="M40 4 44 8 41 11 37 7Z" fill="#4fe03c"/>'
                 '<path d="M28 13 35 20 20 35 13 28Z" fill="#b4bcc8"/><path d="M27 17 30 20 20 30 17 27Z" fill="#4fe03c"/>'
                 '<path d="M15 31 17 33 9 41 7 39ZM5 36 12 43 10 45 3 38Z" fill="#3a4152"/>'
                 '<path d="M19 33 23 31 27 40 22 42Z" fill="#3a4152"/><path d="M28 27 32 23 38 30 34 34Z" fill="#4fe03c"/>',
    "laser_rifle": '<path d="M44 3 46 6 30 22 26 18Z" fill="#555e73"/><path d="M43 1 47 5 43 9 39 5Z" fill="#4fe03c"/>'
                   '<path d="M27 15 33 21 17 37 11 31Z" fill="#b4bcc8"/><path d="M27 18 29 20 17 32 15 30Z" fill="#4fe03c"/>'
                   '<path d="M11 31 17 37 10 46 3 38Z" fill="#3a4152"/><path d="M22 32 26 36 23 42 18 37ZM12 21 21 12 25 15 16 24Z" fill="#555e73"/>'
                   '<path d="M29 25 34 30 30 35 25 29Z" fill="#1e8c2a"/>',
    "mining_drill": '<path d="M45 3 42 20 27 33 15 21 28 6Z" fill="#dfe5ea"/><path d="M36 5 41 21M28 8 35 26M21 14 29 31" stroke="#3a4152" '
                    'stroke-width="3"/><path d="M15 19 29 33 25 37 11 23Z" fill="#3a4152"/><path d="M12 23 25 36 16 43 5 32Z" fill="#e8b924"/>'
                    '<path d="M22 34H31V46H22Z" fill="#555e73"/>',
    "mining_laser": '<path d="M36 5 43 12 33 22 26 15Z" fill="#555e73"/><path d="M27 12 36 21 18 41 6 30Z" fill="#e4e9ee"/>'
                    '<path d="M20 21 27 28 21 34 14 27Z" fill="#ff8a1e"/><path d="M26 32H35V46H26Z" fill="#3a4152"/><circle cx="40" cy="8" r="6" fill="#ff8a1e"/>'
                    '<circle cx="40" cy="8" r="3" fill="#ffe2a8"/>',
    "energy_cell": '<rect x="18" y="4" width="12" height="5" fill="#ffd84a"/><rect x="10" y="9" width="28" height="34" rx="3" fill="#141a26"/>'
                   '<rect x="13" y="12" width="22" height="4" fill="#b8c4d6"/><rect x="13" y="36" width="22" height="4" fill="#b8c4d6"/>'
                   '<rect x="13" y="19" width="22" height="14" fill="#1fb8e0"/><path d="M26 19 18 27H23L21 33 30 25H25Z" fill="#f2ffff"/>',
    "charging_pad": '<path d="M24 8 44 18 24 28 4 18Z" fill="#748299"/><path d="M4 18 24 28V42L4 32Z" fill="#2b3344"/><path d="M44 18 24 28V42L44 32Z" fill="#141a26"/>'
                    '<path d="M24 11 38 18 24 25 10 18Z" fill="#0f4e6e" stroke="#1fb8e0" stroke-width="2"/><path d="M27 13 19 18H24L20 23 30 17H25Z" fill="#f2ffff"/>'
                    '<path d="M4 22 24 32 44 22" fill="none" stroke="#1fb8e0" stroke-width="2"/>',
    "WHITE_WOOL": block("#ffffff", "#dfe3e6", "#c6ccd1"),
    "crystal": '<path d="M24 4 34 16 30 42H18L14 16Z" fill="#7fd8ff"/><path d="M24 4 24 42H18L14 16Z" fill="#c9f1ff"/>',
    "SLIME_BALL": '<circle cx="24" cy="25" r="14" fill="#7cc65c"/><circle cx="20" cy="20" r="4" fill="#b9ec9f"/>',
    **{f"NETHERITE_{part}": armor(part, "#4a4046", "#6d5f66") for part in PARTS},
    **{f"suit_{part.lower()}": armor(part, "#f2f5f8", "#f07c1e") for part in PARTS},
    "ufo": '<path d="M14 23A10 11 0 0 1 34 23Z" fill="#a9ecff"/><ellipse cx="24" cy="27" rx="21" ry="8" fill="#b9c2cc"/>'
           '<ellipse cx="24" cy="25" rx="21" ry="6" fill="#e5ebf0"/><circle cx="10" cy="29" r="2" fill="#ffd45e"/>'
           '<circle cx="24" cy="32" r="2" fill="#ffd45e"/><circle cx="38" cy="29" r="2" fill="#ffd45e"/>',
    "PHANTOM_MEMBRANE": '<path d="M6 10 24 16 42 10 38 26 28 40 24 32 20 40 10 26Z" fill="#cfc8a4"/>'
                        '<path d="M24 16V32M24 18 12 26M24 18 36 26" stroke="#8f8868" stroke-width="2"/>',
    "BLAST_FURNACE": block("#8b8f96", "#565a61", "#44474d") + '<path d="M10 25 20 30V38L10 33Z" fill="#ff9a2e"/>',
    "MINECART": '<path d="M5 14H43L38 35H10Z" fill="#7b858e"/><path d="M9 18H39L38 23H10Z" fill="#3a4047"/>'
                '<circle cx="15" cy="38" r="4" fill="#22262b"/><circle cx="33" cy="38" r="4" fill="#22262b"/>',
    "DIAMOND_BLOCK": block("#a9fff6", "#4fd6cc", "#2ba9a0"),
    "NETHERITE_INGOT": ingot("#6a5d60", "#352c2f"),
    "plane_sport": '<path d="M24 2 28 14V20L45 32V36L28 32 27 40 33 45H15L21 40 20 32 3 36V32L20 20V14Z" fill="#f0af15"/>'
                   '<path d="M22 14H26L27 24H21Z" fill="#bfeaff"/><path d="M21 45H27V47H21Z" fill="#30f2ff"/>',
    "plane_travel": '<path d="M24 1 29 8V18L46 26V31L29 28V38L35 44H13L19 38V28L2 31V26L19 18V8Z" fill="#eef1f2"/>'
                    '<path d="M21 6H27L28 11H20Z" fill="#bfeaff"/><path d="M22 14H26V38H22ZM2 26H6V31H2ZM42 26H46V31H42Z" fill="#2389c6"/>'
                    '<path d="M10 21H15V30H10ZM33 21H38V30H33Z" fill="#2389c6"/>',
    "plane_cargo": '<path d="M17 4H31L33 40H15Z" fill="#5f7a30"/><path d="M1 16H47V25H1Z" fill="#6f8d3a"/><path d="M12 39H36V44H12Z" fill="#6f8d3a"/>'
                   '<path d="M19 7H29V12H19Z" fill="#bfeaff"/><path d="M8 13H14V28H8ZM34 13H40V28H34Z" fill="#3a4152"/>'
                   '<path d="M19 28H29V37H19Z" fill="#a97a42"/><path d="M15 42H33V44H15Z" fill="#f2c21c"/>',
    "plane_combat": '<path d="M24 1 28 16 30 20 44 32V38L30 37 29 44H19L18 37 4 38V32L18 20 20 16Z" fill="#6a7078"/>'
                    '<path d="M22 12H26L27 24H21Z" fill="#bfeaff"/><path d="M3 22H6V38H3ZM42 22H45V38H42Z" fill="#3a4152"/>'
                    '<path d="M13 24H15V34H13ZM33 24H35V34H33Z" fill="#f4f4f4"/><path d="M19 44H23V47H19ZM25 44H29V47H25Z" fill="#ff8a1e"/>',
    "moon_laser": '<rect x="12" y="30" width="24" height="12" fill="#6e7780"/><path d="M19 30 30 12 37 16 28 30Z" '
                  'fill="#c3ccd4"/><path d="M34 13 44 3" stroke="#ff4a5c" stroke-width="4"/>',
    "air_generator": '<rect x="8" y="10" width="32" height="30" rx="3" fill="#5d6670"/><circle cx="24" cy="25" r="11" fill="#2b3138"/>'
                     '<path d="M24 25V14A6 6 0 0 1 24 25L33 31A6 6 0 0 1 24 25L15 31A6 6 0 0 1 24 25Z" fill="#8fe3f0"/>'
                     '<circle cx="24" cy="25" r="2" fill="#fff"/><path d="M5 40H43V44H5Z" fill="#c9c9c9"/>',
    "air_duct": '<rect x="8" y="8" width="32" height="32" rx="2" fill="#4f9c85"/><path d="M13 13H21V21H13ZM27 13H35V21H27ZM13 27H21V35'
                'H13ZM27 27H35V35H27Z" fill="#1f3d37"/><path d="M8 8H40V11H8Z" fill="#8fd1ba"/>',
    "car": '<path d="M5 28 10 26 16 16H32L39 26 44 28V36H5Z" fill="#e53a35"/><path d="M14 26 18 19H23V26ZM26 19H31L35 '
           '26H26Z" fill="#bfeaff"/><circle cx="14" cy="36" r="5" fill="#22262b"/><circle cx="35" cy="36" r="5" fill="#22262b"/>',
    "boat": '<path d="M3 26H45L38 39H11Z" fill="#e53a35"/><path d="M3 26H45L43 30H6Z" fill="#fff"/><path d="M20 26 24 15H34'
            'V26Z" fill="#bfeaff"/><path d="M4 42Q10 38 16 42T28 42 40 42 46 42" fill="none" stroke="#3b8fe0" stroke-width="3"/>',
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
        rows = [row.center(3) for row in re.findall(r'"([^"]{1,3})"', re.search(r"\.shape\(([^)]*)\)", part).group(1))]
        ingredients = {}
        for letter, value in re.findall(r"\.ingredient\(\s*'(.)',\s*([\w.]+(?:\(Material\.\w+)?)", part):
            material = re.search(r"Material\.(\w+)", value)
            ingredients[letter] = material.group(1) if material else value
        yield key, rows, ingredients


def suit():
    """The parts of the space suit: one shape made in a loop, the ingredient on top and the armor differ."""
    folder = SPACE / f"{JAVA}/space/suit"
    text = (folder / "SuitItems.java").read_text(encoding="utf-8")
    names = json.loads((SPACE / "src/main/resources/storage/messages.json").read_text(encoding="utf-8"))
    rows = re.findall(r'"([^"]{3})"', re.search(r"\.shape\(([^)]*)\)", text).group(1))
    values = dict(re.findall(r"\.setIngredient\('(.)', ([^;]*)\);", text))
    pieces = re.findall(r"(\w+)\(Material\.(\w+), Material\.(\w+), ", (folder / "SuitPiece.java").read_text(encoding="utf-8"))
    for piece, base, extra in pieces:
        meaning = {"Material.WHITE_WOOL": "WHITE_WOOL", "piece.extra()": extra, "piece.armor()": base, "material.armor(piece)": base}
        key = f"suit_{piece.lower()}"
        title = re.sub(r"<[^>]*>", "", names[f"suit.item.{key}"])
        yield key, title, rows, {letter: meaning.get(value, "crystal") for letter, value in values.items()}


def vehicles():
    """Cars and boats: one shape each, the letter X is the ingredient of the model."""
    text = (SPACE / f"{JAVA}/space/vehicles/CarItem.java").read_text(encoding="utf-8")
    names = json.loads((SPACE / "src/main/resources/storage/messages.json").read_text(encoding="utf-8"))
    models = json.loads((SPACE / "src/main/resources/storage/vehicle-models.json").read_text(encoding="utf-8"))
    for model, data in models.items():
        kind = data.get("kind", "car")
        method = text[text.index(f"CustomShapedRecipe {kind}Recipe()"):].split(";")[0]
        rows = re.findall(r'"([^"]{3})"', re.search(r"\.shape\(([^)]*)\)", method).group(1))
        ingredients = dict(re.findall(r"\.ingredient\('(.)', Material\.(\w+)\)", method))
        name = names[f"vehicle.model.name.{model}"]
        yield model, kind, "Klassisches Auto" if model == "classic" else name, rows, {**ingredients, "X": data["ingredient"].upper()}


def picture(key, title, rows, ingredients):
    used = [ingredients[letter] for letter in dict.fromkeys("".join(rows)) if letter != " "]
    # Two letters may stand for the same thing
    used = list(dict.fromkeys(used))
    grid = 3 * STEP - GAP
    width = PAD * 2 + grid + 60 + SLOT + 250
    height = PAD * 2 + 26 + max(grid, len(used) * 34 - 8)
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
    (SPACE, f"{JAVA}/space/vehicles/ShipRecipes.java", {
        "ufo": "UFO", "plane_sport": "Sportflugzeug", "plane_travel": "Reiseflugzeug", "plane_cargo": "Frachtflugzeug",
        "plane_combat": "Kampfflugzeug"}),
    (SPACE, f"{JAVA}/space/moon/laser/LaserItem.java", {"moon_laser": "Abwehr-Laser"}),
    (SPACE, f"{JAVA}/space/freight/CrateItem.java", {"loading_crate": "Verladekiste"}),
    (SPACE, f"{JAVA}/space/moon/air/AirItems.java", {"air_generator": "Lufterzeuger", "air_duct": "Luftleitung (8 Stück)"}),
    (SPACE, f"{JAVA}/space/combat/RocketItem.java", {"ship_rocket": "Rakete (4 Stück)"}),
    (SPACE, f"{JAVA}/space/combat/gear/CombatItems.java", {
        "energy_blade": "Energieklinge", "energy_shield": "Energieschild", "space_ration": "Weltraum-Ration (8 Stück)",
        "med_kit": "Med-Kit"}),
    (SPACE, f"{JAVA}/space/guns/LaserSmg.java", {"laser_smg": "Laser-SMG"}),
    (SPACE, f"{JAVA}/space/guns/LaserRifle.java", {"laser_rifle": "Lasergewehr"}),
    (SPACE, f"{JAVA}/space/mining/MiningRecipes.java", {"mining_drill": "Bohrer", "mining_laser": "Mining-Laser"}),
    (SPACE, f"{JAVA}/space/battery/charging/EnergyCell.java", {
        "energy_cell": "Energiezelle (2 Stück)", "charging_pad": "Ladepad"}),
    (SPACE, f"{JAVA}/space/snacks/SnackRecipes.java", {
        "half_bread": "half bread", "quarter_bread": "quarter bread", "rett_bread": "rett bread",
        "drill_bread": "drill", "bire_bread": "bire bread",
        "cola_potion": "cola potion"}),
]

for project, source, titles in PICTURES:
    folder = project / "docs/images/recipes"
    folder.mkdir(parents=True, exist_ok=True)
    for key, rows, ingredients in recipes(project / source):
        # The ships have pictures of their own, not drawn here
        if key not in titles:
            continue
        (folder / f"{key}.svg").write_text(picture(key, titles[key], rows, ingredients), encoding="utf-8")
        print(folder.relative_to(ROOT) / f"{key}.svg")

for key, title, rows, ingredients in suit():
    path = SPACE / f"docs/images/recipes/{key}.svg"
    path.write_text(picture(key, title, rows, ingredients), encoding="utf-8")
    print(path.relative_to(ROOT))

# The mods have the same recipes. Java has no boats, Bedrock neither
TARGETS = ((SPACE, "docs/images/recipes", ("car", "boat")), (JAVA_ADDON, "images/recipes", ("car",)),
           (BEDROCK_ADDON, "images/recipes", ("car",)))
for model, kind, title, rows, ingredients in vehicles():
    for project, folder, kinds in TARGETS:
        if kind not in kinds:
            continue
        path = project / folder / f"vehicle_{model}.svg"
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(picture(kind, title, rows, ingredients), encoding="utf-8")
        print(path.relative_to(ROOT))
