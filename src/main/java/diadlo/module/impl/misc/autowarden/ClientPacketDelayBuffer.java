package diadlo.module.impl.misc.autowarden;

import io.netty.channel.ChannelFutureListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.particle.ParticleEffect;

import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerActionResponseS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;

import net.minecraft.util.collection.WeightedPool;
import net.minecraft.entity.Entity;

import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class ClientPacketDelayBuffer {
    public static final ClientPacketDelayBuffer INSTANCE;
    private final TickTaskScheduler delayTasks;
    private final MillisTimer teleportTimer;
    private final List inventorySnapshot;
    private final ConcurrentLinkedQueue pendingPackets;
    private volatile int delayTicks;
    private int delayProgressTicks;
    private Object lastPlayer;
    private Object lastLevel;

    private ClientPacketDelayBuffer() {
        ClassInitialization.ensureInitialized(TickTaskScheduler.class);

        this.delayTasks = new TickTaskScheduler();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.teleportTimer = new MillisTimer();
        ClassInitialization.ensureInitialized(ArrayList.class);

        ItemStack empty = ItemStack.EMPTY;
        List emptySlots = Collections.nCopies((byte) 46, empty);

        this.inventorySnapshot = new ArrayList(emptySlots);
        ClassInitialization.ensureInitialized(ConcurrentLinkedQueue.class);

        this.pendingPackets = new ConcurrentLinkedQueue();
    }

    public void updateWorld(MinecraftClient minecraft) {
        updateWorldBody(this, minecraft);
    }

    public void set_delay(int delayTicks) {
        set_delayBody(this, delayTicks);
    }

    public void reset() {
        resetBody(this);
    }

    public boolean isActive() {
        return isActiveBody(this);
    }

    public boolean isTimerDue() {
        return isTimerDueBody(this);
    }

    public ItemStack snapshotStack(int slot) {
        return (ItemStack) snapshotStackBody(this, slot);
    }

    public void tick(MinecraftClient minecraft) {
        tickBody(this, minecraft);
    }

    public boolean outgoing(ClientPlayNetworkHandler listener, Packet packet) {
        return outgoingBody(this, listener, packet);
    }

    public boolean incoming(ClientPlayNetworkHandler listener, Packet packet) {
        return incomingBody(this, listener, packet);
    }

    // $VF: synthetic method
    private boolean lambda$apply_delay$0(
            MinecraftClient minecraft, long nowMillis, int delayTicks, ReceivedPacket received) {
        return releaseAtTickDelay(this, minecraft, nowMillis, delayTicks, received);
    }

    // $VF: synthetic method
    private static void lambda$incoming$0(
            MinecraftClient minecraft,
            ClientPlayNetworkHandler listener,
            ExplosionS2CPacket explosion) {
        runExplosionEffects(minecraft, listener, explosion);
    }

    // $VF: synthetic method
    private void lambda$set_delay$0(int delayTicks) {
        assignDelayTicks(this, delayTicks);
    }

    // $VF: synthetic method
    private static Runnable createDelayTask(ClientPacketDelayBuffer buffer, int delayTicks) {
        return $vm$lambdaFactory$1175(buffer, delayTicks);
    }

    // $VF: synthetic method
    private static Runnable createExplosionEffectsTask(
            MinecraftClient minecraft,
            ClientPlayNetworkHandler listener,
            ExplosionS2CPacket explosion) {
        return $vm$lambdaFactory$1176(minecraft, listener, explosion);
    }

    // $VF: synthetic method
    private static Predicate<ReceivedPacket> createReleasePredicate(
            ClientPacketDelayBuffer buffer, MinecraftClient minecraft, long nowMillis, int delayTicks) {
        return $vm$lambdaFactory$1177(buffer, minecraft, nowMillis, delayTicks);
    }

    // $VF: synthetic method
    private static int classifyPacket(Packet packet, int restartIndex) {
        return $vm$typeSwitch$1(packet, restartIndex);
    }

    // $VF: synthetic method
    private static Consumer<Vec3d> createKnockbackConsumer(ClientPlayerEntity player) {
        return $vm$lambdaFactory$1178(player);
    }

    static {
        ClassInitialization.ensureInitialized(ClientPacketDelayBuffer.class);
        ClientPacketDelayBuffer var9 = new ClientPacketDelayBuffer();
        INSTANCE = var9;
    }

    public static boolean releaseAtTickDelay(
            Object buffer, Object minecraft, long nowMillis, int delayTicks, Object received) {
        long delayMillis = ((long) delayTicks) * 50L;
        return releasePacket(buffer, minecraft, received, nowMillis, delayMillis);
    }

    public static void runExplosionEffects(Object minecraft, Object listener, Object explosion) {
        playExplosionEffects(minecraft, listener, explosion);
    }

    public static void assignDelayTicks(Object buffer, int delayTicks) {
        ((ClientPacketDelayBuffer) buffer).delayTicks = delayTicks;
    }

    public static void resetBody(Object buffer) {
        TickTaskScheduler.resetBody(((ClientPacketDelayBuffer) buffer).delayTasks);

        ((ClientPacketDelayBuffer) buffer).delayTicks = 0;
        MinecraftClient minecraft = MinecraftClient.getInstance();

        applyDelay(buffer, minecraft, (byte) 0);
    }

    public static Object snapshotStackBody(Object buffer, int slot) {
        Object stackValue = ((ClientPacketDelayBuffer) buffer).inventorySnapshot.get(slot);
        return (ItemStack) stackValue;
    }

    public static boolean incomingBody(Object instance, Object listener, Object packet) {
        if (!isActiveBody(instance)) {
            return false;
        } else {
            MinecraftClient minecraft = MinecraftClient.getInstance();
            boolean contentPacketType = packet instanceof InventoryS2CPacket;
            if (!contentPacketType) {
                boolean slotPacketType = packet instanceof ScreenHandlerSlotUpdateS2CPacket;
                if (!slotPacketType) {
                    boolean motionPacketType = packet instanceof EntityVelocityUpdateS2CPacket;
                    if (motionPacketType) {
                        EntityVelocityUpdateS2CPacket motionPacket =
                                (EntityVelocityUpdateS2CPacket) packet;

                        if (minecraft.player == null) {
                            return false;
                        }

                        int entityId = motionPacket.getEntityId();

                        int id = minecraft.player.getId();
                        if (entityId != id) {
                            return false;
                        }
                    }

                    boolean motionType = packet instanceof EntityVelocityUpdateS2CPacket;
                    if (!motionType) {
                        boolean blockUpdateType = packet instanceof BlockUpdateS2CPacket;
                        if (!blockUpdateType) {
                            boolean sectionUpdateType =
                                    packet instanceof ChunkDeltaUpdateS2CPacket;
                            if (!sectionUpdateType) {
                                boolean blockAckType =
                                        packet instanceof PlayerActionResponseS2CPacket;
                                if (!blockAckType) {
                                    boolean explosionType =
                                            packet instanceof ExplosionS2CPacket;
                                    if (!explosionType) {
                                        return false;
                                    }
                                }
                            }
                        }
                    }

                    boolean explosionPacketType = packet instanceof ExplosionS2CPacket;
                    if (explosionPacketType) {
                        ExplosionS2CPacket explosion = (ExplosionS2CPacket) packet;
                        Runnable effectsTask =
                                createExplosionEffectsTask(
                                        minecraft, (ClientPlayNetworkHandler) listener, explosion);
                        minecraft.execute(effectsTask);
                    }

                    ConcurrentLinkedQueue queue =
                            ((ClientPacketDelayBuffer) instance).pendingPackets;
                    ClassInitialization.ensureInitialized(ReceivedPacket.class);
                    long receivedMillis = System.currentTimeMillis();
                    ReceivedPacket receivedPacket =
                            new ReceivedPacket(
                                    (Packet<?>) packet,
                                    (ClientPlayNetworkHandler) listener,
                                    receivedMillis);
                    queue.add(receivedPacket);
                    return true;
                }
            }

            ConcurrentLinkedQueue inventoryQueue =
                    ((ClientPacketDelayBuffer) instance).pendingPackets;
            ClassInitialization.ensureInitialized(ReceivedPacket.class);
            long inventoryReceivedMillis = System.currentTimeMillis();
            ReceivedPacket receivedPacket2 =
                    new ReceivedPacket(
                            (Packet<?>) packet,
                            (ClientPlayNetworkHandler) listener,
                            inventoryReceivedMillis);
            inventoryQueue.add(receivedPacket2);
            return false;
        }
    }

    public static boolean isActiveBody(Object buffer) {
        return (((ClientPacketDelayBuffer) buffer).delayTicks > 0)
                && MillisTimer.hasElapsedBody(
                        ((ClientPacketDelayBuffer) buffer).teleportTimer, 100L);
    }

    public static boolean isTimerDueBody(Object buffer) {
        return MillisTimer.isDueBody(((ClientPacketDelayBuffer) buffer).teleportTimer);
    }

    public static boolean outgoingBody(Object buffer, Object listener, Object packet) {
        MinecraftClient minecraft = MinecraftClient.getInstance();
        boolean teleportPacketType = packet instanceof TeleportConfirmC2SPacket;
        if (teleportPacketType) {
            applyDelay(buffer, minecraft, (byte) 0);

            MillisTimer.resetBody(((ClientPacketDelayBuffer) buffer).teleportTimer);
            return false;
        } else {
            boolean pongPacketType = packet instanceof CommonPongC2SPacket;
            if (!pongPacketType) return false;
            if (!isActiveBody(buffer)) return false;
            ConcurrentLinkedQueue queue = ((ClientPacketDelayBuffer) buffer).pendingPackets;
            ClassInitialization.ensureInitialized(ReceivedPacket.class);
            long receivedMillis = System.currentTimeMillis();
            ReceivedPacket receivedPacket =
                    new ReceivedPacket(
                            (Packet<?>) packet, (ClientPlayNetworkHandler) listener, receivedMillis);
            queue.add(receivedPacket);
            return true;
        }
    }

    public static void updateWorldBody(Object buffer, Object minecraft) {
        Object state = buffer;
        Object previousPlayer = ((ClientPacketDelayBuffer) buffer).lastPlayer;
        ClientPlayerEntity player = ((MinecraftClient) minecraft).player;
        if (previousPlayer == player) {
            Object previousLevel = ((ClientPacketDelayBuffer) buffer).lastLevel;
            ClientWorld level = ((MinecraftClient) minecraft).world;
            if (previousLevel == level) {
                return;
            }
        }

        ((ClientPacketDelayBuffer) buffer).pendingPackets.clear();

        TickTaskScheduler.resetBody(((ClientPacketDelayBuffer) buffer).delayTasks);

        ((ClientPacketDelayBuffer) buffer).delayTicks = 0;

        ((ClientPacketDelayBuffer) buffer).delayProgressTicks = 0;
        ClientPlayerEntity player2 = ((MinecraftClient) minecraft).player;
        ((ClientPacketDelayBuffer) buffer).lastPlayer = player2;
        ClientWorld level2 = ((MinecraftClient) minecraft).world;
        ((ClientPacketDelayBuffer) buffer).lastLevel = level2;
        int slotIndex = 0;

        while (true) {
            int snapshotSize = ((ClientPacketDelayBuffer) state).inventorySnapshot.size();
            if (slotIndex >= snapshotSize) {
                return;
            }

            List snapshot = ((ClientPacketDelayBuffer) state).inventorySnapshot;
            Object observedPlayer = ((ClientPacketDelayBuffer) state).lastPlayer;
            ItemStack stack;
            if (observedPlayer == null) {
                stack = ItemStack.EMPTY;
            } else {
                stack =
                        ((ClientPlayerEntity) ((ClientPacketDelayBuffer) state).lastPlayer)
                                .playerScreenHandler
                                .getSlot(slotIndex)
                                .getStack();
            }

            snapshot.set(slotIndex, stack);
            slotIndex++;
        }
    }

    public static void set_delayBody(Object instance, int var1) {
        TickTaskScheduler.resetBody(((ClientPacketDelayBuffer) instance).delayTasks);
        TickTaskScheduler tasks = ((ClientPacketDelayBuffer) instance).delayTasks;
        Runnable assignment = createDelayTask((ClientPacketDelayBuffer) instance, var1);
        TickTaskScheduler.enqueueBody(tasks, assignment);
    }

    public static void tickBody(Object buffer, Object minecraft) {
        Object state = buffer;
        Object game = minecraft;

        if (((MinecraftClient) minecraft).player != null) {
            if (MillisTimer.hasElapsedBody(
                    ((ClientPacketDelayBuffer) buffer).teleportTimer, 100L)) {
                TickTaskScheduler.tickBody(((ClientPacketDelayBuffer) buffer).delayTasks);
                int configuredDelay = ((ClientPacketDelayBuffer) buffer).delayTicks;
                applyDelay(buffer, minecraft, configuredDelay);
            }

            if (!isActiveBody(buffer)) {
                int slotIndex = 0;

                while (true) {
                    int inventorySize =
                            ((DefaultedList) ((MinecraftClient) game).player.playerScreenHandler.slots).size();
                    if (slotIndex >= inventorySize) {
                        return;
                    }

                    List snapshot = ((ClientPacketDelayBuffer) state).inventorySnapshot;

                    ItemStack item =
                            ((MinecraftClient) game).player.playerScreenHandler.getSlot(slotIndex).getStack();
                    snapshot.set(slotIndex, item);
                    slotIndex++;
                }
            }
        }
    }

    public static boolean releasePacket(
            Object buffer, Object minecraft, Object received, long nowMillis, long delayMillis) {
        Object state = buffer;
        long receivedResult = ReceivedPacket.receivedBody(received);

        if (Long.compare(nowMillis - receivedResult, delayMillis) < 0) {
            return false;
        } else {
            ClientPlayNetworkHandler connection = ((MinecraftClient) minecraft).getNetworkHandler();
            Object listenerResult = ReceivedPacket.listenerBody(received);
            if (connection == listenerResult) {
                if (((ClientPlayNetworkHandler) ReceivedPacket.listenerBody(received))
                        .getConnection()
                        .isOpen()) {
                    Object listenerResult2 = ReceivedPacket.listenerBody(received);
                    Object packetResult = ReceivedPacket.packetBody(received);
                    Objects.requireNonNull(packetResult);

                    int packetKind = classifyPacket((Packet) packetResult, (byte) 0);
                    switch (packetKind) {
                        case 0:
                            BlockUpdateS2CPacket blockUpdate =
                                    (BlockUpdateS2CPacket) packetResult;
                            ((ClientPlayNetworkHandler) listenerResult2).onBlockUpdate(blockUpdate);
                            break;
                        case 1:
                            ChunkDeltaUpdateS2CPacket sectionUpdate =
                                    (ChunkDeltaUpdateS2CPacket) packetResult;
                            ((ClientPlayNetworkHandler) listenerResult2)
                                    .onChunkDeltaUpdate(sectionUpdate);
                            break;
                        case 2:
                            EntityVelocityUpdateS2CPacket entityMotion =
                                    (EntityVelocityUpdateS2CPacket) packetResult;
                            ((ClientPlayNetworkHandler) listenerResult2)
                                    .onEntityVelocityUpdate(entityMotion);
                            break;
                        case 3:
                            PlayerActionResponseS2CPacket blockAck =
                                    (PlayerActionResponseS2CPacket) packetResult;
                            ((ClientPlayNetworkHandler) listenerResult2)
                                    .onPlayerActionResponse(blockAck);
                            break;
                        case 4:
                            ExplosionS2CPacket explosion =
                                    (ExplosionS2CPacket) packetResult;

                            if (((MinecraftClient) minecraft).player != null) {
                                Optional knockback = explosion.playerKnockback();
                                ClientPlayerEntity player = ((MinecraftClient) minecraft).player;
                                Objects.requireNonNull(player);
                                Consumer applyKnockback = createKnockbackConsumer(player);
                                knockback.ifPresent(applyKnockback);
                            }
                            break;
                        case 5:
                            InventoryS2CPacket content =
                                    (InventoryS2CPacket) packetResult;

                            if (content.syncId() == 0) {
                                int slotIndex = 0;

                                while (true) {
                                    int bulkCopyLimit =
                                            ((ClientPacketDelayBuffer) state)
                                                            .inventorySnapshot.size()
                                                    - 1;
                                    if (slotIndex >= bulkCopyLimit) {
                                        break;
                                    }

                                    List snapshot =
                                            ((ClientPacketDelayBuffer) state).inventorySnapshot;

                                    Object stackValue = ((List) content.contents()).get(slotIndex);
                                    ItemStack stack = (ItemStack) stackValue;
                                    snapshot.set(slotIndex, stack);
                                    slotIndex++;
                                }
                            }
                            break;
                        case 6:
                            ScreenHandlerSlotUpdateS2CPacket slotUpdate =
                                    (ScreenHandlerSlotUpdateS2CPacket) packetResult;

                            if (slotUpdate.getSyncId() == 0) {
                                List slotSnapshot =
                                        ((ClientPacketDelayBuffer) buffer).inventorySnapshot;
                                int slot = slotUpdate.getSlot();
                                ItemStack item = slotUpdate.getStack();
                                slotSnapshot.set(slot, item);
                            }
                            break;
                        case 7:
                            CommonPongC2SPacket pong = (CommonPongC2SPacket) packetResult;
                            sendPong(buffer, listenerResult2, pong);
                    }

                    return true;
                }
            }

            return true;
        }
    }

    public static void applyDelay(Object buffer, Object minecraft, int delayTicks) {
        int clampedProgress =
                MathHelper.clamp(
                        ((ClientPacketDelayBuffer) buffer).delayProgressTicks + 1,
                        (byte) 0,
                        delayTicks);
        ((ClientPacketDelayBuffer) buffer).delayProgressTicks = clampedProgress;
        long nowMillis = System.currentTimeMillis();
        ConcurrentLinkedQueue queue = ((ClientPacketDelayBuffer) buffer).pendingPackets;
        Predicate releasePredicate =
                createReleasePredicate(
                        (ClientPacketDelayBuffer) buffer,
                        (MinecraftClient) minecraft,
                        nowMillis,
                        delayTicks);
        queue.removeIf(releasePredicate);
    }

    public static void playExplosionEffects(Object minecraft, Object listener, Object explosion) {
        if (((MinecraftClient) minecraft).world != null) {
            if (((MinecraftClient) minecraft).getNetworkHandler() == listener) {
                Vec3d center = ((ExplosionS2CPacket) explosion).center();

                {
                    float firstRandom = ((MinecraftClient) minecraft).world.getRandom().nextFloat();

                    float secondRandom = ((MinecraftClient) minecraft).world.getRandom().nextFloat();

                    float pitchJitter = (firstRandom - secondRandom) * 0.2F;

                    float pitch = (1.0F + pitchJitter) * 0.7F;
                    ClientWorld level = ((MinecraftClient) minecraft).world;
                    double x = center.x;
                    double y = center.y;
                    double z = center.z;

                    Object explosionSoundValue =
                            ((RegistryEntry) ((ExplosionS2CPacket) explosion).explosionSound())
                                    .value();
                    SoundEvent sound = (SoundEvent) explosionSoundValue;
                    SoundCategory blocks = SoundCategory.BLOCKS;

                    level.playSoundClient(x, y, z, sound, blocks, 4.0F, pitch, false);
                }

                ClientWorld level2 = ((MinecraftClient) minecraft).world;
                ParticleEffect particle =
                        ((ExplosionS2CPacket) explosion).explosionParticle();
                double x2 = center.x;
                double y2 = center.y;
                double z2 = center.z;

                level2.addParticleClient(particle, x2, y2, z2, 1.0, 0.0, 0.0);
                ClientWorld level3 = ((MinecraftClient) minecraft).world;
                float radius = ((ExplosionS2CPacket) explosion).radius();
                int blockCount = ((ExplosionS2CPacket) explosion).blockCount();
                WeightedPool blockParticles =
                        ((ExplosionS2CPacket) explosion).blockParticles();
                level3.addBlockParticleEffects(center, radius, blockCount, blockParticles);
                return;
            }
        }
    }

    public static void sendPong(Object buffer, Object listener, Object packet) {
        ((ClientPlayNetworkHandler) listener)
                .getConnection()
                .send((Packet<?>) packet);
    }

    private static int $vm$typeSwitch$1(Packet var0, int var1) {
        if (var0 == null) {
            return -1;
        } else if (var1 <= 0 && ((Object) var0) instanceof BlockUpdateS2CPacket) {
            return 0;
        } else if (var1 <= 1 && ((Object) var0) instanceof ChunkDeltaUpdateS2CPacket) {
            return 1;
        } else if (var1 <= 2 && ((Object) var0) instanceof EntityVelocityUpdateS2CPacket) {
            return 2;
        } else if (var1 <= 3 && ((Object) var0) instanceof PlayerActionResponseS2CPacket) {
            return 3;
        } else if (var1 <= 4 && ((Object) var0) instanceof ExplosionS2CPacket) {
            return 4;
        } else if (var1 <= 5 && ((Object) var0) instanceof InventoryS2CPacket) {
            return 5;
        } else if (var1 <= 6 && ((Object) var0) instanceof ScreenHandlerSlotUpdateS2CPacket) {
            return 6;
        } else {
            return var1 <= 7 && ((Object) var0) instanceof CommonPongC2SPacket ? 7 : 8;
        }
    }

    public static Runnable $vm$lambdaFactory$1175(ClientPacketDelayBuffer var0, int var1) {
        return new ClientPacketDelayBuffer.RecoveredLambda1175(var0, var1);
    }

    public static Runnable $vm$lambdaFactory$1176(
            MinecraftClient var0, ClientPlayNetworkHandler var1, ExplosionS2CPacket var2) {
        return new ClientPacketDelayBuffer.RecoveredLambda1176(var0, var1, var2);
    }

    public static Predicate<ReceivedPacket> $vm$lambdaFactory$1177(
            ClientPacketDelayBuffer var0, MinecraftClient var1, long var2, int var4) {
        return new ClientPacketDelayBuffer.RecoveredLambda1177(var0, var1, var2, var4);
    }

    public static Consumer<Vec3d> $vm$lambdaFactory$1178(ClientPlayerEntity var0) {
        return new ClientPacketDelayBuffer.RecoveredLambda1178(var0);
    }

    public static void $vm$access$1437(ClientPacketDelayBuffer var0, int var1) {
        var0.lambda$set_delay$0(var1);
    }

    public static void $vm$access$1438(
            MinecraftClient var0, ClientPlayNetworkHandler var1, ExplosionS2CPacket var2) {
        lambda$incoming$0(var0, var1, var2);
    }

    public static boolean $vm$access$1439(
            ClientPacketDelayBuffer var0,
            MinecraftClient var1,
            long var2,
            int var4,
            ReceivedPacket var5) {
        return var0.lambda$apply_delay$0(var1, var2, var4, var5);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1175 implements Runnable {
        private final ClientPacketDelayBuffer capture0;
        private final int capture1;

        public RecoveredLambda1175(ClientPacketDelayBuffer var1, int var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public void run() {
            ClientPacketDelayBuffer.$vm$access$1437(this.capture0, this.capture1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1176 implements Runnable {
        private final MinecraftClient capture0;
        private final ClientPlayNetworkHandler capture1;
        private final ExplosionS2CPacket capture2;

        public RecoveredLambda1176(
                MinecraftClient var1, ClientPlayNetworkHandler var2, ExplosionS2CPacket var3) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
        }

        @Override
        public void run() {
            ClientPacketDelayBuffer.$vm$access$1438(this.capture0, this.capture1, this.capture2);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1177 implements Predicate {
        private final ClientPacketDelayBuffer capture0;
        private final MinecraftClient capture1;
        private final long capture2;
        private final int capture3;

        public RecoveredLambda1177(
                ClientPacketDelayBuffer var1, MinecraftClient var2, long var3, int var5) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
            this.capture3 = var5;
        }

        @Override
        public boolean test(Object var1) {
            return ClientPacketDelayBuffer.$vm$access$1439(
                    this.capture0,
                    this.capture1,
                    this.capture2,
                    this.capture3,
                    (ReceivedPacket) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1178 implements Consumer {
        private final ClientPlayerEntity capture0;

        public RecoveredLambda1178(ClientPlayerEntity var1) {
            this.capture0 = var1;
        }

        @Override
        public void accept(Object var1) {
            ((Entity) ((Object) this.capture0)).addVelocity((Vec3d) var1);
        }
    }
}
