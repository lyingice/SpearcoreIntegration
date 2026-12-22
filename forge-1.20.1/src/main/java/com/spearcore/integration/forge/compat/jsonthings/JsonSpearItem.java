package com.spearcore.integration.forge.compat.jsonthings;

import net.minecraft.spearcore.init.SpearSounds;
import net.minecraft.spearcore.init.SpearStats;
import net.minecraft.spearcore.item.BaseSpearItem;
import net.minecraft.spearcore.util.SpearCondition;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

/**
 * Json Things-created spear: a real SpearCore {@link BaseSpearItem}, not a tag or wrapper.
 *
 * <p>The JSON contract exposes only {@code max_damage}, {@code attack_damage_bonus} and
 * {@code charge_damage_multiplier}. All other stats are fixed to the project's documented
 * SpearCore baseline. The material name is the non-special value "json", so
 * {@code SpearRules.durability} keeps the requested {@code max_damage} unchanged in every
 * SpearCore durability config mode.</p>
 */
public final class JsonSpearItem extends BaseSpearItem {

    public JsonSpearItem(Item.Properties properties, int maxDamage, float attackDamageBonus,
                         float chargeDamageMultiplier) {
        super(createStats(maxDamage, attackDamageBonus, chargeDamageMultiplier), properties);
    }

    private static SpearStats.Stats createStats(int maxDamage, float attackDamageBonus,
                                                float chargeDamageMultiplier) {
        return SpearStats.Stats.of(
                maxDamage,
                0.95F, // attackDuration baseline
                chargeDamageMultiplier,
                attackDamageBonus,
                14, // enchantmentValue baseline
                Rarity.COMMON,
                Ingredient.EMPTY,
                false,
                "json",
                SpearSounds.ITEM_SPEAR_USE,
                SpearSounds.ITEM_SPEAR_HIT,
                SpearSounds.ITEM_SPEAR_ATTACK,
                1.15F, // swingTimes
                0.25F, // hitboxMargin
                10, // contactCooldownTicks
                12, // delayTicks
                Optional.of(new SpearCondition(50, 11.0F, 0.0F)),
                Optional.of(new SpearCondition(135, 5.1F, 0.0F)),
                Optional.of(new SpearCondition(225, 0.0F, 4.6F)),
                0.38F, // forwardMovement
                2.0F, // minRange
                4.5F, // maxRange
                2.0F, // minCreativeRange
                6.5F, // maxCreativeRange
                0.125F, // hitboxMargin2
                0.5F, // mobFactor
                true, // dealsKnockback
                false // dismounts
        );
    }
}
