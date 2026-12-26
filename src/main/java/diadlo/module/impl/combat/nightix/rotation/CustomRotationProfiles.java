package diadlo.module.impl.combat.nightix.rotation;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class CustomRotationProfiles {
    private static final Object LOGGER;
    private static final Object DIRECTORY;
    private static final Object GSON;
    private static final long MAX_PROFILE_SIZE = 65536L;
    public static final CustomRotationProfiles INSTANCE;
    private final List builtIns;
    private final List userProfiles;
    private Object activeProfile;

    private CustomRotationProfiles() {
        this.builtIns = (List) CustomRotationProfile.builtIns();
        ClassInitialization.ensureInitialized(ArrayList.class);

        this.userProfiles = new ArrayList();
        loadBody(this);
    }

    public synchronized List builtIns() {
        return (List) builtInsBody(this);
    }

    public synchronized List userProfiles() {
        return (List) userProfilesBody(this);
    }

    public synchronized CustomRotationProfile active() {
        return (CustomRotationProfile) activeBody(this);
    }

    public synchronized void select(CustomRotationProfile profile) {
        selectBody(this, profile);
    }

    public synchronized CustomRotationProfile duplicate(
            CustomRotationProfile profile, String name) {
        return (CustomRotationProfile) duplicateBody(this, profile, name);
    }

    public synchronized boolean rename(CustomRotationProfile profile, String name) {
        return renameBody(this, profile, name);
    }

    public synchronized void remove(CustomRotationProfile profile) {
        removeBody(this, profile);
    }

    public synchronized void save(CustomRotationProfile profile) {
        saveBody(this, profile);
    }

    public String exportJson(CustomRotationProfile profile) {
        return (String) exportJsonBody(this, profile);
    }

    public synchronized CustomRotationProfile importJson(String json) {
        return (CustomRotationProfile) importJsonBody(this, json);
    }

    private void load() {
        loadBody(this);
    }

    // $VF: synthetic method
    private static int lambda$load$0(CustomRotationProfile first, CustomRotationProfile second) {
        return $vm$f670604a40b127fb(first, second);
    }

    // $VF: synthetic method
    private static Comparator<CustomRotationProfile> profileNameComparator() {
        return $vm$lambdaFactory$1174();
    }

    static {
        Logger logger = LoggerFactory.getLogger("nightix/rotations");
        LOGGER = logger;

        String[] var13 = new String[0];

        Path directory = java.nio.file.Path.of(System.getProperty("diadlo.dataDir", "C:\\Diadlo client")).resolve("nightix-aura").resolve("rotations");
        DIRECTORY = directory;
        ClassInitialization.ensureInitialized(GsonBuilder.class);

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        GSON = gson;
        ClassInitialization.ensureInitialized(CustomRotationProfiles.class);
        CustomRotationProfiles instance = new CustomRotationProfiles();
        INSTANCE = instance;
    }

    public static Object activeBody(Object instance) {
        return ((CustomRotationProfiles) instance).activeProfile;
    }

    public static int $vm$f670604a40b127fb(Object var0, Object var1) {
        String name = ((CustomRotationProfile) var0).name;
        String name2 = ((CustomRotationProfile) var1).name;
        return name.compareToIgnoreCase(name2);
    }

    public static void loadBody(Object instance) {
        try {
            Object var10 = instance;

            ((CustomRotationProfiles) instance).userProfiles.clear();

            try {
                Object directory = DIRECTORY;

                FileAttribute[] var14 = new FileAttribute[0];
                Files.createDirectories((Path) directory, var14);

                DirectoryStream var17 = Files.newDirectoryStream((Path) DIRECTORY, "*.json");

                try {
                    Iterator var18 = var17.iterator();

                    while (true) {
                        if (!var18.hasNext()) {
                            break;
                        }

                        Object var20 = var18.next();
                        Path var21 = (Path) var20;

                        try {
                            if (Long.compare(Files.size(var21), 65536L) <= 0) {
                                Object gson = GSON;
                                Charset utf8 = StandardCharsets.UTF_8;
                                String var29 = Files.readString(var21, utf8);
                                Class<CustomRotationProfile> var30 = CustomRotationProfile.class;
                                Object var31 = ((Gson) gson).fromJson(var29, var30);
                                CustomRotationProfile var32 = (CustomRotationProfile) var31;
                                if (var32 != null) {
                                    var32.builtIn = false;
                                    CustomRotationProfile.sanitizeBody(var32);
                                    String name = var32.name;

                                    if (!nameExistsBody(var10, name)) {
                                        ((CustomRotationProfiles) var10).userProfiles.add(var32);
                                    }
                                }
                            }
                        } catch (Throwable failure) {
                            if (failure instanceof RuntimeException
                                    || failure instanceof IOException) {
                                java.lang.Exception var77 = (java.lang.Exception) failure;

                                Object logger = LOGGER;

                                Path fileName = var21.getFileName();
                                ((Logger) logger)
                                        .warn("Skipping rotation preset {}", fileName, var77);
                            } else {
                                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                            }
                        }
                    }
                } catch (Throwable failure2) {
                    if (var17 != null) {
                        try {
                            var17.close();
                        } catch (Throwable failure3) {
                            failure2.addSuppressed(failure3);
                        }
                    }

                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure2);
                }

                if (var17 != null) {
                    var17.close();
                }
            } catch (Throwable failure4) {
                if (failure4 instanceof IOException) {
                    java.io.IOException var79 = (java.io.IOException) failure4;

                    Object logger2 = LOGGER;

                    Object directory2 = DIRECTORY;
                    ((Logger) logger2).warn("Unable to list {}", directory2, var79);
                } else {
                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure4);
                }
            }

            List userProfiles = ((CustomRotationProfiles) var10).userProfiles;
            Comparator var49 = profileNameComparator();
            userProfiles.sort(var49);
            String var50 = "";

            try {
                Path var53 = ((Path) DIRECTORY).resolve("active.txt");

                LinkOption[] var55 = new LinkOption[0];

                if (Files.isRegularFile(var53, var55)) {
                    Charset utf82 = StandardCharsets.UTF_8;

                    var50 = Files.readString(var53, utf82).strip();
                }
            } catch (Throwable failure5) {
                if (failure5 instanceof IOException) {
                    java.io.IOException var75 = (java.io.IOException) failure5;
                } else {
                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure5);
                }
            }

            Object first = ((CustomRotationProfiles) var10).builtIns.getFirst();
            CustomRotationProfile activeProfile = (CustomRotationProfile) first;
            ((CustomRotationProfiles) var10).activeProfile = activeProfile;

            boolean var66 = var50.startsWith("builtin:");
            if (var66) {
                var50 = var50.substring((byte) 8);
            }

            List var68;
            if (var66) {
                var68 = ((CustomRotationProfiles) var10).builtIns;
            } else {
                var68 = ((CustomRotationProfiles) var10).userProfiles;
            }

            Iterator var69 = var68.iterator();

            while (true) {
                if (!var69.hasNext()) {
                    return;
                }

                Object var71 = var69.next();
                CustomRotationProfile activeProfile2 = (CustomRotationProfile) var71;

                if (activeProfile2.name.equals(var50)) {
                    ((CustomRotationProfiles) var10).activeProfile = activeProfile2;
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void removeBody(Object instance, Object profile) {
        if (!((CustomRotationProfile) profile).builtIn) {
            ((CustomRotationProfiles) instance).userProfiles.remove(profile);

            deleteFileBody(((CustomRotationProfile) profile).name);

            if (((CustomRotationProfiles) instance).activeProfile == profile) {
                Object first = ((CustomRotationProfiles) instance).builtIns.getFirst();
                CustomRotationProfile var20 = (CustomRotationProfile) first;
                selectBody(instance, var20);
            }
        }
    }

    public static void saveBody(Object instance, Object profile) {
        try {
            Object var11 = profile;

            if (!((CustomRotationProfile) profile).builtIn) {
                CustomRotationProfile.sanitizeBody(profile);

                try {
                    Object directory = DIRECTORY;

                    FileAttribute[] var15 = new FileAttribute[0];
                    Files.createDirectories((Path) directory, var15);

                    Object fileResult = fileBody(((CustomRotationProfile) var11).name);

                    String var22 =
                            Concatenation.join(
                                    String.valueOf(((Path) fileResult).getFileName()), ".part");
                    Path var23 = ((Path) fileResult).resolveSibling(var22);

                    String var25 = ((Gson) GSON).toJson(var11);
                    Charset utf8 = StandardCharsets.UTF_8;

                    OpenOption[] var28 = new OpenOption[0];
                    Files.writeString(var23, var25, utf8, var28);

                    CopyOption[] var30 = new CopyOption[1];

                    StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                    var30[0] = replaceExisting;
                    Files.move(var23, (Path) fileResult, var30);
                } catch (Throwable failure) {
                    if (failure instanceof RuntimeException || failure instanceof IOException) {
                        java.lang.Exception var37 = (java.lang.Exception) failure;

                        Object logger = LOGGER;

                        String name = ((CustomRotationProfile) profile).name;
                        ((Logger) logger).warn("Unable to save rotation preset {}", name, var37);
                    } else {
                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object builtInsBody(Object instance) {
        return List.copyOf(((CustomRotationProfiles) instance).builtIns);
    }

    public static Object duplicateBody(Object instance, Object profile, Object name) {
        Object uniqueNameResult = uniqueNameBody(instance, name);
        Object copyResult = CustomRotationProfile.copyBody(profile, uniqueNameResult);
        CustomRotationProfile.sanitizeBody(copyResult);

        ((CustomRotationProfiles) instance).userProfiles.add(copyResult);
        saveBody(instance, copyResult);
        return copyResult;
    }

    public static Object exportJsonBody(Object instance, Object profile) {
        return ((Gson) GSON).toJson(profile);
    }

    public static Object importJsonBody(Object instance, Object json) {
        try {
            Object var11 = instance;
            Object var12 = json;
            if (json != null) {
                if (Long.compare((long) ((String) json).length(), 65536L) <= 0) {
                    try {
                        Object gson = GSON;
                        Class<CustomRotationProfile> var21 = CustomRotationProfile.class;
                        Object var22 = ((Gson) gson).fromJson((String) var12, var21);
                        CustomRotationProfile var23 = (CustomRotationProfile) var22;
                        if (var23 != null) {
                            if (((List) var23.curve) != null) {
                                if (((List) var23.points) != null) {
                                    var23.builtIn = false;
                                    CustomRotationProfile.sanitizeBody(var23);
                                    String name = var23.name;
                                    Object name2 = uniqueNameBody(var11, name);
                                    var23.name = (String) name2;

                                    ((CustomRotationProfiles) var11).userProfiles.add(var23);
                                    saveBody(var11, var23);
                                    return var23;
                                }
                            }
                        }

                        return null;
                    } catch (RuntimeException failure) {
                        return null;
                    }
                }
            }

            return null;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object userProfilesBody(Object instance) {
        return List.copyOf(((CustomRotationProfiles) instance).userProfiles);
    }

    public static boolean renameBody(Object instance, Object profile, Object var2) {
        String name;
        if (var2 == null) {
            name = "";
        } else {
            name = ((String) var2).strip();
        }

        if (!(!((CustomRotationProfile) profile).builtIn)) return false;
        if (!(!name.isEmpty())) return false;
        if (!(name.length() <= 32)) return false;
        String name2 = ((CustomRotationProfile) profile).name;
        if (!(!name.equals(name2))) return false;
        if (!(!nameExistsBody(instance, name))) return false;
        deleteFileBody(((CustomRotationProfile) profile).name);
        ((CustomRotationProfile) profile).name = name;
        saveBody(instance, profile);
        if (((CustomRotationProfiles) instance).activeProfile == profile) {
            selectBody(instance, profile);
        }
        return true;
    }

    public static void selectBody(Object instance, Object profile) {
        try {
            Object var12 = profile;
            if (profile != null) {
                ((CustomRotationProfiles) instance).activeProfile = profile;

                try {
                    Object directory = DIRECTORY;

                    FileAttribute[] var15 = new FileAttribute[0];
                    Files.createDirectories((Path) directory, var15);

                    Path var18 = ((Path) DIRECTORY).resolve("active.txt");
                    boolean builtIn = ((CustomRotationProfile) var12).builtIn;
                    String var20;
                    if (builtIn) {
                        var20 = "builtin:";
                    } else {
                        var20 = "";
                    }

                    String name = ((CustomRotationProfile) var12).name;
                    String var22 = Concatenation.join(var20, name);
                    Charset utf8 = StandardCharsets.UTF_8;

                    OpenOption[] var25 = new OpenOption[0];
                    Files.writeString(var18, var22, utf8, var25);
                } catch (Throwable failure) {
                    if (failure instanceof IOException) {
                        java.io.IOException var29 = (java.io.IOException) failure;

                        ((Logger) LOGGER).warn("Unable to save the active rotation", var29);
                    } else {
                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object fileBody(Object name) {
        try {
            ClassInitialization.ensureInitialized(StringBuilder.class);
            StringBuilder stringBuilder = new StringBuilder();
            Locale root = Locale.ROOT;

            char[] var14 = ((String) name).toLowerCase(root).toCharArray();
            int length = Array.getLength(var14);

            for (int var16 = 0; var16 < length; var16++) {
                char var17 = var14[var16];

                if (!Character.isLetterOrDigit(var17)) {
                    if (var17 != 45) {
                        if (var17 != 95) {
                            var17 = '_';
                        }
                    }
                }

                stringBuilder.append(var17);
            }

            Object directory = DIRECTORY;
            String var22 = String.valueOf(stringBuilder);

            String var24 = Integer.toHexString(((String) name).hashCode());

            String var27 = Concatenation.join(var22, "-", var24, ".json");
            return ((Path) directory).resolve(var27);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void deleteFileBody(Object name) {
        try {
            Object var10 = name;

            try {
                Files.deleteIfExists((Path) fileBody(var10));
            } catch (Throwable failure) {
                if (failure instanceof IOException) {
                    java.io.IOException var13 = (java.io.IOException) failure;
                } else {
                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static boolean nameExistsBody(Object instance, Object name) {
        Object var12 = name;

        Iterator var14 = ((CustomRotationProfiles) instance).builtIns.iterator();

        boolean var19;
        do {
            if (!var14.hasNext()) {
                Iterator var22 = ((CustomRotationProfiles) instance).userProfiles.iterator();

                boolean var27;
                do {
                    if (!var22.hasNext()) {
                        return false;
                    }

                    Object var24 = var22.next();

                    var27 = ((CustomRotationProfile) var24).name.equalsIgnoreCase((String) var12);
                } while (!var27);

                return true;
            }

            Object var16 = var14.next();

            var19 = ((CustomRotationProfile) var16).name.equalsIgnoreCase((String) var12);
        } while (!var19);

        return true;
    }

    public static Object uniqueNameBody(Object instance, Object name) {
        Object var11;
        String var14;
        label29:
        {
            var11 = instance;
            if (name != null) {
                if (!((String) name).isBlank()) {
                    var14 = ((String) name).strip();
                    break label29;
                }
            }

            var14 = "Мой пресет";
        }

        if (var14.length() > 28) {
            var14 = var14.substring((byte) 0, (byte) 28);
        }

        if (!nameExistsBody(instance, var14)) {
            return var14;
        } else {
            int var20 = 2;

            while (true) {
                String var22 = Concatenation.join(var14, " ", var20);

                if (!nameExistsBody(var11, var22)) {
                    return Concatenation.join(var14, " ", var20);
                }

                var20++;
            }
        }
    }

    public static Comparator<CustomRotationProfile> $vm$lambdaFactory$1174() {
        return CustomRotationProfiles.RecoveredLambda1174.INSTANCE;
    }

    public static int $vm$access$1436(CustomRotationProfile var0, CustomRotationProfile var1) {
        return lambda$load$0(var0, var1);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1174 implements Comparator {
        public static final CustomRotationProfiles.RecoveredLambda1174 INSTANCE =
                new CustomRotationProfiles.RecoveredLambda1174();

        @Override
        public int compare(Object var1, Object var2) {
            return CustomRotationProfiles.$vm$access$1436(
                    (CustomRotationProfile) var1, (CustomRotationProfile) var2);
        }
    }
}
