package larp.mixin;
import larp.Larp;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class ClickMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void count(long window, int button, int action, int mods, CallbackInfo ci) {
        if (button == 0 && action == 1 && MinecraftClient.getInstance().currentScreen == null) {
            Larp.clicks.add(System.currentTimeMillis());
            Larp.cps();
        }
    }
}
