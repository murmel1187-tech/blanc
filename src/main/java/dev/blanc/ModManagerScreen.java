package dev.blanc;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/** Mod manager for the title screen: lists installed mods and lets you upload new .jar files. */
public class ModManagerScreen extends PollScreen {
    private static final int PW = 440, PH = 270, ROWS = 8, ROW_H = 22;
    private static final List<String> PENDING = new CopyOnWriteArrayList<>();

    private record Row(String title, String id, String version, boolean pending) {}

    private final Screen parent;
    private final List<Row> installed = new ArrayList<>();
    private volatile String status = "";
    private volatile boolean chooserOpen;
    private int page;

    public ModManagerScreen(Screen parent) {
        super(Component.literal("Mod Manager"));
        this.parent = parent;
        List<ModContainer> mods = new ArrayList<>();
        for (ModContainer c : FabricLoader.getInstance().getAllMods()) {
            if (c.getContainingMod().isPresent()) continue; // skip nested jars (e.g. Fabric API modules)
            if (c.getMetadata().getId().equals("java")) continue;
            mods.add(c);
        }
        mods.sort(Comparator.comparing(c -> c.getMetadata().getName().toLowerCase(Locale.ROOT)));
        for (ModContainer c : mods) {
            installed.add(new Row(c.getMetadata().getName(), c.getMetadata().getId(),
                    c.getMetadata().getVersion().getFriendlyString(), false));
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    // ---------- adding mods ----------

    private void addMods(List<Path> paths) {
        Path dir = FabricLoader.getInstance().getGameDir().resolve("mods");
        int ok = 0, skipped = 0, failed = 0;
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            status = "Could not open the mods folder: " + e.getMessage();
            return;
        }
        for (Path p : paths) {
            String name = p.getFileName().toString();
            if (!name.toLowerCase(Locale.ROOT).endsWith(".jar")) { skipped++; continue; }
            try {
                Files.copy(p, dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                if (!PENDING.contains(name)) PENDING.add(name);
                ok++;
            } catch (Exception e) {
                failed++;
            }
        }
        if (ok > 0) {
            status = "Added " + ok + " mod(s) - restart Minecraft to load them."
                    + (skipped > 0 ? " Skipped " + skipped + " non-.jar file(s)." : "")
                    + (failed > 0 ? " " + failed + " failed." : "");
        } else {
            status = skipped > 0 ? "Only .jar files can be added." : "Could not copy the file(s).";
        }
    }

    /** Drag & drop of .jar files onto the game window. */
    public void onFilesDrop(List<Path> paths) {
        addMods(paths);
    }

    private void upload() {
        if (chooserOpen) return;
        chooserOpen = true;
        status = "Choose one or more .jar files...";
        Thread t = new Thread(() -> {
            try {
                System.setProperty("java.awt.headless", "false");
                java.awt.FileDialog fd = new java.awt.FileDialog((java.awt.Frame) null, "Select mod .jar", java.awt.FileDialog.LOAD);
                fd.setMultipleMode(true);
                fd.setFile("*.jar");
                fd.setFilenameFilter((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".jar"));
                fd.setVisible(true);
                File[] files = fd.getFiles();
                fd.dispose();
                List<Path> paths = new ArrayList<>();
                for (File f : files) paths.add(f.toPath());
                if (paths.isEmpty()) status = "No file selected.";
                else addMods(paths);
            } catch (Throwable e) {
                status = "File chooser not available - drag & drop a .jar into this window instead.";
            } finally {
                chooserOpen = false;
            }
        }, "Blanc-FileChooser");
        t.setDaemon(true);
        t.start();
    }

    private void openFolder() {
        Path dir = FabricLoader.getInstance().getGameDir().resolve("mods");
        Thread t = new Thread(() -> {
            try {
                java.awt.Desktop.getDesktop().open(dir.toFile());
            } catch (Throwable e) {
                status = "Could not open the folder: " + dir;
            }
        }, "Blanc-OpenFolder");
        t.setDaemon(true);
        t.start();
    }

    // ---------- rendering ----------

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        poll();
        UI.background(g, width, height);

        int px = (width - PW) / 2, py = (height - PH) / 2;
        UI.box(g, px, py, PW, PH, UI.WHITE, 0xFF0A0A0A);
        Logo.draw(g, px + 26, py + 24, 12);
        g.drawString(font, Component.literal("MOD MANAGER").withStyle(ChatFormatting.BOLD), px + 46, py + 15, UI.WHITE, false);

        List<Row> rows = new ArrayList<>();
        for (String n : PENDING) rows.add(new Row(n, "added this session", "RESTART", true));
        rows.addAll(installed);
        g.drawString(font, installed.size() + " mods installed", px + 46, py + 26, UI.GRAY, false);

        int ux = px + PW - 10 - 130, uy = py + 14;
        boolean hu = UI.in(mx, my, ux, uy, 130, 18);
        UI.button(g, font, ux, uy, 130, 18, chooserOpen ? "WAITING..." : "UPLOAD MOD", hu, true);
        g.fill(px + 10, py + 40, px + PW - 10, py + 41, 0xFF333333);
        g.drawString(font, "Tip: drag & drop .jar files into this window (Fabric, 1.21.11).", px + 10, py + 46, 0xFF666666, false);

        int pages = Math.max(1, (rows.size() + ROWS - 1) / ROWS);
        if (page >= pages) page = pages - 1;
        int start = page * ROWS;
        int y0 = py + 58;
        for (int i = 0; i < ROWS && start + i < rows.size(); i++) {
            Row r = rows.get(start + i);
            int y = y0 + i * ROW_H;
            int x = px + 10, w = PW - 20;
            UI.box(g, x, y, w, ROW_H - 2, r.pending ? UI.WHITE : 0xFF333333, r.pending ? 0xFF1E1E1E : 0xFF111111);
            Component name = Component.literal(r.title).withStyle(ChatFormatting.BOLD);
            g.drawString(font, name, x + 8, y + 6, UI.WHITE, false);
            int nw = font.width(name);
            String id = font.plainSubstrByWidth(r.id, w - nw - 130);
            g.drawString(font, id, x + 16 + nw, y + 6, UI.GRAY, false);
            String v = font.plainSubstrByWidth(r.version, 100);
            g.drawString(font, v, x + w - 8 - font.width(v), y + 6, r.pending ? UI.WHITE : UI.GRAY, false);
        }

        int ny = py + PH - 32;
        boolean hb = UI.in(mx, my, px + 10, ny, 70, 16);
        boolean ho = UI.in(mx, my, px + 86, ny, 100, 16);
        boolean hp = UI.in(mx, my, px + PW - 96, ny, 24, 16);
        boolean hn = UI.in(mx, my, px + PW - 34, ny, 24, 16);
        UI.button(g, font, px + 10, ny, 70, 16, "BACK", hb, false);
        UI.button(g, font, px + 86, ny, 100, 16, "OPEN FOLDER", ho, false);
        UI.button(g, font, px + PW - 96, ny, 24, 16, "<", hp, false);
        UI.button(g, font, px + PW - 34, ny, 24, 16, ">", hn, false);
        String pl = (page + 1) + "/" + pages;
        g.drawString(font, pl, px + PW - 65 - font.width(pl) / 2, ny + 4, UI.WHITE, false);
        g.drawString(font, font.plainSubstrByWidth(status, PW - 20), px + 10, py + PH - 12, UI.WHITE, false);

        if (pressed) {
            if (hu) upload();
            else if (hb) onClose();
            else if (ho) openFolder();
            else if (hp && page > 0) page--;
            else if (hn && page < pages - 1) page++;
        }
    }
}
