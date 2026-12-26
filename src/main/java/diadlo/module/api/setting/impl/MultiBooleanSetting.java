package diadlo.module.api.setting.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.setting.Setting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class MultiBooleanSetting extends Setting<List<BooleanSetting>> {
    public List<BooleanSetting> settings;
    public boolean opened;

    public MultiBooleanSetting(String name, BooleanSetting... settings) {
        this.name = name;
        this.settings = Arrays.asList(settings);
    }

    public MultiBooleanSetting(String name, Map<String, Boolean> defaults) {
        this.name = name;
        this.settings = new ArrayList<>();

        for (Entry<String, Boolean> entry : defaults.entrySet()) {
            this.settings.add(new BooleanSetting(entry.getKey(), entry.getValue()));
        }
    }

    public boolean get(String name) {
        for (BooleanSetting setting : this.settings) {
            if (setting.name.equals(name)) {
                return setting.get();
            }
        }

        return false;
    }

    public boolean is(String name) {
        return this.get(name);
    }

    public List<BooleanSetting> get() {
        return this.settings;
    }

    @Override
    public boolean isVisible() {
        return this.hidden == null || !this.hidden.get();
    }

    public MultiBooleanSetting hidden(Supplier<Boolean> hidden) {
        this.hidden = hidden;
        return this;
    }
}
