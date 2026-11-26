package dev.hackclient.module.misc;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.minecraft.client.option.KeyBinding;

public class Sneak extends Module {
    public Sneak() { super("Sneak", "Holds the sneak key for you.", Category.WORLD); }

    @Override
    public void onTick() { mc.options.sneakKey.setPressed(true); }

    @Override
    public void onDisable() { KeyBinding.updatePressedStates(); }
}
