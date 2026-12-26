package diadlo.utils.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import diadlo.utils.other.IMinecraft;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Environment(EnvType.CLIENT)
public class MovementManager implements IMinecraft {
    private static final MovementManager INSTANCE = new MovementManager();
    public final Set<String> lockRequests = new HashSet<>();
    private final Map<String, Long> lockTimestamps = new ConcurrentHashMap<>();
    private static final long MAX_LOCK_DURATION_MS = 400L;

    private MovementManager() {}

    public static MovementManager getInstance() {
        return INSTANCE;
    }

    public synchronized void lockMovement(String moduleName) {
        this.lockRequests.add(moduleName);
        this.lockTimestamps.put(moduleName, System.currentTimeMillis());
        if (mc.player != null && mc.player.isAlive() && mc.world != null) {
            this.setMovementKeys(false);
        }
    }

    public synchronized void unlockMovement(String moduleName) {
        this.lockRequests.remove(moduleName);
        this.lockTimestamps.remove(moduleName);
        if (mc.player != null
                && mc.player.isAlive()
                && mc.world != null
                && this.lockRequests.isEmpty()
                && mc.currentScreen == null) {
            this.setMovementKeys(true);
        }
    }

    public synchronized boolean isMovementLocked() {
        if (mc.currentScreen == null) {
            this.lockRequests.remove("Search");
            this.lockRequests.remove("StringSetting");
            this.lockRequests.remove("SliderEdit");
            this.lockTimestamps.remove("Search");
            this.lockTimestamps.remove("StringSetting");
            this.lockTimestamps.remove("SliderEdit");
        }

        long now = System.currentTimeMillis();
        this.lockTimestamps
                .entrySet()
                .removeIf(
                        entry -> {
                            if (now - entry.getValue() > 400L) {
                                this.lockRequests.remove(entry.getKey());
                                return true;
                            } else {
                                return false;
                            }
                        });
        return !this.lockRequests.isEmpty();
    }

    private void setMovementKeys(boolean state) {
        if (mc.options != null && MinecraftClient.getInstance().getWindow() != null) {
            KeyBinding[] movementKeys =
                    new KeyBinding[] {
                        mc.options.forwardKey,
                        mc.options.backKey,
                        mc.options.leftKey,
                        mc.options.rightKey,
                        mc.options.jumpKey,
                        mc.options.sprintKey
                    };

            for (KeyBinding keyBinding : movementKeys) {
                if (keyBinding != null) {
                    boolean pressed =
                            state
                                    && InputUtil.isKeyPressed(
                                            MinecraftClient.getInstance().getWindow(),
                                            keyBinding.getDefaultKey().getCode());
                    keyBinding.setPressed(pressed);
                }
            }
        }
    }
}
