package de.jamie.client;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class Config {
    public static final int[] COLORS = {0x39FF14, 0xFFFFFF, 0x00E5FF, 0xFFE600, 0xFF4DD2, 0xFF4040};
    public static int accent = 0;
    public static int alpha = 160;          // Hintergrund-Transparenz 0..255
    public static boolean animations = true;
    public static int menuKey = 344;        // RECHTE UMSCHALTTASTE
    public static int corner1Key = 91, corner2Key = 93, anchorKey = 80, parkourKey = 82; // [ ] P R
    public static int gridRadius = 4;

    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("jamieclient");
    private static final Path FILE = DIR.resolve("config.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static int rgb(Module m) { return COLORS[m.color == 0 ? accent : m.color - 1]; }

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("accent", accent);
        root.addProperty("alpha", alpha);
        root.addProperty("animations", animations);
        root.addProperty("menuKey", menuKey);
        root.addProperty("corner1Key", corner1Key);
        root.addProperty("corner2Key", corner2Key);
        root.addProperty("anchorKey", anchorKey);
        root.addProperty("parkourKey", parkourKey);
        root.addProperty("gridRadius", gridRadius);
        JsonObject mods = new JsonObject();
        for (Module m : Modules.ALL) mods.add(m.id, GSON.toJsonTree(m));
        root.add("modules", mods);
        try {
            Files.createDirectories(DIR);
            Files.writeString(FILE, GSON.toJson(root));
        } catch (IOException e) {
            System.err.println("[Jamie Client] Speichern fehlgeschlagen: " + e);
        }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject r = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            accent = Math.floorMod(num(r, "accent", accent), COLORS.length);
            alpha = num(r, "alpha", alpha);
            if (r.has("animations")) animations = r.get("animations").getAsBoolean();
            menuKey = num(r, "menuKey", menuKey);
            corner1Key = num(r, "corner1Key", corner1Key);
            corner2Key = num(r, "corner2Key", corner2Key);
            anchorKey = num(r, "anchorKey", anchorKey);
            parkourKey = num(r, "parkourKey", parkourKey);
            gridRadius = num(r, "gridRadius", gridRadius);
            JsonObject mods = r.getAsJsonObject("modules");
            for (Module m : Modules.ALL) {
                if (mods == null || !mods.has(m.id)) continue;
                JsonObject o = mods.getAsJsonObject(m.id);
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                m.key = num(o, "key", m.key);
                m.x = num(o, "x", m.x);
                m.y = num(o, "y", m.y);
                if (o.has("scale")) m.scale = o.get("scale").getAsFloat();
                m.color = Math.floorMod(num(o, "color", m.color), COLORS.length + 1);
            }
        } catch (Exception e) {
            System.err.println("[Jamie Client] Laden fehlgeschlagen: " + e);
        }
    }

    private static int num(JsonObject o, String k, int def) { return o.has(k) ? o.get(k).getAsInt() : def; }
}
