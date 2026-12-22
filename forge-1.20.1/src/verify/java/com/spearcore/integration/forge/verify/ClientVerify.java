package com.spearcore.integration.forge.verify;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/** Client-side resource/model sanity verification, only loaded in development via sci.verify=client. */
public final class ClientVerify {
    private static TestReport report;
    private static int ticks;
    private static boolean done;
    private static boolean started;

    private ClientVerify() {
    }

    public static void init() {
        if (started) {
            return;
        }
        started = true;
        report = new TestReport("client", Paths.get(System.getProperty("sci.verifyOut", "build/verify-results")));
        MinecraftForge.EVENT_BUS.addListener(ClientVerify::onClientTick);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || done) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null || mc.getModelManager() == null) {
            return;
        }
        // Wait until the title screen and model bake have settled.
        if (++ticks < 60) {
            return;
        }
        done = true;
        try {
            runChecks(mc, report);
        } catch (Throwable t) {
            report.error("client.checks", t);
        } finally {
            report.write();
            System.out.println("[SCI-VERIFY] client done, closing");
            mc.stop();
        }
    }

    private static void runChecks(Minecraft mc, TestReport r) {
        r.info("client.mods", ModList.get().getMods().stream().map(m -> m.getModId() + "@" + m.getVersion()).toList());
        BakedModel missing = mc.getModelManager().getMissingModel();

        if (ModList.get().isLoaded("tconstruct")) {
            Item item = BuiltInRegistries.ITEM.get(new ResourceLocation("spearcore_integration", "tinkers_spear"));
            ItemStack normal = tinkersStack(item, false);
            ItemStack broken = tinkersStack(item, true);
            BakedModel normalModel = mc.getItemRenderer().getModel(normal, null, null, 0);
            BakedModel brokenModel = mc.getItemRenderer().getModel(broken, null, null, 0);
            List<BakedQuad> normalQuads = inContext(normalModel, net.minecraft.world.item.ItemDisplayContext.GUI);
            List<BakedQuad> brokenQuads = inContext(brokenModel, net.minecraft.world.item.ItemDisplayContext.GUI);
            r.check("client.tinkers.model_baked", normalModel != missing && !normalQuads.isEmpty(),
                    "missing=" + (normalModel == missing) + " quads=" + normalQuads.size());
            r.check("client.tinkers.broken_model_override",
                    brokenModel != missing && brokenModel != normalModel && !brokenQuads.isEmpty(),
                    "brokenIsMissing=" + (brokenModel == missing) + " brokenDiffers=" + (brokenModel != normalModel)
                            + " brokenQuads=" + brokenQuads.size());
            var sprites = normalQuads.stream().map(quad -> quad.getSprite().contents().name().getPath()).distinct().toList();
            r.check("client.tinkers.independent_material_sprites",
                    sprites.contains("item/tinkers_spear_blade_tconstruct_iron")
                            && sprites.contains("item/tinkers_spear_handle_tconstruct_wood")
                            && sprites.contains("item/tinkers_spear_rear_handle_tconstruct_cobalt"),
                    "normal sprites=" + sprites);
            var brokenSprites = brokenQuads.stream().map(quad -> quad.getSprite().contents().name().getPath()).distinct().toList();
            r.check("client.tinkers.broken_material_sprites",
                    brokenSprites.contains("item/tinkers_spear_blade_broken_tconstruct_iron")
                            && brokenSprites.contains("item/tinkers_spear_handle_tconstruct_wood")
                            && brokenSprites.contains("item/tinkers_spear_rear_handle_tconstruct_cobalt"),
                    "broken sprites=" + brokenSprites);
            for (var context : List.of(net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                    net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                    net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                    net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND)) {
                var held = inContext(normalModel, context).stream().map(quad -> quad.getSprite().contents().name().getPath()).distinct().toList();
                r.check("client.tinkers.held." + context,
                        held.contains("item/tinkers_spear_blade_held_tconstruct_iron")
                                && held.contains("item/tinkers_spear_handle_held_tconstruct_wood")
                                && held.contains("item/tinkers_spear_rear_handle_held_tconstruct_cobalt"), "held sprites=" + held);
            }
            for (String id : List.of("tinkers_spear_head", "tinkers_spear_head_cast", "tinkers_spear_head_sand_cast", "tinkers_spear_head_red_sand_cast")) {
                Item part = BuiltInRegistries.ITEM.get(new ResourceLocation("spearcore_integration", id));
                BakedModel model = mc.getItemRenderer().getModel(new ItemStack(part), null, null, 0);
                var quads = model.getQuads(null, null, RandomSource.create(1L));
                r.check("client.tinkers.model." + id, model != missing && !quads.isEmpty()
                                && quads.stream().noneMatch(quad -> quad.getSprite().contents().name().getPath().equals("missingno")),
                        "quads=" + quads.size());
            }
            var patternId = new ResourceLocation("spearcore_integration", "gui/tinker_pattern/tinkers_spear_head");
            var pattern = mc.getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS).apply(patternId);
            r.check("client.tinkers.part_builder_pattern_sprite", pattern.contents().name().equals(patternId),
                    "sprite=" + pattern.contents().name());
        } else {
            r.info("client.tinkers.skipped", "tconstruct not loaded");
        }

        if (ModList.get().isLoaded("jsonthings")) {
            Item jsonItem = BuiltInRegistries.ITEM.get(new ResourceLocation("demo_pack", "test_spear"));
            if (jsonItem != BuiltInRegistries.ITEM.get(new ResourceLocation("minecraft", "air"))) {
                BakedModel jsonModel = mc.getItemRenderer().getModel(new ItemStack(jsonItem), null, null, 0);
                List<BakedQuad> quads = jsonModel.getQuads(null, null, RandomSource.create(1L));
                r.check("client.jsonthings.example_model_baked", jsonModel != missing && !quads.isEmpty(),
                        "missing=" + (jsonModel == missing) + " quads=" + quads.size());
            } else {
                r.info("client.jsonthings.example_absent", "demo_pack:test_spear not loaded");
            }
        } else {
            r.info("client.jsonthings.skipped", "jsonthings not loaded");
        }
    }

    private static List<BakedQuad> inContext(BakedModel model, net.minecraft.world.item.ItemDisplayContext context) {
        boolean left = context == net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || context == net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        return model.applyTransform(context, new com.mojang.blaze3d.vertex.PoseStack(), left)
                .getQuads(null, null, RandomSource.create(1L));
    }

    private static ItemStack tinkersStack(Item item, boolean broken) {
        ItemStack stack = new ItemStack(item);
        CompoundTag tag = new CompoundTag();
        MaterialNBT materials = new MaterialNBT(List.of(
                MaterialVariant.of((MaterialVariantId) new MaterialId("tconstruct", "iron")),
                MaterialVariant.of((MaterialVariantId) new MaterialId("tconstruct", "wood")),
                MaterialVariant.of((MaterialVariantId) new MaterialId("tconstruct", "cobalt"))
        ));
        tag.put("tic_materials", materials.serializeToNBT());
        if (broken) {
            tag.putBoolean("tic_broken", true);
        }
        stack.setTag(tag);
        return stack;
    }
}
