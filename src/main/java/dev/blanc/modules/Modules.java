package dev.blanc.modules;

import dev.blanc.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static dev.blanc.Module.Category.*;

public final class Modules {
    private Modules() {}

    private static final int WHITE = 0xFFFFFFFF;
    private static final int BLACK = 0xFF000000;

    // ---------------- HUD text modules ----------------

    public static class Fps extends Module {
        public Fps() { super("FPS", "Shows your current frames per second.", HUD); }
        @Override public String hudLine(Minecraft mc) { return "FPS: " + mc.getFps(); }
    }

    public static class Ping extends Module {
        public Ping() { super("Ping", "Shows your latency to the server.", HUD); }
        @Override public String hudLine(Minecraft mc) {
            if (mc.player == null || mc.getConnection() == null) return null;
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            return info == null ? null : "Ping: " + info.getLatency() + " ms";
        }
    }

    public static class Coordinates extends Module {
        public Coordinates() { super("Coordinates", "Shows your XYZ position.", HUD); }
        @Override public String hudLine(Minecraft mc) {
            if (mc.player == null) return null;
            return String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        }
    }

    public static class Direction extends Module {
        public Direction() { super("Direction", "Shows which way you are facing.", HUD); }
        @Override public String hudLine(Minecraft mc) {
            if (mc.player == null) return null;
            String s = mc.player.getDirection().getSerializedName();
            return "Facing: " + Character.toUpperCase(s.charAt(0)) + s.substring(1);
        }
    }

    public static class Speed extends Module {
        public Speed() { super("Speed", "Shows your speed in blocks per second.", HUD); }
        @Override public String hudLine(Minecraft mc) {
            if (mc.player == null) return null;
            double dx = mc.player.getX() - mc.player.xo, dz = mc.player.getZ() - mc.player.zo;
            return String.format(Locale.ROOT, "Speed: %.2f b/s", Math.sqrt(dx * dx + dz * dz) * 20.0);
        }
    }

    public static class Clock extends Module {
        private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("HH:mm:ss");
        public Clock() { super("Clock", "Shows the real-world time.", HUD); }
        @Override public String hudLine(Minecraft mc) { return "Time: " + LocalTime.now().format(F); }
    }

    public static class MemoryUsage extends Module {
        public MemoryUsage() { super("Memory", "Shows used / max RAM of the game.", HUD); }
        @Override public String hudLine(Minecraft mc) {
            Runtime r = Runtime.getRuntime();
            long used = (r.totalMemory() - r.freeMemory()) / 1048576L;
            return "RAM: " + used + " / " + (r.maxMemory() / 1048576L) + " MB";
        }
    }

    public static class ItemCounter extends Module {
        public ItemCounter() { super("Item Counter", "Counts totems, crystals, pearls and golden apples.", HUD); }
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

    // ---------------- HUD custom render ----------------

    public static class Keystrokes extends Module {
        public Keystrokes() { super("Keystrokes", "Shows WASD and jump as keys on screen.", HUD); }

        private void key(GuiGraphics g, Minecraft mc, int x, int y, int w, int h, String label, boolean down) {
            g.fill(x, y, x + w, y + h, WHITE);
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, down ? WHITE : 0xC0000000);
            int tw = mc.font.width(label);
            g.drawString(mc.font, label, x + (w - tw) / 2, y + (h - 8) / 2, down ? BLACK : WHITE, false);
        }

        @Override public void render(GuiGraphics g, Minecraft mc) {
            int x = 6, y = g.guiHeight() / 2 - 24, s = 20, gap = 2;
            var o = mc.options;
            key(g, mc, x + s + gap, y, s, s, "W", o.keyUp.isDown());
            key(g, mc, x, y + s + gap, s, s, "A", o.keyLeft.isDown());
            key(g, mc, x + s + gap, y + s + gap, s, s, "S", o.keyDown.isDown());
            key(g, mc, x + 2 * (s + gap), y + s + gap, s, s, "D", o.keyRight.isDown());
            key(g, mc, x, y + 2 * (s + gap), 3 * s + 2 * gap, 12, "SPACE", o.keyJump.isDown());
        }
    }

    public static class ArmorHud extends Module {
        public ArmorHud() { super("Armor HUD", "Shows your armor and its durability on screen.", HUD); }
        @Override public void render(GuiGraphics g, Minecraft mc) {
            if (mc.player == null) return;
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int x = g.guiWidth() - 22;
            int y = g.guiHeight() - 24 - 4 * 18;
            for (int i = 0; i < slots.length; i++) {
                ItemStack st = mc.player.getItemBySlot(slots[i]);
                if (st.isEmpty()) continue;
                g.renderItem(st, x, y + i * 18);
                g.renderItemDecorations(mc.font, st, x, y + i * 18);
            }
        }
    }

    public static class PotionHud extends Module {
        public PotionHud() { super("Potion HUD", "Lists your active effects with their time left.", HUD); }
        @Override public void render(GuiGraphics g, Minecraft mc) {
            if (mc.player == null) return;
            int y = g.guiHeight() / 2 - 24;
            for (MobEffectInstance e : mc.player.getActiveEffects()) {
                String name = e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1);
                String time;
                if (e.isInfiniteDuration()) time = "inf";
                else { int s = e.getDuration() / 20; time = String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60); }
                String line = name + "  " + time;
                int w = mc.font.width(line);
                int x = g.guiWidth() - w - 12;
                g.fill(x - 4, y - 1, x + w + 4, y + 10, 0x90000000);
                g.fill(x + w + 3, y - 1, x + w + 4, y + 10, WHITE);
                g.drawString(mc.font, line, x, y, WHITE, false);
                y += 12;
            }
        }
    }

    public static class Watermark extends Module {
        public Watermark() { super("Watermark", "Blanc logo and name in the top right corner.", HUD); }
        @Override public void render(GuiGraphics g, Minecraft mc) {
            int w = g.guiWidth();
            dev.blanc.Logo.draw(g, w - 14, 14, 8);
            String t = "BLANC";
            g.drawString(mc.font, t, w - 26 - mc.font.width(t), 10, WHITE, false);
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
}
