package de.jamie.client;

public class Module {
    public enum Cat {
        PVP("PvP"), BUILDING("Building"), MOVEMENT("Movement"), HUD("HUD"), ANZEIGE("Anzeige"), EINSTELLUNGEN("Einstellungen");
        public final String title;
        Cat(String t) { title = t; }
    }
    public final String id, name;
    public final Cat cat;
    public boolean enabled;
    public int key = -1;           // GLFW-Taste, -1 = keine
    public int x, y;
    public float scale = 1f;
    public int color = 0;          // 0 = Akzentfarbe, sonst Index in Config.COLORS + 1
    public transient int width = 60, height = 12;

    public Module(String id, String name, Cat cat, boolean enabled, int x, int y) {
        this.id = id; this.name = name; this.cat = cat; this.enabled = enabled; this.x = x; this.y = y;
    }
    /** Nur Elemente mit Position sind verschiebbar. */
    public boolean movable() { return x >= 0; }
}
