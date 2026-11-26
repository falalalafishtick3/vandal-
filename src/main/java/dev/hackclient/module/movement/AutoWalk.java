package dev.hackclient.module.movement;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.minecraft.client.option.KeyBinding;

public class AutoWalk extends Module {
    public AutoWalk() { super("AutoWalk", "Walks forward automatically.", Category.WORLD); }

    @Override
    public void onTick() { mc.options.forwardKey.setPressed(true); }

    @Override
    public void onDisable() { KeyBinding.updatePressedStates(); }
}
