package diadlo.module.impl.combat.nightix.rotation;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;
import diadlo.module.impl.combat.nightix.recovery.RecordMethods;

public final class CustomRotationSettings {
    public static final List GROUPS;
    private static final Object definitions;
    private static final Object byId;
    private static Object currentGroup;

    private CustomRotationSettings() {}

    public static List definitions() {
        return (List) definitionsBody();
    }

    public static CustomRotationSettings.Def find(String id) {
        return (CustomRotationSettings.Def) findBody(id);
    }

    public static int count() {
        return countBody();
    }

    static {
        List groups =
                List.of(
                        "НАВЕДЕНИЕ",
                        "СКОРОСТЬ",
                        "ДЖИТТЕР",
                        "ПЕРЕЛЁТ",
                        "ПОСЛЕ УДАРА",
                        "ОСОБЫЕ",
                        "ТАЙМИНГИ",
                        "СИНХРОНИЗАЦИЯ",
                        "УСЛОВИЯ");
        GROUPS = groups;
        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList definitions2 = new ArrayList();
        definitions = definitions2;
        ClassInitialization.ensureInitialized(LinkedHashMap.class);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        byId = linkedHashMap;

        currentGroup = "";

        groupBody("НАВЕДЕНИЕ");

        String[] var28 = new String[4];

        var28[0] = "По весу";

        var28[1] = "По порядку";

        var28[2] = "Ближе к прицелу";

        var28[3] = "Случайно";
        addChoiceBody("pick", "Выбор точки", (Object) null, (byte) 0, var28);

        addSliderBody(
                "switchMs",
                "Менять точку каждые",
                "0 — не менять, пока не ударил",
                0.0F,
                3000.0F,
                50.0F,
                0.0F,
                "мс");

        addToggleBody("predict", "Предсказывать движение", "Целиться туда, где цель будет", false);

        addSliderBody(
                "predictTicks", "Предсказание вперёд", (Object) null, 0.0F, 6.0F, 0.5F, 2.0F, "т");

        addToggleBody("pingPredict", "Добавлять пинг к предсказанию", (Object) null, false);

        addSliderBody(
                "margin",
                "Отступ от края хитбокса",
                (Object) null,
                0.0F,
                0.15F,
                0.01F,
                0.02F,
                "бл");

        addToggleBody(
                "onlyVisible",
                "Только видимые точки",
                "За стеной берётся видимая точка набора",
                false);

        float var76 = -0.3F;

        addSliderBody(
                "headBias", "Сдвиг всех точек вверх", (Object) null, var76, 0.3F, 0.01F, 0.0F, "");

        float var84 = -0.4F;

        addSliderBody(
                "sideBias", "Сдвиг всех точек вбок", (Object) null, var84, 0.4F, 0.01F, 0.0F, "");

        addSliderBody(
                "spreadScale",
                "Множитель разброса",
                (Object) null,
                0.0F,
                300.0F,
                5.0F,
                100.0F,
                "%");

        addSliderBody(
                "respread",
                "Новый разброс каждые",
                "0 — при выборе точки",
                0.0F,
                40.0F,
                1.0F,
                0.0F,
                "т");

        addSliderBody(
                "lostError",
                "Цель ушла, если дальше",
                "Тогда наведение начинается заново",
                5.0F,
                60.0F,
                1.0F,
                18.0F,
                "°");

        groupBody("СКОРОСТЬ");

        addSliderBody(
                "timeScale",
                "Скорость кривой",
                "Как быстро проигрывается кривая",
                25.0F,
                300.0F,
                5.0F,
                100.0F,
                "%");

        addSliderBody(
                "timeRandom",
                "Разброс скорости кривой",
                (Object) null,
                0.0F,
                50.0F,
                1.0F,
                0.0F,
                "%");

        addSliderBody(
                "yawFactor",
                "Отставание по горизонтали",
                "Больше 100% — дальше от точки",
                10.0F,
                200.0F,
                5.0F,
                100.0F,
                "%");

        addSliderBody(
                "pitchFactor",
                "Отставание по вертикали",
                (Object) null,
                10.0F,
                200.0F,
                5.0F,
                100.0F,
                "%");

        addSliderBody(
                "maxYaw",
                "Макс. поворот по горизонтали",
                "0 — без ограничения",
                0.0F,
                180.0F,
                1.0F,
                0.0F,
                "°/т");

        addSliderBody(
                "maxPitch",
                "Макс. поворот по вертикали",
                "0 — без ограничения",
                0.0F,
                90.0F,
                1.0F,
                0.0F,
                "°/т");

        addSliderBody(
                "deadzone",
                "Мёртвая зона",
                "Мелкие шаги пропускаются",
                0.0F,
                5.0F,
                0.1F,
                0.0F,
                "°");

        addSliderBody(
                "snapClose",
                "Довести рывком, если ближе",
                (Object) null,
                0.0F,
                10.0F,
                0.1F,
                0.0F,
                "°");

        addSliderBody(
                "accel",
                "Ограничение ускорения",
                "0 — без ограничения",
                0.0F,
                60.0F,
                1.0F,
                0.0F,
                "°/т²");

        addToggleBody(
                "distanceSlow",
                "Медленнее на дистанции",
                "Дальше 3 блоков кривая растягивается",
                false);

        groupBody("ДЖИТТЕР");

        addToggleBody("jitter", "Джиттер", (Object) null, false);

        addSliderBody(
                "jitterYaw",
                "Амплитуда по горизонтали",
                (Object) null,
                0.0F,
                5.0F,
                0.1F,
                0.6F,
                "°");

        addSliderBody(
                "jitterPitch",
                "Амплитуда по вертикали",
                (Object) null,
                0.0F,
                5.0F,
                0.1F,
                0.4F,
                "°");

        addSliderBody(
                "jitterTicks",
                "Новая цель джиттера каждые",
                (Object) null,
                1.0F,
                20.0F,
                1.0F,
                3.0F,
                "т");

        String[] var224 = new String[3];

        var224[0] = "Синус";

        var224[1] = "Шум";

        var224[2] = "Рывки";
        addChoiceBody("jitterShape", "Форма", (Object) null, (byte) 1, var224);

        addSliderBody("jitterSmooth", "Плавность", (Object) null, 0.0F, 100.0F, 5.0F, 50.0F, "%");

        addToggleBody("jitterOnTarget", "Только когда навёлся", (Object) null, true);

        addSliderBody(
                "jitterHit",
                "Джиттер после удара",
                "Множитель на время после удара",
                0.0F,
                300.0F,
                10.0F,
                100.0F,
                "%");

        groupBody("ПЕРЕЛЁТ");

        addToggleBody("overshoot", "Случайный перелёт", "Сверх кривой, в момент удара", false);

        addSliderBody(
                "overshootChance", "Шанс перелёта", (Object) null, 0.0F, 100.0F, 1.0F, 35.0F, "%");

        addSliderBody(
                "overshootAmount",
                "Величина перелёта",
                (Object) null,
                0.0F,
                15.0F,
                0.5F,
                4.0F,
                "°");

        addSliderBody("overshootTicks", "Возврат за", (Object) null, 1.0F, 10.0F, 1.0F, 3.0F, "т");

        String[] var285 = new String[2];

        var285[0] = "Плавно";

        var285[1] = "Рывком";
        addChoiceBody("overshootReturn", "Возврат", (Object) null, (byte) 0, var285);

        groupBody("ПОСЛЕ УДАРА");

        String[] var296 = new String[4];

        var296[0] = "По кривой";

        var296[1] = "Держать";

        var296[2] = "Отвернуться";

        var296[3] = "К камере";
        addChoiceBody("afterHit", "После удара", (Object) null, (byte) 0, var296);

        String[] var310 = new String[5];

        var310[0] = "Случайно";

        var310[1] = "Влево";

        var310[2] = "Вправо";

        var310[3] = "Вверх";

        var310[4] = "Вниз";
        addChoiceBody("awaySide", "Куда отворачиваться", (Object) null, (byte) 0, var310);

        addSliderBody(
                "awayScale",
                "Сила отворота",
                "Множитель участка после удара",
                0.0F,
                300.0F,
                5.0F,
                100.0F,
                "%");

        addSliderBody("awayTilt", "Наклон отворота", (Object) null, 0.0F, 45.0F, 1.0F, 15.0F, "°");

        addSliderBody(
                "awayFixed", "Угол «Отвернуться»", (Object) null, 0.0F, 60.0F, 1.0F, 15.0F, "°");

        addSliderBody(
                "afterHitDelay",
                "Пауза перед отворотом",
                (Object) null,
                0.0F,
                10.0F,
                1.0F,
                0.0F,
                "т");

        String[] var358 = new String[3];

        var358[0] = "Как у точки";

        var358[1] = "Всегда";

        var358[2] = "Никогда";
        addChoiceBody("newPoint", "Новая точка после удара", (Object) null, (byte) 0, var358);

        addToggleBody(
                "restartAfterHit",
                "Наводиться заново после удара",
                "Кривая с начала, от текущего взгляда",
                false);

        groupBody("ОСОБЫЕ");

        addToggleBody("spin", "Оборот 360°", "Иногда после удара", false);

        addSliderBody(
                "spinChance", "Шанс оборота", "На каждый удар", 0.0F, 100.0F, 1.0F, 12.0F, "%");

        addSliderBody(
                "spinTicks", "Длительность оборота", (Object) null, 4.0F, 30.0F, 1.0F, 10.0F, "т");

        String[] var395 = new String[3];

        var395[0] = "Случайно";

        var395[1] = "Влево";

        var395[2] = "Вправо";
        addChoiceBody("spinDir", "Направление оборота", (Object) null, (byte) 0, var395);

        addToggleBody("lookDown", "Взгляд вниз", "Иногда после удара", false);

        addSliderBody(
                "lookDownChance",
                "Шанс взгляда вниз",
                (Object) null,
                0.0F,
                100.0F,
                1.0F,
                10.0F,
                "%");

        addSliderBody(
                "lookDownPitch", "Насколько вниз", (Object) null, 20.0F, 90.0F, 1.0F, 60.0F, "°");

        addSliderBody(
                "lookDownTicks",
                "Длительность взгляда вниз",
                (Object) null,
                2.0F,
                20.0F,
                1.0F,
                5.0F,
                "т");

        addToggleBody("lookAside", "Взгляд в сторону", "Иногда после удара", false);

        addSliderBody(
                "lookAsideChance",
                "Шанс взгляда в сторону",
                (Object) null,
                0.0F,
                100.0F,
                1.0F,
                8.0F,
                "%");

        addSliderBody(
                "lookAsideAngle",
                "Насколько в сторону",
                (Object) null,
                10.0F,
                90.0F,
                1.0F,
                35.0F,
                "°");

        addSliderBody(
                "lookAsideTicks",
                "Длительность взгляда в сторону",
                (Object) null,
                2.0F,
                20.0F,
                1.0F,
                5.0F,
                "т");

        addToggleBody("tremor", "Тремор", "Мелкая дрожь каждый тик", false);

        addSliderBody("tremorAmount", "Сила тремора", (Object) null, 0.0F, 1.0F, 0.05F, 0.15F, "°");

        addToggleBody("drift", "Дрейф", "Медленное плавание прицела", false);

        addSliderBody("driftAmount", "Сила дрейфа", (Object) null, 0.0F, 3.0F, 0.1F, 0.8F, "°");

        addSliderBody(
                "driftSpeed", "Скорость дрейфа", (Object) null, 1.0F, 100.0F, 1.0F, 20.0F, "%");

        groupBody("ТАЙМИНГИ");

        addSliderBody(
                "reaction",
                "Реакция на новую цель",
                "Тиков до начала наведения",
                0.0F,
                20.0F,
                1.0F,
                0.0F,
                "т");

        addSliderBody(
                "reactionRandom", "Разброс реакции", (Object) null, 0.0F, 10.0F, 1.0F, 0.0F, "т");

        addToggleBody(
                "waitCurve",
                "Бить только на отметке удара",
                "Иначе Aura бьёт, как только попала",
                true);

        addSliderBody(
                "hitWindow",
                "Окно удара",
                "0 — без ограничения; потом наведение заново",
                0.0F,
                20.0F,
                1.0F,
                0.0F,
                "т");

        addSliderBody(
                "firstHitDelay",
                "Первый удар не раньше",
                (Object) null,
                0.0F,
                20.0F,
                1.0F,
                0.0F,
                "т");

        addSliderBody(
                "killPause", "Пауза после убийства", (Object) null, 0.0F, 40.0F, 1.0F, 0.0F, "т");

        groupBody("СИНХРОНИЗАЦИЯ");

        addToggleBody("gcd", "Целые шаги мыши (GCD)", (Object) null, true);

        float var543 = -90.0F;

        float var546 = -90.0F;

        addSliderBody(
                "pitchUp", "Предел взгляда вверх", (Object) null, var543, 0.0F, 1.0F, var546, "°");

        addSliderBody(
                "pitchDown", "Предел взгляда вниз", (Object) null, 0.0F, 90.0F, 1.0F, 90.0F, "°");

        addToggleBody("resetOnSwitch", "Сброс при смене цели", "Иначе кривая продолжается", true);

        addSliderBody(
                "keepClose",
                "Без реакции, если новая цель ближе",
                (Object) null,
                0.0F,
                30.0F,
                1.0F,
                0.0F,
                "°");

        groupBody("УСЛОВИЯ");

        addSliderBody(
                "fov",
                "Поле зрения",
                "Цель дальше от прицела — не поворачивать",
                10.0F,
                360.0F,
                5.0F,
                360.0F,
                "°");

        addToggleBody("onlyLmb", "Только с зажатой ЛКМ", (Object) null, false);

        addToggleBody("onlyWeapon", "Только с оружием в руке", (Object) null, false);

        addToggleBody("pauseEating", "Пауза во время еды", (Object) null, false);

        addToggleBody("pauseScreen", "Пауза в открытом меню", (Object) null, false);

        addToggleBody("pauseWater", "Пауза в воде", (Object) null, false);

        addToggleBody("pauseElytra", "Пауза на элитрах", (Object) null, false);
    }

