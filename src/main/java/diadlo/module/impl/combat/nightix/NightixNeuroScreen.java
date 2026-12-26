package diadlo.module.impl.combat.nightix;

import diadlo.module.impl.combat.nightix.rotation.NeuroRotationService;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.util.List;

public final class NightixNeuroScreen extends Screen {
    private final Screen parent;
    private final NeuroRotationService service = NeuroRotationService.get();
    private TextFieldWidget name;
    private String savedName = "my_rotation";
    private ButtonWidget record;
    private ButtonWidget training;

    public NightixNeuroScreen(Screen parent) {
        super(Text.literal("Nightix Neuro"));
        this.parent = parent;
    }

    @Override protected void init() {
        int x = width / 2 - 150, y = Math.max(34, height / 2 - 90);
        name = new TextFieldWidget(textRenderer, x, y + 34, 300, 20, Text.literal("Имя записи или модели"));
        name.setMaxLength(32);
        name.setText(savedName);
        name.setChangedListener(value -> savedName = value);
        addDrawableChild(name);
        record = addDrawableChild(ButtonWidget.builder(Text.literal("Начать запись"), button -> {
            if (service.isRecording()) service.stop(service.recordingName());
            else if (NeuroRotationService.isValidName(name.getText())) {
                service.record(name.getText());
                if (service.isRecording()) client.setScreen(null);
            } else NeuroRotationService.sayBody("Имя: 1–32 буквы, цифры, _ . или -", true);
        }).dimensions(x, y + 60, 148, 20).build());
        training = addDrawableChild(ButtonWidget.builder(Text.literal("Обучить запись"), button -> {
            if (service.isTraining()) service.cancelTraining();
            else service.train(name.getText());
        })
                .dimensions(x + 152, y + 60, 148, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Загрузить модель"), button -> service.load(name.getText()))
                .dimensions(x, y + 84, 148, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Выбрать следующую"), button -> {
            List<?> models = service.modelNames();
            if (!models.isEmpty()) {
                int current = models.indexOf(name.getText());
                name.setText(String.valueOf(models.get((current + 1) % models.size())));
            }
        }).dimensions(x + 152, y + 84, 148, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Папка записей и моделей"), button -> service.openDirectory())
                .dimensions(x, y + 108, 300, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), button -> close())
                .dimensions(x, y + 152, 300, 20).build());
    }

    @Override public void tick() {
        record.setMessage(Text.literal(service.isRecording() ? "Остановить запись" : "Начать запись"));
        record.active = !service.isTraining();
        training.setMessage(Text.literal(service.isTraining() ? "Отменить обучение" : "Обучить запись"));
        training.active = !service.isRecording();
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int y = Math.max(34, height / 2 - 90);
        context.fill(0, 0, width, height, 0xEE10141D);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, y - 10, 0xFFFFFFFF);
        String status = service.isTraining() ? "Обучение..." : service.isRecording()
                ? "Запись: " + service.recordingName() + " • тиков: " + service.recordingRows()
                : "Модель: " + service.currentModelName();
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(status), width / 2, y + 8, 0xFFA8C9FF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Имя записи или сохранённой модели"), width / 2, y + 22, 0xFFBBBBBB);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Для записи: Aura выключена или режим Neuro."), width / 2, y + 134, 0xFFBBBBBB);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void close() { client.setScreen(parent); }
}
