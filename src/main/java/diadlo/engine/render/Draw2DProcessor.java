package diadlo.engine.render;

import com.mojang.blaze3d.textures.GpuTextureView;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;

import org.joml.Vector4f;

import diadlo.Diadlo;
import diadlo.engine.config.BaseProcessor;
import diadlo.engine.core.Interface;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.math.ScaleHelper;

public class Draw2DProcessor extends BaseProcessor implements Interface {
    private float scale = 1.0F;
    private DrawContext currentContext;

    public void setContext(DrawContext context) {
        this.currentContext = context;
    }

    public DrawContext getContext() {
        return this.currentContext;
    }

    @Override
    public void setup() {}

    @Override
    public void unSetup() {}

    public void a(float scale) {
        this.scale = scale;
    }

    public float a() {
        return this.scale;
    }

    public void a(
            Object matrices, float x, float y, float width, float height, float radius, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.rect(x * scale, y * scale, width * scale, height * scale, radius * scale, color);
        }
    }

    public void a(
            Object matrices,
            float x,
            float y,
            float width,
            float height,
            Vector4f radius,
            int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.rect(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    radius.x * scale,
                    radius.y * scale,
                    radius.z * scale,
                    radius.w * scale,
                    color);
        }
    }

    public void a(
            Object matrices,
            float x,
            float y,
            float width,
            float height,
            float radius,
            float outlineWidth,
            int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.rect(x * scale, y * scale, width * scale, height * scale, radius * scale, color);
        }
    }

    public void a(
            Object matrices,
            float x,
            float y,
            float width,
            float height,
            Vector4f radius,
            float outlineWidth,
            int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.rect(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    radius.x * scale,
                    radius.y * scale,
                    radius.z * scale,
                    radius.w * scale,
                    color);
        }
    }

    public void a(
            Object matrices,
            Identifier texture,
            float x,
            float y,
            float width,
            float height,
            float radius,
            int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.rect(x * scale, y * scale, width * scale, height * scale, radius * scale, color);
        }
    }

    private int getTextureGlId(Identifier identifier) {
        if (identifier == null) {
            return 0;
        } else {
            try {
                Renderer2D r = Diadlo.getRenderer2D();
                if (r != null) {
                    int id = r.resolveTextureId(identifier);
                    if (id > 0) {
                        return id;
                    }
                }

                TextureManager tm = MinecraftClient.getInstance().getTextureManager();
                if (tm == null) {
                    return 0;
                }

                AbstractTexture tex = tm.getTexture(identifier);
                if (tex != null) {
                    GpuTextureView view = tex.getGlTextureView();
                    if (view != null && view.texture() instanceof GlTexture glTex) {
                        return glTex.getGlId();
                    }
                }
            } catch (Throwable var8) {
            }

            return 0;
        }
    }

    public void a(
            Object matrices,
            float x,
            float y,
            float width,
            float height,
            float radius,
            int color,
            float u,
            float v,
            float textureWidth,
            float textureHeight,
            Object texture) {
        if (texture instanceof Identifier id) {
            boolean isPlayerHead =
                    Math.abs(u - 0.125F) < 0.005F
                            && Math.abs(v - 0.125F) < 0.005F
                            && Math.abs(textureWidth - 0.125F) < 0.005F
                            && Math.abs(textureHeight - 0.125F) < 0.005F;
            if (isPlayerHead) {
                DrawContext ctx = this.currentContext;
                if (ctx != null) {
                    ctx.getMatrices().pushMatrix();
                    ctx.getMatrices().translate(x, y);
                    ctx.getMatrices().scale(width / 8.0F, height / 8.0F);
                    PlayerSkinDrawer.draw(ctx, id, 0, 0, 8, true, false, -1);
                    ctx.getMatrices().popMatrix();
                    return;
                }
            }
        }

        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            int textureId = 0;
            if (texture instanceof Identifier idx) {
                textureId = this.getTextureGlId(idx);
            } else if (texture instanceof Number num) {
                textureId = num.intValue();
            }

            if (textureId > 0) {
                if (radius > 0.0F) {
                    r.drawRgbaTextureWithUVRoundedNearest(
                            textureId,
                            x * scale,
                            y * scale,
                            width * scale,
                            height * scale,
                            u,
                            v,
                            u + textureWidth,
                            v + textureHeight,
                            radius * scale);
                } else {
                    r.drawRgbaTextureWithUV(
                            textureId,
                            x * scale,
                            y * scale,
                            width * scale,
                            height * scale,
                            u,
                            v,
                            u + textureWidth,
                            v + textureHeight);
                }
            } else {
                r.rect(x * scale, y * scale, width * scale, height * scale, radius * scale, color);
            }
        }
    }

    public void a(
            Object matrices,
            float x,
            float y,
            float width,
            float height,
            Vector4f radius,
            int color,
            float u,
            float v,
            float textureWidth,
            float textureHeight,
            Object texture) {
        if (texture instanceof Identifier id) {
            boolean isPlayerHead =
                    Math.abs(u - 0.125F) < 0.005F
                            && Math.abs(v - 0.125F) < 0.005F
                            && Math.abs(textureWidth - 0.125F) < 0.005F
                            && Math.abs(textureHeight - 0.125F) < 0.005F;
            if (isPlayerHead) {
                DrawContext ctx = this.currentContext;
                if (ctx != null) {
                    ctx.getMatrices().pushMatrix();
                    ctx.getMatrices().translate(x, y);
                    ctx.getMatrices().scale(width / 8.0F, height / 8.0F);
                    PlayerSkinDrawer.draw(ctx, id, 0, 0, 8, true, false, -1);
                    ctx.getMatrices().popMatrix();
                    return;
                }
            }
        }

        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            int textureId = 0;
            if (texture instanceof Identifier idx) {
                textureId = this.getTextureGlId(idx);
            } else if (texture instanceof Number num) {
                textureId = num.intValue();
            }

            if (textureId > 0) {
                float rRad = radius != null ? radius.x : 0.0F;
                if (rRad > 0.0F) {
                    r.drawRgbaTextureWithUVRoundedNearest(
                            textureId,
                            x * scale,
                            y * scale,
                            width * scale,
                            height * scale,
                            u,
                            v,
                            u + textureWidth,
                            v + textureHeight,
                            rRad * scale);
                } else {
                    r.drawRgbaTextureWithUV(
                            textureId,
                            x * scale,
                            y * scale,
                            width * scale,
                            height * scale,
                            u,
                            v,
                            u + textureWidth,
                            v + textureHeight);
                }
            } else {
                r.rect(
                        x * scale,
                        y * scale,
                        width * scale,
                        height * scale,
                        radius.x * scale,
                        radius.y * scale,
                        radius.z * scale,
                        radius.w * scale,
                        color);
            }
        }
    }

    public void a(
            Object matrices,
            float x,
            float y,
            float width,
            float height,
            float radius,
            int topLeftColor,
            int topRightColor,
            int bottomLeftColor,
            int bottomRightColor) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.rect(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    radius * scale,
                    topLeftColor);
        }
    }

    public void a(
            Object matrices,
            float x,
            float y,
            float width,
            float height,
            Vector4f radius,
            int topLeftColor,
            int topRightColor,
            int bottomLeftColor,
            int bottomRightColor) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.rect(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    radius.x * scale,
                    radius.y * scale,
                    radius.z * scale,
                    radius.w * scale,
                    topLeftColor);
        }
    }

    public void b(
            Object matrices, float x, float y, float width, float height, float radius, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.blur(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    15.0F * scale,
                    radius * scale);
            r.rect(x * scale, y * scale, width * scale, height * scale, radius * scale, color);
        }
    }

    public void a(
            Object matrices,
            float x,
            float y,
            float width,
            float height,
            float radius,
            int color,
            float mix) {
        this.b(matrices, x, y, width, height, radius, color);
    }

    public void a(
            Object matrices,
            float x,
            float y,
            float width,
            float height,
            float radius,
            int color,
            float alpha,
            int glowColor,
            float glowRadius) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            if (glowRadius > 0.0F) {
                int shadowAlpha = (int) ((glowColor >> 24 & 0xFF) * 0.35F);
                int adjustedGlowColor = glowColor & 16777215 | shadowAlpha << 24;
                r.shadow(
                        x * scale,
                        y * scale,
                        width * scale,
                        height * scale,
                        radius * scale,
                        glowRadius * scale * 0.7F,
                        0.0F,
                        adjustedGlowColor);
            }

            r.blur(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    15.0F * scale,
                    radius * scale,
                    alpha);
            r.rect(x * scale, y * scale, width * scale, height * scale, radius * scale, color);
        }
    }

    public void a(
            Object matrices,
            float x,
            float y,
            float width,
            float height,
            Vector4f radius,
            int color,
            float alpha,
            int glowColor,
            float glowRadius) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            if (glowRadius > 0.0F) {
                int shadowAlpha = (int) ((glowColor >> 24 & 0xFF) * 0.35F);
                int adjustedGlowColor = glowColor & 16777215 | shadowAlpha << 24;
                r.shadow(
                        x * scale,
                        y * scale,
                        width * scale,
                        height * scale,
                        radius.x * scale,
                        glowRadius * scale * 0.7F,
                        0.0F,
                        adjustedGlowColor);
            }

            r.blur(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    15.0F * scale,
                    radius.x * scale,
                    radius.y * scale,
                    radius.z * scale,
                    radius.w * scale,
                    alpha);
            r.rect(
                    x * scale,
                    y * scale,
                    width * scale,
                    height * scale,
                    radius.x * scale,
                    radius.y * scale,
                    radius.z * scale,
                    radius.w * scale,
                    color);
        }
    }

    public void b(
            Object matrices,
            float x,
            float y,
            float width,
            float height,
            float radius,
            int color,
            float alpha) {
        this.a(matrices, x, y, width, height, radius, color, alpha, 0, 0.0F);
    }

    public void a(DrawContext context, float x, float y, float width, float height, int color) {
        context.fill((int) x, (int) y, (int) (x + width), (int) (y + height), color);
    }
}
