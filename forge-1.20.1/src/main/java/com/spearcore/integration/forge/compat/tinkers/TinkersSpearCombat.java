package com.spearcore.integration.forge.compat.tinkers;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraft.spearcore.init.SpearDamageTypes;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/**
 * Bridges SpearCore's real stab/charge attacks to Tinkers' melee modifier hooks.
 *
 * <p>SpearCore performs its own {@code Entity#hurt} calls and does not call
 * {@code ToolAttackUtil.performAttack}. Calling the full Tinkers attack routine here would
 * perform a second {@code hurt}, a second knockback and a second durability loss. Instead,
 * the active SpearCore attack is tracked in a strictly scoped thread-local and the Tinkers
 * <em>modifier</em> hooks are run around the single SpearCore damage event:</p>
 * <ul>
 *   <li>{@link LivingHurtEvent}: Tinkers {@code MELEE_DAMAGE} hooks adjust the one incoming
 *       hit before armor (for example conditional bonus damage modules).</li>
 *   <li>{@link LivingDamageEvent}: after armor/absorption, Tinkers {@code MELEE_HIT}
 *       {@code afterMeleeHit} hooks run for the successful hit (for example fiery).</li>
 * </ul>
 *
 * <p>No SpearCore custom event is subscribed, and the context is always removed in
 * {@code finally} by the item methods.</p>
 */
final class TinkersSpearCombat {

    enum Mode {
        STAB,
        CHARGE
    }

    record ActiveAttack(TinkersSpearItem item, LivingEntity attacker, ItemStack stack, EquipmentSlot slot, Mode mode) {
    }

    private static final ThreadLocal<ActiveAttack> ACTIVE = new ThreadLocal<>();
    private static boolean registered;

    private TinkersSpearCombat() {
    }

    static void register() {
        if (registered) {
            return;
        }
        registered = true;
        MinecraftForge.EVENT_BUS.addListener(TinkersSpearCombat::onLivingHurt);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, TinkersSpearCombat::onLivingDamage);
    }

    static ActiveAttack enter(TinkersSpearItem item, LivingEntity attacker, ItemStack stack, EquipmentSlot slot, Mode mode) {
        ActiveAttack previous = ACTIVE.get();
        ACTIVE.set(new ActiveAttack(item, attacker, stack, slot, mode));
        return previous;
    }

    static void exit(ActiveAttack previous) {
        if (previous == null) {
            ACTIVE.remove();
        } else {
            ACTIVE.set(previous);
        }
    }

    static ItemStack chargeStack(TinkersSpearItem item) {
        ActiveAttack active = ACTIVE.get();
        return active != null && active.item() == item && active.mode() == Mode.CHARGE
                ? active.stack() : ItemStack.EMPTY;
    }

    private static ActiveAttack activeFor(DamageSource source, LivingEntity target) {
        ActiveAttack active = ACTIVE.get();
        if (active == null || target.level().isClientSide || source.getEntity() != active.attacker()) {
            return null;
        }
        if (!source.is(SpearDamageTypes.SPEAR)) {
            return null;
        }
        ItemStack stack = active.stack();
        if (stack.isEmpty() || stack.getItem() != active.item()) {
            return null;
        }
        return active;
    }

    private static ToolAttackContext createContext(ActiveAttack active, LivingEntity target, float baseDamage) {
        float cooldown = 1.0F;
        if (active.attacker() instanceof Player player) {
            cooldown = Math.max(0.0F, Math.min(1.0F, player.getAttackStrengthScale(0.5F)));
        }
        InteractionHand hand = active.slot() == EquipmentSlot.OFFHAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        return ToolAttackContext.attacker(active.attacker(),
                        active.attacker() instanceof Player player ? player : null)
                .target(target)
                .slot(active.slot(), hand)
                .baseDamage(baseDamage)
                .baseKnockback(0.0F)
                .cooldown(cooldown)
                .build();
    }

    private static void onLivingHurt(LivingHurtEvent event) {
        ActiveAttack active = activeFor(event.getSource(), event.getEntity());
        if (active == null) {
            return;
        }
        ToolStack tool = ToolStack.from(active.stack());
        if (tool.isBroken()) {
            event.setAmount(0.0F);
            return;
        }
        float baseDamage = event.getAmount();
        float damage = baseDamage;
        ToolAttackContext context = createContext(active, event.getEntity(), baseDamage);
        for (ModifierEntry entry : tool.getModifierList()) {
            damage = entry.getHook(ModifierHooks.MELEE_DAMAGE)
                    .getMeleeDamage(tool, entry, context, baseDamage, damage);
        }
        event.setAmount(Math.max(0.0F, damage));
    }

    private static void onLivingDamage(LivingDamageEvent event) {
        ActiveAttack active = activeFor(event.getSource(), event.getEntity());
        if (active == null || event.getAmount() <= 0.0F) {
            return;
        }
        ToolStack tool = ToolStack.from(active.stack());
        if (tool.isBroken()) {
            return;
        }
        float damageDealt = event.getAmount();
        ToolAttackContext context = createContext(active, event.getEntity(), damageDealt);
        for (ModifierEntry entry : tool.getModifierList()) {
            entry.getHook(ModifierHooks.MELEE_HIT)
                    .afterMeleeHit(tool, entry, context, damageDealt);
        }
    }
}
