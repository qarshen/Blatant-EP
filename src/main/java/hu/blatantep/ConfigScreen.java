package hu.blatantep;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private ButtonWidget enabledBtn;
    private ButtonWidget partBtn;

    public ConfigScreen(Screen parent) {
        super(Text.literal("Blatant EP"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2 - 100;
        int y = this.height / 2 - 40;

        enabledBtn = ButtonWidget.builder(enabledText(), b -> {
            Config.enabled = !Config.enabled;
            b.setMessage(enabledText());
        }).dimensions(cx, y, 200, 20).build();

        partBtn = ButtonWidget.builder(partText(), b -> {
            Config.aimPart = Config.aimPart.next();
            b.setMessage(partText());
        }).dimensions(cx, y + 28, 200, 20).build();

        ButtonWidget done = ButtonWidget.builder(Text.literal("Kész"), b -> close())
                .dimensions(cx, y + 64, 200, 20).build();

        addDrawableChild(enabledBtn);
        addDrawableChild(partBtn);
        addDrawableChild(done);
    }

    private Text enabledText() {
        return Text.literal("Mod: " + (Config.enabled ? "BE" : "KI"));
    }

    private Text partText() {
        return Text.literal("Célpont: " + Config.aimPart.label);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 70, 0xFFFFFF);
    }

    @Override
    public void close() {
        Config.save();
        this.client.setScreen(parent);
    }
}
