package vis;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Hud {
    /** Element bounds from the last frame, used by the position editor. */
    public record Box(String id, int x, int y, int w, int h) {}

    public static final List<Box> BOXES = new ArrayList<>();
    private static final int BACK = 0x90101010;

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        BOXES.clear();
        if (player == null || client.options.hudHidden) return;
        Config c = Config.get;

        if (c.fps) text(context, "fps", 4, 4, client.getCurrentFps() + " FPS");
        if (c.ping && client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(player.getUuid());
            if (entry != null) text(context, "ping", 4, 18, entry.getLatency() + " ms");
        }
        if (c.coords) {
            text(context, "coords", 4, 32, String.format(Locale.ROOT, "%.0f %.0f %.0f  %s",
                    player.getX(), player.getY(), player.getZ(), player.getHorizontalFacing().asString()));
        }
        if (c.cps) text(context, "cps", 4, 46, Clicks.count(0) + " | " + Clicks.count(1) + " CPS");
        if (c.clock) text(context, "clock", 4, 60, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        if (c.speed) {
            double dx = player.getX() - player.lastX, dz = player.getZ() - player.lastZ;
            text(context, "speed", 4, 74, String.format(Locale.ROOT, "%.1f б/с", Math.sqrt(dx * dx + dz * dz) * 20));
        }
        if (c.keys) keys(context, client);
        if (c.armor) armor(context, client, player);
        if (c.effects) effects(context, player);
        if (c.targetInfo && client.targetedEntity instanceof LivingEntity target && !target.isInvisibleTo(player)) {
            text(context, "target", context.getScaledWindowWidth() / 2 + 12, context.getScaledWindowHeight() / 2 + 8,
                    String.format(Locale.ROOT, "%s  %.1f/%.0f", target.getName().getString(),
                            target.getHealth(), target.getMaxHealth()));
        }
    }

    private static int[] place(String id, int x, int y, int w, int h, DrawContext context) {
        int[] saved = Config.get.positions.get(id);
        if (saved != null) {
            x = saved[0];
            y = saved[1];
        }
        x = Math.max(0, Math.min(x, context.getScaledWindowWidth() - w));
        y = Math.max(0, Math.min(y, context.getScaledWindowHeight() - h));
        BOXES.add(new Box(id, x, y, w, h));
        return new int[]{x, y};
    }

    private static void text(DrawContext context, String id, int x, int y, String value) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int w = font.getWidth(value) + 8;
        int[] p = place(id, x, y, w, 13, context);
        if (Config.get.hudBackground) context.fill(p[0], p[1], p[0] + w, p[1] + 13, BACK);
        context.drawTextWithShadow(font, value, p[0] + 4, p[1] + 3, Config.color(Config.get.hudColor));
    }

    private static void keys(DrawContext context, MinecraftClient client) {
        int[] p = place("keys", 4, 92, 62, 62, context);
        var o = client.options;
        key(context, p[0] + 21, p[1], 20, "W", o.forwardKey);
        key(context, p[0], p[1] + 21, 20, "A", o.leftKey);
        key(context, p[0] + 21, p[1] + 21, 20, "S", o.backKey);
        key(context, p[0] + 42, p[1] + 21, 20, "D", o.rightKey);
        key(context, p[0], p[1] + 42, 30, "ЛКМ", o.attackKey);
        key(context, p[0] + 32, p[1] + 42, 30, "ПКМ", o.useKey);
    }

    private static void key(DrawContext context, int x, int y, int w, String label, KeyBinding binding) {
        boolean down = binding.isPressed();
        context.fill(x, y, x + w, y + 20, down ? 0xC0E8E8E8 : BACK);
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, label,
                x + w / 2, y + 6, down ? 0xFF101010 : Config.color(Config.get.hudColor));
    }

    private static void armor(DrawContext context, MinecraftClient client, ClientPlayerEntity player) {
        int[] p = place("armor", context.getScaledWindowWidth() - 24, context.getScaledWindowHeight() / 2 - 44, 20, 90, context);
        ItemStack[] stacks = {
                player.getEquippedStack(EquipmentSlot.HEAD), player.getEquippedStack(EquipmentSlot.CHEST),
                player.getEquippedStack(EquipmentSlot.LEGS), player.getEquippedStack(EquipmentSlot.FEET),
                player.getMainHandStack()};
        for (int i = 0; i < stacks.length; i++) {
            if (stacks[i].isEmpty()) continue;
            context.drawItem(stacks[i], p[0] + 2, p[1] + i * 18);
            context.drawStackOverlay(client.textRenderer, stacks[i], p[0] + 2, p[1] + i * 18);
        }
    }

    private static void effects(DrawContext context, ClientPlayerEntity player) {
        int row = 0;
        for (StatusEffectInstance effect : player.getStatusEffects()) {
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfinite() ? "∞" : String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            text(context, "effect" + row, context.getScaledWindowWidth() - 130, 40 + row * 14,
                    effect.getEffectType().value().getName().getString() + " " + (effect.getAmplifier() + 1) + "  " + time);
            row++;
        }
    }
}
