package vis.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vis.Config;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    // animation length of the local player only
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void vis$swingSpeed(CallbackInfoReturnable<Integer> cir) {
        float speed = Config.get.swingSpeed;
        MinecraftClient client = MinecraftClient.getInstance();
        if (speed != 1f && client != null && (Object) this == client.player) {
            cir.setReturnValue(Math.max(2, Math.round(cir.getReturnValueI() / speed)));
        }
    }
}
