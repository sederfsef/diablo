package diadlo.module.impl.combat.nightix.recovery;

/** Retain the VM's erased reference slots across Java's unrelated final reference types. */
public final class ReferenceConversions {
    private ReferenceConversions() {}

    public static Object erase(Object value) {
        return value;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Throwable> RuntimeException rethrow(Throwable failure) throws T {
        throw (T) failure;
    }
}
