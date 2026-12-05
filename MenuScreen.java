package vis.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import vis.Config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"Руки", "Бой", "Вид", "Экран"};
    private static final int W = 320, H = 232, SIDE = 70, ROW = 15;
    private static int tab = 0;

    private final List<Option> options = new ArrayList<>();
    private int scroll, mouseX, mouseY;
    private Option dragged;

    /** One line of the menu: a switch, a list of values or a slider. */
    private static class Option {
        String name;
        Supplier<String> value;
        Consumer<Integer> click;          // +1 left button, -1 right button
        Supplier<Float> position;         // sliders only, 0..1
        Consumer<Float> drag;
    }

    public MenuScreen() {
        super(Text.literal("Visuals"));
    }

    @Override
    protected void init() {
        build();
    }

    private void toggle(String name, Supplier<Boolean> get, Consumer<Boolean> set) {
        Option o = new Option();
        o.name = name;
        o.value = () -> get.get() ? "вкл" : "выкл";
        o.click = dir -> set.accept(!get.get());
        options.add(o);
    }

    private void choice(String name, String[] values, Supplier<Integer> get, Consumer<Integer> set) {
        Option o = new Option();
        o.name = name;
        o.value = () -> values[Math.floorMod(get.get(), values.length)];
        o.click = dir -> set.accept(Math.floorMod(get.get() + dir, values.length));
        options.add(o);
    }

    private void color(String name, Supplier<Integer> get, Consumer<Integer> set) {
        choice(name, Config.COLOR_NAMES, get, set);
    }

    private void slider(String name, float min, float max, float step, Supplier<Float> get, Consumer<Float> set) {
        Option o = new Option();
        o.name = name;
        o.value = () -> step >= 1 ? String.valueOf(Math.round(get.get())) : String.format("%.2f", get.get());
        o.position = () -> (get.get() - min) / (max - min);
        o.drag = t -> set.accept(min + Math.round(t * (max - min) / step) * step);
        options.add(o);
    }

    private void build() {
        Config c = Config.get;
        options.clear();
        scroll = 0;
        switch (tab) {
            case 0 -> {
                choice("Анимация удара", new String[]{"Обычная", "Плавная", "Скольжение", "Выпад", "Вращение", "Рубящая"},
                        () -> c.swingStyle, v -> c.swingStyle = v);
                slider("Скорость удара", 0.4f, 2f, 0.05f, () -> c.swingSpeed, v -> c.swingSpeed = v);
                toggle("Без опускания при смене", () -> c.noEquipAnimation, v -> c.noEquipAnimation = v);
                slider("Рука: в стороны", -1f, 1f, 0.05f, () -> c.handX, v -> c.handX = v);
                slider("Рука: высота", -1f, 1f, 0.05f, () -> c.handY, v -> c.handY = v);
                slider("Рука: дальность", -1f, 1f, 0.05f, () -> c.handZ, v -> c.handZ = v);
                slider("Размер предмета", 0.3f, 1.5f, 0.05f, () -> c.handScale, v -> c.handScale = v);
            }
            case 1 -> {
                toggle("Хитбоксы", () -> c.hitboxes, v -> c.hitboxes = v);
                toggle("  игроки", () -> c.hitboxPlayers, v -> c.hitboxPlayers = v);
                toggle("  мобы", () -> c.hitboxMobs, v -> c.hitboxMobs = v);
                toggle("  предметы", () -> c.hitboxItems, v -> c.hitboxItems = v);
                color("Цвет хитбоксов", () -> c.hitboxColor, v -> c.hitboxColor = v);
                slider("Толщина линий", 1f, 6f, 0.5f, () -> c.hitboxWidth, v -> c.hitboxWidth = v);
                toggle("Круг под целью", () -> c.targetCircle, v -> c.targetCircle = v);
                color("Цвет круга", () -> c.targetColor, v -> c.targetColor = v);
                toggle("Частицы при ударе", () -> c.hitParticles, v -> c.hitParticles = v);
                toggle("Звук попадания", () -> c.hitSound, v -> c.hitSound = v);
                toggle("Информация о цели", () -> c.targetInfo, v -> c.targetInfo = v);
            }
            case 2 -> {
                toggle("Приближение (C)", () -> c.zoom, v -> c.zoom = v);
                slider("Кратность", 2f, 10f, 0.5f, () -> c.zoomFactor, v -> c.zoomFactor = v);
                toggle("Без тряски от урона", () -> c.noHurtShake, v -> c.noHurtShake = v);
                toggle("Низкий огонь", () -> c.lowFire, v -> c.lowFire = v);
                toggle("Убрать огонь", () -> c.noFire, v -> c.noFire = v);
                toggle("Свой прицел", () -> c.crosshair, v -> c.crosshair = v);
                toggle("  точка в центре", () -> c.crosshairDot, v -> c.crosshairDot = v);
                slider("  длина", 1, 12, 1, () -> (float) c.crosshairSize, v -> c.crosshairSize = Math.round(v));
                slider("  отступ", 0, 8, 1, () -> (float) c.crosshairGap, v -> c.crosshairGap = Math.round(v));
                color("  цвет", () -> c.crosshairColor, v -> c.crosshairColor = v);
                toggle("Свой контур блока", () -> c.blockOutline, v -> c.blockOutline = v);
                color("  цвет", () -> c.blockColor, v -> c.blockColor = v);
                slider("  толщина", 1f, 6f, 0.5f, () -> c.blockWidth, v -> c.blockWidth = v);
                toggle("Автоспринт", () -> c.toggleSprint, v -> c.toggleSprint = v);
            }
            default -> {
                toggle("FPS", () -> c.fps, v -> c.fps = v);
                toggle("Пинг", () -> c.ping, v -> c.ping = v);
                toggle("Координаты", () -> c.coords, v -> c.coords = v);
                toggle("CPS", () -> c.cps, v -> c.cps = v);
                toggle("Клавиши", () -> c.keys, v -> c.keys = v);
                toggle("Броня и предмет", () -> c.armor, v -> c.armor = v);
                toggle("Эффекты", () -> c.effects, v -> c.effects = v);
                toggle("Часы", () -> c.clock, v -> c.clock = v);
                toggle("Скорость", () -> c.speed, v -> c.speed = v);
                toggle("Фон под текстом", () -> c.hudBackground, v -> c.hudBackground = v);
                color("Цвет текста", () -> c.hudColor, v -> c.hudColor = v);
                Option move = new Option();
                move.name = "Расположение элементов";
                move.value = () -> "изменить";
                move.click = dir -> client.setScreen(new LayoutScreen(this));
                options.add(move);
            }
        }
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int visible() { return (H - 12) / ROW; }

    @Override
    public void renderBackground(DrawContext context, int mx, int my, float delta) {
        context.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext context, int mx, int my, float delta) {
        mouseX = mx;
        mouseY = my;
        if (dragged != null) slide(dragged);
        int x = left(), y = top();
        context.fill(x, y, x + W, y + H, 0xF0161616);
        context.fill(x, y, x + SIDE, y + H, 0xF01E1E1E);
        context.drawStrokedRectangle(x - 1, y - 1, W + 2, H + 2, 0xFF2C2C2C);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 8 + i * 18;
            if (i == tab) context.fill(x, ty - 4, x + 2, ty + 12, 0xFFD0D0D0);
            context.drawTextWithShadow(textRenderer, TABS[i], x + 10, ty, i == tab ? 0xFFFFFFFF : 0xFF808080);
        }

        for (int row = 0; row < visible() && row + scroll < options.size(); row++) {
            Option o = options.get(row + scroll);
            int ry = y + 6 + row * ROW;
            if (hovered(ry)) context.fill(x + SIDE + 4, ry, x + W - 4, ry + ROW, 0xFF232323);
            context.drawTextWithShadow(textRenderer, o.name, x + SIDE + 10, ry + 4, 0xFFD8D8D8);
            String value = o.value.get();
            context.drawTextWithShadow(textRenderer, value, x + W - 10 - textRenderer.getWidth(value), ry + 4, 0xFF9A9A9A);
            if (o.position != null) {
                int bx = x + W - 114;
                context.fill(bx, ry + 7, bx + 64, ry + 8, 0xFF404040);
                int knob = bx + Math.round(Math.max(0, Math.min(1, o.position.get())) * 62);
                context.fill(knob, ry + 4, knob + 2, ry + 11, 0xFFE0E0E0);
            }
        }
        if (options.size() > visible()) {
            int bar = (H - 12) * visible() / options.size();
            int off = (H - 12) * scroll / options.size();
            context.fill(x + W - 3, y + 6 + off, x + W - 1, y + 6 + off + bar, 0xFF505050);
        }
    }

    private boolean hovered(int rowY) {
        return mouseX >= left() + SIDE && mouseX < left() + W && mouseY >= rowY && mouseY < rowY + ROW;
    }

    private void slide(Option o) {
        float t = (mouseX - (left() + W - 114)) / 62f;
        o.drag.accept(Math.max(0, Math.min(1, t)));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int x = left(), y = top();
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 8 + i * 18;
            if (mouseX >= x && mouseX < x + SIDE && mouseY >= ty - 4 && mouseY < ty + 12) {
                tab = i;
                build();
                return true;
            }
        }
        for (int row = 0; row < visible() && row + scroll < options.size(); row++) {
            if (!hovered(y + 6 + row * ROW)) continue;
            Option o = options.get(row + scroll);
            if (o.drag != null) {
                dragged = o;
                slide(o);
            } else {
                o.click.accept(click.button() == 1 ? -1 : 1);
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
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(scroll - (int) Math.signum(vertical), options.size() - visible()));
        return true;
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
