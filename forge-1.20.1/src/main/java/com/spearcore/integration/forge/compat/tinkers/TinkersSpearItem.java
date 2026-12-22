package com.spearcore.integration.forge.compat.tinkers;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.spearcore.integration.SpearcoreIntegration;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.client.item.ModifiableItemClientExtension;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.behavior.EnchantmentModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ToolDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.DurabilityDisplayModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.build.RarityModule;
import slimeknights.tconstruct.library.tools.capability.ToolCapabilityProvider;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.definition.module.display.ToolNameHook;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.helper.TooltipUtil;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.item.IModifiableDisplay;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.TinkerToolActions;
import net.minecraft.spearcore.item.SpearItem;
import net.minecraft.spearcore.init.SpearStats;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Tinkers' Construct modular spear.
 *
 * <p>Extends SpearCore's real {@link SpearItem} so every SpearCore code path
 * ({@code instanceof SpearItem}, networking, animations, hit rules) accepts it. Tinkers'
 * {@link IModifiable} contract is implemented on top of that base class; materials,
 * modifiers, durability, broken state and repairs are owned by Tinkers through
 * {@link ToolStack}. SpearCore only owns the attack action.</p>
 *
 * <p>Action timing, reach, sounds and thresholds use SpearCore's fixed iron-spear baseline
 * ({@link SpearStats#DEFAULT}) because SpearCore's getters carry no ItemStack. Dynamic
 * per-stack values (attack damage/speed attributes, durability, broken state, enchantments,
 * tooltips) come from the Tinkers stack.</p>
 */
public final class TinkersSpearItem extends SpearItem implements IModifiableDisplay {

    private static final SpearStats.Stats BASELINE = SpearStats.DEFAULT;

    private final ToolDefinition toolDefinition;
    private ItemStack toolForRendering;

    public TinkersSpearItem(Item.Properties properties, ToolDefinition toolDefinition) {
        super(properties);
        this.toolDefinition = toolDefinition;
    }

    /* IModifiable / IModifiableDisplay */

    @Override
    public ToolDefinition getToolDefinition() {
        return toolDefinition;
    }

    @Override
    public ItemStack getRenderTool() {
        if (toolForRendering == null) {
            toolForRendering = ToolBuildHandler.buildToolForRendering(this, toolDefinition);
        }
        return toolForRendering;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(IToolStackView tool, EquipmentSlot slot) {
        return AttributesModifierHook.getHeldAttributeModifiers(tool, slot);
    }

    /* Loading and Tinkers stack lifecycle */

    @Override
    public void verifyTagAfterLoad(CompoundTag nbt) {
        var materials = nbt.getList(ToolStack.TAG_MATERIALS, Tag.TAG_STRING);
        if (materials.size() == 2) {
            materials.add(materials.get(1).copy());
        }
        ToolStack.verifyTag(this, nbt, toolDefinition);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        ToolStack.ensureInitialized(stack, toolDefinition);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide) {
            // Covers /give and other sources that create a stack without the station recipe.
            ToolStack.ensureInitialized(stack, toolDefinition);
        }
        InventoryTickModifierHook.heldInventoryTick(stack, level, entity, slot, selected);
    }

    @Nullable
    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ToolCapabilityProvider(stack);
    }

    /* Stack size */

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }

    @Override
    public boolean isNotReplaceableByPickAction(ItemStack stack, Player player, int inventorySlot) {
        return true;
    }

    /* Enchanting: Tinkers owns enchantments through modifier hooks. */

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return enchantment == Enchantments.BINDING_CURSE || enchantment == Enchantments.VANISHING_CURSE;
    }

    @Override
    public int getEnchantmentLevel(ItemStack stack, Enchantment enchantment) {
        return EnchantmentModifierHook.getEnchantmentLevel(stack, enchantment);
    }

    @Override
    public Map<Enchantment, Integer> getAllEnchantments(ItemStack stack) {
        return EnchantmentModifierHook.getAllEnchantments(stack);
    }

    /* Tinkers display properties */

    @Override
    public Component getName(ItemStack stack) {
        return ToolNameHook.getName(toolDefinition, stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TooltipUtil.addInformation(this, stack, level, tooltip, SafeClientAccess.getTooltipKey(), flag);
        if (ToolStack.isInitialized(stack) && !TooltipUtil.isDisplay(stack)) {
            tooltip.add(SpearHeadChargeModule.CHARGE_MULTIPLIER.formatValue(chargeMultiplier(stack)));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return ModifierUtil.checkVolatileFlag(stack, SHINY);
    }

    @Override
    public net.minecraft.world.item.Rarity getRarity(ItemStack stack) {
        return RarityModule.getRarity(stack);
    }

    /* Durability: all state lives in the Tinkers ToolStack. */

    @Override
    public boolean canBeDepleted() {
        return true;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return ToolDamageUtil.getFakeMaxDamage(stack);
    }

    @Override
    public int getDamage(ItemStack stack) {
        return ToolStack.from(stack).getDamage();
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        ToolStack.from(stack).setDamage(damage);
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T damager, Consumer<T> onBroken) {
        ToolDamageUtil.handleDamageItem(stack, amount, damager, onBroken);
        // Tinkers already applied the damage and broke state through the ToolStack.
        return 0;
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.getCount() == 1 && DurabilityDisplayModifierHook.showDurabilityBar(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return DurabilityDisplayModifierHook.getDurabilityRGB(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return DurabilityDisplayModifierHook.getDurabilityWidth(stack);
    }

    /* Attributes: Tinkers owns attack damage/speed attributes, including material and modifier changes. */

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot.getType() != EquipmentSlot.Type.HAND || stack.getTag() == null) {
            return ImmutableMultimap.of();
        }
        return getAttributeModifiers(ToolStack.from(stack), slot);
    }

    @Override
    public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
        return false;
    }

    /* SpearCore's fixed action baseline (see class javadoc). */

    @Override
    public float getAttackDuration() {
        return BASELINE.attackDuration();
    }

    @Override
    public float getDamageMultiplier() {
        ItemStack stack = TinkersSpearCombat.chargeStack(this);
        return stack.isEmpty() ? BASELINE.damageMultiplier() : chargeMultiplier(stack);
    }

    public float chargeMultiplier(ItemStack stack) {
        return ToolStack.from(stack).getStats().get(SpearHeadChargeModule.CHARGE_MULTIPLIER);
    }

    @Override
    public net.minecraft.sounds.SoundEvent getUseSound() {
        return BASELINE.useSound().get();
    }

    @Override
    public net.minecraft.sounds.SoundEvent getHitSound() {
        return BASELINE.hitSound().get();
    }

    @Override
    public net.minecraft.sounds.SoundEvent getAttackSound() {
        return BASELINE.attackSound().get();
    }

    @Override
    public int getDelayTicks() {
        return BASELINE.delayTicks();
    }

    @Override
    public int getDismountEndTick() {
        return BASELINE.delayTicks() + BASELINE.dismountConditions().map(c -> c.maxDurationTicks()).orElse(0);
    }

    @Override
    public int getKnockbackEndTick() {
        return BASELINE.delayTicks() + BASELINE.knockbackConditions().map(c -> c.maxDurationTicks()).orElse(0);
    }

    @Override
    public int getDamageEndTick() {
        return BASELINE.delayTicks() + BASELINE.damageConditions().map(c -> c.maxDurationTicks()).orElse(0);
    }

    @Override
    public java.util.Optional<net.minecraft.spearcore.util.SpearCondition> getDismountConditions() {
        return BASELINE.dismountConditions();
    }

    @Override
    public java.util.Optional<net.minecraft.spearcore.util.SpearCondition> getKnockbackConditions() {
        return BASELINE.knockbackConditions();
    }

    @Override
    public java.util.Optional<net.minecraft.spearcore.util.SpearCondition> getDamageConditions() {
        return BASELINE.damageConditions();
    }

    @Override
    public float getForwardMovement() {
        return BASELINE.forwardMovement();
    }

    @Override
    public float getMinRange() {
        return BASELINE.minRange();
    }

    @Override
    public float getMaxRange() {
        return BASELINE.maxRange();
    }

    @Override
    public float getHitboxMargin() {
        return BASELINE.hitboxMargin();
    }

    @Override
    public float getHitboxMargin2() {
        return BASELINE.hitboxMargin2();
    }

    @Override
    public int getContactCooldownTicks() {
        return BASELINE.contactCooldownTicks();
    }

    @Override
    public float getSwingTimes() {
        return BASELINE.swingTimes();
    }

    @Override
    public float getMinCreativeRange() {
        return BASELINE.minCreativeRange();
    }

    @Override
    public float getMaxCreativeRange() {
        return BASELINE.maxCreativeRange();
    }

    @Override
    public float getMobFactor() {
        return BASELINE.mobFactor();
    }

    @Override
    public boolean dealsKnockback() {
        return BASELINE.dealsKnockback();
    }

    @Override
    public boolean dismounts() {
        return BASELINE.dismounts();
    }

    /* Tinkers' attack hooks are bridged in TinkersSpearCombat around the real SpearCore attacks. */

    @Override
    public boolean performStabAttack(LivingEntity attacker, ItemStack stack, EquipmentSlot slot, boolean playSound) {
        if (stack.getItem() != this) {
            return false;
        }
        if (!attacker.level().isClientSide && isBroken(stack)) {
            return false;
        }
        TinkersSpearCombat.ActiveAttack previous = TinkersSpearCombat.enter(
                this, attacker, stack, slot, TinkersSpearCombat.Mode.STAB);
        try {
            return super.performStabAttack(attacker, stack, slot, playSound);
        } finally {
            TinkersSpearCombat.exit(previous);
        }
    }

    @Override
    public void attack(LivingEntity attacker, EquipmentSlot slot) {
        ItemStack stack = attacker.getItemBySlot(slot);
        if (stack.getItem() != this || (!attacker.level().isClientSide && isBroken(stack))) {
            return;
        }
        TinkersSpearCombat.ActiveAttack previous = TinkersSpearCombat.enter(
                this, attacker, stack, slot, TinkersSpearCombat.Mode.STAB);
        try {
            super.attack(attacker, slot);
        } finally {
            TinkersSpearCombat.exit(previous);
        }
    }

    @Override
    public void onUseTick(Level level, LivingEntity attacker, ItemStack stack, int remainingTicks) {
        if (stack.getItem() != this || (!level.isClientSide && isBroken(stack))) {
            if (!level.isClientSide && attacker.isUsingItem() && attacker.getUseItem() == stack) {
                attacker.stopUsingItem();
            }
            return;
        }
        EquipmentSlot slot = attacker.getUsedItemHand() == InteractionHand.OFF_HAND
                ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
        TinkersSpearCombat.ActiveAttack previous = TinkersSpearCombat.enter(
                this, attacker, stack, slot, TinkersSpearCombat.Mode.CHARGE);
        try {
            super.onUseTick(level, attacker, stack, remainingTicks);
        } finally {
            TinkersSpearCombat.exit(previous);
        }
    }

    private static boolean isBroken(ItemStack stack) {
        return ToolStack.from(stack).isBroken();
    }
}
