package dev.blanc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class Module {
    public enum Category {
        HUD("HUD"), RENDER("RENDER"), PERFORMANCE("PERF");
        public final String label;
        Category(String label) { this.label = label; }
    }

    /** Per-mod HUD settings. x/y are fractions of the screen (0..1). */
    public static final class Style {
        public float x, y, defX, defY;
        public float scale = 1.0f;
        public boolean bg = true;
        public int bgAlpha = 150;
        public int bgColor = 0x000000;
        public int textColor = 0xFFFFFF;

        public void resetPos() { x = defX; y = defY; }
        public void resetAll() {
            resetPos();
            scale = 1.0f; bg = true; bgAlpha = 150; bgColor = 0x000000; textColor = 0xFFFFFF;
        }
    }

    public final String name;
    public final String description;
    public final Category category;
    public record Setting(String key, String label, float min, float max, float def) {}

    public final Style style = new Style();
    public final List<Setting> settings = new ArrayList<>();
    public final Map<String, Float> values = new LinkedHashMap<>();
    /** Unscaled size of the element, measured by the last draw() call. */
    public int w, h;
    private boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected void setting(String key, String label, float min, float max, float def) {
        settings.add(new Setting(key, label, min, max, def));
        values.put(key, def);
    }

    public float val(String key) { return values.getOrDefault(key, 0f); }

    /** Called every frame (and every tick) while the mod is enabled. */
    public void frame(Minecraft mc) {}

    protected void at(float x, float y) {
        style.x = style.defX = x;
        style.y = style.defY = y;
    }

    public boolean isHud() { return category == Category.HUD; }
    public boolean isEnabled() { return enabled; }

    /** Used when loading the config (no hooks, no save). */
    public void loadEnabled(boolean e) { this.enabled = e; }

    public void setEnabled(boolean e) {
        if (enabled == e) return;
        enabled = e;
        if (e) onEnable(Minecraft.getInstance()); else onDisable(Minecraft.getInstance());
        Config.save();
    }

    public void toggle() { setEnabled(!enabled); }

    public void onEnable(Minecraft mc) {}
    public void onDisable(Minecraft mc) {}
    public void tick(Minecraft mc) {}

    /** Text for simple text modules. Separate lines with \n. */
    public String hudLine(Minecraft mc) { return null; }

    /** Draws the element at (0,0). Must set w and h. */
    public void draw(GuiGraphics g, Minecraft mc) {
        String t = hudLine(mc);
        if (t == null && Hud.editing) t = name;
        if (t == null) { w = 0; h = 0; return; }
        Hud.drawLines(g, mc, this, t.split("\n"));
    }
}
