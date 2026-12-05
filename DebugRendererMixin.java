package vis.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vis.Config;

@Mixin(DebugRenderer.class)
public class DebugRendererMixin {
    // Lines are depth tested, nothing is visible through walls. Invisible entities are skipped.
    @Inject(method = "render", at = @At("TAIL"))
    private void vis$boxes(Frustum frustum, double cameraX, double cameraY, double cameraZ, float tickDelta, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        Config c = Config.get;
        if (client.world == null || client.player == null || (!c.hitboxes && !c.targetCircle)) return;
        float partial = client.getRenderTickCounter().getTickProgress(false);

        for (Entity entity : client.world.getEntities()) {
            if (entity == client.player || entity.isInvisibleTo(client.player)) continue;
            boolean wanted = entity instanceof PlayerEntity ? c.hitboxPlayers
                    : entity instanceof LivingEntity ? c.hitboxMobs
                    : entity instanceof ItemEntity && c.hitboxItems;
            boolean target = c.targetCircle && entity == client.targetedEntity && entity instanceof LivingEntity;
            if (!(c.hitboxes && wanted) && !target) continue;

            Vec3d pos = entity.getLerpedPos(partial);
            if (c.hitboxes && wanted) {
                Box box = entity.getBoundingBox().offset(pos.x - entity.getX(), pos.y - entity.getY(), pos.z - entity.getZ());
                GizmoDrawing.box(box, DrawStyle.stroked(Config.color(c.hitboxColor), c.hitboxWidth));
            }
            if (target) {
                float radius = (float) entity.getBoundingBox().getLengthX();
                GizmoDrawing.circle(pos.add(0, 0.05, 0), radius, DrawStyle.stroked(Config.color(c.targetColor), 3f));
            }
        }
    }
}
