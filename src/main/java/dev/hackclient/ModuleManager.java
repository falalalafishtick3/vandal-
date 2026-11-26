package dev.hackclient;

import dev.hackclient.module.combat.*;
import dev.hackclient.module.debug.*;
import dev.hackclient.module.exploits.*;
import dev.hackclient.module.misc.*;
import dev.hackclient.module.movement.*;
import dev.hackclient.module.other.*;
import dev.hackclient.module.player.*;
import dev.hackclient.module.render.*;
import dev.hackclient.module.world.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // Combat
        add(new AimAssist()); add(new AutoLog()); add(new AutoTotem()); add(new KillAura()); add(new TriggerBot());
        // Exploits
        add(new Reach());
        // Miscellaneous
        add(new AntiAFK()); add(new AutoRespawn()); add(new Sneak());
        // Movement
        add(new AutoWalk()); add(new FastFall()); add(new Fly()); add(new HighJump());
        add(new NoFall()); add(new Speed()); add(new Sprint()); add(new Step());
        // Render
        add(new ESP()); add(new BaseFinder()); add(new ItemESP()); add(new Zoom()); add(new TimeChanger()); add(new Coordinates()); add(new FOVModifier()); add(new Fullbright()); add(new NoBob()); add(new NoWeather());
        // World
        add(new AutoMine()); add(new SchematicBuilder());
        // Other
        add(new HUD());
        // Debug
        add(new UptimeResolver());

        modules.sort(Comparator.comparing(m -> m.name.toLowerCase()));
    }

    private void add(Module m) { modules.add(m); }

    public List<Module> all() { return modules; }

    public List<Module> byCategory(Category c) {
        return modules.stream().filter(m -> m.category == c).toList();
    }

    public void tick() {
        for (Module m : modules) if (m.isEnabled()) m.onTick();
    }
}
