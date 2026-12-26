package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.renderengine.render.HalloweenThemeRenderer;
import diadlo.renderengine.render.Renderer2D;
import diadlo.renderengine.render.SakuraThemeRenderer;
import diadlo.renderengine.render.WinterThemeRenderer;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@IModule(
        name = "CustomWorld",
        description = "Изменяет время, туман, шейдер неба и насыщенность",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Ambience extends Module {
    public static final String FOG_DO_NOTHING = "Ничего не делать";
    public static final String FOG_CLEAR = "Очистить";
    public static final String FOG_OVERRIDE = "Переопределить";
    public static ModeSetting mode =
            new ModeSetting(
                    "Время игры",
                    "Рассвет",
                    "Рассвет",
                    "Утро",
                    "День",
                    "Вечер",
                    "Заход солнца",
                    "Ночь",
                    "Время из реальной жизни");
    public static SliderSetting timeOfDay =
            new SliderSetting("Время суток", 6000, 0, 23999, 100);
    public static SliderSetting lighting =
            new SliderSetting("Освещение", 1.0, 1.0, 5.0, 0.1);
    public static ModeSetting fog =
            new ModeSetting(
                    "Туман", "Ничего не делать", "Ничего не делать", "Очистить", "Переопределить");
    public static SliderSetting fogStart =
            new SliderSetting("Начало тумана", 0.5, 0.05F, 1.5, 0.05F, false)
                    .hidden(() -> !fog.is("Переопределить"));
    public static SliderSetting fogEnd =
            new SliderSetting("Конец тумана", 1.0, 0.1F, 3.0, 0.05F, false)
                    .hidden(() -> !fog.is("Переопределить"));
    public static ModeSetting fogColorMode =
            new ModeSetting("Цвет тумана", "Тема", "Тема", "Свой")
                    .hidden(() -> !fog.is("Переопределить"));
    public static HueSetting fogColor =
            new HueSetting("Свой цвет тумана", 40.0F)
                    .hidden(() -> !fog.is("Переопределить") || !fogColorMode.is("Свой"));
    public static ModeSetting worldTheme =
            new ModeSetting("Вид мира", "Выключено", "Выключено", "Хеллоуин", "Зима", "Сакура");
    public static BooleanSetting halloweenFoliage =
            new BooleanSetting("Осенняя листва/трава", true)
                    .hidden(() -> !worldTheme.is("Хеллоуин"));
    public static BooleanSetting halloweenInsects =
            new BooleanSetting("Мотыльки и бабочки", true).hidden(() -> !worldTheme.is("Хеллоуин"));
    public static SliderSetting mothCount =
            new SliderSetting("Кол-во мотыльков", 35.0, 5.0, 80.0, 5.0, false)
                    .hidden(() -> !worldTheme.is("Хеллоуин") || !halloweenInsects.get());
    public static SliderSetting butterflyCount =
            new SliderSetting("Кол-во бабочек", 12.0, 2.0, 30.0, 1.0, false)
                    .hidden(() -> !worldTheme.is("Хеллоуин") || !halloweenInsects.get());
    public static BooleanSetting insectGlow =
            new BooleanSetting("Свечение насекомых (Glow)", true)
                    .hidden(() -> !worldTheme.is("Хеллоуин") || !halloweenInsects.get());
    public static BooleanSetting halloweenLeafFall =
            new BooleanSetting("Опадание листьев", true).hidden(() -> !worldTheme.is("Хеллоуин"));
    public static SliderSetting halloweenLeafCount =
            new SliderSetting("Кол-во листьев", 60.0, 10.0, 200.0, 5.0, false)
                    .hidden(() -> !worldTheme.is("Хеллоуин") || !halloweenLeafFall.get());
    public static SliderSetting halloweenLeafSize =
            new SliderSetting("Размер листьев", 0.2, 0.08, 0.5, 0.02, false)
                    .hidden(() -> !worldTheme.is("Хеллоуин") || !halloweenLeafFall.get());
    public static BooleanSetting halloweenLeafPiles =
            new BooleanSetting("Кучки листьев под деревьями", true)
                    .hidden(() -> !worldTheme.is("Хеллоуин") || !halloweenLeafFall.get());
    public static BooleanSetting winterFoliage =
            new BooleanSetting("Зимняя листва/трава", true).hidden(() -> !worldTheme.is("Зима"));
    public static BooleanSetting winterSnow =
            new BooleanSetting("Снегопад", true).hidden(() -> !worldTheme.is("Зима"));
    public static SliderSetting winterSnowCount =
            new SliderSetting("Кол-во снежинок", 150.0, 20.0, 500.0, 10.0, false)
                    .hidden(() -> !worldTheme.is("Зима") || !winterSnow.get());
    public static SliderSetting winterSnowSize =
            new SliderSetting("Размер снежинок", 0.26, 0.08, 0.6, 0.02, false)
                    .hidden(() -> !worldTheme.is("Зима") || !winterSnow.get());
    public static SliderSetting winterSnowSpeed =
            new SliderSetting("Скорость падения", 1.0, 0.1, 3.0, 0.1, false)
                    .hidden(() -> !worldTheme.is("Зима") || !winterSnow.get());
    public static BooleanSetting winterSnowGlow =
            new BooleanSetting("Свечение снежинок (Glow)", true)
                    .hidden(() -> !worldTheme.is("Зима") || !winterSnow.get());
    public static BooleanSetting winterSnowPiles =
            new BooleanSetting("Кучки снега на земле", true)
                    .hidden(() -> !worldTheme.is("Зима") || !winterSnow.get());
    public static BooleanSetting sakuraFoliage =
            new BooleanSetting("Розовая листва/трава", true).hidden(() -> !worldTheme.is("Сакура"));
    public static BooleanSetting sakuraTreePetals =
            new BooleanSetting("Опадание лепестков с деревьев", true)
                    .hidden(() -> !worldTheme.is("Сакура"));
    public static SliderSetting sakuraTreePetalCount =
            new SliderSetting("Кол-во лепестков с деревьев", 45.0, 10.0, 150.0, 5.0, false)
                    .hidden(() -> !worldTheme.is("Сакура") || !sakuraTreePetals.get());
    public static SliderSetting sakuraTreePetalSize =
            new SliderSetting("Размер лепестков с деревьев", 0.2, 0.08, 0.5, 0.02, false)
                    .hidden(() -> !worldTheme.is("Сакура") || !sakuraTreePetals.get());
    public static BooleanSetting sakuraPetalPiles =
            new BooleanSetting("Лепестки на земле под деревьями", true)
                    .hidden(() -> !worldTheme.is("Сакура") || !sakuraTreePetals.get());
    public static BooleanSetting sakuraBlizzard =
            new BooleanSetting("Метель сакуры с неба (Ханафубуки)", true)
                    .hidden(() -> !worldTheme.is("Сакура"));
    public static SliderSetting sakuraBlizzardCount =
            new SliderSetting("Кол-во лепестков с неба", 120.0, 20.0, 400.0, 10.0, false)
                    .hidden(() -> !worldTheme.is("Сакура") || !sakuraBlizzard.get());
    public static SliderSetting sakuraBlizzardSize =
            new SliderSetting("Размер лепестков с неба", 0.18, 0.08, 0.45, 0.02, false)
                    .hidden(() -> !worldTheme.is("Сакура") || !sakuraBlizzard.get());
    public static SliderSetting sakuraBlizzardSpeed =
            new SliderSetting("Скорость падения лепестков", 1.0, 0.1, 3.0, 0.1, false)
                    .hidden(() -> !worldTheme.is("Сакура") || !sakuraBlizzard.get());
    public static BooleanSetting sakuraGlow =
            new BooleanSetting("Свечение лепестков (Glow)", true)
                    .hidden(() -> !worldTheme.is("Сакура"));
    public static BooleanSetting skyShader = new BooleanSetting("Шейдер Неба", false);
    public static ModeSetting skyShaderMode =
            new ModeSetting(
                            "Тип шейдера неба",
                            "Облака",
                            "Облака",
                            "Зима",
                            "Пастель",
                            "Кровавая Луна",
                            "Хеллоуин",
                            "Сакура")
                    .hidden(() -> !skyShader.get());
    public static SliderSetting skySpeed =
            new SliderSetting("Скорость неба", 1.0, 0.1F, 5.0, 0.1F, false)
                    .hidden(() -> !skyShader.get());
    public static SliderSetting skyIntensity =
            new SliderSetting("Яркость неба", 1.0, 0.2F, 2.0, 0.05F, false)
                    .hidden(() -> !skyShader.get());
    public static BooleanSetting changeSaturation = new BooleanSetting("Смена насыщенности", false);
    public static SliderSetting saturationLevel =
            new SliderSetting("Уровень насыщенности", 1.0, 0.0, 2.0, 0.05F, false)
                    .hidden(() -> !changeSaturation.get());
    public static BooleanSetting wetWorld = new BooleanSetting("Мокрый мир", false);
    public static SliderSetting wetWorldReflection =
            new SliderSetting("Отражения", 70.0, 0.0, 100.0, 5.0, true)
                    .hidden(() -> !wetWorld.get());
    public static SliderSetting wetWorldAmount =
            new SliderSetting("Количество", 60.0, 0.0, 100.0, 5.0, true)
                    .hidden(() -> !wetWorld.get());
    public static ModeSetting wetWorldQuality =
            new ModeSetting("Качество отражений", "Среднее", "Низкое", "Среднее", "Высокое")
                    .hidden(() -> !wetWorld.get());
    public static BooleanSetting rain = new BooleanSetting("Дождь", false);
    public static ModeSetting weather = new ModeSetting("Погода", "По серверу",
            "По серверу", "Ясно", "Дождь", "Гроза");
    public static SliderSetting rainDensity =
            new SliderSetting("Плотность дождя", 100.0, 10.0, 200.0, 5.0, true)
                    .hidden(() -> !rain.get());
    public static SliderSetting rainOpacity =
            new SliderSetting("Непрозрачность дождя", 45.0, 5.0, 100.0, 5.0, true)
                    .hidden(() -> !rain.get());
    public static SliderSetting rainDrops =
            new SliderSetting("Капли на экране", 60.0, 0.0, 100.0, 5.0, true)
                    .hidden(() -> !rain.get());
    public static SliderSetting rainSplashes =
            new SliderSetting("Брызги на земле", 60.0, 0.0, 100.0, 5.0, true)
                    .hidden(() -> !rain.get());
    private static Ambience instance;
    private String lastTheme = "";
    private boolean lastFoliageState = false;
    private boolean lastWinterFoliageState = false;
    private boolean lastSakuraFoliageState = false;

    public Ambience() {
        this.addSettings(this.buildSettings());
        instance = this;
    }

    private Setting[] buildSettings() {
        List<Setting> list = new ArrayList<>();
        list.add(timeOfDay);
        list.add(lighting);
        list.add(halloweenFoliage);
        list.add(halloweenInsects);
        list.add(mothCount);
        list.add(butterflyCount);
        list.add(insectGlow);
        list.add(halloweenLeafFall);
        list.add(halloweenLeafCount);
        list.add(halloweenLeafSize);
        list.add(halloweenLeafPiles);
        list.add(winterFoliage);
        list.add(winterSnow);
        list.add(winterSnowCount);
        list.add(winterSnowSize);
        list.add(winterSnowSpeed);
        list.add(winterSnowGlow);
        list.add(winterSnowPiles);
        list.add(sakuraFoliage);
        list.add(sakuraTreePetals);
        list.add(sakuraTreePetalCount);
        list.add(sakuraTreePetalSize);
        list.add(sakuraPetalPiles);
        list.add(sakuraBlizzard);
        list.add(sakuraBlizzardCount);
        list.add(sakuraBlizzardSize);
        list.add(sakuraBlizzardSpeed);
        list.add(sakuraGlow);
        list.add(changeSaturation);
        list.add(saturationLevel);
        list.add(wetWorld);
        list.add(wetWorldReflection);
        list.add(wetWorldAmount);
        list.add(wetWorldQuality);
        list.add(rain);
        list.add(weather);
        list.add(rainDensity);
        list.add(rainOpacity);
        list.add(rainDrops);
        list.add(rainSplashes);
        return list.toArray(new Setting[0]);
    }

    private Setting gate(Setting setting, BooleanSetting toggle) {
        Supplier<Boolean> previous = setting.hidden;
        setting.hidden = () -> !toggle.get() || previous != null && previous.get();
        return setting;
    }

    public static long getVisualTime(long realTime) {
        if (instance == null || !instance.enable) {
            return realTime;
        } else {
            return timeOfDay.get().longValue();
        }
    }

    private static long getRealWorldTime() {
        LocalTime now = LocalTime.now();
        int hours = now.getHour();
        int minutes = now.getMinute();
        int seconds = now.getSecond();
        int totalSeconds = hours * 3600 + minutes * 60 + seconds;
        int offsetSeconds = (totalSeconds - 21600) % 86400;
        if (offsetSeconds < 0) {
            offsetSeconds += 86400;
        }

        return (long) (offsetSeconds / 86400.0 * 24000.0);
    }

    public static boolean isEnabled() {
        return instance != null && instance.enable;
    }

    public static Ambience getInstance() {
        return instance;
    }

    public static float getSaturation() {
        return instance != null && instance.enable && changeSaturation.get()
                ? saturationLevel.get().floatValue()
                : 1.0F;
    }

    public static float getLightingGamma(float original) {
        return instance != null && instance.enable ? lighting.get().floatValue() : original;
    }

    public boolean shouldOverrideFog() {
        return false;
    }

    public boolean isFogClearMode() {
        return false;
    }

    public boolean isFogOverrideMode() {
        return false;
    }

    public float getFogStartMultiplier() {
        return fogStart.get().floatValue();
    }

    public float getFogEndMultiplier() {
        return fogEnd.get().floatValue();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.lastTheme = worldTheme.get();
        this.lastFoliageState = halloweenFoliage.get();
        this.lastWinterFoliageState = winterFoliage.get();
        this.lastSakuraFoliageState = sakuraFoliage.get();
        if (mc.worldRenderer != null && (isHalloween() || isWinter() || isSakura())) {
            mc.worldRenderer.reload();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.worldRenderer != null) {
            mc.worldRenderer.reload();
        }

        HalloweenThemeRenderer.getInstance().clear();
        WinterThemeRenderer.getInstance().clear();
        SakuraThemeRenderer.getInstance().clear();
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        String currentTheme = worldTheme.get();
        boolean currentHalloweenFoliage = halloweenFoliage.get();
        boolean currentWinterFoliage = winterFoliage.get();
        boolean currentSakuraFoliage = sakuraFoliage.get();
        boolean themeChanged = !currentTheme.equals(this.lastTheme);
        boolean halloweenFoliageChanged =
                currentTheme.equals("Хеллоуин") && currentHalloweenFoliage != this.lastFoliageState;
        boolean winterFoliageChanged =
                currentTheme.equals("Зима") && currentWinterFoliage != this.lastWinterFoliageState;
        boolean sakuraFoliageChanged =
                currentTheme.equals("Сакура")
                        && currentSakuraFoliage != this.lastSakuraFoliageState;
        if (themeChanged
                || halloweenFoliageChanged
                || winterFoliageChanged
                || sakuraFoliageChanged) {
            this.lastTheme = currentTheme;
            this.lastFoliageState = currentHalloweenFoliage;
            this.lastWinterFoliageState = currentWinterFoliage;
            this.lastSakuraFoliageState = currentSakuraFoliage;
            if (mc.worldRenderer != null) {
                mc.worldRenderer.reload();
            }
        }

        if (isHalloween()) {
            HalloweenThemeRenderer.getInstance().update();
        } else if (isWinter()) {
            WinterThemeRenderer.getInstance().update();
        } else if (isSakura()) {
            SakuraThemeRenderer.getInstance().update();
        }
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        if (mc.player != null && mc.world != null) {
            if (isHalloween()) {
                HalloweenThemeRenderer.getInstance().render(event);
            } else if (isWinter()) {
                WinterThemeRenderer.getInstance().render(event);
            } else if (isSakura()) {
                SakuraThemeRenderer.getInstance().render(event);
            }
        }
    }

    public static boolean isHalloween() {
        return isEnabled() && worldTheme.is("Хеллоуин");
    }

    public static boolean isHalloweenFoliage() {
        return isHalloween() && halloweenFoliage.get();
    }

    public static boolean isHalloweenInsects() {
        return isHalloween() && halloweenInsects.get();
    }

    public static boolean isInsectGlow() {
        return isHalloweenInsects() && insectGlow.get();
    }

    public static boolean isHalloweenLeafFall() {
        return isHalloween() && halloweenLeafFall.get();
    }

    public static boolean isHalloweenLeafPiles() {
        return isHalloweenLeafFall() && halloweenLeafPiles.get();
    }

    public static int getHalloweenLeafCount() {
        return halloweenLeafCount != null
                ? Math.max(5, Math.round(halloweenLeafCount.get().floatValue()))
                : 60;
    }

    public static float getHalloweenLeafSize() {
        return halloweenLeafSize != null
                ? Math.max(0.06F, halloweenLeafSize.get().floatValue())
                : 0.2F;
    }

    public static boolean isWinter() {
        return isEnabled() && worldTheme.is("Зима");
    }

    public static boolean isWinterFoliage() {
        return isWinter() && winterFoliage.get();
    }

    public static boolean isWinterSnow() {
        return isWinter() && winterSnow.get();
    }

    public static boolean isWinterSnowGlow() {
        return isWinterSnow() && winterSnowGlow.get();
    }

    public static boolean isWinterSnowPiles() {
        return isWinterSnow() && winterSnowPiles.get();
    }

    public static int getSnowflakeCount() {
        return winterSnowCount != null
                ? Math.max(10, Math.round(winterSnowCount.get().floatValue()))
                : 150;
    }

    public static float getSnowflakeSize() {
        return winterSnowSize != null ? Math.max(0.05F, winterSnowSize.get().floatValue()) : 0.26F;
    }

    public static float getSnowflakeSpeed() {
        return winterSnowSpeed != null ? Math.max(0.05F, winterSnowSpeed.get().floatValue()) : 1.0F;
    }

    public static int getWinterColor(BlockPos pos, int originalColor) {
        int x = pos != null ? pos.getX() : 0;
        int y = pos != null ? pos.getY() : 0;
        int z = pos != null ? pos.getZ() : 0;
        int hash = x * 374761393 + y * 668265263 + z * 1013904223;
        hash = (hash ^ hash >> 13) * 1274126177;
        float noise = (hash & 2147483647) % 1000 / 1000.0F;
        int r;
        int g;
        int b;
        if (noise < 0.5F) {
            float t = noise / 0.5F;
            r = (int) (236.0F + t * -22.0F);
            g = (int) (244.0F + t * -20.0F);
            b = (int) (252.0F + t * -14.0F);
        } else {
            float t = (noise - 0.5F) / 0.5F;
            r = (int) (214.0F + t * -20.0F);
            g = (int) (224.0F + t * -16.0F);
            b = (int) (238.0F + t * -14.0F);
        }

        if (originalColor != -1) {
            int origR = originalColor >> 16 & 0xFF;
            int origG = originalColor >> 8 & 0xFF;
            int origB = originalColor & 0xFF;
            float origLuminance = (0.299F * origR + 0.587F * origG + 0.114F * origB) / 255.0F;
            float factor = 0.82F + origLuminance * 0.35F;
            r = Math.min(255, (int) (r * factor));
            g = Math.min(255, (int) (g * factor));
            b = Math.min(255, (int) (b * factor));
        }

        return r << 16 | g << 8 | b;
    }

    public static int getHalloweenColor(BlockPos pos, int originalColor) {
        int x = pos != null ? pos.getX() : 0;
        int y = pos != null ? pos.getY() : 0;
        int z = pos != null ? pos.getZ() : 0;
        int hash = x * 374761393 + y * 668265263 + z * 1013904223;
        hash = (hash ^ hash >> 13) * 1274126177;
        float noise = (hash & 2147483647) % 1000 / 1000.0F;
        int r;
        int g;
        int b;
        if (noise < 0.5F) {
            float t = noise / 0.5F;
            r = (int) (185.0F + t * 33.0F);
            g = (int) (72.0F + t * 32.0F);
            b = (int) (16.0F + t * 8.0F);
        } else {
            float t = (noise - 0.5F) / 0.5F;
            r = (int) (218.0F + t * 17.0F);
            g = (int) (104.0F + t * 28.0F);
            b = (int) (24.0F + t * 10.0F);
        }

        if (originalColor != -1) {
            int origR = originalColor >> 16 & 0xFF;
            int origG = originalColor >> 8 & 0xFF;
            int origB = originalColor & 0xFF;
            float origLuminance = (0.299F * origR + 0.587F * origG + 0.114F * origB) / 255.0F;
            float factor = 0.85F + origLuminance * 0.3F;
            r = Math.min(255, (int) (r * factor));
            g = Math.min(255, (int) (g * factor));
            b = Math.min(255, (int) (b * factor));
        }

        return r << 16 | g << 8 | b;
    }

    public static boolean isSakura() {
        return isEnabled() && worldTheme.is("Сакура");
    }

    public static boolean isSakuraFoliage() {
        return isSakura() && sakuraFoliage.get();
    }

    public static boolean isSakuraTreePetals() {
        return isSakura() && sakuraTreePetals.get();
    }

    public static int getSakuraTreePetalCount() {
        return sakuraTreePetalCount != null
                ? Math.max(5, Math.round(sakuraTreePetalCount.get().floatValue()))
                : 45;
    }

    public static float getSakuraTreePetalSize() {
        return sakuraTreePetalSize != null
                ? Math.max(0.05F, sakuraTreePetalSize.get().floatValue())
                : 0.2F;
    }

    public static boolean isSakuraPetalPiles() {
        return isSakuraTreePetals() && sakuraPetalPiles.get();
    }

    public static boolean isSakuraBlizzard() {
        return isSakura() && sakuraBlizzard.get();
    }

    public static int getSakuraBlizzardCount() {
        return sakuraBlizzardCount != null
                ? Math.max(10, Math.round(sakuraBlizzardCount.get().floatValue()))
                : 120;
    }

    public static float getSakuraBlizzardSize() {
        return sakuraBlizzardSize != null
                ? Math.max(0.05F, sakuraBlizzardSize.get().floatValue())
                : 0.18F;
    }

    public static float getSakuraBlizzardSpeed() {
        return sakuraBlizzardSpeed != null
                ? Math.max(0.05F, sakuraBlizzardSpeed.get().floatValue())
                : 1.0F;
    }

    public static boolean isSakuraGlow() {
        return isSakura() && sakuraGlow.get();
    }

    public static int getSakuraColor(BlockPos pos, int originalColor) {
        int x = pos != null ? pos.getX() : 0;
        int y = pos != null ? pos.getY() : 0;
        int z = pos != null ? pos.getZ() : 0;
        int hash = x * 374761393 + y * 668265263 + z * 1013904223;
        hash = (hash ^ hash >> 13) * 1274126177;
        float noise = (hash & 2147483647) % 1000 / 1000.0F;
        int r;
        int g;
        int b;
        if (noise < 0.45F) {
            float t = noise / 0.45F;
            r = (int) (255.0F + t * 0.0F);
            g = (int) (195.0F + t * -25.0F);
            b = (int) (218.0F + t * -18.0F);
        } else {
            float t = (noise - 0.45F) / 0.55F;
            r = (int) (255.0F + t * -13.0F);
            g = (int) (170.0F + t * -50.0F);
            b = (int) (200.0F + t * -35.0F);
        }

        if (originalColor != -1) {
            int origR = originalColor >> 16 & 0xFF;
            int origG = originalColor >> 8 & 0xFF;
            int origB = originalColor & 0xFF;
            float origLuminance = (0.299F * origR + 0.587F * origG + 0.114F * origB) / 255.0F;
            float factor = 0.85F + origLuminance * 0.3F;
            r = Math.min(255, (int) (r * factor));
            g = Math.min(255, (int) (g * factor));
            b = Math.min(255, (int) (b * factor));
        }

        return r << 16 | g << 8 | b;
    }

    public int getFogColorValue() {
        return fogColorMode.is("Свой")
                ? fogColor.getRGB()
                : Renderer2D.ColorUtil.getMainColor(1, 255);
    }
}
