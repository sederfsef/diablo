package velvetprotect.api;

import ua.velvet.protection.annotations.Native;

import java.util.HashMap;
import java.util.Map;

public class UserProfile {
    private static final UserProfile instance = new UserProfile();
    private final Map<String, String> cache = new HashMap<>();
    private boolean nativeFailed = false;

    public static UserProfile getInstance() {
        return instance;
    }

    private UserProfile() {
        try {
            this.cache.put("username", this.getUsername());
            this.cache.put("role", this.getRole());
            this.cache.put("uid", this.getUid());
            this.cache.put("subTime", this.getSubsTime());
        } catch (UnsatisfiedLinkError var2) {
            this.nativeFailed = true;
        }
    }

    @Native(type = Native.Type.STANDARD)
    private native String getUsername();

    @Native(type = Native.Type.STANDARD)
    private native String getHwid();

    @Native(type = Native.Type.STANDARD)
    private native String getRole();

    @Native(type = Native.Type.STANDARD)
    private native String getUid();

    @Native(type = Native.Type.STANDARD)
    private native String getSubsTime();

    @Native(type = Native.Type.STANDARD)
    private native String nativeTraitorTag(String var1);

    @Native(type = Native.Type.STANDARD)
    public native void feedDetectSignal(int var1);

    public void signal(int bit) {
        try {
            this.feedDetectSignal(bit);
        } catch (Throwable var3) {
        }
    }

    @Native(type = Native.Type.STANDARD)
    public native void heartbeat();

    public void beat() {
        try {
            this.heartbeat();
        } catch (Throwable var2) {
        }
    }

    @Native(type = Native.Type.STANDARD)
    public static native void identifyClass(Class<?> var0, long var1);

    public static void attest(Class<?> c, long token) {
        try {
            identifyClass(c, token);
        } catch (Throwable var4) {
        }
    }

    @Native(type = Native.Type.STANDARD)
    public static native void identifyModule(Class<?> var0, long var1);

    public static void attestModule(Class<?> c, long token) {
        try {
            identifyModule(c, token);
        } catch (Throwable var4) {
        }
    }

    @Native(type = Native.Type.STANDARD)
    public static native void attestBootComplete();

    public static void attestBoot() {
        try {
            attestBootComplete();
        } catch (Throwable var1) {
        }
    }

    public String profile(String profile) {
        return this.cache.getOrDefault(profile, "");
    }

    public String watermarkToken() {
        String uid = this.profile("uid");
        if (uid != null && !uid.isEmpty()) {
            try {
                String tag = this.nativeTraitorTag(uid);
                return tag == null ? "" : tag;
            } catch (Throwable var3) {
                return "";
            }
        } else {
            return "";
        }
    }

    @Native(type = Native.Type.VMProtectBeginUltra)
    public boolean isProtectionValid() {
        if (this.nativeFailed) {
            return false;
        } else {
            String username = this.profile("username");
            String subTime = this.profile("subTime");
            if (username == null || username.isEmpty() || "null".equalsIgnoreCase(username)) {
                return false;
            } else if (subTime != null && !subTime.isEmpty() && !"null".equalsIgnoreCase(subTime)) {
                String s = subTime.trim();
                if (!s.isEmpty() && !"unknown".equalsIgnoreCase(s)) {
                    if (s.length() < 10) {
                        return true;
                    } else if (s.charAt(4) == '-' && s.charAt(7) == '-') {
                        char y0 = s.charAt(0);
                        char y1 = s.charAt(1);
                        char y2 = s.charAt(2);
                        char y3 = s.charAt(3);
                        char m0 = s.charAt(5);
                        char m1 = s.charAt(6);
                        char d0 = s.charAt(8);
                        char d1 = s.charAt(9);
                        if (y0 >= '0' && y0 <= '9' && y1 >= '0' && y1 <= '9' && y2 >= '0'
                                && y2 <= '9' && y3 >= '0' && y3 <= '9' && m0 >= '0' && m0 <= '9'
                                && m1 >= '0' && m1 <= '9' && d0 >= '0' && d0 <= '9' && d1 >= '0'
                                && d1 <= '9') {
                            int subInt =
                                    ((y0 - '0') * 1000
                                                            + (y1 - '0') * 100
                                                            + (y2 - '0') * 10
                                                            + (y3 - '0'))
                                                    * 10000
                                            + ((m0 - '0') * 10 + (m1 - '0')) * 100
                                            + (d0 - '0') * 10
                                            + (d1 - '0');
                            long days = System.currentTimeMillis() / 86400000L + 719468L;
                            long era = (days >= 0L ? days : days - 146096L) / 146097L;
                            long doe = days - era * 146097L;
                            long yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L;
                            long yy = yoe + era * 400L;
                            long doy = doe - (365L * yoe + yoe / 4L - yoe / 100L);
                            long mp = (5L * doy + 2L) / 153L;
                            long dd = doy - (153L * mp + 2L) / 5L + 1L;
                            long mm = mp < 10L ? mp + 3L : mp - 9L;
                            yy += mm <= 2L ? 1L : 0L;
                            int todayInt = (int) (yy * 10000L + mm * 100L + dd);
                            return subInt >= todayInt;
                        } else {
                            return true;
                        }
                    } else {
                        return true;
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    @Native(type = Native.Type.VMProtectBeginUltra)
    public void enforce() {
        if (!this.isProtectionValid()) {
            this.signal(4);
            if (!this.nativeFailed) {
                Runtime.getRuntime().halt(67);
            }
        }
    }
}
