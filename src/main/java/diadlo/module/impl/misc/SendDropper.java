package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.event.EventInit;
import diadlo.event.input.KeyInputEvent;
import diadlo.event.input.MouseButtonEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.StringSetting;

@IModule(
        name = "SendDropper",
        description = "Отправляет координаты игроку по бинду",
        category = Category.MISC,
        bind = -1)
@Environment(EnvType.CLIENT)
public class SendDropper extends Module {
    private final ModeSetting sendMode = new ModeSetting("Режим отправки", "Лс", "Лс", "Чат");
    private final StringSetting playerName =
            new StringSetting("Имя игрока", "").hidden(() -> !this.sendMode.is("Лс"));
    private final BindSettings sendBind = new BindSettings("Бинд отправки", -1);

    public SendDropper() {
        this.addSettings(this.sendMode, this.playerName, this.sendBind);
    }

    @EventInit
    public void onKey(KeyInputEvent event) {
        if (event.action() == 1
                && mc.currentScreen == null
                && this.sendBind.get() != -1
                && event.key() == this.sendBind.get()) {
            this.sendCoordinates();
        }
    }

    @EventInit
    public void onMouse(MouseButtonEvent event) {
        if (event.action() == 1 && mc.currentScreen == null) {
            int mouseKey = -100 - event.button();
            if (this.sendBind.get() != -1 && mouseKey == this.sendBind.get()) {
                this.sendCoordinates();
            }
        }
    }

    private void sendCoordinates() {
        if (mc.player != null && mc.world != null && mc.getNetworkHandler() != null) {
            int x = (int) mc.player.getX();
            int y = (int) mc.player.getY();
            int z = (int) mc.player.getZ();
            if (this.sendMode.is("Лс")) {
                String name = this.playerName.get();
                if (name == null || name.trim().isEmpty()) {
                    mc.player.sendMessage(
                            Text.literal("Укажите имя игрока в настройках!")
                                    .formatted(Formatting.RED),
                            false);
                    return;
                }

                String command = String.format("msg %s X: %d, Y: %d, Z: %d", name.trim(), x, y, z);
                mc.getNetworkHandler().sendChatCommand(command);
                mc.player.sendMessage(
                        Text.literal(String.format("Координаты отправлены игроку %s", name.trim()))
                                .formatted(Formatting.GREEN),
                        false);
            } else {
                String message = String.format("! X: %d, Y: %d, Z: %d", x, y, z);
                mc.getNetworkHandler().sendChatMessage(message);
                mc.player.sendMessage(
                        Text.literal("Координаты отправлены в чат").formatted(Formatting.GREEN),
                        false);
            }
        } else if (mc.player != null) {
            mc.player.sendMessage(
                    Text.literal("Невозможно отправить координаты!").formatted(Formatting.RED),
                    false);
        }
    }
}
