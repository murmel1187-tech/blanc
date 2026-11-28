package dev.blanc;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;

/** Clean black & white title screen (replaces the vanilla one). */
public class BlancTitleScreen extends PollScreen {
    public BlancTitleScreen() {
        super(Component.literal("Blanc"));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        poll();

        g.fillGradient(0, 0, width, height, 0xFF000000, 0xFF181818);
        double t = (System.currentTimeMillis() % 3_600_000L) / 1000.0;
        Logo.draw(g, width / 2, height / 2, Math.min(width, height) * 45 / 100, 2, t * 0.12, 0x16FFFFFF, 0x70000000);

        int cx = width / 2;
        int top = Math.max(6, (height - 222) / 2);
        int logoR = 28;
        Logo.draw(g, cx, top + logoR, logoR);

        int titleY = top + 2 * logoR + 10;
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate((float) cx, (float) titleY);
        pose.scale(2f, 2f);
        Component title = Component.literal("BLANC").withStyle(ChatFormatting.BOLD);
        g.drawString(font, title, -font.width(title) / 2, 0, UI.WHITE, false);
        pose.popMatrix();
        String sub = "C L I E N T";
        g.drawString(font, sub, cx - font.width(sub) / 2, titleY + 18, UI.GRAY, false);

        int bw = 200, bh = 24, bx = cx - bw / 2;
        int y0 = titleY + 18 + 8 + 16;
        int y1 = y0 + 30, y2 = y0 + 60, y3 = y0 + 90;
        int half = (bw - 6) / 2;

        boolean h0 = UI.in(mx, my, bx, y0, bw, bh), h1 = UI.in(mx, my, bx, y1, bw, bh), h2 = UI.in(mx, my, bx, y2, bw, bh);
        boolean h3 = UI.in(mx, my, bx, y3, half, bh), h4 = UI.in(mx, my, bx + half + 6, y3, half, bh);
        UI.button(g, font, bx, y0, bw, bh, "SINGLEPLAYER", h0, false);
        UI.button(g, font, bx, y1, bw, bh, "MULTIPLAYER", h1, false);
        UI.button(g, font, bx, y2, bw, bh, "MODS", h2, true);
        UI.button(g, font, bx, y3, half, bh, "OPTIONS", h3, false);
        UI.button(g, font, bx + half + 6, y3, half, bh, "QUIT", h4, false);

        g.drawString(font, "Blanc Client 1.0.0", 6, height - 12, 0xFF666666, false);
        String mc = "Minecraft 1.21.11";
        g.drawString(font, mc, width - font.width(mc) - 6, height - 12, 0xFF666666, false);

        if (pressed) {
            if (h0) minecraft.setScreen(new SelectWorldScreen(this));
            else if (h1) minecraft.setScreen(new JoinMultiplayerScreen(this));
            else if (h2) minecraft.setScreen(new ModManagerScreen(this));
            else if (h3) minecraft.setScreen(new OptionsScreen(this, minecraft.options));
            else if (h4) minecraft.stop();
        }
    }
}
