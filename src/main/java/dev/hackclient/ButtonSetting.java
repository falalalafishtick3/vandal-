package dev.hackclient;

import java.util.function.Supplier;

/** A clickable row in a module's settings: name on the left, live status text on the right. */
public class ButtonSetting {
    public final String name;
    public final Supplier<String> status;
    public final Runnable action;

    public ButtonSetting(String name, Supplier<String> status, Runnable action) {
        this.name = name;
        this.status = status;
        this.action = action;
    }
}
