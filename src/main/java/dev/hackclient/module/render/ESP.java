package dev.hackclient.module.render;

import dev.hackclient.Category;
import dev.hackclient.Module;
import dev.hackclient.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public class ESP extends Module {
    private final NumberSetting range = number("Range", 10, 128, 64, 1);

    public ESP() { super("ESP", "Highlights players through walls (glow outline).", Category.VISUALS); }

    @Override
    public void onTick() {
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof PlayerEntity && e != mc.player) {
                e.setGlowing(mc.player.distanceTo(e) <= range.get());
            }
        }
    }

    @Override
    public void onDisable() {
        if (mc.world == null) return;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof PlayerEntity && e != mc.player) e.setGlowing(false);
        }
    }
}
