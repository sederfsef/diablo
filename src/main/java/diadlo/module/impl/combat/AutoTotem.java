package diadlo.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.item.PlayerHeadItem;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.math.BlockPos;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.utils.friends.FriendStorage;
import diadlo.utils.other.StopWatch;
import diadlo.utils.player.MovementManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

@IModule(
        name = "AutoTotem",
        description = "Автоматическое использование тотемов бессмертия",
        category = Category.COMBAT)
@Environment(EnvType.CLIENT)
public class AutoTotem extends Module {
    private final ModeSetting mode = new ModeSetting("Режим", "Обычный", "Обычный", "Spookytime");
    private final BooleanSetting optElytra = new BooleanSetting("Здоровье с элитрами", true);
    private final BooleanSetting optTnt = new BooleanSetting("Динамит", true);
    private final BooleanSetting optFall = new BooleanSetting("Падение", false);
    private final BooleanSetting optTrident = new BooleanSetting("Трезубец", true);
    private final BooleanSetting optAnchor = new BooleanSetting("Якорь", false);
    private final BooleanSetting optCrystal = new BooleanSetting("Эндер-кристалл", false);
    private final BooleanSetting optMace = new BooleanSetting("Булава", true);
    private final MultiBooleanSetting options =
            new MultiBooleanSetting(
                    "Настройки",
                    this.optElytra,
                    this.optTnt,
                    this.optFall,
                    this.optTrident,
                    this.optAnchor,
                    this.optCrystal,
                    this.optMace);
    private final SliderSetting health = new SliderSetting("Здоровье", 4.0, 1.0, 20.0, 0.5);
    private final SliderSetting elytraHealth =
            new SliderSetting("Здоровье на элитре", 9.0, 0.0, 20.0, 0.5)
                    .hidden(() -> !this.optElytra.get());
    private final SliderSetting crystalDistance =
            new SliderSetting("Дистанция до кристалла", 4.0, 1.0, 10.0, 1.0)
                    .hidden(() -> !this.optCrystal.get());
    private final SliderSetting tntDistance =
            new SliderSetting("Дистанция до динамита", 30.0, 3.0, 50.0, 1.0)
                    .hidden(() -> !this.optTnt.get());
    private final SliderSetting tridentDistance =
            new SliderSetting("Дистанция трезубца", 10.0, 5.0, 50.0, 1.0)
                    .hidden(() -> !this.optTrident.get());
    private final SliderSetting maceDistance =
            new SliderSetting("Дистанция для булавы", 10.0, 3.0, 30.0, 0.5)
                    .hidden(() -> !this.optMace.get());
    private final BooleanSetting ignoreEnchanted =
            new BooleanSetting("Игнорировать зачарованные", false);
    private final MultiBooleanSetting talismans = new MultiBooleanSetting("Талисманы",
            new BooleanSetting("Мрак", true), new BooleanSetting("Тиран", true)).hidden(() -> ignoreEnchanted.get());
    private final BooleanSetting notInCooldown = new BooleanSetting("Не брать если в кд", false);
    private boolean totemPopped = false;
    private int nonEnchantedTotems;
    private boolean lastTotemInHand = false;
    private boolean lastLowHealth = false;
    private boolean lastCrystalNearby = false;
    private boolean lastTntNearby = false;
    private boolean lastTridentNearby = false;
    private boolean autoTotemSwapped = false;
    private long lastSwapTime = 0L;
    private final StopWatch lockWatch = new StopWatch();
    private boolean lockHeld = false;
    private boolean bypassActive = false;
    private boolean bypassSwapped = false;
    private int bypassSlot = -1;
    private final StopWatch swapWatch = new StopWatch();
    private long lastMaceThreatTime = 0L;
    private static final long MACE_THREAT_HOLD_MS = 400L;
    private int oldSlot = -1;
    private ItemStack oldOffhandItem = ItemStack.EMPTY;
    private boolean hadTotemInOffhand = false;
    private boolean isSwappingBack = false;

