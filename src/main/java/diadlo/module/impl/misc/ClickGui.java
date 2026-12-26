package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.api.setting.impl.TitleSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.gui.DropDown;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.utils.ClientSound;
import diadlo.utils.render.utils.SoundUtil;

import java.awt.Color;

@IModule(
        name = "ClickGui",
        description = "Открывает ClickGui",
        category = Category.MISC,
        bind = 344)
@Environment(EnvType.CLIENT)
public class ClickGui extends Module {
    public static final TitleSetting basic = new TitleSetting("Interface");
    public static final BooleanSetting blurHud = new BooleanSetting("Размытие", true);
    public static final SliderSetting blurStrengthHud =
            new SliderSetting("Сила размытия", 25.0, 1.0, 45.0, 1.0).hidden(() -> !blurHud.get());
    public static final SliderSetting cornerHud =
            new SliderSetting("Скругление углов", 10.0, 1.0, 25.0, 1.0);
    public static final SliderSetting hudAlpha =
            new SliderSetting("Прозрачность", 0.75, 0.0, 1.0, 0.05);
    public static final ModeSetting hudVariation =
            new ModeSetting("Вариация интерфейса", "Default", "Default", "Modern");
    public static final BooleanSetting squircleHud = new BooleanSetting("Сквиркл скругление", true);
    public static final TitleSetting hudEditorTitle = new TitleSetting("Редактор HUD");
    public static final BooleanSetting hudGrid = new BooleanSetting("Сетка", true);
    public static final SliderSetting hudGridDensity =
            new SliderSetting("Плотность сетки", 10.0, 4.0, 40.0, 1.0).hidden(() -> !hudGrid.get());
    public static final BooleanSetting hudGuides = new BooleanSetting("Направляющие", true);
    public static final ModeSetting hudGuideStyle =
            new ModeSetting("Стиль линий", "Сплошные", "Сплошные", "Пунктир")
                    .hidden(() -> !hudGuides.get());
    public static final SliderSetting hudGuideOpacity =
            new SliderSetting("Прозрачность линий", 0.6, 0.05, 1.0, 0.05)
                    .hidden(() -> !hudGuides.get());
    public static final BooleanSetting hudGuideClientColor =
            new BooleanSetting("Линии цветом клиента", true).hidden(() -> !hudGuides.get());
    public static final HueSetting hudGuideColor =
            new HueSetting("Цвет линий", 60.0F)
                    .hidden(() -> !hudGuides.get() || hudGuideClientColor.get());
    public static final BooleanSetting hudCoords = new BooleanSetting("Координаты", true);
    public static final BooleanSetting hudCenterSnap =
            new BooleanSetting("Привязка к центру", true);
    public static final BooleanSetting hudEdgeSnap = new BooleanSetting("Привязка к краям", true);
    public static final BooleanSetting hudElementSnap =
            new BooleanSetting("Привязка к элементам", true);
    public static final SliderSetting hudSnapStrength =
            new SliderSetting("Сила привязки", 6.0, 1.0, 20.0, 1.0);
    public static final BooleanSetting hudEditHints =
            new BooleanSetting("Подсказки редактора", true);
    public static final TitleSetting gui = new TitleSetting("Click GUI");
    public static final BooleanSetting blurGui = new BooleanSetting("Размытие", true);
    public static final SliderSetting blurStrengthGui =
            new SliderSetting("Сила размытия", 25.0, 1.0, 45.0, 1.0).hidden(() -> !blurGui.get());
    public static final SliderSetting cornerGui =
            new SliderSetting("Скругление углов", 10.0, 0.0, 25.0, 1.0);
    public static final SliderSetting guiAlpha =
            new SliderSetting("Прозрачность", 0.75, 0.0, 1.0, 0.05);
    public static final BooleanSetting squircleGui =
            new BooleanSetting("Сквиркл скругление", false);
    public static final ModeSetting sort =
            new ModeSetting("Сортировка модулей", "По алфавиту", "По алфавиту", "По длине");
    public static final SliderSetting guiScale =
            new SliderSetting("Масштаб GUI", 1.0, 0.5, 2.0, 0.05);
    public static final ModeSetting guiAnimation =
            new ModeSetting("Анимация меню", "MacBook", "MacBook", "Плавная", "Сдвиг", "Масштаб", "Затухание");
    public static final SliderSetting guiAnimationSpeed =
            new SliderSetting("Скорость анимации", 1.0, 0.5, 3.0, 0.1);
    public static final ModeSetting guiWeather =
            new ModeSetting("Эффект меню", "Выключен", "Выключен", "Снег", "Дождь", "Хеллоуин", "Сакура", "Звёзды");
    public static final SliderSetting guiWeatherDensity =
            new SliderSetting("Частицы", 45.0, 10.0, 100.0, 5.0)
                    .hidden(() -> guiWeather.is("Выключен"));
    public static final TitleSetting colorTitle = new TitleSetting("Цвет и тема клиента");
    public static final BooleanSetting detailedThemeColors =
            new BooleanSetting("Цвета из редактора темы", true);
    public static final ModeSetting colorMode =
            new ModeSetting("Режим цвета", "Установки", "Установки", "Двух-Цветный");
    public static final HueSetting customColor1 =
            new HueSetting("Цвет 1", 40.0F).hidden(() -> !colorMode.is("Двух-Цветный"));
    public static final HueSetting customColor2 =
            new HueSetting("Цвет 2", 72.0F).hidden(() -> !colorMode.is("Двух-Цветный"));
    public static final TitleSetting moduleSoundTitle = ClientSound.moduleSoundTitle;
    public static final ModeSetting moduleEnableSound = ClientSound.moduleSound;
    public static final SliderSetting moduleSoundVolume = ClientSound.moduleSoundVolume;
    private static final double HUD_CORNER_LIMIT = 15.0;
    private static final double GUI_CORNER_LIMIT = 15.0;
    public static boolean hudCornerOverflow = false;
    public static boolean guiCornerOverflow = false;
    private static long lastHudOverflowSound = 0L;
    private static long lastGuiOverflowSound = 0L;

