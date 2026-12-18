package com.spearcore.integration.spear;

import java.util.List;

/**
 * BetterEnd / BetterNether 联动长矛的静态清单。
 *
 * <p>数值来源：BetterEnd_Neoforge 26.4 的 {@code EndToolMaterial}/{@code MetalMaterial}，
 * BetterNether_Neoforge 1.21.1 的 {@code VanillaBackportSpears}。详见 NOTICE.md。</p>
 */
public final class IntegrationSpears {

    public static final String BETTEREND = "betterend";
    public static final String BETTERNETHER = "betternether";

    // ---------------- BetterEnd ----------------

    public static final SpearMaterial THALLASIUM = new SpearMaterial(
            "thallasium_spear", BETTEREND,
            320, 0.95F, 0.95F, 1.5F, 12,
            SpearRarity.COMMON, false, "thallasium", "iron",
            0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F
    );

    public static final SpearMaterial TERMINITE = new SpearMaterial(
            "terminite_spear", BETTEREND,
            1230, 1.05F, 1.075F, 3.0F, 14,
            SpearRarity.UNCOMMON, false, "terminite", "diamond",
            0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F
    );

    public static final SpearMaterial AETERNIUM = new SpearMaterial(
            "aeternium_spear", BETTEREND,
            2196, 1.15F, 1.2F, 4.5F, 18,
            SpearRarity.RARE, true, "aeternium", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    public static final SpearTip THALLASIUM_TIP = new SpearTip("thallasium_spear_tip", BETTEREND, false);
    public static final SpearTip TERMINITE_TIP = new SpearTip("terminite_spear_tip", BETTEREND, false);
    public static final SpearTip AETERNIUM_TIP = new SpearTip("aeternium_spear_tip", BETTEREND, true);

    // ---------------- BetterNether ----------------

    public static final SpearMaterial CINCINNASITE = new SpearMaterial(
            "cincinnasite_spear", BETTERNETHER,
            512, 0.95F, 0.95F, 2.5F, 16,
            SpearRarity.COMMON, false, "cincinnasite", "iron",
            0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F
    );

    public static final SpearMaterial CINCINNASITE_DIAMOND = new SpearMaterial(
            "cincinnasite_spear_diamond", BETTERNETHER,
            2061, 1.05F, 1.075F, 3.7F, 14,
            SpearRarity.UNCOMMON, false, "diamond", "diamond",
            0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F
    );

    public static final SpearMaterial NETHER_RUBY = new SpearMaterial(
            "nether_ruby_spear", BETTERNETHER,
            2561, 1.05F, 1.075F, 3.1F, 18,
            SpearRarity.RARE, false, "nether_ruby", "diamond",
            0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F
    );

    public static final SpearMaterial FLAMING_RUBY = new SpearMaterial(
            "flaming_ruby_spear", BETTERNETHER,
            2861, 1.15F, 1.2F, 6.0F, 32,
            SpearRarity.EPIC, true, "flaming_ruby", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    // ---------------- Advanced Netherite ----------------

    public static final String ADVANCED_NETHERITE = "advancednetherite";

    public static final SpearMaterial NETHERITE_EMERALD = new SpearMaterial(
            "netherite_emerald_spear", ADVANCED_NETHERITE,
            2651, 1.15F, 1.2F, 5.0F, 20,
            SpearRarity.RARE, true, "netherite_emerald", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    public static final SpearMaterial NETHERITE_IRON = new SpearMaterial(
            "netherite_iron_spear", ADVANCED_NETHERITE,
            2281, 1.15F, 1.175F, 4.0F, 15,
            SpearRarity.UNCOMMON, true, "netherite_iron", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    public static final SpearMaterial NETHERITE_GOLD = new SpearMaterial(
            "netherite_gold_spear", ADVANCED_NETHERITE,
            2313, 1.15F, 1.175F, 4.0F, 25,
            SpearRarity.UNCOMMON, true, "netherite_gold", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    public static final SpearMaterial NETHERITE_DIAMOND = new SpearMaterial(
            "netherite_diamond_spear", ADVANCED_NETHERITE,
            3092, 1.15F, 1.2F, 5.0F, 15,
            SpearRarity.EPIC, true, "netherite_diamond", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    // ---------------- Enderite Mod ----------------

    public static final String ENDERITE_MOD = "enderitemod";

    public static final SpearMaterial ENDERITE = new SpearMaterial(
            "enderite_spear", ENDERITE_MOD,
            4096, 1.15F, 1.2F, 5.0F, 17,
            SpearRarity.EPIC, true, "enderite", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    // ---------------- Dragon Loot ----------------

    public static final String DRAGONLOOT = "dragonloot";

    public static final SpearMaterial DRAGON = new SpearMaterial(
            "dragon_spear", DRAGONLOOT,
            2479, 1.15F, 1.2F, 5.0F, 20,
            SpearRarity.EPIC, true, "dragon", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    // ---------------- Ice and Fire: Community Edition ----------------

    public static final String ICE_AND_FIRE = "iceandfire";

    public static final SpearMaterial DRAGONSTEEL_FIRE = new SpearMaterial(
            "dragonsteel_fire_spear", ICE_AND_FIRE,
            8000, 1.15F, 2.0F, 21.0F, 10,
            SpearRarity.EPIC, true, "dragonsteel_fire", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    public static final SpearMaterial DRAGONSTEEL_ICE = new SpearMaterial(
            "dragonsteel_ice_spear", ICE_AND_FIRE,
            8000, 1.15F, 2.0F, 21.0F, 10,
            SpearRarity.EPIC, true, "dragonsteel_ice", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    public static final SpearMaterial DRAGONSTEEL_LIGHTNING = new SpearMaterial(
            "dragonsteel_lightning_spear", ICE_AND_FIRE,
            8000, 1.15F, 2.0F, 21.0F, 10,
            SpearRarity.EPIC, true, "dragonsteel_lightning", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    public static final List<SpearMaterial> ICE_AND_FIRE_SPEARS =
            List.of(DRAGONSTEEL_FIRE, DRAGONSTEEL_ICE, DRAGONSTEEL_LIGHTNING);

    // ---------------- Twilight Forest ----------------

    public static final String TWILIGHTFOREST = "twilightforest";

    public static final SpearMaterial STEELEAF = new SpearMaterial(
            "steeleaf_spear", TWILIGHTFOREST,
            180, 0.90F, 0.95F, 1.5F, 9,
            SpearRarity.COMMON, false, "steeleaf", "iron",
            0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F
    );

    public static final SpearMaterial IRONWOOD = new SpearMaterial(
            "ironwood_spear", TWILIGHTFOREST,
            280, 0.95F, 1.0F, 2.0F, 12,
            SpearRarity.UNCOMMON, false, "ironwood", "iron",
            0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F
    );

    public static final SpearMaterial KNIGHTMETAL = new SpearMaterial(
            "knightmetal_spear", TWILIGHTFOREST,
            650, 1.0F, 1.05F, 2.5F, 16,
            SpearRarity.RARE, false, "knightmetal", "diamond",
            0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F
    );

    public static final SpearMaterial FIERY = new SpearMaterial(
            "fiery_spear", TWILIGHTFOREST,
            2031, 1.15F, 1.2F, 4.0F, 15,
            SpearRarity.RARE, true, "fiery", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    public static final String PROJECTE = "projecte";
    public static final String MANAITA_PLUS_LEGACY = "manaita_plus_legacy";

    public static final SpearMaterial DARK_MATTER = new SpearMaterial(
            "dark_matter_spear", PROJECTE,
            4096, 1.05F, 1.5F, 11.0F, 0,
            SpearRarity.RARE, true, "dark_matter", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    public static final SpearMaterial RED_MATTER = new SpearMaterial(
            "red_matter_spear", PROJECTE,
            4096, 1.15F, 1.8F, 15.0F, 0,
            SpearRarity.EPIC, true, "red_matter", "netherite",
            0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    public static final float MANAITA_DAMAGE = 1024.0F;

    public static final SpearMaterial MANAITA = new SpearMaterial(
            "manaita_spear", MANAITA_PLUS_LEGACY,
            4096, 0.85F, 2.0F, MANAITA_DAMAGE - 1.0F, 0,
            SpearRarity.EPIC, true, "manaita", "netherite",
            0.3F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F
    );

    /** 创造栏/注册顺序：按来源模组分组，保留既有 BetterEnd/BetterNether 次序。 */
    public static final List<SpearMaterial> BETTEREND_SPEARS = List.of(THALLASIUM, TERMINITE, AETERNIUM);
    public static final List<SpearTip> BETTEREND_TIPS = List.of(THALLASIUM_TIP, TERMINITE_TIP, AETERNIUM_TIP);
    public static final List<SpearMaterial> BETTERNETHER_SPEARS =
            List.of(CINCINNASITE, CINCINNASITE_DIAMOND, NETHER_RUBY, FLAMING_RUBY);
    public static final List<SpearMaterial> ADVANCED_NETHERITE_SPEARS =
            List.of(NETHERITE_IRON, NETHERITE_GOLD, NETHERITE_EMERALD, NETHERITE_DIAMOND);
    public static final List<SpearMaterial> DRAGONLOOT_SPEARS = List.of(DRAGON);
    public static final List<SpearMaterial> TWILIGHTFOREST_SPEARS = List.of(STEELEAF, IRONWOOD, KNIGHTMETAL, FIERY);

    private IntegrationSpears() {
    }
}
