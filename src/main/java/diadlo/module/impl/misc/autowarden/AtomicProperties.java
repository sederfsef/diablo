package diadlo.module.impl.misc.autowarden;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Properties;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class AtomicProperties {
    private AtomicProperties() {}

    public static Properties load(Path path) throws IOException {
        try {
            return (Properties) $vm$c24e4a0accac9b69(path);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void store(Path path, Properties properties, String comment) throws IOException {
        try {
            $vm$e92e67702c729886(path, properties, comment);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object $vm$c24e4a0accac9b69(Object var0) throws java.io.IOException {
        try {
            try {
                ClassInitialization.ensureInitialized(Properties.class);
                Properties properties = new Properties();

                OpenOption[] var13 = new OpenOption[0];
                InputStream var14 = Files.newInputStream((Path) var0, var13);

                try {
                    properties.load(var14);
                } catch (Throwable failure) {
                    if (var14 != null) {
                        try {
                            var14.close();
                        } catch (Throwable failure2) {
                            failure.addSuppressed(failure2);
                        }
                    }

                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                }

                if (var14 != null) {
                    var14.close();
                }

                return properties;
            } catch (Throwable failure3) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure3);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    // $VF: Could not inline inconsistent finally blocks
    // Please report this to the Vineflower issue tracker, at
    // https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have
    // the rights to distribute it!)
    public static void $vm$e92e67702c729886(Object var0, Object var1, Object var2)
            throws java.io.IOException {
        try {
            try {
                Object var12 = var0;
                Object var13 = var1;
                Object var14 = var2;
                Path parent = ((Path) var0).getParent();

                FileAttribute[] var17 = new FileAttribute[0];
                Files.createDirectories(parent, var17);
                Path parent2 = ((Path) var0).getParent();

                FileAttribute[] var22 = new FileAttribute[0];
                Path var23 = Files.createTempFile(parent2, ".cfg-", ".tmp", var22);

                try {
                    OpenOption[] var25 = new OpenOption[0];
                    OutputStream var26 = Files.newOutputStream(var23, var25);

                    try {
                        ((Properties) var13).store(var26, (String) var14);
                    } catch (Throwable failure) {
                        if (var26 != null) {
                            try {
                                var26.close();
                            } catch (Throwable failure2) {
                                failure.addSuppressed(failure2);
                            }
                        }

                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                    }

                    if (var26 != null) {
                        var26.close();
                    }

                    try {
                        CopyOption[] var30 = new CopyOption[2];

                        StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                        var30[0] = replaceExisting;

                        StandardCopyOption atomicMove = StandardCopyOption.ATOMIC_MOVE;
                        var30[1] = atomicMove;
                        Files.move(var23, (Path) var12, var30);
                    } catch (Throwable failure3) {
                        if (failure3 instanceof AtomicMoveNotSupportedException) {
                            java.nio.file.AtomicMoveNotSupportedException var46 =
                                    (java.nio.file.AtomicMoveNotSupportedException) failure3;

                            CopyOption[] var37 = new CopyOption[1];

                            StandardCopyOption replaceExisting2 =
                                    StandardCopyOption.REPLACE_EXISTING;
                            var37[0] = replaceExisting2;
                            Files.move(var23, (Path) var12, var37);
                        } else {
                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure3);
                        }
                    }
                } catch (Throwable failure4) {
                    Files.deleteIfExists(var23);
                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure4);
                }

                Files.deleteIfExists(var23);
            } catch (Throwable failure5) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure5);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }
}