    public static int countBody() {
        return ((List) definitions).size();
    }

    public static Object definitionsBody() {
        return Collections.unmodifiableList((List) definitions);
    }

    public static Object findBody(Object id) {
        Object var12 = ((Map) byId).get(id);
        return (CustomRotationSettings.Def) var12;
    }

    public static void addToggleBody(Object id, Object label, Object hint, boolean defaultValue) {
        boolean var13 = defaultValue;
        ClassInitialization.ensureInitialized(CustomRotationSettings.Def.class);
        Object currentGroup2 = currentGroup;
        CustomRotationSettings.Kind toggle = CustomRotationSettings.Kind.TOGGLE;

        float var22;
        if (var13) {
            var22 = 1.0F;
        } else {
            var22 = 0.0F;
        }

        registerBody(
                new CustomRotationSettings.Def(
                        (String) id,
                        (String) currentGroup2,
                        (String) label,
                        (String) hint,
                        toggle,
                        0.0F,
                        1.0F,
                        1.0F,
                        var22,
                        "",
                        (String[]) ((Object) null)));
    }

    public static void addSliderBody(
            Object id,
            Object label,
            Object hint,
            float minimum,
            float maximum,
            float step,
            float defaultValue,
            Object unit) {
        ClassInitialization.ensureInitialized(CustomRotationSettings.Def.class);
        Object currentGroup2 = currentGroup;
        CustomRotationSettings.Kind slider = CustomRotationSettings.Kind.SLIDER;

        registerBody(
                new CustomRotationSettings.Def(
                        (String) id,
                        (String) currentGroup2,
                        (String) label,
                        (String) hint,
                        slider,
                        minimum,
                        maximum,
                        step,
                        defaultValue,
                        (String) unit,
                        (String[]) ((Object) null)));
    }

