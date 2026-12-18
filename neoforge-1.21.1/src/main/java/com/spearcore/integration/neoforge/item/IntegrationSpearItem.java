package com.spearcore.integration.neoforge.item;

import com.spearcore.integration.SpearcoreIntegration;
import com.spearcore.integration.spear.IntegrationSpears;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.spearcore.init.SpearDamageTypes;
import net.minecraft.spearcore.init.SpearStats;
import net.minecraft.spearcore.item.BaseSpearItem;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.function.Consumer;

@EventBusSubscriber(modid = SpearcoreIntegration.MOD_ID)
public final class IntegrationSpearItem extends BaseSpearItem {

    private static final ResourceKey<Enchantment> RUBY_FIRE = ResourceKey.create(
            Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath("betternether", "ruby_fire")
    );

    // SpearCore's damage source records the attacker, but omits the attacking stack and hand.
    private static final ThreadLocal<SpearAttack> ACTIVE_ATTACK = new ThreadLocal<>();

    private final boolean rubyFire;
    private final boolean unbreakable;
    private final String spearId;

    public IntegrationSpearItem(SpearStats.Stats stats, String spearId) {
        super(stats);
        this.spearId = spearId;
        this.rubyFire = spearId.equals("flaming_ruby_spear");
        this.unbreakable = switch (spearId) {
            case "dark_matter_spear", "red_matter_spear", "manaita_spear" -> true;
            default -> false;
        };
    }

    @Override
    public void attack(LivingEntity attacker, EquipmentSlot slot) {
        SpearAttack previous = beginAttack(attacker, false);
        try {
            super.attack(attacker, slot);
        } finally {
            endAttack(previous);
        }
    }

    @Override
    public boolean performStabAttack(LivingEntity attacker, ItemStack stack, EquipmentSlot slot, boolean playSound) {
        SpearAttack previous = beginAttack(attacker, false);
        try {
            return super.performStabAttack(attacker, stack, slot, playSound);
        } finally {
            endAttack(previous);
        }
    }

    @Override
    public void onUseTick(Level level, LivingEntity attacker, ItemStack stack, int remainingTicks) {
        SpearAttack previous = beginAttack(attacker, true);
        try {
            super.onUseTick(level, attacker, stack, remainingTicks);
        } finally {
            endAttack(previous);
        }
    }

    private SpearAttack beginAttack(LivingEntity attacker, boolean charge) {
        SpearAttack previous = ACTIVE_ATTACK.get();
        ACTIVE_ATTACK.set(new SpearAttack(attacker, spearId, charge));
        return previous;
    }

    private static void endAttack(SpearAttack previous) {
        if (previous == null) {
            ACTIVE_ATTACK.remove();
        } else {
            ACTIVE_ATTACK.set(previous);
        }
    }

    private static SpearAttack activeSpearAttack(DamageSource source) {
        SpearAttack attack = ACTIVE_ATTACK.get();
        return attack != null && source.is(SpearDamageTypes.SPEAR) && source.getEntity() == attack.attacker()
                && !attack.attacker().level().isClientSide() ? attack : null;
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<Item> onBreak) {
        return unbreakable ? 0 : super.damageItem(stack, amount, entity, onBreak);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return !unbreakable && super.isEnchantable(stack);
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return !unbreakable && super.isBookEnchantable(stack, book);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return !unbreakable && super.supportsEnchantment(stack, enchantment);
    }

    @SubscribeEvent
    public static void adjustSpearDamage(LivingIncomingDamageEvent event) {
        SpearAttack attack = activeSpearAttack(event.getSource());
        if (attack == null) {
            return;
        }
        if (attack.spearId().equals("manaita_spear") && event.getAmount() > 0) {
            event.setAmount(Math.max(event.getAmount(), IntegrationSpears.MANAITA_DAMAGE));
        } else if (attack.spearId().equals("dragon_spear")) {
            event.setAmount(event.getAmount() * 1.10F);
        } else if (attack.spearId().equals("knightmetal_spear") && event.getEntity().getArmorValue() > 0) {
            float coverage = event.getEntity().getArmorCoverPercentage();
            event.setAmount(event.getAmount() + (coverage > 0 ? (int) (2 * coverage) : 2));
        } else if (attack.charge()) {
            switch (attack.spearId()) {
                case "dark_matter_spear" -> event.setAmount(event.getAmount() * 1.25F);
                case "red_matter_spear" -> event.setAmount(event.getAmount() * 1.50F);
            }
        }
    }

    @SubscribeEvent
    public static void applySpearHitEffect(LivingDamageEvent.Post event) {
        SpearAttack attack = activeSpearAttack(event.getSource());
        if (attack == null || event.getNewDamage() <= 0) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (attack.spearId().equals("dragonsteel_fire_spear")) {
            LivingEntity attacker = attack.attacker();
            target.knockback(1, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
            if (!target.fireImmune()) {
                target.igniteForSeconds(15);
            }
        } else if (attack.spearId().equals("fiery_spear") && !target.fireImmune()) {
            target.igniteForSeconds(15);
        } else if (attack.spearId().equals("dragonsteel_ice_spear")) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 2), attack.attacker());
        } else if (attack.spearId().equals("dragonsteel_lightning_spear") && target instanceof Mob) {
            chainLightning(target, attack.attacker(), event.getNewDamage());
        }
    }

    private static void chainLightning(LivingEntity target, LivingEntity attacker, float damage) {
        var level = target.level();
        level.getEntitiesOfClass(Mob.class, target.getBoundingBox().inflate(10), mob ->
                mob != target && mob != attacker && mob.isAlive() && !attacker.isAlliedTo(mob)
                        && mob.distanceToSqr(target) <= 100)
                .stream().min(java.util.Comparator.comparingDouble(target::distanceToSqr))
                .ifPresent(mob -> mob.hurt(level.damageSources().mobAttack(attacker), damage * 0.5F));
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        applyRubyFire(stack, level.registryAccess());
        super.onCraftedBy(stack, level, player);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide) {
            applyRubyFire(stack, level.registryAccess());
        }
        super.inventoryTick(stack, level, entity, slot, selected);
    }

    public void applyRubyFire(ItemStack stack, HolderLookup.Provider registries) {
        if (!rubyFire) {
            return;
        }
        registries.lookupOrThrow(Registries.ENCHANTMENT).get(RUBY_FIRE).ifPresent(holder -> {
            if (EnchantmentHelper.getItemEnchantmentLevel(holder, stack) == 0) {
                stack.enchant(holder, 1);
            }
        });
    }

    private record SpearAttack(LivingEntity attacker, String spearId, boolean charge) {
    }
}
