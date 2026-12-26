package diadlo.module.impl.movement;

import com.google.gson.JsonObject;
import net.minecraft.item.consume.UseAction;
import diadlo.module.api.setting.impl.ModeSetting;

final class MovementSettings {
    private MovementSettings() {}

    // Older Diadlo profiles used "Режим" for both modules.
    static void restore(ModeSetting mode, JsonObject object) {
        var settings = object == null ? null : object.getAsJsonObject("Settings");
        String value = mode.getDefault();
        if (settings != null) {
            var stored = settings.has(mode.name) ? settings.get(mode.name) : settings.get("Режим");
            if (stored != null && stored.isJsonPrimitive()) value = stored.getAsString();
        }
        for (String option : mode.modes) {
            if (option.equalsIgnoreCase(value)) {
                mode.set(option);
                return;
            }
        }
        mode.set(mode.getDefault());
    }

    static boolean supports(UseAction action) {
        return action == UseAction.EAT || action == UseAction.DRINK
                || action == UseAction.BOW || action == UseAction.CROSSBOW;
    }

    static boolean skipSlowdown(String mode, boolean sprintAllowed, boolean crossbow,
            int elapsed, int remaining) {
        return switch (mode) {
            case "Обычный", "Vanilla" -> true;
            case "FunTime" -> crossbow && elapsed >= 2 && elapsed % 2 == 0;
            case "Holytime", "Spookytime", "Skytime" -> sprintAllowed;
            case "Grim", "SpaceTime" -> sprintAllowed || remaining % 2 == 0;
            default -> false;
        };
    }

    static int pauseTicks(boolean grim, boolean changed) {
        return grim || changed ? 2 : 0;
    }
}
