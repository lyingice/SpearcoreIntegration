package com.spearcore.integration.spear;

import java.util.List;
import java.util.function.Predicate;

public final class SpearTooltips {
    private static final Line SHIFT = new Line("perks.shift", "WHITE");
    private static final Line MAIN_HAND = new Line("perks.main_hand", "GRAY");
    private static final Line PHANTOM = new Line("loot.phantom", "GRAY");
    private static final Line PIGLIN = new Line("loot.piglin", "GOLD");
    private static final Line ZOMBIFIED_PIGLIN = new Line("loot.zombified_piglin", "GOLD");
    private static final Line ENDERMAN = new Line("loot.enderman", "DARK_GREEN");

    private SpearTooltips() {
    }

    public static List<Line> lines(String spearId, boolean shiftDown, boolean diamondIncludesPhantom,
                                   Predicate<String> modLoaded) {
        return switch (spearId) {
            case "netherite_iron_spear", "netherite_gold_spear", "netherite_emerald_spear", "netherite_diamond_spear" -> {
                if (!modLoaded.test(IntegrationSpears.ADVANCED_NETHERITE)) {
                    yield List.of();
                }
                if (!shiftDown) {
                    yield List.of(SHIFT);
                }
                yield switch (spearId) {
                    case "netherite_iron_spear" -> List.of(MAIN_HAND, PHANTOM);
                    case "netherite_gold_spear" -> List.of(MAIN_HAND, PIGLIN, ZOMBIFIED_PIGLIN);
                    case "netherite_emerald_spear" -> List.of(MAIN_HAND, ENDERMAN);
                    default -> diamondIncludesPhantom ? List.of(MAIN_HAND, PHANTOM, PIGLIN, ZOMBIFIED_PIGLIN, ENDERMAN)
                            : List.of(MAIN_HAND, PIGLIN, ZOMBIFIED_PIGLIN, ENDERMAN);
                };
            }
            case "dark_matter_spear" -> List.of(new Line("matter.unbreakable", "GRAY"), new Line(spearId, "DARK_PURPLE"));
            case "red_matter_spear" -> List.of(new Line("matter.unbreakable", "GRAY"), new Line(spearId, "RED"));
            case "manaita_spear" -> List.of(new Line(spearId, "GOLD"));
            case "dragonsteel_fire_spear" -> List.of(new Line(spearId, "DARK_RED"));
            case "dragonsteel_ice_spear" -> List.of(new Line(spearId, "AQUA"));
            case "dragonsteel_lightning_spear" -> List.of(new Line(spearId, "DARK_PURPLE"));
            case "knightmetal_spear", "fiery_spear", "dragon_spear" ->
                    List.of(new Line(spearId, "GRAY"));
            case "flaming_ruby_spear" -> modLoaded.test(IntegrationSpears.BETTERNETHER)
                    ? List.of(new Line(spearId, "GOLD")) : List.of();
            case "enderite_spear" -> modLoaded.test(IntegrationSpears.ENDERITE_MOD)
                    ? List.of(new Line(spearId, "DARK_AQUA")) : List.of();
            default -> List.of();
        };
    }

    public record Line(String key, String color) {
    }
}
