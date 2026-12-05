package vis.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import vis.Config;
import vis.Hud;

/** Drag HUD elements with the left button, right click resets one. */
public class LayoutScreen extends Screen {
    private final Screen parent;
    private String dragged;
    private int offsetX, offsetY, mouseX, mouseY;

    public LayoutScreen(Screen parent) {
        super(Text.literal("Layout"));
        this.parent = parent;
    }

    @Override
    public void renderBackground(DrawContext context, int mx, int my, float delta) {
    }

    @Override
    public void render(DrawContext context, int mx, int my, float delta) {
        mouseX = mx;
        mouseY = my;
        if (dragged != null) Config.get.positions.put(dragged, new int[]{mx - offsetX, my - offsetY});
        for (Hud.Box box : Hud.BOXES) {
            context.drawStrokedRectangle(box.x() - 1, box.y() - 1, box.w() + 2, box.h() + 2, 0xFFB0B0B0);
        }
        context.drawCenteredTextWithShadow(textRenderer,
                "Перетаскивайте мышью. Правая кнопка: сброс. Esc: назад", width / 2, 8, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Hud.Box box : Hud.BOXES) {
            if (mouseX < box.x() || mouseY < box.y() || mouseX > box.x() + box.w() || mouseY > box.y() + box.h()) continue;
            if (click.button() == 1) {
                Config.get.positions.remove(box.id());
            } else {
                dragged = box.id();
                offsetX = mouseX - box.x();
                offsetY = mouseY - box.y();
            }
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
