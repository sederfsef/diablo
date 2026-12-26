package diadlo.engine.util;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.RotationAxis;

import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

import platform.inject.invokers.GameRendererInvoker;

import diadlo.engine.core.Interface;

public class ProjectUtil implements Interface {

    private ProjectUtil() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }

    public static Vector2f a(double x, double y, double z) {
        Quaternionf yawQuat =
                RotationAxis.POSITIVE_Y.rotationDegrees(
                        -aM_.getEntityRenderDispatcher().camera.getYaw());
        Quaternionf pitchQuat =
                RotationAxis.POSITIVE_X.rotationDegrees(
                        aM_.getEntityRenderDispatcher().camera.getPitch());
        Quaternionf cameraRotation = yawQuat.mul(pitchQuat, new Quaternionf());
        Quaternionf cameraRotation2 = cameraRotation.conjugate(new Quaternionf());
        Vector3f result3f =
                new Vector3f(
                        (float) (aM_.getEntityRenderDispatcher().camera.getCameraPos().x - x),
                        (float) (aM_.getEntityRenderDispatcher().camera.getCameraPos().y - y),
                        (float) (aM_.getEntityRenderDispatcher().camera.getCameraPos().z - z));
        result3f.rotate(cameraRotation2);
        return a(
                result3f,
                ((GameRendererInvoker) aM_.gameRenderer)
                        .invokeGetFov(
                                aM_.getEntityRenderDispatcher().camera,
                                aM_.getRenderTickCounter().getTickProgress(false),
                                true));
    }

    private static Vector2f a(Vector3f result3f, double fov) {
        float realAspect =
                aM_.getWindow().getFramebufferWidth() / aM_.getWindow().getFramebufferHeight();
        double scaleFactorY =
                aM_.getWindow().getScaledHeight()
                        / 2.0F
                        / (result3f.z * Math.tan(Math.toRadians(fov / 2.0)));
        double scaleFactorX = scaleFactorY * realAspect / realAspect;
        return result3f.z < 0.0F
                ? new Vector2f(
                        (float)
                                (-result3f.x() * scaleFactorX
                                        + aM_.getWindow().getScaledWidth() / 2.0F),
                        (float)
                                (aM_.getWindow().getScaledHeight() / 2.0F
                                        - result3f.y() * scaleFactorY))
                : new Vector2f(Float.MAX_VALUE, Float.MAX_VALUE);
    }

    public static float[] a(Box box) {
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;

        for (int corner = 0; corner < 8; corner++) {
            double x = (corner & 1) == 0 ? box.minX : box.maxX;
            double y = (corner & 2) == 0 ? box.minY : box.maxY;
            double z = (corner & 4) == 0 ? box.minZ : box.maxZ;
            Vector2f screen = a(x, y, z);
            if (screen.x() != Float.MAX_VALUE) {
                minX = Math.min(minX, screen.x());
                minY = Math.min(minY, screen.y());
                maxX = Math.max(maxX, screen.x());
                maxY = Math.max(maxY, screen.y());
            }
        }

        return !(maxX <= minX) && !(maxY <= minY) ? new float[] {minX, minY, maxX, maxY} : null;
    }

    public static boolean a(Vector2f screen) {
        return screen.x() != Float.MAX_VALUE
                && screen.y() != Float.MAX_VALUE
                && screen.x() >= 0.0F
                && screen.y() >= 0.0F
                && screen.x() <= aM_.getWindow().getScaledWidth()
                && screen.y() <= aM_.getWindow().getScaledHeight();
    }
}
