package larp.mixin;
import larp.Larp;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zoom(Camera camera, float delta, boolean changing, CallbackInfoReturnable<Double> cir) {
        if (Larp.on("Zoom") && Larp.zoomKey.isPressed()) cir.setReturnValue(cir.getReturnValue() / 4);
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void noHurtCam(net.minecraft.client.util.math.MatrixStack matrices, float delta,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (Larp.on("NoHurtCam")) ci.cancel();
    }
}
