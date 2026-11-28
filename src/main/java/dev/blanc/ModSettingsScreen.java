package dev.blanc;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/** Settings of one mod: size, background, colors, position reset. */
public class ModSettingsScreen extends PollScreen {
    private static final int[] COLORS = {
            0xFFFFFF, 0xAAAAAA, 0x000000, 0xFF4D4D, 0xFFA533,
            0xFFE14D, 0x4DFF6A, 0x4DE1FF, 0x4D6AFF, 0xFF66C4};

    private final Screen parent;
    private final Module m;
    private int active = -1;

    public ModSettingsScreen(Screen parent, Module m) {
        super(Component.literal(m.name));
        this.parent = parent;
        this.m = m;
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }

    private boolean toggle(GuiGraphics g, int x, int y, int w, String label, boolean v, int mx, int my) {
        g.drawString(font, label, x, y + 4, UI.WHITE, false);
        int bx = x + w - 40;
        boolean hover = UI.in(mx, my, bx, y, 40, 16);
        if (v) g.fill(bx, y, bx + 40, y + 16, UI.WHITE);
        else UI.box(g, bx, y, 40, 16, hover ? UI.WHITE : 0xFF666666, UI.BLACK);
        String t = v ? "ON" : "OFF";
        g.drawString(font, t, bx + (40 - font.width(t)) / 2, y + 4, v ? UI.BLACK : 0xFF999999, false);
        return (pressed && hover) ? !v : v;
    }

    private float slider(GuiGraphics g, int id, int x, int y, int w, String label, float v, float min, float max, String valText, int mx, int my) {
        g.drawString(font, label, x, y + 2, UI.WHITE, false);
        int tx = x + 90, tw = w - 146;
        if (pressed && UI.in(mx, my, tx - 4, y - 2, tw + 8, 14)) active = id;
        if (down && active == id) {
            float t = Math.max(0f, Math.min(1f, (mx - tx) / (float) tw));
            v = min + t * (max - min);
        }
        if (released && active == id) { active = -1; Config.save(); }
        float t = (v - min) / (max - min);
        int kx = tx + (int) (tw * t);
        g.fill(tx, y + 5, tx + tw, y + 7, 0xFF555555);
        g.fill(tx, y + 5, kx, y + 7, UI.WHITE);
        g.fill(kx - 3, y + 1, kx + 3, y + 11, UI.WHITE);
        g.drawString(font, valText, x + w - 48, y + 2, UI.GRAY, false);
        return v;
    }

    private int swatches(GuiGraphics g, int x, int y, String label, int cur, int mx, int my) {
        g.drawString(font, label, x, y + 5, UI.WHITE, false);
        int sx = x + 70;
        for (int i = 0; i < COLORS.length; i++) {
            int bx = sx + i * 22;
            boolean sel = (cur & 0xFFFFFF) == COLORS[i];
            UI.box(g, bx, y, 18, 18, sel ? UI.WHITE : 0xFF555555, 0xFF000000 | COLORS[i]);
            if (pressed && UI.in(mx, my, bx, y, 18, 18)) { cur = COLORS[i]; Config.save(); }
        }
        return cur;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        poll();
        boolean hud = m.isHud();
        int pw = 320, ph = hud ? 300 : 110 + 24 * m.settings.size();
        int px = (width - pw) / 2, py = (height - ph) / 2;

        g.fill(0, 0, width, height, 0xB0000000);
        UI.box(g, px, py, pw, ph, UI.WHITE, 0xFF0A0A0A);
        g.drawString(font, Component.literal(m.name.toUpperCase()).withStyle(ChatFormatting.BOLD), px + 12, py + 10, UI.WHITE, false);
        g.drawString(font, font.plainSubstrByWidth(m.description, pw - 24), px + 12, py + 22, UI.GRAY, false);
        g.fill(px + 10, py + 34, px + pw - 10, py + 35, 0xFF333333);

        int x = px + 12, w = pw - 24, y = py + 44;
        boolean en = toggle(g, x, y, w, "Enabled", m.isEnabled(), mx, my);
        if (en != m.isEnabled()) m.setEnabled(en);
        y += 24;

        if (!hud) {
            if (m.settings.isEmpty()) g.drawString(font, "This mod has no further settings.", x, y + 6, UI.GRAY, false);
            int sid = 10;
            for (Module.Setting s : m.settings) {
                float v = m.values.getOrDefault(s.key(), s.def());
                v = slider(g, sid++, x, y, w, s.label(), v, s.min(), s.max(), String.valueOf(Math.round(v)), mx, my);
                m.values.put(s.key(), (float) Math.round(v));
                y += 24;
            }
        } else {
            Module.Style st = m.style;

            // preview
            UI.box(g, x, y, w, 56, 0xFF333333, 0xFF050505);
            float ps = Math.min(st.scale, Math.min(48f / Math.max(1, m.h), (w - 20f) / Math.max(1, m.w)));
            var pose = g.pose();
            pose.pushMatrix();
            pose.translate((float) (x + 10), y + (56 - m.h * ps) / 2f);
            pose.scale(ps, ps);
            Hud.editing = true;
            m.draw(g, minecraft);
            Hud.editing = false;
            pose.popMatrix();
            y += 64;

            float sc = slider(g, 0, x, y, w, "Size", st.scale, 0.5f, 3.0f,
                    String.format(Locale.ROOT, "%.2fx", st.scale), mx, my);
            st.scale = Math.round(sc * 20f) / 20f;
            y += 24;

            st.bg = toggle(g, x, y, w, "Background", st.bg, mx, my);
            y += 24;

            float a = slider(g, 1, x, y, w, "Bg opacity", st.bgAlpha, 0f, 255f,
                    Math.round(st.bgAlpha / 2.55f) + "%", mx, my);
            st.bgAlpha = Math.round(a);
            y += 26;

            st.textColor = swatches(g, x, y, "Text color", st.textColor, mx, my);
            y += 28;
            st.bgColor = swatches(g, x, y, "Bg color", st.bgColor, mx, my);
            y += 30;

            int bw = 94;
            boolean hr = UI.in(mx, my, x, y, bw, 18);
            UI.button(g, font, x, y, bw, 18, "RESET", hr, false);
            if (pressed && hr) { st.resetAll(); Config.save(); }

            if (minecraft.level != null) {
                boolean hm = UI.in(mx, my, x + bw + 7, y, bw, 18);
                UI.button(g, font, x + bw + 7, y, bw, 18, "MOVE", hm, false);
                if (pressed && hm) { minecraft.setScreen(new HudEditorScreen(parent)); return; }
            }
            boolean hd = UI.in(mx, my, x + 2 * (bw + 7), y, bw, 18);
            UI.button(g, font, x + 2 * (bw + 7), y, bw, 18, "DONE", hd, true);
            if (pressed && hd) { onClose(); return; }
            return;
        }

        int by = py + ph - 28;
        boolean hd = UI.in(mx, my, x + w - 94, by, 94, 18);
        UI.button(g, font, x + w - 94, by, 94, 18, "DONE", hd, true);
        if (pressed && hd) onClose();
    }
}
