package dev.blanc;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Drag the enabled HUD elements anywhere. Click "..." above an element for its settings. */
public class HudEditorScreen extends PollScreen {
    private final Screen parent;
    private Module dragging;
    private float grabX, grabY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("HUD Editor"));
        this.parent = parent;
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }

    private static void outline(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c);
        g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c);
        g.fill(x + w - 1, y, x + w, y + h, c);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        poll();
        g.fill(0, 0, width, height, 0x50000000);
        g.fill(width / 2, 0, width / 2 + 1, height, 0x22FFFFFF);
        g.fill(0, height / 2, width, height / 2 + 1, 0x22FFFFFF);

        List<Module> els = new ArrayList<>();
        for (Module m : ModuleManager.all()) if (m.isEnabled() && m.isHud()) els.add(m);

        Hud.editing = true;
        for (Module m : els) Hud.renderElement(g, minecraft, m);
        Hud.editing = false;

        // outlines + dots
        for (Module m : els) {
            float[] r = Hud.rect(m, width, height);
            int rx = (int) r[0], ry = (int) r[1], rw = Math.max(4, (int) r[2]), rh = Math.max(4, (int) r[3]);
            boolean hover = UI.in(mx, my, rx, ry, rw, rh);
            outline(g, rx - 1, ry - 1, rw + 2, rh + 2, (hover || dragging == m) ? 0xFFFFFFFF : 0xFF888888);
            int[] d = dots(r);
            UI.button(g, font, d[0], d[1], 16, 10, "...", UI.in(mx, my, d[0], d[1], 16, 10), false);
        }

        // title / hint / reset
        Component title = Component.literal("HUD EDITOR").withStyle(ChatFormatting.BOLD);
        g.drawString(font, title, width / 2 - font.width(title) / 2, 10, UI.WHITE, false);
        String hint = "Drag elements to move  |  ... = settings  |  ESC = save & close";
        g.drawString(font, hint, width / 2 - font.width(hint) / 2, height - 20, UI.GRAY, false);
        if (els.isEmpty()) {
            String none = "No HUD mods enabled. Turn some on in the mod menu first.";
            g.drawString(font, none, width / 2 - font.width(none) / 2, height / 2 - 4, UI.WHITE, false);
        }
        int rbx = width / 2 - 80, rby = height - 44;
        boolean rh = UI.in(mx, my, rbx, rby, 160, 16);
        UI.button(g, font, rbx, rby, 160, 16, "RESET ALL POSITIONS", rh, false);

        // input
        if (pressed) {
            if (rh) {
                for (Module m : els) m.style.resetPos();
                Config.save();
            } else {
                for (int i = els.size() - 1; i >= 0; i--) {
                    Module m = els.get(i);
                    float[] r = Hud.rect(m, width, height);
                    int[] d = dots(r);
                    if (UI.in(mx, my, d[0], d[1], 16, 10)) {
                        minecraft.setScreen(new ModSettingsScreen(this, m));
                        return;
                    }
                    if (UI.in(mx, my, (int) r[0], (int) r[1], Math.max(4, (int) r[2]), Math.max(4, (int) r[3]))) {
                        dragging = m;
                        grabX = mx - r[0];
                        grabY = my - r[1];
                        break;
                    }
                }
            }
        }
        if (dragging != null) {
            if (down) {
                float[] r = Hud.rect(dragging, width, height);
                float nx = Math.max(0, Math.min(width - r[2], mx - grabX));
                float ny = Math.max(0, Math.min(height - r[3], my - grabY));
                if (Math.abs(nx + r[2] / 2 - width / 2f) < 4) nx = width / 2f - r[2] / 2;
                if (Math.abs(ny + r[3] / 2 - height / 2f) < 4) ny = height / 2f - r[3] / 2;
                dragging.style.x = nx / width;
                dragging.style.y = ny / height;
            } else {
                dragging = null;
                Config.save();
            }
        }
    }

    private int[] dots(float[] r) {
        int x = (int) (r[0] + r[2]) - 16;
        int y = r[1] >= 12 ? (int) r[1] - 12 : (int) (r[1] + r[3]) + 2;
        return new int[]{Math.max(0, x), y};
    }
}
