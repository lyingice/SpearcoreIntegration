#!/usr/bin/env python3
"""生成集成长矛所需的资源、配方与标签。

BetterEnd / BetterNether 纹理由 26.4.1 jar 提取；模型/配方/标签按 1.20.1 与 1.21.1 的格式分别生成。
用法: python -I tools/generate_spear_data.py
"""
import json
import os
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "resources")
FORGE = os.path.join(ROOT, "forge-1.20.1", "src", "main", "resources")
NEO = os.path.join(ROOT, "neoforge-1.21.1", "src", "main", "resources")
NS = "spearcore_integration"
BE_JAR = os.path.join(ROOT, "reference", "high", "BetterEnd-26.4.1.jar")
BN_JAR = os.path.join(ROOT, "reference", "high", "BetterNether-26.4.1.jar")

# id, source mod, repair tag name
SPEARS = [
    ("thallasium_spear", "betterend", "thallasium"),
    ("terminite_spear", "betterend", "terminite"),
    ("aeternium_spear", "betterend", "aeternium"),
    ("cincinnasite_spear", "betternether", "cincinnasite"),
    ("cincinnasite_spear_diamond", "betternether", "diamond"),
    ("nether_ruby_spear", "betternether", "nether_ruby"),
    ("flaming_ruby_spear", "betternether", "flaming_ruby"),
    ("steeleaf_spear", "twilightforest", "steeleaf"),
    ("ironwood_spear", "twilightforest", "ironwood"),
    ("knightmetal_spear", "twilightforest", "knightmetal"),
    ("fiery_spear", "twilightforest", "fiery"),
    ("netherite_iron_spear", "advancednetherite", "netherite_iron"),
    ("netherite_gold_spear", "advancednetherite", "netherite_gold"),
    ("netherite_emerald_spear", "advancednetherite", "netherite_emerald"),
    ("netherite_diamond_spear", "advancednetherite", "netherite_diamond"),
    ("enderite_spear", "enderitemod", "enderite"),
    ("dragon_spear", "dragonloot", "dragon"),
    ("dragonsteel_fire_spear", "iceandfire", "dragonsteel_fire"),
    ("dragonsteel_ice_spear", "iceandfire", "dragonsteel_ice"),
    ("dragonsteel_lightning_spear", "iceandfire", "dragonsteel_lightning"),
]
TIPS = [
    ("thallasium_spear_tip", "betterend"),
    ("terminite_spear_tip", "betterend"),
    ("aeternium_spear_tip", "betterend"),
]

EN = {
    "thallasium_spear": "Thallasium Spear",
    "terminite_spear": "Terminite Spear",
    "aeternium_spear": "Aeternium Spear",
    "thallasium_spear_tip": "Thallasium Spear Tip",
    "terminite_spear_tip": "Terminite Spear Tip",
    "aeternium_spear_tip": "Aeternium Spear Tip",
    "cincinnasite_spear": "Cincinnasite Spear",
    "cincinnasite_spear_diamond": "Cincinnasite-Diamond Spear",
    "nether_ruby_spear": "Nether Ruby Spear",
    "flaming_ruby_spear": "Fireruby Spear",
    "steeleaf_spear": "Steeleaf Spear",
    "ironwood_spear": "Ironwood Spear",
    "knightmetal_spear": "Knightmetal Spear",
    "fiery_spear": "Fiery Spear",
    "netherite_iron_spear": "Netherite-Iron Spear",
    "netherite_gold_spear": "Netherite-Gold Spear",
    "netherite_emerald_spear": "Netherite-Emerald Spear",
    "netherite_diamond_spear": "Netherite-Diamond Spear",
    "enderite_spear": "Enderite Spear",
    "dragon_spear": "Dragon Spear",
    "dragonsteel_fire_spear": "Dragonsteel Fire Spear",
    "dragonsteel_ice_spear": "Dragonsteel Ice Spear",
    "dragonsteel_lightning_spear": "Dragonsteel Lightning Spear",
}
ZH = {
    "thallasium_spear": "塔拉斯金矛",
    "terminite_spear": "终末合金矛",
    "aeternium_spear": "太古合金矛",
    "thallasium_spear_tip": "塔拉斯金矛头",
    "terminite_spear_tip": "终末合金矛头",
    "aeternium_spear_tip": "太古合金矛头",
    "cincinnasite_spear": "辛辛那金矛",
    "cincinnasite_spear_diamond": "镶钻辛辛那金矛",
    "nether_ruby_spear": "下界红宝石矛",
    "flaming_ruby_spear": "烈焰红宝石矛",
    "steeleaf_spear": "钢叶矛",
    "ironwood_spear": "铁木矛",
    "knightmetal_spear": "骑士金属矛",
    "fiery_spear": "炽铁矛",
    "netherite_iron_spear": "铁·下界合金矛",
    "netherite_gold_spear": "金·下界合金矛",
    "netherite_emerald_spear": "绿宝石·下界合金矛",
    "netherite_diamond_spear": "钻石·下界合金矛",
    "enderite_spear": "末影合金矛",
    "dragon_spear": "龙矛",
    "dragonsteel_fire_spear": "龙炎钢矛",
    "dragonsteel_ice_spear": "龙霜钢矛",
    "dragonsteel_lightning_spear": "龙霆钢矛",
}

