package dev.hackclient.module.player;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.minecraft.util.Hand;

public class AntiAFK extends Module {
    private int ticks;

    public AntiAFK() { super("AntiAFK", "Swings your arm periodically.", Category.WORLD); }

    @Override
    public void onEnable() { ticks = 0; }

    @Override
    public void onTick() {
        if (++ticks >= 400) {
            ticks = 0;
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
