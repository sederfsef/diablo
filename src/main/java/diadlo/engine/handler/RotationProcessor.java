package diadlo.engine.handler;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

import diadlo.engine.config.BaseProcessor;
import diadlo.engine.core.Delta;
import diadlo.engine.core.EventManager;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.GlobalEvent;
import diadlo.engine.core.Interface;
import diadlo.engine.event.InputEvent;
import diadlo.engine.module.combat.AuraUtil;
import diadlo.engine.util.Look;
import diadlo.engine.util.MathUtil;
import diadlo.engine.util.MoveUtil;
import diadlo.engine.util.Rotation;

import java.util.List;

public class RotationProcessor extends BaseProcessor implements Interface {
    private final Look b = new Look();
    private static RotationProcessor.a c = RotationProcessor.a.IDLE;
    private static float d;
    private static int e;
    private static int f;
    private static int g;
    private static int h;
    private static int i;

    @Override
    public void setup() {
        EventManager.a(this);
    }

    public Look a() {
        return this.b;
    }

    public static RotationProcessor.a b() {
        return c;
    }

    public static int c() {
        return i;
    }

    @Override
    public void unSetup() {
        EventManager.b(this);
    }

    @EventTarget
    private void a(InputEvent e2) {
        if (this.d()) {
            MoveUtil.a(e2, Look.b(), 10);
        }
    }

    @EventTarget
    private void a(GlobalEvent e2) {
        h++;
        if (this.d()) {
            if (e()) {
                this.a(f(), d, false);
            } else {
                this.a(a(f, h), d, false);
            }
        }

        if (c == RotationProcessor.a.AIM && h > g) {
            c = RotationProcessor.a.RESET;
        }

        if (c == RotationProcessor.a.RESET && this.a(Rotation.a(), d, true)) {
            this.b.a(false);
            c = RotationProcessor.a.IDLE;
            e = 0;
        }
    }

    private boolean d() {
        return h >= 2 && h <= g && c != RotationProcessor.a.IDLE;
    }

    public void a(int ticks) {
        i = Math.max(ticks, 0);
    }

    public void a(Rotation rotation, float turnSpeed, int lookMode, int priority) {
        this.a(rotation, turnSpeed, turnSpeed, lookMode, priority);
    }

    public void a(Rotation rotation, float aimSpeed, float resetSpeed, int lookMode, int priority) {
        if (e <= priority) {
            if (c != RotationProcessor.a.IDLE && e()) {
                rotation = f();
            }

            if (c == RotationProcessor.a.IDLE) {
                this.b.a(true);
            }

            d = resetSpeed;
            f = lookMode;
            g = b(lookMode);
            e = priority;
            c = RotationProcessor.a.AIM;
            h = 0;
            this.a(rotation, aimSpeed, true);
        }
    }

