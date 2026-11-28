package dev.blanc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class Hud {
    /** True while an editor screen draws elements (shows placeholders for empty elements). */
    public static boolean editing = false;

    private Hud() {}

    public static int argb(int alpha, int rgb) {
        return ((alpha & 0xFF) << 24) | (rgb & 0xFFFFFF);
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** Screen rect {x, y, w, h} of an element in GUI pixels (scaled size). */
    public static float[] rect(Module m, int gw, int gh) {
        float s = m.style.scale;
        float rw = m.w * s, rh = m.h * s;
        float x = clamp(m.style.x * gw, 0, Math.max(0, gw - rw));
        float y = clamp(m.style.y * gh, 0, Math.max(0, gh - rh));
        return new float[]{x, y, rw, rh};
    }

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        ModuleManager.frame(mc);
        if (mc.options.hideGui || mc.player == null) return;
        if (mc.screen instanceof HudEditorScreen || mc.screen instanceof ModSettingsScreen) return;
        for (Module m : ModuleManager.all()) {
            if (m.isEnabled() && m.isHud()) renderElement(g, mc, m);
        }
    }

    public static void renderElement(GuiGraphics g, Minecraft mc, Module m) {
        float[] r = rect(m, g.guiWidth(), g.guiHeight());
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate(r[0], r[1]);
        pose.scale(m.style.scale, m.style.scale);
        m.draw(g, mc);
        pose.popMatrix();
    }

    /** Standard text box used by most HUD mods. */
    public static void drawLines(GuiGraphics g, Minecraft mc, Module m, String[] lines) {
        int pad = 3, tw = 0;
        for (String l : lines) tw = Math.max(tw, mc.font.width(l));
        m.w = tw + pad * 2;
        m.h = lines.length * 10 + pad * 2 - 1;
        Module.Style st = m.style;
        if (st.bg) g.fill(0, 0, m.w, m.h, argb(st.bgAlpha, st.bgColor));
        for (int i = 0; i < lines.length; i++) {
            g.drawString(mc.font, lines[i], pad, pad + i * 10, 0xFF000000 | st.textColor, false);
        }
    }
}
