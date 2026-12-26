package diadlo.engine.core;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import diadlo.engine.render.AnimationUtil;
import diadlo.engine.setting.BindSetting;
import diadlo.engine.setting.BooleanSetting;
import diadlo.engine.setting.ModeSetting;
import diadlo.engine.setting.MultiModeSetting;
import diadlo.engine.setting.Setting;
import diadlo.engine.setting.SliderSetting;
import diadlo.engine.ui.element.Element_2;
import diadlo.module.api.IModule;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.utils.render.utils.ClientSound;

import java.util.ArrayList;
import java.util.List;

public class Module extends diadlo.module.api.Module {
    private boolean k;
    private boolean l;
    private boolean m;
    private final List<Element_2<?>> b = new ArrayList<>();
    private final List<Setting<?>> c = new ObjectArrayList();
    private final AnimationUtil d = new AnimationUtil();
    private final AnimationUtil e = new AnimationUtil();
    private final AnimationUtil f = new AnimationUtil();
    private final AnimationUtil g = new AnimationUtil();
    private final String h;
    private final String i;
    private final Category j;
    private int n = -1;

    public Module() {
        ModuleRegister reg = this.getClass().getAnnotation(ModuleRegister.class);
        if (reg != null) {
            this.h = reg.a();
            this.i = reg.b();
            this.name = reg.a();
            this.displayName = reg.a();
            this.description = reg.b();
            switch (reg.c()) {
                case Combat:
                    this.category = diadlo.module.api.Category.COMBAT;
                    this.j = Category.Combat;
                    break;
                case Movement:
                    this.category = diadlo.module.api.Category.MOVEMENT;
                    this.j = Category.Movement;
                    break;
                case Render:
                    this.category = diadlo.module.api.Category.VISUALS;
                    this.j = Category.Render;
                    break;
                case Player:
                    this.category = diadlo.module.api.Category.PLAYER;
                    this.j = Category.Player;
                    break;
                case Misc:
                default:
                    this.category = diadlo.module.api.Category.MISC;
                    this.j = Category.Misc;
            }
        } else {
            IModule im = this.getClass().getAnnotation(IModule.class);
            if (im != null) {
                this.h = im.name();
                this.i = im.description();
                this.name = im.name();
                this.displayName = im.name();
                this.description = im.description();
                this.category = im.category();
            } else {
                this.h = this.getClass().getSimpleName();
                this.i = "";
                this.name = this.getClass().getSimpleName();
                this.displayName = this.name;
                this.description = "";
                this.category = diadlo.module.api.Category.MISC;
            }

            this.j = Category.Misc;
        }
    }

    public final void a() {
        this.a(!this.k);
    }

