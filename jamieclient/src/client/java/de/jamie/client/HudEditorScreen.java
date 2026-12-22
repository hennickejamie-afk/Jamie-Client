package de.jamie.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private Module dragged;
    private double dx, dy;

    public HudEditorScreen() { super(Text.literal("HUD verschieben")); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        Hud.drawAll(ctx, client);
        ctx.drawCenteredTextWithShadow(textRenderer, "Elemente ziehen – ESC speichert", width / 2, height / 2 - 30, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Module m : Modules.ALL) {
            if (m.enabled && m.movable() && click.x() >= m.x && click.x() < m.x + m.width * m.scale
                    && click.y() >= m.y && click.y() < m.y + m.height * m.scale) {
                dragged = m;
                dx = click.x() - m.x;
                dy = click.y() - m.y;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragged == null) return false;
        dragged.x = (int) Math.max(0, Math.min(width - 10, click.x() - dx));
        dragged.y = (int) Math.max(0, Math.min(height - 10, click.y() - dy));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        return true;
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
