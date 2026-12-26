package diadlo.module.impl.misc.autowarden;

import diadlo.Diadlo;
import diadlo.module.api.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;

/** Optional integration with the client's combat escape module. */
final class WardenEscapeIntegration {
    private WardenEscapeIntegration() {}
    static Module module() {
        return Diadlo.get == null || Diadlo.get.manager == null ? null : Diadlo.get.manager.get("KTLeave");
    }
    static boolean active() {
        Module module = module();
        return module != null && module.enable;
    }
    static boolean ready(ClientPlayerEntity player) {
        if (player == null) return false;
        boolean bow = false, arrows = false;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getStack(i);
            if (WardenSupplyController.isDamagePotion(stack)) return true;
            bow |= i < 9 && stack.isOf(Items.BOW);
            arrows |= stack.isOf(Items.ARROW) || stack.isOf(Items.SPECTRAL_ARROW) || stack.isOf(Items.TIPPED_ARROW);
        }
        return bow && arrows;
    }
}
