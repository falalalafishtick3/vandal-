package dev.hackclient.module.combat;

import dev.hackclient.Category;
import dev.hackclient.Module;
import dev.hackclient.NumberSetting;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

import java.util.Random;

/** Attacks automatically when your crosshair is on a player and your weapon is fully charged. */
public class TriggerBot extends Module {
    private final NumberSetting maxDelay = number("Max delay", 0, 10, 2, 1);  // ticks of random reaction delay
    private final NumberSetting chance   = number("Chance", 1, 100, 100, 1);  // % chance to attack when ready

    private final Random rng = new Random();
    private int waiting = -1;

    public TriggerBot() { super("TriggerBot", "Attacks when your crosshair is on a player.", Category.COMBAT); }

    @Override
    public void onTick() {
        if (mc.currentScreen != null) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof PlayerEntity target) || !target.isAlive()) {
            waiting = -1;
            return;
        }
        if (mc.player.getAttackCooldownProgress(0.5f) < 1.0f) return;

        if (waiting < 0) waiting = maxDelay.i() == 0 ? 0 : rng.nextInt(maxDelay.i() + 1);
        if (waiting-- > 0) return;
        waiting = -1;

        if (rng.nextInt(100) >= chance.i()) return;
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    @Override
    public void onDisable() { waiting = -1; }
}
