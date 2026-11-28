package dev.blanc;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class UI {
    public static final int WHITE = 0xFFFFFFFF, BLACK = 0xFF000000, GRAY = 0xFF8A8A8A;

    private UI() {}

    public static void box(GuiGraphics g, int x, int y, int w, int h, int border, int fill) {
        g.fill(x, y, x + w, y + h, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    /** Black gradient with a faint rotating yin-yang (used by Blanc screens). */
    public static void background(GuiGraphics g, int w, int h) {
        g.fillGradient(0, 0, w, h, 0xFF000000, 0xFF181818);
        double t = (System.currentTimeMillis() % 3_600_000L) / 1000.0;
        Logo.draw(g, w / 2, h / 2, Math.min(w, h) * 45 / 100, 2, t * 0.12, 0x16FFFFFF, 0x70000000);
    }

    public static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public static void button(GuiGraphics g, Font f, int x, int y, int w, int h, String label, boolean hover, boolean filled) {
        int border = (filled || hover) ? WHITE : 0xFF555555;
        int fill = filled ? WHITE : hover ? 0xFF1E1E1E : BLACK;
        box(g, x, y, w, h, border, fill);
        g.drawString(f, label, x + (w - f.width(label)) / 2, y + (h - 8) / 2, filled ? BLACK : WHITE, false);
    }
}
