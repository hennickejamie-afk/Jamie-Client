package de.jamie.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class JamieClient implements ClientModInitializer {
    private final Set<Integer> held = new HashSet<>();

    @Override
    public void onInitializeClient() {
        Config.load();
        Building.load();
        HudElementRegistry.addLast(Identifier.of("jamieclient", "hud"), (ctx, ticks) -> Hud.render(ctx));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (ctx, ticks) -> {
            if (Modules.on("crosshair") && MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) Hud.crosshair(ctx);
            else vanilla.render(ctx, ticks);
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity.isAttackable()) Tracker.onHit();
            return ActionResult.PASS; // Angriff bleibt unverändert
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    /** true nur im ersten Tick eines Tastendrucks. */
    private boolean pressed(MinecraftClient mc, int key) {
        if (key < 32) return false;
        boolean down = GLFW.glfwGetKey(mc.getWindow().getHandle(), key) == GLFW.GLFW_PRESS;
        if (!down) { held.remove(key); return false; }
        return held.add(key);
    }

    private void tick(MinecraftClient mc) {
        Tracker.tick(mc);
        Building.tick(mc);
        // Jede Taste nur einmal pro Tick abfragen, auch wenn sie mehrfach belegt ist
        Set<Integer> keys = new HashSet<>(List.of(Config.menuKey, Config.corner1Key, Config.corner2Key, Config.anchorKey, Config.parkourKey));
        for (Module m : Modules.ALL) keys.add(m.key);
        Set<Integer> now = new HashSet<>();
        for (int k : keys) if (pressed(mc, k)) now.add(k);
        if (mc.currentScreen != null || mc.player == null) return;

        for (Module m : Modules.ALL) if (now.contains(m.key)) { m.enabled = !m.enabled; Config.save(); }
        if (now.contains(Config.corner1Key)) Building.setCorner(mc, 1);
        if (now.contains(Config.corner2Key)) Building.setCorner(mc, 2);
        if (now.contains(Config.anchorKey)) Building.setAnchor(mc);
        if (now.contains(Config.parkourKey) && Modules.on("parkour")) Tracker.resetParkour();
        if (now.contains(Config.menuKey)) mc.setScreen(new MenuScreen());
    }
}
