package dev.hackclient.module.movement;

import dev.hackclient.Category;
import dev.hackclient.Module;

public class Fly extends Module {
    private static final float SPEED = 0.1f; // vanilla creative = 0.05

    public Fly() { super("Fly", "Creative-style flight.", Category.WORLD); }

    @Override
    public void onTick() {
        mc.player.getAbilities().allowFlying = true;
        mc.player.getAbilities().setFlySpeed(SPEED);
    }

    @Override
    public void onDisable() {
        if (mc.player == null) return;
        var abilities = mc.player.getAbilities();
        abilities.setFlySpeed(0.05f);
        if (!mc.player.isCreative() && !mc.player.isSpectator()) {
            abilities.allowFlying = false;
            abilities.flying = false;
        }
    }
}
