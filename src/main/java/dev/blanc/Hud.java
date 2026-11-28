package dev.blanc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class Hud {
    private Hud() {}

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) return;

        int y = 4;
        for (Module m : ModuleManager.all()) {
            if (!m.isEnabled()) continue;
            String text = m.hudLine(mc);
            if (text == null) continue;
            for (String line : text.split("\n")) {
                int w = mc.font.width(line);
                g.fill(4, y - 1, 4 + w + 8, y + 10, 0x90000000);
                g.fill(4, y - 1, 5, y + 10, 0xFFFFFFFF);
                g.drawString(mc.font, line, 9, y, 0xFFFFFFFF, false);
                y += 12;
            }
        }
        for (Module m : ModuleManager.all()) if (m.isEnabled()) m.render(g, mc);
    }
}
