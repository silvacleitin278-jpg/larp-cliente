package larp;
import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class Hud {
    public static final String[] ITEMS = {"FPS", "CPS", "Coordenadas", "Keystrokes", "Armor HUD", "Potion HUD",
            "Relogio", "Direcao", "Vida", "Sessao", "Watermark"};
    private static final long START = System.currentTimeMillis();

    public static int[] pos(int i) {
        return Larp.config.pos.computeIfAbsent(ITEMS[i], k -> new int[]{6, 6 + i * 22});
    }

    public static void draw(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        for (int i = 0; i < ITEMS.length; i++) {
            if (!Larp.on(ITEMS[i])) continue;
            float size = Larp.config.scale.getOrDefault(ITEMS[i], 1f);
            ctx.getMatrices().push();
            ctx.getMatrices().translate(pos(i)[0], pos(i)[1], 0);
            ctx.getMatrices().scale(size, size, 1);
            int x = 0, y = 0;
            switch (ITEMS[i]) {
                case "FPS" -> text(ctx, mc.getCurrentFps() + " FPS", x, y);
                case "CPS" -> text(ctx, Larp.cps() + " CPS", x, y);
                case "Coordenadas" -> text(ctx, String.format("XYZ %.0f %.0f %.0f",
                        mc.player.getX(), mc.player.getY(), mc.player.getZ()), x, y);
                case "Keystrokes" -> {
                    var o = mc.options;
                    text(ctx, mark("W", o.forwardKey.isPressed()), x + 18, y);
                    text(ctx, mark("A", o.leftKey.isPressed()), x, y + 14);
                    text(ctx, mark("S", o.backKey.isPressed()), x + 18, y + 14);
                    text(ctx, mark("D", o.rightKey.isPressed()), x + 36, y + 14);
                }
                case "Armor HUD" -> {
                    for (int s = 3; s >= 0; s--) {
                        var stack = mc.player.getInventory().getArmorStack(s);
                        int ix = x + (3 - s) * 18;
                        ctx.drawItem(stack, ix, y);
                        ctx.drawItemInSlot(mc.textRenderer, stack, ix, y);
                    }
                }
                case "Potion HUD" -> {
                    int line = 0;
                    for (var e : mc.player.getStatusEffects()) {
                        String name = Text.translatable(e.getTranslationKey()).getString();
                        String time = e.isInfinite() ? "∞" : e.getDuration() / 20 + "s";
                        text(ctx, name + " " + (e.getAmplifier() + 1) + " - " + time, x, y + 14 * line++);
                    }
                }
                case "Relogio" -> text(ctx, java.time.LocalTime.now().toString().substring(0, 5), x, y);
                case "Direcao" -> text(ctx, mc.player.getHorizontalFacing().asString().toUpperCase(), x, y);
                case "Vida" -> text(ctx, String.format("HP %.1f", mc.player.getHealth()), x, y);
                case "Sessao" -> text(ctx, (System.currentTimeMillis() - START) / 60000 + " min", x, y);
                case "Watermark" -> text(ctx, "LARP CLIENT", x, y);
                default -> { }
            }
            ctx.getMatrices().pop();
        }
    }
    private static String mark(String k, boolean down) { return down ? "[" + k + "]" : " " + k + " "; }
    private static void text(DrawContext ctx, String s, int x, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.fill(x, y, x + font.getWidth(s) + 8, y + 13, 0x99000000);
        ctx.drawTextWithShadow(font, s, x + 4, y + 3, Larp.config.color);
    }
}
