package dev.hackclient.module.debug;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.minecraft.text.Text;

import java.lang.management.ManagementFactory;

public class UptimeResolver extends Module {
    public UptimeResolver() { super("UptimeResolver", "Prints game uptime to chat.", Category.WORLD); }

    @Override
    public void onEnable() {
        long s = ManagementFactory.getRuntimeMXBean().getUptime() / 1000;
        mc.inGameHud.getChatHud().addMessage(Text.literal("[HackClient] Uptime: " + s / 60 + "m " + s % 60 + "s"));
        setEnabled(false);
    }
}
