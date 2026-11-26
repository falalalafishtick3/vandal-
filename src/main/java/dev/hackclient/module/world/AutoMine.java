package dev.hackclient.module.world;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.minecraft.client.option.KeyBinding;

public class AutoMine extends Module {
    public AutoMine() { super("AutoMine", "Holds left click to mine continuously.", Category.WORLD); }

    @Override
    public void onTick() {
        if (mc.currentScreen == null) mc.options.attackKey.setPressed(true);
    }

    @Override
    public void onDisable() { KeyBinding.updatePressedStates(); }
}
