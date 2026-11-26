package dev.hackclient;

import dev.hackclient.gui.ClickGui;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class HackClient implements ClientModInitializer {
    public static final String NAME = "HackClient";
    public static ModuleManager modules;

    private static KeyBinding openGui;
    private final Set<Integer> held = new HashSet<>();

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();

        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hackclient.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "HackClient"));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> dev.hackclient.module.other.HUD.render(ctx));
    }

    private void onTick(MinecraftClient mc) {
        while (openGui.wasPressed()) mc.setScreen(new ClickGui());

        if (mc.player == null || mc.world == null) return;

        // Per-module keybinds (edge-triggered)
        if (mc.currentScreen == null) {
            long window = mc.getWindow().getHandle();
            for (Module m : modules.all()) {
                if (m.key < 0) continue;
                boolean down = InputUtil.isKeyPressed(window, m.key);
                if (down && held.add(m.key)) m.toggle();
                else if (!down) held.remove(m.key);
            }
        }

        modules.tick();
    }
}
