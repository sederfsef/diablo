package diadlo.module.impl.combat.nightix.recovery;

/** Preserve the VM's ordered StringBuilder appends, including null and primitive boxes. */
public final class Concatenation {
    private Concatenation() {}

    public static String join(Object... parts) {
        StringBuilder result = new StringBuilder();
        for (Object part : parts) result.append(part);
        return result.toString();
    }
}