    public AutoTotem() {
        this.addSettings(this.mode, this.options, this.health, this.elytraHealth, this.crystalDistance, this.tntDistance, this.tridentDistance, this.maceDistance, this.ignoreEnchanted, this.talismans);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetSwapBack();
        this.hadTotemInOffhand =
                mc.player != null && mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (mc.player != null && mc.player.isAlive() && mc.world != null) {
            if (this.bypassActive) {
                MovementManager.getInstance().lockMovement("AutoTotem");
                if (mc.currentScreen == null && !this.bypassSwapped && this.bypassSlot != -1) {
                    if (mc.interactionManager != null && mc.getNetworkHandler() != null) {
                        mc.interactionManager.clickSlot(
                                0, this.bypassSlot, 40, SlotActionType.SWAP, mc.player);
                        mc.getNetworkHandler()
                                .sendPacket(
                                        new CloseHandledScreenC2SPacket(
                                                mc.player.currentScreenHandler.syncId));
                    }

                    this.bypassSwapped = true;
                }

                if (this.swapWatch.finished(50.0)) {
                    MovementManager.getInstance().unlockMovement("AutoTotem");
                    this.bypassActive = false;
                    this.bypassSwapped = false;
                    if (this.isSwappingBack) {
                        this.resetSwapBack();
                    } else {
                        this.autoTotemSwapped = true;
                        this.lastSwapTime = System.currentTimeMillis();
                    }

                    this.bypassSlot = -1;
                }
            } else {
                this.nonEnchantedTotems =
                        (int)
                                IntStream.range(0, 36)
                                        .mapToObj(slot -> mc.player.getInventory().getStack(slot))
                                        .filter(
                                                s ->
                                                        s.isOf(Items.TOTEM_OF_UNDYING)
                                                                && !s.hasEnchantments())
                                        .count();
                this.checkNotifications();
                boolean currentOffhandTotem =
                        mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
                boolean totemLost =
                        this.totemPopped
                                || !this.isSwappingBack
                                        && this.hadTotemInOffhand
                                        && !currentOffhandTotem;
                if (totemLost && !this.oldOffhandItem.isEmpty()) {
                    this.totemPopped = false;
                    boolean coolingDown = this.isTotemCoolingDown();
                    if (coolingDown) {
                        this.performReturn();
                        this.hadTotemInOffhand =
                                mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
                    } else {
                        int totemSlot = this.findNonEnchantedTotemSlot();
                        boolean needTotem = this.canSwap() && totemSlot >= 0;
                        if (needTotem) {
                            this.takeTotem(totemSlot);
                            this.hadTotemInOffhand = true;
                        } else {
                            this.performReturn();
                            this.hadTotemInOffhand =
                                    mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
                        }
                    }
                } else {
                    if (this.totemPopped) {
                        this.totemPopped = false;
                    }

                    if ("Spookytime".equalsIgnoreCase(this.mode.get())) {
                        this.doBypass();
                    } else if ("Обычный".equalsIgnoreCase(this.mode.get())) {
                        this.doNormal();
                    }

                    this.hadTotemInOffhand =
                            mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
                }
            }
        } else {
            if (this.lockHeld || this.bypassActive) {
                MovementManager.getInstance().unlockMovement("AutoTotem");
                this.lockHeld = false;
                this.bypassActive = false;
                this.bypassSwapped = false;
                this.bypassSlot = -1;
            }

            this.totemPopped = false;
            this.resetSwapBack();
            this.hadTotemInOffhand = false;
        }
    }

    @EventInit
    public void onPacket(EventPacket e) {
        if (!e.isSend()
                && mc.world != null
                && mc.player != null
                && e.getPacket() instanceof EntityStatusS2CPacket statusPacket
                && statusPacket.getStatus() == 35) {
            Entity entity = statusPacket.getEntity(mc.world);
            if (entity == mc.player) {
                this.totemPopped = true;
            }
        }
    }

    private void doBypass() {
        int totemSlot = this.findNonEnchantedTotemSlot();
        boolean hasTotemInHands = this.isTotemInHands();
        boolean canTakeTotem = this.canSwap() && totemSlot >= 0 && !hasTotemInHands;
        if (canTakeTotem) {
            this.saveOldItemIfNeeded(totemSlot);
            this.takeTotemBypass(totemSlot);
        }
    }

