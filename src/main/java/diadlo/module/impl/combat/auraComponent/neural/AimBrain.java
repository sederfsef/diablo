package diadlo.module.impl.combat.auraComponent.neural;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.io.File;

@Environment(EnvType.CLIENT)
public final class AimBrain {
    public static final int INPUT_SIZE = 43;
    private final float[] lastInputs = new float[43];
    private final float[] prevState = new float[43];
    private int prevAction = 12;
    private float prevDistToTarget = 0.0F;
    private float prevTargetHealth = 1.0F;
    private boolean hasPrev = false;
    private final float[][] contextBuffer = new float[10][2];
    private int contextIndex = 0;
    private float currentOffsetH = 0.0F;
    private float currentOffsetV = 0.0F;
    private float targetOffsetH = 0.0F;
    private float targetOffsetV = 0.0F;
    private File brainFile;
    private final HistoryManager history = new HistoryManager();
    private RLAgent agent;
    private boolean initLogSent = false;
    private final SmoothingFilter velocityHFilter = new SmoothingFilter(0.3F);
    private final SmoothingFilter velocityVFilter = new SmoothingFilter(0.3F);
    private final SmoothingFilter speedFilter = new SmoothingFilter(0.25F);
    private final SmoothingFilter aggressionFilter = new SmoothingFilter(0.4F);
    private final SmoothingFilter jitterFilter = new SmoothingFilter(0.3F);
    private float cachedDistance = 0.0F;
    private float cachedTargetVelocity = 0.0F;
    private int ticksAiming = 0;

    public void loadAfterInit() {
        this.history.load();
        if (this.brainFile != null && this.agent == null) {
            this.agent = RLAgent.load(this.brainFile);
            if (this.agent == null) {
                this.agent = new RLAgent(ExpertCapture.getActiveServerId());
            }
        }

        boolean hasData = this.history.size() > 0 || this.agent != null;
        this.logInit(hasData);
    }

