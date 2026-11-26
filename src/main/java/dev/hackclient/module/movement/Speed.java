package dev.hackclient.module.movement;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.minecraft.util.math.Vec3d;

public class Speed extends Module {
    public Speed() { super("Speed", "Moves faster on the ground.", Category.WORLD); }

    @Override
    public void onTick() {
        boolean moving = mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0;
        if (moving && mc.player.isOnGround()) {
            Vec3d v = mc.player.getVelocity();
            mc.player.setVelocity(v.x * 1.2, v.y, v.z * 1.2);
        }
    }
}
