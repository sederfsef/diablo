package diadlo.engine.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import diadlo.engine.setting.BindSetting;
import diadlo.engine.setting.BooleanSetting;
import diadlo.engine.setting.ColorSetting;
import diadlo.engine.setting.ModeSetting;
import diadlo.engine.setting.MultiModeSetting;
import diadlo.engine.setting.Setting;
import diadlo.engine.setting.SliderSetting;
import diadlo.engine.setting.StringSetting;

public final class ConverterUtil {
    private ConverterUtil() {}

    public static Object a(Setting<?> setting) {
        return setting.c();
    }

    public static void a(Setting<?> setting, Object value) {
        if (setting instanceof BooleanSetting booleanSetting && value instanceof Boolean b) {
            booleanSetting.a(b);
        } else if (setting instanceof ModeSetting modeSetting && value instanceof String s) {
            modeSetting.a(s);
        } else if (setting instanceof StringSetting stringSetting && value instanceof String s) {
            stringSetting.a(s);
        } else if (setting instanceof SliderSetting sliderSetting && value instanceof Number n) {
            sliderSetting.a(n.floatValue());
        } else if (setting instanceof BindSetting bindSetting && value instanceof Number n) {
            bindSetting.a(n.intValue());
        } else if (setting instanceof ColorSetting colorSetting && value instanceof Number n) {
            colorSetting.a(n.intValue());
        } else if (setting instanceof MultiModeSetting multiModeSetting
                && value instanceof JsonObject obj) {
            for (String key : obj.keySet()) {
                BooleanSetting child = multiModeSetting.a(key);
                if (child != null) {
                    JsonElement el = obj.get(key);
                    if (el != null && el.isJsonPrimitive()) {
                        child.a(el.getAsBoolean());
                    }
                }
            }
        }
    }
}
