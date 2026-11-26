package dev.hackclient.module.render;

import dev.hackclient.Category;
import dev.hackclient.Module;
import dev.hackclient.NumberSetting;

/** Narrow FOV zoom. Bind it to a key and tap to zoom in/out. */
public class Zoom extends Module {
    private final NumberSetting fov = number("FOV", 30, 70, 30, 1); // game minimum is 30
    private int previous = 70;

    public Zoom() { super("Zoom", "Zooms in by narrowing your FOV.", Category.VISUALS); }

    @Override
    public void onEnable() { previous = mc.options.getFov().getValue(); }

    @Override
    public void onTick() { mc.options.getFov().setValue(fov.i()); }

    @Override
    public void onDisable() { mc.options.getFov().setValue(previous); }
}
