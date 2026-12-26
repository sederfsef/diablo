package diadlo.module.impl.misc.autowarden;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class WeakResetCallbacks {
    private static final Object CALLBACKS;

    private WeakResetCallbacks() {}

    public static synchronized void register(Runnable var0) {
        registerBody(var0);
    }

    public static synchronized void runAll() {
        runAllBody();
    }

    // $VF: synthetic method
    private static boolean lambda$register$0(WeakReference var0) {
        return $vm$e1600c29c2d8acc6(var0);
    }

    // $VF: synthetic method
    private static Predicate<WeakReference> 粱輲臌() {
        return $vm$lambdaFactory$1947();
    }

    static {
        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList callbacks = new ArrayList();
        CALLBACKS = callbacks;
    }

    public static boolean $vm$e1600c29c2d8acc6(Object var0) {
        Object var11 = ((WeakReference) var0).get();
        boolean var12;
        var12 = var11 == null;

        return var12;
    }

    public static void registerBody(Object var0) {
        Object callbacks = CALLBACKS;
        Predicate var12 = 粱輲臌();
        ((List) callbacks).removeIf(var12);
        Object callbacks2 = CALLBACKS;
        ClassInitialization.ensureInitialized(WeakReference.class);
        WeakReference weakReference = new WeakReference<>(var0);
        ((List) callbacks2).add(weakReference);
    }

    public static void runAllBody() {
        Iterator var10 = ((List) CALLBACKS).iterator();

        while (true) {
            if (!var10.hasNext()) {
                return;
            }

            Object var12 = var10.next();

            Object var14 = ((WeakReference) var12).get();
            Runnable var15 = (Runnable) var14;
            if (var15 != null) {
                var15.run();
            }
        }
    }

    public static Predicate<WeakReference> $vm$lambdaFactory$1947() {
        return WeakResetCallbacks.RecoveredLambda1947.INSTANCE;
    }

    public static boolean $vm$access$2069(WeakReference var0) {
        return lambda$register$0(var0);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1947 implements Predicate {
        public static final WeakResetCallbacks.RecoveredLambda1947 INSTANCE =
                new WeakResetCallbacks.RecoveredLambda1947();

        @Override
        public boolean test(Object var1) {
            return WeakResetCallbacks.$vm$access$2069((WeakReference) var1);
        }
    }
}
