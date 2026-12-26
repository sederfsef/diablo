package diadlo.module.impl.combat.nightix.recovery;

/** Keep class initialization at the original allocation instruction during constructor resugaring. */
public final class ClassInitialization {
    private ClassInitialization() {}

    public static void ensureInitialized(Class<?> type) {
        try {
            Class.forName(type.getName(), true, type.getClassLoader());
        } catch (ClassNotFoundException failure) {
            NoClassDefFoundError error = new NoClassDefFoundError(type.getName());
            error.initCause(failure);
            throw error;
        }
    }
}
