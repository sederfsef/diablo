package diadlo.module.impl.combat.auraComponent.rotationComponent.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.event.EventInit;
import diadlo.event.player.EventLook;
import diadlo.event.player.EventRotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.Component;
import diadlo.renderengine.utils.MathHelper;

@Environment(EnvType.CLIENT)
public class FreeLookUtil extends Component {
    public static boolean active;
    public static float freeYaw;
    public static float freePitch;

    @EventInit
    public void onEvent(EventLook event) {
        if (!event.isCancelled() && active) {
            this.rotateTowards(event.getYaw(), event.getPitch());
            event.cancel();
        }
    }

    @EventInit
    public void onEvent(EventRotation event) {
        if (active) {
            event.setYaw(freeYaw);
            event.setPitch(freePitch);
        } else {
            freeYaw = event.getYaw();
            freePitch = event.getPitch();
        }
    }

    private void rotateTowards(double targetYaw, double targetPitch) {
        freePitch = MathHelper.clamp((float) (freePitch + targetPitch * 0.15), -90.0F, 90.0F);
        freeYaw = (float) (freeYaw + targetYaw * 0.15);
    }
}
