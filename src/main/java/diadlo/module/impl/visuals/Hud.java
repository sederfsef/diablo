package diadlo.module.impl.visuals;

import java.util.LinkedHashMap;
import java.util.Map;
import diadlo.Diadlo;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(name = "Hud", description = "Размер и оформление элементов HUD", category = Category.VISUALS, bind = -1)
public final class Hud extends Module {
    public static final SliderSetting scale = new SliderSetting("Общий масштаб", 1, 0.05, 10, 0.01);
    public static final BooleanSetting blur = new BooleanSetting("Размытие фона", true);
    public static final SliderSetting blurStrength = new SliderSetting("Сила размытия", 25, 1, 60, 1).hidden(() -> !blur.get());
    public static final SliderSetting transparency = new SliderSetting("Прозрачность фона %", 0, 0, 100, 1);
    public static final BooleanSetting shadow = new BooleanSetting("Тень фона", true);
    public static final BooleanSetting squircle = new BooleanSetting("Плавное скругление", true);
    private static final Map<String, SliderSetting> sizes = new LinkedHashMap<>();
    private static boolean rendering;
    static {
        sizes.put("Watermark", new SliderSetting("Размер: Ватермарк", 1, 0.05, 10, 0.01));
        sizes.put("Armor", new SliderSetting("Размер: Броня", 1, 0.05, 10, 0.01));
        sizes.put("TargetHud", new SliderSetting("Размер: Цель", 1, 0.05, 10, 0.01));
        sizes.put("Staffs", new SliderSetting("Размер: Персонал", 1, 0.05, 10, 0.01));
        sizes.put("Notify", new SliderSetting("Размер: Уведомления", 1, 0.05, 10, 0.01));
        sizes.put("Cooldowns", new SliderSetting("Размер: Кулдауны", 1, 0.05, 10, 0.01));
        sizes.put("Potions", new SliderSetting("Размер: Зелья", 1, 0.05, 10, 0.01));
        sizes.put("Keybinds", new SliderSetting("Размер: Бинды", 1, 0.05, 10, 0.01));
        sizes.put("Inventory", new SliderSetting("Размер: Инвентарь", 1, 0.05, 10, 0.01));
        sizes.put("Serverbinds", new SliderSetting("Размер: Серверные бинды", 1, 0.05, 10, 0.01));
        sizes.put("Target", new SliderSetting("Размер: Кулдауны цели", 1, 0.05, 10, 0.01));
        sizes.put("ArrayList", new SliderSetting("Размер: Список модулей", 1, 0.05, 10, 0.01));
    }
    public Hud() {
        defaultEnabled = true;
        enable = true;
        addSettings(scale, blur, blurStrength, transparency, shadow, squircle);
        for (var setting : sizes.values()) addSettings(setting);
    }
    public static boolean visible() {
        Hud hud = Diadlo.get != null && Diadlo.get.manager != null ? Diadlo.get.manager.get(Hud.class) : null;
        return hud == null || hud.enable;
    }
    public static float elementScale(String name) {
        SliderSetting setting = sizes.get(name);
        return diadlo.utils.render.HudGeometry.scale(scale.get(), setting == null ? 1 : setting.get());
    }
    public static boolean isRendering() { return rendering; }
    public static void setRendering(boolean value) { rendering = value; }
}
