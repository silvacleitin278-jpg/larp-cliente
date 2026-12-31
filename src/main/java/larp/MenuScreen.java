package larp;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

public class MenuScreen extends LarpScreen {
    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int x = width / 2 - 70, y = height / 2 - 30;
        wolf(ctx, width / 2 - 32, y - 82, 64);
        ctx.drawCenteredTextWithShadow(textRenderer, "LARP CLIENT", width / 2, y - 14, Larp.config.color);
        btn(ctx, "SINGLEPLAYER", x, y, 140, 18, false, () -> client.setScreen(new SelectWorldScreen(this)));
        btn(ctx, "MULTIPLAYER", x, y + 22, 140, 18, false, () -> client.setScreen(new MultiplayerScreen(this)));
        btn(ctx, "MODS", x, y + 44, 140, 18, false, () -> client.setScreen(new FeaturesScreen(this)));
        btn(ctx, "OPCOES", x, y + 66, 140, 18, false, () -> client.setScreen(new OptionsScreen(this, client.options)));
        btn(ctx, "SAIR", x, y + 88, 140, 18, false, () -> client.scheduleStop());
    }
    @Override public boolean shouldCloseOnEsc() { return false; }
}
