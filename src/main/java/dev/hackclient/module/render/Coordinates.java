package dev.hackclient.module.render;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class Coordinates extends Module {
    public Coordinates() {
        super("Coordinates", "Shows your XYZ and facing direction on screen.", Category.VISUALS);
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            if (!isEnabled() || mc.player == null || mc.options.hudHidden || mc.currentScreen != null) return;
            String text = String.format("XYZ: %d %d %d  [%s]",
                    mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(),
                    mc.player.getHorizontalFacing().asString());
            ctx.drawText(mc.textRenderer, text, 3, ctx.getScaledWindowHeight() - 12, 0xFFFF3B3B, true);
        });
    }
}
