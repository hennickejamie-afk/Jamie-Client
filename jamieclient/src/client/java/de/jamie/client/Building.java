package de.jamie.client;

import com.google.gson.Gson;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Gitter, Blockvorschau und Blueprints als rein lokale Partikel. */
public final class Building {
    private static final Path FILE = Config.DIR.resolve("blueprints.json");
    private static final int LIMIT = 600;

    public static List<List<int[]>> blueprints = new ArrayList<>();
    public static int selected = 0;
    private static BlockPos corner1, corner2, anchor;
    private static int timer;

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            int[][][] data = new Gson().fromJson(Files.readString(FILE), int[][][].class);
            blueprints = new ArrayList<>();
            for (int[][] b : data) blueprints.add(new ArrayList<>(Arrays.asList(b)));
        } catch (Exception e) {
            System.err.println("[Jamie Client] Blueprints nicht lesbar: " + e);
        }
    }

    private static void save() {
        try {
            Files.createDirectories(Config.DIR);
            Files.writeString(FILE, new Gson().toJson(blueprints));
        } catch (IOException e) {
            System.err.println("[Jamie Client] Blueprints nicht gespeichert: " + e);
        }
    }

    private static BlockPos looking(MinecraftClient mc) {
        return mc.crosshairTarget instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK ? h.getBlockPos() : null;
    }

    public static void setCorner(MinecraftClient mc, int n) {
        BlockPos p = looking(mc);
        if (p == null) return;
        if (n == 1) { corner1 = p; msg(mc, "Ecke 1 gesetzt"); return; }
        corner2 = p;
        if (corner1 == null) { msg(mc, "Zuerst Ecke 1 setzen"); return; }
        int ax = Math.min(corner1.getX(), corner2.getX()), bx = Math.max(corner1.getX(), corner2.getX());
        int ay = Math.min(corner1.getY(), corner2.getY()), by = Math.max(corner1.getY(), corner2.getY());
        int az = Math.min(corner1.getZ(), corner2.getZ()), bz = Math.max(corner1.getZ(), corner2.getZ());
        if ((long) (bx - ax + 1) * (by - ay + 1) * (bz - az + 1) > 32768) { msg(mc, "Bereich zu groß (max. 32768)"); return; }
        List<int[]> blocks = new ArrayList<>();
        for (BlockPos q : BlockPos.iterate(ax, ay, az, bx, by, bz))
            if (!mc.world.getBlockState(q).isAir()) blocks.add(new int[]{q.getX() - ax, q.getY() - ay, q.getZ() - az});
        blueprints.add(blocks);
        selected = blueprints.size() - 1;
        save();
        msg(mc, "Vorlage " + blueprints.size() + " gespeichert (" + blocks.size() + " Blöcke)");
    }

    public static void setAnchor(MinecraftClient mc) {
        BlockPos p = looking(mc);
        if (p != null) { anchor = p.up(); msg(mc, "Vorschau platziert"); }
    }

    public static void next() { if (!blueprints.isEmpty()) selected = (selected + 1) % blueprints.size(); }

    public static void delete() {
        if (blueprints.isEmpty()) return;
        blueprints.remove(Math.min(selected, blueprints.size() - 1));
        selected = 0;
        save();
    }

    private static void msg(MinecraftClient mc, String s) {
        mc.player.sendMessage(net.minecraft.text.Text.literal("[Jamie] " + s), true);
    }

    private static void dot(MinecraftClient mc, double x, double y, double z) {
        mc.world.addParticleClient(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, 0, 0);
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || ++timer % 8 != 0) return;
        if (Modules.on("grid")) {
            BlockPos p = mc.player.getBlockPos();
            int r = Config.gridRadius;
            for (int x = -r; x <= r + 1; x++)
                for (int z = -r; z <= r + 1; z++)
                    dot(mc, p.getX() + x, p.getY() + 0.05, p.getZ() + z);
        }
        if (Modules.on("preview") && mc.crosshairTarget instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK) {
            BlockPos t = h.getBlockPos().offset(h.getSide());
            for (int i = 0; i < 8; i++)
                dot(mc, t.getX() + (i & 1), t.getY() + ((i >> 1) & 1), t.getZ() + ((i >> 2) & 1));
        }
        if (Modules.on("blueprint") && anchor != null && !blueprints.isEmpty()) {
            int n = 0;
            for (int[] b : blueprints.get(Math.min(selected, blueprints.size() - 1))) {
                BlockPos q = anchor.add(b[0], b[1], b[2]);
                if (!mc.world.getBlockState(q).isAir()) continue; // schon gebaut
                dot(mc, q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5);
                if (++n >= LIMIT) break;
            }
        }
    }
}
