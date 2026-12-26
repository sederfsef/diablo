package diadlo.module.impl.combat;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPosition;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TrackedPosition;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.BundlePacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.*;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@IModule(name = "BackTrack", description = "Задержка пакетов и позиции цели", category = Category.COMBAT, bind = -1)
public final class BackTrack extends Module {
    private final ModeSetting mode = new ModeSetting("Mode", "FunTime", "Default", "SpookyTime", "FunTime");
    private final SliderSetting delay = new SliderSetting("Packet delay", 120, 50, 1500, 10);
    private final SliderSetting range = new SliderSetting("Target distance", 6, 3, 12, .1);
    private final BooleanSetting longHold = new BooleanSetting("Long hold", false);
    private final SliderSetting holdTime = new SliderSetting("Hold time", 5, .5, 10, .5);
    private final SliderSetting holdCooldown = new SliderSetting("Hold cooldown", 250, 50, 1000, 50);
    private final SliderSetting minRange = new SliderSetting("Min range", 0, 0, 4, .1);
    private final SliderSetting maxRange = new SliderSetting("Max range", 6, 3, 6, .1);
    private final SliderSetting recoil = new SliderSetting("Recoil", 500, 0, 500, 20);
    private final BooleanSetting strictReach = new BooleanSetting("Strict reach", true);
    private final BooleanSetting onlyAura = new BooleanSetting("Only aura target", true);
    private final BooleanSetting onlyRetreating = new BooleanSetting("Only retreating", false);
    private final BooleanSetting flushApproach = new BooleanSetting("Flush on approach", true);
    private final BooleanSetting flushKnockback = new BooleanSetting("Flush on knockback", true);
    private final BooleanSetting showReal = new BooleanSetting("Show real position", true);
    private final BackTrackQueue<Packet<?>, ClientPlayNetworkHandler> held = new BackTrackQueue<>();
    private final BackTrackBox renderer = new BackTrackBox();
    private LivingEntity target;
    private Box frozenBox;
    private long frozenAt, cycleAt, cooldownUntil, recoilAt;
    private boolean holding, pendingFlush;
    private String previousMode;

    public BackTrack() {
        delay.hidden(() -> mode.is("SpookyTime") || (mode.is("FunTime") && longHold.get()));
        range.hidden(() -> mode.is("FunTime"));
        longHold.hidden(() -> !mode.is("FunTime"));
        holdTime.hidden(() -> !mode.is("FunTime") || !longHold.get());
        holdCooldown.hidden(() -> !mode.is("FunTime") || !longHold.get());
        minRange.hidden(() -> !mode.is("FunTime")); maxRange.hidden(() -> !mode.is("FunTime"));
        recoil.hidden(() -> !mode.is("FunTime")); strictReach.hidden(() -> !mode.is("FunTime"));
        onlyAura.hidden(() -> !mode.is("FunTime")); onlyRetreating.hidden(() -> !mode.is("FunTime"));
        flushApproach.hidden(() -> !mode.is("FunTime")); flushKnockback.hidden(() -> !mode.is("FunTime"));
        addSettings(mode, delay, range, longHold, holdTime, holdCooldown, minRange, maxRange,
                recoil, strictReach, onlyAura, onlyRetreating, flushApproach, flushKnockback, showReal);
    }