EN_TOOLTIP = {
    "perks.shift": "Hold %s to view all perks",
    "perks.main_hand": "While held in the main hand:",
    "loot.phantom": "Chance for extra phantom membranes from phantoms",
    "loot.piglin": "Chance for an extra gold ingot from piglins",
    "loot.zombified_piglin": "Chance for extra gold nuggets from zombified piglins",
    "loot.enderman": "Chance for an extra ender pearl from endermen",
    "flaming_ruby_spear": "Imbued with Ruby Fire",
    "knightmetal_spear": "Extra damage to armored targets",
    "fiery_spear": "Burns targets",
    "enderite_spear": "Floats above the void when dropped",
    "dragon_spear": "Spear damage +10%",
    "dragonsteel_fire_spear": "Ignites and knocks back targets",
    "dragonsteel_ice_spear": "Chills targets (Slowness III, 15 seconds)",
    "dragonsteel_lightning_spear": "Chains 50% damage to a nearby non-allied mob",
}
ZH_TOOLTIP = {
    "perks.shift": "按下 %s 查看所有加成",
    "perks.main_hand": "主手持矛时：",
    "loot.phantom": "击杀幻翼有概率额外掉落幻翼膜",
    "loot.piglin": "击杀猪灵有概率额外掉落金锭",
    "loot.zombified_piglin": "击杀僵尸猪灵有概率额外掉落金粒",
    "loot.enderman": "击杀末影人有概率额外掉落末影珍珠",
    "flaming_ruby_spear": "蕴含红宝石火焰",
    "knightmetal_spear": "对有护甲的目标造成额外伤害",
    "fiery_spear": "灼烧攻击目标",
    "enderite_spear": "掉落后漂浮在虚空上方",
    "dragon_spear": "长矛伤害 +10%",
    "dragonsteel_fire_spear": "点燃并大幅击退目标",
    "dragonsteel_ice_spear": "冻结般的寒意：缓慢 III，持续 15 秒",
    "dragonsteel_lightning_spear": "向 10 格内最近的非友方生物传导 50% 伤害",
}

