package diadlo.module.impl.misc.autowarden;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
record InteractionRay(Vec3d origin, Vec3d target, Box bounds, int priority) {
    LookRotation rotation() { return LookRotation.between(origin, target); }
    Vec3d endpoint(double distance) { return origin.add(rotation().direction(0).multiply(distance)); }
    static Object boundsBody(Object value) { return ((InteractionRay) value).bounds(); }
    static Object endpointBody(Object value, double distance) { return ((InteractionRay) value).endpoint(distance); }
    static Object originBody(Object value) { return ((InteractionRay) value).origin(); }
    static Object targetBody(Object value) { return ((InteractionRay) value).target(); }
    static Object rotationBody(Object value) { return ((InteractionRay) value).rotation(); }
    static int priorityBody(Object value) { return ((InteractionRay) value).priority(); }
}
