package diadlo.module.impl.combat.nightix;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;
import diadlo.module.impl.combat.nightix.rotation.CustomRotationProfile;
import diadlo.module.impl.combat.nightix.rotation.CustomRotationProfiles;
import diadlo.module.impl.combat.nightix.rotation.CustomRotationSettings;
import diadlo.module.impl.combat.nightix.rotation.NeuroRotationService;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Native Diablo editor for the original Nightix point, curve and parameter models. */
public final class NightixRotationEditorScreen extends Screen {
    private final Screen parent;
    private final CustomRotationProfiles profiles = CustomRotationProfiles.INSTANCE;
    private CustomRotationProfile selected;
    private CustomRotationProfile draft;
    private final List<Label> labels = new ArrayList<>();
    private int tab, page, pointSet, pointIndex, keyIndex;
    private String status = "Изменения применяются кнопкой «Сохранить»";
    private String profileName;
    private int left, top, panelWidth;

    public NightixRotationEditorScreen(Screen parent) {
        super(Text.literal("Конструктор ротаций"));
        this.parent = parent;
        choose(profiles.active());
    }

    private void choose(CustomRotationProfile profile) {
        selected = profile;
        draft = profile.copy(profile.name);
        profileName = profile.name;
        pointIndex = keyIndex = page = 0;
    }

