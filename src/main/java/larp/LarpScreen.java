package larp;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

abstract class LarpScreen extends Screen {
    private record Hit(int x, int y, int w, int h, Runnable action) { }
    protected final List<Hit> hits = new ArrayList<>();

    LarpScreen() { super(Text.literal("Larp Client")); }

    void btn(DrawContext ctx, String label, int x, int y, int w, int h, boolean active, Runnable action) {
        ctx.fill(x, y, x + w, y + h, 0xEE0A1220);
        ctx.drawBorder(x, y, w, h, active ? Larp.config.color : 0xFF2A3750);
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + (h - 8) / 2,
                active ? Larp.config.color : 0xFFCCD6E5);
        hits.add(new Hit(x, y, w, h, action));
    }

    void wolf(DrawContext ctx, int x, int y, int size) {
        ctx.drawTexture(RenderLayer::getGuiTextured, Identifier.of("larp", "textures/wolf.png"),
                x, y, 0f, 0f, size, size, size, size);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        hits.clear();
        super.render(ctx, mx, my, delta);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, client.world == null ? 0xFF05080F : 0x99000000);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (button == 0 && mx >= h.x() && mx < h.x() + h.w() && my >= h.y() && my < h.y() + h.h()) {
                h.action().run();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void removed() { Larp.config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
