package diadlo.module.impl.combat.nightix.rotation;
import diadlo.module.impl.combat.AttackAura;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;

public final class AuraOffhandSwap {
    private static final int 字徃 = 1;
    private Object player;
    private Object menu;
    private Object 字徆;
    private ItemStack swappedStack;
    private Object 字很;
    private int 字徉;
    private int 字徊;

    public AuraOffhandSwap() {
        try {
            this.swappedStack = ItemStack.EMPTY;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public void 方培(ClientPlayerEntity var1) {
        $vm$ff095a01cadbd48d(this, var1);
    }

    public boolean 方埾(AttackAura var1, ClientPlayerEntity var2) {
        return $vm$47c1908401da8adf(this, var1, var2);
    }

    public boolean 方埿(ClientPlayerEntity var1) {
        return $vm$2acfa248f50b7b65(this, var1);
    }

    public void 方埸(AttackAura var1, ClientPlayerEntity var2) {
        $vm$2684b27fa04efff0(this, var1, var2);
    }

    public void 方埶(ClientPlayerEntity var1) {
        $vm$2fb50b952eaa26bb(this, var1);
    }

    public void 方執(ClientPlayerEntity var1) {
        $vm$48e81035149b16d7(this, var1);
    }

    public void reset(ClientPlayerEntity player) {
        resetBody(this, player);
    }

    public static void resetBody(Object instance, Object var1) {
        ((AuraOffhandSwap) instance).字很 = (Object) null;
        $vm$5da4ecda4202064d(instance, var1);
    }

    public static void $vm$2fb50b952eaa26bb(Object var0, Object var1) {
        if (((AuraOffhandSwap) var0).字徆 != null) {
            if (AnarchyServerContext.isFuntime()) {
                if (AnarchyServerContext.anarchy() > 100) {
                    return;
                }
            }

            $vm$5da4ecda4202064d(var0, var1);
        }
    }

    public static void $vm$48e81035149b16d7(Object var0, Object var1) {
        $vm$5da4ecda4202064d(var0, var1);
    }

    public static void $vm$2684b27fa04efff0(Object var0, Object var1, Object var2) {
        Object var16 = ((BooleanSetting) ((AttackAura) var1).swapToMaxDamageSetting).get();

        if (((boolean) ((Boolean) var16))) {
            if (((AuraOffhandSwap) var0).字徆 == null) {
                Object var20 = $vm$52875ef6482d4b06(var2);
                if (var20 == null) {
                    return;
                }

                ItemStack swappedStack = ((Slot) var20).getStack().copy();
                ((AuraOffhandSwap) var0).swappedStack = swappedStack;
                $vm$01421201ada77d0b(var2, var20);
                ((AuraOffhandSwap) var0).player = var2;
                ScreenHandler menu = ((ClientPlayerEntity) var2).currentScreenHandler;
                ((AuraOffhandSwap) var0).menu = menu;
                ((AuraOffhandSwap) var0).字徆 = var20;

                ((AuraOffhandSwap) var0).字很 = (Object) null;
                return;
            }
        }
    }

    public static void $vm$ff095a01cadbd48d(Object var0, Object var1) {
        $vm$5da4ecda4202064d(var0, var1);

        if (!$vm$24d6a723572e2340(var0, var1)) {
            ((AuraOffhandSwap) var0).字很 = (Object) null;
        }
    }

    public static boolean $vm$47c1908401da8adf(Object var0, Object var1, Object var2) {
        Object var16 = ((BooleanSetting) ((AttackAura) var1).swapToMaxDamageSetting).get();

        if (((boolean) ((Boolean) var16))) {
            if (((AuraOffhandSwap) var0).字徆 == null) {
                if ($vm$52875ef6482d4b06(var2) != null) {
                    if ($vm$24d6a723572e2340(var0, var2)) {
                        int tickCount = ((ClientPlayerEntity) var2).age;
                        ((AuraOffhandSwap) var0).字徊 = tickCount;
                        int tickCount2 = ((ClientPlayerEntity) var2).age;
                        int var26 = ((AuraOffhandSwap) var0).字徉;
                        int var27 = tickCount2 - var26;

                        boolean var29;
                        var29 = var27 >= 1;

                        return var29;
                    }

                    if ($vm$8d3c63a94341e855(var2)) {
                        return true;
                    }

                    ((AuraOffhandSwap) var0).字很 = var2;
                    int tickCount3 = ((ClientPlayerEntity) var2).age;
                    ((AuraOffhandSwap) var0).字徊 = tickCount3;
                    ((AuraOffhandSwap) var0).字徉 = tickCount3;
                    return false;
                }
            }
        }

        ((AuraOffhandSwap) var0).字很 = (Object) null;
        return true;
    }

    public static boolean $vm$2acfa248f50b7b65(Object var0, Object var1) {
        if (((AuraOffhandSwap) var0).player == var1) {
            if (((AuraOffhandSwap) var0).字徆 != null) {
                return true;
            }
        }

        return ((!$vm$24d6a723572e2340(var0, var1) ? 0 : 1) & 1) != 0;
    }

    public static void $vm$01421201ada77d0b(Object var0, Object var1) {
        MinecraftClient minecraft = MinecraftClient.getInstance();

        if (minecraft.interactionManager != null) {
            ClientPlayerInteractionManager gameMode = minecraft.interactionManager;

            int containerId = ((ClientPlayerEntity) var0).currentScreenHandler.syncId;
            int index = ((Slot) var1).id;

            SlotActionType swap = SlotActionType.SWAP;
            gameMode.clickSlot(containerId, index, (byte) 40, swap, (PlayerEntity) var0);
        }
    }

    public static boolean $vm$24d6a723572e2340(Object var0, Object var1) {
        if (var1 != null) {
            if (((AuraOffhandSwap) var0).字很 == var1) {
                int tickCount = ((ClientPlayerEntity) var1).age;
                int var16 = ((AuraOffhandSwap) var0).字徊;
                int var17 = tickCount - var16;
                int tickCount2 = ((ClientPlayerEntity) var1).age;
                int var19 = ((AuraOffhandSwap) var0).字徉;
                return (tickCount2 >= var19 && var17 >= 0) && (var17 <= 1);
            }
        }

        return false;
    }

    public static Object $vm$52875ef6482d4b06(Object var0) {
        ScreenHandler containerMenu = ((ClientPlayerEntity) var0).currentScreenHandler;
        PlayerScreenHandler inventoryMenu = ((ClientPlayerEntity) var0).playerScreenHandler;
        if (containerMenu != inventoryMenu) {
            return null;
        } else {
            PlayerScreenHandler inventoryMenu2 = ((ClientPlayerEntity) var0).playerScreenHandler;
            ItemStack offhandItem = ((ClientPlayerEntity) var0).getOffHandStack();
            EquipmentSlot offhand = EquipmentSlot.OFFHAND;

            double var19 = ItemAttackDamage.maxAttackModifier(offhandItem, offhand, 0.0);

            int selectedSlot = ((ClientPlayerEntity) var0).getInventory().getSelectedSlot();
            int var24 = 36 + selectedSlot;
            Slot var25 = null;
            int var26 = 9;

            while (true) {
                if (var26 >= 45) {
                    return var25;
                }

                if (var26 != var24) {
                    Slot slot = inventoryMenu2.getSlot(var26);
                    ItemStack item = slot.getStack();
                    EquipmentSlot offhand2 = EquipmentSlot.OFFHAND;

                    double var33 = ItemAttackDamage.maxAttackModifier(item, offhand2, 0.0);
                    int var35 =
                            var33 != var19
                                    ? (!Double.isNaN(var33) && !Double.isNaN(var19)
                                            ? Double.compare(var33, var19)
                                            : 1)
                                    : 0;
                    if (var35 > 0) {
                        var19 = var33;
                        var25 = slot;
                    }
                }

                var26++;
            }
        }
    }

    public static void $vm$5da4ecda4202064d(Object var0, Object var1) {
        Object var13;
        ItemStack var14;
        boolean var18;
        label22:
        {
            var13 = ((AuraOffhandSwap) var0).字徆;
            var14 = ((AuraOffhandSwap) var0).swappedStack;

            if (((AuraOffhandSwap) var0).player == var1 && var1 != null) {
                Object menu = ((AuraOffhandSwap) var0).menu;
                ScreenHandler containerMenu = ((ClientPlayerEntity) var1).currentScreenHandler;
                if (menu == containerMenu) {
                    var18 = true;
                    break label22;
                }
            }

            var18 = false;
        }

        ((AuraOffhandSwap) var0).player = (Object) null;

        ((AuraOffhandSwap) var0).menu = (Object) null;

        ((AuraOffhandSwap) var0).字徆 = (Object) null;
        ItemStack swappedStack = ItemStack.EMPTY;
        ((AuraOffhandSwap) var0).swappedStack = swappedStack;
        if (var13 != null && var18) {
            if (ItemStack.areItemsAndComponentsEqual(((ClientPlayerEntity) var1).getOffHandStack(), var14)) {
                $vm$01421201ada77d0b(var1, var13);

                int containerId = ((ClientPlayerEntity) var1).currentScreenHandler.syncId;
                ((ClientPlayerEntity) var1).networkHandler.sendPacket(new CloseHandledScreenC2SPacket(containerId));
                return;
            }
        }
    }

    public static boolean $vm$8d3c63a94341e855(Object var0) {
        PlayerInput keyPresses = ((ClientPlayerEntity) var0).input.playerInput;

        if (!(!keyPresses.forward())) return false;
        if (!(!keyPresses.backward())) return false;
        if (!(!keyPresses.left())) return false;
        if (!(!keyPresses.right())) return false;
        double var18 = ((ClientPlayerEntity) var0).getVelocity().horizontalLengthSquared();
        int var22 =
                var18 != 1.0E-4
                        ? (!Double.isNaN(var18) && !Double.isNaN(1.0E-4)
                                ? Double.compare(var18, 1.0E-4)
                                : 1)
                        : 0;
        return var22 < 0;
    }
}
