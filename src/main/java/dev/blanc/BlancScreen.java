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

/** Black & white mod menu. Clicks use invisible vanilla buttons, the look is drawn on top. */
public class BlancScreen extends Screen {
    private static final int PW = 440, PH = 270;
    private static final int CARD_W = (PW - 28) / 2, CARD_H = 34, GAP = 6;
    private static final int PER_PAGE = 8;

    private record Cell(int x, int y, int w, int h, String label, Module module, boolean active) {}

    private final Screen parent;
    private int px, py;
    private EditBox search;
    private String query = "";
    private Module.Category filter = null;
    private int page = 0;
    private int pages = 1;
    private boolean dirty = true;
    private final List<AbstractWidget> dynamic = new ArrayList<>();
    private final List<Cell> cells = new ArrayList<>();

    public BlancScreen(Screen parent) {
        super(Component.literal("Blanc"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        dynamic.clear();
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

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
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

        int tx = px + 10, ty = py + 42;
        addTab(tx, ty, "ALL", null);
        tx += 62;
        for (Module.Category c : Module.Category.values()) {
            addTab(tx, ty, c.label, c);
            tx += 62;
        }
        if (minecraft.level != null) {
            int ex = px + PW - 10 - 100;
            cells.add(new Cell(ex, ty, 100, 16, "EDIT HUD", null, false));
            addDyn(ex, ty, 100, 16, () -> minecraft.setScreen(new HudEditorScreen(this)));
        }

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
            cells.add(new Cell(x + CARD_W - 26, y + 9, 20, 16, "...", null, false));
            // the "..." button is added first so it wins over the card button
            addDyn(x + CARD_W - 26, y + 9, 20, 16, () -> minecraft.setScreen(new ModSettingsScreen(this, m)));
            addDyn(x, y, CARD_W, CARD_H, m::toggle);
        }

        int ny = py + PH - 28, cx = px + PW / 2;
        cells.add(new Cell(cx - 70, ny, 24, 16, "<", null, false));
        addDyn(cx - 70, ny, 24, 16, () -> { if (page > 0) { page--; dirty = true; } });
        cells.add(new Cell(cx + 46, ny, 24, 16, ">", null, false));
        addDyn(cx + 46, ny, 24, 16, () -> { if (page < pages - 1) { page++; dirty = true; } });
    }

    private void addTab(int x, int y, String label, Module.Category c) {
        cells.add(new Cell(x, y, 58, 16, label, null, filter == c));
        addDyn(x, y, 58, 16, () -> { filter = c; page = 0; dirty = true; });
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xB0000000);
        UI.box(g, px, py, PW, PH, UI.WHITE, 0xFF0A0A0A);
        Logo.draw(g, px + 26, py + 24, 12);
        g.drawString(font, Component.literal("BLANC").withStyle(ChatFormatting.BOLD), px + 46, py + 15, UI.WHITE, false);
        g.drawString(font, "CLIENT", px + 46, py + 26, UI.GRAY, false);
        g.fill(px + 10, py + 36, px + PW - 10, py + 37, 0xFF333333);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);

        for (Cell c : cells) {
            boolean hover = UI.in(mouseX, mouseY, c.x, c.y, c.w, c.h);
            if (c.module != null) drawCard(g, c, hover);
            else UI.button(g, font, c.x, c.y, c.w, c.h, c.label, hover, c.active);
        }

        String pl = (page + 1) + " / " + pages;
        g.drawString(font, pl, px + PW / 2 - font.width(pl) / 2, py + PH - 24, UI.WHITE, false);
        g.drawString(font, "Right Shift: open menu  |  ESC: close  |  ... = mod settings", px + 10, py + PH - 12, 0xFF666666, false);
    }

    private void drawCard(GuiGraphics g, Cell c, boolean hover) {
        Module m = c.module;
        boolean on = m.isEnabled();
        int border = on ? UI.WHITE : hover ? 0xFFAAAAAA : 0xFF444444;
        UI.box(g, c.x, c.y, c.w, c.h, border, on ? 0xFF1E1E1E : 0xFF111111);

        g.drawString(font, Component.literal(m.name).withStyle(ChatFormatting.BOLD), c.x + 8, c.y + 7, UI.WHITE, false);
        g.drawString(font, font.plainSubstrByWidth(m.description, c.w - 90), c.x + 8, c.y + 20, UI.GRAY, false);

        int bx = c.x + c.w - 66, by = c.y + 9;
        String t = on ? "ON" : "OFF";
        if (on) g.fill(bx, by, bx + 34, by + 16, UI.WHITE);
        else UI.box(g, bx, by, 34, 16, 0xFF666666, UI.BLACK);
        g.drawString(font, t, bx + (34 - font.width(t)) / 2, by + 4, on ? UI.BLACK : 0xFF999999, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
