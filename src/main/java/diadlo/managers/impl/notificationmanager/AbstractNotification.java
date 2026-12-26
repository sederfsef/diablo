package diadlo.managers.impl.notificationmanager;

import diadlo.utils.animation.AnimationUtil;

public abstract class AbstractNotification {
    protected final String message;
    protected final long duration = 2000L;
    protected final long startTime;
    protected final AnimationUtil yAnimation = new AnimationUtil(0.0F, 20.0F);
    protected final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 10.0F);
    protected boolean forceExpire = false;
    protected boolean initializedY = false;

    public AbstractNotification(String message) {
        this.message = message;
        this.startTime = System.currentTimeMillis();
    }

    public abstract void render(float var1, float var2, Object var3);

    public boolean isExpired() {
        return this.forceExpire || System.currentTimeMillis() - this.startTime >= 2000L;
    }

    public float getProgress() {
        if (this.forceExpire) {
            return 0.0F;
        } else {
            long elapsed = System.currentTimeMillis() - this.startTime;
            return Math.max(0.0F, Math.min(1.0F, 1.0F - (float) elapsed / 2000.0F));
        }
    }

    public void expireNow() {
        this.forceExpire = true;
    }

    public AnimationUtil getYAnimation() {
        return this.yAnimation;
    }

    public AnimationUtil getAlphaAnimation() {
        return this.alphaAnimation;
    }

    public String getMessage() {
        return this.message;
    }

    protected void initYIfNeeded(float y) {
        if (!this.initializedY) {
            this.yAnimation.setValue(y);
            this.initializedY = true;
        }
    }
}
