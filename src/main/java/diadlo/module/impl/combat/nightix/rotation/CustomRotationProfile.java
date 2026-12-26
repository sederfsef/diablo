package diadlo.module.impl.combat.nightix.rotation;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import diadlo.module.impl.combat.nightix.rotation.CustomRotationSettings.Def;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class CustomRotationProfile {
    public static final float MAX_CURVE_TIME = 12.0F;
    public static final float MIN_CURVE_VALUE = -15.0F;
    public static final float MAX_CURVE_VALUE = 40.0F;
    public static final int MAX_POINTS = 8;
    public static final int MAX_KEYS = 16;
    public static final int FRONT = 0;
    public static final int SIDE = 1;
    public static final int BACK = 2;
    public String name;
    public transient boolean builtIn;
    public List<CustomRotationProfile.AimPoint> points;
    public List<CustomRotationProfile.AimPoint> sidePoints;
    public List<CustomRotationProfile.AimPoint> backPoints;
    public List<CustomRotationProfile.Key> curve;
    public float hitT;
    public Map<String, Float> settings;

    public CustomRotationProfile(String name) {
        ClassInitialization.ensureInitialized(ArrayList.class);

        this.points = new ArrayList();
        ClassInitialization.ensureInitialized(ArrayList.class);

        this.sidePoints = new ArrayList();
        ClassInitialization.ensureInitialized(ArrayList.class);

        this.backPoints = new ArrayList();
        ClassInitialization.ensureInitialized(ArrayList.class);

        this.curve = new ArrayList();

        this.hitT = 6.0F;
        ClassInitialization.ensureInitialized(HashMap.class);

        this.settings = new HashMap();
        this.name = name;
    }

    public CustomRotationProfile copy(String name) {
        return (CustomRotationProfile) copyBody(this, name);
    }

    public List<CustomRotationProfile.AimPoint> pointsFor(int pointSet) {
        return (List<CustomRotationProfile.AimPoint>) pointsForBody(this, pointSet);
    }

    public List<CustomRotationProfile.AimPoint> effectivePoints(int pointSet) {
        return (List<CustomRotationProfile.AimPoint>) effectivePointsBody(this, pointSet);
    }

    public float get(String id) {
        return getBody(this, id);
    }

    public boolean enabled(String id) {
        return enabledBody(this, id);
    }

    public int choice(String id) {
        return choiceBody(this, id);
    }

    public void set(String id, float value) {
        setBody(this, id, value);
    }

    public CustomRotationProfile sanitize() {
        return (CustomRotationProfile) sanitizeBody(this);
    }

    public float value(float time) {
        return valueBody(this, time);
    }

    public static float valueOf(List<CustomRotationProfile.Key> curve, float time) {
        return valueOfBody(curve, time);
    }

    static float clamp(float value, float minimum, float maximum) {
        return clampBody(value, minimum, maximum);
    }

    static List<CustomRotationProfile> builtIns() {
        return (List<CustomRotationProfile>) builtInsBody();
    }

    // $VF: synthetic method
    private static double lambda$sanitize$1(CustomRotationProfile.Key key) {
        return $vm$9270fa7ca5901c37(key);
    }

    // $VF: synthetic method
    private static boolean lambda$sanitize$0(CustomRotationProfile.Key key) {
        return $vm$9ec570768b3f0da4(key);
    }

    // $VF: synthetic method
    private static Predicate<CustomRotationProfile.Key> invalidKeyPredicate() {
        return $vm$lambdaFactory$1172();
    }

    // $VF: synthetic method
    private static ToDoubleFunction keyTimeFunction() {
        return $vm$lambdaFactory$1173();
    }

    public static Object builtInsBody() {
        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList var9 = new ArrayList();
        ClassInitialization.ensureInitialized(CustomRotationProfile.class);

        CustomRotationProfile customRotationProfile = new CustomRotationProfile("Плавная");
        List points = customRotationProfile.points;
        ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);

        CustomRotationProfile.AimPoint aimPoint =
                new CustomRotationProfile.AimPoint(0.0F, 0.85F, 0.3F, 0.04F, false);
        points.add(aimPoint);
        List points2 = customRotationProfile.points;
        ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);

        CustomRotationProfile.AimPoint aimPoint2 =
                new CustomRotationProfile.AimPoint(0.0F, 0.6F, 0.5F, 0.08F, true);
        points2.add(aimPoint2);
        List points3 = customRotationProfile.points;
        ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);

        CustomRotationProfile.AimPoint aimPoint3 =
                new CustomRotationProfile.AimPoint(0.0F, 0.45F, 0.2F, 0.06F, false);
        points3.add(aimPoint3);

        float[] var34 = new float[10];

        var34[0] = 0.0F;

        var34[1] = 40.0F;

        var34[2] = 2.0F;

        var34[3] = 20.0F;

        var34[4] = 4.0F;

        var34[5] = 6.0F;

        var34[6] = 6.0F;

        var34[7] = 0.0F;

        var34[8] = 12.0F;

        var34[9] = 0.0F;
        addCurveKeysBody(customRotationProfile, var34);

        customRotationProfile.hitT = 6.0F;
        var9.add(customRotationProfile);
        ClassInitialization.ensureInitialized(CustomRotationProfile.class);

        CustomRotationProfile customRotationProfile2 =
                new CustomRotationProfile("Перелёт и отворот");
        List points4 = customRotationProfile2.points;
        ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);

        CustomRotationProfile.AimPoint aimPoint4 =
                new CustomRotationProfile.AimPoint(0.0F, 0.88F, 0.25F, 0.03F, false);
        points4.add(aimPoint4);
        List points5 = customRotationProfile2.points;
        ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);

        CustomRotationProfile.AimPoint aimPoint5 =
                new CustomRotationProfile.AimPoint(0.0F, 0.62F, 0.45F, 0.12F, true);
        points5.add(aimPoint5);
        List points6 = customRotationProfile2.points;
        ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);
        float var73 = -0.1F;

        CustomRotationProfile.AimPoint aimPoint6 =
                new CustomRotationProfile.AimPoint(var73, 0.45F, 0.2F, 0.06F, false);
        points6.add(aimPoint6);
        List points7 = customRotationProfile2.points;
        ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);

        CustomRotationProfile.AimPoint aimPoint7 =
                new CustomRotationProfile.AimPoint(0.0F, 0.2F, 0.1F, 0.04F, false);
        points7.add(aimPoint7);

        float[] var87 = new float[16];

        var87[0] = 0.0F;

        var87[1] = 40.0F;

        var87[2] = 1.5F;

        var87[3] = 10.0F;

        var87[4] = 3.0F;

        var87[5] = 0.0F;

        var87[6] = 4.8F;

        float var103 = -3.2F;
        var87[7] = var103;

        var87[8] = 7.0F;

        var87[9] = 0.0F;

        var87[10] = 8.0F;

        var87[11] = 0.0F;

        var87[12] = 9.6F;

        var87[13] = 9.0F;

        var87[14] = 12.0F;

        var87[15] = 0.0F;
        addCurveKeysBody(customRotationProfile2, var87);

        customRotationProfile2.hitT = 8.0F;
        var9.add(customRotationProfile2);
        ClassInitialization.ensureInitialized(CustomRotationProfile.class);

        CustomRotationProfile customRotationProfile3 = new CustomRotationProfile("Резкая");
        List points8 = customRotationProfile3.points;
        ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);

        CustomRotationProfile.AimPoint aimPoint8 =
                new CustomRotationProfile.AimPoint(0.0F, 0.6F, 1.0F, 0.02F, true);
        points8.add(aimPoint8);

        float[] var131 = new float[6];

        var131[0] = 0.0F;

        var131[1] = 40.0F;

        var131[2] = 1.0F;

        var131[3] = 0.0F;

        var131[4] = 12.0F;

        var131[5] = 0.0F;
        addCurveKeysBody(customRotationProfile3, var131);

        customRotationProfile3.hitT = 1.0F;
        var9.add(customRotationProfile3);
        ClassInitialization.ensureInitialized(CustomRotationProfile.class);

        CustomRotationProfile customRotationProfile4 = new CustomRotationProfile("Ленивая");
        List points9 = customRotationProfile4.points;
        ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);

        CustomRotationProfile.AimPoint aimPoint9 =
                new CustomRotationProfile.AimPoint(0.0F, 0.7F, 0.6F, 0.1F, true);
        points9.add(aimPoint9);
        List points10 = customRotationProfile4.points;
        ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);

        CustomRotationProfile.AimPoint aimPoint10 =
                new CustomRotationProfile.AimPoint(0.0F, 0.5F, 0.4F, 0.1F, false);
        points10.add(aimPoint10);

        float[] var162 = new float[10];

        var162[0] = 0.0F;

        var162[1] = 40.0F;

        var162[2] = 4.0F;

        var162[3] = 25.0F;

        var162[4] = 8.0F;

        var162[5] = 8.0F;

        var162[6] = 10.0F;

        var162[7] = 0.0F;

        var162[8] = 12.0F;

        var162[9] = 0.0F;
        addCurveKeysBody(customRotationProfile4, var162);

        customRotationProfile4.hitT = 10.0F;

        setBody(customRotationProfile4, "jitter", 1.0F);

        setBody(customRotationProfile4, "drift", 1.0F);
        var9.add(customRotationProfile4);
        Iterator var188 = var9.iterator();

        while (true) {
            if (!var188.hasNext()) {
                return var9;
            }

            Object var190 = var188.next();
            CustomRotationProfile var191 = (CustomRotationProfile) var190;

            var191.builtIn = true;
            sanitizeBody(var191);
        }
    }

    public static float clampBody(float var0, float minimum, float maximum) {
        float var15 = Math.min(maximum, var0);
        return Math.max(minimum, var15);
    }

    public static Object copyBody(Object instance, Object var1) {
        ClassInitialization.ensureInitialized(CustomRotationProfile.class);
        CustomRotationProfile customRotationProfile = new CustomRotationProfile((String) var1);

        Iterator var15 = ((List) ((CustomRotationProfile) instance).points).iterator();

        while (true) {
            if (!var15.hasNext()) {
                Iterator var22 = ((List) ((CustomRotationProfile) instance).sidePoints).iterator();

                while (true) {
                    if (!var22.hasNext()) {
                        Iterator var29 =
                                ((List) ((CustomRotationProfile) instance).backPoints).iterator();

                        while (true) {
                            if (!var29.hasNext()) {
                                Iterator var36 =
                                        ((List) ((CustomRotationProfile) instance).curve)
                                                .iterator();

                                while (true) {
                                    if (!var36.hasNext()) {
                                        float hitT = ((CustomRotationProfile) instance).hitT;
                                        customRotationProfile.hitT = hitT;
                                        Map settings = customRotationProfile.settings;
                                        Map settings2 = ((CustomRotationProfile) instance).settings;
                                        settings.putAll(settings2);
                                        return customRotationProfile;
                                    }

                                    Object var38 = var36.next();
                                    CustomRotationProfile.Key var39 =
                                            (CustomRotationProfile.Key) var38;
                                    List curve = customRotationProfile.curve;
                                    ClassInitialization.ensureInitialized(
                                            CustomRotationProfile.Key.class);
                                    float t = var39.t;
                                    float var42 = var39.value;
                                    CustomRotationProfile.Key key =
                                            new CustomRotationProfile.Key(t, var42);
                                    curve.add(key);
                                }
                            }

                            Object var31 = var29.next();
                            CustomRotationProfile.AimPoint var32 =
                                    (CustomRotationProfile.AimPoint) var31;
                            List backPoints = customRotationProfile.backPoints;
                            Object copyResult = CustomRotationProfile.AimPoint.copyBody(var32);
                            backPoints.add(copyResult);
                        }
                    }

                    Object var24 = var22.next();
                    CustomRotationProfile.AimPoint var25 = (CustomRotationProfile.AimPoint) var24;
                    List sidePoints = customRotationProfile.sidePoints;
                    Object copyResult2 = CustomRotationProfile.AimPoint.copyBody(var25);
                    sidePoints.add(copyResult2);
                }
            }

            Object var17 = var15.next();
            CustomRotationProfile.AimPoint var18 = (CustomRotationProfile.AimPoint) var17;
            List points = customRotationProfile.points;
            Object copyResult3 = CustomRotationProfile.AimPoint.copyBody(var18);
            points.add(copyResult3);
        }
    }

    public static float getBody(Object instance, Object id) {
        try {
            Def var13 = CustomRotationSettings.find((String) id);
            if (var13 == null) {
                ClassInitialization.ensureInitialized(IllegalArgumentException.class);

                String var15 = Concatenation.join("Unknown rotation setting ", id);

                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                        (Throwable) new IllegalArgumentException(var15));
            } else {
                Object var18 = ((Map) ((CustomRotationProfile) instance).settings).get(id);
                Float var19 = (Float) var18;
                float var20;
                if (var19 == null) {
                    var20 = Def.defBody(var13);
                } else {
                    float var21 = var19;
                    var20 = Def.clampBody(var13, var21);
                }

                return var20;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static boolean $vm$9ec570768b3f0da4(Object var0) {
        return !((var0 != null)
                && Float.isFinite(((CustomRotationProfile.Key) var0).t)
                && Float.isFinite(((CustomRotationProfile.Key) var0).value));
    }

    public static double $vm$9270fa7ca5901c37(Object var0) {
        return ((CustomRotationProfile.Key) var0).t;
    }

    public static float valueBody(Object instance, float time) {
        return valueOfBody((List) ((CustomRotationProfile) instance).curve, time);
    }

    public static float valueOfBody(Object var0, float time) {
        Object var12 = var0;
        float var11 = time;
        int var13 = ((List) var0).size();
        if (var13 == 0) {
            return 0.0F;
        } else {
            Object first = ((List) var0).getFirst();

            float t = ((CustomRotationProfile.Key) first).t;
            int var18 =
                    time != t
                            ? (!Float.isNaN(time) && !Float.isNaN(t) ? Float.compare(time, t) : 1)
                            : 0;
            if (var18 <= 0) {
                Object first2 = ((List) var0).getFirst();

                return ((CustomRotationProfile.Key) first2).value;
            } else {
                Object last = ((List) var0).getLast();

                float t2 = ((CustomRotationProfile.Key) last).t;
                int var25 =
                        time != t2
                                ? (!Float.isNaN(time) && !Float.isNaN(t2)
                                        ? Float.compare(time, t2)
                                        : -1)
                                : 0;
                if (var25 >= 0) {
                    Object last2 = ((List) var0).getLast();

                    return ((CustomRotationProfile.Key) last2).value;
                } else {
                    int var29 = 0;

                    while (true) {
                        int var31 = var13 - 2;
                        if (var29 >= var31) {
                            break;
                        }

                        int var33 = var29 + 1;
                        Object var34 = ((List) var12).get(var33);

                        float t3 = ((CustomRotationProfile.Key) var34).t;
                        int var37 =
                                var11 != t3
                                        ? (!Float.isNaN(var11) && !Float.isNaN(t3)
                                                ? Float.compare(var11, t3)
                                                : -1)
                                        : 0;
                        if (var37 <= 0) {
                            break;
                        }

                        var29++;
                    }

                    Object var38 = ((List) var12).get(var29);
                    CustomRotationProfile.Key var39 = (CustomRotationProfile.Key) var38;

                    int var41 = var29 + 1;
                    Object var42 = ((List) var12).get(var41);
                    CustomRotationProfile.Key var43 = (CustomRotationProfile.Key) var42;
                    float t4 = var43.t;
                    float t5 = var39.t;
                    float var46 = t4 - t5;

                    int var48 =
                            var46 != 1.0E-4F
                                    ? (!Float.isNaN(var46) && !Float.isNaN(1.0E-4F)
                                            ? Float.compare(var46, 1.0E-4F)
                                            : 1)
                                    : 0;
                    if (var48 <= 0) {
                        return var43.value;
                    } else {
                        float t6 = var39.t;

                        float var52 = (var11 - t6) / var46;

                        float var54 = tangentBody(var12, var29) * var46;

                        int var56 = var29 + 1;

                        float var58 = tangentBody(var12, var56) * var46;
                        float var60 = var52 * var52;
                        float var61 = var60 * var52;

                        float var63 = 2.0F * var61;

                        float var65 = 3.0F * var60;

                        float var68 = (var63 - var65) + 1.0F;
                        float var69 = var39.value;
                        float var70 = var68 * var69;

                        float var72 = 2.0F * var60;

                        float var75 = ((var61 - var72) + var52) * var54;
                        float var76 = var70 + var75;

                        float var78 = (-2.0F) * var61;

                        float var80 = 3.0F * var60;
                        float var81 = var78 + var80;
                        float var82 = var43.value;
                        float var83 = var81 * var82;
                        float var84 = var76 + var83;

                        float var86 = (var61 - var60) * var58;
                        float var87 = var84 + var86;
                        float var88 = -15.0F;

                        return clampBody(var87, var88, 40.0F);
                    }
                }
            }
        }
    }

    public static int choiceBody(Object instance, Object id) {
        return Math.round(getBody(instance, id));
    }

    public static boolean enabledBody(Object instance, Object id) {
        float var13 = getBody(instance, id);

        int var15 =
                var13 != 0.5F
                        ? (!Float.isNaN(var13) && !Float.isNaN(0.5F)
                                ? Float.compare(var13, 0.5F)
                                : -1)
                        : 0;
        boolean var16;
        var16 = var15 >= 0;

        return var16;
    }

    public static Object pointsForBody(Object instance, int pointSet) {
        List var14;
        if (pointSet == 1) {
            var14 = ((CustomRotationProfile) instance).sidePoints;
        } else {
            if (pointSet == 2) {
                var14 = ((CustomRotationProfile) instance).backPoints;
            } else {
                var14 = ((CustomRotationProfile) instance).points;
            }
        }

        return var14;
    }

    public static Object effectivePointsBody(Object instance, int pointSet) {
        Object pointsForResult = pointsForBody(instance, pointSet);

        if (((List) pointsForResult).isEmpty()) {
            pointsForResult = ((CustomRotationProfile) instance).points;
        }

        return pointsForResult;
    }

    public static Object sanitizeBody(Object instance) {
        Object var10;
        label92:
        {
            var10 = instance;

            if (((CustomRotationProfile) instance).name != null) {
                if (!((CustomRotationProfile) instance).name.isBlank()) {
                    break label92;
                }
            }

            ((CustomRotationProfile) instance).name = "Пресет";
        }

        if (((CustomRotationProfile) instance).name.length() > 32) {
            String name = ((CustomRotationProfile) instance).name.substring((byte) 0, (byte) 32);
            ((CustomRotationProfile) instance).name = name;
        }

        Object points =
                CustomRotationProfile.AimPoint.sanitizePointsBody(
                        (List) ((CustomRotationProfile) instance).points);
        ((CustomRotationProfile) instance).points = (List<CustomRotationProfile.AimPoint>) points;

        Object sidePoints =
                CustomRotationProfile.AimPoint.sanitizePointsBody(
                        (List) ((CustomRotationProfile) instance).sidePoints);
        ((CustomRotationProfile) instance).sidePoints =
                (List<CustomRotationProfile.AimPoint>) sidePoints;

        Object backPoints =
                CustomRotationProfile.AimPoint.sanitizePointsBody(
                        (List) ((CustomRotationProfile) instance).backPoints);
        ((CustomRotationProfile) instance).backPoints =
                (List<CustomRotationProfile.AimPoint>) backPoints;

        if (((List) ((CustomRotationProfile) instance).points).isEmpty()) {
            List points2 = ((CustomRotationProfile) instance).points;
            ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);

            CustomRotationProfile.AimPoint aimPoint =
                    new CustomRotationProfile.AimPoint(0.0F, 0.6F, 1.0F, 0.05F, true);
            points2.add(aimPoint);
        }

        if (((List) ((CustomRotationProfile) instance).curve) == null) {
            ClassInitialization.ensureInitialized(ArrayList.class);
            ArrayList curve = new ArrayList();
            ((CustomRotationProfile) instance).curve = curve;
        }

        List curve2 = ((CustomRotationProfile) instance).curve;
        Predicate var44 = invalidKeyPredicate();
        curve2.removeIf(var44);

        Iterator var46 = ((List) ((CustomRotationProfile) instance).curve).iterator();

        while (true) {
            if (!var46.hasNext()) {
                List curve3 = ((CustomRotationProfile) instance).curve;

                Comparator var62 = Comparator.comparingDouble(keyTimeFunction());
                curve3.sort(var62);

                while (true) {
                    if (((List) ((CustomRotationProfile) var10).curve).size() <= 16) {
                        label75:
                        {
                            if (!((List) ((CustomRotationProfile) var10).curve).isEmpty()) {
                                Object first =
                                        ((List) ((CustomRotationProfile) var10).curve).getFirst();

                                float t = ((CustomRotationProfile.Key) first).t;

                                int var78 =
                                        t != 0.0F
                                                ? (!Float.isNaN(t) && !Float.isNaN(0.0F)
                                                        ? Float.compare(t, 0.0F)
                                                        : -1)
                                                : 0;
                                if (var78 <= 0) {
                                    break label75;
                                }
                            }

                            List curve4 = ((CustomRotationProfile) var10).curve;
                            ClassInitialization.ensureInitialized(CustomRotationProfile.Key.class);

                            CustomRotationProfile.Key key =
                                    new CustomRotationProfile.Key(0.0F, 40.0F);
                            curve4.addFirst(key);
                        }

                        if (((List) ((CustomRotationProfile) var10).curve).size() < 2) {
                            List curve5 = ((CustomRotationProfile) var10).curve;
                            ClassInitialization.ensureInitialized(CustomRotationProfile.Key.class);

                            CustomRotationProfile.Key key2 =
                                    new CustomRotationProfile.Key(12.0F, 0.0F);
                            curve5.add(key2);
                        }

                        boolean finite = Float.isFinite(((CustomRotationProfile) var10).hitT);
                        float hitT;
                        if (finite) {
                            hitT = clampBody(((CustomRotationProfile) var10).hitT, 0.5F, 12.0F);
                        } else {
                            hitT = 6.0F;
                        }

                        ((CustomRotationProfile) var10).hitT = hitT;
                        ClassInitialization.ensureInitialized(HashMap.class);
                        HashMap settings = new HashMap();

                        if (((Map) ((CustomRotationProfile) var10).settings) != null) {
                            Iterator var102 =
                                    ((Map) ((CustomRotationProfile) var10).settings)
                                            .entrySet()
                                            .iterator();

                            while (true) {
                                if (!var102.hasNext()) {
                                    break;
                                }

                                Object var104 = var102.next();
                                Entry var105 = (Entry) var104;
                                Object key3 = var105.getKey();
                                Def var107;
                                if (key3 == null) {
                                    var107 = null;
                                } else {
                                    Object key4 = var105.getKey();

                                    var107 = CustomRotationSettings.find((String) key4);
                                }

                                if (var107 != null) {
                                    Object var110 = var105.getValue();
                                    if (var110 != null) {
                                        Object var111 = Def.$vm$961b4c4ac490a494(var107);
                                        Object var112 = var105.getValue();

                                        float var114 = (Float) var112;

                                        Float clampResult = Def.clampBody(var107, var114);
                                        settings.put(var111, clampResult);
                                    }
                                }
                            }
                        }

                        ((CustomRotationProfile) var10).settings = settings;
                        return var10;
                    }

                    List curve6 = ((CustomRotationProfile) var10).curve;

                    int var70 = ((List) ((CustomRotationProfile) var10).curve).size() - 2;
                    curve6.remove(var70);
                }
            }

            Object var48 = var46.next();
            CustomRotationProfile.Key var49 = (CustomRotationProfile.Key) var48;

            float t2 = clampBody(var49.t, 0.0F, 12.0F);
            var49.t = t2;
            float var56 = var49.value;
            float var57 = -15.0F;

            float clampResult2 = clampBody(var56, var57, 40.0F);
            var49.value = clampResult2;
        }
    }

    public static void setBody(Object instance, Object id, float var2) {
        Def var15 = CustomRotationSettings.find((String) id);
        if (var15 != null) {
            Map settings = ((CustomRotationProfile) instance).settings;

            Float clampResult = Def.clampBody(var15, var2);
            settings.put(id, clampResult);
        }
    }

    public static float tangentBody(Object curve, int index) {
        int var13 = ((List) curve).size();

        if (var13 < 2) {
            return 0.0F;
        } else if (index == 0) {
            return CustomRotationProfile.Key.$vm$0a60435f2bfcd0f0(curve, (byte) 0);
        } else {
            int var19 = var13 - 1;
            if (index == var19) {
                int var21 = var13 - 2;
                return CustomRotationProfile.Key.$vm$0a60435f2bfcd0f0(curve, var21);
            } else {
                int var24 = index - 1;
                float var25 = CustomRotationProfile.Key.$vm$0a60435f2bfcd0f0(curve, var24);
                float var26 = CustomRotationProfile.Key.$vm$0a60435f2bfcd0f0(curve, index);
                float var27 = var25 * var26;

                int var29 =
                        var27 != 0.0F
                                ? (!Float.isNaN(var27) && !Float.isNaN(0.0F)
                                        ? Float.compare(var27, 0.0F)
                                        : 1)
                                : 0;
                if (var29 <= 0) {
                    return 0.0F;
                } else {
                    float var33 = (var25 + var26) / 2.0F;
                    float var34 = Math.abs(var33);

                    float var36 = Math.abs(var25);
                    float var37 = 3.0F * var36;
                    int var38 =
                            var34 != var37
                                    ? (!Float.isNaN(var34) && !Float.isNaN(var37)
                                            ? Float.compare(var34, var37)
                                            : -1)
                                    : 0;
                    if (var38 > 0) {
                        float var41 = Math.signum(var33) * 3.0F;
                        float var42 = Math.abs(var25);
                        var33 = var41 * var42;
                    }

                    float var43 = Math.abs(var33);

                    float var45 = Math.abs(var26);
                    float var46 = 3.0F * var45;
                    int var47 =
                            var43 != var46
                                    ? (!Float.isNaN(var43) && !Float.isNaN(var46)
                                            ? Float.compare(var43, var46)
                                            : -1)
                                    : 0;
                    if (var47 > 0) {
                        float var50 = Math.signum(var33) * 3.0F;
                        float var51 = Math.abs(var26);
                        var33 = var50 * var51;
                    }

                    return var33;
                }
            }
        }
    }

    public static void addCurveKeysBody(Object profile, Object timeValuePairs) {
        try {
            Object var11 = profile;
            Object var12 = timeValuePairs;
            int var13 = 0;

            while (true) {
                int var15 = var13 + 1;
                int length = Array.getLength(var12);
                if (var15 >= length) {
                    return;
                }

                List curve = ((CustomRotationProfile) var11).curve;
                ClassInitialization.ensureInitialized(CustomRotationProfile.Key.class);
                float var18 = ((float[]) var12)[var13];

                int var20 = var13 + 1;
                float var21 = ((float[]) var12)[var20];
                CustomRotationProfile.Key key = new CustomRotationProfile.Key(var18, var21);
                curve.add(key);
                var13 += 2;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Predicate<CustomRotationProfile.Key> $vm$lambdaFactory$1172() {
        return CustomRotationProfile.RecoveredLambda1172.INSTANCE;
    }

    public static ToDoubleFunction $vm$lambdaFactory$1173() {
        return CustomRotationProfile.RecoveredLambda1173.INSTANCE;
    }

    public static boolean $vm$access$1434(CustomRotationProfile.Key var0) {
        return lambda$sanitize$0(var0);
    }

    public static double $vm$access$1435(CustomRotationProfile.Key var0) {
        return lambda$sanitize$1(var0);
    }

    public static final class AimPoint {
        public float u;
        public float v;
        public float weight;
        public float spread;
        public boolean holdAfterHit;

        public AimPoint(float u, float v, float weight, float spread, boolean holdAfterHit) {
            this.u = u;
            this.v = v;
            this.weight = weight;
            this.spread = spread;
            this.holdAfterHit = holdAfterHit;
        }

        public CustomRotationProfile.AimPoint copy() {
            return (CustomRotationProfile.AimPoint) copyBody(this);
        }

        public static Object copyBody(Object instance) {
            ClassInitialization.ensureInitialized(CustomRotationProfile.AimPoint.class);
            float u = ((CustomRotationProfile.AimPoint) instance).u;
            float v = ((CustomRotationProfile.AimPoint) instance).v;
            float weight = ((CustomRotationProfile.AimPoint) instance).weight;
            float spread = ((CustomRotationProfile.AimPoint) instance).spread;
            boolean holdAfterHit = ((CustomRotationProfile.AimPoint) instance).holdAfterHit;
            return new CustomRotationProfile.AimPoint(u, v, weight, spread, holdAfterHit);
        }

        public static Object sanitizePointsBody(Object points) {
            ClassInitialization.ensureInitialized(ArrayList.class);
            ArrayList var11 = new ArrayList();
            if (points == null) {
                return var11;
            } else {
                Iterator var12 = ((List) points).iterator();

                while (true) {
                    if (!var12.hasNext()) {
                        break;
                    }

                    Object var14 = var12.next();
                    CustomRotationProfile.AimPoint var15 = (CustomRotationProfile.AimPoint) var14;
                    if (var15 != null) {
                        if (Float.isFinite(var15.u)) {
                            if (Float.isFinite(var15.v)) {
                                if (Float.isFinite(var15.weight)) {
                                    if (Float.isFinite(var15.spread)) {
                                        if (var11.size() >= 8) {
                                            break;
                                        }

                                        float u = var15.u;
                                        float var28 = -0.5F;

                                        float u2 = CustomRotationProfile.clampBody(u, var28, 0.5F);
                                        var15.u = u2;

                                        float v =
                                                CustomRotationProfile.clampBody(
                                                        var15.v, 0.0F, 1.0F);
                                        var15.v = v;

                                        float weight =
                                                CustomRotationProfile.clampBody(
                                                        var15.weight, 0.01F, 1.0F);
                                        var15.weight = weight;

                                        float spread =
                                                CustomRotationProfile.clampBody(
                                                        var15.spread, 0.0F, 0.3F);
                                        var15.spread = spread;
                                        var11.add(var15);
                                    }
                                }
                            }
                        }
                    }
                }

                return var11;
            }
        }

        public static float $vm$901e81f126734fa9(Object var0, Object var1) {
            float var13 = 776.0F;

            float var18 = (((CustomRotationProfile.AimPoint) var1).u * 0.6F) * 230.0F;
            return var13 + var18;
        }

        public static float normalizedWeightBody(Object points, Object point) {
            float var13 = 0.0F;
            Iterator var14 = ((List) points).iterator();

            while (true) {
                if (!var14.hasNext()) {
                    int var20 =
                            var13 != 0.0F
                                    ? (!Float.isNaN(var13) && !Float.isNaN(0.0F)
                                            ? Float.compare(var13, 0.0F)
                                            : 1)
                                    : 0;
                    float var21;
                    if (var20 <= 0) {
                        var21 = 0.0F;
                    } else {
                        var21 = ((CustomRotationProfile.AimPoint) point).weight / var13;
                    }

                    return var21;
                }

                Object var16 = var14.next();

                float weight = ((CustomRotationProfile.AimPoint) var16).weight;
                var13 += weight;
            }
        }
    }

    public static final class Key {
        public float t;
        public float value;

        public Key(float time, float value) {
            this.t = time;
            this.value = value;
        }

        public static float $vm$0a60435f2bfcd0f0(Object var0, int var1) {
            Object var13 = ((List) var0).get(var1);
            CustomRotationProfile.Key var14 = (CustomRotationProfile.Key) var13;

            int var16 = var1 + 1;
            Object var17 = ((List) var0).get(var16);
            CustomRotationProfile.Key var18 = (CustomRotationProfile.Key) var17;
            float t = var18.t;
            float t2 = var14.t;
            float var21 = t - t2;

            int var23 =
                    var21 != 1.0E-4F
                            ? (!Float.isNaN(var21) && !Float.isNaN(1.0E-4F)
                                    ? Float.compare(var21, 1.0E-4F)
                                    : 1)
                            : 0;
            float var24;
            if (var23 <= 0) {
                var24 = 0.0F;
            } else {
                float var25 = var18.value;
                float var26 = var14.value;

                var24 = (var25 - var26) / var21;
            }

            return var24;
        }

        public static Object $vm$a0afe8fe58cc995f(
                Object var0, Object var1, float var2, float var3) {
            float var13 = var2;
            float var14 = var3;
            CustomRotationProfile.Key var16 = null;
            float var17 = 100.0F;

            Iterator var19 = ((List) ((CustomRotationProfile) var1).curve).iterator();

            while (true) {
                if (!var19.hasNext()) {
                    return var16;
                }

                Object var21 = var19.next();
                CustomRotationProfile.Key var22 = (CustomRotationProfile.Key) var21;

                float var25 = (474.0F + (var22.t / 12.0F) * 630.0F) - var13;

                float var28 = (824.0F + ((40.0F - var22.value) / 50.0F) * 112.0F) - var14;
                float var30 = var25 * var25;
                float var32 = var28 * var28;
                float var33 = var30 + var32;
                int var34 =
                        var33 != var17
                                ? (!Float.isNaN(var33) && !Float.isNaN(var17)
                                        ? Float.compare(var33, var17)
                                        : 1)
                                : 0;
                if (var34 <= 0) {
                    var16 = var22;
                    var17 = var33;
                }
            }
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1172 implements Predicate {
        public static final CustomRotationProfile.RecoveredLambda1172 INSTANCE =
                new CustomRotationProfile.RecoveredLambda1172();

        @Override
        public boolean test(Object var1) {
            return CustomRotationProfile.$vm$access$1434((CustomRotationProfile.Key) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1173 implements ToDoubleFunction {
        public static final CustomRotationProfile.RecoveredLambda1173 INSTANCE =
                new CustomRotationProfile.RecoveredLambda1173();

        @Override
        public double applyAsDouble(Object var1) {
            return CustomRotationProfile.$vm$access$1435((CustomRotationProfile.Key) var1);
        }
    }
}
