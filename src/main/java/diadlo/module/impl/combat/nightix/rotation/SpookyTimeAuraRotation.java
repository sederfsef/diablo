package diadlo.module.impl.combat.nightix.rotation;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** SpookyTime rotation adapted from the user-provided rotation.java. */
public final class SpookyTimeAuraRotation {
    private float yawSpeed, pitchSpeed, maxSpeed, easingRange, acceleration, coupling, deadZone;
    private float aimHeight, aimX, aimZ, heldYaw, heldPitch, missFactor;
    private long refreshedAt, refreshDelay, startedAt, attackAt, holdTime, hitSince;
    private boolean captureAfterAttack;

    private static float random(float min, float max) {
        return min + ThreadLocalRandom.current().nextFloat() * (max - min);
    }

    public void reset() {
        yawSpeed = pitchSpeed = maxSpeed = easingRange = acceleration = coupling = deadZone = 0;
        aimHeight = aimX = aimZ = heldYaw = heldPitch = missFactor = 0;
        refreshedAt = refreshDelay = startedAt = attackAt = holdTime = hitSince = 0;
        captureAfterAttack = false;
    }

    public void onAttack() {
        captureAfterAttack = true;
        attackAt = System.currentTimeMillis();
        holdTime = (long) random(180, 240);
        aimHeight = random(.54F, .72F);
        aimX = random(-.12F, .12F);
        aimZ = random(-.12F, .12F);
    }

    public void apply(AuraRotationController controller, ClientPlayerEntity player, Box box, double attackRange) {
        long now = System.currentTimeMillis();
        boolean mace = player.getMainHandStack().isOf(Items.MACE) && !player.isOnGround();
        boolean lowMace = mace && box.minY >= player.getY() - .3;
        if (startedAt == 0) startedAt = now;
        if (aimHeight == 0) aimHeight = random(.34F, .65F);
        if (now - refreshedAt > refreshDelay) {
            refreshedAt = now;
            refreshDelay = (long) random(25, 50);
            maxSpeed = random(142, 200);
            easingRange = random(34, 54);
            acceleration = random(7, 14);
            coupling = random(.04F, .12F) * (ThreadLocalRandom.current().nextBoolean() ? 1 : -1);
            deadZone = random(.4F, .9F);
        }
        double height = mace ? (lowMace ? .25 : .9) : aimHeight;
        Vec3d eye = player.getEyePos();
        Vec3d point = new Vec3d((box.minX + box.maxX) * .5 + (mace ? 0 : aimX),
                box.minY + MathHelper.clamp((box.maxY - box.minY) * height, .1, Math.max(.1, box.maxY - box.minY - .1)),
                (box.minZ + box.maxZ) * .5 + (mace ? 0 : aimZ));
        Vec3d delta = point.subtract(eye);
        float targetYaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
        float targetPitch = MathHelper.clamp((float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalLength())), -90, 90);
        if (captureAfterAttack) {
            heldYaw = targetYaw;
            heldPitch = targetPitch;
            captureAfterAttack = false;
        } else if (now - attackAt < holdTime) {
            targetYaw = heldYaw;
            targetPitch = heldPitch;
        }
        float yaw = controller.yaw(), pitch = controller.pitch();
        boolean lookingAtBox = box.contains(eye) || box.raycast(eye, eye.add(Vec3d.fromPolar(pitch, yaw).multiply(attackRange + 1))).isPresent();
        if (lookingAtBox) {
            if (hitSince == 0) hitSince = now;
        } else hitSince = 0;
        float factor = MathHelper.clamp(((hitSince == 0 ? 0 : now - hitSince) - 250F) / 300F, 0, 1);
        missFactor = Math.min(factor, .75F);
        float dy = MathHelper.wrapDegrees(targetYaw - yaw), dp = targetPitch - pitch;
        float distance = (float) Math.hypot(dy, dp);
        float easing = MathHelper.clamp(distance / easingRange, 0, 1);
        float speed = maxSpeed * easing * MathHelper.lerp(MathHelper.clamp((now - startedAt) / 220F, 0, 1), .78F, 1F)
                * (1 - missFactor * (mace ? .35F : 1F)) * (lowMace ? 2.2F : mace ? 1.8F : 1F);
        float accel = acceleration * (lowMace ? 2F : mace ? 1.5F : 1F);
        float overlap = player.getBoundingBox().intersects(box) ? 2F : 1F;
        float yDirection = distance < .001F ? 0 : dy / distance;
        float pDirection = distance < .001F ? 0 : dp / distance;
        yawSpeed += MathHelper.clamp(speed * yDirection * 1.25F / overlap - yawSpeed, -accel * (mace ? .6F : 1.2F), accel * (mace ? .6F : 1.2F));
        pitchSpeed += MathHelper.clamp(speed * pDirection + yawSpeed * coupling - pitchSpeed, -accel * .68F, accel * .68F);
        yawSpeed = MathHelper.clamp(yawSpeed, -Math.abs(dy), Math.abs(dy));
        pitchSpeed = MathHelper.clamp(pitchSpeed, -Math.abs(dp) - Math.abs(yawSpeed * coupling), Math.abs(dp) + Math.abs(yawSpeed * coupling));
        if (distance < deadZone) yawSpeed = pitchSpeed = 0;
        float yawLimit = Math.min(Math.abs(yawSpeed), Math.abs(dy) / Math.max(1F, random(mace ? .8F : 1F, mace ? 1.2F : 1.5F))) * (lowMace ? 2.2F : mace ? 1.9F : 1F);
        float pitchLimit = Math.min(Math.abs(pitchSpeed), Math.abs(dp) / Math.max(1F, random(lowMace ? 1F : mace ? 1.5F : 2.5F, lowMace ? 1.8F : mace ? 2.5F : 4F))) * (lowMace ? 2.4F : mace ? 1.9F : 1F);
        if (mace && !lowMace) { yawLimit *= 2; pitchLimit *= 2; }
        yawLimit = Math.min(yawLimit, 35F);
        pitchLimit = Math.min(pitchLimit, 20F);
        AuraRotationController.setRotationAnglesBody(controller, yaw + MathHelper.clamp(dy, -yawLimit, yawLimit), pitch + MathHelper.clamp(dp, -pitchLimit, pitchLimit));
    }
}
