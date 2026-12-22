package de.jamie.client;

import de.jamie.client.Module.Cat;
import java.util.*;

public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    private static final Map<String, Module> BY_ID = new HashMap<>();

    private static void add(String id, String name, Cat cat, boolean on, int x, int y) {
        Module m = new Module(id, name, cat, on, x, y);
        ALL.add(m);
        BY_ID.put(id, m);
    }
    static {
        add("cps", "CPS-Anzeige", Cat.PVP, true, 5, 5);
        add("keys", "Keystrokes", Cat.PVP, true, 5, 110);
        add("combo", "Combo-Zähler", Cat.PVP, true, 5, 17);
        add("hits", "Trefferanzeige", Cat.PVP, true, 5, 29);
        add("reach", "Reichweite (Info)", Cat.PVP, false, 5, 41);
        add("stats", "Kampfstatistik", Cat.PVP, false, 5, 53);
        add("crosshair", "Eigenes Fadenkreuz", Cat.PVP, false, -1, -1);
        add("armor", "Rüstungsanzeige", Cat.PVP, true, 5, 180);
        add("effects", "Trankeffekte", Cat.PVP, true, 110, 5);

        add("grid", "Bau-Gitter", Cat.BUILDING, false, -1, -1);
        add("preview", "Blockvorschau", Cat.BUILDING, false, -1, -1);
        add("blueprint", "Blueprint-Vorschau", Cat.BUILDING, false, -1, -1);
        add("blocks", "Blockvorrat (Hotbar)", Cat.BUILDING, false, 220, 5);

        add("sprint", "Sprint-Anzeige", Cat.MOVEMENT, true, 5, 65);
        add("speed", "Geschwindigkeit", Cat.MOVEMENT, false, 5, 77);
        add("jumps", "Sprungzähler", Cat.MOVEMENT, false, 5, 89);
        add("distance", "Bewegungsstatistik", Cat.MOVEMENT, false, 5, 101);
        add("parkour", "Parkour-Training", Cat.MOVEMENT, false, 110, 60);
        add("direction", "Richtungsanzeige", Cat.MOVEMENT, false, 110, 72);
        add("position", "Positionsanzeige (Block/Chunk)", Cat.MOVEMENT, false, 110, 84);

        add("fps", "FPS", Cat.HUD, true, 300, 5);
        add("ping", "Ping", Cat.HUD, true, 300, 17);
        add("xyz", "XYZ-Koordinaten", Cat.HUD, true, 300, 29);
        add("biome", "Biom", Cat.HUD, false, 300, 41);
        add("time", "Minecraft-Uhrzeit", Cat.HUD, false, 300, 53);
        add("inventory", "Inventarstatus", Cat.HUD, false, 300, 65);
        add("durability", "Haltbarkeit (Hand)", Cat.HUD, false, 300, 77);
        add("compass", "Kompass", Cat.HUD, false, 180, 20);
    }
    public static Module get(String id) { return BY_ID.get(id); }
    public static boolean on(String id) { return BY_ID.get(id).enabled; }
}
