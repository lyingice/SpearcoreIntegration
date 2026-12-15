package com.spearcore.integration.neoforge.item;

import com.spearcore.integration.SpearcoreIntegration;
import com.spearcore.integration.spear.SpearMaterial;
import com.spearcore.integration.spear.SpearRarity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.spearcore.init.SpearSounds;
import net.minecraft.spearcore.init.SpearStats;
import net.minecraft.spearcore.util.SpearCondition;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

/**
 * 把 {@link SpearMaterial} 转成 SpearCore 1.21.1 的 {@link SpearStats.Stats}。
 *
 * <p>9 个高版本参数映射：attackDuration / damageMultiplier 直接使用；delay 秒 → tick；
 * dismount/knockback/damage 的秒数 → {@link SpearCondition#maxDurationTicks()}，
 * 阈值分别填入 minSpeed / minRelativeSpeed。</p>
 */
public final class SpearStatsFactory {

    private SpearStatsFactory() {
    }

    public static SpearStats.Stats create(SpearMaterial material) {
        TagKey<Item> repair = TagKey.create(
                Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(
                        SpearcoreIntegration.MOD_ID,
                        "repair/" + material.repairTag()
                )
        );

        return SpearStats.Stats.of(
                material.durability(),
                material.attackDuration(),
                material.damageMultiplier(),
                material.attackDamageBonus(),
                material.enchantmentValue(),
                rarity(material.rarity()),
                Ingredient.of(repair),
                material.fireResistant(),
                material.materialName(),
                SpearSounds.ITEM_SPEAR_USE.get(),
                SpearSounds.ITEM_SPEAR_HIT.get(),
                SpearSounds.ITEM_SPEAR_ATTACK.get(),
                1.15F,
                0.25F,
                10,
                material.delayTicks(),
                Optional.of(new SpearCondition(material.dismountTicks(), material.dismountThreshold(), 0.0F)),
                Optional.of(new SpearCondition(material.knockbackTicks(), material.knockbackThreshold(), 0.0F)),
                Optional.of(new SpearCondition(material.damageTicks(), 0.0F, material.damageThreshold())),
                0.38F,
                2.0F,
                4.5F,
                2.0F,
                6.5F,
                0.125F,
                0.5F,
                true,
                false
        );
    }

    private static Rarity rarity(SpearRarity rarity) {
        return switch (rarity) {
            case COMMON -> Rarity.COMMON;
            case UNCOMMON -> Rarity.UNCOMMON;
            case RARE -> Rarity.RARE;
            case EPIC -> Rarity.EPIC;
        };
    }
}
