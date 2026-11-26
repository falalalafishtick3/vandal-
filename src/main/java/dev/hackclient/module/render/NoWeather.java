package dev.hackclient.module.render;

import dev.hackclient.Category;
import dev.hackclient.Module;

public class NoWeather extends Module {
    public NoWeather() { super("NoWeather", "Hides rain and thunder.", Category.VISUALS); }

    @Override
    public void onTick() {
        mc.world.setRainGradient(0f);
        mc.world.setThunderGradient(0f);
    }
}
