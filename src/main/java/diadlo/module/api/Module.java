package diadlo.module.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

import diadlo.Diadlo;
import diadlo.event.EventManager;
import diadlo.managers.impl.notificationmanager.NotificationManager;
import diadlo.module.Theme;
import diadlo.module.api.setting.Config;
import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ListSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.RangeSliderSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.api.setting.impl.StringSetting;
import diadlo.module.api.setting.impl.ThemeSetting;
import diadlo.ui.Interface.elements.impl.NotificationRender;
import diadlo.ui.gui.animate.AnimationUtil;
import diadlo.ui.gui.setting.ColorSetting;
import diadlo.utils.render.font.Fonts;
import diadlo.utils.render.math.animation.Animation;
import diadlo.utils.render.math.animation.Translate;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.math.animation.impl.EaseInOutQuad;
import diadlo.utils.render.utils.ClientSound;
import diadlo.utils.render.utils.KeyUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class Module extends Config {
    public IModule module = this.getClass().getAnnotation(IModule.class);
    public static MinecraftClient mc = MinecraftClient.getInstance();
    public String name;
    public int bind;
    public boolean enable;
    public boolean defaultEnabled = false;
    public boolean open = false;
    public Category category;
    public String displayName;
    public String description;
    public boolean binding;
    public boolean isRender = true;
    private boolean favorite = false;
    private boolean keybindvisible = true;
    private Module.ToggleMode toggleMode = Module.ToggleMode.TOGGLE;
    private final AnimationUtil guiAnimation = new AnimationUtil(0.0F, 8.0F);
    public boolean hiddenFromGui = false;
    public Translate a = new Translate(0.0F, 0.0F);
    public Animation2 animation = new Animation2();
    public Animation animation1 = new EaseInOutQuad(300, 1.0);
    public Animation animation2 = new EaseInOutQuad(300, 1.0);
    public final Animation2 mAnim = new Animation2();
    public Animation animation3 = new EaseInOutQuad(300, 1.0);
    public Animation animation4 = new EaseInOutQuad(300, 1.0);
    public final Animation2 textScaleAnim = new Animation2();
    public final Animation2 settingsIconHoverAnim = new Animation2();

    public Module() {
        if (this.module == null) {
            this.name = this.getClass().getSimpleName();
            this.category = Category.MISC;
            this.bind = -1;
            this.enable = false;
            this.description = "";
            this.displayName = this.name;
        } else {
            this.name = this.module.name();
            this.category = this.module.category();
            if (this.module.bind() == 0) {
                this.bind = -1;
            } else {
                this.bind = this.module.bind();
            }

            this.enable = false;
            this.description = this.module.description();
            this.displayName = this.name;
        }
    }

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
        this.enable = false;
        this.displayName = name;
        this.description = "";
        this.bind = -1;
    }

    public void onEnable() {
        try {
            EventManager.register(this);
        } catch (Exception var2) {
            var2.printStackTrace();
            this.enable = false;
            return;
        }

        ClientSound.playModuleToggle(true);
        this.mAnim.run(1.0, 0.24F, Easings.QUART_OUT);
    }

    public void onDisable() {
        EventManager.unregister(this);
        ClientSound.playModuleToggle(false);
        this.mAnim.run(0.0, 0.24F, Easings.QUART_OUT);
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public boolean isEnable() {
        return this.enable;
    }

    public void toggle() {
        this.enable = !this.enable;
        String catIcon = this.category != null ? this.category.getGuiIcon() : "\ue002";
        if (this.enable) {
            this.onEnable();
            if (NotificationRender.module.get()) {
                NotificationManager.addNotification(
                        Fonts.stal_icons, catIcon, this.name + " включен", -1);
            }
        } else {
            this.onDisable();
            if (NotificationRender.module.get()) {
                NotificationManager.addNotification(
                        Fonts.stal_icons, catIcon, this.name + " выключен", -1);
            }
        }

        if (Diadlo.get.configManager != null) {
            Diadlo.get.configManager.autoSave();
        }
    }

    public String bindLabel() {
        return KeyUtil.getKey(this.bind);
    }

    public JsonObject save() {
        JsonObject object = new JsonObject();
        if (this.enable) {
            object.addProperty("enable", this.enable);
        }

        if (this.bind != 0) {
            object.addProperty("keyIndex", this.bind);
        }

        JsonObject propertiesObject = new JsonObject();
        Map<String, Integer> nameCounts = new HashMap<>();

        for (Setting set : this.getSettings()) {
            String key = uniqueKey(nameCounts, set.name);
            if (set instanceof BooleanSetting) {
                propertiesObject.addProperty(key, ((BooleanSetting) set).get());
            } else if (set instanceof ModeSetting) {
                propertiesObject.addProperty(key, ((ModeSetting) set).currentMode);
            } else if (set instanceof SliderSetting) {
                propertiesObject.addProperty(key, ((SliderSetting) set).current);
            } else if (set instanceof RangeSliderSetting) {
                JsonObject rangeObject = new JsonObject();
                rangeObject.addProperty("from", ((RangeSliderSetting) set).valueFrom);
                rangeObject.addProperty("to", ((RangeSliderSetting) set).valueTo);
                propertiesObject.add(key, rangeObject);
            } else if (set instanceof BindSettings bs) {
                propertiesObject.addProperty(key, bs.key);
            } else if (set instanceof StringSetting) {
                propertiesObject.addProperty(key, ((StringSetting) set).input);
            } else if (set instanceof HueSetting hue) {
                JsonObject hueObject = new JsonObject();
                hueObject.addProperty("h", hue.current);
                hueObject.addProperty("s", hue.saturation);
                hueObject.addProperty("b", hue.brightness);
                hueObject.addProperty("a", hue.alpha);
                propertiesObject.add(key, hueObject);
            } else if (set instanceof MultiBooleanSetting) {
                JsonObject multiBoolObject = new JsonObject();

                for (BooleanSetting boolSetting : ((MultiBooleanSetting) set).settings) {
                    multiBoolObject.addProperty(boolSetting.name, boolSetting.get());
                }

                propertiesObject.add(key, multiBoolObject);
            } else if (!(set instanceof ListSetting)) {
                if (set instanceof ThemeSetting) {
                    propertiesObject.addProperty(key, ((ThemeSetting) set).get().name());
                } else if (set instanceof ColorSetting cs) {
                    propertiesObject.addProperty(key, cs.get());
                }
            } else {
                StringBuilder sb = new StringBuilder();

                for (int i = 0; i < ((ListSetting) set).selected.size(); i++) {
                    sb.append(((ListSetting) set).selected.get(i));
                    if (i < ((ListSetting) set).selected.size() - 1) {
                        sb.append(",");
                    }
                }

                propertiesObject.addProperty(key, sb.toString());
            }
        }

        object.add("Settings", propertiesObject);
        return object;
    }

    private static String uniqueKey(Map<String, Integer> counts, String name) {
        int count = counts.getOrDefault(name, 0) + 1;
        counts.put(name, count);
        return count == 1 ? name : name + "#" + count;
    }

    public void load(JsonObject object) {
        if (object != null) {
            boolean desiredState = object.has("enable") && object.get("enable").getAsBoolean();

            if (object.has("keyIndex")) {
                this.bind = object.get("keyIndex").getAsInt();
            }

            Map<String, Integer> loadNameCounts = new HashMap<>();

            for (Setting set : this.getSettings()) {
                JsonObject propertiesObject = object.getAsJsonObject("Settings");
                if (set != null && propertiesObject != null) {
                    String key = uniqueKey(loadNameCounts, set.name);
                    if (propertiesObject.has(key)) {
                        try {
                            if (set instanceof BooleanSetting) {
                                ((BooleanSetting) set)
                                        .set(propertiesObject.get(key).getAsBoolean());
                            } else if (set instanceof ModeSetting) {
                                ((ModeSetting) set).set(propertiesObject.get(key).getAsString());
                            } else if (set instanceof SliderSetting) {
                                ((SliderSetting) set).set(propertiesObject.get(key).getAsDouble());
                            } else if (set instanceof RangeSliderSetting) {
                                if (propertiesObject.get(key).isJsonObject()) {
                                    JsonObject rangeObject = propertiesObject.getAsJsonObject(key);
                                    RangeSliderSetting range = (RangeSliderSetting) set;
                                    if (rangeObject.has("from")) {
                                        range.setFrom(rangeObject.get("from").getAsDouble());
                                    }

                                    if (rangeObject.has("to")) {
                                        range.setTo(rangeObject.get("to").getAsDouble());
                                    }
                                }
                            } else if (set instanceof BindSettings bs) {
                                if (propertiesObject.get(key).isJsonObject()) {
                                    JsonObject bindObject = propertiesObject.getAsJsonObject(key);
                                    bs.key =
                                            bindObject.has("k")
                                                    ? bindObject.get("k").getAsInt()
                                                    : -1;
                                } else {
                                    bs.key = propertiesObject.get(key).getAsInt();
                                }
                            } else if (set instanceof StringSetting) {
                                ((StringSetting) set).input =
                                        propertiesObject.get(key).getAsString();
                            } else if (set instanceof HueSetting hue) {
                                JsonElement hueElement = propertiesObject.get(key);
                                if (hueElement.isJsonObject()) {
                                    JsonObject hueObject = hueElement.getAsJsonObject();
                                    if (hueObject.has("h")) {
                                        hue.current = hueObject.get("h").getAsFloat();
                                    }

                                    if (hueObject.has("s")) {
                                        hue.saturation = hueObject.get("s").getAsFloat();
                                    }

                                    if (hueObject.has("b")) {
                                        hue.brightness = hueObject.get("b").getAsFloat();
                                    }

                                    if (hueObject.has("a")) {
                                        hue.alpha = hueObject.get("a").getAsFloat();
                                    }
                                } else {
                                    hue.current = hueElement.getAsFloat();
                                }
                            } else if (set instanceof MultiBooleanSetting) {
                                if (propertiesObject.get(key).isJsonObject()) {
                                    JsonObject multiBoolObject =
                                            propertiesObject.getAsJsonObject(key);

                                    for (BooleanSetting boolSetting :
                                            ((MultiBooleanSetting) set).settings) {
                                        if (multiBoolObject.has(boolSetting.name)) {
                                            boolSetting.set(
                                                    multiBoolObject
                                                            .get(boolSetting.name)
                                                            .getAsBoolean());
                                        }
                                    }
                                }
                            } else if (set instanceof ListSetting) {
                                String value = propertiesObject.get(key).getAsString();
                                if (!value.isEmpty()) {
                                    String[] split = value.split(",");
                                    ((ListSetting) set).selected = new ArrayList<>();

                                    for (String s : split) {
                                        if (((ListSetting) set).list.contains(s)) {
                                            ((ListSetting) set).selected.add(s);
                                        }
                                    }
                                }
                            } else if (set instanceof ThemeSetting) {
                                try {
                                    Theme theme =
                                            Theme.valueOf(propertiesObject.get(key).getAsString());
                                    ((ThemeSetting) set).set(theme);
                                } catch (IllegalArgumentException var16) {
                                }
                            } else if (set instanceof ColorSetting cs) {
                                cs.set(propertiesObject.get(key).getAsInt());
                            }
                        } catch (Exception var17) {
                        }
                    }
                }
            }
            this.setState(desiredState);
        }
    }

    public int getBind() {
        return this.bind;
    }

    public void setState(boolean enable) {
        if (this.enable == enable) return;
        this.enable = enable;
        if (enable) {
            this.onEnable();
        } else {
            this.onDisable();
        }
    }

    public void setEnable(boolean enable) { this.setState(enable); }

    public boolean isState() {
        return this.enable;
    }

    public String getName() {
        return this.name != null ? this.name : this.displayName;
    }

    public String getDescription() {
        return this.description != null ? this.description : "";
    }

    public Category getCategory() {
        return this.category;
    }

    public void setBind(int bind) {
        this.bind = bind;
    }

    public boolean isFavorite() {
        return this.favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public boolean isKeybindvisible() {
        return this.keybindvisible;
    }

    public void setKeybindvisible(boolean keybindvisible) {
        this.keybindvisible = keybindvisible;
    }

    public Module.ToggleMode getToggleMode() {
        return this.toggleMode;
    }

    public void setToggleMode(Module.ToggleMode toggleMode) {
        this.toggleMode = toggleMode;
    }

    public AnimationUtil getAnimation() {
        return this.guiAnimation;
    }

    public boolean isPremium() {
        return false;
    }

    public static enum ToggleMode {
        TOGGLE,
        HOLD;
    }
}
