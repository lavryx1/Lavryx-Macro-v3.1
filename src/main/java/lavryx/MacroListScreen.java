package lavryx;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MacroListScreen extends Screen {
    private static final int W = 300, H = 200, ROWS = 5;
    private int page;
    private LavryxMacro.Macro confirmDelete;

    public MacroListScreen() {
        super(Text.literal("My Macros"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int pages() { return Math.max(1, (LavryxMacro.data.macros.size() + ROWS - 1) / ROWS); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int x = left(), y = top();
        var list = LavryxMacro.data.macros;
        page = Math.min(page, pages() - 1);
        ctx.fill(x - 2, y - 2, x + W + 2, y + H + 2, 0xFFFF3333);
        ctx.fill(x, y, x + W, y + H, 0xF0280505);
        ctx.fill(x, y, x + W, y + 22, 0xFFB01010);
        ctx.drawCenteredTextWithShadow(textRenderer, "MY MACROS", width / 2, y + 7, 0xFFFFFFFF);
        if (list.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, "No macros yet", width / 2, y + 80, 0xFFFF9999);
        }
        for (int row = 0; row < ROWS && page * ROWS + row < list.size(); row++) {
            var m = list.get(page * ROWS + row);
            int ry = y + 30 + row * 26;
            ctx.drawTextWithShadow(textRenderer, m.name, x + 8, ry + 6, m.running ? 0xFF55FF55 : 0xFFFFFFFF);
            button(ctx, mx, my, x + 80, ry, 18, "-");
            int s = m.repeatSeconds;
            ctx.drawCenteredTextWithShadow(textRenderer, s <= 0 ? "Once" : s / 60 + "m " + s % 60 + "s",
                x + 126, ry + 6, 0xFFFFFFFF);
            button(ctx, mx, my, x + 154, ry, 18, "+");
            button(ctx, mx, my, x + 182, ry, 50, m.running ? "Stop" : "Start");
            button(ctx, mx, my, x + 240, ry, 52, confirmDelete == m ? "Sure?" : "\uD83D\uDDD1");
        }
        button(ctx, mx, my, x + 8, y + 170, 60, "Back");
        button(ctx, mx, my, x + 190, y + 170, 20, "<");
        ctx.drawCenteredTextWithShadow(textRenderer, (page + 1) + "/" + pages(), x + 241, y + 176, 0xFFFFFFFF);
        button(ctx, mx, my, x + 272, y + 170, 20, ">");
    }

    private void button(DrawContext ctx, int mx, int my, int x, int y, int w, String label) {
        ctx.fill(x, y, x + w, y + 20, over(mx, my, x, y, w) ? 0xFFFF3030 : 0xFF8B0000);
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + 6, 0xFFFFFFFF);
    }

    private static boolean over(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 20;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int x = left(), y = top();
        var list = LavryxMacro.data.macros;
        if (over(mx, my, x + 8, y + 170, 60)) client.setScreen(new MacroScreen());
        if (over(mx, my, x + 190, y + 170, 20)) page = Math.max(0, page - 1);
        if (over(mx, my, x + 272, y + 170, 20)) page = Math.min(pages() - 1, page + 1);
        for (int row = 0; row < ROWS && page * ROWS + row < list.size(); row++) {
            var m = list.get(page * ROWS + row);
            int ry = y + 30 + row * 26;
            if (over(mx, my, x + 80, ry, 18)) LavryxMacro.changeTime(m, -30);
            else if (over(mx, my, x + 154, ry, 18)) LavryxMacro.changeTime(m, 30);
            else if (over(mx, my, x + 182, ry, 50)) {
                if (m.running) LavryxMacro.stop(m);
                else LavryxMacro.start(m);
            } else if (over(mx, my, x + 240, ry, 52)) {
                if (confirmDelete == m) LavryxMacro.delete(m);
                else confirmDelete = m;
                return true;
            } else continue;
            break;
        }
        confirmDelete = null;
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
