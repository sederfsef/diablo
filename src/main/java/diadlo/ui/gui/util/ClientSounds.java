package diadlo.ui.gui.util;

import diadlo.utils.render.utils.ClientSound;
import diadlo.utils.render.utils.SoundUtil;

public class ClientSounds {
    private static final ClientSounds INSTANCE = new ClientSounds();

    public static ClientSounds getInstance() {
        return INSTANCE;
    }

    public void playCheckboxSound(boolean isEnabled) {}

    public void playSliderSound() {}

    public void playModePickSound() {}

    public void playMultiBoolSound() {}

    public void playNotificationSound(boolean isEnabled) {
        if (ClientSound.isSoundsEnabled()) {
            SoundUtil.playUi(isEnabled ? "notify_type1_enabled" : "notify_type1_disabled", 0.8F);
        }
    }

    public void playSettingsMenuOpenSound() {}

    public void playSettingsMenuCloseSound() {}

    public void playMenuOpenSound() {}

    public void playMenuCloseSound() {}

    public void playBindWaitSound() {}

    public void playBindRemoveSound() {}

    public void playBindSuccessSound() {}

    public void playToggleSound(boolean isEnabled) {
        this.playNotificationSound(isEnabled);
    }
}
