package diadlo.module.impl.movement;

import com.google.gson.JsonObject;
import net.minecraft.item.consume.UseAction;
import diadlo.module.api.setting.impl.ModeSetting;

public final class MovementSmoke {
    private static void check(boolean value, String test) {
        if (!value) throw new AssertionError(test);
    }

    public static void run() {
        for (String name : new String[] {"Обычный", "Vanilla"}) {
            check(MovementSettings.skipSlowdown(name, false, false, 1, 3), name);
        }
        for (String name : new String[] {"Holytime", "Spookytime"}) {
            check(!MovementSettings.skipSlowdown(name, false, true, 2, 2)
                    && MovementSettings.skipSlowdown(name, true, false, 1, 3), name);
        }
        check(MovementSettings.supports(UseAction.EAT) && MovementSettings.supports(UseAction.DRINK)
                && MovementSettings.supports(UseAction.BOW) && MovementSettings.supports(UseAction.CROSSBOW)
                && !MovementSettings.supports(UseAction.BLOCK), "Item filters");
        check(!MovementSettings.skipSlowdown("FunTime", false, false, 2, 2)
                && !MovementSettings.skipSlowdown("FunTime", false, true, 1, 2)
                && MovementSettings.skipSlowdown("FunTime", false, true, 2, 1), "Crossbow only");
        check(!MovementSettings.skipSlowdown("Grim", false, true, 2, 3)
                && MovementSettings.skipSlowdown("Grim", false, true, 1, 2)
                && MovementSettings.skipSlowdown("Grim", true, false, 2, 3), "Grim");
        check(MovementSettings.pauseTicks(false, false) == 0
                && MovementSettings.pauseTicks(false, true) == 2
                && MovementSettings.pauseTicks(true, false) == 2
                && MovementSettings.pauseTicks(true, true) == 2, "Inventory close");
        var profile = new JsonObject();
        var settings = new JsonObject();
        profile.add("Settings", settings);
        var inventory = new ModeSetting("Обход", "SpookyTime", "SpookyTime", "Grim");
        var items = new ModeSetting("Режим предметов", "Обычный", "Обычный", "Spookytime");
        settings.addProperty("Режим", "SpookyTime");
        MovementSettings.restore(items, profile);
        check(items.get().equals("Spookytime") && items.index == 1, "Old NoSlow config");
        settings.addProperty("Режим", "SpaceTime");
        MovementSettings.restore(inventory, profile);
        check(inventory.is("SpookyTime"), "Removed inventory mode");
        settings.addProperty("Обход", "Grim");
        MovementSettings.restore(inventory, profile);
        check(inventory.is("Grim") && inventory.index == 1, "New config");
        System.out.println("PASS: NoSlow modes, item filters, InventoryWalk pause and profile migration");
    }
}
