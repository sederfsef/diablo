package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.MathHelper;

import org.lwjgl.glfw.GLFW;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.input.KeyInputEvent;
import diadlo.event.input.MouseButtonEvent;
import diadlo.event.lifecycle.ClientTickEvent;
import diadlo.event.player.EventLook;
import diadlo.event.player.EventRotation;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "ThirdPerson",
        description = "Позволяет осмотреться от третьего лица без отображения другим игрокам",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ThirdPerson extends Module {
    private final ModeSetting povMode =
            new ModeSetting("Режим обзора", "Сзади", "Сзади", "Спереди");
    private final SliderSetting distance = new SliderSetting("Дистанция", 4.0, 1.0, 10.0, 0.1);
    public final BindSettings keySetting = new BindSettings("Бинд", -1);
    private Perspective prevPerspective = Perspective.FIRST_PERSON;
    private boolean pressed = false;
    private float cameraYaw;
    private float cameraPitch;

    public ThirdPerson() {
        this.addSettings(this.povMode, this.keySetting, this.distance);
    }

    public static ThirdPerson getInstance() {
        return Diadlo.get != null && Diadlo.get.manager != null
                ? Diadlo.get.manager.get(ThirdPerson.class)
                : null;
    }

    public static boolean isActive() {
        ThirdPerson tp = getInstance();
        return tp != null && tp.isEnable() && tp.pressed;
    }

    public static boolean isCustomDistanceActive() {
        return isActive();
    }

    public static float getCustomDistance() {
        ThirdPerson tp = getInstance();
        return tp != null ? tp.distance.get().floatValue() : 4.0F;
    }

    public static float getCameraYaw() {
        ThirdPerson tp = getInstance();
        return tp != null ? tp.cameraYaw : (mc.player != null ? mc.player.getYaw() : 0.0F);
    }

    public static float getCameraPitch() {
        ThirdPerson tp = getInstance();
        return tp != null ? tp.cameraPitch : (mc.player != null ? mc.player.getPitch() : 0.0F);
    }

    public void onMouseLook(double deltaYaw, double deltaPitch) {
        this.cameraYaw += (float) (deltaYaw * 0.15);
        this.cameraPitch =
                MathHelper.clamp((float) (this.cameraPitch + deltaPitch * 0.15), -90.0F, 90.0F);
    }

    public boolean isBindPressed() {
        if (mc.currentScreen != null) {
            return false;
        } else if (this.keySetting.get() != -1) {
            return this.keySetting.isPressed();
        } else if (this.bind != -1) {
            if (this.bind <= -100) {
                int button = -this.bind - 100;
                long handle = mc.getWindow().getHandle();
                return GLFW.glfwGetMouseButton(handle, button) == 1;
            } else {
                return InputUtil.isKeyPressed(mc.getWindow(), this.bind);
            }
        } else {
            return this.isEnable();
        }
    }

    private void startThirdPerson() {
        if (!this.pressed && mc.player != null && mc.options != null && mc.currentScreen == null) {
            this.prevPerspective = mc.options.getPerspective();
            this.cameraYaw = mc.player.getYaw();
            this.cameraPitch = mc.player.getPitch();
            this.pressed = true;
            Perspective target =
                    this.povMode.is("Сзади")
                            ? Perspective.THIRD_PERSON_BACK
                            : Perspective.THIRD_PERSON_FRONT;
            mc.options.setPerspective(target);
        }
    }

    private void stopThirdPerson() {
        if (this.pressed && mc.options != null) {
            mc.options.setPerspective(this.prevPerspective);
        }

        this.pressed = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.pressed = false;
        if (mc.currentScreen == null && this.isBindPressed()) {
            this.startThirdPerson();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.stopThirdPerson();
    }

    @EventInit
    public void onKey(KeyInputEvent event) {
        if (mc.player != null) {
            if (this.isBindPressed()) {
                this.startThirdPerson();
            } else if (this.pressed) {
                this.stopThirdPerson();
            }
        }
    }

    @EventInit
    public void onMouse(MouseButtonEvent event) {
        if (mc.player != null) {
            if (this.isBindPressed()) {
                this.startThirdPerson();
            } else if (this.pressed) {
                this.stopThirdPerson();
            }
        }
    }

    @EventInit
    public void onTick(ClientTickEvent event) {
        if (mc.player != null && mc.options != null) {
            if (this.isBindPressed()) {
                if (!this.pressed) {
                    this.startThirdPerson();
                }

                Perspective target =
                        this.povMode.is("Сзади")
                                ? Perspective.THIRD_PERSON_BACK
                                : Perspective.THIRD_PERSON_FRONT;
                if (mc.options.getPerspective() != target) {
                    mc.options.setPerspective(target);
                }
            } else if (this.pressed) {
                this.stopThirdPerson();
            }
        }
    }

    @EventInit(0)
    public void onLook(EventLook event) {
        if (isActive() && mc.player != null) {
            event.cancel();
        }
    }

    @EventInit(4)
    public void onRotation(EventRotation event) {
        if (isActive() && mc.player != null) {
            event.setYaw(this.cameraYaw);
            event.setPitch(this.cameraPitch);
        }
    }
}
