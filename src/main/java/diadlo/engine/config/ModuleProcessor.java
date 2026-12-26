package diadlo.engine.config;

import diadlo.engine.core.EventManager;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.Module;
import diadlo.engine.event.KeyEvent;
import diadlo.engine.module.combat.AimAssistant;
import diadlo.engine.module.combat.Aura;
import diadlo.engine.module.combat.TriggerBot;
import diadlo.engine.module.misc.ChatHelper;
import diadlo.engine.module.misc.Sounds;
import diadlo.engine.module.misc.StreamerMode;
import diadlo.engine.module.movement.ElytraTarget;
import diadlo.engine.module.player.ElytraHelper;
import diadlo.engine.module.render.AspectRatio;
import diadlo.engine.setting.BindSetting;
import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.BindSettings;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class ModuleProcessor extends ConfigProcessor<Module> {
    private final Aura B = new Aura();
    private final TriggerBot X = new TriggerBot();
    private final AimAssistant Y = new AimAssistant();
    private final StreamerMode aE = new StreamerMode();
    private final Sounds T = new Sounds();
    private final ChatHelper aH = new ChatHelper();
    private final ElytraHelper F = new ElytraHelper();
    private final ElytraTarget G = new ElytraTarget();
    private final AspectRatio AR = new AspectRatio();

    @Override
    public void setup() {
        this.d.add(this.B);
        this.d.add(this.X);
        this.d.add(this.Y);
        this.d.add(this.aE);
        this.d.add(this.T);
        this.d.add(this.aH);
        this.d.add(this.F);
        this.d.add(this.G);
        this.d.add(this.AR);
        super.setup();
        EventManager.a(this);
    }

    @EventTarget
    public void a(KeyEvent event) {
        int action = event.d();
        int key = event.b();

        for (Module module : this.d) {
            if (module.p() != -1 && module.p() == key && action == 1) {
                module.a();
            }

            if (module.m() || module.enable) {
                for (Setting<?> wSetting : module.getSettingsForGUI()) {
                    if (wSetting instanceof BindSettings wbs
                            && (wbs.hidden == null || !wbs.hidden.get())
                            && wbs.key != -1
                            && wbs.key == key) {
                        for (diadlo.engine.setting.Setting<?> setting : module.e()) {
                            if (setting instanceof BindSetting bind
                                    && bind.i().equalsIgnoreCase(wbs.name)) {
                                bind.a(wbs.key);
                                if (action == 1 && bind.k() != null) {
                                    bind.k().execute();
                                } else if (action == 0 && bind.m() == 0 && bind.l() != null) {
                                    bind.l().execute();
                                }
                            }
                        }
                    }
                }

                for (diadlo.engine.setting.Setting<?> settingx : module.e()) {
                    if (settingx instanceof BindSetting bindx
                            && bindx.e().get()
                            && bindx.c() != -1
                            && bindx.c() == key) {
                        if (action == 1 && bindx.k() != null) {
                            bindx.k().execute();
                        } else if (action == 0 && bindx.m() == 0 && bindx.l() != null) {
                            bindx.l().execute();
                        }
                    }
                }
            }
        }
    }

    @Override
    protected List<Module> a(String json) {
        return new ArrayList<>(this.d);
    }

    @Override
    protected String a(List<Module> list) {
        return "[]";
    }

    @Override
    protected String b() {
        return "modules.json";
    }

    public Aura B() {
        return this.B;
    }

    public TriggerBot X() {
        return this.X;
    }

    public StreamerMode aE() {
        return this.aE;
    }

    public Sounds T() {
        return this.T;
    }

    public ChatHelper aH() {
        return this.aH;
    }

    public ElytraHelper F() {
        return this.F;
    }

    public ElytraTarget G() {
        return this.G;
    }

    public AimAssistant Y() {
        return this.Y;
    }

    public AspectRatio AR() {
        return this.AR;
    }

    public void b(String configName) {
        try {
            File dir = this.d();
            if (!dir.exists()) {
                dir.mkdirs();
            }

            Files.writeString(new File(dir, configName + ".json").toPath(), this.a(this.d));
        } catch (IOException var3) {
            throw new RuntimeException(var3);
        }
    }

    public boolean c(String str) {
        try {
            File file = new File(this.d(), str + ".json");
            if (!file.exists()) {
                return false;
            } else {
                List<Module> listA = this.a(Files.readString(file.toPath()));
                if (listA != null) {
                    this.d.clear();
                    this.d.addAll(listA);
                    return true;
                } else {
                    return false;
                }
            }
        } catch (Exception var4) {
            return false;
        }
    }

    public boolean d(String configName) {
        File configFile = new File(this.d(), configName + ".json");
        return configFile.exists() && !configName.equals(this.b()) ? configFile.delete() : false;
    }
}
