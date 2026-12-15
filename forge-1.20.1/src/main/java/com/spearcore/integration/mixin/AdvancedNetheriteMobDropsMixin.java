package com.spearcore.integration.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "com.autovw.advancednetherite.common.loot.MobDropsLootModifier", remap = false)
public abstract class AdvancedNetheriteMobDropsMixin {
    @ModifyVariable(method = "doApply", at = @At("STORE"), ordinal = 0, remap = false)
    private ItemStack spearcoreIntegration$matchSpearAsAdvancedNetheriteSword(ItemStack heldStack) {
        ResourceLocation heldId = BuiltInRegistries.ITEM.getKey(heldStack.getItem());
        if (!heldId.getNamespace().equals("spearcore_integration")) {
            return heldStack;
        }

        String swordPath = switch (heldId.getPath()) {
            case "netherite_iron_spear" -> "netherite_iron_sword";
            case "netherite_gold_spear" -> "netherite_gold_sword";
            case "netherite_emerald_spear" -> "netherite_emerald_sword";
            case "netherite_diamond_spear" -> "netherite_diamond_sword";
            default -> null;
        };
        if (swordPath == null) {
            return heldStack;
        }
        ResourceLocation swordId = ResourceLocation.fromNamespaceAndPath("advancednetherite", swordPath);
        return new ItemStack(BuiltInRegistries.ITEM.get(swordId));
    }
}
