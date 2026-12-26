package diadlo.module.impl.movement;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.event.lifecycle.ClientTickEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.impl.combat.GodMode;
import diadlo.module.impl.combat.MaceHelper;
import java.util.ArrayDeque;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientTickEndC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

@IModule(name = "AirStuck", description = "Фиксирует игрока в воздухе", category = Category.MOVEMENT)
public final class AirStuck extends Module {
    // Compatibility for callers of the old module: Nightix has neither setting.
    public final BooleanSetting waitWithMace = new BooleanSetting("Ждать с булавой", true);
    public AirStuck() { addSettings(waitWithMace); }
    public final BooleanSetting auraSync = new BooleanSetting("Aura", false);
    public final BooleanSetting maceUnstuckOnHit = new BooleanSetting("Mace", false);
    private final ArrayDeque<QueuedAction> actions = new ArrayDeque<>();
    private ClientPlayerEntity player;
    private ClientWorld world;
    private ClientPlayNetworkHandler connection;
    private Vec3d anchor;
    private boolean oldNoGravity, replaying;
    private volatile boolean corrected;
    private ClientPlayerEntity windPlayer;
    private ClientWorld windWorld;
    private int windTick;
    private boolean windRose;
    private float yaw, pitch, lastYaw, lastPitch;
    private boolean hasSentRotation;
    private int lastAnchorTick = Integer.MIN_VALUE;

    private record QueuedAction(Packet<?> packet, int tick) { }
    public static AirStuck getInstance() { return Diadlo.get == null || Diadlo.get.manager == null ? null : Diadlo.get.manager.get(AirStuck.class); }
    public static boolean isActive() { AirStuck value = getInstance(); return value != null && value.isFrozen(); }
    public boolean isFrozen() { return enable && player != null && player == mc.player && world == mc.world && connection == mc.getNetworkHandler(); }
    public boolean runPacketCritical(Runnable attack) { return false; }
    public boolean releaseForCriticalAttack() { return false; }
    public void setFrozen(boolean value) { if (!value && enable) setState(false); }

