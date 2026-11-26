package dev.hackclient.module.combat;

import dev.hackclient.Category;
import dev.hackclient.Module;

public class AutoLog extends Module {
    public AutoLog() { super("AutoLog", "Disconnects when your health is low.", Category.COMBAT); }

    @Override
    public void onTick() {
        if (mc.player.getHealth() <= 6.0f) {
            mc.world.disconnect();
            setEnabled(false);
        }
    }
}
