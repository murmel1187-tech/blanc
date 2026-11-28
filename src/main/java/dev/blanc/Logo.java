package dev.blanc;

import net.minecraft.client.gui.GuiGraphics;

/** Draws the yin-yang logo pixel by pixel (no texture needed). */
public final class Logo {
    private Logo() {}

    public static void draw(GuiGraphics g, int cx, int cy, int r) {
        for (int dy = -r; dy < r; dy++) {
            for (int dx = -r; dx < r; dx++) {
                double x = (dx + 0.5) / r, y = (dy + 0.5) / r;
                double d = x * x + y * y;
                if (d > 1.0) continue;
                boolean white;
                if (d >= 0.84) {
                    white = true; // outline ring
                } else {
                    white = x >= 0;
                    double top = x * x + (y + 0.5) * (y + 0.5);
                    double bot = x * x + (y - 0.5) * (y - 0.5);
                    if (top <= 0.25) white = false;
                    if (bot <= 0.25) white = true;
                    if (top <= 0.025) white = true;
                    if (bot <= 0.025) white = false;
                }
                g.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, white ? 0xFFFFFFFF : 0xFF000000);
            }
        }
    }
}
