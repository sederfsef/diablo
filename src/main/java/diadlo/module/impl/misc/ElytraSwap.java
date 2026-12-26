package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;

import diadlo.event.EventInit;
import diadlo.event.input.KeyInputEvent;
import diadlo.event.input.MouseButtonEvent;
import diadlo.event.lifecycle.ClientTickEvent;
import diadlo.event.player.EventInput;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.utils.player.InventoryUtil;
import diadlo.utils.player.MoveUtil;

@IModule(
        name = "ElytraSwap",
        description = "Позволяет быстро одеть или снять элитру, упрощая полёт и манипуляции с ней",
        category = Category.MOVEMENT,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ElytraSwap extends Module {
    private final BooleanSetting advanced = new BooleanSetting("Дополнительно", true);
    private final BindSettings keySwap = new BindSettings("Кнопка свапа", -1);
    private final BooleanSetting equipchestplate =
            new BooleanSetting("Снимать элитры при приземлении", false);
    private final BindSettings fireworkKey = new BindSettings("Кнопка фейера", -1);
    private final BooleanSetting autoFly = new BooleanSetting("Автоматически взлетать", true);
    private final BooleanSetting usefirework =
            new BooleanSetting("Автоматически использовать феерверк", false)
                    .hidden(() -> !this.autoFly.get());
    private final BooleanSetting matrixBypass = new BooleanSetting("Остановка при свапе", true);
    private final ModeSetting flightProfile = new ModeSetting("Режим взлёта", "Spookytime", "Spookytime", "SpaceTime");
    private final BooleanSetting autoFlyCmd = new BooleanSetting("Авто /fly при свапе", false);
    private boolean swapRequested = false;
    private boolean fireworkUsed = false;
    private boolean wasOnGround = false;
    private boolean wasInElytraFlight = false;
    private int tickswap = 0;
    private int flyCmdDelay = -1;
    private int glideAttempts, requestAge = Integer.MIN_VALUE, glideTicks;
    private volatile long takeoffPausedUntil;
    private net.minecraft.client.network.ClientPlayerEntity flightOwner;
    private volatile boolean reportedAirborne;
    private int equippedAge = -1;
    private String previousProfile;

    private FlightProfile profile() {
        if (!advanced.get()) return FlightProfile.VANILLA;
        return switch (flightProfile.get()) {
            case "Spookytime" -> FlightProfile.VANILLA;
            case "SpaceTime" -> FlightProfile.GRIM;
            default -> FlightProfile.GRIM;
        };
    }
    // These are conservative client timings, not server detection thresholds.
    private enum FlightProfile {
        VANILLA(10, 3, 2, 1, 1500),
        GRIM(20, 1, 4, 3, 5000),
        MATRIX(15, 2, 3, 2, 4000);
        final int requestInterval, attempts, rocketWait, equipmentWait, correctionPauseMs;
        FlightProfile(int interval, int attempts, int rocketWait, int equipmentWait, int pause) {
            this.requestInterval=interval; this.attempts=attempts;
            this.rocketWait=rocketWait; this.equipmentWait=equipmentWait; this.correctionPauseMs=pause;
        }
    }

    private void resetFlight() {
        glideAttempts = 0;
        requestAge = Integer.MIN_VALUE;
        glideTicks = 0;
        fireworkUsed = false;
        flightOwner = null;
        reportedAirborne = false;
        equippedAge = -1;
    }
    @Override public void onEnable() {
        resetFlight();
        takeoffPausedUntil = 0;
        super.onEnable();
    }
    @Override public void onDisable() {
        super.onDisable();
        resetFlight();
        swapRequested = false;
        flyCmdDelay = -1;
        tickswap = 0;
        wasInElytraFlight = false;
        wasOnGround = false;
    }
    @EventInit public void onWorldChange(diadlo.event.impl.EventChangeWorld event) {
        resetFlight();
        swapRequested = false;
        flyCmdDelay = -1;
        wasInElytraFlight = false;
        wasOnGround = false;
    }
    @EventInit(4) public void onPacket(diadlo.event.impl.EventPacket event) {
        if (!enable) return;
        if (event.isSend() && !event.isCancelled()
                && event.getPacket() instanceof net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket move) {
            reportedAirborne = !move.isOnGround();
        }
        if (event.isReceive() && (event.getPacket() instanceof net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket
                || event.getPacket() instanceof net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket
                || event.getPacket() instanceof net.minecraft.network.packet.s2c.play.GameJoinS2CPacket)) {
            reportedAirborne = false;
            takeoffPausedUntil = System.nanoTime() + profile().correctionPauseMs * 1_000_000L;
        }
    }

    public ElytraSwap() {
        equipchestplate.hidden(() -> !advanced.get());
        fireworkKey.hidden(() -> !advanced.get());
        matrixBypass.hidden(() -> !advanced.get());
        flightProfile.hidden(() -> !advanced.get());
        autoFlyCmd.hidden(() -> !advanced.get());
        this.addSettings(
                this.keySwap,
                this.equipchestplate,
                this.fireworkKey,
                this.autoFly,
                this.flightProfile,
                this.usefirework,
                this.matrixBypass,
                this.autoFlyCmd);
    }

    @EventInit
    public void onTick(ClientTickEvent event) {
        if (!enable) return;
        if (mc.player != null && mc.world != null) {
            if (this.tickswap > 0) {
                this.tickswap--;
            }

            if (!advanced.get()) this.flyCmdDelay = -1;
            if (this.flyCmdDelay > 0) {
                this.flyCmdDelay--;
                if (this.flyCmdDelay == 2) {
                    if (mc.getNetworkHandler() != null) {
                        mc.getNetworkHandler().sendChatCommand("fly");
                    }
                } else if (this.flyCmdDelay == 0) {
                    if (mc.getNetworkHandler() != null) {
                        mc.getNetworkHandler().sendChatCommand("speed 10");
                    }

                    this.flyCmdDelay = -1;
                }
            }

            if (this.swapRequested && (!this.matrixBypass.get() || !MoveUtil.isMoving())) {
                boolean wasElytra =
                        mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
                this.executeSwap();
                this.swapRequested = false;
                if (mc.getNetworkHandler() != null && mc.player.currentScreenHandler != null) {
                    mc.getNetworkHandler()
                            .sendPacket(
                                    new CloseHandledScreenC2SPacket(
                                            mc.player.currentScreenHandler.syncId));
                }

                if (advanced.get() && !wasElytra && this.autoFlyCmd.get()) {
                    this.flyCmdDelay = 3;
                }
            }

            if (mc.player.isGliding()) {
                this.wasInElytraFlight = true;
            }

            if (advanced.get() && this.equipchestplate.get()) {
                if (mc.player.isOnGround()
                        && !this.wasOnGround
                        && this.wasInElytraFlight
                        && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                    int chestSlot = InventoryUtil.getChestPlateSlot();
                    if (chestSlot != -1) {
                        InventoryUtil.moveToArmor(chestSlot, 6);
                    } else {
                        InventoryUtil.pickupItem(6, 0);
                        int emptySlot = InventoryUtil.findEmptyInventorySlot();
                        if (emptySlot != -1) {
                            InventoryUtil.pickupItem(emptySlot, 0);
                        }
                    }

                    this.wasInElytraFlight = false;
                }

                this.wasOnGround = mc.player.isOnGround();
            }

            updateTakeoff();
        }
    }

    private void updateTakeoff() {
        ItemStack chest = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        boolean usable = chest.isOf(Items.ELYTRA) && chest.getDamage() < chest.getMaxDamage() - 1;
        if (flightOwner != mc.player || !profile().name().equals(previousProfile)) {
            resetFlight();
            flightOwner = mc.player;
            previousProfile = profile().name();
        }
        FlightProfile profile = profile();
        if (!autoFly.get() || !usable || !mc.player.isAlive() || mc.currentScreen != null
                || mc.player.hasVehicle() || mc.player.isTouchingWater() || mc.player.isInLava()
                || mc.player.getAbilities().flying || diadlo.module.impl.movement.AirStuck.isActive()
                || mc.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.LEVITATION)) {
            resetFlight();
            return;
        }
        if (mc.player.isGliding()) {
            wasInElytraFlight = true;
            glideAttempts = 0;
            if (++glideTicks >= profile.rocketWait && usefirework.get() && !fireworkUsed
                    && !mc.player.isUsingItem() && System.nanoTime() >= takeoffPausedUntil) {
                InventoryUtil.inventorySwapClick(Items.FIREWORK_ROCKET);
                fireworkUsed = true;
            }
            return;
        }
        glideTicks = 0;
        if (equippedAge < 0) equippedAge = mc.player.age;
        if (System.nanoTime() < takeoffPausedUntil || swapRequested || tickswap > 0
                || mc.player.isUsingItem() || mc.player.age - equippedAge < profile.equipmentWait) return;
        if (mc.player.isOnGround()) {
            glideAttempts = 0;
            fireworkUsed = false;
            requestAge = Integer.MIN_VALUE;
            mc.player.jump();
            return;
        }
        // Request gliding only after the jump apex, not on every airborne tick.
        if (mc.player.getVelocity().y >= 0 || mc.player.isClimbing()
                || !reportedAirborne || glideAttempts >= profile.attempts) return;
        if (requestAge != Integer.MIN_VALUE && mc.player.age - requestAge < profile.requestInterval) return;
        if (mc.getNetworkHandler() != null && mc.player.checkGliding()) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            requestAge = mc.player.age;
            glideAttempts++;
        }
    }

    @EventInit
    public void onKey(KeyInputEvent event) {
        if (event.action() == 1 && mc.currentScreen == null) {
            this.handleKeyOrMouse(event.key());
        }
    }

    @EventInit
    public void onMouse(MouseButtonEvent event) {
        if (event.action() == 1 && mc.currentScreen == null) {
            this.handleKeyOrMouse(-100 - event.button());
        }
    }

    private void handleKeyOrMouse(int keyCode) {
        if (this.keySwap.get() != -1 && keyCode == this.keySwap.get()) {
            boolean hasElytra = InventoryUtil.getSlot(Items.ELYTRA) != -1;
            boolean hasChestplate = InventoryUtil.getChestPlateSlot() != -1;
            if (!hasElytra && !hasChestplate) {
                return;
            }

            this.tickswap = 2;
            this.swapRequested = true;
            resetFlight();
        }

        if (advanced.get() && this.fireworkKey.get() != -1 && keyCode == this.fireworkKey.get()) {
            InventoryUtil.inventorySwapClick(Items.FIREWORK_ROCKET);
        }
    }

    @EventInit
    public void onInput(EventInput eventInput) {
        if (this.matrixBypass.get() && this.tickswap > 0) {
            eventInput.setForward(0.0F);
            eventInput.setStrafe(0.0F);
            eventInput.setSneak(false);
            eventInput.setJump(false);
        }
    }

    private void executeSwap() {
        if (mc.player != null) {
            int targetSlot;
            if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                targetSlot = InventoryUtil.getChestPlateSlot();
            } else {
                targetSlot = InventoryUtil.getSlot(Items.ELYTRA);
            }

            if (targetSlot != -1) {
                InventoryUtil.moveToArmor(targetSlot, 6);
            }
        }
    }
}
