package dev.hackclient.module.render;

import dev.hackclient.Category;
import dev.hackclient.Module;
import dev.hackclient.NumberSetting;

public class FOVModifier extends Module {
    private final NumberSetting fov = number("FOV", 30, 110, 110, 1);

    public FOVModifier() { super("FOVModifier", "Sets your field of view.", Category.VISUALS); }

    @Override
    public void onTick() { mc.options.getFov().setValue(fov.i()); }

    @Override
    public void onDisable() { mc.options.getFov().setValue(70); }
}
