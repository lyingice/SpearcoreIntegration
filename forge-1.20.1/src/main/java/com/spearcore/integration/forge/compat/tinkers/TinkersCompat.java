package com.spearcore.integration.forge.compat.tinkers;

import com.spearcore.integration.SpearcoreIntegration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.item.IModifiableDisplay;
import slimeknights.tconstruct.library.tools.part.PartCastItem;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;

/**
 * Optional Tinkers' Construct integration entry point.
 *
 * <p>Every class referenced from here is only loaded after checking that {@code tconstruct}
 * is present; without Tinkers none of the Tinkers item classes are touched.</p>
 */
public final class TinkersCompat {

    public static final ResourceLocation ITEM_ID = new ResourceLocation(SpearcoreIntegration.MOD_ID, "tinkers_spear");
    public static final ResourceLocation TINKERS_TOOLS_TAB = new ResourceLocation("tconstruct", "tools");

    private static boolean initialized;
    private static ToolDefinition toolDefinition;
    private static RegistryObject<Item> item;
    private static final ResourceLocation PARTS_TAB = new ResourceLocation("tconstruct", "tool_parts");
    private static final ResourceLocation SMELTERY_TAB = new ResourceLocation("tconstruct", "smeltery");
    public static final ResourceLocation HEAD_ID = ITEM_ID.withSuffix("_head");
    private static RegistryObject<ToolPartItem> head;
    private static RegistryObject<Item> goldCast;
    private static RegistryObject<Item> sandCast;
    private static RegistryObject<Item> redSandCast;

    private TinkersCompat() {
    }

    public static synchronized RegistryObject<Item> init(IEventBus modEventBus, DeferredRegister<Item> items) {
        if (initialized) {
            return item;
        }
        initialized = true;
        SpearHeadChargeModule.register();
        // The JSON tool definition is loaded from data/spearcore_integration/tinkering/tool_definitions/.
        toolDefinition = ToolDefinition.create(ITEM_ID);
        item = items.register(ITEM_ID.getPath(),
                () -> new TinkersSpearItem(new Item.Properties().stacksTo(1), toolDefinition));
        head = items.register(HEAD_ID.getPath(), () -> new ToolPartItem(new Item.Properties(), HeadMaterialStats.ID));
        goldCast = items.register(HEAD_ID.getPath() + "_cast", () -> new PartCastItem(new Item.Properties(), head));
        sandCast = items.register(HEAD_ID.getPath() + "_sand_cast", () -> new PartCastItem(new Item.Properties(), head));
        redSandCast = items.register(HEAD_ID.getPath() + "_red_sand_cast", () -> new PartCastItem(new Item.Properties(), head));
        TinkersSpearCombat.register();
        modEventBus.addListener(EventPriority.LOWEST, TinkersCompat::addToCreativeTab);
        DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> TinkersSpearClient.registerClient(modEventBus, item));
        return item;
    }

    public static ItemStack displayStack() {
        if (item == null) {
            return ItemStack.EMPTY;
        }
        Item value = item.get();
        if (value instanceof IModifiableDisplay display) {
            return display.getRenderTool();
        }
        return value.getDefaultInstance();
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        ResourceLocation tab = event.getTabKey().location();
        if (tab.equals(TINKERS_TOOLS_TAB)) {
            ToolBuildHandler.addVariants(event::accept, (IModifiableDisplay) item.get(), "");
        } else if (tab.equals(PARTS_TAB)) {
            head.get().addVariants(event::accept, "");
        } else if (tab.equals(SMELTERY_TAB)) {
            event.accept(goldCast.get());
            event.accept(sandCast.get());
            event.accept(redSandCast.get());
        }
    }
}
