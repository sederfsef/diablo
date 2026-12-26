package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Iterator;
import java.util.List;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class NeuroRotationRecorder {
    private static final double MAX_TARGET_DISTANCE = 6.0;
    private static final float 字抨 = 60.0F;
    private static final float 字抩 = 100.0F;
    private static final int ATTACK_TARGET_HOLD_TICKS = 60;
    private static final int FLUSH_INTERVAL_ROWS = 200;
    private Object writer;
    private Object name;
    private int tick;
    private int sessionRows;
    private int sessionAttacks;
    private int rowsSinceFlush;
    private int targetId;
    private int lastAttackedTargetId;
    private int lastAttackTick;
    private boolean attackPending;
    private boolean warnedAboutAuraMode;
    private Object level;

    NeuroRotationRecorder() {
        this.targetId = -1;

        this.lastAttackedTargetId = -1;

        this.lastAttackTick = -1000;
    }

    boolean active() {
        return activeBody(this);
    }

    String name() {
        return (String) nameBody(this);
    }

    int sessionRows() {
        return sessionRowsBody(this);
    }

    int sessionAttacks() {
        return sessionAttacksBody(this);
    }

    void start(Path path, String name) throws IOException {
        try {
            $vm$c5f445b4fbbc85c9(this, path, name);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    void stop() throws IOException {
        try {
            $vm$a1bb0757d5d65f17(this);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    void onAttack(Entity target) {
        onAttackBody(this, target);
    }

    String tick(MinecraftClient minecraft) {
        return (String) tickBody(this, minecraft);
    }

    public static boolean activeBody(Object instance) {
        Object writer = ((NeuroRotationRecorder) instance).writer;
        boolean var12;
        var12 = writer != null;

        return var12;
    }

    public static Object nameBody(Object instance) {
        return ((NeuroRotationRecorder) instance).name;
    }

    public static void onAttackBody(Object instance, Object target) {
        if (((NeuroRotationRecorder) instance).writer != null) {
            boolean var14 = target instanceof LivingEntity;
            if (var14) {
                int id = ((LivingEntity) target).getId();
                ((NeuroRotationRecorder) instance).lastAttackedTargetId = id;
                int lastAttackTick = ((NeuroRotationRecorder) instance).tick;
                ((NeuroRotationRecorder) instance).lastAttackTick = lastAttackTick;

                ((NeuroRotationRecorder) instance).attackPending = true;
                return;
            }
        }
    }

    public static int sessionAttacksBody(Object instance) {
        return ((NeuroRotationRecorder) instance).sessionAttacks;
    }

    public static int sessionRowsBody(Object instance) {
        return ((NeuroRotationRecorder) instance).sessionRows;
    }

    public static void $vm$c5f445b4fbbc85c9(Object var0, Object var1, Object var2)
            throws java.io.IOException {
        try {
            Path parent = ((Path) var1).getParent();

            FileAttribute[] var17 = new FileAttribute[0];
            Files.createDirectories(parent, var17);
            Charset utf8 = StandardCharsets.UTF_8;

            OpenOption[] var20 = new OpenOption[3];

            StandardOpenOption create = StandardOpenOption.CREATE;
            var20[0] = create;

            StandardOpenOption truncateExisting = StandardOpenOption.TRUNCATE_EXISTING;
            var20[1] = truncateExisting;

            StandardOpenOption write = StandardOpenOption.WRITE;
            var20[2] = write;
            BufferedWriter writer = Files.newBufferedWriter((Path) var1, utf8, var20);
            ((NeuroRotationRecorder) var0).writer = writer;

            ((BufferedWriter) ((NeuroRotationRecorder) var0).writer)
                    .write("t,tid,yaw,pitch,tyaw,tpitch,syaw,spitch,dist,charge,ground,attack");

            ((BufferedWriter) ((NeuroRotationRecorder) var0).writer).newLine();
            ((NeuroRotationRecorder) var0).name = var2;

            ((NeuroRotationRecorder) var0).rowsSinceFlush = 0;
            ((NeuroRotationRecorder) var0).sessionAttacks = 0;
            ((NeuroRotationRecorder) var0).sessionRows = 0;

            ((NeuroRotationRecorder) var0).lastAttackedTargetId = -1;
            ((NeuroRotationRecorder) var0).targetId = -1;

            ((NeuroRotationRecorder) var0).warnedAboutAuraMode = false;
            ((NeuroRotationRecorder) var0).attackPending = false;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void $vm$a1bb0757d5d65f17(Object var0) throws java.io.IOException {
        try {
            Object writer = ((NeuroRotationRecorder) var0).writer;

            ((NeuroRotationRecorder) var0).writer = (Object) null;
            if (writer != null) {
                ((BufferedWriter) writer).close();
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object tickBody(Object instance, Object minecraft) {
        try {
            Object var11 = instance;

            if (((NeuroRotationRecorder) instance).writer == null) {
                return null;
            } else {
                int tick = ((NeuroRotationRecorder) instance).tick + 1;
                ((NeuroRotationRecorder) instance).tick = tick;
                ClientWorld level = ((MinecraftClient) minecraft).world;
                Object level3 = ((NeuroRotationRecorder) instance).level;
                if (level != level3) {
                    ClientWorld level2 = ((MinecraftClient) minecraft).world;
                    ((NeuroRotationRecorder) instance).level = level2;

                    int tick2 = ((NeuroRotationRecorder) instance).tick + 100;
                    ((NeuroRotationRecorder) instance).tick = tick2;

                    ((NeuroRotationRecorder) instance).lastAttackedTargetId = -1;
                    ((NeuroRotationRecorder) instance).targetId = -1;
                }

                ClientPlayerEntity player = ((MinecraftClient) minecraft).player;
                boolean attackPending = ((NeuroRotationRecorder) instance).attackPending;
                boolean var31 = attackPending;

                ((NeuroRotationRecorder) instance).attackPending = false;
                if (player != null) {
                    if (((MinecraftClient) minecraft).world != null) {
                        if (player.isAlive()) {
                            if (!player.isSpectator()) {
                                if (((MinecraftClient) minecraft).currentScreen == null) {
                                    diadlo.module.impl.combat.AttackAura var42 = diadlo.Diadlo.get.manager.get(diadlo.module.impl.combat.AttackAura.class);
                                    boolean var44 = var42 != null && var42.enable;

                                    if (var44) {
                                        Object var47 = var42.componentMode.get();

                                        if (!"Neuro".equals(var47)) {
                                            if (!((NeuroRotationRecorder) instance)
                                                    .warnedAboutAuraMode) {
                                                ((NeuroRotationRecorder) instance)
                                                                .warnedAboutAuraMode =
                                                        true;

                                                NeuroRotationService.say(
                                                        "Neuro: Aura в другом режиме крутит за тебя — пока она включена, тики не пишутся. Выключи её или поставь режим Neuro (при записи он просто смотрит туда же, куда ты).",
                                                        true);
                                            }

                                            return null;
                                        }
                                    }

                                    float var54;
                                    if (var44) {
                                        var54 =
                                                AuraRotationController.recordingYaw(player);
                                    } else {
                                        var54 = player.getYaw();
                                    }

                                    float var55;
                                    if (var44) {
                                        var55 =
                                                AuraRotationController.recordingPitch(player);
                                    } else {
                                        var55 = player.getPitch();
                                    }

                                    Vec3d eyePosition = player.getEyePos();
                                    Object var57 =
                                            $vm$c8f08d2a5803d460(
                                                    instance,
                                                    minecraft,
                                                    player,
                                                    eyePosition,
                                                    var54,
                                                    var55);
                                    if (var57 == null) {
                                        ((NeuroRotationRecorder) instance).targetId = -1;
                                        return null;
                                    }

                                    int id = ((LivingEntity) var57).getId();
                                    ((NeuroRotationRecorder) instance).targetId = id;
                                    Box boundingBox = ((LivingEntity) var57).getBoundingBox();
                                    double x = eyePosition.x;
                                    double y = eyePosition.y;
                                    double z = eyePosition.z;
                                    double minX = boundingBox.minX;
                                    double minY = boundingBox.minY;
                                    double minZ = boundingBox.minZ;
                                    double maxX = boundingBox.maxX;
                                    double maxY = boundingBox.maxY;
                                    double maxZ = boundingBox.maxZ;
                                    float[] var80 =
                                            AimMath.方夁(x, y, z, minX, minY, minZ, maxX, maxY, maxZ);
                                    ClassInitialization.ensureInitialized(
                                            NeuroRotationSample.class);
                                    int tick3 = ((NeuroRotationRecorder) instance).tick;
                                    int id2 = ((LivingEntity) var57).getId();

                                    float var84 = var80[0];

                                    float var86 = var80[1];

                                    float var88 = var80[2];

                                    float var90 = var80[3];

                                    float var92 = var80[4];

                                    float attackStrengthScale = player.getAttackCooldownProgress(0.0F);
                                    boolean var95 = player.isOnGround();
                                    NeuroRotationSample neuroRotationSample =
                                            new NeuroRotationSample(
                                                    tick3,
                                                    id2,
                                                    var54,
                                                    var55,
                                                    var84,
                                                    var86,
                                                    var88,
                                                    var90,
                                                    var92,
                                                    attackStrengthScale,
                                                    var95,
                                                    attackPending);

                                    if (!NeuroRotationSample.finiteBody(neuroRotationSample)) {
                                        return null;
                                    }

                                    try {
                                        Object writer = ((NeuroRotationRecorder) var11).writer;
                                        String var100 =
                                                NeuroRotationDataset.formatRow(neuroRotationSample);
                                        ((BufferedWriter) writer).write(var100);

                                        ((BufferedWriter) ((NeuroRotationRecorder) var11).writer)
                                                .newLine();

                                        int sessionRows =
                                                ((NeuroRotationRecorder) var11).sessionRows + 1;
                                        ((NeuroRotationRecorder) var11).sessionRows = sessionRows;
                                        if (var31) {
                                            int sessionAttacks =
                                                    ((NeuroRotationRecorder) var11).sessionAttacks
                                                            + 1;
                                            ((NeuroRotationRecorder) var11).sessionAttacks =
                                                    sessionAttacks;
                                        }

                                        int rowsSinceFlush =
                                                ((NeuroRotationRecorder) var11).rowsSinceFlush + 1;
                                        ((NeuroRotationRecorder) var11).rowsSinceFlush =
                                                rowsSinceFlush;

                                        if (rowsSinceFlush >= 200) {
                                            ((NeuroRotationRecorder) var11).rowsSinceFlush = 0;

                                            ((BufferedWriter)
                                                            ((NeuroRotationRecorder) var11).writer)
                                                    .flush();
                                        }

                                        return null;
                                    } catch (Throwable failure) {
                                        if (failure instanceof IOException) {
                                            java.io.IOException var124 =
                                                    (java.io.IOException) failure;

                                            try {
                                                $vm$a1bb0757d5d65f17(var11);
                                            } catch (Throwable failure2) {
                                                if (failure2 instanceof IOException) {
                                                    java.io.IOException var123 =
                                                            (java.io.IOException) failure2;
                                                } else {
                                                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions
                                                            .rethrow(failure2);
                                                }
                                            }

                                            return var124.getMessage();
                                        } else {
                                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                                    failure);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                return null;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object $vm$c8f08d2a5803d460(
            Object var0, Object var1, Object var2, Object var3, float var4, float var5) {
        Object var19 = var2;
        Object var20 = var3;
        float var15 = var4;
        float var16 = var5;

        if (((NeuroRotationRecorder) var0).lastAttackedTargetId >= 0) {
            int tick = ((NeuroRotationRecorder) var0).tick;
            int lastAttackTick = ((NeuroRotationRecorder) var0).lastAttackTick;

            if ((tick - lastAttackTick) <= 60) {
                ClientWorld level = ((MinecraftClient) var1).world;
                int lastAttackedTargetId = ((NeuroRotationRecorder) var0).lastAttackedTargetId;
                Entity entity = level.getEntityById(lastAttackedTargetId);
                boolean var29 = entity instanceof LivingEntity;
                if (var29) {
                    LivingEntity var30 = (LivingEntity) entity;

                    if ($vm$30ab7bdd878e0559(var2, var30, var3, var4, var5, 100.0F)) {
                        return var30;
                    }
                }
            }
        }

        if (((NeuroRotationRecorder) var0).targetId >= 0) {
            ClientWorld level2 = ((MinecraftClient) var1).world;
            int targetId = ((NeuroRotationRecorder) var0).targetId;
            Entity entity2 = level2.getEntityById(targetId);
            boolean var37 = entity2 instanceof LivingEntity;
            if (var37) {
                LivingEntity var38 = (LivingEntity) entity2;

                if ($vm$30ab7bdd878e0559(var2, var38, var3, var4, var5, 100.0F)) {
                    return var38;
                }
            }
        }

        LivingEntity var41 = null;
        float var42 = 60.0F;
        ClientWorld level3 = ((MinecraftClient) var1).world;
        Class<LivingEntity> var44 = LivingEntity.class;

        Box var48 = ((ClientPlayerEntity) var2).getBoundingBox().expand(7.0);
        List entitiesOfClass = level3.getEntitiesByClass(var44, var48, entity -> true);
        Iterator var50 = entitiesOfClass.iterator();

        while (true) {
            if (!var50.hasNext()) {
                return var41;
            }

            Object var52 = var50.next();
            LivingEntity var53 = (LivingEntity) var52;

            if ($vm$30ab7bdd878e0559(var19, var53, var20, var15, var16, 60.0F)) {
                if (((ClientPlayerEntity) var19).canSee(var53)) {
                    float var57 = $vm$bb36260a262772c7(var53, var20, var15, var16);
                    int var58 =
                            var57 != var42
                                    ? (!Float.isNaN(var57) && !Float.isNaN(var42)
                                            ? Float.compare(var57, var42)
                                            : 1)
                                    : 0;
                    if (var58 < 0) {
                        var42 = var57;
                        var41 = var53;
                    }
                }
            }
        }
    }

    public static boolean $vm$30ab7bdd878e0559(
            Object var0, Object var1, Object var2, float var3, float var4, float var5) {
        if (var1 != var0) {
            if (((LivingEntity) var1).isAlive()) {
                if (!((LivingEntity) var1).isRemoved()) {
                    if (!((LivingEntity) var1).isSpectator()) {
                        boolean var24 = var1 instanceof ArmorStandEntity;
                        if (!var24) {
                            if (((LivingEntity) var1).canHit()) {
                                Box boundingBox = ((LivingEntity) var1).getBoundingBox();
                                double x = ((Vec3d) var2).x;
                                double y = ((Vec3d) var2).y;
                                double z = ((Vec3d) var2).z;
                                double minX = boundingBox.minX;
                                double minY = boundingBox.minY;
                                double minZ = boundingBox.minZ;
                                double maxX = boundingBox.maxX;
                                double maxY = boundingBox.maxY;
                                double maxZ = boundingBox.maxZ;

                                double var49 =
                                        AimMath.方夁(x, y, z, minX, minY, minZ, maxX, maxY, maxZ)[4];

                                int var53 =
                                        var49 != 6.0
                                                ? (!Double.isNaN(var49) && !Double.isNaN(6.0)
                                                        ? Double.compare(var49, 6.0)
                                                        : 1)
                                                : 0;
                                if (!(var53 <= 0)) return false;
                                float var54 = $vm$bb36260a262772c7(var1, var2, var3, var4);
                                int var55 =
                                        var54 != var5
                                                ? (!Float.isNaN(var54) && !Float.isNaN(var5)
                                                        ? Float.compare(var54, var5)
                                                        : 1)
                                                : 0;
                                return var55 <= 0;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public static float $vm$bb36260a262772c7(Object var0, Object var1, float var2, float var3) {
        Box boundingBox = ((LivingEntity) var0).getBoundingBox();
        double x = ((Vec3d) var1).x;
        double y = ((Vec3d) var1).y;
        double z = ((Vec3d) var1).z;
        double minX = boundingBox.minX;
        double minY = boundingBox.minY;
        double minZ = boundingBox.minZ;
        double maxX = boundingBox.maxX;
        double maxY = boundingBox.maxY;
        double maxZ = boundingBox.maxZ;
        float[] var36 = AimMath.方夁(x, y, z, minX, minY, minZ, maxX, maxY, maxZ);

        double var41 = AimMath.wrapDegrees(var36[0] - var2);

        double var46 = var36[1] - var3;

        return (float) Math.hypot(var41, var46);
    }
}
