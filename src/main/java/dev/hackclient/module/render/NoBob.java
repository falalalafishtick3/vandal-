package dev.hackclient.module.render;

import dev.hackclient.Category;
import dev.hackclient.Module;

public class NoBob extends Module {
    public NoBob() { super("NoBob", "Disables view bobbing.", Category.VISUALS); }

    @Override
    public void onTick() { mc.options.getBobView().setValue(false); }

    @Override
    public void onDisable() { mc.options.getBobView().setValue(true); }
}
