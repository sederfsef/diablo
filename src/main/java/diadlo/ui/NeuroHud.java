package diadlo.ui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

import diadlo.Diadlo;
import diadlo.engine.neuro.NeuroRecorder;
import diadlo.engine.neuro.NeuroTrainer;
import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.render.EventScreen;
import diadlo.module.impl.combat.AttackAura;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.other.IMinecraft;
import diadlo.utils.render.BorderRadius;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;

import java.util.Locale;

@Environment(EnvType.CLIENT)
public final class NeuroHud implements IMinecraft {
    private static final NeuroHud INSTANCE = new NeuroHud();
    private static boolean registered = false;
    private float animProgress = 0.0F;
    private long lastFrameTime = 0L;
    private long lastActiveTime = 0L;
    private String lastStatusText = "";
    private int lastSampleCount = 0;

    private NeuroHud() {}

    public static void ensureRegistered() {
        if (!registered) {
            try {
                EventManager.register(INSTANCE);
                registered = true;
            } catch (Exception var1) {
            }
        }
    }

    @EventInit
    public void onRender(EventScreen event) {
        if (event != null && event.renderer() != null) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.player != null) {
                AttackAura aura =
                        Diadlo.get != null && Diadlo.get.manager != null
                                ? Diadlo.get.manager.get(AttackAura.class)
                                : null;
                if (aura != null && aura.showNeuroHud.get()) {
                    boolean isRec = NeuroRecorder.isRecording();
                    boolean isTrain = NeuroTrainer.isTraining();
                    long now = System.currentTimeMillis();
                    if (isRec) {
                        this.lastActiveTime = now;
                        this.lastSampleCount = NeuroRecorder.getSampleCount();
                        this.lastStatusText = "REC";
                    } else if (isTrain) {
                        this.lastActiveTime = now;
                        this.lastStatusText = "TRAIN";
                    }

                    boolean showRecent =
                            now - this.lastActiveTime < 3000L && this.lastSampleCount > 0;
                    boolean shouldShow = isRec || isTrain || showRecent;
                    long curTime = System.nanoTime();
                    float deltaSec =
                            this.lastFrameTime == 0L
                                    ? 0.016F
                                    : (float) (curTime - this.lastFrameTime) / 1.0E9F;
                    this.lastFrameTime = curTime;
                    deltaSec = Math.max(0.001F, Math.min(deltaSec, 0.1F));
                    float targetAnim = shouldShow ? 1.0F : 0.0F;
                    this.animProgress =
                            this.animProgress
                                    + (targetAnim - this.animProgress)
                                            * Math.min(deltaSec * 12.0F, 1.0F);
                    if (!(this.animProgress < 0.005F)) {
                        Renderer2D r = event.renderer();
                        float screenW = event.viewportWidth();
                        FontObject font =
                                FontRegistry.DELTA_SF_MEDIUM != null
                                        ? FontRegistry.DELTA_SF_MEDIUM
                                        : FontRegistry.SF_MEDIUM;
                        float alpha = this.animProgress;
                        float badgeH = 22.0F;
                        float startY = -30.0F;
                        float targetY = 12.0F;
                        float curY = startY + (targetY - startY) * this.animProgress;
                        String dotText = "● ";
                        String titleText;
                        String sampleText;
                        String extraText;
                        int dotColor;
                        int outlineColor;
                        if (isRec) {
                            float pulse = (float) (0.55 + 0.45 * Math.sin(now / 160.0));
                            dotColor = ColorUtil.applyOpacity(-52429, pulse * alpha);
                            outlineColor = ColorUtil.applyOpacity(-48060, 0.65F * alpha);
                            titleText = "REC";
                            int count = NeuroRecorder.getSampleCount();
                            sampleText = "Семплы: " + String.format(Locale.US, "%,d", count);
                            String recName = NeuroRecorder.getCurrentRecordName();
                            extraText = recName.isEmpty() ? "" : recName;
                        } else if (isTrain) {
                            float pulse = (float) (0.55 + 0.45 * Math.sin(now / 160.0));
                            dotColor = ColorUtil.applyOpacity(-13382401, pulse * alpha);
                            outlineColor = ColorUtil.applyOpacity(-13382401, 0.65F * alpha);
                            titleText = "ОБУЧЕНИЕ";
                            int ep = NeuroTrainer.getCurrentEpoch();
                            int total = NeuroTrainer.getTotalEpochs();
                            float prog = NeuroTrainer.getProgress();
                            sampleText =
                                    "Эпоха "
                                            + ep
                                            + "/"
                                            + total
                                            + " ("
                                            + (int) (prog * 100.0F)
                                            + "%)";
                            extraText =
                                    String.format(
                                            Locale.US, "Loss: %.4f", NeuroTrainer.getCurrentLoss());
                        } else {
                            dotColor = ColorUtil.applyOpacity(-11141291, 0.85F * alpha);
                            outlineColor = ColorUtil.applyOpacity(-11141291, 0.5F * alpha);
                            titleText = "СОХРАНЕНО";
                            sampleText =
                                    "Семплов: "
                                            + String.format(Locale.US, "%,d", this.lastSampleCount);
                            extraText = "Готово";
                        }

                        float dotW = r.measureText(font, dotText, 11.0F).width;
                        float titleW = r.measureText(font, titleText, 11.5F).width;
                        float sepW = r.measureText(font, " | ", 11.0F).width;
                        float sampleW = r.measureText(font, sampleText, 11.5F).width;
                        float extraW =
                                extraText.isEmpty()
                                        ? 0.0F
                                        : sepW + r.measureText(font, extraText, 11.0F).width;
                        float padX = 12.0F;
                        float badgeW = padX * 2.0F + dotW + titleW + sepW + sampleW + extraW;
                        float badgeX = (screenW - badgeW) / 2.0F;
                        int bgColor = ColorUtil.applyOpacity(-15264235, 0.9F * alpha);
                        r.drawSquircle(
                                badgeX,
                                curY,
                                badgeW,
                                badgeH,
                                0.0F,
                                BorderRadius.all(5.5F),
                                bgColor);
                        r.drawOutlineRectangle(
                                badgeX, curY, badgeW, badgeH, 5.5F, 0.7F, outlineColor);
                        if (isTrain) {
                            float prog = Math.max(0.0F, Math.min(1.0F, NeuroTrainer.getProgress()));
                            float barW = (badgeW - 8.0F) * prog;
                            if (barW > 2.0F) {
                                int barCol = ColorUtil.applyOpacity(-13382401, 0.85F * alpha);
                                r.drawSquircle(
                                        badgeX + 4.0F,
                                        curY + badgeH - 2.0F,
                                        barW,
                                        1.5F,
                                        0.0F,
                                        BorderRadius.all(1.0F),
                                        barCol);
                            }
                        }

                        float tx = badgeX + padX;
                        float ty = curY + badgeH / 2.0F + 2.5F;
                        r.text(font, tx, ty, 11.0F, dotText, dotColor);
                        tx += dotW;
                        int titleColor =
                                isRec
                                        ? ColorUtil.applyOpacity(-43691, alpha)
                                        : (isTrain
                                                ? ColorUtil.applyOpacity(-11149825, alpha)
                                                : ColorUtil.applyOpacity(-8913033, alpha));
                        r.text(font, tx, ty, 11.5F, titleText, titleColor);
                        tx += titleW;
                        int sepColor = ColorUtil.applyOpacity(-11184806, alpha);
                        r.text(font, tx, ty, 11.0F, " | ", sepColor);
                        tx += sepW;
                        int sampleColor = ColorUtil.applyOpacity(-1, alpha);
                        r.text(font, tx, ty, 11.5F, sampleText, sampleColor);
                        tx += sampleW;
                        if (!extraText.isEmpty()) {
                            r.text(font, tx, ty, 11.0F, " | ", sepColor);
                            tx += sepW;
                            int extraColor = ColorUtil.applyOpacity(-5921365, alpha);
                            r.text(font, tx, ty, 11.0F, extraText, extraColor);
                        }
                    }
                }
            }
        }
    }
}
