package de.jamie.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import java.util.*;
import java.util.function.*;

public class MenuScreen extends Screen {
    private record Zone(int x, int y, int w, int h, Runnable left, Runnable right) {}
    private record Row(String label, Supplier<String> value, Runnable left, Runnable right) {}

    private final List<Zone> zones = new ArrayList<>();
    private Module.Cat cat = Module.Cat.PVP;
    private String search = "";
    private IntConsumer waiting;
    private int scroll;
    private final long opened = System.currentTimeMillis();

    public MenuScreen() { super(Text.literal("Jamie Client")); }

    private static String keyName(int k) {
        return k < 0 ? "–" : InputUtil.Type.KEYSYM.createFromCode(k).getLocalizedText().getString();
    }

    private Row bind(String label, IntSupplier get, IntConsumer set) {
        return new Row(label, () -> keyName(get.getAsInt()), () -> waiting = set, () -> set.accept(-1));
    }

    private List<Row> rows() {
        List<Row> rows = new ArrayList<>();
        String q = search.toLowerCase(Locale.GERMANY);
        for (Module m : Modules.ALL) {
            if (q.isEmpty() ? m.cat != cat : !m.name.toLowerCase(Locale.GERMANY).contains(q)) continue;
            rows.add(new Row(m.name, () -> m.enabled ? "AN" : "AUS", () -> m.enabled = !m.enabled, () -> m.enabled = !m.enabled));
            rows.add(bind("   Taste", () -> m.key, k -> m.key = k));
            if (m.cat != Module.Cat.BUILDING)
                rows.add(new Row("   Farbe", () -> m.color == 0 ? "Akzent" : "Farbe " + m.color,
                        () -> m.color = (m.color + 1) % (Config.COLORS.length + 1), () -> m.color = 0));
            if (m.cat != Module.Cat.BUILDING)
                rows.add(new Row("   Größe (L+ / R-)", () -> String.format("%.2f", m.scale),
                        () -> m.scale = Math.min(3f, m.scale + 0.25f), () -> m.scale = Math.max(0.5f, m.scale - 0.25f)));
        }
        if (q.isEmpty() && cat == Module.Cat.BUILDING) {
            rows.add(bind("Taste: Ecke 1", () -> Config.corner1Key, k -> Config.corner1Key = k));
            rows.add(bind("Taste: Ecke 2 + speichern", () -> Config.corner2Key, k -> Config.corner2Key = k));
            rows.add(bind("Taste: Vorschau setzen", () -> Config.anchorKey, k -> Config.anchorKey = k));
            rows.add(new Row("Vorlage wählen", () -> Building.blueprints.isEmpty() ? "keine" : (Building.selected + 1) + "/" + Building.blueprints.size(),
                    Building::next, Building::next));
            rows.add(new Row("Vorlage löschen (Rechtsklick)", () -> "X", () -> {}, Building::delete));
            rows.add(new Row("Gitter-Radius", () -> "" + Config.gridRadius,
                    () -> Config.gridRadius = Math.min(10, Config.gridRadius + 1), () -> Config.gridRadius = Math.max(1, Config.gridRadius - 1)));
        }
        if (q.isEmpty() && cat == Module.Cat.MOVEMENT)
            rows.add(bind("Taste: Parkour Start/Reset", () -> Config.parkourKey, k -> Config.parkourKey = k));
        if (q.isEmpty() && (cat == Module.Cat.ANZEIGE || cat == Module.Cat.EINSTELLUNGEN)) {
            if (cat == Module.Cat.ANZEIGE) {
                rows.add(new Row("Akzentfarbe", () -> "Farbe " + (Config.accent + 1),
                        () -> Config.accent = (Config.accent + 1) % Config.COLORS.length, () -> Config.accent = 0));
                rows.add(new Row("Deckkraft (L+ / R-)", () -> "" + Config.alpha,
                        () -> Config.alpha = Math.min(255, Config.alpha + 20), () -> Config.alpha = Math.max(0, Config.alpha - 20)));
                rows.add(new Row("Animationen", () -> Config.animations ? "AN" : "AUS",
                        () -> Config.animations = !Config.animations, () -> {}));
                rows.add(new Row("HUD verschieben", () -> "Öffnen", () -> client.setScreen(new HudEditorScreen()), () -> {}));
            } else {
                rows.add(bind("Taste: Menü öffnen", () -> Config.menuKey, k -> { if (k >= 0) Config.menuKey = k; }));
                rows.add(new Row("Konfiguration speichern", () -> "OK", Config::save, () -> {}));
                rows.add(new Row("Konfiguration laden", () -> "OK", Config::load, () -> {}));
            }
        }
        return rows;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x90000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        zones.clear();
        int accent = 0xFF000000 | Config.COLORS[Config.accent];
        float t = Config.animations ? Math.min(1f, (System.currentTimeMillis() - opened) / 200f) : 1f;
        int w = Math.min(380, width - 20), h = Math.min(240, height - 20);
        int x = (width - w) / 2, y = (height - h) / 2 + Math.round((1 - t) * (1 - t) * 30);
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, accent);
        ctx.fill(x, y, x + w, y + h, 0xF00A0A0A);
        ctx.drawText(textRenderer, "JAMIE CLIENT", x + 8, y + 8, accent, true);
        ctx.drawText(textRenderer, "Suche: " + search + "_", x + 110, y + 8, 0xFFFFFFFF, false);

