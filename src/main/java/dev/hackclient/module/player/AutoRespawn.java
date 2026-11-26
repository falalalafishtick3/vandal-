package dev.hackclient.module.player;

import dev.hackclient.Category;
import dev.hackclient.Module;

public class AutoRespawn extends Module {
    public AutoRespawn() { super("AutoRespawn", "Respawns automatically after death.", Category.WORLD); }

    @Override
    public void onTick() {
        if (mc.player.isDead()) mc.player.requestRespawn();
    }
}
