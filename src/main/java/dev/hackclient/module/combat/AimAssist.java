package dev.hackclient.module.combat;

import dev.hackclient.Category;
import dev.hackclient.Module;
import dev.hackclient.NumberSetting;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.Optional;

/** Gently pulls your crosshair toward the closest player inside a view cone while you hold attack. */
public class AimAssist extends Module {
    private final NumberSetting strength = number("Strength", 0.01, 1.0, 0.15, 0.01); // fraction of remaining angle per tick
    private final NumberSetting range    = number("Range", 1.0, 6.0, 4.5, 0.1);        // blocks
    private final NumberSetting fov      = number("FOV", 5, 180, 60, 1);               // max angle from crosshair
    private final NumberSetting maxStep  = number("Max step", 1, 30, 6, 1);            // max degrees per tick

    public AimAssist() { super("AimAssist", "Smoothly nudges your aim toward nearby players while attacking.", Category.COMBAT); }

    @Override
    public void onTick() {
        if (mc.currentScreen != null || !mc.options.attackKey.isPressed()) return;

        Optional<AbstractClientPlayerEntity> best = mc.world.getPlayers().stream()
                .filter(p -> p != mc.player && p.isAlive() && mc.player.distanceTo(p) <= range.get())
                .filter(p -> angleTo(p)[2] <= fov.get())
                .min(Comparator.comparingDouble(p -> angleTo(p)[2]));
        if (best.isEmpty()) return;

        float[] a = angleTo(best.get());
        float step = maxStep.f();
        float dyaw = MathHelper.clamp(a[0] * strength.f(), -step, step);
        float dpitch = MathHelper.clamp(a[1] * strength.f(), -step, step);
        mc.player.setYaw(mc.player.getYaw() + dyaw);
        mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + dpitch, -90f, 90f));
    }

    private float[] angleTo(PlayerEntity t) {
        Vec3d eye = mc.player.getEyePos();
        Vec3d aim = t.getPos().add(0, t.getHeight() * 0.7, 0);
        double dx = aim.x - eye.x, dy = aim.y - eye.y, dz = aim.z - eye.z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, flat));
        float dyaw = MathHelper.wrapDegrees(yaw - mc.player.getYaw());
        float dpitch = pitch - mc.player.getPitch();
        return new float[]{dyaw, dpitch, (float) Math.hypot(dyaw, dpitch)};
    }
}
