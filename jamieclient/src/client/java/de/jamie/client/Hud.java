package de.jamie.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import java.util.Locale;

public final class Hud {
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] DIRS = {"Süden", "Südwesten", "Westen", "Nordwesten", "Norden", "Nordosten", "Osten", "Südosten"};

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        Tracker.pollMouse(mc);
        if (mc.options.hudHidden || mc.currentScreen instanceof HudEditorScreen) return;
        drawAll(ctx, mc);
    }

    public static void drawAll(DrawContext ctx, MinecraftClient mc) {
        for (Module m : Modules.ALL) {
            if (!m.enabled || !m.movable()) continue;
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(m.x, m.y);
            ctx.getMatrices().scale(m.scale, m.scale);
            draw(ctx, mc, m);
            ctx.getMatrices().popMatrix();
        }
    }

    private static void draw(DrawContext ctx, MinecraftClient mc, Module m) {
        ClientPlayerEntity p = mc.player;
        switch (m.id) {
            case "keys" -> keys(ctx, mc, m);
            case "armor" -> {
                m.width = 60; m.height = 72;
                for (int i = 0; i < 4; i++) {
                    ItemStack s = p.getEquippedStack(ARMOR[i]);
                    if (s.isEmpty()) continue;
                    ctx.drawItem(s, 0, i * 18);
                    if (s.isDamageable()) text(ctx, mc, m, String.valueOf(s.getMaxDamage() - s.getDamage()), 20, i * 18 + 4);
                }
            }
            case "effects" -> {
                int i = 0;
                for (StatusEffectInstance e : p.getStatusEffects()) {
                    String time = e.isInfinite() ? "∞" : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
                    line(ctx, mc, m, e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time, i++ * 12);
                }
                m.height = Math.max(12, i * 12);
            }
            default -> {
                m.height = 12;
                line(ctx, mc, m, value(mc, m.id), 0);
            }
        }
    }

    private static String value(MinecraftClient mc, String id) {
        ClientPlayerEntity p = mc.player;
        BlockPos pos = p.getBlockPos();
        float yaw = MathHelper.wrapDegrees(p.getYaw());
        return switch (id) {
            case "cps" -> "CPS: " + Tracker.leftCps() + " | " + Tracker.rightCps();
            case "combo" -> "Combo: " + Tracker.combo;
            case "hits" -> (System.currentTimeMillis() - Tracker.lastHit < 400 ? "✔ TREFFER " : "Treffer: ") + Tracker.hits;
            case "reach" -> mc.targetedEntity == null || mc.crosshairTarget == null ? "Reichweite: –"
                    : fmt("Reichweite: %.2f", mc.crosshairTarget.getPos().distanceTo(p.getEyePos()));
            case "stats" -> "Klicks: " + Tracker.clicks + "  Beste Combo: " + Tracker.bestCombo;
            case "blocks" -> {
                int n = 0;
                for (int i = 0; i < 9; i++) {
                    ItemStack s = p.getInventory().getStack(i);
                    if (s.getItem() instanceof BlockItem) n += s.getCount();
                }
                yield "Blöcke: " + n;
            }
            case "sprint" -> "Sprint: " + (p.isSprinting() ? "AN" : "AUS");
            case "speed" -> fmt("%.2f Blöcke/s", Tracker.speed);
            case "jumps" -> "Sprünge: " + Tracker.jumps;
            case "distance" -> fmt("Strecke: %.0f m", Tracker.distance);
            case "parkour" -> Tracker.parkourStart == 0 ? "Parkour: Taste zum Start"
                    : fmt("Zeit: %.1f s  Stürze: %d", (System.currentTimeMillis() - Tracker.parkourStart) / 1000.0, Tracker.falls);
            case "direction" -> DIRS[Math.floorMod(Math.round(yaw / 45f), 8)] + fmt(" (%.0f°)", yaw);
            case "position" -> "Block " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " | Chunk " + (pos.getX() >> 4) + " " + (pos.getZ() >> 4);
            case "fps" -> "FPS: " + mc.getCurrentFps();
            case "ping" -> {
                PlayerListEntry e = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
                yield "Ping: " + (e == null ? "–" : e.getLatency() + " ms");
            }
            case "xyz" -> fmt("XYZ: %.1f / %.1f / %.1f", p.getX(), p.getY(), p.getZ());
            case "biome" -> "Biom: " + mc.world.getBiome(pos).getKey().map(k -> k.getValue().getPath()).orElse("?");
            case "time" -> {
                long t = (mc.world.getTimeOfDay() + 6000) % 24000;
                yield String.format("Uhrzeit: %02d:%02d", t / 1000, t % 1000 * 60 / 1000);
            }
            case "inventory" -> {
                int free = 0;
                for (int i = 0; i < 36; i++) if (p.getInventory().getStack(i).isEmpty()) free++;
                yield "Freie Slots: " + free + "/36";
            }
            case "durability" -> {
                ItemStack s = p.getMainHandStack();
                yield s.isDamageable() ? "Haltbarkeit: " + (s.getMaxDamage() - s.getDamage()) + "/" + s.getMaxDamage() : "Haltbarkeit: –";
            }
            case "compass" -> {
                String[] c = {"S", "SW", "W", "NW", "N", "NO", "O", "SO"};
                int i = Math.floorMod(Math.round(yaw / 45f), 8);
                yield c[(i + 7) % 8] + "  [ " + c[i] + " ]  " + c[(i + 1) % 8];
            }
            default -> id;
        };
    }

    private static String fmt(String f, Object... a) { return String.format(Locale.GERMANY, f, a); }

    private static void line(DrawContext ctx, MinecraftClient mc, Module m, String s, int y) {
        int w = mc.textRenderer.getWidth(s) + 6;
        m.width = w;
        ctx.fill(0, y, w, y + 12, Config.alpha << 24);
        text(ctx, mc, m, s, 3, y + 2);
    }

    private static void text(DrawContext ctx, MinecraftClient mc, Module m, String s, int x, int y) {
        ctx.drawText(mc.textRenderer, s, x, y, 0xFF000000 | Config.rgb(m), true);
    }

    private static void keys(DrawContext ctx, MinecraftClient mc, Module m) {
        m.width = 62; m.height = 62;
        var o = mc.options;
        key(ctx, mc, m, "W", 21, 0, 20, o.forwardKey.isPressed());
        key(ctx, mc, m, "A", 0, 21, 20, o.leftKey.isPressed());
        key(ctx, mc, m, "S", 21, 21, 20, o.backKey.isPressed());
        key(ctx, mc, m, "D", 42, 21, 20, o.rightKey.isPressed());
        key(ctx, mc, m, "LMT", 0, 42, 30, o.attackKey.isPressed());
        key(ctx, mc, m, "RMT", 32, 42, 30, o.useKey.isPressed());
    }

    private static void key(DrawContext ctx, MinecraftClient mc, Module m, String s, int x, int y, int w, boolean down) {
        ctx.fill(x, y, x + w, y + 20, down ? 0xFF000000 | Config.rgb(m) : Config.alpha << 24);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, s, x + w / 2, y + 6, down ? 0xFF000000 : 0xFFFFFFFF);
    }

    public static void crosshair(DrawContext ctx) {
        Module m = Modules.get("crosshair");
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        int c = 0xFF000000 | Config.rgb(m), len = Math.round(5 * m.scale), gap = 2;
        ctx.fill(cx - gap - len, cy, cx - gap, cy + 1, c);
        ctx.fill(cx + gap + 1, cy, cx + gap + 1 + len, cy + 1, c);
        ctx.fill(cx, cy - gap - len, cx + 1, cy - gap, c);
        ctx.fill(cx, cy + gap + 1, cx + 1, cy + gap + 1 + len, c);
    }
}
