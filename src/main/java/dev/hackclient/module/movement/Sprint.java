package dev.hackclient.module.movement;

import dev.hackclient.Category;
import dev.hackclient.Module;

public class Sprint extends Module {
    public Sprint() { super("Sprint", "Always sprint while moving forward.", Category.WORLD); }

    @Override
    public void onTick() {
        if (mc.player.input.movementForward > 0 && !mc.player.horizontalCollision && !mc.player.isSneaking()) {
            mc.player.setSprinting(true);
        }
    }
}