    public ClickGui() {
        this.hiddenFromGui = false;
        this.defaultEnabled = true;
        this.enable = true;
        this.addSettings(
                basic,
                blurHud,
                blurStrengthHud,
                cornerHud,
                hudAlpha,
                hudVariation,
                squircleHud,
                hudEditorTitle,
                hudGrid,
                hudGridDensity,
                hudGuides,
                hudGuideStyle,
                hudGuideOpacity,
                hudGuideClientColor,
                hudGuideColor,
                hudCoords,
                hudCenterSnap,
                hudEdgeSnap,
                hudElementSnap,
                hudSnapStrength,
                hudEditHints,
                gui,
                blurGui,
                blurStrengthGui,
                cornerGui,
                guiAlpha,
                squircleGui,
                sort,
                guiScale,
                guiAnimation,
                guiAnimationSpeed,
                guiWeather,
                guiWeatherDensity,
                colorTitle,
                detailedThemeColors,
                colorMode,
                customColor1,
                customColor2,
                moduleSoundTitle,
                moduleEnableSound,
                moduleSoundVolume);
    }

    @Override public void onEnable() { super.onEnable(); }
    @Override public void toggle() {
        enable = true;
        if (mc != null) mc.setScreen(DropDown.getInstance());
    }
    @Override public void setState(boolean value) { enable = true; }
    @Override public void setEnable(boolean value) { enable = true; }

    public static void tickLimits() {
        hudCornerOverflow = false;
        if (!squircleHud.get() && cornerHud.current > 15.0) {
            hudCornerOverflow = true;
            long now = System.currentTimeMillis();
            if (now - lastHudOverflowSound > 300L) {
                SoundUtil.playUi("unknowncommand", 0.5F, 200L);
                lastHudOverflowSound = now;
            }

            cornerHud.current = 15.0;
        }

        guiCornerOverflow = false;
        if (!squircleGui.get() && cornerGui.current > 15.0) {
            guiCornerOverflow = true;
            long now = System.currentTimeMillis();
            if (now - lastGuiOverflowSound > 300L) {
                SoundUtil.playUi("unknowncommand", 0.5F, 200L);
                lastGuiOverflowSound = now;
            }

            cornerGui.current = 15.0;
        }
    }

    public static float getHudCorner() {
        return (float) cornerHud.current;
    }

    public static float getHudSquirt() {
        return squircleHud.get() ? 3.0F : 0.0F;
    }

    public static boolean isHudSquircle() {
        return squircleHud.get();
    }

    public static float getHudAlpha() {
        return hudAlpha.get().floatValue();
    }

    public static int getGuideColor(int alpha) {
        int a = Math.max(0, Math.min(255, alpha));
        if (hudGuideClientColor.get()) {
            return ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), a);
        } else {
            Color c = hudGuideColor.getColor();
            return ColorUtil.getColor(c.getRed(), c.getGreen(), c.getBlue(), a);
        }
    }

    public static float getGuiCorner() {
        return (float) cornerGui.current;
    }

    public static float getGuiSquirt() {
        return squircleGui.get() ? 3.0F : 0.0F;
    }

    public static boolean isGuiSquircle() {
        return squircleGui.get();
    }

    public static boolean isModern() {
        return hudVariation.is("Modern");
    }
}
