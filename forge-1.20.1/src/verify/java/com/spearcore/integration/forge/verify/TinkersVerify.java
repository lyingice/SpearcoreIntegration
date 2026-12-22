package com.spearcore.integration.forge.verify;

import com.google.common.collect.Multimap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.spearcore.item.SpearItem;
import net.minecraftforge.common.util.FakePlayer;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.material.MaterialRecipe;
import slimeknights.tconstruct.library.recipe.material.MaterialRecipeCache;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.recipe.tinkerstation.building.ToolBuildingRecipe;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolMaterialHook;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolPartsHook;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayout;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayoutLoader;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.tables.recipe.TinkerStationRepairRecipe;
import slimeknights.tconstruct.tools.TinkerToolParts;
import com.spearcore.integration.forge.compat.tinkers.TinkersCompat;
import com.spearcore.integration.forge.compat.tinkers.TinkersSpearItem;

import java.util.List;
import java.util.Map;

public final class TinkersVerify {

    private TinkersVerify() {
    }

    public static void run(MinecraftServer server, TestReport r) {
        try {
            runTests(server, r);
        } catch (Throwable t) {
            r.error("tinkers.tests", t);
        }
    }

    private static void runTests(MinecraftServer server, TestReport r) {
        ServerLevel level = TestCombat.level(server);
        Vec3 base = TestCombat.buildArena(level);
        MaterialId iron = new MaterialId("tconstruct", "iron");
        MaterialId wood = new MaterialId("tconstruct", "wood");

        Item item = BuiltInRegistries.ITEM.get(TinkersCompat.ITEM_ID);
        r.check("tinkers.item.registered", item instanceof TinkersSpearItem && item instanceof SpearItem,
                "item=" + BuiltInRegistries.ITEM.getKey(item) + " class=" + item.getClass().getName());
        if (!(item instanceof TinkersSpearItem spear)) {
            return;
        }
        IModifiable modifiable = (IModifiable) spear;
        ToolDefinition definition = modifiable.getToolDefinition();
        r.check("tinkers.definition.loaded", definition.isDataLoaded(),
                "definition=" + definition.getId() + " loaded=" + definition.isDataLoaded());
        List<MaterialStatsId> stats = ToolMaterialHook.stats(definition);
        List<Item> parts = ToolPartsHook.parts(definition).stream().map(p -> p.asItem()).toList();
        Item head = BuiltInRegistries.ITEM.get(TinkersCompat.HEAD_ID);
        r.check("tinkers.definition.parts",
                stats.size() == 3 && parts.size() == 3
                        && parts.get(0) == head
                        && parts.get(1) == TinkerToolParts.toolHandle.get()
                        && parts.get(2) == TinkerToolParts.toolHandle.get(),
                "stats=" + stats + " parts=" + parts.stream().map(i -> BuiltInRegistries.ITEM.getKey(i)).toList());

        verifyPartRecipes(server, level, head, iron, r);

        StationSlotLayout layout = StationSlotLayoutLoader.getInstance().get(TinkersCompat.ITEM_ID);
        boolean layoutOk = layout != StationSlotLayout.EMPTY && layout.getInputSlots().size() == 3
                && layout.getInputSlots().get(0).isValid(((ToolPartItem) BuiltInRegistries.ITEM.get(TinkersCompat.HEAD_ID)).withMaterial(iron))
                && layout.getInputSlots().get(1).isValid(TinkerToolParts.toolHandle.get().withMaterial(wood))
                && layout.getInputSlots().get(2).isValid(TinkerToolParts.toolHandle.get().withMaterial(iron));
        r.check("tinkers.station_layout.loaded", layoutOk,
                "layout=" + layout.getTranslationKey() + " inputs=" + layout.getInputSlots().size());

        ToolBuildingRecipe building = null;
        for (ITinkerStationRecipe recipe : server.getRecipeManager().getAllRecipesFor(
                slimeknights.tconstruct.library.recipe.TinkerRecipeTypes.TINKER_STATION.get())) {
            if (recipe instanceof ToolBuildingRecipe toolRecipe && toolRecipe.getOutput().asItem() == spear) {
                building = toolRecipe;
            }
        }
        r.check("tinkers.tool_recipe.registered", building != null,
                "recipe=" + (building == null ? "missing" : building.getId()));
        if (building == null) {
            return;
        }

        ItemStack stackIron = build(building, level, server, spear, iron, wood, iron, r, "iron_head_wood_handle");
        ItemStack stackWood = build(building, level, server, spear, wood, iron, wood, r, "wood_head_iron_handle");
        if (stackIron.isEmpty() || stackWood.isEmpty()) {
            return;
        }
        ToolStack toolIron = ToolStack.from(stackIron);
        ToolStack toolWood = ToolStack.from(stackWood);
        r.check("tinkers.build.stack_initialized", ToolStack.isInitialized(stackIron) && ToolStack.isInitialized(stackWood),
                "materials=" + toolIron.getMaterials() + " / " + toolWood.getMaterials());
        r.check("tinkers.dynamic_materials_same_item",
                stackIron.getItem() == spear && stackWood.getItem() == spear
                        && toolIron.getMaterials().get(0).getId().equals(iron)
                        && toolIron.getMaterials().get(1).getId().equals(wood)
                        && toolIron.getMaterials().get(2).getId().equals(iron)
                        && toolWood.getMaterials().get(0).getId().equals(wood)
                        && toolWood.getMaterials().get(1).getId().equals(iron),
                "sameItem=" + (stackIron.getItem() == stackWood.getItem())
                        + " A=" + toolIron.getMaterials() + " B=" + toolWood.getMaterials());

        float ironAtk = toolIron.getStats().get(ToolStats.ATTACK_DAMAGE);
        float woodAtk = toolWood.getStats().get(ToolStats.ATTACK_DAMAGE);
        float ironSpd = toolIron.getStats().get(ToolStats.ATTACK_SPEED);
        float woodSpd = toolWood.getStats().get(ToolStats.ATTACK_SPEED);
        int ironDur = toolIron.getStats().getInt(ToolStats.DURABILITY);
        int woodDur = toolWood.getStats().getInt(ToolStats.DURABILITY);
        r.info("tinkers.stats.iron_head_wood_handle", "attack=" + ironAtk + " speed=" + ironSpd + " durability=" + ironDur);
        r.info("tinkers.stats.wood_head_iron_handle", "attack=" + woodAtk + " speed=" + woodSpd + " durability=" + woodDur);
        r.check("tinkers.materials_change_stats", ironAtk > woodAtk && ironDur != woodDur,
                "iron attack=" + ironAtk + " wood attack=" + woodAtk + " iron dur=" + ironDur + " wood dur=" + woodDur);

        // Compare with same-material Tinkers melee tools: spear must not win damage AND speed AND reach.
        float spearDamage = toolIron.getStats().get(ToolStats.ATTACK_DAMAGE);
        float spearSpeed = toolIron.getStats().get(ToolStats.ATTACK_SPEED);
        ToolStack dagger = ToolStack.createTool(BuiltInRegistries.ITEM.get(new ResourceLocation("tconstruct", "dagger")),
                ((IModifiable) BuiltInRegistries.ITEM.get(new ResourceLocation("tconstruct", "dagger"))).getToolDefinition(),
                new MaterialNBT(List.<MaterialVariant>of(MaterialVariant.of((MaterialVariantId) iron), MaterialVariant.of((MaterialVariantId) wood))));
        ToolStack sword = ToolStack.createTool(BuiltInRegistries.ITEM.get(new ResourceLocation("tconstruct", "sword")),
                ((IModifiable) BuiltInRegistries.ITEM.get(new ResourceLocation("tconstruct", "sword"))).getToolDefinition(),
                new MaterialNBT(List.<MaterialVariant>of(MaterialVariant.of((MaterialVariantId) iron), MaterialVariant.of((MaterialVariantId) wood), MaterialVariant.of((MaterialVariantId) wood))));
        float daggerDamage = dagger.getStats().get(ToolStats.ATTACK_DAMAGE);
        float daggerSpeed = dagger.getStats().get(ToolStats.ATTACK_SPEED);
        float swordDamage = sword.getStats().get(ToolStats.ATTACK_DAMAGE);
        float swordSpeed = sword.getStats().get(ToolStats.ATTACK_SPEED);
        r.info("tinkers.balance.compare", "spear=" + spearDamage + "/" + spearSpeed + "/reach" + spear.getMaxRange()
                + " dagger=" + daggerDamage + "/" + daggerSpeed + " sword=" + swordDamage + "/" + swordSpeed);
        r.check("tinkers.balance.not_dominating_melee",
                spearDamage < daggerDamage && spearSpeed < daggerSpeed
                        && spearDamage < swordDamage && spearSpeed < swordSpeed
                        && spear.getMaxRange() > 3.0F,
                "spear damage=" + spearDamage + " speed=" + spearSpeed + " reach=" + spear.getMaxRange()
                        + " dagger=" + daggerDamage + "/" + daggerSpeed + " sword=" + swordDamage + "/" + swordSpeed);
        r.check("tinkers.baseline.action_stats", spear.getMaxRange() == 4.5F && spear.getDamageMultiplier() == 0.95F
                        && spear.dealsKnockback() && spear.dismounts(),
                "range=" + spear.getMaxRange() + " damageMultiplier=" + spear.getDamageMultiplier()
                        + " knockback=" + spear.dealsKnockback() + " dismounts=" + spear.dismounts());

        ItemStack renderStack = spear.getRenderTool();
        boolean renderOk = renderStack.getItem() == spear && renderStack.getTag() != null
                && renderStack.getTag().contains("tic_materials", 9)
                && renderStack.getTag().getBoolean("tic_display");
        r.check("tinkers.creative.display_stack_valid", renderOk,
                "renderStack=" + renderStack + " nbt=" + renderStack.getTag());
        List<ItemStack> creativeVariants = new java.util.ArrayList<>();
        slimeknights.tconstruct.library.tools.helper.ToolBuildHandler.addVariants(creativeVariants::add, spear, "");
        boolean variantsOk = !creativeVariants.isEmpty()
                && creativeVariants.stream().allMatch(ToolStack::isInitialized)
                && creativeVariants.stream().allMatch(st -> st.getItem() == spear);
        r.check("tinkers.creative.tinkers_tab_variants", variantsOk,
                "variants=" + creativeVariants.size() + " sample=" + (creativeVariants.isEmpty() ? "none" : creativeVariants.get(0)));

        Multimap<Attribute, AttributeModifier> attrs = stackIron.getAttributeModifiers(EquipmentSlot.MAINHAND);
        double attrAttack = attrs.get(Attributes.ATTACK_DAMAGE).stream().mapToDouble(AttributeModifier::getAmount).sum();
        r.check("tinkers.attributes.from_tool_stack",
                Math.abs(attrAttack - ironAtk) < 0.001D && !attrs.get(Attributes.ATTACK_SPEED).isEmpty(),
                "attribute attack=" + attrAttack + " stat attack=" + ironAtk + " speedMods=" + attrs.get(Attributes.ATTACK_SPEED));

        // ---- real stab, durability, broken state, station repair ----
        FakePlayer attacker = TestCombat.player(level, base);
        TestCombat.equip(attacker, stackIron);
        Zombie target = TestCombat.target(level, base, 3.0D, 200.0F);
        float beforeStab = target.getHealth();
        int damageBefore = toolIron.getDamage();
        boolean hit = TestCombat.stab(spear, attacker, stackIron);
        float afterStab = target.getHealth();
        int damageAfter = ToolStack.from(stackIron).getDamage();
        r.check("tinkers.attack.stab_hits", hit && afterStab < beforeStab,
                "hit=" + hit + " health " + beforeStab + "->" + afterStab);
        boolean hasDurabilityTag = stackIron.is(slimeknights.tconstruct.common.TinkerTags.Items.DURABILITY);
        boolean creative = attacker.getAbilities().instabuild;
        r.check("tinkers.attack.hit_costs_durability", damageAfter == damageBefore + 1,
                "damage " + damageBefore + "->" + damageAfter + " durabilityTag=" + hasDurabilityTag
                        + " creative=" + creative);
        r.check("tinkers.attack.attribute_applied",
                attacker.getAttributeValue(Attributes.ATTACK_DAMAGE) > 1.5D,
                "player attack attribute=" + attacker.getAttributeValue(Attributes.ATTACK_DAMAGE));

        // Broken: drive the last durability point through a real hit, then verify the tool
        // stays in the stack and can no longer deal stab or charge damage.
        int durability = toolIron.getStats().getInt(ToolStats.DURABILITY);
        toolIron.setDamage(durability - 1);
        FakePlayer breakingAttacker = TestCombat.player(level, base);
        TestCombat.equip(breakingAttacker, stackIron);
        TestCombat.resetTarget(target, 200.0F);
        float breakingBefore = target.getHealth();
        boolean breakingHit = TestCombat.stab(spear, breakingAttacker, stackIron);
        float breakingAfter = target.getHealth();
        ToolStack brokenTool = ToolStack.from(stackIron);
        r.check("tinkers.broken.real_hit_breaks_tool",
                breakingHit && breakingAfter < breakingBefore && brokenTool.isBroken()
                        && !stackIron.isEmpty() && stackIron.getItem() == spear,
                "hit=" + breakingHit + " health " + breakingBefore + "->" + breakingAfter
                        + " broken=" + brokenTool.isBroken() + " stackEmpty=" + stackIron.isEmpty()
                        + " damage=" + brokenTool.getDamage() + "/" + durability);
        r.check("tinkers.broken.state", brokenTool.isBroken() && !stackIron.isEmpty() && stackIron.getCount() == 1
                        && stackIron.getAttributeModifiers(EquipmentSlot.MAINHAND).isEmpty(),
                "broken=" + brokenTool.isBroken() + " stackEmpty=" + stackIron.isEmpty() + " count=" + stackIron.getCount()
                        + " attrs=" + stackIron.getAttributeModifiers(EquipmentSlot.MAINHAND));
        FakePlayer brokenAttacker = TestCombat.player(level, base);
        TestCombat.equip(brokenAttacker, stackIron);
        TestCombat.resetTarget(target, 200.0F);
        float brokenBefore = target.getHealth();
        boolean brokenStab = TestCombat.stab(spear, brokenAttacker, stackIron);
        float brokenAfter = target.getHealth();
        r.check("tinkers.broken.stab_deals_no_damage", !brokenStab && brokenAfter == brokenBefore,
                "returned=" + brokenStab + " health " + brokenBefore + "->" + brokenAfter);
        FakePlayer brokenCharger = TestCombat.player(level, base);
        TestCombat.equip(brokenCharger, stackIron);
        TestCombat.resetTarget(target, 200.0F);
        float brokenChargeBefore = target.getHealth();
        TestCombat.charge(spear, brokenCharger, stackIron, 0.3D, 60);
        float brokenChargeAfter = target.getHealth();
        r.check("tinkers.broken.charge_deals_no_damage", brokenChargeAfter == brokenChargeBefore,
                "health " + brokenChargeBefore + "->" + brokenChargeAfter);

        // Station repair with an iron ingot.
        TinkerStationRepairRecipe repairRecipe = findRepairRecipe(server);
        r.check("tinkers.repair.recipe_present", repairRecipe != null, "station repair recipe=" + repairRecipe);
        if (repairRecipe != null) {
            ItemStack ironIngot = new ItemStack(Items.IRON_INGOT);
            MaterialRecipe materialRecipe = MaterialRecipeCache.findRecipe(ironIngot);
            r.info("tinkers.repair.input_material",
                    materialRecipe == null ? "null" : materialRecipe.getMaterial().toString());
            StationContainer repairContainer = new StationContainer(stackIron, new ItemStack[]{ironIngot}, materialRecipe);
            boolean matchesRepair = repairRecipe.matches(repairContainer, level);
            r.check("tinkers.repair.matches", matchesRepair,
                    "tinkerable=" + stackIron + " input=iron_ingot material="
                            + (materialRecipe == null ? "null" : materialRecipe.getMaterial()));
            if (matchesRepair) {
                var repairResult = repairRecipe.getValidatedResult(repairContainer, server.registryAccess());
                boolean repairOk = repairResult.isSuccess() && repairResult.getResult() != null;
                r.check("tinkers.repair.result", repairOk, "result=" + repairResult.getResult());
                if (repairOk) {
                    ItemStack repaired = repairResult.getResult().getStack();
                    ToolStack repairedTool = ToolStack.from(repaired);
                    r.check("tinkers.repair.clears_broken", !repairedTool.isBroken() && repairedTool.getDamage() < durability,
                            "broken=" + repairedTool.isBroken() + " damage=" + repairedTool.getDamage() + "/" + durability);
                    FakePlayer repairedAttacker = TestCombat.player(level, base);
                    TestCombat.equip(repairedAttacker, repaired);
                    TestCombat.resetTarget(target, 200.0F);
                    float repairedBefore = target.getHealth();
                    boolean repairedHit = TestCombat.stab(spear, repairedAttacker, repaired);
                    float repairedAfter = target.getHealth();
                    r.check("tinkers.repair.hit_works_again", repairedHit && repairedAfter < repairedBefore,
                            "hit=" + repairedHit + " health " + repairedBefore + "->" + repairedAfter);
                }
            }
        }

        // ---- real charge hit ----
        ItemStack chargeStack = build(building, level, server, spear, iron, wood, iron, r, "charge");
        if (!chargeStack.isEmpty()) {
            FakePlayer charger = TestCombat.player(level, base);
            TestCombat.equip(charger, chargeStack);
            TestCombat.resetTarget(target, 200.0F);
            float chargeBefore = target.getHealth();
            TestCombat.charge(spear, charger, chargeStack, 0.6D, 60);
            float chargeAfter = target.getHealth();
            r.check("tinkers.attack.charge_hits", chargeAfter < chargeBefore,
                    "health " + chargeBefore + "->" + chargeAfter + " (motion=12 blocks/s)");
        }

        ItemStack fastHead = build(building, level, server, spear, new MaterialId("tconstruct", "cobalt"), wood, iron, r, "cobalt_head");
        ItemStack fastHandle = build(building, level, server, spear, iron, wood, new MaterialId("tconstruct", "cobalt"), r, "cobalt_handle");
        if (!fastHead.isEmpty() && !fastHandle.isEmpty()) {
            float ironMultiplier = spear.chargeMultiplier(stackIron);
            float woodMultiplier = spear.chargeMultiplier(stackWood);
            float cobaltMultiplier = spear.chargeMultiplier(fastHead);
            r.check("tinkers.charge.multiplier_from_head_only",
                    ironMultiplier == 0.95F && woodMultiplier == 0.8F && cobaltMultiplier == 1.2F
                            && spear.chargeMultiplier(fastHandle) == ironMultiplier,
                    "iron=" + ironMultiplier + " wood=" + woodMultiplier + " cobalt=" + cobaltMultiplier
                            + " cobalt handle=" + spear.chargeMultiplier(fastHandle));
            double ironCharge = controlledHit(level, base, spear, fastHandle, true);
            double cobaltCharge = controlledHit(level, base, spear, fastHead, true);
            double ironStab = controlledHit(level, base, spear, fastHandle, false);
            double cobaltStab = controlledHit(level, base, spear, fastHead, false);
            r.check("tinkers.charge.material_changes_only_charge_hit",
                    ironCharge > 0 && cobaltCharge > ironCharge && ironStab > 0 && Math.abs(cobaltStab - ironStab) < 0.001,
                    "charge iron/cobalt=" + ironCharge + "/" + cobaltCharge + ", stab iron/cobalt=" + ironStab + "/" + cobaltStab);
        }

        // ---- modifiers ----
        ItemStack sharpBase = build(building, level, server, spear, iron, wood, iron, r, "sharpness_base");
        ItemStack sharpTool = build(building, level, server, spear, iron, wood, iron, r, "sharpness_tool");
        if (!sharpBase.isEmpty() && !sharpTool.isEmpty()) {
            ToolStack sharpBaseTool = ToolStack.from(sharpBase);
            ToolStack sharpToolStack = ToolStack.from(sharpTool);
            float baseAttack = sharpBaseTool.getStats().get(ToolStats.ATTACK_DAMAGE);
            sharpToolStack.addModifier(new ModifierId("tconstruct", "sharpness"), 3);
            float boostedAttack = sharpToolStack.getStats().get(ToolStats.ATTACK_DAMAGE);
            r.check("tinkers.modifier.sharpness_changes_stat", boostedAttack > baseAttack,
                    "attack " + baseAttack + "->" + boostedAttack);
            double baseDealt = stabDamage(level, base, spear, sharpBase, sharpBaseTool);
            double boostedDealt = stabDamage(level, base, spear, sharpTool, sharpToolStack);
            r.check("tinkers.modifier.sharpness_changes_hit_damage", boostedDealt > baseDealt + 0.5D,
                    "health lost base=" + baseDealt + " sharpness3=" + boostedDealt);
        }

        ItemStack fieryStack = build(building, level, server, spear, iron, wood, iron, r, "fiery");
        if (!fieryStack.isEmpty()) {
            ToolStack fieryTool = ToolStack.from(fieryStack);
            fieryTool.addModifier(new ModifierId("tconstruct", "fiery"), 1);
            FakePlayer fieryAttacker = TestCombat.player(level, base);
            TestCombat.equip(fieryAttacker, fieryStack);
            Zombie fieryTarget = TestCombat.target(level, base, 3.0D, 200.0F);
            boolean fieryHit = TestCombat.stab(spear, fieryAttacker, fieryStack);
            r.check("tinkers.modifier.fiery_hit_callback", fieryHit && fieryTarget.getRemainingFireTicks() > 0,
                    "hit=" + fieryHit + " fireTicks=" + fieryTarget.getRemainingFireTicks());
            fieryTarget.discard();
        }

        ItemStack reinforcedStack = build(building, level, server, spear, iron, wood, iron, r, "reinforced");
        if (!reinforcedStack.isEmpty()) {
            ToolStack reinforcedTool = ToolStack.from(reinforcedStack);
            reinforcedTool.addModifier(new ModifierId("tconstruct", "reinforced"), 5);
            FakePlayer holder = TestCombat.player(level, base);
            int beforeDurDamage = reinforcedTool.getDamage();
            ToolDamageUtil.damage(reinforcedTool, 40, holder, reinforcedStack);
            int lost = reinforcedTool.getDamage() - beforeDurDamage;
            r.check("tinkers.modifier.reinforced_reduces_durability_loss", lost > 0 && lost < 40,
                    "requested=40 actualLoss=" + lost + " damage=" + reinforcedTool.getDamage());
        }

        // No cross-stack stat/materials leak.
        float woodAttackBefore = toolWood.getStats().get(ToolStats.ATTACK_DAMAGE);
        r.check("tinkers.no_cross_stack_leak",
                toolIron.getMaterials().get(0).getId().equals(iron)
                        && toolWood.getMaterials().get(0).getId().equals(wood)
                        && toolWood.getStats().get(ToolStats.ATTACK_DAMAGE) == woodAttackBefore
                        && toolIron.getUpgrades().getLevel(new ModifierId("tconstruct", "sharpness")) == 0,
                "ironMaterials=" + toolIron.getMaterials() + " woodMaterials=" + toolWood.getMaterials()
                        + " woodAttack=" + woodAttackBefore);

        // Persistence across an actual server restart: a chest in the saved world.
        persistence(server, level, spear, building, r, iron, wood);

        target.discard();
    }

