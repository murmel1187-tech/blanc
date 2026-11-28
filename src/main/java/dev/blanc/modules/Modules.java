package dev.blanc.modules;

import dev.blanc.Hud;
import dev.blanc.Logo;
import dev.blanc.Module;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static dev.blanc.Module.Category.*;

public final class Modules {
    private Modules() {}

    private static void outline(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c);
        g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c);
        g.fill(x + w - 1, y, x + w, y + h, c);
    }

    // ---------------- HUD text modules ----------------

    public static class Fps extends Module {
        public Fps() { super("FPS", "Shows your current frames per second.", HUD); at(0.01f, 0.01f); }
        @Override public String hudLine(Minecraft mc) { return "FPS: " + mc.getFps(); }
    }

    public static class Ping extends Module {
        public Ping() { super("Ping", "Shows your latency to the server.", HUD); at(0.01f, 0.06f); }
        @Override public String hudLine(Minecraft mc) {
            if (mc.player == null || mc.getConnection() == null) return null;
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            return info == null ? null : "Ping: " + info.getLatency() + " ms";
        }
    }

    public static class Coordinates extends Module {
        public Coordinates() { super("Coordinates", "Shows your XYZ position.", HUD); at(0.01f, 0.11f); }
        @Override public String hudLine(Minecraft mc) {
            if (mc.player == null) return null;
            return String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        }
    }

    public static class Direction extends Module {
        public Direction() { super("Direction", "Shows which way you are facing.", HUD); at(0.01f, 0.16f); }
        @Override public String hudLine(Minecraft mc) {
            if (mc.player == null) return null;
            String s = mc.player.getDirection().getSerializedName();
            return "Facing: " + Character.toUpperCase(s.charAt(0)) + s.substring(1);
        }
    }

    public static class Speed extends Module {
        public Speed() { super("Speed", "Shows your speed in blocks per second.", HUD); at(0.01f, 0.21f); }
        @Override public String hudLine(Minecraft mc) {
            if (mc.player == null) return null;
            double dx = mc.player.getX() - mc.player.xo, dz = mc.player.getZ() - mc.player.zo;
            return String.format(Locale.ROOT, "Speed: %.2f b/s", Math.sqrt(dx * dx + dz * dz) * 20.0);
        }
    }

    public static class Clock extends Module {
        private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("HH:mm:ss");
        public Clock() { super("Clock", "Shows the real-world time.", HUD); at(0.01f, 0.26f); }
        @Override public String hudLine(Minecraft mc) { return "Time: " + LocalTime.now().format(F); }
    }

    public static class MemoryUsage extends Module {
        public MemoryUsage() { super("Memory", "Shows used / max RAM of the game.", HUD); at(0.01f, 0.31f); }
        @Override public String hudLine(Minecraft mc) {
            Runtime r = Runtime.getRuntime();
            long used = (r.totalMemory() - r.freeMemory()) / 1048576L;
            return "RAM: " + used + " / " + (r.maxMemory() / 1048576L) + " MB";
        }
    }

    public static class ItemCounter extends Module {
        public ItemCounter() { super("Item Counter", "Counts totems, crystals, pearls and golden apples.", HUD); at(0.01f, 0.36f); }
        private static int count(Inventory inv, Item item) {
            int n = 0;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                if (s.is(item)) n += s.getCount();
            }
            return n;
        }
        @Override public String hudLine(Minecraft mc) {
            if (mc.player == null) return null;
            Inventory inv = mc.player.getInventory();
            return "Totems " + count(inv, Items.TOTEM_OF_UNDYING)
                    + " | Crystals " + count(inv, Items.END_CRYSTAL)
                    + " | Pearls " + count(inv, Items.ENDER_PEARL)
                    + " | Apples " + count(inv, Items.GOLDEN_APPLE);
        }
    }

    // ---------------- HUD custom draw ----------------

    public static class Keystrokes extends Module {
        public Keystrokes() { super("Keystrokes", "Shows WASD and jump as keys on screen.", HUD); at(0.01f, 0.5f); }

        private void key(GuiGraphics g, Minecraft mc, int x, int y, int w, int h, String label, boolean down) {
            int tc = 0xFF000000 | style.textColor;
            if (down) g.fill(x, y, x + w, y + h, tc);
            else {
                if (style.bg) g.fill(x, y, x + w, y + h, Hud.argb(style.bgAlpha, style.bgColor));
                outline(g, x, y, w, h, tc);
            }
            int lc = down ? (0xFF000000 | style.bgColor) : tc;
            g.drawString(mc.font, label, x + (w - mc.font.width(label)) / 2, y + (h - 8) / 2, lc, false);
        }

        @Override public void draw(GuiGraphics g, Minecraft mc) {
            int s = 20, gap = 2;
            w = 3 * s + 2 * gap;
            h = 2 * (s + gap) + 12;
            var o = mc.options;
            key(g, mc, s + gap, 0, s, s, "W", o.keyUp.isDown());
            key(g, mc, 0, s + gap, s, s, "A", o.keyLeft.isDown());
            key(g, mc, s + gap, s + gap, s, s, "S", o.keyDown.isDown());
            key(g, mc, 2 * (s + gap), s + gap, s, s, "D", o.keyRight.isDown());
            key(g, mc, 0, 2 * (s + gap), w, 12, "SPACE", o.keyJump.isDown());
        }
    }

    public static class ArmorHud extends Module {
        public ArmorHud() { super("Armor HUD", "Shows your armor and its durability on screen.", HUD); at(0.96f, 0.55f); }
        @Override public void draw(GuiGraphics g, Minecraft mc) {
            w = 18; h = 72;
            if (style.bg) g.fill(0, 0, w, h, Hud.argb(style.bgAlpha, style.bgColor));
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < slots.length; i++) {
                ItemStack st = mc.player == null ? ItemStack.EMPTY : mc.player.getItemBySlot(slots[i]);
                if (st.isEmpty()) {
                    if (Hud.editing) outline(g, 1, i * 18 + 1, 16, 16, 0x55FFFFFF);
                    continue;
                }
                g.renderItem(st, 1, i * 18 + 1);
                g.renderItemDecorations(mc.font, st, 1, i * 18 + 1);
            }
        }
    }

    public static class PotionHud extends Module {
        public PotionHud() { super("Potion HUD", "Lists your active effects with their time left.", HUD); at(0.85f, 0.4f); }
        @Override public void draw(GuiGraphics g, Minecraft mc) {
            List<String> lines = new ArrayList<>();
            if (mc.player != null) {
                for (MobEffectInstance e : mc.player.getActiveEffects()) {
                    String name = e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1);
                    String time;
                    if (e.isInfiniteDuration()) time = "inf";
                    else { int s = e.getDuration() / 20; time = String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60); }
                    lines.add(name + "  " + time);
                }
            }
            if (lines.isEmpty()) {
                if (!Hud.editing) { w = 0; h = 0; return; }
                lines.add("Potion HUD");
            }
            Hud.drawLines(g, mc, this, lines.toArray(new String[0]));
        }
    }

    public static class Watermark extends Module {
        public Watermark() { super("Watermark", "Blanc logo and name on your screen.", HUD); at(0.9f, 0.01f); }
        @Override public void draw(GuiGraphics g, Minecraft mc) {
            String t = "BLANC";
            w = 21 + mc.font.width(t) + 5;
            h = 20;
            if (style.bg) g.fill(0, 0, w, h, Hud.argb(style.bgAlpha, style.bgColor));
            Logo.draw(g, 10, 10, 7);
            g.drawString(mc.font, t, 21, 6, 0xFF000000 | style.textColor, false);
        }
    }

    // ---------------- Player ----------------

    public static class AutoSprint extends Module {
        private boolean forced;
        public AutoSprint() { super("Auto Sprint", "Sprints automatically while you walk forward.", PLAYER); }
        @Override public void tick(Minecraft mc) {
            if (mc.player == null) return;
            boolean want = mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()
                    && !mc.player.horizontalCollision && !mc.player.isUsingItem();
            if (want) { mc.options.keySprint.setDown(true); forced = true; }
            else if (forced) { mc.options.keySprint.setDown(false); forced = false; }
        }
        @Override public void onDisable(Minecraft mc) {
            if (forced) { mc.options.keySprint.setDown(false); forced = false; }
        }
    }

    // ---------------- Render ----------------

    public static class Fullbright extends Module {
        private Double prev;
        public Fullbright() { super("Fullbright", "Maximum brightness everywhere, even in caves.", RENDER); }
        @Override public void tick(Minecraft mc) {
            var gamma = mc.options.gamma();
            if (prev == null) prev = gamma.get();
            if (gamma.get() < 15.0) gamma.set(15.0);
        }
        @Override public void onDisable(Minecraft mc) {
            if (prev != null) { mc.options.gamma().set(prev); prev = null; }
        }
    }

    public static class Zoom extends Module {
        private Integer prev;
        public Zoom() { super("Zoom", "Zooms in permanently (FOV 30). Toggle it on and off.", RENDER); }
        @Override public void tick(Minecraft mc) {
            var fov = mc.options.fov();
            if (prev == null) prev = fov.get();
            if (fov.get() != 30) fov.set(30);
        }
        @Override public void onDisable(Minecraft mc) {
            if (prev != null) { mc.options.fov().set(prev); prev = null; }
        }
    }

    // ---------------- Performance ----------------

    public static class FpsBoost extends Module {
        private boolean applied;
        private Integer rd, sd, blend;
        private Double eds;
        private Boolean shadows;
        private ParticleStatus particles;
        private GraphicsStatus gfx;

        public FpsBoost() {
            super("FPS Boost", "Fast graphics, fewer particles and shadows for more FPS.", PERFORMANCE);
            loadEnabled(true); // on by default
        }

        @Override public void tick(Minecraft mc) {
            if (applied) return;
            var o = mc.options;
            rd = o.renderDistance().get();
            if (rd > 12) o.renderDistance().set(12);
            sd = o.simulationDistance().get();
            if (sd > 8) o.simulationDistance().set(8);
            eds = o.entityDistanceScaling().get();
            if (eds > 0.75) o.entityDistanceScaling().set(0.75);
            shadows = o.entityShadows().get();
            o.entityShadows().set(false);
            blend = o.biomeBlendRadius().get();
            if (blend > 1) o.biomeBlendRadius().set(1);
            particles = o.particles().get();
            if (particles == ParticleStatus.ALL) o.particles().set(ParticleStatus.DECREASED);
            gfx = o.graphicsMode().get();
            if (gfx != GraphicsStatus.FAST) o.graphicsMode().set(GraphicsStatus.FAST);
            applied = true;
        }

        @Override public void onDisable(Minecraft mc) {
            if (!applied) return;
            var o = mc.options;
            o.renderDistance().set(rd);
            o.simulationDistance().set(sd);
            o.entityDistanceScaling().set(eds);
            o.entityShadows().set(shadows);
            o.biomeBlendRadius().set(blend);
            o.particles().set(particles);
            o.graphicsMode().set(gfx);
            applied = false;
        }
    }
}
