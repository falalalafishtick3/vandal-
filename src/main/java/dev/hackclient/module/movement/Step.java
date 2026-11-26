package dev.hackclient.module.movement;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.minecraft.entity.attribute.EntityAttributes;

public class Step extends Module {
    public Step() { super("Step", "Walk up full blocks without jumping.", Category.WORLD); }

    @Override
    public void onTick() {
        var attr = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
        if (attr != null && attr.getBaseValue() != 1.0) attr.setBaseValue(1.0);
    }

    @Override
    public void onDisable() {
        if (mc.player == null) return;
        var attr = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
        if (attr != null) attr.setBaseValue(0.6);
    }
}
