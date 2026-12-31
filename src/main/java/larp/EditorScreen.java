package larp;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

public class EditorScreen extends LarpScreen {
    private final Screen parent;
    private int dragging = -1, offX, offY;
    public EditorScreen(Screen parent) { this.parent = parent; }

    private float size(int i) { return Larp.config.scale.getOrDefault(Hud.ITEMS[i], 1f); }
    private int tall(int i) { return Hud.ITEMS[i].equals("Keystrokes") ? 28 : 18; }
    private int at(double mx, double my) {
        for (int i = Hud.ITEMS.length - 1; i >= 0; i--) {
            int[] p = Hud.pos(i);
            if (Larp.on(Hud.ITEMS[i]) && mx >= p[0] && mx < p[0] + 70 * size(i)
                    && my >= p[1] && my < p[1] + tall(i) * size(i)) return i;
        }
        return -1;
    }
    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        Hud.draw(ctx);
        for (int i = 0; i < Hud.ITEMS.length; i++) {
            if (!Larp.on(Hud.ITEMS[i])) continue;
            int[] p = Hud.pos(i);
            ctx.drawBorder(p[0], p[1], (int) (70 * size(i)), (int) (tall(i) * size(i)), Larp.config.color);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Arraste: mover | Scroll: tamanho | Direito: desligar",
                width / 2, height / 2, 0xFFFFFFFF);
        btn(ctx, "Restaurar HUDs", width / 2 - 60, height / 2 + 14, 120, 18, false,
                () -> { Larp.config.pos.clear(); Larp.config.scale.clear(); });
    }
    @Override public boolean mouseClicked(double mx, double my, int button) {
        int i = at(mx, my);
        if (i < 0) return super.mouseClicked(mx, my, button);
        if (button == 1) Larp.config.on.remove(Hud.ITEMS[i]);
        else {
            dragging = i;
            offX = (int) mx - Hud.pos(i)[0];
            offY = (int) my - Hud.pos(i)[1];
        }
        return true;
    }
    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging < 0) return false;
        int[] p = Hud.pos(dragging);
        p[0] = Math.max(0, Math.min(width - 20, (int) mx - offX));
        p[1] = Math.max(0, Math.min(height - 14, (int) my - offY));
        return true;
    }
    @Override public boolean mouseReleased(double mx, double my, int button) { dragging = -1; return true; }
    @Override public boolean mouseScrolled(double mx, double my, double h, double v) {
        int i = at(mx, my);
        if (i >= 0) Larp.config.scale.put(Hud.ITEMS[i], Math.max(0.5f, Math.min(2.5f, size(i) + (float) v * 0.1f)));
        return true;
    }
    @Override public void close() { client.setScreen(parent); }
}