    @Override public synchronized void onDisable() {
        release(Long.MAX_VALUE);
        clear();
        super.onDisable();
    }
    @EventInit public synchronized void changeWorld(EventChangeWorld event) { clear(); }
    private void clear() {
        held.clear(); target = null; frozenBox = null; holding = pendingFlush = false;
        cycleAt = frozenAt = cooldownUntil = recoilAt = 0;
        renderer.reset();
    }
    private boolean valid(LivingEntity entity) {
        if (entity == null || entity == mc.player || !entity.isAlive() || entity.isRemoved()
                || entity.isSpectator() || entity instanceof ArmorStandEntity || mc.world == null
                || mc.world.getEntityById(entity.getId()) != entity) return false;
        return !(entity instanceof PlayerEntity player) || Diadlo.get.friendManager == null
                || !Diadlo.get.friendManager.isFriend(player.getName().getString());
    }
    private LivingEntity chooseTarget() {
        Entity aura = AttackAura.getTarget();
        if (!mode.is("FunTime")) {
            return aura instanceof PlayerEntity player && valid(player)
                    && distance(mc.player.getEyePos(), player.getBoundingBox()) <= range.get() + 3 ? player : null;
        }
        if (aura instanceof LivingEntity living && valid(living)) return living;
        if (onlyAura.get()) return null;
        double maximum = Math.max(minRange.get(), maxRange.get());
        if (!held.isEmpty() && valid(target)
                && distance(mc.player.getEyePos(), target.getBoundingBox()) <= maximum + .5) return target;
        LivingEntity best = null;
        double bestScore = Double.POSITIVE_INFINITY;
        double limit = maximum + 1;
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || !valid(living)) continue;
            double separation = distance(mc.player.getEyePos(), living.getBoundingBox());
            if (separation > limit) continue;
            double score = separation - (living instanceof PlayerEntity ? 100 : 0);
            if (score < bestScore) { bestScore = score; best = living; }
        }
        return best;
    }
    @EventInit public synchronized void update(EventUpdate event) {
        long now = System.nanoTime();
        if (mc.world == null || mc.player == null || mc.getNetworkHandler() == null || !mc.player.isAlive()
                || mc.player.isSpectator() || mc.getNetworkHandler().getConnection().isLocal()) { clear(); return; }
        if (!mode.get().equals(previousMode)) {
            release(Long.MAX_VALUE); clear(); previousMode = mode.get();
        }
        if (pendingFlush) { pendingFlush = false; flush(now); }
        LivingEntity next = chooseTarget();
        if (next != target) { flush(now); target = next; frozenBox = null; cycleAt = 0; }
        if (!valid(target)) { flush(now); target = null; frozenBox = null; return; }
        Vec3d eye = mc.player.getEyePos();
        double visible = distance(eye, target.getBoundingBox());
        if (mode.is("SpookyTime")) {
            holding = false; release(Long.MAX_VALUE);
            if (target instanceof PlayerEntity && visible <= range.get()) {
                long lifetime = Math.min(4_500_000_000L, Math.max(800_000_000L, Math.round(range.get() * 550) * 1_000_000L));
                if (frozenBox == null) { frozenBox = target.getBoundingBox(); frozenAt = now; }
                else if (now - frozenAt >= lifetime) frozenBox = null;
            } else frozenBox = null;
            return;
        }
        Vec3d real = realPosition(target);
        if (real == null) { flush(now); return; }
        double actual = distance(eye, target.getBoundingBox().offset(real.subtract(target.getEntityPos())));
        if (mode.is("Default")) {
            Vec3d away = target.getEntityPos().subtract(mc.player.getEntityPos());
            double horizontal = Math.sqrt(away.x * away.x + away.z * away.z);
            Vec3d velocity = target.getVelocity();
            boolean retreating = horizontal > 1e-4 && (velocity.x * away.x + velocity.z * away.z) / horizontal > .03;
            holding = visible <= range.get() && actual <= range.get() + 3
                    && actual >= visible - .02 && (actual > visible + .02 || retreating);
            if (holding) {
                if (cycleAt == 0) cycleAt = now;
                else if (now - cycleAt >= millis(delay.get())) { holding = false; cycleAt = 0; }
            } else cycleAt = 0;
            if (!holding) release(Long.MAX_VALUE);
            return;
        }
        double low = Math.min(minRange.get(), maxRange.get());
        double high = Math.max(minRange.get(), maxRange.get());
        double reach = strictReach.get() ? 2.98 : high;
        boolean inRange = (visible >= low && visible <= reach) || (!held.isEmpty() && visible <= reach + .2);
        holding = inRange && now >= cooldownUntil && now - recoilAt >= millis(recoil.get())
                && (!strictReach.get() || visible <= 3.18) && visible <= high + .5 && actual <= high + .25;
        if (!held.isEmpty() && flushApproach.get() && actual <= 3.08 && actual + .25 < visible) holding = false;
        if (!held.isEmpty() && onlyRetreating.get() && actual + .08 < visible) holding = false;
        if (!holding) { flush(now); return; }
        if (longHold.get()) {
            if (!held.isEmpty() && now - held.peekFirst().received() >= (long) (holdTime.get() * 1e9)) flush(now);
        } else release(now - millis(delay.get()));
    }
    private static long millis(double value) { return (long) (value * 1_000_000); }
    private void flush(long now) {
        holding = false;
        if (!held.isEmpty() && mode.is("FunTime") && longHold.get()) cooldownUntil = now + millis(holdCooldown.get());
        release(Long.MAX_VALUE);
    }
    @SuppressWarnings({"rawtypes", "unchecked"}) private void release(long through) {
        BackTrackQueue.Entry<Packet<?>, ClientPlayNetworkHandler> packet;
        while ((packet = held.poll(through, mc.getNetworkHandler())) != null) {
            if (mc.world != null) {
                ((Packet) packet.packet()).apply((PacketListener) packet.listener());
            }
        }
    }
    @EventInit public synchronized void packet(EventPacket event) {
        if (!event.isReceive() || event.isCancelled() || mc.player == null || mc.world == null
                || mc.getNetworkHandler() == null || mode.is("SpookyTime") || (!holding && held.isEmpty())) return;
        Packet<?> packet = event.getPacket();
        long now = System.nanoTime();
        Action action = classify(packet);
        if (action == Action.FLUSH || action == Action.RECOIL) {
            if (action == Action.RECOIL) recoilAt = now;
            holding = false;
            pendingFlush = true;
            if (!held.isEmpty()) {
                held.add(packet, mc.getNetworkHandler(), now, 4096);
                event.cancel();
            }
            return;
        }
        if (mode.is("FunTime") && action != Action.HOLD) return;
        int limit = mode.is("FunTime") ? (longHold.get() ? 2048 : 220) : 4096;
        if (held.add(packet, mc.getNetworkHandler(), now, limit)) {
            recoilAt = now; holding = false; pendingFlush = true;
        }
        event.cancel();
    }
    private enum Action { PASS, HOLD, FLUSH, RECOIL }
    private Action classify(Packet<?> packet) {
        if (packet instanceof BundlePacket<?> bundle) {
            Action result = Action.PASS;
            for (Packet<?> child : bundle.getPackets()) {
                Action action = classify(child);
                if (action.ordinal() > result.ordinal()) result = action;
            }
            return result;
        }
        if (packet instanceof DisconnectS2CPacket || packet instanceof PlayerRespawnS2CPacket
                || packet instanceof GameJoinS2CPacket) return Action.FLUSH;
        if (!mode.is("FunTime")) return Action.PASS;
        if (packet instanceof PlayerPositionLookS2CPacket) return Action.RECOIL;
        if (target != null && packet instanceof EntitiesDestroyS2CPacket destroy
                && destroy.getEntityIds().contains(target.getId())) return Action.FLUSH;
        if (flushKnockback.get() && ((packet instanceof EntityVelocityUpdateS2CPacket velocity
                && velocity.getEntityId() == mc.player.getId() && velocity.getVelocity().lengthSquared() > 0)
                || (packet instanceof ExplosionS2CPacket explosion
                && explosion.playerKnockback().filter(v -> v.lengthSquared() > 0).isPresent()))) return Action.RECOIL;
        if (target == null) return Action.PASS;
        if (packet instanceof EntityS2CPacket move && move.getEntity(mc.world) == target) return Action.HOLD;
        if (packet instanceof EntityPositionS2CPacket teleport && teleport.entityId() == target.getId()) return Action.HOLD;
        if (packet instanceof EntityPositionSyncS2CPacket sync && sync.id() == target.getId()) return Action.HOLD;
        if (packet instanceof EntityVelocityUpdateS2CPacket velocity && velocity.getEntityId() == target.getId()) return Action.HOLD;
        return Action.PASS;
    }
    private Vec3d realPosition(LivingEntity entity) {
        TrackedPosition codec = new TrackedPosition(); codec.setPos(entity.getTrackedPosition().getPos());
        Vec3d result = codec.getPos();
        for (BackTrackQueue.Entry<Packet<?>, ClientPlayNetworkHandler> packet : held) {
            result = decode(packet.packet(), entity, codec, result);
            if (result == null) return null;
        }
        return result;
    }
    private Vec3d decode(Packet<?> packet, LivingEntity entity, TrackedPosition codec, Vec3d position) {
        if (packet instanceof BundlePacket<?> bundle) {
            for (Packet<?> child : bundle.getPackets()) {
                position = decode(child, entity, codec, position);
                if (position == null) return null;
            }
        } else if (packet instanceof EntitiesDestroyS2CPacket destroy && destroy.getEntityIds().contains(entity.getId())) return null;
        else if (packet instanceof EntityS2CPacket move && move.getEntity(mc.world) == entity && move.isPositionChanged()) {
            position = BackTrackGeometry.applyRelative(codec, move.getDeltaX(), move.getDeltaY(), move.getDeltaZ());
        } else if (packet instanceof EntityPositionSyncS2CPacket sync && sync.id() == entity.getId()) {
            position = sync.values().position(); codec.setPos(position);
        } else if (packet instanceof EntityPositionS2CPacket teleport && teleport.entityId() == entity.getId()) {
            EntityPosition base = new EntityPosition(position, entity.getVelocity(), entity.getYaw(), entity.getPitch());
            position = EntityPosition.apply(base, teleport.change(), teleport.relatives()).position(); codec.setPos(position);
        }
        return position;
    }
    public synchronized boolean isTracking(Entity entity) {
        return enable && entity == target && (mode.is("SpookyTime") ? frozenBox != null : holding || !held.isEmpty());
    }
    public synchronized void onAuraTarget(LivingEntity entity) {
        if (!enable || !mode.is("SpookyTime") || target == entity) return;
        target = entity;
        frozenBox = null;
        if (entity instanceof PlayerEntity && valid(entity) && mc.player != null
                && mc.getNetworkHandler() != null && !mc.getNetworkHandler().getConnection().isLocal()
                && distance(mc.player.getEyePos(), entity.getBoundingBox()) <= range.get()) {
            frozenBox = entity.getBoundingBox();
            frozenAt = System.nanoTime();
        }
    }
    public synchronized Box attackBox(Entity entity) {
        return enable && entity == target && mode.is("SpookyTime") && frozenBox != null ? frozenBox : entity.getBoundingBox();
    }
    public synchronized Vec3d attackPosition(Entity entity) {
        if (!enable || entity != target || !mode.is("SpookyTime") || frozenBox == null) return null;
        return new Vec3d((frozenBox.minX + frozenBox.maxX) / 2, frozenBox.minY, (frozenBox.minZ + frozenBox.maxZ) / 2);
    }
    public static Vec3d aimPoint(Vec3d observer, Box bounds) {
        return BackTrackGeometry.aimPoint(observer, bounds);
    }
    private static double distance(Vec3d observer, Box bounds) { return BackTrackGeometry.distance(observer, bounds); }
    @EventInit public synchronized void render(EventRender3D event) {
        if (mc.player == null || mc.world == null) return;
        Box display = null;
        if (showReal.get() && valid(target)) {
            if (mode.is("SpookyTime")) display = frozenBox;
            else if (holding || !held.isEmpty()) {
                Vec3d real = realPosition(target);
                if (real != null && real.squaredDistanceTo(target.getEntityPos()) > .0025)
                    display = target.getBoundingBox().offset(real.subtract(target.getEntityPos()));
            }
        }
        renderer.draw(event, display);
    }
}

