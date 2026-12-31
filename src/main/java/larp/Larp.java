package larp;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Larp implements ClientModInitializer {
    public static Config config;
    public static final Deque<Long> clicks = new ArrayDeque<>();
    public static KeyBinding menuKey, zoomKey;
    private boolean sprinting, sneaking;

    public static boolean on(String mod) { return config.on.contains(mod); }
    public static int cps() {
        long limit = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peekFirst() < limit) clicks.pollFirst();
        return clicks.size();
    }
    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, code, "Larp Client"));
    }

    @Override public void onInitializeClient() {
        config = Config.load();
        menuKey = key("Menu Larp", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoomKey = key("Zoom", GLFW.GLFW_KEY_V);
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!mc.options.hudHidden && !(mc.currentScreen instanceof EditorScreen)) Hud.draw(ctx);
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient mc) {
        if (mc.currentScreen instanceof TitleScreen) mc.setScreen(new MenuScreen());
        while (menuKey.wasPressed()) mc.setScreen(new HomeScreen());
        if (mc.player == null || mc.currentScreen != null) return;
        sprinting = hold(mc.options.sprintKey, on("Toggle Sprint"), sprinting);
        sneaking = hold(mc.options.sneakKey, on("Toggle Sneak"), sneaking);
    }

    // Funciona com "Segurar" e com "Alternar" nas opções do Minecraft:
    // no modo Alternar, cada setPressed(true) inverte o estado.
    private static boolean hold(KeyBinding key, boolean enabled, boolean held) {
        if (enabled) {
            if (!key.isPressed()) key.setPressed(true);
        } else if (held) {
            key.setPressed(false);
            if (key.isPressed()) key.setPressed(true);
        }
        return enabled;
    }
}