    @Override protected void init() {
        labels.clear();
        panelWidth = Math.min(640, width - 16);
        left = (width - panelWidth) / 2;
        top = 36;
        String[] tabs = {"Профили", "Точки", "Кривая", "Параметры", "Neuro"};
        int tabWidth = panelWidth / tabs.length;
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            button(tabs[i], left + i * tabWidth, top, tabWidth - 3, () -> {
                tab = index; page = 0; rebuild();
            }).active = tab != i;
        }
        top += 30;
        switch (tab) {
            case 0 -> profileControls();
            case 1 -> pointControls();
            case 2 -> curveControls();
            case 3 -> settingControls();
            case 4 -> neuroControls();
        }
        button("Сохранить", left, height - 31, 110, this::save);
        button("Отменить правки", left + 114, height - 31, 130, () -> { choose(selected); rebuild(); });
        button("Готово", left + panelWidth - 85, height - 31, 85, this::close);
    }

    private void profileControls() {
        List<CustomRotationProfile> all = allProfiles();
        int index = Math.max(0, all.indexOf(selected));
        button("<", left, top, 28, () -> { choose(all.get(Math.floorMod(index - 1, all.size()))); rebuild(); });
        label(selected.name + (selected.builtIn ? " · встроенный" : ""), left + 36, top + 6);
        button(">", left + panelWidth - 28, top, 28, () -> { choose(all.get((index + 1) % all.size())); rebuild(); });
        label("Имя профиля", left, top + 38);
        text(profileName, left + 110, top + 32, panelWidth - 110, value -> profileName = value);
        button("Выбрать", left, top + 64, 110, () -> {
            profiles.select(selected); status = "Выбран профиль «" + selected.name + "»"; rebuild();
        });
        button("Создать копию", left + 114, top + 64, 140, () -> {
            CustomRotationProfile copy = profiles.duplicate(draft, profileName.trim().isEmpty() ? "Моя ротация" : profileName);
            profiles.select(copy); choose(copy); status = "Копия сохранена"; rebuild();
        });
        button("Удалить", left + 258, top + 64, 100, () -> {
            profiles.remove(selected); choose(profiles.active()); status = "Профиль удалён"; rebuild();
        }).active = !selected.builtIn;
        button("JSON → буфер", left, top + 94, 160, () -> {
            client.keyboard.setClipboard(profiles.exportJson(draft.sanitize())); status = "JSON скопирован";
        });
        button("Импорт из буфера", left + 164, top + 94, 180, () -> {
            try {
                CustomRotationProfile imported = profiles.importJson(client.keyboard.getClipboard());
                if (imported == null) { status = "Некорректный JSON профиля"; return; }
                profiles.select(imported); choose(imported); status = "Профиль импортирован"; rebuild();
            } catch (RuntimeException error) { status = "Ошибка импорта: " + error.getClass().getSimpleName(); }
        });
        label("Для встроенного профиля «Сохранить» создаёт отдельную копию.", left, top + 132);
    }

    private List<CustomRotationProfile> allProfiles() {
        List<CustomRotationProfile> all = new ArrayList<>();
        for (Object value : profiles.builtIns()) all.add((CustomRotationProfile) value);
        for (Object value : profiles.userProfiles()) all.add((CustomRotationProfile) value);
        return all;
    }

    private void pointControls() {
        String[] sets = {"Спереди", "Сбоку", "Сзади"};
        for (int i = 0; i < 3; i++) {
            final int value = i;
            button(sets[i], left + i * 110, top, 106, () -> { pointSet = value; pointIndex = 0; rebuild(); }).active = pointSet != i;
        }
        List<CustomRotationProfile.AimPoint> points = draft.pointsFor(pointSet);
        pointIndex = Math.min(pointIndex, Math.max(0, points.size() - 1));
        button("<", left, top + 28, 28, () -> { pointIndex = Math.max(0, pointIndex - 1); rebuild(); });
        label(points.isEmpty() ? "Нет точек: используется основной набор" : "Точка " + (pointIndex + 1) + " / " + points.size(), left + 36, top + 34);
        button(">", left + 230, top + 28, 28, () -> { pointIndex = Math.min(points.size() - 1, pointIndex + 1); rebuild(); }).active = !points.isEmpty();
        button("Добавить", left + 265, top + 28, 95, () -> {
            points.add(new CustomRotationProfile.AimPoint(0, .65F, 1, .05F, false)); pointIndex = points.size() - 1; rebuild();
        }).active = points.size() < CustomRotationProfile.MAX_POINTS;
        button("Удалить", left + 364, top + 28, 95, () -> { points.remove(pointIndex); rebuild(); }).active = !points.isEmpty();
        if (points.isEmpty()) return;
        CustomRotationProfile.AimPoint point = points.get(pointIndex);
        number("По горизонтали (u)", point.u, top + 60, value -> point.u = (float) value);
        number("Высота (v)", point.v, top + 86, value -> point.v = (float) value);
        number("Вес точки", point.weight, top + 112, value -> point.weight = (float) value);
        number("Разброс", point.spread, top + 138, value -> point.spread = (float) value);
        button("Удерживать после удара: " + (point.holdAfterHit ? "да" : "нет"), left, top + 168, 285,
                () -> { point.holdAfterHit = !point.holdAfterHit; rebuild(); });
    }

    private void curveControls() {
        keyIndex = Math.min(keyIndex, Math.max(0, draft.curve.size() - 1));
        button("<", left, top, 28, () -> { keyIndex = Math.max(0, keyIndex - 1); rebuild(); });
        label("Узел " + (keyIndex + 1) + " / " + draft.curve.size(), left + 36, top + 6);
        button(">", left + 180, top, 28, () -> { keyIndex = Math.min(draft.curve.size() - 1, keyIndex + 1); rebuild(); });
        button("Добавить", left + 215, top, 95, () -> {
            draft.curve.add(new CustomRotationProfile.Key(6, 10)); keyIndex = draft.curve.size() - 1; rebuild();
        }).active = draft.curve.size() < CustomRotationProfile.MAX_KEYS;
        button("Удалить", left + 314, top, 95, () -> { draft.curve.remove(keyIndex); rebuild(); }).active = draft.curve.size() > 2;
        if (!draft.curve.isEmpty()) {
            CustomRotationProfile.Key key = draft.curve.get(keyIndex);
            number("Время узла (0–12)", key.t, top + 30, value -> key.t = (float) value);
            number("Значение (−15–40)", key.value, top + 56, value -> key.value = (float) value);
        }
        number("Момент удара", draft.hitT, top + 82, value -> draft.hitT = (float) value);
        label("Предпросмотр кривой", left, top + 116);
    }

    private void settingControls() {
        List<?> defs = CustomRotationSettings.definitions();
        int rows = Math.max(1, (height - top - 108) / 28);
        int pages = Math.max(1, (defs.size() + rows - 1) / rows);
        page = Math.min(page, pages - 1);
        for (int i = page * rows; i < Math.min(defs.size(), (page + 1) * rows); i++) {
            CustomRotationSettings.Def def = (CustomRotationSettings.Def) defs.get(i);
            int y = top + (i % rows) * 28;
            String name = def.label();
            if (def.kind() == CustomRotationSettings.Kind.TOGGLE) {
                button(name + ": " + (draft.enabled(def.id()) ? "да" : "нет"), left, y, panelWidth,
                        () -> { draft.set(def.id(), draft.enabled(def.id()) ? 0 : 1); rebuild(); });
            } else if (def.kind() == CustomRotationSettings.Kind.CHOICE) {
                button(name + ": " + def.format(draft.get(def.id())), left, y, panelWidth,
                        () -> { draft.set(def.id(), (draft.choice(def.id()) + 1) % def.options().length); rebuild(); });
            } else {
                number(name + " (" + def.min() + "…" + def.max() + ")", draft.get(def.id()), y,
                        value -> draft.set(def.id(), (float) value));
            }
        }
        int y = height - 88;
        button("Назад", left, y, 85, () -> { page--; rebuild(); }).active = page > 0;
        label((page + 1) + " / " + pages, left + 98, y + 6);
        button("Далее", left + 170, y, 85, () -> { page++; rebuild(); }).active = page + 1 < pages;
    }

    private void neuroControls() {
        NeuroRotationService service = NeuroRotationService.get();
        button("Записи, обучение и модели Neuro", left, top, Math.min(330, panelWidth),
                () -> client.setScreen(new NightixNeuroScreen(this)));
        label("Модели: " + String.join(", ", service.modelNames()), left, top + 34);
        label("Для записи нужно закрыть меню и вручную вести бой.", left, top + 58);
    }

    private void save() {
        String name = profileName.trim();
        if (name.isEmpty()) { status = "Укажите имя профиля"; return; }
        draft.sanitize();
        if (selected.builtIn) {
            selected = profiles.duplicate(draft, name);
        } else {
            if (!selected.name.equals(name) && !profiles.rename(selected, name)) {
                status = "Имя профиля уже занято или недопустимо"; return;
            }
            CustomRotationProfile saved = draft.copy(name);
            selected.points = saved.points;
            selected.sidePoints = saved.sidePoints;
            selected.backPoints = saved.backPoints;
            selected.curve = saved.curve;
            selected.settings = saved.settings;
            selected.hitT = saved.hitT;
            profiles.save(selected);
        }
        profiles.select(selected); choose(selected); status = "Сохранено и выбрано: " + selected.name; rebuild();
    }

    private void rebuild() { clearChildren(); init(); }
    private void label(String text, int x, int y) { labels.add(new Label(text, x, y)); }
    private ButtonWidget button(String text, int x, int y, int w, Runnable action) {
        return addDrawableChild(ButtonWidget.builder(Text.literal(text), button -> action.run()).dimensions(x, y, w, 20).build());
    }
    private void text(String value, int x, int y, int w, java.util.function.Consumer<String> change) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, w, 20, Text.empty());
        field.setMaxLength(128); field.setText(value); field.setChangedListener(change); addDrawableChild(field);
    }
    private void number(String name, float value, int y, DoubleConsumer change) {
        label(name, left, y + 6);
        text(Float.toString(value), left + panelWidth - 100, y, 100, input -> {
            try { double parsed = Double.parseDouble(input.replace(',', '.')); if (Double.isFinite(parsed)) change.accept(parsed); }
            catch (NumberFormatException ignored) { }
        });
    }
    @Override public boolean shouldPause() { return false; }
    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xEE15171D);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 15, 0xFFFFFFFF);
        for (Label label : labels) context.drawTextWithShadow(textRenderer, label.text, label.x, label.y, 0xFFE0E0E0);
        context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(status, width - 20), 10, height - 47, 0xFFB8C2D8);
        if (tab == 2) {
            int x = left, y = top + 132, w = panelWidth, h = Math.max(16, height - y - 104);
            context.fill(x, y, x + w, y + h, 0xFF222630);
            List<CustomRotationProfile.Key> curve = new ArrayList<>(draft.curve);
            curve.sort(java.util.Comparator.comparingDouble(key -> key.t));
            for (int i = 0; i < w; i++) {
                float value = CustomRotationProfile.valueOf(curve, 12F * i / w);
                if (Float.isFinite(value)) {
                    int py = y + h - 1 - Math.round(Math.max(0, Math.min(1, (value + 15) / 55)) * (h - 1));
                    context.fill(x + i, py, x + i + 1, py + 1, 0xFF8AABFF);
                }
            }
        }
    }
    private record Label(String text, int x, int y) { }
}
