package vis.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vis.Config;

@Mixin(InGameHud.class)
public class HudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void vis$crosshair(DrawContext context, RenderTickCounter counter, CallbackInfo ci) {
        Config c = Config.get;
        if (!c.crosshair || !MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) return;
        int x = context.getScaledWindowWidth() / 2;
        int y = context.getScaledWindowHeight() / 2;
        int color = Config.color(c.crosshairColor);
        int near = c.crosshairGap, far = c.crosshairGap + c.crosshairSize;
        context.fill(x - far, y, x - near, y + 1, color);
        context.fill(x + near + 1, y, x + far + 1, y + 1, color);
        context.fill(x, y - far, x + 1, y - near, color);
        context.fill(x, y + near + 1, x + 1, y + far + 1, color);
        if (c.crosshairDot) context.fill(x, y, x + 1, y + 1, color);
        ci.cancel();
    }
}
