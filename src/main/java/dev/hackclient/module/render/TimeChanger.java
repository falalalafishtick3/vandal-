package dev.hackclient.module.render;

import dev.hackclient.Category;
import dev.hackclient.Module;
import dev.hackclient.NumberSetting;

/** Client-side time of day (0 = sunrise, 6000 = noon, 12000 = sunset, 18000 = midnight). */
public class TimeChanger extends Module {
    private final NumberSetting time = number("Time", 0, 24000, 6000, 500);

    public TimeChanger() { super("TimeChanger", "Sets the time of day on your screen only.", Category.VISUALS); }

    @Override
    public void onTick() { mc.world.setTime(mc.world.getTime(), time.i(), false); }
}
