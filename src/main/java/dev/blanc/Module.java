package dev.blanc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public abstract class Module {
    public enum Category {
        HUD("HUD"), PLAYER("PLAYER"), RENDER("RENDER");
        public final String label;
        Category(String label) { this.label = label; }
    }

    public final String name;
    public final String description;
    public final Category category;
    private boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public boolean isEnabled() { return enabled; }

    /** Used when loading the config (no hooks, no save). */
    void loadEnabled(boolean e) { this.enabled = e; }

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

    /** Text line(s) for the top-left info stack. Separate lines with \n. */
    public String hudLine(Minecraft mc) { return null; }

    /** Custom HUD drawing. */
    public void render(GuiGraphics g, Minecraft mc) {}
}
