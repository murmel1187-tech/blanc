package dev.blanc;

import dev.blanc.modules.*;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    private ModuleManager() {}

    public static List<Module> all() { return Collections.unmodifiableList(MODULES); }

    public static void init() {
        // HUD
        MODULES.add(new Modules.Fps());
        MODULES.add(new Modules.Ping());
        MODULES.add(new Modules.Coordinates());
        MODULES.add(new Modules.Direction());
        MODULES.add(new Modules.Speed());
        MODULES.add(new Modules.Clock());
        MODULES.add(new Modules.MemoryUsage());
        MODULES.add(new Modules.ItemCounter());
        MODULES.add(new Modules.Keystrokes());
        MODULES.add(new Modules.ArmorHud());
        MODULES.add(new Modules.PotionHud());
        MODULES.add(new Modules.Watermark());
        // Render
        MODULES.add(new Modules.Fullbright());
        MODULES.add(new Modules.Zoom());
        // Performance
        MODULES.add(new Modules.FpsBoost());
        Config.load();
    }

    public static void tick(Minecraft mc) {
        for (Module m : MODULES) if (m.isEnabled()) m.tick(mc);
        frame(mc);
    }

    public static void frame(Minecraft mc) {
        for (Module m : MODULES) if (m.isEnabled()) m.frame(mc);
    }

    /** Restores vanilla values (gamma, fov) when the game closes. */
    public static void shutdown() {
        Minecraft mc = Minecraft.getInstance();
        for (Module m : MODULES) if (m.isEnabled()) m.onDisable(mc);
    }
}