    private static void verifyPartRecipes(MinecraftServer server, ServerLevel level, Item head, MaterialId iron, TestReport r) {
        var recipes = server.getRecipeManager();
        var builder = recipes.getAllRecipesFor(slimeknights.tconstruct.library.recipe.TinkerRecipeTypes.PART_BUILDER.get()).stream()
                .filter(recipe -> recipe.getId().equals(TinkersCompat.HEAD_ID.withPrefix("tools/parts/builder/")))
                .findFirst().orElseThrow();
        ItemStack planks = new ItemStack(Items.OAK_PLANKS, 2);
        var builderInput = new slimeknights.tconstruct.library.recipe.partbuilder.IPartBuilderContainer() {
            @Override public ItemStack getStack() { return planks; }
            @Override public ItemStack getPatternStack() { return new ItemStack(slimeknights.tconstruct.tables.TinkerTables.pattern); }
            @Override public MaterialRecipe getMaterial() { return MaterialRecipeCache.findRecipe(planks); }
        };
        ItemStack woodHead = builder.assemble(builderInput, server.registryAccess());
        r.check("tinkers.head.part_builder", builder.partialMatch(builderInput) && builder.matches(builderInput, level)
                        && builder.getItemsUsed(builderInput) == 2 && woodHead.is(head)
                        && slimeknights.tconstruct.library.tools.part.IMaterialItem.getMaterialFromStack(woodHead).getId().getPath().equals("wood"),
                "cost=" + builder.getItemsUsed(builderInput) + " result=" + woodHead.getTag());

        for (String castType : List.of("gold", "sand", "red_sand")) {
            String recipeType = castType.equals("gold") ? "gold" : "sand";
            Item cast = BuiltInRegistries.ITEM.get(TinkersCompat.HEAD_ID.withSuffix(castType.equals("gold") ? "_cast" : "_" + castType + "_cast"));
            if (castType.equals("gold")) {
                var moldRecipe = recipes.getAllRecipesFor(slimeknights.tconstruct.library.recipe.TinkerRecipeTypes.CASTING_TABLE.get()).stream()
                        .filter(found -> found.getId().equals(TinkersCompat.HEAD_ID.withPrefix("smeltery/casts/gold/")))
                        .findFirst().orElseThrow();
                var input = new slimeknights.tconstruct.library.recipe.casting.ICastingContainer() {
                    @Override public ItemStack getStack() { return woodHead; }
                    @Override public net.minecraft.world.level.material.Fluid getFluid() {
                        return BuiltInRegistries.FLUID.get(new ResourceLocation("tconstruct", "molten_gold"));
                    }
                };
                r.check("tinkers.mold.make_gold", moldRecipe.matches(input, level)
                                && moldRecipe.assemble(input, server.registryAccess()).is(cast)
                                && moldRecipe.getFluidAmount(input) == 90 && moldRecipe.isConsumed(input),
                        "molten gold=" + moldRecipe.getFluidAmount(input));
            } else {
                var moldRecipe = recipes.getAllRecipesFor(slimeknights.tconstruct.library.recipe.TinkerRecipeTypes.MOLDING_TABLE.get()).stream()
                        .filter(found -> found.getId().equals(TinkersCompat.HEAD_ID.withPrefix("smeltery/casts/" + castType + "/molding/")))
                        .findFirst().orElseThrow();
                Item blank = BuiltInRegistries.ITEM.get(new ResourceLocation("tconstruct", "blank_" + castType + "_cast"));
                var input = new slimeknights.tconstruct.library.recipe.molding.IMoldingContainer() {
                    @Override public ItemStack getMaterial() { return new ItemStack(blank); }
                    @Override public ItemStack getPattern() { return woodHead; }
                };
                r.check("tinkers.mold.make_" + castType, moldRecipe.matches(input, level)
                                && moldRecipe.getResultItem(server.registryAccess()).is(cast) && !moldRecipe.isPatternConsumed(),
                        "blank=" + BuiltInRegistries.ITEM.getKey(blank));
            }
            var recipe = recipes.getAllRecipesFor(slimeknights.tconstruct.library.recipe.TinkerRecipeTypes.CASTING_TABLE.get()).stream()
                    .filter(found -> found.getId().equals(TinkersCompat.HEAD_ID.withPrefix("tools/parts/casting/").withSuffix("_" + recipeType + "_cast")))
                    .findFirst().orElseThrow();
            var castInput = new slimeknights.tconstruct.library.recipe.casting.ICastingContainer() {
                @Override public ItemStack getStack() { return new ItemStack(cast); }
                @Override public net.minecraft.world.level.material.Fluid getFluid() {
                    return net.minecraft.core.registries.BuiltInRegistries.FLUID.get(new ResourceLocation("tconstruct", "molten_iron"));
                }
            };
            boolean matches = recipe.matches(castInput, level);
            ItemStack result = matches ? recipe.assemble(castInput, server.registryAccess()) : ItemStack.EMPTY;
            r.check("tinkers.head.cast_" + castType, matches && result.is(head)
                            && slimeknights.tconstruct.library.tools.part.IMaterialItem.getMaterialFromStack(result).getId().equals(iron)
                            && recipe.getFluidAmount(castInput) == 180 && recipe.isConsumed(castInput) == !castType.equals("gold"),
                    "fluid=" + recipe.getFluidAmount(castInput) + " consumed=" + recipe.isConsumed(castInput) + " result=" + result.getTag());
        }
    }

