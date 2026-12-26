package diadlo.module.impl.misc.autowarden;

import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Base64;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import java.util.Properties;
import java.util.Set;

import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import net.minecraft.client.MinecraftClient;

import net.minecraft.util.math.Vec3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class WardenHomeStore {
    private static final Object LOGGER;
    private final Path configPath;
    private Object 字椝;
    private String 字椞;

    public WardenHomeStore() {
        String[] var12 = new String[0];

        this.configPath = Path.of(System.getProperty("diadlo.dataDir", "C:\\Diadlo client"), "nightix-warden-homes.properties");

        this.字椞 = "";
    }

    public boolean load(MinecraftClient var1, WardenWorldState var2) {
        return loadBody(this, var1, var2);
    }

    // $VF: synthetic method
    private boolean lambda$save$0(Object var1) {
        return $vm$55c2a8894102b53f(this, var1);
    }

    // $VF: synthetic method
    private void lambda$load$0(WardenWorldState var1) {
        $vm$67a03727837dcddc(this, var1);
    }

    // $VF: synthetic method
    private static Runnable 榏肬聐(WardenHomeStore var0, WardenWorldState var1) {
        return $vm$lambdaFactory$1388(var0, var1);
    }

    // $VF: synthetic method
    private static IntPredicate 嗫溆洒() {
        return $vm$lambdaFactory$1389();
    }

    // $VF: synthetic method
    private static String 邏嘍惊(byte[] var0, Charset var1) {
        return new String(var0, var1);
    }

    // $VF: synthetic method
    private static Predicate<Object> 库陙銠(WardenHomeStore var0) {
        return $vm$lambdaFactory$1390(var0);
    }

    static {
        Logger logger = LoggerFactory.getLogger("nightix/warden-homes");
        LOGGER = logger;
    }

    public static void $vm$67a03727837dcddc(Object var0, Object var1) {
        $vm$b01091c25c68622b(var0, var1);
    }

    public static boolean $vm$55c2a8894102b53f(Object var0, Object var1) {
        boolean var13 = var1 instanceof String;
        if (!var13) return false;
        String var14 = (String) var1;
        String var15 = ((WardenHomeStore) var0).字椞;
        return var14.startsWith(var15);
    }

    public static boolean loadBody(Object instance, Object var1, Object var2) {
        Object var12 = instance;
        Object var14 = var2;

        if (((MinecraftClient) var1).player != null) {
            if (((MinecraftClient) var1).getNetworkHandler() != null) {
                if (((MinecraftClient) var1).getNetworkHandler().getServerInfo() != null) {
                    String ip = ((MinecraftClient) var1).getNetworkHandler().getServerInfo().address;
                    Locale root = Locale.ROOT;

                    Object var25 = $vm$6699edbee760c768(ip.toLowerCase(root));

                    String var28 = String.valueOf(((MinecraftClient) var1).player.getUuid());

                    String var31 = Concatenation.join(var25, ".", var28, ".");
                    String var32 = ((WardenHomeStore) instance).字椞;

                    if (var31.equals(var32)) {
                        return false;
                    }

                    ((WardenHomeStore) instance).字椞 = var31;

                    if (((WardenHomeStore) instance).字椝 == null) {
                        Object var37 = $vm$7608161ea5829aac(instance);
                        ((WardenHomeStore) instance).字椝 = var37;
                    }

                    ((WardenWorldState) var2).homesByAnarchy.clear();

                    Iterator var41 =
                            ((Set)
                                            ((Properties) ((WardenHomeStore) instance).字椝)
                                                    .stringPropertyNames())
                                    .iterator();

                    while (true) {
                        if (!var41.hasNext()) {
                            Runnable var52 = 榏肬聐((WardenHomeStore) var12, (WardenWorldState) var14);
                            WardenWorldState.setHomeChangeListenerBody(var14, var52);
                            return true;
                        }

                        Object var43 = var41.next();
                        String var44 = (String) var43;
                        String var45 = ((WardenHomeStore) var12).字椞;

                        if (var44.startsWith(var45)) {
                            String property =
                                    ((Properties) ((WardenHomeStore) var12).字椝).getProperty(var44);
                            $vm$c2e8790675b0ab1f(var12, var14, var44, property);
                        }
                    }
                }
            }
        }

        return false;
    }

    public static Object $vm$6699edbee760c768(Object var0) {
        Encoder var12 = Base64.getUrlEncoder().withoutPadding();
        Charset utf8 = StandardCharsets.UTF_8;
        byte[] bytes = ((String) var0).getBytes(utf8);
        return var12.encodeToString(bytes);
    }

    public static Object $vm$7608161ea5829aac(Object var0) {
        try {
            Object var10 = var0;
            Path configPath = ((WardenHomeStore) var0).configPath;

            LinkOption[] var13 = new LinkOption[0];

            if (!Files.isRegularFile(configPath, var13)) {
                ClassInitialization.ensureInitialized(Properties.class);
                return new Properties();
            } else {
                try {
                    return AtomicProperties.load(((WardenHomeStore) var10).configPath);
                } catch (Throwable failure) {
                    if (failure instanceof IllegalArgumentException
                            || failure instanceof IOException) {
                        java.lang.Exception var22 = (java.lang.Exception) failure;

                        ((Logger) LOGGER).warn("Cannot read Warden homes", var22);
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

    public static void $vm$b01091c25c68622b(Object var0, Object var1) {
        try {
            Object var11 = var0;

            if (((WardenHomeStore) var0).字椝 != null) {
                if (!((WardenHomeStore) var0).字椞.isEmpty()) {
                    Set var17 = ((Properties) ((WardenHomeStore) var0).字椝).keySet();
                    Predicate var18 = 库陙銠((WardenHomeStore) var0);
                    var17.removeIf(var18);

                    Iterator var21 = ((WardenWorldState) var1).homesByAnarchy.values().iterator();

                    while (true) {
                        if (!var21.hasNext()) {
                            try {
                                Path configPath = ((WardenHomeStore) var11).configPath;
                                Object var47 = ((WardenHomeStore) var11).字椝;

                                AtomicProperties.store(
                                        configPath,
                                        (Properties) var47,
                                        "Warden homes by server, account and anarchy");
                            } catch (Throwable failure) {
                                if (failure instanceof IOException) {
                                    java.io.IOException var52 = (java.io.IOException) failure;

                                    ((Logger) LOGGER).warn("Cannot save Warden homes", var52);
                                } else {
                                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                                }
                            }

                            return;
                        }

                        Object var23 = var21.next();

                        Iterator var25 = ((List) var23).iterator();

                        while (true) {
                            if (!var25.hasNext()) {
                                break;
                            }

                            Object var27 = var25.next();
                            WardenHome var28 = (WardenHome) var27;
                            Object positionResult = WardenHome.positionBody(var28);
                            String var30 = ((WardenHomeStore) var11).字椞;
                            int anarchyResult = WardenHome.anarchyBody(var28);

                            Object var33 = $vm$6699edbee760c768(WardenHome.nameBody(var28));

                            String var35 = Concatenation.join(var30, anarchyResult, ".", var33);
                            Object var36 = ((WardenHomeStore) var11).字椝;
                            double x = ((Vec3d) positionResult).x;
                            double y = ((Vec3d) positionResult).y;
                            double z = ((Vec3d) positionResult).z;

                            String var45 = Concatenation.join(x, ",", y, ",", z);
                            ((Properties) var36).setProperty(var35, var45);
                        }
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void $vm$c2e8790675b0ab1f(Object var0, Object var1, Object var2, Object var3) {
        try {
            Object var13 = var0;
            Object var14 = var1;
            Object var15 = var2;
            Object var16 = var3;

            try {
                int var18 = ((WardenHomeStore) var13).字椞.length();

                String[] var22 = ((String) var15).substring(var18).split("\\.", (byte) 2);

                String[] var24 = ((String) var16).split(",");

                if (Array.getLength(var22) == 2) {
                    if (Array.getLength(var24) == 3) {
                        int var31 = Integer.parseInt((String) ((Object) var22[0]));
                        Decoder urlDecoder = Base64.getUrlDecoder();

                        Object var34 = var22[1];
                        byte[] var35 = urlDecoder.decode((String) var34);
                        Charset utf8 = StandardCharsets.UTF_8;
                        String var37 = 邏嘍惊(var35, utf8);

                        double var40 = Double.parseDouble((String) ((Object) var24[0]));

                        double var44 = Double.parseDouble((String) ((Object) var24[1]));

                        double var48 = Double.parseDouble((String) ((Object) var24[2]));

                        if (!var37.isBlank()) {
                            IntStream var51 = var37.chars();
                            IntPredicate var52 = 嗫溆洒();

                            if (!var51.anyMatch(var52)) {
                                if (Double.isFinite(var40)) {
                                    if (Double.isFinite(var44)) {
                                        if (Double.isFinite(var48)) {
                                            Object homesResult =
                                                    WardenWorldState.homesBody(var14, var31);
                                            ClassInitialization.ensureInitialized(WardenHome.class);
                                            ClassInitialization.ensureInitialized(Vec3d.class);
                                            Vec3d vec3 = new Vec3d(var40, var44, var48);
                                            ClassInitialization.ensureInitialized(
                                                    MillisTimer.class);
                                            MillisTimer millisTimer = new MillisTimer();
                                            WardenHome wardenHome =
                                                    new WardenHome(var37, vec3, var31, millisTimer);
                                            ((List) homesResult).add(wardenHome);
                                            return;
                                        }
                                    }
                                }
                            }
                        }

                        return;
                    }
                }
            } catch (IllegalArgumentException failure) {
                ((Logger) LOGGER).warn("Cannot read Warden home {}", var2, failure);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Runnable $vm$lambdaFactory$1388(WardenHomeStore var0, WardenWorldState var1) {
        return new WardenHomeStore.RecoveredLambda1388(var0, var1);
    }

    public static IntPredicate $vm$lambdaFactory$1389() {
        return WardenHomeStore.RecoveredLambda1389.INSTANCE;
    }

    public static Predicate<Object> $vm$lambdaFactory$1390(WardenHomeStore var0) {
        return new WardenHomeStore.RecoveredLambda1390(var0);
    }

    public static void $vm$access$1615(WardenHomeStore var0, WardenWorldState var1) {
        var0.lambda$load$0(var1);
    }

    public static boolean $vm$access$1616(WardenHomeStore var0, Object var1) {
        return var0.lambda$save$0(var1);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1388 implements Runnable {
        private final WardenHomeStore capture0;
        private final WardenWorldState capture1;

        public RecoveredLambda1388(WardenHomeStore var1, WardenWorldState var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public void run() {
            WardenHomeStore.$vm$access$1615(this.capture0, this.capture1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1389 implements IntPredicate {
        public static final WardenHomeStore.RecoveredLambda1389 INSTANCE =
                new WardenHomeStore.RecoveredLambda1389();

        @Override
        public boolean test(int var1) {
            return Character.isWhitespace(var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1390 implements Predicate {
        private final WardenHomeStore capture0;

        public RecoveredLambda1390(WardenHomeStore var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return WardenHomeStore.$vm$access$1616(this.capture0, var1);
        }
    }
}