# repair tag name -> item id (source mod or vanilla)
REPAIRS = {
    "thallasium": "betterend:thallasium_ingot",
    "terminite": "betterend:terminite_ingot",
    "aeternium": "betterend:aeternium_ingot",
    "cincinnasite": "betternether:cincinnasite_ingot",
    "diamond": "minecraft:diamond",
    "nether_ruby": "betternether:nether_ruby",
    "flaming_ruby": "betternether:flaming_ruby",
    "steeleaf": "twilightforest:steeleaf_ingot",
    "ironwood": "twilightforest:ironwood_ingot",
    "knightmetal": "twilightforest:knightmetal_ingot",
    "fiery": "twilightforest:fiery_ingot",
    "netherite_iron": "advancednetherite:netherite_iron_ingot",
    "netherite_gold": "advancednetherite:netherite_gold_ingot",
    "netherite_emerald": "advancednetherite:netherite_emerald_ingot",
    "netherite_diamond": "advancednetherite:netherite_diamond_ingot",
    "enderite": "enderitemod:enderite_ingot",
    "dragon": "dragonloot:dragon_scale",
    "dragonsteel_fire": "iceandfire:dragonsteel_fire_ingot",
    "dragonsteel_ice": "iceandfire:dragonsteel_ice_ingot",
    "dragonsteel_lightning": "iceandfire:dragonsteel_lightning_ingot",
}


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as fh:
        json.dump(data, fh, ensure_ascii=False, indent=2)
        fh.write("\n")


def copy_texture(jar_path, entry, dest_name):
    with zipfile.ZipFile(jar_path) as zf:
        data = zf.read(entry)
    dest = os.path.join(COMMON, "assets", NS, "textures", "item", dest_name)
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    with open(dest, "wb") as fh:
        fh.write(data)


def copy_user_texture(source_name, dest_name):
    source = os.path.join(ROOT, "artwork", "iceandfire_spear_preview", source_name)
    dest = os.path.join(COMMON, "assets", NS, "textures", "item", dest_name)
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    with open(source, "rb") as source_file, open(dest, "wb") as dest_file:
        dest_file.write(source_file.read())


def generate_models():
    # 共用：手持模型 + 矛头模型
    for item_id, _, _ in SPEARS:
        write_json(
            os.path.join(COMMON, "assets", NS, "models", "item", item_id + "_in_hand.json"),
            {
                "parent": "spearcore:item/spear_in_hand_base",
                "textures": {"layer0": f"{NS}:item/{item_id}_in_hand"},
            },
        )
    for item_id, _ in TIPS:
        write_json(
            os.path.join(COMMON, "assets", NS, "models", "item", item_id + ".json"),
            {
                "parent": "item/generated",
                "textures": {"layer0": f"{NS}:item/{item_id}"},
            },
        )

    # 版本专属：separate_transforms 顶层模型
    for base, loader in ((FORGE, "forge"), (NEO, "neoforge")):
        for item_id, _, _ in SPEARS:
            gui = {
                "parent": "item/generated",
                "textures": {"layer0": f"{NS}:item/{item_id}"},
            }
            write_json(
                os.path.join(base, "assets", NS, "models", "item", item_id + ".json"),
                {
                    "loader": f"{loader}:separate_transforms",
                    "gui_light": "front",
                    "base": {"parent": f"{NS}:item/{item_id}_in_hand"},
                    "perspectives": {
                        "gui": gui,
                        "fixed": gui,
                        "ground": gui,
                    },
                },
            )


def conditional(recipe, modid):
    return {
        "type": "forge:conditional",
        "recipes": [
            {
                "conditions": [{"type": "forge:mod_loaded", "modid": modid}],
                "recipe": recipe,
            }
        ],
    }


def neoforge_condition(recipe, modid):
    result = dict(recipe)
    result["neoforge:conditions"] = [{"type": "neoforge:mod_loaded", "modid": modid}]
    return result


