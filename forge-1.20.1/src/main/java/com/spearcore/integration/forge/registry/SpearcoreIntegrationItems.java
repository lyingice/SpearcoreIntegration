package com.spearcore.integration.forge.registry;

import com.spearcore.integration.SpearcoreIntegration;
import com.spearcore.integration.forge.item.IntegrationSpearItem;
import com.spearcore.integration.forge.item.SpearStatsFactory;
import com.spearcore.integration.spear.IntegrationSpears;
import com.spearcore.integration.spear.SpearMaterial;
import com.spearcore.integration.spear.SpearTip;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.spearcore.init.SpearCoreItems;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.20.1 物品与创造栏注册。
 */
public final class SpearcoreIntegrationItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SpearcoreIntegration.MOD_ID);

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SpearcoreIntegration.MOD_ID);

    private static final List<RegistryObject<Item>> DISPLAY_ITEMS = new ArrayList<>();

    public static final RegistryObject<Item> THALLASIUM_SPEAR = optionalSpear(IntegrationSpears.THALLASIUM);
    public static final RegistryObject<Item> TERMINITE_SPEAR = optionalSpear(IntegrationSpears.TERMINITE);
    public static final RegistryObject<Item> AETERNIUM_SPEAR = optionalSpear(IntegrationSpears.AETERNIUM);
    public static final RegistryObject<Item> THALLASIUM_SPEAR_TIP = optionalTip(IntegrationSpears.THALLASIUM_TIP);
    public static final RegistryObject<Item> TERMINITE_SPEAR_TIP = optionalTip(IntegrationSpears.TERMINITE_TIP);
    public static final RegistryObject<Item> AETERNIUM_SPEAR_TIP = optionalTip(IntegrationSpears.AETERNIUM_TIP);
    public static final RegistryObject<Item> CINCINNASITE_SPEAR = optionalSpear(IntegrationSpears.CINCINNASITE);
    public static final RegistryObject<Item> CINCINNASITE_DIAMOND_SPEAR = optionalSpear(IntegrationSpears.CINCINNASITE_DIAMOND);
    public static final RegistryObject<Item> NETHER_RUBY_SPEAR = optionalSpear(IntegrationSpears.NETHER_RUBY);
    public static final RegistryObject<Item> FLAMING_RUBY_SPEAR = optionalSpear(IntegrationSpears.FLAMING_RUBY);
    public static final RegistryObject<Item> NETHERITE_IRON_SPEAR = optionalSpear(IntegrationSpears.NETHERITE_IRON);
    public static final RegistryObject<Item> NETHERITE_GOLD_SPEAR = optionalSpear(IntegrationSpears.NETHERITE_GOLD);
    public static final RegistryObject<Item> NETHERITE_EMERALD_SPEAR = optionalSpear(IntegrationSpears.NETHERITE_EMERALD);
    public static final RegistryObject<Item> NETHERITE_DIAMOND_SPEAR = optionalSpear(IntegrationSpears.NETHERITE_DIAMOND);
    public static final RegistryObject<Item> ENDERITE_SPEAR = optionalSpear(IntegrationSpears.ENDERITE);
    public static final RegistryObject<Item> DRAGON_SPEAR = optionalSpear(IntegrationSpears.DRAGON);
    public static final RegistryObject<Item> DRAGONSTEEL_FIRE_SPEAR = optionalSpear(IntegrationSpears.DRAGONSTEEL_FIRE);
    public static final RegistryObject<Item> DRAGONSTEEL_ICE_SPEAR = optionalSpear(IntegrationSpears.DRAGONSTEEL_ICE);
    public static final RegistryObject<Item> DRAGONSTEEL_LIGHTNING_SPEAR = optionalSpear(IntegrationSpears.DRAGONSTEEL_LIGHTNING);
    public static final RegistryObject<Item> STEELEAF_SPEAR = optionalSpear(IntegrationSpears.STEELEAF);
    public static final RegistryObject<Item> IRONWOOD_SPEAR = optionalSpear(IntegrationSpears.IRONWOOD);
    public static final RegistryObject<Item> KNIGHTMETAL_SPEAR = optionalSpear(IntegrationSpears.KNIGHTMETAL);
    public static final RegistryObject<Item> FIERY_SPEAR = optionalSpear(IntegrationSpears.FIERY);
    public static final RegistryObject<Item> DARK_MATTER_SPEAR = optionalSpear(IntegrationSpears.DARK_MATTER);
    public static final RegistryObject<Item> RED_MATTER_SPEAR = optionalSpear(IntegrationSpears.RED_MATTER);
    public static final RegistryObject<Item> MANAITA_SPEAR = optionalSpear(IntegrationSpears.MANAITA);

    /** Optional Tinkers' Construct modular spear; null unless tconstruct is installed. */
    public static RegistryObject<Item> TINKERS_SPEAR;

    public static final RegistryObject<CreativeModeTab> SPEARS_TAB = TABS.register("spears", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.spearcore_integration.spears"))
                    .icon(() -> new ItemStack(SpearCoreItems.NETHERITE_SPEAR.get()))
                    .displayItems((parameters, output) -> {
                        DISPLAY_ITEMS.forEach(item -> output.accept(item.get().getDefaultInstance()));
                        if (TINKERS_SPEAR != null) {
                            ItemStack display = com.spearcore.integration.forge.compat.tinkers.TinkersCompat.displayStack();
                            if (!display.isEmpty()) {
                                output.accept(display, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
                            }
                        }
                    })
                    .build()
    );

    private SpearcoreIntegrationItems() {
    }

    private static RegistryObject<Item> optionalSpear(SpearMaterial material) {
        if (!ModList.get().isLoaded(material.sourceMod())) {
            return null;
        }
        return spear(material);
    }

    private static RegistryObject<Item> optionalTip(SpearTip tip) {
        if (!ModList.get().isLoaded(tip.sourceMod())) {
            return null;
        }
        return tip(tip);
    }

    private static RegistryObject<Item> spear(SpearMaterial material) {
        RegistryObject<Item> item = ITEMS.register(material.id(),
                () -> new IntegrationSpearItem(
                        SpearStatsFactory.create(material),
                        material.id()
                ));
        DISPLAY_ITEMS.add(item);
        return item;
    }

    private static RegistryObject<Item> tip(SpearTip tip) {
        RegistryObject<Item> item = ITEMS.register(tip.id(), () -> {
            Item.Properties properties = new Item.Properties();
            if (tip.fireResistant()) {
                properties.fireResistant();
            }
            return new Item(properties);
        });
        DISPLAY_ITEMS.add(item);
        return item;
    }

    public static void register(IEventBus modEventBus) {
        // Register the optional Tinkers item only when its mod is present; classes in the
        // compat package are not loaded otherwise.
        if (ModList.get().isLoaded("tconstruct")) {
            TINKERS_SPEAR = com.spearcore.integration.forge.compat.tinkers.TinkersCompat.init(modEventBus, ITEMS);
        }
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
        modEventBus.addListener(EventPriority.LOWEST, SpearcoreIntegrationItems::addSpearsToSourceTabs);
    }

    private static void addSpearsToSourceTabs(BuildCreativeModeTabContentsEvent event) {
        addAfter(event, "betterend:thallasium_sword", THALLASIUM_SPEAR);
        addAfter(event, "betterend:terminite_sword", TERMINITE_SPEAR);
        addAfter(event, "betterend:aeternium_sword", AETERNIUM_SPEAR);
        addAfter(event, "betternether:cincinnasite_sword", CINCINNASITE_SPEAR);
        addAfter(event, "betternether:cincinnasite_sword_diamond", CINCINNASITE_DIAMOND_SPEAR);
        addAfter(event, "betternether:nether_ruby_sword", NETHER_RUBY_SPEAR);
        addAfter(event, "betternether:flaming_ruby_sword", FLAMING_RUBY_SPEAR);
        addAfter(event, "advancednetherite:netherite_iron_sword", NETHERITE_IRON_SPEAR);
        addAfter(event, "advancednetherite:netherite_gold_sword", NETHERITE_GOLD_SPEAR);
        addAfter(event, "advancednetherite:netherite_emerald_sword", NETHERITE_EMERALD_SPEAR);
        addAfter(event, "advancednetherite:netherite_diamond_sword", NETHERITE_DIAMOND_SPEAR);
        addAfter(event, "enderitemod:enderite_sword", ENDERITE_SPEAR);
        addAfter(event, "dragonloot:dragon_sword", DRAGON_SPEAR);
        addAfter(event, "iceandfire:dragonsteel_fire_sword", DRAGONSTEEL_FIRE_SPEAR);
        addAfter(event, "iceandfire:dragonsteel_ice_sword", DRAGONSTEEL_ICE_SPEAR);
        addAfter(event, "iceandfire:dragonsteel_lightning_sword", DRAGONSTEEL_LIGHTNING_SPEAR);
        addAfter(event, "twilightforest:steeleaf_sword", STEELEAF_SPEAR);
        addAfter(event, "twilightforest:ironwood_sword", IRONWOOD_SPEAR);
        addAfter(event, "twilightforest:knightmetal_sword", KNIGHTMETAL_SPEAR);
        addAfter(event, "twilightforest:fiery_sword", FIERY_SPEAR);
        addAfter(event, "projecte:dm_sword", DARK_MATTER_SPEAR);
        addAfter(event, "projecte:rm_sword", RED_MATTER_SPEAR);
        addAfter(event, "manaita_plus_legacy:manaita_sword", MANAITA_SPEAR);

        addAfter(event, "betterend:thallasium_sword_blade", THALLASIUM_SPEAR_TIP);
        addAfter(event, "betterend:terminite_sword_blade", TERMINITE_SPEAR_TIP);
        addAfter(event, "betterend:aeternium_sword_blade", AETERNIUM_SPEAR_TIP);
    }

    private static void addAfter(BuildCreativeModeTabContentsEvent event, String anchorId, RegistryObject<Item> itemHolder) {
        if (itemHolder == null) {
            return;
        }
        Item item = itemHolder.get();
        Item anchor = BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse(anchorId))
                .orElse(null);
        if (anchor == null) {
            return;
        }

        var entries = event.getEntries();
        ItemStack anchorStack = null;
        for (var entry : entries) {
            if (entry.getValue() == CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY) {
                continue;
            }
            if (entry.getKey().is(item)) {
                return;
            }
            if (anchorStack == null && entry.getKey().is(anchor)) {
                anchorStack = entry.getKey();
            }
        }
        if (anchorStack != null) {
            entries.putAfter(anchorStack, item.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        }
    }
}
