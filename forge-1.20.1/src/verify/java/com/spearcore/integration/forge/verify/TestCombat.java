package com.spearcore.integration.forge.verify;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraft.spearcore.item.SpearItem;
import net.minecraft.spearcore.util.KnownMovementAccessor;

import java.lang.reflect.Field;
import java.util.UUID;

/** Shared server-side combat fixtures for the development verification harness. */
final class TestCombat {
    private static final int FLOOR_Y = 200;

    private TestCombat() {
    }

    static ServerLevel level(MinecraftServer server) {
        return server.overworld();
    }

    static Vec3 buildArena(ServerLevel level) {
        BlockPos spawn = level.getSharedSpawnPos();
        for (int x = -3; x <= 3; x++) {
            for (int z = -2; z <= 6; z++) {
                level.setBlockAndUpdate(new BlockPos(spawn.getX() + x, FLOOR_Y, spawn.getZ() + z),
                        Blocks.STONE.defaultBlockState());
            }
        }
        return new Vec3(spawn.getX() + 0.5D, FLOOR_Y + 1.0D, spawn.getZ() + 0.5D);
    }

    static FakePlayer player(ServerLevel level, Vec3 base) {
        FakePlayer player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "spear_verify"));
        player.setPos(base.x, base.y, base.z);
        player.setYRot(0.0F); // look +Z
        player.setXRot(0.0F);
        player.setHealth(player.getMaxHealth());
        return player;
    }

    static void equip(FakePlayer player, ItemStack stack) {
        player.getInventory().selected = 0;
        player.getInventory().setItem(0, stack);
        player.setItemSlot(EquipmentSlot.MAINHAND, stack);
        player.getCooldowns().removeCooldown(stack.getItem());
        player.getAttributes().addTransientAttributeModifiers(stack.getAttributeModifiers(EquipmentSlot.MAINHAND));
        makeAttackReady(player);
    }

    static void makeAttackReady(Player player) {
        try {
            Class<?> type = player.getClass();
            Field field = null;
            while (type != null && field == null) {
                try {
                    field = type.getDeclaredField("attackStrengthTicker");
                } catch (NoSuchFieldException ignored) {
                    type = type.getSuperclass();
                }
            }
            if (field == null) {
                throw new NoSuchFieldException("attackStrengthTicker");
            }
            field.setAccessible(true);
            field.setInt(player, 1000);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to prepare player attack strength for verification", e);
        }
    }

    static Zombie target(ServerLevel level, Vec3 base, double distance, float health) {
        Zombie zombie = new Zombie(level);
        zombie.setPos(base.x, base.y, base.z + distance);
        zombie.setNoAi(true);
        zombie.setPersistenceRequired();
        zombie.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        zombie.setHealth(health);
        zombie.invulnerableTime = 0;
        zombie.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(zombie);
        return zombie;
    }

    static void resetTarget(Zombie zombie, float health) {
        zombie.setHealth(health);
        zombie.invulnerableTime = 0;
        zombie.hurtTime = 0;
        zombie.deathTime = 0;
        zombie.setDeltaMovement(Vec3.ZERO);
    }

    static boolean stab(SpearItem spear, FakePlayer attacker, ItemStack stack) {
        return spear.performStabAttack(attacker, stack, EquipmentSlot.MAINHAND, false);
    }

    static void charge(SpearItem spear, FakePlayer attacker, ItemStack stack, double forwardSpeedPerTick, int elapsedTicks) {
        if (attacker instanceof KnownMovementAccessor accessor) {
            accessor.SetKnownMovement(new Vec3(0.0D, 0.0D, forwardSpeedPerTick));
        }
        attacker.setDeltaMovement(0.0D, 0.0D, forwardSpeedPerTick);
        attacker.startUsingItem(InteractionHand.MAIN_HAND);
        spear.onUseTick(attacker.level(), attacker, stack, 72000 - elapsedTicks);
    }
}
