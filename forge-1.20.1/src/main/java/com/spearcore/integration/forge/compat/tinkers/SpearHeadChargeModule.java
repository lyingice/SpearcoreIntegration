package com.spearcore.integration.forge.compat.tinkers;

import com.spearcore.integration.SpearcoreIntegration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.spearcore.init.SpearStats;
import slimeknights.mantle.data.loadable.primitive.FloatLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.definition.module.ToolHooks;
import slimeknights.tconstruct.library.tools.definition.module.ToolModule;
import slimeknights.tconstruct.library.tools.definition.module.build.ToolStatsHook;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.stat.FloatToolStat;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStatId;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.List;
import java.util.Map;

record SpearHeadChargeModule(Map<MaterialId, Float> materials) implements ToolModule, ToolStatsHook {
    private static final float MIN = 0.0F;
    private static final float MAX = 2.0F;
    private static final List<ModuleHook<?>> HOOKS = HookProvider.<SpearHeadChargeModule>defaultHooks(ToolHooks.TOOL_STATS);
    private static final RecordLoadable<SpearHeadChargeModule> LOADER = RecordLoadable.create(
            MaterialId.PARSER.mapWithValues(FloatLoadable.range(MIN, MAX).validate((value, error) -> {
                if (!Float.isFinite(value)) {
                    throw error.create("Spear charge multiplier must be finite");
                }
                return value;
            })).requiredField("materials", SpearHeadChargeModule::materials), SpearHeadChargeModule::new);
    static final FloatToolStat CHARGE_MULTIPLIER = new FloatToolStat(
            new ToolStatId(SpearcoreIntegration.MOD_ID, "charge_multiplier"), 0xFFD8A455,
            SpearStats.DEFAULT.damageMultiplier(), MIN, MAX) {
        @Override
        public boolean supports(net.minecraft.world.item.Item item) {
            return item instanceof TinkersSpearItem;
        }

        @Override
        public net.minecraft.network.chat.Component formatValue(float value) {
            return super.formatValue(value).copy().append("×");
        }
    };

    static void register() {
        ToolStats.register(CHARGE_MULTIPLIER);
        ToolModule.LOADER.register(new ResourceLocation(SpearcoreIntegration.MOD_ID, "head_charge"), LOADER);
    }

    @Override
    public RecordLoadable<SpearHeadChargeModule> getLoader() {
        return LOADER;
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
        return HOOKS;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierStatsBuilder builder) {
        Float multiplier = materials.get(context.getMaterials().get(0).getId());
        if (multiplier != null) {
            CHARGE_MULTIPLIER.update(builder, multiplier);
        }
    }
}