    @Override public void onEnable() {
        super.onEnable();
        if (mc.player == null) { setState(false); return; }
        GodMode god = Diadlo.get == null || Diadlo.get.manager == null ? null : Diadlo.get.manager.get(GodMode.class);
        if (god != null && god.enable) god.setState(false);
    }
    @Override public void onDisable() { stop(true); windPlayer = null; windWorld = null; super.onDisable(); }
    private boolean eligible() {
        return mc.player != null && mc.world != null && mc.getNetworkHandler() != null && mc.currentScreen == null
                && mc.player.isAlive() && !mc.player.isOnGround() && !mc.player.isTouchingWater()
                && !mc.player.isInLava() && !mc.player.isClimbing() && !mc.player.hasVehicle()
                && !mc.player.isSpectator() && !mc.player.getAbilities().flying && !mc.player.isGliding();
    }
    private void stop(boolean release) {
        if (player != null && player == mc.player && world == mc.world) player.setNoGravity(oldNoGravity);
        if (release && player != null && player == mc.player && world == mc.world && connection == mc.getNetworkHandler() && mc.isOnThread()) flush(); else actions.clear();
        player = null; world = null; connection = null; anchor = null;
        hasSentRotation = false; lastAnchorTick = Integer.MIN_VALUE;
    }
    private void freeze() {
        if (!isFrozen()) return;
        player.setPosition(anchor.x, anchor.y, anchor.z);
        player.setNoGravity(true);
        player.setVelocity(Vec3d.ZERO);
    }
    @EventInit public void tick(ClientTickEvent event) {
        if (mc.player == null || !mc.player.isAlive()) { setState(false); return; }
        if (mc.isPaused()) return;
        if (windPlayer != null) {
            if (windPlayer != mc.player || windWorld != mc.world || !windPlayer.isAlive()) { windPlayer = null; windWorld = null; }
            else if (windPlayer.getVelocity().y > 0) { windRose = true; return; }
            else if (!windRose && windPlayer.age - windTick < 10) return;
            else { windPlayer = null; windWorld = null; }
        }
        if (MaceHelper.windChargeActive) return;
        if (!eligible()) { stop(true); return; }
        if (!isFrozen()) {
            if (mc.player.getVelocity().y >= -0.05 || corrected) return;
            if (waitWithMace.get() && (mc.player.getMainHandStack().isOf(net.minecraft.item.Items.MACE) || mc.player.getOffHandStack().isOf(net.minecraft.item.Items.MACE))) {
                double ground = MaceHelper.getDistanceToGround(mc.player);
                if (ground > .07 && ground + mc.player.getVelocity().y > .07 && ground < 39.9) return;
            }
            player = mc.player; world = mc.world; connection = mc.getNetworkHandler();
            anchor = player.getEntityPos();
            oldNoGravity = player.hasNoGravity();
            yaw = player.getYaw(); pitch = player.getPitch(); hasSentRotation = false;
        }
        freeze();
    }
    @EventInit public void update(EventUpdate event) { if (isFrozen()) freeze(); }
    @EventInit public void changeWorld(EventChangeWorld event) { stop(false); windPlayer = null; windWorld = null; }
    @EventInit public void packet(EventPacket event) {
        if (!enable || replaying) return;
        Packet<?> packet = event.getPacket();
        if (event.isReceive() && packet instanceof PlayerPositionLookS2CPacket) {
            corrected = true; mc.execute(() -> { if (enable) setState(false); else stop(false); corrected = false; }); return;
        }
        if (!event.isSend() || event.isCancelled() || !isFrozen()) return;
        if (packet instanceof PlayerInteractItemC2SPacket use) {
            actions.removeIf(action -> player.age - action.tick() > 1); flush(); actions.clear();
            yaw = use.getYaw(); pitch = use.getPitch();
            if (player.getStackInHand(use.getHand()).isOf(net.minecraft.item.Items.WIND_CHARGE)) {
                ClientPlayerEntity prior = player; ClientWorld priorWorld = world;
                stop(true); windPlayer = prior; windWorld = priorWorld; windTick = prior.age; windRose = false;
            }
            return;
        }
        if (packet instanceof ClientTickEndC2SPacket) {
            actions.removeIf(action -> player.age - action.tick() > 1);
            sendAnchor(); flush(); return;
        }
        if (packet instanceof PlayerMoveC2SPacket move) {
            if (move.changesLook()) { yaw = move.getYaw(yaw); pitch = move.getPitch(pitch); }
            event.cancel(); return;
        }
        if (packet instanceof PlayerInteractEntityC2SPacket interact && isAttack(interact)) {
            sendAnchor();
        }

    }
    private static boolean isAttack(PlayerInteractEntityC2SPacket packet) {
        boolean[] attack = {false};
        packet.handle(new PlayerInteractEntityC2SPacket.Handler() {
            public void interact(Hand hand) { }
            public void interactAt(Hand hand, Vec3d pos) { }
            public void attack() { attack[0] = true; }
        });
        return attack[0];
    }
    private void sendAnchor() {
        if (!isFrozen() || (lastAnchorTick == player.age && hasSentRotation && yaw == lastYaw && pitch == lastPitch)) return;
        lastAnchorTick = player.age;
        if (!hasSentRotation || yaw != lastYaw || pitch != lastPitch) {
            Packet<?> movement = new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, player.isOnGround(), player.horizontalCollision);
            replaying = true;
            try { connection.sendPacket(movement); } finally { replaying = false; }
        }
        lastYaw = yaw; lastPitch = pitch; hasSentRotation = true;
    }
    private void flush() {
        if (connection == null || player == null) { actions.clear(); return; }
        replaying = true;
        try { while (!actions.isEmpty() && actions.peekFirst().tick() <= lastAnchorTick) connection.sendPacket(actions.removeFirst().packet()); }
        finally { replaying = false; }
    }
}
