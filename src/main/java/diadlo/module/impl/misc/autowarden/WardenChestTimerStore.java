package diadlo.module.impl.misc.autowarden;

import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.Base64.Encoder;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class WardenChestTimerStore {
    private static final Object LOGGER;
    private static final long MAX_AGE_MILLIS = 21600000L;
    private final Path configPath;
    private final MillisTimer 字梧;
    private Object 字梨;
    private Map 字梩;
    private String 字梪;

    public WardenChestTimerStore() {
        String[] var12 = new String[0];

        this.configPath = Path.of(System.getProperty("diadlo.dataDir", "C:\\Diadlo client"), "nightix-warden-chests.properties");
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梧 = new MillisTimer();
        ClassInitialization.ensureInitialized(HashMap.class);

        this.字梩 = new HashMap();

        this.字梪 = "";
    }

    public void load(MinecraftClient minecraft, WardenWorldState worldState) {
        loadBody(this, minecraft, worldState);
    }

    public void save(WardenWorldState var1) {
        saveBody(this, var1);
    }

    // $VF: synthetic method
    private boolean lambda$save$0(Object var1) {
        return $vm$b42ee6813f933284(this, var1);
    }

    // $VF: synthetic method
    private static Predicate<Object> 贲凂拒(WardenChestTimerStore var0) {
        return $vm$lambdaFactory$1627(var0);
    }

    // $VF: synthetic method
    private static BiConsumer<String, String> 砈港騂(Properties var0) {
        return $vm$lambdaFactory$1628(var0);
    }

    static {
        Logger logger = LoggerFactory.getLogger("nightix/warden-chests");
        LOGGER = logger;
    }

    public static boolean $vm$b42ee6813f933284(Object var0, Object var1) {
        boolean var13 = var1 instanceof String;
        if (!var13) return false;
        String var14 = (String) var1;
        String var15 = ((WardenChestTimerStore) var0).字梪;
        return var14.startsWith(var15);
    }

    public static void saveBody(Object instance, Object var1) {
        try {
            Object var11 = instance;

            if (((WardenChestTimerStore) instance).字梨 != null) {
                if (!((WardenChestTimerStore) instance).字梪.isEmpty()) {
                    long var16 = System.currentTimeMillis();
                    ClassInitialization.ensureInitialized(HashMap.class);
                    HashMap var18 = new HashMap();

                    Iterator var21 =
                            ((WardenWorldState) var1).chestsByAnarchy.entrySet().iterator();

                    while (true) {
                        if (!var21.hasNext()) {
                            Map var51 = ((WardenChestTimerStore) var11).字梩;

                            if (var18.equals(var51)) {
                                return;
                            }

                            ((WardenChestTimerStore) var11).字梩 = var18;

                            Set var54 = ((Properties) ((WardenChestTimerStore) var11).字梨).keySet();
                            Predicate var55 = 贲凂拒((WardenChestTimerStore) var11);
                            var54.removeIf(var55);
                            Object var56 = ((WardenChestTimerStore) var11).字梨;
                            Objects.requireNonNull(var56);
                            BiConsumer var57 = 砈港騂((Properties) var56);
                            var18.forEach(var57);

                            try {
                                Path configPath = ((WardenChestTimerStore) var11).configPath;
                                Object var59 = ((WardenChestTimerStore) var11).字梨;

                                AtomicProperties.store(
                                        configPath,
                                        (Properties) var59,
                                        "Warden chest opening times by server and anarchy");
                            } catch (Throwable failure) {
                                if (failure instanceof IOException) {
                                    java.io.IOException var64 = (java.io.IOException) failure;

                                    ((Logger) LOGGER)
                                            .warn("Cannot save Warden chest timers", var64);
                                } else {
                                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                                }
                            }

                            return;
                        }

                        Object var23 = var21.next();
                        Entry var24 = (Entry) var23;
                        Object var25 = var24.getValue();

                        Iterator var28 = ((Map) var25).entrySet().iterator();

                        while (true) {
                            if (!var28.hasNext()) {
                                break;
                            }

                            Object var30 = var28.next();
                            Entry var31 = (Entry) var30;
                            Object var32 = var31.getValue();

                            long openingTimestampMillisResult =
                                    WardenChestState.openingTimestampMillisBody(
                                            (WardenChestState) var32);
                            Object var36 = var31.getValue();

                            if (WardenChestState.$vm$5a2ade03d3be8e9c((WardenChestState) var36)) {
                                if (Long.compare(openingTimestampMillisResult, var16) > 0) {
                                    String var40 = ((WardenChestTimerStore) var11).字梪;
                                    Object key = var24.getKey();
                                    String var42 = String.valueOf(key);
                                    Object key2 = var31.getKey();

                                    long var46 = BlockPos.ofFloored((Position) key2).asLong();

                                    String var49 = Concatenation.join(var40, var42, ".", var46);
                                    String var50 = Long.toString(openingTimestampMillisResult);
                                    var18.put(var49, var50);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void loadBody(Object instance, Object minecraft, Object worldState) {
        if (((MinecraftClient) minecraft).getNetworkHandler() != null) {
            if (((MinecraftClient) minecraft).getNetworkHandler().getServerInfo() != null) {
                String ip = ((MinecraftClient) minecraft).getNetworkHandler().getServerInfo().address;
                Locale root = Locale.ROOT;

                String var25 = Concatenation.join($vm$83f6239d1e25a8f2(ip.toLowerCase(root)), ".");
                String var26 = ((WardenChestTimerStore) instance).字梪;

                if (!var25.equals(var26)) {
                    ((WardenChestTimerStore) instance).字梪 = var25;
                    $vm$8badf88f027ad3b5(instance, worldState);
                    return;
                }

                if (MillisTimer.pollBody(((WardenChestTimerStore) instance).字梧, 5000L)) {
                    saveBody(instance, worldState);
                }

                return;
            }
        }
    }

    public static Object $vm$83f6239d1e25a8f2(Object var0) {
        Encoder var12 = Base64.getUrlEncoder().withoutPadding();
        Charset utf8 = StandardCharsets.UTF_8;
        byte[] bytes = ((String) var0).getBytes(utf8);
        return var12.encodeToString(bytes);
    }

    public static void $vm$8badf88f027ad3b5(Object var0, Object var1) {
        try {
            Object var11 = var0;
            Object var12 = var1;

            if (((WardenChestTimerStore) var0).字梨 == null) {
                Object var15 = $vm$8c00b8c8a927c520(var0);
                ((WardenChestTimerStore) var0).字梨 = var15;
            }

            ClassInitialization.ensureInitialized(HashMap.class);
            HashMap var16 = new HashMap();
            ((WardenChestTimerStore) var0).字梩 = var16;
            long var17 = System.currentTimeMillis();

            Iterator var21 =
                    ((Set) ((Properties) ((WardenChestTimerStore) var0).字梨).stringPropertyNames())
                            .iterator();

            while (true) {
                if (!var21.hasNext()) {
                    return;
                }

                Object var23 = var21.next();
                String var24 = (String) var23;
                String var25 = ((WardenChestTimerStore) var11).字梪;

                if (var24.startsWith(var25)) {
                    try {
                        int var28 = ((WardenChestTimerStore) var11).字梪.length();

                        String[] var32 = var24.substring(var28).split("\\.", (byte) 2);

                        if (Array.getLength(var32) == 2) {
                            int var37 = Integer.parseInt((String) ((Object) var32[0]));

                            Vec3d var43 =
                                    Vec3d.ofCenter(
                                            BlockPos.fromLong(
                                                    Long.parseLong((String) ((Object) var32[1]))));

                            long var46 =
                                    Long.parseLong(
                                            ((Properties) ((WardenChestTimerStore) var11).字梨)
                                                    .getProperty(var24));
                            List anarchies = WardenAnarchyPresets.ANARCHIES;
                            Integer var49 = var37;

                            if (anarchies.contains(var49)) {
                                if (WardenChestRoutes.find(var43) != null) {
                                    if (Long.compare(var46, var17) > 0) {
                                        if (Long.compare(var46 - var17, 21600000L) <= 0) {
                                            WardenWorldState.register_routesBody(var12, var37);

                                            Object var59 =
                                                    ((Map)
                                                                    WardenWorldState.chestsBody(
                                                                            var12, var37))
                                                            .get(var43);

                                            WardenChestState.restoreOpeningTimestampBody(
                                                    (WardenChestState) var59, var46);
                                            Map var61 = ((WardenChestTimerStore) var11).字梩;
                                            String var62 = Long.toString(var46);
                                            var61.put(var24, var62);
                                        }
                                    }
                                }
                            }
                        }
                    } catch (IllegalArgumentException failure) {
                        ((Logger) LOGGER).warn("Cannot read Warden chest timer {}", var24, failure);
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object $vm$8c00b8c8a927c520(Object var0) {
        try {
            Object var10 = var0;
            Path configPath = ((WardenChestTimerStore) var0).configPath;

            LinkOption[] var13 = new LinkOption[0];

            if (!Files.isRegularFile(configPath, var13)) {
                ClassInitialization.ensureInitialized(Properties.class);
                return new Properties();
            } else {
                try {
                    return AtomicProperties.load(((WardenChestTimerStore) var10).configPath);
                } catch (Throwable failure) {
                    if (failure instanceof IllegalArgumentException
                            || failure instanceof IOException) {
                        java.lang.Exception var22 = (java.lang.Exception) failure;

                        ((Logger) LOGGER).warn("Cannot read Warden chest timers", var22);
                        ClassInitialization.ensureInitialized(Properties.class);
                        return new Properties();
                    } else {
                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Predicate<Object> $vm$lambdaFactory$1627(WardenChestTimerStore var0) {
        return new WardenChestTimerStore.RecoveredLambda1627(var0);
    }

    public static BiConsumer<String, String> $vm$lambdaFactory$1628(Properties var0) {
        return new WardenChestTimerStore.RecoveredLambda1628(var0);
    }

    public static boolean $vm$access$1813(WardenChestTimerStore var0, Object var1) {
        return var0.lambda$save$0(var1);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1627 implements Predicate {
        private final WardenChestTimerStore capture0;

        public RecoveredLambda1627(WardenChestTimerStore var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return WardenChestTimerStore.$vm$access$1813(this.capture0, var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1628 implements BiConsumer {
        private final Properties capture0;

        public RecoveredLambda1628(Properties var1) {
            this.capture0 = var1;
        }

        @Override
        public void accept(Object var1, Object var2) {
            this.capture0.setProperty((String) var1, (String) var2);
        }
    }
}