    public final void a(boolean newState) {
        if (this.k != newState) {
            this.k = newState;
            this.enable = newState;
            if (this.k) {
                this.b();
            } else {
                this.c();
            }

            ClientSound.playModuleToggle(this.k);
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.a(true);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.a(false);
    }

    public void b() {
        EventManager.a(this);
    }

    public void c() {
        EventManager.b(this);
    }

    @Override
    public void setState(boolean enable) {
        this.k = enable;
        this.enable = enable;
        super.setState(enable);
    }

    @Override
    public void setEnable(boolean enable) {
        this.k = enable;
        this.enable = enable;
        super.setEnable(enable);
    }

    @Override
    public boolean isEnable() {
        return this.enable && this.k;
    }

    public String j() {
        return this.h;
    }

    public String k() {
        return this.i;
    }

    public Category l() {
        return this.j;
    }

    public boolean m() {
        return this.k && this.enable;
    }

    public int p() {
        return this.n;
    }

    public void a(int key) {
        this.n = key;
    }

    public AnimationUtil f() {
        return this.d;
    }

    public AnimationUtil g() {
        return this.e;
    }

    public AnimationUtil h() {
        return this.f;
    }

    public AnimationUtil i() {
        return this.g;
    }

    public List<Element_2<?>> d() {
        return this.b;
    }

    public List<Setting<?>> e() {
        return this.c;
    }

    public final void a(Setting<?>... settings) {
        for (Setting<?> setting : settings) {
            this.c.add(setting);
            Element_2<?> element = setting.d();
            if (element != null) {
                this.b.add(element);
            }

            diadlo.module.api.setting.Setting<?> diadloSetting =
                    this.createDiadloSetting(setting);
            if (diadloSetting != null) {
                this.addSetting(diadloSetting);
            }
        }
    }

    private diadlo.module.api.setting.Setting<?> createDiadloSetting(Setting<?> setting) {
        if (setting instanceof BooleanSetting bs) {
            diadlo.module.api.setting.impl.BooleanSetting wbs =
                    new diadlo.module.api.setting.impl.BooleanSetting(bs.i(), bs.c()) {
                        @Override
                        public Boolean get() {
                            return bs.c();
                        }

                        @Override
                        public void set(boolean state) {
                            super.set(state);
                            bs.a(state);
                        }
                    };
            wbs.hidden(() -> !bs.e().get());
            return wbs;
        } else if (setting instanceof ModeSetting ms) {
            diadlo.module.api.setting.impl.ModeSetting wms =
                    new diadlo.module.api.setting.impl.ModeSetting(
                            ms.i(), ms.c(), ms.k().toArray(new String[0])) {
                        @Override
                        public String get() {
                            if (this.currentMode != null
                                    && !this.currentMode.equalsIgnoreCase(ms.c())) {
                                ms.a(this.currentMode);
                            }

                            return ms.c();
                        }
                    };
            wms.hidden(() -> ms.e() != null && !ms.e().get());
            return wms;
        } else if (setting instanceof SliderSetting ss) {
            diadlo.module.api.setting.impl.SliderSetting wss =
                    new diadlo.module.api.setting.impl.SliderSetting(
                            ss.i(), ss.c().doubleValue(), ss.a, ss.b, ss.c) {
                        @Override
                        public Double get() {
                            if (Math.abs(this.current - ss.c().doubleValue()) > 1.0E-4) {
                                ss.a((float) this.current);
                            }

                            return (double) ss.c().floatValue();
                        }
                    };
            wss.hidden(() -> ss.e() != null && !ss.e().get());
            return wss;
        } else if (setting instanceof BindSetting bs) {
            BindSettings wbs =
                    new BindSettings(bs.i(), bs.c()) {
                        @Override
                        public Integer get() {
                            if (this.key != bs.c()) {
                                bs.a(this.key);
                            }

                            return bs.c();
                        }

                        @Override
                        public void set(int key) {
                            super.set(key);
                            bs.a(key);
                        }
                    };
            wbs.hidden(() -> bs.e() != null && !bs.e().get());
            return wbs;
        } else if (!(setting instanceof MultiModeSetting mms)) {
            return null;
        } else {
            ArrayList<diadlo.module.api.setting.impl.BooleanSetting> diadloBools =
                    new ArrayList<>();

            for (final BooleanSetting inner : mms.c()) {
                diadlo.module.api.setting.impl.BooleanSetting wb =
                        new diadlo.module.api.setting.impl.BooleanSetting(inner.i(), inner.c()) {
                            @Override
                            public Boolean get() {
                                return inner.c();
                            }

                            @Override
                            public void set(boolean state) {
                                super.set(state);
                                inner.a(state);
                            }
                        };
                wb.hidden(() -> inner.e() != null && !inner.e().get());
                diadloBools.add(wb);
            }

            MultiBooleanSetting wmms =
                    new MultiBooleanSetting(
                            mms.i(),
                            diadloBools.toArray(
                                    new diadlo.module.api.setting.impl.BooleanSetting[0]));
            wmms.hidden(() -> mms.e() != null && !mms.e().get());
            return wmms;
        }
    }
}
