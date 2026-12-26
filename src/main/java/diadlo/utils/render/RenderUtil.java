package diadlo.utils.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import org.joml.Matrix3x2fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import diadlo.Diadlo;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.math.ScaleHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class RenderUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static DrawContext currentDrawContext;
    public static float currentItemAlpha = 1.0F;
    public static boolean disableVanillaCooldown = false;
    private static final List<Consumer<Renderer2D>> postItemOverlays = new ArrayList<>();
    private static int postFbo = 0;

    public static void drawRoundedRectangle(
            float x, float y, float width, float height, float radius, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.rect(x * scale, y * scale, width * scale, height * scale, radius * scale, color);
        }
    }

    public static void drawShadow(
            float x,
            float y,
            float width,
            float height,
            float radius,
            float glowRadius,
            float alpha) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null && glowRadius > 0.0F) {
            int shadowColor = ColorUtil.applyOpacity(-16777216, alpha * 0.45F);
            r.shadow(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    radius * scale,
                    glowRadius * scale * 0.7F,
                    0.0F,
                    shadowColor);
        }
    }

    public static void drawOutlineRectangle(
            float x, float y, float width, float height, float radius, int color, float alpha) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            int col = ColorUtil.applyOpacity(color, alpha / 255.0F);
            r.drawOutlineRectangle(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    radius * scale,
                    0.35F * scale,
                    col);
        }
    }

    public static void drawRoundedOutline(
            float x,
            float y,
            float width,
            float height,
            float radius,
            float borderSize,
            int color0,
            int color1,
            int color2,
            int color3,
            float alpha1,
            float alpha2,
            float alpha3,
            float alpha4) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            int col = ColorUtil.applyOpacity(color0, alpha1);
            r.rectOutline(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    radius * scale,
                    col,
                    borderSize * scale);
        }
    }

    public static void drawRoundedRectangleGradientGlowed(
            float x,
            float y,
            float width,
            float height,
            float radius,
            int color0,
            int color1,
            int color2,
            int color3,
            float alpha,
            float glowRadius) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            int glowColor = ColorUtil.applyOpacity(color0, alpha * 0.85F);
            r.shadow(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    radius * scale,
                    glowRadius * scale * 1.5F,
                    0.0F,
                    glowColor);
        }
    }

    public static void drawRoundedTexture(
            Identifier texture,
            float x,
            float y,
            float width,
            float height,
            float radius,
            float alpha) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null && texture != null) {
            int texId = r.resolveTextureId(texture);
            if (texId > 0) {
                if (radius > 0.0F) {
                    r.drawRgbaTextureWithUVRoundedNearest(
                            texId,
                            x * scale,
                            y * scale,
                            width * scale,
                            height * scale,
                            0.0F,
                            0.0F,
                            1.0F,
                            1.0F,
                            radius * scale);
                } else {
                    r.drawRgbaTexture(texId, x * scale, y * scale, width * scale, height * scale);
                }
            }
        }
    }

    public static void drawRoundedHead(
            Identifier skinTexture,
            LivingEntity entity,
            float x,
            float y,
            float width,
            float height,
            float radius,
            float alpha) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null && skinTexture != null) {
            int texId = r.resolveTextureId(skinTexture);
            if (texId > 0) {
                int tintColor = ColorUtil.applyOpacity(-1, alpha);
                r.drawRgbaTextureWithUVRoundedNearest(
                        texId,
                        x * scale,
                        y * scale,
                        width * scale,
                        height * scale,
                        0.125F,
                        0.125F,
                        0.25F,
                        0.25F,
                        radius * scale,
                        tintColor);
                r.drawRgbaTextureWithUVRoundedNearest(
                        texId,
                        x * scale,
                        y * scale,
                        width * scale,
                        height * scale,
                        0.625F,
                        0.125F,
                        0.75F,
                        0.25F,
                        radius * scale,
                        tintColor);
            }
        }
    }

    public static void drawCircleRing(
            float cx, float cy, float radius, float thickness, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.circleOutline(
                    cx * scale, cy * scale, radius * scale, 0.0F, 1.0F, color, thickness * scale);
        }
    }

    public static void drawShaderCircleRing(
            float cx, float cy, float radius, float thickness, int color, float alpha) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            int c = ColorUtil.applyOpacity(color, alpha);
            r.circleOutline(
                    cx * scale, cy * scale, radius * scale, 0.0F, 1.0F, c, thickness * scale);
        }
    }

    public static void drawShaderArc(
            float cx,
            float cy,
            float radius,
            float thickness,
            float startAngle,
            float sweepAngle,
            int color,
            float alpha) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null && sweepAngle > 0.0F) {
            int c = ColorUtil.applyOpacity(color, alpha);
            r.circleOutline(
                    cx * scale,
                    cy * scale,
                    radius * scale,
                    startAngle,
                    sweepAngle / 360.0F,
                    c,
                    thickness * scale);
        }
    }

    public static void drawArc(
            float cx,
            float cy,
            float radius,
            float thickness,
            float startAngle,
            float sweepAngle,
            int color) {
        drawShaderArc(cx, cy, radius, thickness, startAngle, sweepAngle, color, 1.0F);
    }

    public static void drawImage2D(
            Identifier image, float x, float y, float width, float height, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null && image != null) {
            int texId = r.resolveTextureId(image);
            if (texId > 0) {
                r.drawRgbaTexture(
                        texId, x * scale, y * scale, width * scale, height * scale, color, false);
            }
        }
    }

    public static void setCurrentDrawContext(DrawContext context) {
        currentDrawContext = context;
    }

    public static DrawContext getCurrentDrawContext() {
        return currentDrawContext;
    }

    public static void drawItemIcon(ItemStack itemStack, float x, float y, float size) {
        drawItemIcon(itemStack, x, y, size, 1.0F);
    }

    public static void drawDividerV(float x, float y, float height, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        if (r != null) {
            float scale = ScaleHelper.getScale();
            float pixelX = Math.round(x * scale);
            float pixelY = y * scale;
            float pixelH = height * scale;
            r.rect(pixelX, pixelY, 1.0F, pixelH, color);
        }
    }

    public static void drawDividerH(float x, float y, float width, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        if (r != null) {
            float scale = ScaleHelper.getScale();
            float pixelX = x * scale;
            float pixelY = Math.round(y * scale);
            float pixelW = width * scale;
            r.rect(pixelX, pixelY, pixelW, 1.0F, color);
        }
    }

    public static void drawItemIcon(
            ItemStack itemStack, float x, float y, float size, float alpha) {
        if (itemStack != null && !itemStack.isEmpty() && !(alpha <= 0.001F)) {
            DrawContext context = currentDrawContext;
            if (context != null) {
                Matrix3x2fStack matrices = context.getMatrices();
                matrices.pushMatrix();
                float effectiveAlpha = MathHelper.clamp(alpha, 0.001F, 1.0F);
                matrices.translate(x, y);
                matrices.scale(size, size);
                currentItemAlpha = effectiveAlpha;

                try {
                    context.drawItem(itemStack, 0, 0);
                } finally {
                    currentItemAlpha = 1.0F;
                }

                matrices.popMatrix();
            }
        }
    }

    public static void drawItemWithOverlay(
            ItemStack itemStack, float x, float y, float size, float alpha) {
        if (itemStack != null && !itemStack.isEmpty() && !(alpha <= 0.001F)) {
            DrawContext context = currentDrawContext;
            if (context != null) {
                Matrix3x2fStack matrices = context.getMatrices();
                matrices.pushMatrix();
                float effectiveAlpha = MathHelper.clamp(alpha, 0.001F, 1.0F);
                matrices.translate(x, y);
                matrices.scale(size, size);
                currentItemAlpha = effectiveAlpha;

                try {
                    context.drawItem(itemStack, 0, 0);
                    context.drawStackOverlay(mc.textRenderer, itemStack, 0, 0);
                } finally {
                    currentItemAlpha = 1.0F;
                }

                matrices.popMatrix();
            }
        }
    }

    public static void drawStack(ItemStack itemStack, float x, float y, float size) {
        drawItemIcon(itemStack, x, y, size, 1.0F);
    }

    public static void drawMinecraftRectangle(
            Object ms, float x, float y, float width, float height, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.rect(x * scale, y * scale, width * scale, height * scale, color);
        }
    }

    public static void drawMinecraftRectangle(
            float x, float y, float width, float height, int color) {
        drawMinecraftRectangle(null, x, y, width, height, color);
    }

    public static void drawGradientRect(
            Object ms,
            float x,
            float y,
            float width,
            float height,
            int colorTL,
            int colorTR,
            int colorBL,
            int colorBR) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.gradient(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    colorTL,
                    colorTR,
                    colorBR,
                    colorBL);
        }
    }

    public static void drawBlurredRoundedRectangle(
            float x, float y, float width, float height, float radius, int color, float alpha) {
        BlurUtil.drawBlurredRoundedRectangle(x, y, width, height, radius, color, alpha);
    }

    public static void scaleStart(float x, float y, float scale) {
        ScaleHelper.scaleStart(x, y, scale);
    }

    public static void scaleEnd() {
        ScaleHelper.scaleEnd();
    }

    public static void registerPostItemOverlay(Consumer<Renderer2D> action) {
        postItemOverlays.add(action);
    }

    public static void clearPostItemOverlays() {
        postItemOverlays.clear();
    }

    public static void renderPostItemOverlays() {
        if (!postItemOverlays.isEmpty()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.getWindow() != null) {
                int width = client.getWindow().getFramebufferWidth();
                int height = client.getWindow().getFramebufferHeight();
                if (width > 0 && height > 0) {
                    GlState.Snapshot snapshot = GlState.push();
                    Framebuffer mainFramebuffer = client.getFramebuffer();
                    int tempFbo = 0;
                    if (mainFramebuffer != null) {
                        if (mainFramebuffer.getColorAttachment() instanceof GlTexture glColor) {
                            int mainFramebufferTextureId = glColor.getGlId();
                            if (postFbo == 0) {
                                postFbo = GL30.glGenFramebuffers();
                            }

                            tempFbo = postFbo;
                            GL30.glBindFramebuffer(36160, tempFbo);
                            GL30.glFramebufferTexture2D(
                                    36160, 36064, 3553, mainFramebufferTextureId, 0);
                            GL11.glDrawBuffer(36064);
                            int status = GL30.glCheckFramebufferStatus(36160);
                            if (status != 36053) {
                                tempFbo = 0;
                            }
                        } else {
                            GL30.glBindFramebuffer(36160, 0);
                        }
                    } else {
                        GL30.glBindFramebuffer(36160, 0);
                    }

                    try {
                        Diadlo.ensureRendererInitialized();
                        Renderer2D renderer = Diadlo.getRenderer2D();
                        if (renderer != null) {
                            renderer.begin(width, height);

                            try {
                                for (Consumer<Renderer2D> action : postItemOverlays) {
                                    action.accept(renderer);
                                }
                            } finally {
                                renderer.end();
                            }
                        }
                    } catch (Exception var18) {
                        System.err.println(
                                "[Diadlo client] Post item overlay render error: " + var18.getMessage());
                    } finally {
                        postItemOverlays.clear();
                        if (tempFbo != 0) {
                            GL30.glBindFramebuffer(36160, tempFbo);
                            GL30.glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
                        }

                        GlState.pop(snapshot);
                    }
                } else {
                    postItemOverlays.clear();
                }
            } else {
                postItemOverlays.clear();
            }
        }
    }

    public static void runWithRenderer(Consumer<Renderer2D> action) {
        if (action != null) {
            Diadlo.ensureRendererInitialized();
            Renderer2D renderer = Diadlo.getRenderer2D();
            if (renderer != null) {
                if (renderer.isInBatch()) {
                    action.accept(renderer);
                } else {
                    MinecraftClient client = MinecraftClient.getInstance();
                    if (client != null && client.getWindow() != null) {
                        int width = client.getWindow().getFramebufferWidth();
                        int height = client.getWindow().getFramebufferHeight();
                        if (width > 0 && height > 0) {
                            GlState.Snapshot snapshot = GlState.push();
                            Framebuffer mainFramebuffer = client.getFramebuffer();
                            int tempFbo = 0;
                            if (mainFramebuffer != null) {
                                if (mainFramebuffer.getColorAttachment()
                                        instanceof GlTexture glColor) {
                                    int mainFramebufferTextureId = glColor.getGlId();
                                    if (postFbo == 0) {
                                        postFbo = GL30.glGenFramebuffers();
                                    }

                                    tempFbo = postFbo;
                                    GL30.glBindFramebuffer(36160, tempFbo);
                                    GL30.glFramebufferTexture2D(
                                            36160, 36064, 3553, mainFramebufferTextureId, 0);
                                    GL11.glDrawBuffer(36064);
                                    int status = GL30.glCheckFramebufferStatus(36160);
                                    if (status != 36053) {
                                        tempFbo = 0;
                                    }
                                } else {
                                    GL30.glBindFramebuffer(36160, 0);
                                }
                            } else {
                                GL30.glBindFramebuffer(36160, 0);
                            }

                            try {
                                renderer.begin(width, height);

                                try {
                                    action.accept(renderer);
                                } finally {
                                    renderer.end();
                                }
                            } catch (Exception var20) {
                                System.err.println(
                                        "[Diadlo client] runWithRenderer error: " + var20.getMessage());
                            } finally {
                                if (tempFbo != 0) {
                                    GL30.glBindFramebuffer(36160, tempFbo);
                                    GL30.glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
                                }

                                GlState.pop(snapshot);
                            }
                        }
                    }
                }
            }
        }
    }
}
