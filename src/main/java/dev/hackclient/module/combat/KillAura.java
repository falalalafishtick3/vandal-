package dev.hackclient.module.combat;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

import java.util.Comparator;
import java.util.Optional;

public class KillAura extends Module {
    private static final double RANGE = 3.5;

    public KillAura() { super("KillAura", "Attacks the nearest player in range.", Category.COMBAT); }

    @Override
    public void onTick() {
        if (mc.player.getAttackCooldownProgress(0.5f) < 1.0f) return;

        Optional<AbstractClientPlayerEntity> target = mc.world.getPlayers().stream()
                .filter(p -> p != mc.player && p.isAlive())
                .filter(p -> mc.player.distanceTo(p) <= RANGE)
                .min(Comparator.comparingDouble(p -> mc.player.distanceTo(p)));

        target.ifPresent(this::attack);
    }

    private void attack(Entity e) {
        mc.interactionManager.attackEntity(mc.player, e);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