    private static ItemStack build(ToolBuildingRecipe recipe, ServerLevel level, MinecraftServer server, SpearItem spear,
                                   MaterialId head, MaterialId handle, MaterialId other, TestReport r, String label) {
        ItemStack blade = ((ToolPartItem) BuiltInRegistries.ITEM.get(TinkersCompat.HEAD_ID)).withMaterial(head);
        ItemStack toolHandle = TinkerToolParts.toolHandle.get().withMaterial(handle);
        StationContainer container = new StationContainer(ItemStack.EMPTY, new ItemStack[]{blade, toolHandle, TinkerToolParts.toolHandle.get().withMaterial(other)}, null);
        if (label.equals("iron_head_wood_handle")) {
            var incomplete = new StationContainer(ItemStack.EMPTY, new ItemStack[]{blade, toolHandle, ItemStack.EMPTY}, null);
            r.check("tinkers.build.requires_second_handle", !recipe.matches(incomplete, level),
                    "recipe must reject a missing rear handle");
        }
        boolean matches = recipe.matches(container, level);
        var result = recipe.getValidatedResult(container, server.registryAccess());
        boolean ok = matches && result.isSuccess() && result.getResult() != null;
        r.check("tinkers.build." + label, ok,
                "matches=" + matches + " success=" + result.isSuccess()
                        + (result.isSuccess() ? "" : " message=" + result.getMessage()));
        if (!ok) {
            return ItemStack.EMPTY;
        }
        return result.getResult().getStack();
    }

