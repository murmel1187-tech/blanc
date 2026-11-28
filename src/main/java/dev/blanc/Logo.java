package dev.blanc;

import net.minecraft.client.gui.GuiGraphics;

/** Draws the yin-yang logo from rectangles (no texture needed). */
public final class Logo {
    private Logo() {}

    public static void draw(GuiGraphics g, int cx, int cy, int r) {
        draw(g, cx, cy, r, 1, 0.0, 0xFFFFFFFF, 0xFF000000);
    }

    /** r = radius in pixels, cell = pixel size, angle = rotation in radians. */
    public static void draw(GuiGraphics g, int cx, int cy, int r, int cell, double angle, int whiteC, int blackC) {
        int n = Math.max(1, r / cell);
        double cos = Math.cos(-angle), sin = Math.sin(-angle);
        for (int j = -n; j < n; j++) {
            int runStart = -n, runCol = 0;
            for (int i = -n; i <= n; i++) {
                int col = 0;
                if (i < n) {
                    double x = (i + 0.5) / n, y = (j + 0.5) / n;
                    double d = x * x + y * y;
                    if (d <= 1.0) {
                        if (d >= 0.84) col = whiteC;
                        else {
                            double rx = x * cos - y * sin, ry = x * sin + y * cos;
                            boolean white = rx >= 0;
                            double top = rx * rx + (ry + 0.5) * (ry + 0.5);
                            double bot = rx * rx + (ry - 0.5) * (ry - 0.5);
                            if (top <= 0.25) white = false;
                            if (bot <= 0.25) white = true;
                            if (top <= 0.025) white = true;
                            if (bot <= 0.025) white = false;
                            col = white ? whiteC : blackC;
                        }
                    }
                }
                if (col != runCol) {
                    if (runCol != 0) g.fill(cx + runStart * cell, cy + j * cell, cx + i * cell, cy + (j + 1) * cell, runCol);
                    runStart = i;
                    runCol = col;
                }
            }
        }
    }
}
