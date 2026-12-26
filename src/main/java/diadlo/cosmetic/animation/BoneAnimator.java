package diadlo.cosmetic.animation;

import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BoneAnimator {
    private final String boneName;
    private final String boneUuid;
    private final List<Keyframe> rotationKeyframes = new ArrayList<>();
    private final List<Keyframe> positionKeyframes = new ArrayList<>();
    private final List<Keyframe> scaleKeyframes = new ArrayList<>();

    public BoneAnimator(String boneName, String boneUuid) {
        this.boneName = boneName;
        this.boneUuid = boneUuid;
    }

    public void addRotationKeyframe(Keyframe kf) {
        this.rotationKeyframes.add(kf);
        this.rotationKeyframes.sort(Comparator.comparingDouble(k -> k.time));
    }

    public void addPositionKeyframe(Keyframe kf) {
        this.positionKeyframes.add(kf);
        this.positionKeyframes.sort(Comparator.comparingDouble(k -> k.time));
    }

    public void addScaleKeyframe(Keyframe kf) {
        this.scaleKeyframes.add(kf);
        this.scaleKeyframes.sort(Comparator.comparingDouble(k -> k.time));
    }

    public String getBoneName() {
        return this.boneName;
    }

    public String getBoneUuid() {
        return this.boneUuid;
    }

    public boolean hasRotation() {
        return !this.rotationKeyframes.isEmpty();
    }

    public boolean hasPosition() {
        return !this.positionKeyframes.isEmpty();
    }

    public boolean hasScale() {
        return !this.scaleKeyframes.isEmpty();
    }

    public Vector3f evaluateRotation(float localTime) {
        return this.rotationKeyframes.isEmpty()
                ? null
                : interpolate(this.rotationKeyframes, localTime);
    }

    public Vector3f evaluatePosition(float localTime) {
        return this.positionKeyframes.isEmpty()
                ? null
                : interpolate(this.positionKeyframes, localTime);
    }

    public Vector3f evaluateScale(float localTime) {
        return this.scaleKeyframes.isEmpty() ? null : interpolate(this.scaleKeyframes, localTime);
    }

    private static Vector3f interpolate(List<Keyframe> kfs, float time) {
        Keyframe first = kfs.get(0);
        Keyframe last = kfs.get(kfs.size() - 1);
        if (kfs.size() != 1 && !(time <= first.time)) {
            if (time >= last.time) {
                return new Vector3f(last.x, last.y, last.z);
            } else {
                for (int i = 0; i < kfs.size() - 1; i++) {
                    Keyframe k0 = kfs.get(i);
                    Keyframe k1 = kfs.get(i + 1);
                    if (time >= k0.time && time <= k1.time) {
                        float duration = k1.time - k0.time;
                        float alpha = duration > 1.0E-4F ? (time - k0.time) / duration : 0.0F;
                        if ("step".equalsIgnoreCase(k0.interpolation)) {
                            alpha = 0.0F;
                        }

                        return new Vector3f(
                                k0.x + (k1.x - k0.x) * alpha,
                                k0.y + (k1.y - k0.y) * alpha,
                                k0.z + (k1.z - k0.z) * alpha);
                    }
                }

                return new Vector3f(first.x, first.y, first.z);
            }
        } else {
            return new Vector3f(first.x, first.y, first.z);
        }
    }
}