    private void doNormal() {
        int totemSlot = this.findNonEnchantedTotemSlot();
        boolean hasTotemInHands = this.isTotemInHands();
        boolean canTakeTotem = this.canSwap() && totemSlot >= 0 && !hasTotemInHands;
        if (canTakeTotem) {
            this.saveOldItemIfNeeded(totemSlot);
            this.takeTotemNormal(totemSlot);
        }
    }

    private void saveOldItemIfNeeded(int totemSlot) {
        if (this.oldOffhandItem.isEmpty() && mc.player != null) {
            ItemStack offhand = mc.player.getOffHandStack();
            if (!offhand.isEmpty() && !offhand.isOf(Items.TOTEM_OF_UNDYING)) {
                this.oldOffhandItem = offhand.copy();
                this.oldSlot = totemSlot;
            }
        }
    }

    private void takeTotem(int totemSlot) {
        if ("Spookytime".equalsIgnoreCase(this.mode.get())) {
            this.takeTotemBypass(totemSlot);
        } else {
            this.takeTotemNormal(totemSlot);
        }
    }

    private void takeTotemNormal(int totemSlot) {
        this.totemPopped = false;
        if (mc.interactionManager != null && mc.getNetworkHandler() != null && mc.player != null) {
            mc.interactionManager.clickSlot(0, totemSlot, 40, SlotActionType.SWAP, mc.player);
            this.autoTotemSwapped = true;
            this.lastSwapTime = System.currentTimeMillis();
            mc.getNetworkHandler()
                    .sendPacket(
                            new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
        }
    }

    private void takeTotemBypass(int totemSlot) {
        this.totemPopped = false;
        MovementManager.getInstance().lockMovement("AutoTotem");
        this.bypassActive = true;
        this.bypassSwapped = false;
        this.isSwappingBack = false;
        this.bypassSlot = totemSlot;
        this.swapWatch.reset();
    }

    private void performReturn() {
        if ("Spookytime".equalsIgnoreCase(this.mode.get())) {
            this.performReturnBypass();
        } else {
            this.performReturnNormal();
        }
    }

    private void performReturnNormal() {
        if (this.isOffhandHoldingOldItem()) {
            this.resetSwapBack();
        } else {
            int returnSlot = this.findOldItemSlot();
            if (returnSlot != -1
                    && mc.interactionManager != null
                    && mc.getNetworkHandler() != null
                    && mc.player != null) {
                mc.interactionManager.clickSlot(0, returnSlot, 40, SlotActionType.SWAP, mc.player);
                mc.getNetworkHandler()
                        .sendPacket(
                                new CloseHandledScreenC2SPacket(
                                        mc.player.currentScreenHandler.syncId));
            }

            this.resetSwapBack();
        }
    }

    private void performReturnBypass() {
        if (this.isOffhandHoldingOldItem()) {
            this.resetSwapBack();
        } else {
            int returnSlot = this.findOldItemSlot();
            if (returnSlot != -1) {
                MovementManager.getInstance().lockMovement("AutoTotem");
                this.bypassActive = true;
                this.bypassSwapped = false;
                this.isSwappingBack = true;
                this.bypassSlot = returnSlot;
                this.swapWatch.reset();
            } else {
                this.resetSwapBack();
            }
        }
    }

    private boolean isOffhandHoldingOldItem() {
        if (mc.player != null && !this.oldOffhandItem.isEmpty()) {
            ItemStack offhand = mc.player.getOffHandStack();
            return this.isSameItem(offhand, this.oldOffhandItem);
        } else {
            return false;
        }
    }

    private int findOldItemSlot() {
        if (mc.player != null && !this.oldOffhandItem.isEmpty()) {
            if (this.oldSlot >= 9 && this.oldSlot <= 44) {
                int invIndex = this.oldSlot >= 36 ? this.oldSlot - 36 : this.oldSlot;
                if (invIndex >= 0 && invIndex < 36) {
                    ItemStack stack = mc.player.getInventory().getStack(invIndex);
                    if (this.isSameItem(stack, this.oldOffhandItem)) {
                        return this.oldSlot;
                    }
                }
            }

            for (int slot = 0; slot < 36; slot++) {
                ItemStack stack = mc.player.getInventory().getStack(slot);
                if (this.isSameItem(stack, this.oldOffhandItem)) {
                    return slot < 9 ? slot + 36 : slot;
                }
            }

            return -1;
        } else {
            return -1;
        }
    }

    private boolean isSameItem(ItemStack s1, ItemStack s2) {
        if (s1 == null || s2 == null || s1.isEmpty() || s2.isEmpty()) {
            return false;
        } else if (!s1.isOf(s2.getItem())) {
            return false;
        } else {
            try {
                return s1.getName().getString().equals(s2.getName().getString());
            } catch (Throwable var4) {
                return true;
            }
        }
    }

    private void resetSwapBack() {
        this.oldOffhandItem = ItemStack.EMPTY;
        this.oldSlot = -1;
        this.totemPopped = false;
        this.isSwappingBack = false;
    }

    public boolean isTotemCoolingDown() {
        return this.isTotemCoolingDown(Items.TOTEM_OF_UNDYING.getDefaultStack());
    }

    public boolean isTotemCoolingDown(ItemStack stack) {
        if (mc.player == null) {
            return false;
        } else {
            try {
                return stack != null
                                && !stack.isEmpty()
                                && mc.player.getItemCooldownManager().isCoolingDown(stack)
                        ? true
                        : mc.player
                                .getItemCooldownManager()
                                .isCoolingDown(Items.TOTEM_OF_UNDYING.getDefaultStack());
            } catch (Throwable var3) {
                return false;
            }
        }
    }

    private int findNonEnchantedTotemSlot() {
        if (mc.player == null) {
            return -1;
        } else if (this.notInCooldown.get()
                && this.isTotemCoolingDown(Items.TOTEM_OF_UNDYING.getDefaultStack())) {
            return -1;
        } else {
            for (int slot = 0; slot < 36; slot++) {
                ItemStack s = mc.player.getInventory().getStack(slot);
                if (s.isOf(Items.TOTEM_OF_UNDYING)
                        && !s.hasEnchantments()
                        && (!this.notInCooldown.get() || !this.isTotemCoolingDown(s))) {
                    return slot < 9 ? slot + 36 : slot;
                }
            }

            if (!this.ignoreEnchanted.get()) {
                if (this.talismans.get("Мрак") || this.talismans.get("Тиран")) {
                    for (int slotx = 0; slotx < 36; slotx++) {
                        ItemStack s = mc.player.getInventory().getStack(slotx);
                        if (s.isOf(Items.TOTEM_OF_UNDYING)
                                && (!this.notInCooldown.get() || !this.isTotemCoolingDown(s))
                                && this.isMrakOrTiran(s)) {
                            return slotx < 9 ? slotx + 36 : slotx;
                        }
                    }
                }

                for (int slotxx = 0; slotxx < 36; slotxx++) {
                    ItemStack s = mc.player.getInventory().getStack(slotxx);
                    if (s.isOf(Items.TOTEM_OF_UNDYING)
                            && (!this.notInCooldown.get() || !this.isTotemCoolingDown(s))) {
                        return slotxx < 9 ? slotxx + 36 : slotxx;
                    }
                }
            }

            return -1;
        }
    }

    private boolean isMrakOrTiran(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            try {
                String name = stack.getName().getString().toLowerCase();
                return this.talismans.get("Мрак") && name.contains("мрак")
                        || this.talismans.get("Тиран") && name.contains("тиран");
            } catch (Throwable var3) {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean hasMrakTiranInInventory() {
        if (mc.player == null) {
            return false;
        } else {
            for (int slot = 0; slot < 36; slot++) {
                ItemStack s = mc.player.getInventory().getStack(slot);
                if (s.isOf(Items.TOTEM_OF_UNDYING) && this.isMrakOrTiran(s)) {
                    return true;
                }
            }

            return false;
        }
    }

    private boolean isAcceptableTotemInHand(ItemStack stack) {
        if (stack == null || !stack.isOf(Items.TOTEM_OF_UNDYING)) {
            return false;
        } else if (this.notInCooldown.get() && this.isTotemCoolingDown(stack)) {
            return false;
        } else if (this.ignoreEnchanted.get()) {
            return !stack.hasEnchantments();
        } else if (this.nonEnchantedTotems > 0) {
            return !stack.hasEnchantments();
        } else {
            return (this.talismans.get("Мрак") || this.talismans.get("Тиран")) && this.hasMrakTiranInInventory()
                    ? this.isMrakOrTiran(stack)
                    : true;
        }
    }

    private boolean isTotemInHands() {
        return mc.player == null
                ? false
                : this.isAcceptableTotemInHand(mc.player.getMainHandStack())
                        || this.isAcceptableTotemInHand(mc.player.getOffHandStack());
    }

    public boolean isTotemNeeded() {
        return this.enable && this.canSwap()
                ? !this.notInCooldown.get()
                        || !this.isTotemCoolingDown(Items.TOTEM_OF_UNDYING.getDefaultStack())
                : false;
    }

    public static boolean isTotemActiveOrNeeded() {
        AutoTotem at =
                Diadlo.get != null && Diadlo.get.manager != null
                        ? Diadlo.get.manager.get(AutoTotem.class)
                        : null;
        return at != null && at.isTotemNeeded();
    }

    public boolean canSwap() {
        if (mc.player == null) {
            return false;
        } else {
            boolean lowHealth =
                    mc.player.getHealth() + mc.player.getAbsorptionAmount()
                            <= this.health.get().floatValue();
            return this.elytraCheck()
                    || this.checkCrystal()
                    || this.checkTnt()
                    || this.checkTrident()
                    || this.checkFall()
                    || this.checkAnchor()
                    || this.checkMace()
                    || lowHealth;
        }
    }

    private boolean checkMace() {
        if (mc.player != null && mc.world != null && this.optMace.get()) {
            long now = System.currentTimeMillis();
            double maxDist = this.maceDistance.get();
            double maxDistSq = maxDist * maxDist;
            boolean foundThreat = false;

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player
                        && player.isAlive()
                        && !FriendStorage.isFriend(player.getName().getString())) {
                    boolean hasMace =
                            isMaceItem(player.getMainHandStack())
                                    || isMaceItem(player.getOffHandStack());
                    if (hasMace) {
                        double dx = player.getX() - mc.player.getX();
                        double dy = player.getY() - mc.player.getY();
                        double dz = player.getZ() - mc.player.getZ();
                        double horizontalDistSq = dx * dx + dz * dz;
                        if (!(horizontalDistSq > maxDistSq)
                                && !(dy < 0.0)
                                && !(dy > 35.0)
                                && !player.isOnGround()) {
                            boolean isDescending =
                                    player.getVelocity().y < -0.05
                                            || player.getY() - player.lastRenderY < -0.01;
                            boolean isGliding = player.isGliding();
                            if (isDescending || isGliding) {
                                boolean isHighDrop = dy >= 1.9;
                                boolean hasSmashFall = player.fallDistance >= 1.5;
                                boolean isElytraDive = isGliding && dy >= 1.0;
                                if (isHighDrop || hasSmashFall || isElytraDive) {
                                    foundThreat = true;
                                    break;
                                }
                            }
                        }
                    }
                }
            }

            if (foundThreat) {
                this.lastMaceThreatTime = now;
                return true;
            } else {
                return now - this.lastMaceThreatTime < 400L;
            }
        } else {
            return false;
        }
    }

    public static boolean isMaceItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        } else if (!stack.isOf(Items.MACE) && !(stack.getItem() instanceof MaceItem)) {
            String path = Registries.ITEM.getId(stack.getItem()).getPath().toLowerCase();
            if (path.contains("mace")) {
                return true;
            } else {
                String name = stack.getName().getString().toLowerCase();
                return name.contains("булава")
                        || name.contains("mace")
                        || name.contains("тяжел")
                        || name.contains("клинок");
            }
        } else {
            return true;
        }
    }

    public int getTotemCount() {
        if (mc.player == null) {
            return 0;
        } else {
            int count = 0;

            for (int i = 0; i < mc.player.getInventory().size(); i++) {
                if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                    count++;
                }
            }

            return count;
        }
    }

    private boolean checkAnchor() {
        return this.optAnchor.get() && this.getBlock(4.0F, Blocks.RESPAWN_ANCHOR) != null;
    }

    private boolean elytraCheck() {
        if (mc.player == null) {
            return false;
        } else {
            boolean hasElytra =
                    mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
                            && this.optElytra.get();
            return hasElytra
                    && mc.player.getHealth() + mc.player.getAbsorptionAmount()
                            <= this.elytraHealth.get().floatValue();
        }
    }

    private boolean checkFall() {
        return mc.player != null && this.optFall.get() && mc.player.fallDistance > 10.0;
    }

    private boolean checkCrystal() {
        if (mc.player != null && mc.world != null && this.optCrystal.get()) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof EndCrystalEntity
                        && mc.player.distanceTo(entity)
                                <= this.crystalDistance.get().floatValue()) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private boolean checkTnt() {
        if (mc.player != null && mc.world != null && this.optTnt.get()) {
            for (Entity entity : mc.world.getEntities()) {
                float dist = mc.player.distanceTo(entity);
                if ((entity instanceof TntEntity || entity instanceof TntMinecartEntity)
                        && dist <= this.tntDistance.get().floatValue()) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private boolean checkTrident() {
        if (mc.player != null && mc.world != null && this.optTrident.get()) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof TridentEntity
                        && mc.player.distanceTo(entity)
                                <= this.tridentDistance.get().floatValue()) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private BlockPos getBlock(float radius, Block block) {
        return mc.player != null && mc.world != null
                ? this.getSphere(mc.player.getBlockPos(), radius, 6, false, true, 0).stream()
                        .filter(pos -> mc.world.getBlockState(pos).getBlock() == block)
                        .min(
                                Comparator.comparingDouble(
                                        pos ->
                                                Math.sqrt(
                                                        mc.player.squaredDistanceTo(
                                                                pos.getX() + 0.5,
                                                                pos.getY() + 0.5,
                                                                pos.getZ() + 0.5))))
                        .orElse(null)
                : null;
    }

    private List<BlockPos> getSphere(
            BlockPos center,
            float radius,
            int height,
            boolean hollow,
            boolean sphere,
            int yOffset) {
        ArrayList<BlockPos> positions = new ArrayList<>();
        int cx = center.getX();
        int cy = center.getY();
        int cz = center.getZ();

        for (int x = cx - (int) radius; x <= cx + radius; x++) {
            for (int z = cz - (int) radius; z <= cz + radius; z++) {
                int y = sphere ? cy - (int) radius : cy;

                while (true) {
                    float f2 = sphere ? cy + radius : cy + height;
                    if (!(y < f2)) {
                        break;
                    }

                    double dist2 =
                            (cx - x) * (cx - x)
                                    + (cz - z) * (cz - z)
                                    + (sphere ? (cy - y) * (cy - y) : 0);
                    if (dist2 < radius * radius
                            && (!hollow || dist2 >= (radius - 1.0F) * (radius - 1.0F))) {
                        positions.add(new BlockPos(x, y + yOffset, z));
                    }

                    y++;
                }
            }
        }

        return positions;
    }

    private void checkNotifications() {
        if (mc.player != null) {
            boolean totemInHands = this.isTotemInHands();
            boolean lowHealth =
                    mc.player.getHealth() + mc.player.getAbsorptionAmount()
                            <= this.health.get().floatValue();
            boolean crystalNearby = this.checkCrystal();
            boolean tntNearby = this.checkTnt();
            boolean tridentNearby = this.checkTrident();
            long now = System.currentTimeMillis();
            if (this.autoTotemSwapped
                    && totemInHands
                    && now - this.lastSwapTime < 1000L
                    && this.hasAnyTotemInInventory()) {
                this.autoTotemSwapped = false;
            }

            this.lastTotemInHand = totemInHands;
            this.lastLowHealth = lowHealth;
            this.lastCrystalNearby = crystalNearby;
            this.lastTntNearby = tntNearby;
            this.lastTridentNearby = tridentNearby;
        }
    }

    private boolean hasAnyTotemInInventory() {
        if (mc.player == null) {
            return false;
        } else {
            for (int i = 0; i < 36; i++) {
                if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                    return true;
                }
            }

            return false;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.lockHeld || this.bypassActive) {
            MovementManager.getInstance().unlockMovement("AutoTotem");
            this.lockHeld = false;
            this.bypassActive = false;
            this.bypassSwapped = false;
            this.bypassSlot = -1;
        }

        this.totemPopped = false;
        this.lastMaceThreatTime = 0L;
        this.resetSwapBack();
        this.hadTotemInOffhand = false;
    }
}
