package dev.hackclient.module.movement;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.minecraft.util.math.Vec3d;

public class FastFall extends Module {
    public FastFall() { super("FastFall", "Falls faster.", Category.WORLD); }

    @Override
    public void onTick() {
        Vec3d v = mc.player.getVelocity();
        if (!mc.player.isOnGround() && v.y < 0) mc.player.setVelocity(v.x, v.y - 0.1, v.z);
    }
}
