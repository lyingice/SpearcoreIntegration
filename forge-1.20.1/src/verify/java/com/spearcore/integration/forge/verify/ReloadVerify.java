package com.spearcore.integration.forge.verify;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.spearcore.integration.forge.compat.jsonthings.JsonSpearItem;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Verifies /reload does not re-register Thing Pack items or fake hot registration. */
public final class ReloadVerify {
    private static Item beforeItem;

    private ReloadVerify() {
    }

    public static void beforeReload(MinecraftServer server, TestReport r) {
        ResourceLocation id = new ResourceLocation("demo_pack", "test_spear");
        beforeItem = BuiltInRegistries.ITEM.get(id);
        r.check("reload.before.item_present", beforeItem instanceof JsonSpearItem
                        && new ItemStack(beforeItem).getMaxDamage() == 350,
                "item=" + beforeItem + " maxDamage=" + new ItemStack(beforeItem).getMaxDamage());
        Path hotPath = Paths.get(System.getProperty("sci.verifyRunDir", "."), "thingpacks", "demo_pack",
                "things", "demo_pack", "item", "hot_reload_spear.json");
        try {
            Files.createDirectories(hotPath.getParent());
            Files.writeString(hotPath, "{\n"
                    + "  \"type\": \"spearcore_integration:spear\",\n"
                    + "  \"max_damage\": 444,\n"
                    + "  \"spear\": {\n"
                    + "    \"attack_damage_bonus\": 2.0,\n"
                    + "    \"charge_damage_multiplier\": 1.0\n"
                    + "  }\n"
                    + "}\n", StandardCharsets.UTF_8);
            r.info("reload.hot_item_file_added", hotPath);
        } catch (IOException e) {
            r.error("reload.write_hot_item", e);
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "reload");
        r.info("reload.command_sent", "reload");
    }

    public static void afterReload(MinecraftServer server, TestReport r) {
        ResourceLocation id = new ResourceLocation("demo_pack", "test_spear");
        Item afterItem = BuiltInRegistries.ITEM.get(id);
        r.check("reload.item_identity_stable", afterItem == beforeItem && afterItem instanceof JsonSpearItem
                        && new ItemStack(afterItem).getMaxDamage() == 350,
                "sameItem=" + (afterItem == beforeItem) + " maxDamage=" + new ItemStack(afterItem).getMaxDamage());
        ResourceLocation hotId = new ResourceLocation("demo_pack", "hot_reload_spear");
        r.check("reload.no_hot_item_registration", BuiltInRegistries.ITEM.getOptional(hotId).isEmpty(),
                hotId + " present=" + BuiltInRegistries.ITEM.getOptional(hotId).isPresent());
        long demoItems = BuiltInRegistries.ITEM.keySet().stream()
                .filter(key -> key.getNamespace().equals("demo_pack")).count();
        r.check("reload.no_duplicate_items", demoItems == 2 && afterItem == BuiltInRegistries.ITEM.get(id),
                "demo_pack registered item count=" + demoItems);
        boolean typeRegistered = dev.gigaherz.jsonthings.things.ThingRegistries.ITEM_TYPES
                .get(new ResourceLocation("spearcore_integration", "spear")) != null;
        r.check("reload.type_still_registered", typeRegistered,
                "spearcore_integration:spear type registered=" + typeRegistered);
    }
}