def generate_betterend_recipes():
    # (id, ingot, anvilLevel, damage, inputCount, allowedTools, toolLevel, template, addition)
    specs = [
        ("thallasium_spear", "thallasium_ingot", 2, 2, 2, "iron", 2,
         "betterend:handle_attachment_smithing_template", "minecraft:stick"),
        ("terminite_spear", "terminite_ingot", 3, 3, 2, "diamond", 3,
         "betterend:handle_attachment_smithing_template", "minecraft:stick"),
        ("aeternium_spear", "aeternium_ingot", 5, 6, 1, "diamond", 3,
         "betterend:leather_handle_attachment_smithing_template", "betterend:leather_wrapped_stick"),
    ]

    for spear, ingot, anvil, damage, count, tools, tool_level, template, addition in specs:
        tip = spear.replace("_spear", "_spear_tip")
        # 1.20.1 铁砧
        anvil_1201 = {
            "type": "bclib:smithing",
            "anvilLevel": anvil,
            "damage": damage,
            "input": {"item": f"betterend:{ingot}"},
            "result": {"item": f"{NS}:{tip}"},
            "toolLevel": tool_level,
        }
        if count > 1:
            anvil_1201["inputCount"] = count
        write_json(
            os.path.join(FORGE, "data", NS, "recipes", "betterend", tip + ".json"),
            conditional(anvil_1201, "betterend"),
        )

        # 1.21.1 铁砧
        anvil_1211 = {
            "type": "bclib:smithing",
            "allowedTools": f"betterend:anvil_tool/{tools}",
            "anvilLevel": anvil,
            "damage": damage,
            "input": {"item": f"betterend:{ingot}"},
            "result": {"item": f"{NS}:{tip}"},
        }
        if count > 1:
            anvil_1211["inputCount"] = count
        write_json(
            os.path.join(NEO, "data", NS, "recipe", "betterend", tip + ".json"),
            neoforge_condition(anvil_1211, "betterend"),
        )

        # 组装
        assembly = {
            "type": "minecraft:smithing_transform",
            "addition": {"item": addition},
            "base": {"item": f"{NS}:{tip}"},
            "result": {"item": f"{NS}:{spear}"},
            "template": {"item": template},
        }
        write_json(
            os.path.join(FORGE, "data", NS, "recipes", "betterend", spear + ".json"),
            conditional(assembly, "betterend"),
        )
        assembly_1211 = dict(assembly)
        assembly_1211["result"] = {"id": f"{NS}:{spear}"}
        write_json(
            os.path.join(NEO, "data", NS, "recipe", "betterend", spear + ".json"),
            neoforge_condition(assembly_1211, "betterend"),
        )

        # 熔炼回收（Aeternium 没有）
        if spear != "aeternium_spear":
            nugget = f"betterend:{spear.replace('_spear', '_nugget')}"
            for kind, time in (("smelting", 200), ("blasting", 100)):
                smelt = {
                    "type": f"minecraft:{kind}",
                    "category": "misc",
                    "cookingtime": time,
                    "experience": 0,
                    "ingredient": {"item": f"{NS}:{spear}"},
                    "result": {"item": nugget},
                }
                write_json(
                    os.path.join(FORGE, "data", NS, "recipes", "betterend", f"{spear}_nugget_{kind}.json"),
                    conditional(smelt, "betterend"),
                )
                smelt_1211 = dict(smelt)
                smelt_1211["result"] = {"id": nugget}
                write_json(
                    os.path.join(NEO, "data", NS, "recipe", "betterend", f"{spear}_nugget_{kind}.json"),
                    neoforge_condition(smelt_1211, "betterend"),
                )


