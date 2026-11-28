package dev.blanc;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Black & white mod menu. Clicks are handled by invisible vanilla buttons,
 * the look is drawn on top by this screen.
 */
public class BlancScreen extends Screen {
    private static final int PW = 440, PH = 270;
    private static final int CARD_W = (PW - 28) / 2, CARD_H = 34, GAP = 6;
    private static final int PER_PAGE = 8;

    private record Cell(int x, int y, int w, int h, String label, Module module, boolean active) {}

    private int px, py;
    private EditBox search;
    private String query = "";
    private Module.Category filter = null;
    private int page = 0;
    private int pages = 1;
    private boolean dirty = true;
    private final List<AbstractWidget> dynamic = new ArrayList<>();
    private final List<Cell> cells = new ArrayList<>();

    public BlancScreen() {
        super(Component.literal("Blanc"));
    }

    @Override
    protected void init() {
        px = (width - PW) / 2;
        py = (height - PH) / 2;
        search = new EditBox(font, px + PW - 160, py + 10, 150, 16, Component.literal("Search"));
        search.setHint(Component.literal("Search..."));
        search.setMaxLength(32);
        search.setValue(query);
        search.setResponder(s -> { query = s; page = 0; dirty = true; });
        addRenderableWidget(search);
        dirty = true;
    }

    @Override
    public void tick() {
        if (dirty) { dirty = false; build(); }
    }

    private void addDyn(int x, int y, int w, int h, Runnable action) {
        Button b = Button.builder(Component.empty(), btn -> action.run()).bounds(x, y, w, h).build();
        dynamic.add(b);
        addRenderableWidget(b);
    }

    private void build() {
        for (AbstractWidget w : dynamic) removeWidget(w);
        dynamic.clear();
        cells.clear();

        // category tabs
        int tx = px + 10, ty = py + 42;
        addTab(tx, ty, "ALL", null);
        tx += 64;
        for (Module.Category c : Module.Category.values()) {
            addTab(tx, ty, c.label, c);
            tx += 64;
        }

        // filtered modules
        List<Module> list = new ArrayList<>();
        String q = query.toLowerCase(Locale.ROOT).trim();
        for (Module m : ModuleManager.all()) {
            if (filter != null && m.category != filter) continue;
            if (!q.isEmpty() && !m.name.toLowerCase(Locale.ROOT).contains(q)
                    && !m.description.toLowerCase(Locale.ROOT).contains(q)) continue;
            list.add(m);
        }
        pages = Math.max(1, (list.size() + PER_PAGE - 1) / PER_PAGE);
        if (page >= pages) page = pages - 1;

        int start = page * PER_PAGE;
        for (int i = 0; i < PER_PAGE && start + i < list.size(); i++) {
            Module m = list.get(start + i);
            int col = i % 2, row = i / 2;
            int x = px + 10 + col * (CARD_W + 8);
            int y = py + 68 + row * (CARD_H + GAP);
            cells.add(new Cell(x, y, CARD_W, CARD_H, m.name, m, false));
            addDyn(x, y, CARD_W, CARD_H, m::toggle);
        }

        // paging
        int ny = py + PH - 28;
        int cx = px + PW / 2;
        cells.add(new Cell(cx - 70, ny, 24, 16, "<", null, false));
        addDyn(cx - 70, ny, 24, 16, () -> { if (page > 0) { page--; dirty = true; } });
        cells.add(new Cell(cx + 46, ny, 24, 16, ">", null, false));
        addDyn(cx + 46, ny, 24, 16, () -> { if (page < pages - 1) { page++; dirty = true; } });
    }

    private void addTab(int x, int y, String label, Module.Category c) {
        cells.add(new Cell(x, y, 60, 16, label, null, filter == c));
        addDyn(x, y, 60, 16, () -> { filter = c; page = 0; dirty = true; });
    }

    // ---------- drawing ----------

    private static void box(GuiGraphics g, int x, int y, int w, int h, int border, int fill) {
        g.fill(x, y, x + w, y + h, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xB0000000);
        box(g, px, py, PW, PH, 0xFFFFFFFF, 0xFF0A0A0A);
        Logo.draw(g, px + 26, py + 24, 12);
        g.drawString(font, Component.literal("BLANC").withStyle(ChatFormatting.BOLD), px + 46, py + 15, 0xFFFFFFFF, false);
        g.drawString(font, "CLIENT", px + 46, py + 26, 0xFF8A8A8A, false);
        g.fill(px + 10, py + 36, px + PW - 10, py + 37, 0xFF333333);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);

        for (Cell c : cells) {
            boolean hover = mouseX >= c.x && mouseX < c.x + c.w && mouseY >= c.y && mouseY < c.y + c.h;
            if (c.module != null) drawCard(g, c, hover);
            else {
                boolean active = c.active;
                int border = active ? 0xFFFFFFFF : hover ? 0xFFFFFFFF : 0xFF555555;
                box(g, c.x, c.y, c.w, c.h, border, active ? 0xFFFFFFFF : 0xFF000000);
                int tw = font.width(c.label);
                g.drawString(font, c.label, c.x + (c.w - tw) / 2, c.y + (c.h - 8) / 2,
                        active ? 0xFF000000 : 0xFFFFFFFF, false);
            }
        }

        String pl = (page + 1) + " / " + pages;
        g.drawString(font, pl, px + PW / 2 - font.width(pl) / 2, py + PH - 24, 0xFFFFFFFF, false);
        g.drawString(font, "Right Shift: open menu  |  ESC: close", px + 10, py + PH - 12, 0xFF666666, false);
    }

    private void drawCard(GuiGraphics g, Cell c, boolean hover) {
        Module m = c.module;
        boolean on = m.isEnabled();
        int border = on ? 0xFFFFFFFF : hover ? 0xFFAAAAAA : 0xFF444444;
        box(g, c.x, c.y, c.w, c.h, border, on ? 0xFF1E1E1E : 0xFF111111);

        g.drawString(font, Component.literal(m.name).withStyle(ChatFormatting.BOLD), c.x + 8, c.y + 7, 0xFFFFFFFF, false);
        String desc = font.plainSubstrByWidth(m.description, c.w - 70);
        g.drawString(font, desc, c.x + 8, c.y + 20, 0xFF8A8A8A, false);

        int bx = c.x + c.w - 44, by = c.y + 9;
        String t = on ? "ON" : "OFF";
        if (on) g.fill(bx, by, bx + 36, by + 16, 0xFFFFFFFF);
        else box(g, bx, by, 36, 16, 0xFF666666, 0xFF000000);
        g.drawString(font, t, bx + (36 - font.width(t)) / 2, by + 4, on ? 0xFF000000 : 0xFF999999, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
