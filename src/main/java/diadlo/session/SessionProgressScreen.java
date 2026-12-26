package diadlo.session;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class SessionProgressScreen extends Screen {
    private final Screen parent;
    private final Runnable cancel;
    private volatile String status = "Подготовка общей сессии…";

    public SessionProgressScreen(Screen parent, Runnable cancel) {
        super(Text.literal("Общая сессия"));
        this.parent = parent;
        this.cancel = cancel;
    }

    public void status(String value) { this.status = value; }

    @Override protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Отмена"), button -> close())
                .dimensions(width / 2 - 100, height / 2 + 35, 200, 20).build());
    }

    @Override public void close() {
        cancel.run();
        if (client != null) client.setScreen(parent);
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 35, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(status), width / 2, height / 2 - 5, 0xFFBBBBBB);
    }
}
