package de.jamie.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.lwjgl.glfw.GLFW;
import java.util.*;

/** Sammelt reine Anzeige-Werte. Sendet nichts an den Server. */
public final class Tracker {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean leftDown, rightDown, wasOnGround = true;
    private static double lastX, lastZ, lastY;
    private static boolean hasLast;

    public static int clicks, hits, combo, bestCombo, jumps, falls;
    public static long lastHit, parkourStart;
    public static double speed, distance;

    /** Wird pro Frame aufgerufen. */
    public static void pollMouse(MinecraftClient mc) {
        long win = mc.getWindow().getHandle();
        boolean active = mc.currentScreen == null;
        boolean l = active && GLFW.glfwGetMouseButton(win, 0) == GLFW.GLFW_PRESS;
        boolean r = active && GLFW.glfwGetMouseButton(win, 1) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (l && !leftDown) { LEFT.add(now); clicks++; }
        if (r && !rightDown) { RIGHT.add(now); clicks++; }
        leftDown = l;
        rightDown = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
    }
    public static int leftCps() { return LEFT.size(); }
    public static int rightCps() { return RIGHT.size(); }

    public static void onHit() {
        hits++;
        combo++;
        bestCombo = Math.max(bestCombo, combo);
        lastHit = System.currentTimeMillis();
    }

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) { hasLast = false; return; }
        if (p.hurtTime > 0 || System.currentTimeMillis() - lastHit > 3000) combo = 0;
        if (hasLast) {
            double dx = p.getX() - lastX, dz = p.getZ() - lastZ;
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d < 20) { speed = d * 20; distance += d; } // Teleports ignorieren
            if (wasOnGround && !p.isOnGround() && p.getY() > lastY) jumps++;
            if (Modules.on("parkour") && lastY - p.getY() > 1.2) falls++;
        }
        lastX = p.getX(); lastY = p.getY(); lastZ = p.getZ();
        wasOnGround = p.isOnGround();
        hasLast = true;
    }

    public static void resetParkour() {
        parkourStart = System.currentTimeMillis();
        falls = 0;
        jumps = 0;
    }
}
