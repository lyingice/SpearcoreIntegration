package com.spearcore.integration.neoforge.client;

import com.spearcore.integration.SpearcoreIntegration;
import com.spearcore.integration.spear.SpearTooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = SpearcoreIntegration.MOD_ID, value = Dist.CLIENT)
public final class SpearTooltipHandler {
    private static final String KEY = "item.spearcore_integration.tooltip.";

    private SpearTooltipHandler() {
    }

    @SubscribeEvent
    public static void addTooltip(ItemTooltipEvent event) {
        var id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        if (!id.getNamespace().equals(SpearcoreIntegration.MOD_ID)) {
            return;
        }
        var tooltip = event.getToolTip();
        int index = Math.min(1, tooltip.size());
        for (var line : SpearTooltips.lines(id.getPath(), Screen.hasShiftDown(), true, ModList.get()::isLoaded)) {
            var text = switch (line.key()) {
                case "perks.shift" -> Component.translatable(KEY + line.key(),
                        Component.literal("[SHIFT]").withStyle(ChatFormatting.YELLOW));
                default -> Component.translatable(KEY + line.key());
            };
            if (line.key().startsWith("loot.")) {
                text = Component.empty()
                        .append(Component.literal("+ ").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD))
                        .append(text.withStyle(ChatFormatting.valueOf(line.color())));
            } else {
                text.withStyle(ChatFormatting.valueOf(line.color()));
            }
            tooltip.add(index++, text);
        }
    }
}
