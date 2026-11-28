package dev.blanc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("blanc.json"); }

    private Config() {}

    public static void load() {
        try {
            Path p = path();
            if (!Files.exists(p)) return;
            Map<String, Boolean> map = GSON.fromJson(Files.readString(p), new TypeToken<Map<String, Boolean>>() {}.getType());
            if (map == null) return;
            for (Module m : ModuleManager.all()) {
                Boolean b = map.get(m.name);
                if (b != null) m.loadEnabled(b);
            }
        } catch (Exception e) {
            System.err.println("[Blanc] Could not load config: " + e);
        }
    }

    public static void save() {
        try {
            Map<String, Boolean> map = new LinkedHashMap<>();
            for (Module m : ModuleManager.all()) map.put(m.name, m.isEnabled());
            Files.writeString(path(), GSON.toJson(map));
        } catch (Exception e) {
            System.err.println("[Blanc] Could not save config: " + e);
        }
    }
}