    private static boolean e() {
        if (Delta.h() != null
                && Delta.h().d() != null
                && Delta.h().d().v() != null
                && Delta.h().d().v().b() != null) {
            List<UseableHandler.a> tasks = Delta.h().d().v().b().a();
            if (!tasks.isEmpty() && tasks.get(0).d() < 1) {
                Item item = tasks.get(0).a().getItem();
                return item == Items.WIND_CHARGE
                        || item == Items.ENDER_PEARL
                        || item == Items.SNOWBALL
                        || item == Items.SPLASH_POTION
                        || item == Items.DRIED_KELP;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private static Rotation f() {
        return a(new Rotation(Look.b(), Look.c()));
    }

    public static Rotation a(Rotation rotation) {
        if (aM_.player == null) {
            return rotation;
        } else {
            float t = aM_.player.age + aM_.getRenderTickCounter().getTickProgress(false);
            float sw =
                    (float)
                                    (Math.sin(t * 0.8F) * 11.0
                                            + Math.sin(t * 0.04000001502137623 + 17.200010267039897)
                                                    * 1.5
                                            + Math.sin(t * 0.10999997113093289 + 5.8000000238651515)
                                                    * 3.0
                                            + Math.sin(t * 0.07000004685868849 + 12.300000009313816)
                                                    * 1.0)
                            / 6.0F;
            float sh =
                    (float)
                                    (Math.sin(t * 0.09999998815548458)
                                            + Math.sin(t * 0.029999993539464892 + 54.10000012300467)
                                                    * 0.5)
                            / 4.0F;
            return new Rotation(
                    rotation.c() + MathHelper.clamp(sw, -0.15F, 0.15F),
                    rotation.d() + MathHelper.clamp(sh, -0.15F, 0.15F));
        }
    }

    private static int b(int mode) {
        switch (mode) {
            case 0:
                return 1;
            case 1:
                return 9;
            case 7:
                return 30;
            default:
                return 10;
        }
    }

    private static Rotation a(int mode, int idleTicks) {
        if (aM_.player == null) {
            return new Rotation(0.0F, 0.0F);
        } else {
            float baseYaw = Look.b();
            float basePitch = Look.c();
            float t = aM_.player.age + aM_.getRenderTickCounter().getTickProgress(false);
            float sw =
                    (float)
                                    ((Math.sin(t * 0.31F) * 0.5
                                                    + Math.sin(t * 0.73F + 1.1F)
                                                            * 0.3000000002422922
                                                    + Math.sin(t * 1.7F + 2.6F)
                                                            * 0.19999998556632664)
                                            * 12.0)
                            / 4.0F;
            switch (mode) {
                case 1:
                    float baseYaw2 =
                            AuraUtil.a(aM_.player.getYaw(), Look.b(), MathUtil.a(0.1F, 0.45F));
                    float basePitch2 =
                            AuraUtil.a(aM_.player.getPitch(), Look.c(), MathUtil.a(0.1F, 0.45F));
                    return new Rotation(
                            baseYaw2 + sw, MathHelper.clamp(basePitch2 + sw, -90.0F, 90.0F));
                case 7:
                    if (idleTicks <= 20) {
                        return new Rotation(
                                aM_.player.getYaw() + sw,
                                MathHelper.clamp(aM_.player.getPitch() + sw, -90.0F, 90.0F));
                    }

                    float baseYaw3 =
                            AuraUtil.a(aM_.player.getYaw(), Look.b(), MathUtil.a(0.2F, 0.35F));
                    float basePitch3 =
                            AuraUtil.a(aM_.player.getPitch(), Look.c(), MathUtil.a(0.2F, 0.35F));
                    return new Rotation(
                            baseYaw3 + sw, MathHelper.clamp(basePitch3 + sw, -90.0F, 90.0F));
                default:
                    return new Rotation(baseYaw + sw, basePitch + sw);
            }
        }
    }

    private boolean a(Rotation rotation, float turnSpeed, boolean bait) {
        if (aM_.player == null) {
            return false;
        } else {
            Rotation currentRotation = new Rotation(aM_.player);
            float yawDelta = MathHelper.wrapDegrees(rotation.c() - currentRotation.c());
            float pitchDelta = rotation.d() - currentRotation.d();
            float totalDelta = Math.abs(yawDelta) + Math.abs(pitchDelta);
            float yawSpeed =
                    totalDelta == 0.0F ? 0.0F : Math.abs(yawDelta / totalDelta) * turnSpeed;
            float pitchSpeed =
                    totalDelta == 0.0F ? 0.0F : Math.abs(pitchDelta / totalDelta) * turnSpeed;
            float newYaw = aM_.player.getYaw() + MathHelper.clamp(yawDelta, -yawSpeed, yawSpeed);
            float newPitch =
                    aM_.player.getPitch() + MathHelper.clamp(pitchDelta, -pitchSpeed, pitchSpeed);
            float newYaw2 = a(aM_.player.getYaw(), newYaw);
            float newPitch2 = MathHelper.clamp(a(aM_.player.getPitch(), newPitch), -90.0F, 90.0F);
            if (i > 0) {
                newPitch2 = aM_.player.getPitch();
                newYaw2 = aM_.player.getYaw();
                i--;
            }

            aM_.player.setYaw(newYaw2);
            aM_.player.setPitch(newPitch2);
            Rotation finalRotation = new Rotation(aM_.player);
            if (bait) {
                h = 0;
            }

            return finalRotation.a(rotation) < turnSpeed;
        }
    }

    public static float a(float lastYaw, float current) {
        if (aM_.options == null) {
            return current;
        } else {
            double sens =
                    (Double) aM_.options.getMouseSensitivity().getValue() * 0.6000000498956214
                            + 0.19999998556632664;
            double gcd = sens * sens * sens * 8.0;
            return (float)
                    (lastYaw
                            + Math.ceil((current - lastYaw) / gcd / 0.15000007F)
                                    * gcd
                                    * 0.15000007F);
        }
    }

    public static enum a {
        AIM,
        RESET,
        IDLE;
    }
}
