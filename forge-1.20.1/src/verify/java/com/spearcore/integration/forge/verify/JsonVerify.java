package com.spearcore.integration.forge.verify;

import com.google.common.collect.Multimap;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.spearcore.init.SpearStats;
import net.minecraft.spearcore.item.SpearItem;
import net.minecraftforge.common.util.FakePlayer;
import com.spearcore.integration.forge.compat.jsonthings.JsonSpearItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JsonVerify {

    private JsonVerify() {
    }

    public static void run(MinecraftServer server, TestReport r) {
        try {
            runTests(server, r);
        } catch (Throwable t) {
            r.error("jsonthings.tests", t);
        }
    }

    public static void runNoPack(MinecraftServer server, TestReport r) {
        try {
            checkTypeRegisteredAndNoItems(r);
            for (String bad : List.of("bad_unknown_field", "bad_negative_damage", "bad_unknown_spear_field",
                    "bad_stack_size", "bad_fractional_damage", "bad_missing_spear", "bad_string_number")) {
                ResourceLocation badId = new ResourceLocation("demo_pack", bad);
                r.check("jsonthings.nopack.rejected." + bad, BuiltInRegistries.ITEM.getOptional(badId).isEmpty(),
                        badId + " present=" + BuiltInRegistries.ITEM.getOptional(badId).isPresent());
            }
        } catch (Throwable t) {
            r.error("jsonthings.nopack", t);
        }
    }

    private static void checkTypeRegisteredAndNoItems(TestReport r) {
        boolean typeRegistered = dev.gigaherz.jsonthings.things.ThingRegistries.ITEM_TYPES
                .get(new ResourceLocation("spearcore_integration", "spear")) != null;
        boolean exampleAbsent = BuiltInRegistries.ITEM.getOptional(new ResourceLocation("demo_pack", "test_spear")).isEmpty()
                && BuiltInRegistries.ITEM.getOptional(new ResourceLocation("demo_pack", "test_spear_light")).isEmpty();
        r.check("jsonthings.nopack.type_registered", typeRegistered,
                "spearcore_integration:spear type registered=" + typeRegistered);
        r.check("jsonthings.nopack.no_example_items", exampleAbsent,
                "demo_pack example items absent=" + exampleAbsent);
    }

    private static void runTests(MinecraftServer server, TestReport r) {
        ServerLevel level = TestCombat.level(server);
        Vec3 base = TestCombat.buildArena(level);
        boolean typeRegistered = dev.gigaherz.jsonthings.things.ThingRegistries.ITEM_TYPES
                .get(new ResourceLocation("spearcore_integration", "spear")) != null;
        r.check("jsonthings.type.registered", typeRegistered,
                "spearcore_integration:spear type registered=" + typeRegistered);

        ResourceLocation idA = new ResourceLocation("demo_pack", "test_spear");
        ResourceLocation idB = new ResourceLocation("demo_pack", "test_spear_light");
        Item itemA = BuiltInRegistries.ITEM.get(idA);
        Item itemB = BuiltInRegistries.ITEM.get(idB);
        r.check("jsonthings.cold_start.types", itemA instanceof JsonSpearItem && itemA instanceof SpearItem
                        && itemB instanceof JsonSpearItem && itemB instanceof SpearItem,
                "A=" + idA + " class=" + itemA.getClass().getName() + " B=" + idB + " class=" + itemB.getClass().getName());
        if (!(itemA instanceof JsonSpearItem spearA) || !(itemB instanceof JsonSpearItem)) {
            return;
        }
        SpearItem spearB = (SpearItem) itemB;

        ItemStack stackA = new ItemStack(itemA);
        ItemStack stackB = new ItemStack(itemB);
        r.check("jsonthings.stack.max_stack_1", stackA.getMaxStackSize() == 1 && stackB.getMaxStackSize() == 1,
                "A=" + stackA.getMaxStackSize() + " B=" + stackB.getMaxStackSize());
        r.check("jsonthings.max_damage.single_source",
                stackA.getMaxDamage() == 350 && SpearStats.get(itemA).durability() == 350
                        && itemA.getMaxDamage() == 350
                        && stackB.getMaxDamage() == 180 && SpearStats.get(itemB).durability() == 180
                        && itemB.getMaxDamage() == 180,
                "A maxDamage item=" + itemA.getMaxDamage() + " stack=" + stackA.getMaxDamage()
                        + " stats=" + SpearStats.get(itemA).durability()
                        + " | B item=" + itemB.getMaxDamage() + " stack=" + stackB.getMaxDamage()
                        + " stats=" + SpearStats.get(itemB).durability());
        r.check("jsonthings.stats.mapping",
                SpearStats.get(itemA).attackDamageBonus() == 6.0F && SpearStats.get(itemA).damageMultiplier() == 1.25F
                        && SpearStats.get(itemB).attackDamageBonus() == 3.5F && SpearStats.get(itemB).damageMultiplier() == 0.8F
                        && spearA.getDamageMultiplier() == 1.25F && spearB.getDamageMultiplier() == 0.8F,
                "A bonus=" + SpearStats.get(itemA).attackDamageBonus()
                        + " chargeMultiplier=" + spearA.getDamageMultiplier()
                        + " B bonus=" + SpearStats.get(itemB).attackDamageBonus()
                        + " chargeMultiplier=" + spearB.getDamageMultiplier());

        Multimap<Attribute, AttributeModifier> attrsA = stackA.getAttributeModifiers(EquipmentSlot.MAINHAND);
        Multimap<Attribute, AttributeModifier> attrsB = stackB.getAttributeModifiers(EquipmentSlot.MAINHAND);
        double attackA = sum(attrsA, Attributes.ATTACK_DAMAGE);
        double attackB = sum(attrsB, Attributes.ATTACK_DAMAGE);
        r.check("jsonthings.attributes.bonus",
                Math.abs(attackA - 6.0D) < 0.001D && Math.abs(attackB - 3.5D) < 0.001D
                        && attackA > attackB && !attrsA.get(Attributes.ATTACK_SPEED).isEmpty(),
                "A attackModifier=" + attackA + " B attackModifier=" + attackB
                        + " A speedModifier=" + attrsA.get(Attributes.ATTACK_SPEED));

        // Crafting recipes from the Thing Pack data pack.
        checkRecipe(server, level, r, "test_spear", "diamond", itemA, 2, 4, 6);
        checkRecipe(server, level, r, "test_spear_light", "copper_ingot", itemB, 1, 4, 6);

        // Real stab attacks: A has higher attack damage bonus than B.
        double stabA = stabDamage(level, base, spearA, stackA);
        double stabB = stabDamage(level, base, spearB, stackB);
        r.check("jsonthings.combat.stab_works", stabA > 0.0D && stabB > 0.0D,
                "health lost A=" + stabA + " B=" + stabB);
        r.check("jsonthings.combat.attack_bonus_difference", stabA > stabB + 1.0D,
                "health lost A=" + stabA + " B=" + stabB);

        // Real charge attacks: charge_damage_multiplier affects the motion-scaled charge bonus.
        double chargeA = chargeDamage(level, base, spearA, stackA, 0.3D, 60);
        double chargeB = chargeDamage(level, base, spearB, stackB, 0.3D, 60);
        r.check("jsonthings.combat.charge_works", chargeA > 0.0D && chargeB > 0.0D,
                "health lost A=" + chargeA + " B=" + chargeB);
        r.check("jsonthings.combat.charge_multiplier_difference", chargeA > chargeB + 2.0D,
                "health lost A=" + chargeA + " B=" + chargeB + " (motion=6 blocks/s)");

        // Dedicated durability on a real hit (single hit loses exactly 1 from max_damage).
        ItemStack durabilityStack = new ItemStack(itemA);
        FakePlayer attacker = TestCombat.player(level, base);
        TestCombat.equip(attacker, durabilityStack);
        Zombie target = TestCombat.target(level, base, 3.0D, 200.0F);
        boolean hit = TestCombat.stab(spearA, attacker, durabilityStack);
        r.check("jsonthings.durability.loss_one", hit && durabilityStack.getDamageValue() == 1,
                "hit=" + hit + " damage=" + durabilityStack.getDamageValue() + "/" + durabilityStack.getMaxDamage());

        // Unsupported fields and invalid definitions must not exist.
        for (String bad : List.of("bad_unknown_field", "bad_negative_damage", "bad_unknown_spear_field",
                "bad_stack_size", "bad_fractional_damage", "bad_missing_spear", "bad_string_number")) {
            ResourceLocation badId = new ResourceLocation("demo_pack", bad);
            r.check("jsonthings.rejected." + bad, BuiltInRegistries.ITEM.getOptional(badId).isEmpty(),
                    badId + " present=" + BuiltInRegistries.ITEM.getOptional(badId).isPresent());
        }
        r.check("jsonthings.duplicate_or_valid_untouched", itemA == BuiltInRegistries.ITEM.get(idA)
                        && new ItemStack(itemA).getMaxDamage() == 350,
                "registry item=" + itemA + " maxDamage=" + new ItemStack(itemA).getMaxDamage());
        Item diamond = BuiltInRegistries.ITEM.get(new ResourceLocation("minecraft", "diamond"));
        r.check("jsonthings.rejected.duplicate_registry_id",
                diamond == Items.DIAMOND && !(diamond instanceof JsonSpearItem),
                "minecraft:diamond class=" + diamond.getClass().getName());

        target.discard();
        stackA = null;
        stackB = null;
    }

    private static double sum(Multimap<Attribute, AttributeModifier> attrs, Attribute attribute) {
        return attrs.get(attribute).stream().mapToDouble(AttributeModifier::getAmount).sum();
    }

    private static void checkRecipe(MinecraftServer server, ServerLevel level, TestReport r, String name,
                                    String special, Item expected, int specialSlot, int ironSlot, int stickSlot) {
        ResourceLocation id = new ResourceLocation("demo_pack", name);
        Optional<? extends net.minecraft.world.item.crafting.Recipe<?>> raw = server.getRecipeManager().byKey(id);
        r.check("jsonthings.recipe.registered." + name, raw.isPresent(), "recipe=" + raw);
        if (raw.isEmpty()) {
            return;
        }
        Grid grid = new Grid();
        grid.setItem(specialSlot, new ItemStack("diamond".equals(special) ? Items.DIAMOND : Items.COPPER_INGOT));
        grid.setItem(ironSlot, new ItemStack(Items.IRON_INGOT));
        grid.setItem(stickSlot, new ItemStack(Items.STICK));
        Optional<CraftingRecipe> match = server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level);
        boolean ok = match.isPresent() && match.get().assemble(grid, server.registryAccess()).getItem() == expected;
        r.check("jsonthings.recipe.matches." + name, ok,
                "matched=" + match.map(m -> m.getId().toString()).orElse("none")
                        + " result=" + match.map(m -> m.assemble(grid, server.registryAccess()).toString()).orElse("none"));
    }

    private static double stabDamage(ServerLevel level, Vec3 base, SpearItem spear, ItemStack stack) {
        FakePlayer attacker = TestCombat.player(level, base);
        TestCombat.equip(attacker, stack.copy());
        Zombie target = TestCombat.target(level, base, 3.0D, 500.0F);
        float before = target.getHealth();
        boolean hit = TestCombat.stab(spear, attacker, attacker.getMainHandItem());
        float after = target.getHealth();
        target.discard();
        return hit ? before - after : 0.0D;
    }

    private static double chargeDamage(ServerLevel level, Vec3 base, SpearItem spear, ItemStack stack,
                                       double forwardSpeed, int elapsedTicks) {
        FakePlayer attacker = TestCombat.player(level, base);
        TestCombat.equip(attacker, stack.copy());
        Zombie target = TestCombat.target(level, base, 3.0D, 500.0F);
        float before = target.getHealth();
        TestCombat.charge(spear, attacker, attacker.getMainHandItem(), forwardSpeed, elapsedTicks);
        float after = target.getHealth();
        target.discard();
        return before - after;
    }

    private static final class Grid implements CraftingContainer {
        private final NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);

        @Override
        public int getWidth() {
            return 3;
        }

        @Override
        public int getHeight() {
            return 3;
        }

        @Override
        public List<ItemStack> getItems() {
            return items;
        }

        @Override
        public int getContainerSize() {
            return 9;
        }

        @Override
        public boolean isEmpty() {
            return items.stream().allMatch(ItemStack::isEmpty);
        }

        @Override
        public ItemStack getItem(int index) {
            return items.get(index);
        }

        @Override
        public ItemStack removeItem(int index, int count) {
            ItemStack stack = items.get(index);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            if (stack.getCount() <= count) {
                items.set(index, ItemStack.EMPTY);
                return stack;
            }
            return stack.split(count);
        }

        @Override
        public ItemStack removeItemNoUpdate(int index) {
            ItemStack stack = items.get(index);
            items.set(index, ItemStack.EMPTY);
            return stack;
        }

        @Override
        public void setItem(int index, ItemStack stack) {
            items.set(index, stack);
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            items.clear();
        }

        @Override
        public void fillStackedContents(StackedContents contents) {
            for (ItemStack stack : items) {
                contents.accountStack(stack);
            }
        }
    }
}
