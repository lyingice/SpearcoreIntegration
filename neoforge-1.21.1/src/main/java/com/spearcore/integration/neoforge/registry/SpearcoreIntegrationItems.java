package com.spearcore.integration.neoforge.registry;

import com.spearcore.integration.SpearcoreIntegration;
import com.spearcore.integration.neoforge.item.IntegrationSpearItem;
import com.spearcore.integration.neoforge.item.SpearStatsFactory;
import com.spearcore.integration.spear.IntegrationSpears;
import com.spearcore.integration.spear.SpearMaterial;
import com.spearcore.integration.spear.SpearTip;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.spearcore.init.SpearCoreItems;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.21.1 物品与创造栏注册。
 */
public final class SpearcoreIntegrationItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(SpearcoreIntegration.MOD_ID);

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SpearcoreIntegration.MOD_ID);

    private static final List<DeferredItem<Item>> DISPLAY_ITEMS = new ArrayList<>();

    public static final DeferredItem<Item> THALLASIUM_SPEAR = optionalSpear(IntegrationSpears.THALLASIUM);
    public static final DeferredItem<Item> TERMINITE_SPEAR = optionalSpear(IntegrationSpears.TERMINITE);
    public static final DeferredItem<Item> AETERNIUM_SPEAR = optionalSpear(IntegrationSpears.AETERNIUM);
    public static final DeferredItem<Item> THALLASIUM_SPEAR_TIP = optionalTip(IntegrationSpears.THALLASIUM_TIP);
    public static final DeferredItem<Item> TERMINITE_SPEAR_TIP = optionalTip(IntegrationSpears.TERMINITE_TIP);
    public static final DeferredItem<Item> AETERNIUM_SPEAR_TIP = optionalTip(IntegrationSpears.AETERNIUM_TIP);
    public static final DeferredItem<Item> CINCINNASITE_SPEAR = optionalSpear(IntegrationSpears.CINCINNASITE);
    public static final DeferredItem<Item> CINCINNASITE_DIAMOND_SPEAR = optionalSpear(IntegrationSpears.CINCINNASITE_DIAMOND);
    public static final DeferredItem<Item> NETHER_RUBY_SPEAR = optionalSpear(IntegrationSpears.NETHER_RUBY);
    public static final DeferredItem<Item> FLAMING_RUBY_SPEAR = optionalSpear(IntegrationSpears.FLAMING_RUBY);
    public static final DeferredItem<Item> NETHERITE_IRON_SPEAR = optionalSpear(IntegrationSpears.NETHERITE_IRON);
    public static final DeferredItem<Item> NETHERITE_GOLD_SPEAR = optionalSpear(IntegrationSpears.NETHERITE_GOLD);
    public static final DeferredItem<Item> NETHERITE_EMERALD_SPEAR = optionalSpear(IntegrationSpears.NETHERITE_EMERALD);
    public static final DeferredItem<Item> NETHERITE_DIAMOND_SPEAR = optionalSpear(IntegrationSpears.NETHERITE_DIAMOND);
    public static final DeferredItem<Item> ENDERITE_SPEAR = optionalSpear(IntegrationSpears.ENDERITE);
    public static final DeferredItem<Item> DRAGON_SPEAR = optionalSpear(IntegrationSpears.DRAGON);
    public static final DeferredItem<Item> DRAGONSTEEL_FIRE_SPEAR = optionalSpear(IntegrationSpears.DRAGONSTEEL_FIRE);
    public static final DeferredItem<Item> DRAGONSTEEL_ICE_SPEAR = optionalSpear(IntegrationSpears.DRAGONSTEEL_ICE);
    public static final DeferredItem<Item> DRAGONSTEEL_LIGHTNING_SPEAR = optionalSpear(IntegrationSpears.DRAGONSTEEL_LIGHTNING);
    public static final DeferredItem<Item> STEELEAF_SPEAR = optionalSpear(IntegrationSpears.STEELEAF);
    public static final DeferredItem<Item> IRONWOOD_SPEAR = optionalSpear(IntegrationSpears.IRONWOOD);
    public static final DeferredItem<Item> KNIGHTMETAL_SPEAR = optionalSpear(IntegrationSpears.KNIGHTMETAL);
    public static final DeferredItem<Item> FIERY_SPEAR = optionalSpear(IntegrationSpears.FIERY);
    public static final DeferredItem<Item> DARK_MATTER_SPEAR = optionalSpear(IntegrationSpears.DARK_MATTER);
    public static final DeferredItem<Item> RED_MATTER_SPEAR = optionalSpear(IntegrationSpears.RED_MATTER);
    public static final DeferredItem<Item> MANAITA_SPEAR = optionalSpear(IntegrationSpears.MANAITA);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SPEARS_TAB = TABS.register("spears", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.spearcore_integration.spears"))
                    .icon(() -> new ItemStack(SpearCoreItems.NETHERITE_SPEAR.get()))
                    .displayItems((parameters, output) ->
                            DISPLAY_ITEMS.forEach(item -> output.accept(displayStack(item.get(), parameters))))
                    .build()
    );

    private SpearcoreIntegrationItems() {
    }

    private static DeferredItem<Item> optionalSpear(SpearMaterial material) {
        if (!ModList.get().isLoaded(material.sourceMod())) {
            return null;
        }
        return spear(material);
    }

    private static DeferredItem<Item> optionalTip(SpearTip tip) {
        if (!ModList.get().isLoaded(tip.sourceMod())) {
            return null;
        }
        return tip(tip);
    }

    private static DeferredItem<Item> spear(SpearMaterial material) {
        DeferredItem<Item> item = ITEMS.register(material.id(),
                () -> new IntegrationSpearItem(
                        SpearStatsFactory.create(material),
                        material.id()
                ));
        DISPLAY_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> tip(SpearTip tip) {
        DeferredItem<Item> item = ITEMS.register(tip.id(), () -> {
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

    private static void addAfter(BuildCreativeModeTabContentsEvent event, String anchorId, DeferredItem<Item> itemHolder) {
        if (itemHolder == null) {
            return;
        }
        Item item = itemHolder.get();
        Item anchor = BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse(anchorId))
                .orElse(null);
        if (anchor == null) {
            return;
        }

        ItemStack anchorStack = null;
        for (ItemStack entry : event.getParentEntries()) {
            if (entry.is(item)) {
                return;
            }
            if (anchorStack == null && entry.is(anchor)) {
                anchorStack = entry;
            }
        }
        if (anchorStack != null) {
            event.insertAfter(anchorStack, displayStack(item, event.getParameters()), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        }
    }

    private static ItemStack displayStack(Item item, CreativeModeTab.ItemDisplayParameters parameters) {
        ItemStack stack = item.getDefaultInstance();
        if (item instanceof IntegrationSpearItem spear) {
            spear.applyRubyFire(stack, parameters.holders());
        }
        var enchantment = matches(item, STEELEAF_SPEAR) ? Enchantments.LOOTING
                : matches(item, IRONWOOD_SPEAR) ? Enchantments.KNOCKBACK : null;
        if (enchantment != null) {
            parameters.holders().lookupOrThrow(Registries.ENCHANTMENT).get(enchantment)
                    .ifPresent(holder -> stack.enchant(holder, enchantment.equals(Enchantments.LOOTING) ? 2 : 1));
        }
        return stack;
    }

    private static boolean matches(Item item, DeferredItem<Item> holder) {
        return holder != null && item == holder.get();
    }
}