    private void logInit(boolean loaded) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            this.initLogSent = true;
            if (loaded) {
                mc.player.sendMessage(
                        Text.of(
                                "§7[§bAI§7] §fЗагружено: §a"
                                        + this.history.getTotalBattles()
                                        + " боёв§f, §a"
                                        + this.history.getTotalHits()
                                        + " попаданий§f"
                                        + (this.agent != null
                                                ? " | RL: §aобучен (ε="
                                                        + String.format(
                                                                "%.3f", this.agent.getEpsilon())
                                                        + ")"
                                                : " | RL: §eне обучен")),
                        false);
            } else {
                mc.player.sendMessage(
                        Text.of(
                                "§7[§bAI§7] §fИнициализация с нуля. Набери историю и сделай .ac"
                                    + " train"),
                        false);
            }
        }
    }

    public void setSaveFile(File file) {
        this.brainFile = file;
        String name = file.getName();
        int dot = name.lastIndexOf(46);
        if (dot > 0) {
            name = name.substring(0, dot);
        }

        this.history.setFile(new File(file.getParent(), name + "_history.bin"));
    }

    public void freezeRL() {}

    public boolean isBCMode() {
        return this.agent != null;
    }

    public boolean isRLFrozen() {
        return false;
    }

    public void warmupFromHistory(HistoryManager hist) {
        if (this.agent == null) {
            this.agent = new RLAgent(ExpertCapture.getActiveServerId());
        }

        this.agent.warmupFromHistory(hist);
    }

    public void trainStep() {
        if (this.agent != null) {
            this.agent.trainStep();
        }
    }

    public void trainMany(int epochs) {
        if (this.agent != null) {
            for (int i = 0; i < epochs; i++) {
                this.agent.trainStep();
            }
        }
    }

    public float[] extractFeatures(
            LivingEntity target,
            boolean isAttack,
            float distToTarget,
            float aimProgress,
            float aimVelocity,
            int ticksAiming,
            float deltaYawNorm,
            float deltaPitchNorm,
            float myHealth,
            float myArmor,
            float targetHealth,
            float targetArmor,
            float targetVelX,
            float targetVelZ) {
        this.cachedDistance = distToTarget;
        this.cachedTargetVelocity =
                (float) Math.sqrt(targetVelX * targetVelX + targetVelZ * targetVelZ);
        this.lastInputs[0] = clamp01(distToTarget / 6.0F);
        this.lastInputs[1] = clamp01(aimProgress);
        this.lastInputs[2] = isAttack ? 1.0F : 0.0F;
        this.lastInputs[3] = clamp01(aimVelocity / 30.0F);
        this.lastInputs[4] = clamp01(Math.min(ticksAiming / 200.0F, 1.0F));
        this.lastInputs[5] = clamp01(Math.abs(deltaYawNorm) / 180.0F);
        this.lastInputs[6] = clamp01(Math.abs(deltaPitchNorm) / 90.0F);
        this.lastInputs[7] = clamp01((targetVelX + 1.0F) * 0.5F);
        this.lastInputs[8] = clamp01((targetVelZ + 1.0F) * 0.5F);

        for (int i = 0; i < 10; i++) {
            int idx = (this.contextIndex - 1 - i + 20) % 10;
            this.lastInputs[9 + i] = (this.contextBuffer[idx][0] + 1.0F) * 0.5F;
        }

        this.lastInputs[19] = clamp01(myHealth);
        this.lastInputs[20] = clamp01(myArmor);
        this.lastInputs[21] = clamp01(targetHealth);
        this.lastInputs[22] = clamp01(targetArmor / 20.0F);

        for (int i = 23; i < 33; i++) {
            this.lastInputs[i] = 0.5F;
        }

        float[] rawWindow = ExpertCapture.getWindowContext();

        for (int i = 0; i < 5; i++) {
            this.lastInputs[33 + i] = clamp01((rawWindow[i] + 2.0F) / 4.0F);
            this.lastInputs[38 + i] = clamp01((rawWindow[5 + i] + 2.0F) / 4.0F);
        }

        return (float[]) this.lastInputs.clone();
    }

    public int selectAction(float[] state) {
        return this.agent == null ? 12 : this.agent.selectAction(state);
    }

    public int selectGreedy(float[] state) {
        return this.agent == null ? 12 : this.agent.selectGreedy(state);
    }

    public void observe(float[] state, int action, float reward, float[] nextState, boolean done) {
        if (this.agent == null) {
            this.agent = new RLAgent(ExpertCapture.getActiveServerId());
        }

        this.agent.observe(state, action, reward, nextState, done);
    }

    public void storeTransition(
            float[] state, int action, float reward, boolean hit, boolean isAttack) {
        this.history.addTransition(state, action, reward, hit, isAttack);
    }

    public float computeReward(
            boolean isAttack,
            float distToTarget,
            float boxW,
            float boxH,
            float myHealth,
            float targetHealth,
            float aimVelocity,
            float targetVelocity,
            boolean hit) {
        float r = -0.01F;
        if (this.hasPrev) {
            float distDelta = this.prevDistToTarget - distToTarget;
            r += Math.max(-0.5F, Math.min(0.5F, distDelta * 0.1F));
            float healthDelta = this.prevTargetHealth - targetHealth;
            r += Math.max(0.0F, healthDelta) * 5.0F;
            r -= 0.005F;
        }

        if (distToTarget < 3.0F) {
            r += 0.05F;
        }

        if (myHealth < 0.2F) {
            r -= 0.05F;
        }

        if (aimVelocity > 0.0F && aimVelocity < 1.0F) {
            r += 0.02F;
        }

        if (hit) {
            r++;
        }

        return r - Math.min(targetVelocity * 0.02F, 0.05F);
    }

    public void finishStep(boolean isAttack, float distToTarget, float targetHealth) {
        this.prevDistToTarget = distToTarget;
        this.prevTargetHealth = targetHealth;
        this.hasPrev = true;
    }

    public float getVelocityH() {
        return this.velocityHFilter.filter(this.currentOffsetH);
    }

    public float getVelocityV() {
        return this.velocityVFilter.filter(this.currentOffsetV);
    }

    public float getSpeedMultiplier() {
        return this.speedFilter.filter(1.0F);
    }

    public float getAggression() {
        return this.aggressionFilter.filter(0.5F);
    }

    public float getJitterToggle() {
        return this.jitterFilter.filter(0.2F);
    }

    public float getSpeed() {
        return 45.0F;
    }

    public float getJitterMult() {
        return 0.0F;
    }

    public float getOvershootTendency() {
        return 0.0F;
    }

    public float getOuTheta() {
        return 0.85F;
    }

    public float getOuSigma() {
        return 0.3F;
    }

    public float getPerlinFreq() {
        return 0.25F;
    }

    public void accumulate(float boxW, float boxH) {
        float maxH = boxW * 0.4F;
        float maxV = boxH * 0.35F;
        this.targetOffsetH *= 0.998F;
        this.targetOffsetV *= 0.998F;
        this.targetOffsetH = MathHelper.clamp(this.targetOffsetH, -maxH, maxH);
        this.targetOffsetV = MathHelper.clamp(this.targetOffsetV, -maxV, maxV);
        this.currentOffsetH =
                this.currentOffsetH + (this.targetOffsetH - this.currentOffsetH) * 0.1F;
        this.currentOffsetV =
                this.currentOffsetV + (this.targetOffsetV - this.currentOffsetV) * 0.1F;
    }

    public float getCurrentOffsetH() {
        return this.currentOffsetH;
    }

    public float getCurrentOffsetV() {
        return this.currentOffsetV;
    }

    public float[] getLastInputs() {
        return this.lastInputs;
    }

    public void updateContext() {
        this.contextBuffer[this.contextIndex][0] = this.currentOffsetH;
        this.contextBuffer[this.contextIndex][1] = this.currentOffsetV;
        this.contextIndex = (this.contextIndex + 1) % 10;
    }

    public void setTicksAiming(int t) {
        this.ticksAiming = t;
    }

    public int getTicksAiming() {
        return this.ticksAiming;
    }

    public boolean shouldLearn() {
        return false;
    }

    public void learn() {}

    private void syncTargetNetwork() {}

    public void tickEpsilon() {}

    public void incrementBattles() {
        this.history.incrementBattles();
    }

    public void incrementBattleStart() {
        this.history.incrementBattleNow();
    }

    public void checkLogs() {
        if (this.history.shouldLog()) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null) {
                mc.player.sendMessage(Text.of(this.history.getLogMessage()), false);
            }
        }
    }

    public void resetTarget() {
        this.currentOffsetH = 0.0F;
        this.currentOffsetV = 0.0F;
        this.targetOffsetH = 0.0F;
        this.targetOffsetV = 0.0F;
        this.contextIndex = 0;
        this.ticksAiming = 0;
        this.hasPrev = false;
        this.velocityHFilter.reset();
        this.velocityVFilter.reset();
        this.speedFilter.reset();
        this.aggressionFilter.reset(0.5F);
        this.jitterFilter.reset();

        for (int i = 0; i < 10; i++) {
            this.contextBuffer[i][0] = 0.0F;
            this.contextBuffer[i][1] = 0.0F;
        }
    }

    public void resetAll() {
        this.resetTarget();
    }

    public void saveToFile() {
        this.history.save();
        if (this.brainFile != null && this.agent != null) {
            this.agent.save(this.brainFile);
        }
    }

    public void loadFromFile() {
        if (this.brainFile != null && this.brainFile.exists()) {
            this.agent = RLAgent.load(this.brainFile);
            if (this.agent == null) {
                this.agent = new RLAgent(ExpertCapture.getActiveServerId());
            }
        }
    }

    public RLAgent getAgent() {
        return this.agent;
    }

    public void setAgent(RLAgent a) {
        this.agent = a;
    }

    public HistoryManager getHistory() {
        return this.history;
    }

    public float getCachedDistance() {
        return this.cachedDistance;
    }

    public float getCachedTargetVelocity() {
        return this.cachedTargetVelocity;
    }

    public int getContextIndex() {
        return this.contextIndex;
    }

    public float[][] getContextBuffer() {
        return this.contextBuffer;
    }

    private static float clamp01(float v) {
        return v < 0.0F ? 0.0F : Math.min(v, 1.0F);
    }
}
