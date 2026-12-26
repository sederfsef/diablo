package velvetprotect.api;

public final class VelvetProtect {
    private VelvetProtect() {}

    private static UserProfile up() {
        return UserProfile.getInstance();
    }

    public static String username() {
        return up().profile("username");
    }

    public static String uid() {
        return up().profile("uid");
    }

    public static String role() {
        return up().profile("role");
    }

    public static String subTime() {
        return up().profile("subTime");
    }

    public static String get(String key) {
        return up().profile(key);
    }

    public static boolean valid() {
        return up().isProtectionValid();
    }

    public static void enforce() {
        up().enforce();
    }

    public static void beat() {
        up().beat();
    }

    public static void signal(int bit) {
        up().signal(bit);
    }
}