    public static void groupBody(Object group) {
        currentGroup = group;
    }

    public static void addChoiceBody(
            Object id, Object label, Object hint, int defaultIndex, Object options) {
        try {
            ClassInitialization.ensureInitialized(CustomRotationSettings.Def.class);
            Object currentGroup2 = currentGroup;
            CustomRotationSettings.Kind choice = CustomRotationSettings.Kind.CHOICE;

            float var25 = Array.getLength(options) - 1;

            float var27 = defaultIndex;

            registerBody(
                    new CustomRotationSettings.Def(
                            (String) id,
                            (String) currentGroup2,
                            (String) label,
                            (String) hint,
                            choice,
                            0.0F,
                            var25,
                            1.0F,
                            var27,
                            "",
                            (String[]) options));
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void registerBody(Object definition) {
        ((List) definitions).add(definition);
        Object byId2 = byId;
        Object var13 = CustomRotationSettings.Def.$vm$961b4c4ac490a494(definition);
        ((Map) byId2).put(var13, definition);
    }

    public record Def(
            String id,
            String group,
            String label,
            String hint,
            CustomRotationSettings.Kind kind,
            float min,
            float max,
            float step,
            float def,
            String unit,
            String[] options) {
        public Def(
                String id,
                String group,
                String label,
                String hint,
                CustomRotationSettings.Kind kind,
                float min,
                float max,
                float step,
                float def,
                String unit,
                String[] options) {
            this.id = id;
            this.group = group;
            this.label = label;
            this.hint = hint;
            this.kind = kind;
            this.min = min;
            this.max = max;
            this.step = step;
            this.def = def;
            this.unit = unit;
            this.options = options;
        }

        public float clamp(float value) {
            return clampBody(this, value);
        }

        public String format(float value) {
            return (String) formatBody(this, value);
        }

        @Override
        public final String toString() {
            return (String) toStringBody(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeBody(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsBody(this, other);
        }

        public String id() {
            return (String) $vm$961b4c4ac490a494(this);
        }

        public String group() {
            return (String) groupBody(this);
        }

        public String label() {
            return (String) labelBody(this);
        }

        public String hint() {
            return (String) hintBody(this);
        }

        public CustomRotationSettings.Kind kind() {
            return (CustomRotationSettings.Kind) kindBody(this);
        }

        public float min() {
            return minBody(this);
        }

        public float max() {
            return maxBody(this);
        }

        public float step() {
            return stepBody(this);
        }

        public float def() {
            return defBody(this);
        }

        public String unit() {
            return (String) unitBody(this);
        }

        public String[] options() {
            return (String[]) optionsBody(this);
        }

        // $VF: synthetic method
        private static String recordToString(CustomRotationSettings.Def definition) {
            return RecordMethods.toString(
                    definition,
                    CustomRotationSettings.Def.class,
                    "id;group;label;hint;kind;min;max;step;def;unit;options",
                    "1:id\n1:group\n1:label\n1:hint\n1:kind\n1:min\n1:max\n1:step\n1:def\n1:unit\n1:options");
        }

        // $VF: synthetic method
        private static int recordHashCode(CustomRotationSettings.Def definition) {
            return RecordMethods.hashCode(
                    definition,
                    CustomRotationSettings.Def.class,
                    "id;group;label;hint;kind;min;max;step;def;unit;options",
                    "1:id\n1:group\n1:label\n1:hint\n1:kind\n1:min\n1:max\n1:step\n1:def\n1:unit\n1:options");
        }

        // $VF: synthetic method
        private static boolean recordEquals(CustomRotationSettings.Def definition, Object other) {
            return RecordMethods.equals(
                    definition,
                    other,
                    CustomRotationSettings.Def.class,
                    "id;group;label;hint;kind;min;max;step;def;unit;options",
                    "1:id\n1:group\n1:label\n1:hint\n1:kind\n1:min\n1:max\n1:step\n1:def\n1:unit\n1:options");
        }

        public static float clampBody(Object instance, float value) {
            try {
                if (!Float.isFinite(value)) {
                    return ((CustomRotationSettings.Def) instance).def;
                } else {
                    CustomRotationSettings.Kind kind = ((CustomRotationSettings.Def) instance).kind;
                    CustomRotationSettings.Kind toggle = CustomRotationSettings.Kind.TOGGLE;
                    if (kind == toggle) {
                        int var18 =
                                value != 0.5F
                                        ? (!Float.isNaN(value) && !Float.isNaN(0.5F)
                                                ? Float.compare(value, 0.5F)
                                                : -1)
                                        : 0;
                        float var19;
                        if (var18 >= 0) {
                            var19 = 1.0F;
                        } else {
                            var19 = 0.0F;
                        }

                        return var19;
                    } else {
                        CustomRotationSettings.Kind kind2 =
                                ((CustomRotationSettings.Def) instance).kind;
                        CustomRotationSettings.Kind choice = CustomRotationSettings.Kind.CHOICE;
                        if (kind2 == choice) {
                            int var26 =
                                    Array.getLength(((CustomRotationSettings.Def) instance).options)
                                            - 1;
                            int var27 = Math.round(value);
                            int var28 = Math.min(var26, var27);

                            return Math.max((byte) 0, var28);
                        } else {
                            float min = ((CustomRotationSettings.Def) instance).min;

                            float var33 =
                                    Math.min(((CustomRotationSettings.Def) instance).max, value);
                            float var34 = Math.max(min, var33);
                            float step = ((CustomRotationSettings.Def) instance).step;

                            int var37 =
                                    step != 0.0F
                                            ? (!Float.isNaN(step) && !Float.isNaN(0.0F)
                                                    ? Float.compare(step, 0.0F)
                                                    : -1)
                                            : 0;
                            if (var37 > 0) {
                                float step2 = ((CustomRotationSettings.Def) instance).step;

                                float var41 = Math.round(var34 / step2);
                                float step3 = ((CustomRotationSettings.Def) instance).step;
                                var34 = var41 * step3;
                            }

                            return var34;
                        }
                    }
                }
            } catch (Throwable recoveredFailure) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
            }
        }

        public static float defBody(Object instance) {
            return ((CustomRotationSettings.Def) instance).def;
        }

        public static boolean equalsBody(Object instance, Object other) {
            return recordEquals((CustomRotationSettings.Def) instance, other);
        }

        public static Object formatBody(Object instance, float value) {
            try {
                int var14 = ((CustomRotationSettings.Def) instance).kind.ordinal();
                Object var20;
                switch (var14) {
                    case 0:
                        int var19 =
                                value != 0.5F
                                        ? (!Float.isNaN(value) && !Float.isNaN(0.5F)
                                                ? Float.compare(value, 0.5F)
                                                : -1)
                                        : 0;
                        if (var19 >= 0) {
                            var20 = "вкл";
                        } else {
                            var20 = "выкл";
                        }
                        break;
                    case 1:
                        float clampResult = clampBody(instance, value);
                        float step = ((CustomRotationSettings.Def) instance).step;

                        int var27 =
                                step != 1.0F
                                        ? (!Float.isNaN(step) && !Float.isNaN(1.0F)
                                                ? Float.compare(step, 1.0F)
                                                : -1)
                                        : 0;
                        if (var27 >= 0) {
                            var20 = String.valueOf(Math.round(clampResult));
                        } else {
                            float step2 = ((CustomRotationSettings.Def) instance).step;

                            int var31 =
                                    step2 != 0.1F
                                            ? (!Float.isNaN(step2) && !Float.isNaN(0.1F)
                                                    ? Float.compare(step2, 0.1F)
                                                    : -1)
                                            : 0;
                            if (var31 >= 0) {
                                Locale root = Locale.ROOT;

                                Object[] var35 = new Object[1];

                                Float var37 = clampResult;
                                var35[0] = var37;
                                var20 = String.format(root, "%.1f", var35);
                            } else {
                                Locale root2 = Locale.ROOT;

                                Object[] var41 = new Object[1];

                                Float var43 = clampResult;
                                var41[0] = var43;
                                var20 = String.format(root2, "%.2f", var41);
                            }
                        }

                        if (!((CustomRotationSettings.Def) instance).unit.isEmpty()) {
                            String unit = ((CustomRotationSettings.Def) instance).unit;

                            var20 = Concatenation.join(var20, " ", unit);
                        }
                        break;
                    case 2:
                        String[] options = ((CustomRotationSettings.Def) instance).options;

                        int clampResult2 = (int) clampBody(instance, value);
                        var20 = options[clampResult2];
                        break;
                    default:
                        ClassInitialization.ensureInitialized(MatchException.class);

                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                (Throwable)
                                        new MatchException(
                                                (String) ((Object) null),
                                                (Throwable) ((Object) null)));
                }

                return var20;
            } catch (Throwable recoveredFailure) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
            }
        }

        public static Object groupBody(Object instance) {
            return ((CustomRotationSettings.Def) instance).group;
        }

        public static int hashCodeBody(Object instance) {
            return recordHashCode((CustomRotationSettings.Def) instance);
        }

        public static Object hintBody(Object instance) {
            return ((CustomRotationSettings.Def) instance).hint;
        }

        public static Object $vm$961b4c4ac490a494(Object var0) {
            return ((CustomRotationSettings.Def) var0).id;
        }

        public static Object kindBody(Object instance) {
            return ((CustomRotationSettings.Def) instance).kind;
        }

        public static Object labelBody(Object instance) {
            return ((CustomRotationSettings.Def) instance).label;
        }

        public static float maxBody(Object instance) {
            return ((CustomRotationSettings.Def) instance).max;
        }

        public static float minBody(Object instance) {
            return ((CustomRotationSettings.Def) instance).min;
        }

        public static Object optionsBody(Object instance) {
            return ((CustomRotationSettings.Def) instance).options;
        }

        public static float stepBody(Object instance) {
            return ((CustomRotationSettings.Def) instance).step;
        }

        public static Object toStringBody(Object instance) {
            return recordToString((CustomRotationSettings.Def) instance);
        }

        public static Object unitBody(Object instance) {
            return ((CustomRotationSettings.Def) instance).unit;
        }
    }

    public static enum Kind {
        TOGGLE,
        SLIDER,
        CHOICE;

        public static Object $vm$6130bf5d8b6d5c39(Object var0) {
            Enum var12 = Enum.valueOf(CustomRotationSettings.Kind.class, (String) var0);
            return (CustomRotationSettings.Kind) var12;
        }

        public static Object $vm$37e9fc16e43d181d() {
            return (CustomRotationSettings.Kind[]) ((Object) values().clone());
        }

        public static Object $vm$4251b8d904bfc74e() {
            CustomRotationSettings.Kind[] var10 = new CustomRotationSettings.Kind[3];

            CustomRotationSettings.Kind toggle = TOGGLE;
            var10[0] = toggle;

            CustomRotationSettings.Kind slider = SLIDER;
            var10[1] = slider;

            CustomRotationSettings.Kind choice = CHOICE;
            var10[2] = choice;
            return var10;
        }
    }
}
