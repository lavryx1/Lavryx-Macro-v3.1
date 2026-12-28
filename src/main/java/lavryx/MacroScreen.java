package lavryx;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MacroScreen extends Screen {
    private static final int W = 200, H = 130;

    public MacroScreen() {
        super(Text.literal("Lavryx Macro"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int x = left(), y = top();
        ctx.fill(x - 2, y - 2, x + W + 2, y + H + 2, 0xFFFF3333);
        ctx.fill(x, y, x + W, y + H, 0xF0280505);
        ctx.fill(x, y, x + W, y + 22, 0xFFB01010);
        ctx.drawCenteredTextWithShadow(textRenderer, "LAVRYX MACRO", width / 2, y + 7, 0xFFFFFFFF);
        button(ctx, mx, my, x + 20, y + 34, "Record New Macro");
        button(ctx, mx, my, x + 20, y + 62, "My Macros (" + LavryxMacro.data.macros.size() + ")");
        button(ctx, mx, my, x + 20, y + 90, "Stop All");
    }

    private void button(DrawContext ctx, int mx, int my, int x, int y, String label) {
        ctx.fill(x, y, x + 160, y + 20, over(mx, my, x, y) ? 0xFFFF3030 : 0xFF8B0000);
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + 80, y + 6, 0xFFFFFFFF);
    }

    private static boolean over(double mx, double my, int x, int y) {
        return mx >= x && mx < x + 160 && my >= y && my < y + 20;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int x = left() + 20, y = top();
        if (over(click.x(), click.y(), x, y + 34)) {
            close();
            LavryxMacro.startRecording();
        } else if (over(click.x(), click.y(), x, y + 62)) {
            client.setScreen(new MacroListScreen());
        } else if (over(click.x(), click.y(), x, y + 90)) {
            LavryxMacro.stopAll();
        }
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
