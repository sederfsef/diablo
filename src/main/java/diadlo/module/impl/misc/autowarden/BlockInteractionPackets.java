package diadlo.module.impl.misc.autowarden;

import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayNetworkHandler;

import net.minecraft.client.network.SequencedPacketCreator;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import diadlo.mixin.ClientPlayerInteractionManagerAccessor;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class BlockInteractionPackets {
    private BlockInteractionPackets() {}

    public static void place(MinecraftClient var0, Hand var1, BlockHitResult var2) {
        placeBody(var0, var1, var2);
    }

    public static void swing(MinecraftClient var0, Hand var1) {
        swingBody(var0, var1);
    }

    public static void 方徛(MinecraftClient var0) {
        $vm$f97cd831c9d32b37(var0);
    }

    public static boolean 方徙(MinecraftClient var0, BlockPos var1, double var2, LookRotation var4) {
        return $vm$fc9bc9be7ee3caf9(var0, var1, var2, var4);
    }

    public static boolean 方徚(MinecraftClient var0, BlockPos var1, double var2, LookRotation var4) {
        return $vm$c16f80fac88b5eaa(var0, var1, var2, var4);
    }

    public static void use_item(MinecraftClient var0, LookRotation var1) {
        use_itemBody(var0, var1);
    }

    // $VF: synthetic method
    private static Packet lambda$use_item$0(LookRotation var0, int var1) {
        return (Packet) $vm$f79e208984a8d4c7(var0, var1);
    }

    // $VF: synthetic method
    private static Packet lambda$place$0(Hand var0, BlockHitResult var1, int var2) {
        return (Packet) $vm$e2a5e1483a36f910(var0, var1, var2);
    }

    // $VF: synthetic method
    private static SequencedPacketCreator 譕筞捺(Hand var0, BlockHitResult var1) {
        return $vm$lambdaFactory$1942(var0, var1);
    }

    // $VF: synthetic method
    private static SequencedPacketCreator 吮瑞跌(LookRotation var0) {
        return $vm$lambdaFactory$1943(var0);
    }

    public static Object $vm$e2a5e1483a36f910(Object var0, Object var1, int var2) {
        ClassInitialization.ensureInitialized(PlayerInteractBlockC2SPacket.class);
        return new PlayerInteractBlockC2SPacket((Hand) var0, (BlockHitResult) var1, var2);
    }

    public static Object $vm$f79e208984a8d4c7(Object var0, int var1) {
        ClassInitialization.ensureInitialized(PlayerInteractItemC2SPacket.class);
        Hand mainHand = Hand.MAIN_HAND;
        float yawResult = LookRotation.yawBody(var0);
        float pitchResult = LookRotation.pitchBody(var0);
        return new PlayerInteractItemC2SPacket(mainHand, var1, yawResult, pitchResult);
    }

    public static void placeBody(Object var0, Object var1, Object var2) {
        if (((MinecraftClient) var0).player != null) {
            if (((MinecraftClient) var0).world != null) {
                if (((MinecraftClient) var0).interactionManager != null && var2 != null) {
                    ClientPlayerInteractionManagerAccessor gameMode =
                            (ClientPlayerInteractionManagerAccessor) ((MinecraftClient) var0).interactionManager;
                    ClientWorld level = ((MinecraftClient) var0).world;
                    SequencedPacketCreator var21 = 譕筞捺((Hand) var1, (BlockHitResult) var2);
                    gameMode.diadlo$sendSequencedPacket(level, var21);
                    return;
                }
            }
        }
    }

    public static void swingBody(Object var0, Object var1) {
        if (((MinecraftClient) var0).player != null) {
            Hand mainHand = Hand.MAIN_HAND;
            if (var1 == mainHand) {
                ClientPlayNetworkHandler connection = ((MinecraftClient) var0).player.networkHandler;
                HandSwingC2SPacket instance = new HandSwingC2SPacket(mainHand);
                connection.sendPacket(instance);
            }
        }
    }

    public static boolean $vm$fc9bc9be7ee3caf9(Object var0, Object var1, double var2, Object var4) {
        if (!(((MinecraftClient) var0).player != null)) return false;
        if (!(((MinecraftClient) var0).world != null)) return false;
        if (!(((MinecraftClient) var0).interactionManager != null)) return false;
        Vec3d eyePosition = ((MinecraftClient) var0).player.getEyePos();
        BlockState blockState = ((MinecraftClient) var0).world.getBlockState((BlockPos) var1);
        ClientWorld level = ((MinecraftClient) var0).world;
        VoxelShape shape = blockState.getOutlineShape(level, (BlockPos) var1);
        if (shape.isEmpty()) {
            return false;
        }
        Vec3d var35 = ((Vec3d) LookRotation.directionBody(var4, 0.0)).multiply(var2);
        Vec3d var36 = eyePosition.add(var35);
        BlockHitResult var37 = shape.raycast(eyePosition, var36, (BlockPos) var1);
        if (var37 == null) {
            return false;
        }
        Hand mainHand = Hand.MAIN_HAND;
        placeBody(var0, mainHand, var37);
        return true;
    }

    public static boolean $vm$c16f80fac88b5eaa(Object var0, Object var1, double var2, Object var4) {
        if (!(((MinecraftClient) var0).player != null)) return false;
        if (!(((MinecraftClient) var0).world != null)) return false;
        if (!(((MinecraftClient) var0).interactionManager != null)) return false;
        Vec3d eyePosition = ((MinecraftClient) var0).player.getEyePos();
        ClassInitialization.ensureInitialized(Box.class);
        Box aabb = new Box((BlockPos) var1);
        Vec3d var30 = ((Vec3d) LookRotation.directionBody(var4, 0.0)).multiply(var2);
        Vec3d var31 = eyePosition.add(var30);
        Object var34 = ((Optional) aabb.raycast(eyePosition, var31)).orElse((Object) null);
        Vec3d var35 = (Vec3d) var34;
        if (var35 == null) {
            return false;
        }
        Object var37 = $vm$8d26780b744922ba(aabb, var35);
        Hand mainHand = Hand.MAIN_HAND;
        ClassInitialization.ensureInitialized(BlockHitResult.class);
        BlockHitResult blockHitResult =
                new BlockHitResult(var35, (Direction) var37, (BlockPos) var1, false);
        placeBody(var0, mainHand, blockHitResult);
        return true;
    }

    public static void $vm$f97cd831c9d32b37(Object var0) {
        if (((MinecraftClient) var0).player != null) {
            ClientPlayNetworkHandler connection = ((MinecraftClient) var0).player.networkHandler;
            ClassInitialization.ensureInitialized(PlayerActionC2SPacket.class);
            Action swapItemWithOffhand = Action.SWAP_ITEM_WITH_OFFHAND;
            BlockPos zero = BlockPos.ORIGIN;
            Direction down = Direction.DOWN;
            PlayerActionC2SPacket serverboundPlayerActionPacket =
                    new PlayerActionC2SPacket(swapItemWithOffhand, zero, down);
            connection.sendPacket(serverboundPlayerActionPacket);
        }
    }

    public static void use_itemBody(Object var0, Object var1) {
        if (((MinecraftClient) var0).interactionManager != null) {
            if (((MinecraftClient) var0).world != null) {
                ClientPlayerInteractionManagerAccessor gameMode =
                        (ClientPlayerInteractionManagerAccessor) ((MinecraftClient) var0).interactionManager;
                ClientWorld level = ((MinecraftClient) var0).world;
                SequencedPacketCreator var18 = 吮瑞跌((LookRotation) var1);
                gameMode.diadlo$sendSequencedPacket(level, var18);
                return;
            }
        }
    }

    public static boolean $vm$4becc30828d77e6d(Object var0, Object var1, double var2, Object var4) {
        boolean var29;
        boolean var30;
        label16:
        {
            double var21 = var2 + 0.5;

            if (!方徙((MinecraftClient) var0, (BlockPos) var1, var21, (LookRotation) var4)) {
                double var26 = var2 + 0.5;

                if (!方徚((MinecraftClient) var0, (BlockPos) var1, var26, (LookRotation) var4)) {
                    var29 = false;
                    var30 = false;
                    break label16;
                }
            }

            var29 = true;
            var30 = true;
        }

        if (var30) {
            Hand mainHand = Hand.MAIN_HAND;
            swing((MinecraftClient) var0, mainHand);
        }

        return var29;
    }

    public static Object $vm$8d26780b744922ba(Object var0, Object var1) {
        double x = ((Vec3d) var1).x;
        double minX = ((Box) var0).minX;

        double var19 = Math.abs(x - minX);
        double x2 = ((Vec3d) var1).x;
        double maxX = ((Box) var0).maxX;

        double var27 = Math.abs(x2 - maxX);
        double y = ((Vec3d) var1).y;
        double minY = ((Box) var0).minY;

        double var35 = Math.abs(y - minY);
        double y2 = ((Vec3d) var1).y;
        double maxY = ((Box) var0).maxY;

        double var43 = Math.abs(y2 - maxY);
        double z = ((Vec3d) var1).z;
        double minZ = ((Box) var0).minZ;

        double var51 = Math.abs(z - minZ);
        double z2 = ((Vec3d) var1).z;
        double maxZ = ((Box) var0).maxZ;

        double var59 = Math.abs(z2 - maxZ);
        double var61 = Math.min(var19, var27);
        double var63 = Math.min(var35, var43);
        double var65 = Math.min(var61, var63);
        double var67 = Math.min(var51, var59);
        double var69 = Math.min(var65, var67);
        int var71 =
                var69 != var19
                        ? (!Double.isNaN(var69) && !Double.isNaN(var19)
                                ? Double.compare(var69, var19)
                                : -1)
                        : 0;
        if (var71 == 0) {
            return Direction.WEST;
        } else {
            int var73 =
                    var69 != var27
                            ? (!Double.isNaN(var69) && !Double.isNaN(var27)
                                    ? Double.compare(var69, var27)
                                    : -1)
                            : 0;
            if (var73 == 0) {
                return Direction.EAST;
            } else {
                int var75 =
                        var69 != var35
                                ? (!Double.isNaN(var69) && !Double.isNaN(var35)
                                        ? Double.compare(var69, var35)
                                        : -1)
                                : 0;
                if (var75 == 0) {
                    return Direction.DOWN;
                } else {
                    int var77 =
                            var69 != var43
                                    ? (!Double.isNaN(var69) && !Double.isNaN(var43)
                                            ? Double.compare(var69, var43)
                                            : -1)
                                    : 0;
                    if (var77 == 0) {
                        return Direction.UP;
                    } else {
                        int var79 =
                                var69 != var51
                                        ? (!Double.isNaN(var69) && !Double.isNaN(var51)
                                                ? Double.compare(var69, var51)
                                                : -1)
                                        : 0;
                        return var79 == 0 ? Direction.NORTH : Direction.SOUTH;
                    }
                }
            }
        }
    }

    public static SequencedPacketCreator $vm$lambdaFactory$1942(
            Hand var0, BlockHitResult var1) {
        return new BlockInteractionPackets.RecoveredLambda1942(var0, var1);
    }

    public static SequencedPacketCreator $vm$lambdaFactory$1943(LookRotation var0) {
        return new BlockInteractionPackets.RecoveredLambda1943(var0);
    }

    public static Packet $vm$access$2065(Hand var0, BlockHitResult var1, int var2) {
        return lambda$place$0(var0, var1, var2);
    }

    public static Packet $vm$access$2066(LookRotation var0, int var1) {
        return lambda$use_item$0(var0, var1);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1942 implements SequencedPacketCreator {
        private final Hand capture0;
        private final BlockHitResult capture1;

        public RecoveredLambda1942(Hand var1, BlockHitResult var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public Packet predict(int var1) {
            return BlockInteractionPackets.$vm$access$2065(this.capture0, this.capture1, var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1943 implements SequencedPacketCreator {
        private final LookRotation capture0;

        public RecoveredLambda1943(LookRotation var1) {
            this.capture0 = var1;
        }

        @Override
        public Packet predict(int var1) {
            return BlockInteractionPackets.$vm$access$2066(this.capture0, var1);
        }
    }
}

