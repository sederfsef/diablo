package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.resource.ResourceReload;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.Diadlo;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
    @Shadow private MinecraftClient client;
    @Shadow private ResourceReload reload;
    @Shadow private boolean reloading;
    @Shadow private float progress;
    @Shadow private long reloadCompleteTime;
    @Shadow private long reloadStartTime;
    private static final int BG_COLOR = -15724528;
    private float diadlo$spin = 0.0F;
    private long diadlo$lastNanos = 0L;

    @Inject(
            method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            expect = 0)
    private void diadlo$customSplash(
            DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        if (Diadlo.isModInitialized()) {
            MinecraftClient mc = this.client;
            if (mc != null && mc.getWindow() != null) {
                long now = Util.getMeasuringTimeMs();
                if (this.reloading && this.reloadStartTime == -1L) {
                    this.reloadStartTime = now;
                }

                float fadeOut =
                        this.reloadCompleteTime > -1L
                                ? (float) (now - this.reloadCompleteTime) / 1000.0F
                                : -1.0F;
                float fadeIn =
                        this.reloadStartTime > -1L
                                ? (float) (now - this.reloadStartTime) / 500.0F
                                : -1.0F;
                float alpha;
                if (fadeOut >= 1.0F) {
                    alpha = 1.0F - MathHelper.clamp(fadeOut - 1.0F, 0.0F, 1.0F);
                } else if (this.reloading) {
                    alpha = MathHelper.clamp(fadeIn, 0.0F, 1.0F);
                } else {
                    alpha = 1.0F;
                }

                float target = this.reload.getProgress();
                this.progress =
                        MathHelper.clamp(this.progress * 0.95F + target * 0.05000001F, 0.0F, 1.0F);
                ci.cancel();
                int width = mc.getWindow().getFramebufferWidth();
                int height = mc.getWindow().getFramebufferHeight();
                if (width > 0 && height > 0) {
                    if (fadeOut >= 1.0F && mc.currentScreen != null) {
                        try {
                            mc.currentScreen.render(context, 0, 0, deltaTicks);
                        } catch (Exception var16) {
                        }
                    }

                    this.diadlo$draw(mc, width, height, alpha);
                    if (fadeOut >= 2.0F) {
                        mc.setOverlay(null);
                    }
                }
            }
        }
    }

    private void diadlo$draw(MinecraftClient mc, int width, int height, float alpha) {
        long nowNanos = System.nanoTime();
        if (this.diadlo$lastNanos != 0L) {
            float dt = (float) (nowNanos - this.diadlo$lastNanos) / 1.0E9F;
            this.diadlo$spin += dt * 320.0F;
            this.diadlo$spin %= 360.0F;
        }

        this.diadlo$lastNanos = nowNanos;
        GlState.Snapshot snapshot = GlState.push();
        GL11.glViewport(0, 0, width, height);
        GL11.glDisable(3089);
        GL11.glClear(256);
        Framebuffer mainFb = mc.getFramebuffer();
        int tempFbo = 0;

        try {
            if (mainFb != null && mainFb.getColorAttachment() instanceof GlTexture glColor) {
                tempFbo = GL30.glGenFramebuffers();
                GL30.glBindFramebuffer(36160, tempFbo);
                GL30.glFramebufferTexture2D(36160, 36064, 3553, glColor.getGlId(), 0);
                GL11.glDrawBuffer(36064);
                if (GL30.glCheckFramebufferStatus(36160) != 36053) {
                    GL30.glDeleteFramebuffers(tempFbo);
                    tempFbo = 0;
                }
            } else {
                GL30.glBindFramebuffer(36160, 0);
            }

            Diadlo.ensureRendererInitialized();
            Renderer2D r = Diadlo.getRenderer();
            if (r != null) {
                r.begin(width, height);

                try {
                    this.diadlo$renderContent(r, width, height, alpha);
                } finally {
                    r.end();
                }
            }
        } catch (Exception var21) {
            System.err.println("[Diadlo client] SplashOverlay render error: " + var21.getMessage());
        } finally {
            if (tempFbo != 0) {
                GL30.glBindFramebuffer(36160, tempFbo);
                GL30.glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
            }

            GlState.pop(snapshot);
            if (tempFbo != 0) {
                GL30.glDeleteFramebuffers(tempFbo);
            }
        }
    }

    private void diadlo$renderContent(Renderer2D r, int sw, int sh, float alpha) {
        float a = MathHelper.clamp(alpha, 0.0F, 1.0F);
        if (!(a <= 0.001F)) {
            r.pushAlpha(a);
            r.rect(0.0F, 0.0F, sw, sh, -15724528);
            float cx = sw / 2.0F;
            float cy = sh / 2.0F;
            float scale = Math.max(0.6F, sh / 1080.0F);
            float ringR = 36.0F * scale;
            float thickness = 4.5F * scale;
            float dotRadius = thickness / 2.0F;

            int themeColor;
            try {
                themeColor = Renderer2D.ColorUtil.getClientColor();
            } catch (Throwable var30) {
                themeColor = ColorUtil.getColor(255, 124, 100, 255);
            }

            int tr = themeColor >> 16 & 0xFF;
            int tg = themeColor >> 8 & 0xFF;
            int tb = themeColor & 0xFF;
            r.circleOutline(
                    cx, cy, ringR, 0.0F, 1.0F, ColorUtil.getColor(tr, tg, tb, 25), thickness);
            float arcSpan = 270.0F;
            int steps = 120;
            float startAngle = this.diadlo$spin - arcSpan;

            for (int i = 0; i <= steps; i++) {
                float t = (float) i / steps;
                float angle = (float) Math.toRadians(startAngle + arcSpan * t);
                float dx = cx + (float) Math.cos(angle) * ringR;
                float dy = cy + (float) Math.sin(angle) * ringR;
                float alphaCurve = (float) Math.pow(t, 1.6F);
                int curAlpha = (int) (12.0F + 243.0F * alphaCurve);
                int curR = Math.min(255, (int) (tr + (255 - tr) * 0.45F * t));
                int curG = Math.min(255, (int) (tg + (255 - tg) * 0.45F * t));
                int curB = Math.min(255, (int) (tb + (255 - tb) * 0.45F * t));
                int segColor = ColorUtil.getColor(curR, curG, curB, curAlpha);
                r.drawCircle(dx, dy, dotRadius, segColor);
            }

            r.popAlpha();
        }
    }
}
