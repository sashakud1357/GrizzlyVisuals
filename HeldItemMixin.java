package vis.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vis.Config;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemMixin {
    @Shadow
    private void applySwingOffset(MatrixStack matrices, Arm arm, float swingProgress) {}

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void vis$moveHand(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                              float swing, ItemStack item, float equip, MatrixStack matrices,
                              OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        Config c = Config.get;
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        int side = arm == Arm.RIGHT ? 1 : -1;
        matrices.push();
        matrices.translate(c.handX * side, c.handY, c.handZ);
        // scale around the place where the item is held, not around the camera
        matrices.translate(side * 0.56f, -0.52f, -0.72f);
        matrices.scale(c.handScale, c.handScale, c.handScale);
        matrices.translate(side * -0.56f, 0.52f, 0.72f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void vis$restoreHand(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                 float swing, ItemStack item, float equip, MatrixStack matrices,
                                 OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }

    @ModifyVariable(method = "applyEquipOffset", at = @At("HEAD"), argsOnly = true)
    private float vis$equip(float progress) {
        return Config.get.noEquipAnimation ? 0f : progress;
    }

    @Inject(method = "swingArm", at = @At("HEAD"), cancellable = true)
    private void vis$swing(float progress, MatrixStack matrices, int side, Arm arm, CallbackInfo ci) {
        int style = Config.get.swingStyle;
        if (style == 0) return;
        float wave = MathHelper.sin(progress * (float) Math.PI);
        float root = MathHelper.sin(MathHelper.sqrt(progress) * (float) Math.PI);
        switch (style) {
            case 1 -> { // smooth
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-35f * wave));
                matrices.translate(0f, 0.05f * wave, -0.1f * wave);
            }
            case 2 -> { // slide
                applySwingOffset(matrices, arm, progress);
            }
            case 3 -> // stab
                    matrices.translate(-0.15f * side * wave, 0.05f * wave, -0.55f * wave);
            case 4 -> { // spin
                matrices.translate(0f, 0.1f * wave, 0f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-360f * progress));
            }
            default -> { // chop
                matrices.translate(0f, 0.15f * wave, -0.1f * wave);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(20f * side * root));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80f * root));
            }
        }
        ci.cancel();
    }
}
