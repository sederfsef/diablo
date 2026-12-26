package diadlo.cosmetic.animation;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class ModelAnimation {
    public static final int LOOP = 0;
    public static final int ONCE = 1;
    public static final int HOLD = 2;
    private final String name;
    private final float length;
    private final int loopMode;
    private final Map<String, BoneAnimator> animatorsByUuid = new HashMap<>();
    private final Map<String, BoneAnimator> animatorsByName = new HashMap<>();

    public ModelAnimation(String name, float length, boolean loop) {
        this(name, length, loop ? 0 : 1);
    }

    public ModelAnimation(String name, float length, int loopMode) {
        this.name = name;
        this.length = length;
        this.loopMode = loopMode;
    }

    public void addAnimator(BoneAnimator animator) {
        if (animator.getBoneUuid() != null) {
            this.animatorsByUuid.put(animator.getBoneUuid(), animator);
        }

        if (animator.getBoneName() != null) {
            this.animatorsByName.put(animator.getBoneName(), animator);
        }
    }

    public String getName() {
        return this.name;
    }

    public float getLength() {
        return this.length;
    }

    public boolean isLoop() {
        return this.loopMode == 0;
    }

    public int getLoopMode() {
        return this.loopMode;
    }

    public float sampleTime(float time) {
        if (this.loopMode == 0 && this.length > 1.0E-4F) {
            float t = time % this.length;
            return t < 0.0F ? t + this.length : t;
        } else {
            return this.length > 1.0E-4F ? Math.min(Math.max(time, 0.0F), this.length) : 0.0F;
        }
    }

    public BoneAnimator getAnimator(String key) {
        if (key == null) {
            return null;
        } else {
            BoneAnimator a = this.animatorsByUuid.get(key);
            if (a != null) {
                return a;
            } else {
                a = this.animatorsByName.get(key);
                if (a != null) {
                    return a;
                } else {
                    for (Entry<String, BoneAnimator> entry : this.animatorsByName.entrySet()) {
                        if (entry.getKey().equalsIgnoreCase(key)) {
                            return entry.getValue();
                        }
                    }

                    return null;
                }
            }
        }
    }

    public BoneAnimator getAnimatorFor(ModelBone bone) {
        if (bone == null) {
            return null;
        } else {
            BoneAnimator a = this.getAnimator(bone.uuid);
            return a != null ? a : this.getAnimator(bone.name);
        }
    }

    public Map<String, BoneAnimator> getAnimatorsByName() {
        return this.animatorsByName;
    }
}
