package dev.hackclient.module.movement;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.minecraft.util.math.Vec3d;

public class HighJump extends Module {
    public HighJump() { super("HighJump", "Jump much higher.", Category.WORLD); }

    @Override
    public void onTick() {
        if (mc.options.jumpKey.isPressed() && mc.player.isOnGround()) {
            Vec3d v = mc.player.getVelocity();
            mc.player.setVelocity(v.x, 0.8, v.z);
        }
    }
}