        int cy = y + 26;
        for (Module.Cat c : Module.Cat.values()) {
            boolean sel = c == cat && search.isEmpty();
            ctx.fill(x + 4, cy, x + 94, cy + 16, sel ? accent : 0xFF181818);
            ctx.drawText(textRenderer, c.title, x + 9, cy + 4, sel ? 0xFF000000 : 0xFFFFFFFF, false);
            zones.add(new Zone(x + 4, cy, 90, 16, () -> { cat = c; search = ""; scroll = 0; }, () -> {}));
            cy += 18;
        }

        List<Row> rows = rows();
        int visible = (h - 44) / 16;
        scroll = Math.max(0, Math.min(scroll, rows.size() - visible));
        for (int i = 0; i < visible && i + scroll < rows.size(); i++) {
            Row r = rows.get(i + scroll);
            int ry = y + 26 + i * 16, rx = x + 100, rw = w - 106;
            boolean hover = mx >= rx && mx < rx + rw && my >= ry && my < ry + 15;
            ctx.fill(rx, ry, rx + rw, ry + 15, hover ? 0xFF262626 : 0xFF151515);
            ctx.drawText(textRenderer, r.label(), rx + 4, ry + 4, 0xFFFFFFFF, false);
            String v = r.value().get();
            ctx.drawText(textRenderer, v, rx + rw - 4 - textRenderer.getWidth(v), ry + 4, v.equals("AUS") ? 0xFF888888 : accent, false);
            zones.add(new Zone(rx, ry, rw, 15, r.left(), r.right()));
        }
        ctx.drawText(textRenderer, waiting != null ? "Taste drücken (ESC = keine)" : "Links/Rechtsklick ändert, Mausrad scrollt",
                x + 100, y + h - 12, 0xFFAAAAAA, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Zone z : List.copyOf(zones)) {
            if (click.x() >= z.x() && click.x() < z.x() + z.w() && click.y() >= z.y() && click.y() < z.y() + z.h()) {
                (click.button() == 1 ? z.right() : z.left()).run();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical) * 2;
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int k = input.key();
        if (waiting != null) {
            waiting.accept(k == 256 ? -1 : k);
            waiting = null;
            return true;
        }
        if (k == 259 && !search.isEmpty()) { search = search.substring(0, search.length() - 1); return true; }
        if (k == Config.menuKey) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (waiting == null && search.length() < 20) {
            search += new String(Character.toChars(input.codepoint()));
            scroll = 0;
        }
        return true;
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