    private static double controlledHit(ServerLevel level, Vec3 base, SpearItem spear, ItemStack stack, boolean charge) {
        Vec3 position = base.add(1.5D, 0, 0);
        FakePlayer attacker = TestCombat.player(level, position);
        ItemStack weapon = stack.copy();
        TestCombat.equip(attacker, weapon);
        attacker.getAttributes().removeAttributeModifiers(weapon.getAttributeModifiers(EquipmentSlot.MAINHAND));
        attacker.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4);
        Zombie target = TestCombat.target(level, position, 3.0D, 200.0F);
        if (charge) {
            TestCombat.charge(spear, attacker, weapon, 0.6D, 60);
        } else {
            TestCombat.stab(spear, attacker, weapon);
        }
        double damage = 200 - target.getHealth();
        target.discard();
        return damage;
    }

    private static double stabDamage(ServerLevel level, Vec3 base, SpearItem spear, ItemStack stack, ToolStack tool) {
        FakePlayer attacker = TestCombat.player(level, base);
        TestCombat.equip(attacker, stack);
        Zombie target = TestCombat.target(level, base, 3.0D, 200.0F);
        float before = target.getHealth();
        boolean hit = TestCombat.stab(spear, attacker, stack);
        float after = target.getHealth();
        target.discard();
        return hit ? before - after : 0.0D;
    }

    private static TinkerStationRepairRecipe findRepairRecipe(MinecraftServer server) {
        for (ITinkerStationRecipe recipe : server.getRecipeManager().getAllRecipesFor(
                slimeknights.tconstruct.library.recipe.TinkerRecipeTypes.TINKER_STATION.get())) {
            if (recipe instanceof TinkerStationRepairRecipe repair && !(recipe instanceof slimeknights.tconstruct.library.recipe.tinkerstation.repairing.ModifierMaterialRepairRecipe)) {
                return repair;
            }
        }
        return null;
    }

    private static void persistence(MinecraftServer server, ServerLevel level, SpearItem spear,
                                   ToolBuildingRecipe building, TestReport r, MaterialId iron, MaterialId wood) {
        BlockPos spawn = level.getSharedSpawnPos();
        BlockPos chestPos = new BlockPos(spawn.getX() + 2, 201, spawn.getZ());
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest && !chest.getItem(0).isEmpty()) {
            ItemStack loaded = chest.getItem(0);
            ToolStack loadedTool = ToolStack.from(loaded);
            boolean ok = loaded.getItem() == spear && ToolStack.isInitialized(loaded)
                    && loadedTool.getMaterials().get(0).getId().equals(iron)
                    && loadedTool.getMaterials().get(1).getId().equals(wood)
                    && loadedTool.getMaterials().size() == 3
                    && loadedTool.getUpgrades().getLevel(new ModifierId("tconstruct", "sharpness")) == 3
                    && loadedTool.getDamage() == 37;
            r.check("tinkers.persistence.world_reload", ok,
                    "chestStack=" + loaded + " materials=" + loadedTool.getMaterials()
                            + " upgrades=" + loadedTool.getUpgrades()
                            + " damage=" + loadedTool.getDamage());
            return;
        }
        ItemStack persisted = build(building, level, server, spear, iron, wood, iron, r, "persistence");
        if (persisted.isEmpty()) {
            return;
        }
        ToolStack tool = ToolStack.from(persisted);
        tool.addModifier(new ModifierId("tconstruct", "sharpness"), 3);
        tool.setDamage(37);
        if (!(level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)) {
            level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState());
        }
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, persisted.copy());
            chest.setChanged();
            r.info("tinkers.persistence.fixture_saved", "chest at " + chestPos + " stack=" + persisted
                    + " materials=" + tool.getMaterials() + " damage=" + tool.getDamage());
            r.check("tinkers.persistence.fixture_created", true, "restart the same server to verify persistence");
        }
    }

    /** Minimal mock of ITinkerStationContainer for recipe matching. */
    private static final class StationContainer implements ITinkerStationContainer {
        private final ItemStack tinkerable;
        private final ItemStack[] inputs;
        private final MaterialRecipe aMaterial;

        StationContainer(ItemStack tinkerable, ItemStack[] inputs, MaterialRecipe aMaterial) {
            this.tinkerable = tinkerable;
            this.inputs = inputs;
            this.aMaterial = aMaterial;
        }

        @Override
        public ItemStack getTinkerableStack() {
            return tinkerable;
        }

        @Override
        public ItemStack getInput(int index) {
            return index >= 0 && index < inputs.length ? inputs[index] : ItemStack.EMPTY;
        }

        @Override
        public int getInputCount() {
            return inputs.length;
        }

        @Override
        public MaterialRecipe getInputMaterial(int index) {
            if (aMaterial != null) {
                return aMaterial;
            }
            return index >= 0 && index < inputs.length ? MaterialRecipeCache.findRecipe(inputs[index]) : null;
        }
    }
}
