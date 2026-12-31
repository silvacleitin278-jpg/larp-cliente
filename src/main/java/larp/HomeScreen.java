package larp;
import net.minecraft.client.gui.DrawContext;

public class HomeScreen extends LarpScreen {
    private static final int[] THEMES = {0xFF1E90FF, 0xFF00D4FF, 0xFF4D6BFF, 0xFF7FB8FF};

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int x = width / 2 - 70, y = height / 2 - 20;
        wolf(ctx, width / 2 - 28, y - 80, 56);
        ctx.drawCenteredTextWithShadow(textRenderer, "LARP CLIENT", width / 2, y - 18, Larp.config.color);
        btn(ctx, "FEATURES", x, y, 140, 18, false, () -> client.setScreen(new FeaturesScreen(this)));
        btn(ctx, "EDITOR DE HUD", x, y + 22, 140, 18, false, () -> client.setScreen(new EditorScreen(this)));
        btn(ctx, "TEMA", x, y + 44, 140, 18, false, () -> {
            int next = 0;
            for (int i = 0; i < THEMES.length; i++) if (THEMES[i] == Larp.config.color) next = (i + 1) % THEMES.length;
            Larp.config.color = THEMES[next];
        });
        ctx.drawCenteredTextWithShadow(textRenderer, "RSHIFT ABRE O MENU | ESC FECHA", width / 2, y + 70, 0xFF8899AA);
    }
}
