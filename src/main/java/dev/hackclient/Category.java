package dev.hackclient;

public enum Category {
    COMBAT("Combat"),
    EXPLOITS("Exploits"),
    MISC("Miscellaneous"),
    MOVEMENT("Movement"),
    RENDER("Render"),
    VISUALS("Visuals"),
    WORLD("World"),
    OTHER("Other"),
    DEBUG("Debug");

    public final String label;
    Category(String label) { this.label = label; }
}
