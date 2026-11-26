package dev.hackclient.module.other;

import dev.hackclient.Category;
import dev.hackclient.HackClient;
import dev.hackclient.Module;
import net.minecraft.client.gui.DrawContext;

import java.util.List;

public class HUD extends Module {
    public HUD() {
        super("HUD", "Shows watermark and the list of enabled modules.", Category.VISUALS);
        setEnabled(true);
    }

    public static void render(DrawContext ctx) {
        var mc = net.minecraft.client.MinecraftClient.getInstance();
        if (mc.options.hudHidden || mc.currentScreen != null) return;
        boolean on = HackClient.modules.all().stream().anyMatch(m -> m instanceof HUD && m.isEnabled());
        if (!on) return;

        var tr = mc.textRenderer;
        ctx.drawText(tr, HackClient.NAME, 3, 3, 0xFFFF3B3B, true);

        List<Module> active = HackClient.modules.all().stream()
                .filter(m -> m.isEnabled() && !(m instanceof HUD))
                .sorted((a, b) -> tr.getWidth(b.name) - tr.getWidth(a.name))
                .toList();
        int y = 3, w = ctx.getScaledWindowWidth();
        for (Module m : active) {
            ctx.drawText(tr, m.name, w - tr.getWidth(m.name) - 3, y, 0xFFFF3B3B, true);
            y += 10;
        }
    }
}
