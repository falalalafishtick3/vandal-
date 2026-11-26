package dev.hackclient;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    public final String name;
    public final String description;
    public final Category category;
    public int key = -1; // GLFW key code, -1 = unbound
    public final List<NumberSetting> settings = new ArrayList<>();
    public final List<ButtonSetting> buttons = new ArrayList<>();
    private boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected NumberSetting number(String name, double min, double max, double def, double step) {
        NumberSetting n = new NumberSetting(name, min, max, def, step);
        settings.add(n);
        return n;
    }

    protected void button(String name, Supplier<String> status, Runnable action) {
        buttons.add(new ButtonSetting(name, status, action));
    }

    public boolean isEnabled() { return enabled; }
    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean value) {
        if (value == enabled) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
}
