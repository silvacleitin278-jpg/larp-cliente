package larp;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.*;
import net.minecraft.text.Text;

public class FeaturesScreen extends LarpScreen {
    private record Mod(String name, String group, Item icon) { }
    private static final Mod[] MODS = {
        new Mod("Toggle Sprint", "Movimento", Items.DIAMOND_BOOTS), new Mod("Toggle Sneak", "Movimento", Items.LEATHER_BOOTS),
        new Mod("Zoom", "Visual", Items.SPYGLASS), new Mod("NoHurtCam", "Visual", Items.SHIELD),
        new Mod("FPS", "HUD", Items.REDSTONE), new Mod("CPS", "HUD", Items.IRON_SWORD),
        new Mod("Keystrokes", "HUD", Items.STONE_BUTTON), new Mod("Coordenadas", "HUD", Items.MAP),
        new Mod("Armor HUD", "HUD", Items.DIAMOND_CHESTPLATE), new Mod("Potion HUD", "HUD", Items.POTION),
        new Mod("Relogio", "HUD", Items.CLOCK), new Mod("Direcao", "HUD", Items.COMPASS),
        new Mod("Vida", "HUD", Items.GOLDEN_APPLE), new Mod("Sessao", "HUD", Items.SAND),
        new Mod("Watermark", "HUD", Items.BONE)};
    private static final String[] TABS = {"Todos", "Favoritos", "Movimento", "Visual", "HUD"};
    private final Screen parent;
    private TextFieldWidget search;
    private String tab = "Todos";
    private int scroll, max;

    public FeaturesScreen(Screen parent) { this.parent = parent; }

    @Override protected void init() {
        String old = search == null ? "" : search.getText();
        search = new TextFieldWidget(textRenderer, width - 116, 8, 108, 16, Text.literal("Buscar"));
        search.setPlaceholder(Text.literal("Buscar..."));
        search.setText(old);
        search.setChangedListener(s -> scroll = 0);
        addDrawableChild(search);
    }
    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        wolf(ctx, 8, 4, 24);
        ctx.drawTextWithShadow(textRenderer, "LARP FEATURES", 38, 12, Larp.config.color);
        int tw = (width - 16) / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            String t = TABS[i];
            btn(ctx, t, 8 + i * tw, 32, tw - 4, 15, t.equals(tab), () -> { tab = t; scroll = 0; });
        }
        int w = Math.min(140, (width - 24) / 3), left = (width - w * 3 - 8) / 2, n = 0;
        ctx.enableScissor(0, 54, width, height - 4);
        for (Mod m : MODS) {
            boolean fav = Larp.config.fav.contains(m.name);
            if (!(tab.equals("Todos") || tab.equals(m.group) || tab.equals("Favoritos") && fav)) continue;
            if (!m.name.toLowerCase().contains(search.getText().toLowerCase())) continue;
            int x = left + (n % 3) * (w + 4), y = 56 + (n / 3) * 62 - scroll;
            n++;
            if (y < 0 || y > height) continue;
            boolean on = Larp.on(m.name);
            ctx.fill(x, y, x + w, y + 58, 0xEE03060C);
            ctx.drawBorder(x, y, w, 58, on ? Larp.config.color : 0xFF2A3750);
            ctx.drawTextWithShadow(textRenderer, m.name, x + 4, y + 4, on ? Larp.config.color : 0xFFFFFFFF);
            ctx.drawItem(new ItemStack(m.icon), x + w / 2 - 8, y + 20);
            // só aceita clique na parte visível
            if (y + 40 >= 54) btn(ctx, on ? "ATIVADO" : "DESATIVADO", x + 4, y + 40, w - 8, 14, on,
                    () -> { if (!Larp.config.on.remove(m.name)) Larp.config.on.add(m.name); });
            if (y + 16 >= 54) btn(ctx, fav ? "★" : "☆", x + w - 16, y + 15, 12, 12, fav,
                    () -> { if (!Larp.config.fav.remove(m.name)) Larp.config.fav.add(m.name); });
        }
        ctx.disableScissor();
        max = Math.max(0, (n + 2) / 3 * 62 - (height - 60));
    }
    @Override public boolean mouseScrolled(double mx, double my, double h, double v) {
        scroll = Math.max(0, Math.min(max, scroll - (int) (v * 20)));
        return true;
    }
    @Override public void close() { client.setScreen(parent); }
}
