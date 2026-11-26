package dev.hackclient.module.render;

import dev.hackclient.Category;
import dev.hackclient.Module;
import dev.hackclient.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;

public class ItemESP extends Module {
    private final NumberSetting range = number("Range", 10, 128, 48, 1);

    public ItemESP() { super("ItemESP", "Highlights dropped items through walls.", Category.VISUALS); }

    @Override
    public void onTick() {
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof ItemEntity) e.setGlowing(mc.player.distanceTo(e) <= range.get());
        }
    }

    @Override
    public void onDisable() {
        if (mc.world == null) return;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof ItemEntity) e.setGlowing(false);
        }
    }
}