def generate_betternether_recipes():
    # 基础两把：工作台斜向配方
    shaped = [
        ("cincinnasite_spear", "betternether:cincinnasite_ingot"),
        ("nether_ruby_spear", "betternether:nether_ruby"),
    ]
    for spear, material in shaped:
        recipe = {
            "type": "minecraft:crafting_shaped",
            "category": "equipment",
            "group": "spear",
            "key": {
                "#": {"item": material},
                "I": {"item": "betternether:nether_reed_stem"},
            },
            "pattern": ["  #", " I ", "I  "],
            "result": {"item": f"{NS}:{spear}"},
        }
        write_json(
            os.path.join(FORGE, "data", NS, "recipes", "betternether", spear + ".json"),
            conditional(recipe, "betternether"),
        )
        recipe_1211 = dict(recipe)
        recipe_1211["result"] = {"id": f"{NS}:{spear}"}
        write_json(
            os.path.join(NEO, "data", NS, "recipe", "betternether", spear + ".json"),
            neoforge_condition(recipe_1211, "betternether"),
        )

    upgrades = [
        ("cincinnasite_spear_diamond", "cincinnasite_spear",
         "betternether:cincinnasite_diamond_upgrade_smithing_template", "minecraft:diamond"),
        ("flaming_ruby_spear", "nether_ruby_spear",
         "betternether:flaming_ruby_upgrade_smithing_template", "minecraft:sculk_catalyst"),
    ]
    for spear, base, template, addition in upgrades:
        recipe = {
            "type": "minecraft:smithing_transform",
            "addition": {"item": addition},
            "base": {"item": f"{NS}:{base}"},
            "result": {"item": f"{NS}:{spear}"},
            "template": {"item": template},
        }
        write_json(
            os.path.join(FORGE, "data", NS, "recipes", "betternether", spear + ".json"),
            conditional(recipe, "betternether"),
        )
        recipe_1211 = dict(recipe)
        recipe_1211["result"] = {"id": f"{NS}:{spear}"}
        write_json(
            os.path.join(NEO, "data", NS, "recipe", "betternether", spear + ".json"),
            neoforge_condition(recipe_1211, "betternether"),
        )


def write_conditional_spear_recipe(spear, modid, recipe, enchantment=None):
    forge_result = {"item": f"{NS}:{spear}"}
    neo_result = {"id": f"{NS}:{spear}"}
    if enchantment is not None:
        enchantment_id, level = enchantment
        forge_result.update(type="minecraft:item_nbt",
                            nbt=f'{{Enchantments:[{{id:"{enchantment_id}",lvl:{level}s}}]}}')
        neo_result["components"] = {"minecraft:enchantments": {"levels": {enchantment_id: level}}}
    write_json(
        os.path.join(FORGE, "data", NS, "recipes", modid, spear + ".json"),
        conditional({**recipe, "result": forge_result}, modid),
    )
    write_json(
        os.path.join(NEO, "data", NS, "recipe", modid, spear + ".json"),
        neoforge_condition({**recipe, "result": neo_result}, modid),
    )


def generate_new_spear_recipes():
    twilight_enchantments = {"steeleaf": ("minecraft:looting", 2), "ironwood": ("minecraft:knockback", 1)}
    for material in ("steeleaf", "ironwood", "knightmetal", "fiery"):
        rod = "blaze_rod" if material == "fiery" else "stick"
        write_conditional_spear_recipe(f"{material}_spear", "twilightforest", {
            "type": "minecraft:crafting_shaped",
            "category": "equipment",
            "group": "spear",
            "key": {
                "#": {"item": REPAIRS[material]},
                "I": {"item": f"minecraft:{rod}"},
            },
            "pattern": ["  #", " I ", "I  "],
        }, twilight_enchantments.get(material))

    for element in ("fire", "ice", "lightning"):
        spear = f"dragonsteel_{element}_spear"
        write_conditional_spear_recipe(spear, "iceandfire", {
            "type": "minecraft:crafting_shaped",
            "category": "equipment",
            "group": "spear",
            "key": {
                "M": {"item": REPAIRS[f"dragonsteel_{element}"]},
                "H": {"tag": "c:bones/wither"},
            },
            "pattern": ["  M", " M ", "H  "],
        })

    smithing = {
        "type": "minecraft:smithing_transform",
        "template": {"item": "minecraft:netherite_upgrade_smithing_template"},
    }
    base = "spearcore:netherite_spear"
    for tier in ("iron", "gold", "emerald", "diamond"):
        spear = f"netherite_{tier}_spear"
        write_conditional_spear_recipe(spear, "advancednetherite", {
            **smithing,
            "base": {"item": base},
            "addition": {"tag": f"advancednetherite:upgrade_to_netherite_{tier}"},
        })
        base = f"{NS}:{spear}"

    write_conditional_spear_recipe("enderite_spear", "enderitemod", {
        "type": "minecraft:smithing_transform",
        "template": {"item": "enderitemod:enderite_upgrade_smithing_template"},
        "base": {"item": "spearcore:netherite_spear"},
        "addition": {"item": REPAIRS["enderite"]},
    })

    write_conditional_spear_recipe("dragon_spear", "dragonloot", {
        **smithing,
        "base": {"item": "spearcore:netherite_spear"},
        "addition": {"item": REPAIRS["dragon"]},
    })


