package dev.blanc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static class Saved {
        public boolean enabled;
        public Float x, y, scale;
        public Boolean bg;
        public Integer bgAlpha, bgColor, textColor;
        public Map<String, Float> values;
    }

    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("blanc.json"); }

    private Config() {}

    public static void load() {
        try {
            Path p = path();
            if (!Files.exists(p)) return;
            JsonObject obj = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            for (Module m : ModuleManager.all()) {
                JsonElement e = obj.get(m.name);
                if (e == null) continue;
                if (e.isJsonPrimitive()) { m.loadEnabled(e.getAsBoolean()); continue; }
                Saved s = GSON.fromJson(e, Saved.class);
                m.loadEnabled(s.enabled);
                Module.Style st = m.style;
                if (s.x != null) st.x = s.x;
                if (s.y != null) st.y = s.y;
                if (s.scale != null) st.scale = s.scale;
                if (s.bg != null) st.bg = s.bg;
                if (s.bgAlpha != null) st.bgAlpha = s.bgAlpha;
                if (s.bgColor != null) st.bgColor = s.bgColor;
                if (s.textColor != null) st.textColor = s.textColor;
                if (s.values != null) {
                    for (Map.Entry<String, Float> en : s.values.entrySet()) {
                        if (en.getValue() != null && m.values.containsKey(en.getKey())) m.values.put(en.getKey(), en.getValue());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[Blanc] Could not load config: " + e);
        }
    }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            for (Module m : ModuleManager.all()) {
                Saved s = new Saved();
                s.enabled = m.isEnabled();
                if (m.isHud()) {
                    s.x = m.style.x; s.y = m.style.y; s.scale = m.style.scale;
                    s.bg = m.style.bg; s.bgAlpha = m.style.bgAlpha;
                    s.bgColor = m.style.bgColor; s.textColor = m.style.textColor;
                }
                if (!m.values.isEmpty()) s.values = new LinkedHashMap<>(m.values);
                root.add(m.name, GSON.toJsonTree(s));
            }
            Files.writeString(path(), GSON.toJson(root));
        } catch (Exception e) {
            System.err.println("[Blanc] Could not save config: " + e);
        }
    }
}