def generate_tags():
    values = [f"{NS}:{item_id}" for item_id, _, _ in SPEARS]
    write_json(
        os.path.join(FORGE, "data", "spearcore", "tags", "items", "spears.json"),
        {"replace": False, "values": values},
    )
    write_json(
        os.path.join(NEO, "data", "spearcore", "tags", "item", "spears.json"),
        {"replace": False, "values": values},
    )

    # 两版 Enderite Mod 都从此标签读取掉落物的虚空漂浮行为。
    for root, item_folder in ((FORGE, "items"), (NEO, "item")):
        write_json(
            os.path.join(root, "data", "enderitemod", "tags", item_folder, "enderite_items.json"),
            {"replace": False, "values": [f"{NS}:enderite_spear"]},
        )

    for repair, item in REPAIRS.items():
        entry = {"id": item, "required": False}
        write_json(
            os.path.join(FORGE, "data", NS, "tags", "items", "repair", repair + ".json"),
            {"replace": False, "values": [entry]},
        )
        write_json(
            os.path.join(NEO, "data", NS, "tags", "item", "repair", repair + ".json"),
            {"replace": False, "values": [entry]},
        )


def generate_lang():
    for lang, names in (("en_us", EN), ("zh_cn", ZH)):
        data = {
            "modmenu.nameTranslation.spearcore_integration": "SpearCore Integration",
            "modmenu.summaryTranslation.spearcore_integration":
                "Integration layer between SpearCore and other mods.",
            "itemGroup.spearcore_integration.spears":
                "SpearCore: Integration" if lang == "en_us" else "长矛核心：集成",
        }
        descriptions = EN_TOOLTIP if lang == "en_us" else ZH_TOOLTIP
        for item_id, name in names.items():
            data[f"item.{NS}.{item_id}"] = name
        for item_id, description in descriptions.items():
            data[f"item.{NS}.tooltip.{item_id}"] = description
        write_json(os.path.join(COMMON, "assets", NS, "lang", lang + ".json"), data)


def generate_textures():
    for element in ("fire", "ice", "lightning"):
        spear = f"dragonsteel_{element}_spear"
        copy_user_texture(spear + ".png", spear + ".png")
        copy_user_texture(spear + "_in_hand.png", spear + "_in_hand.png")

    for item_id, source, _ in SPEARS:
        if source == "iceandfire":
            continue
        if source == "betterend":
            jar = BE_JAR
            prefix = "assets/betterend/textures/item/"
        elif source == "betternether":
            jar = BN_JAR
            prefix = "assets/betternether/textures/item/"
        else:
            continue
        copy_texture(jar, prefix + item_id + ".png", item_id + ".png")
        copy_texture(jar, prefix + item_id + "_in_hand.png", item_id + "_in_hand.png")
    for item_id, _ in TIPS:
        copy_texture(BE_JAR, "assets/betterend/textures/item/" + item_id + ".png", item_id + ".png")


def main():
    for jar in (BE_JAR, BN_JAR):
        if not os.path.exists(jar):
            raise SystemExit(f"缺少高版本 jar: {jar}")
    generate_textures()
    generate_models()
    generate_betterend_recipes()
    generate_betternether_recipes()
    generate_new_spear_recipes()
    generate_tags()
    generate_lang()
    print("generated textures, models, recipes, tags, lang")


if __name__ == "__main__":
    main()
