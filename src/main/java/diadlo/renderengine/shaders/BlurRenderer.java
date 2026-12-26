package diadlo.renderengine.shaders;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.util.Window;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import diadlo.Diadlo;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

import java.util.HashMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public final class BlurRenderer {
    private static final int BASE_DOWNSAMPLE = 1;
    private static final int MAX_DOWNSAMPLE = 4;
    private static final float MIN_RADIUS = 1.0F;
    private static final float MAX_SHADER_RADIUS = 12.0F;
    private static final float MAX_RADIUS = 36.0F;
    private static final int MAX_PAIR_COUNT = 6;
    private static final float DEFAULT_RADIUS = 9.0F;
    private static final float[] MODEL_VIEW_IDENTITY = new Matrix4f().identity().get(new float[16]);
    private static final float[] projectionBuffer = new float[16];
    private static final float[] pairWeights = new float[6];
    private static final float[] pairOffsets = new float[6];
    private static final float[] quadVertices = new float[20];
    private static BlurRenderer.RenderTarget sceneBuffer;
    private static BlurRenderer.RenderTarget blurBufferA;
    private static BlurRenderer.RenderTarget blurBufferB;
    private static long lastSceneFrameStamp = Long.MIN_VALUE;
    private static long lastBlurFrameStamp = Long.MIN_VALUE;
    private static int lastBlurStrengthBits = Integer.MIN_VALUE;
    private static int preparedKernelStrengthBits = Integer.MIN_VALUE;
    private static float defaultRadius = 9.0F;
    private static float centerWeight;
    private static int pairCount;
    private static int vao;
    private static int vbo;
    private static int ibo;
    private static boolean initialized;

    private BlurRenderer() {}

    public static void reset() {
        if (sceneBuffer != null) {
            if (sceneBuffer.fbo != 0) {
                try {
                    GL30.glDeleteFramebuffers(sceneBuffer.fbo);
                } catch (Exception var9) {
                }
            }

            if (sceneBuffer.texture != 0) {
                try {
                    GL11.glDeleteTextures(sceneBuffer.texture);
                } catch (Exception var8) {
                }
            }

            sceneBuffer = null;
        }

        if (blurBufferA != null) {
            if (blurBufferA.fbo != 0) {
                try {
                    GL30.glDeleteFramebuffers(blurBufferA.fbo);
                } catch (Exception var7) {
                }
            }

            if (blurBufferA.texture != 0) {
                try {
                    GL11.glDeleteTextures(blurBufferA.texture);
                } catch (Exception var6) {
                }
            }

            blurBufferA = null;
        }

        if (blurBufferB != null) {
            if (blurBufferB.fbo != 0) {
                try {
                    GL30.glDeleteFramebuffers(blurBufferB.fbo);
                } catch (Exception var5) {
                }
            }

            if (blurBufferB.texture != 0) {
                try {
                    GL11.glDeleteTextures(blurBufferB.texture);
                } catch (Exception var4) {
                }
            }

            blurBufferB = null;
        }

        if (vao != 0) {
            try {
                GL30.glDeleteVertexArrays(vao);
            } catch (Exception var3) {
            }

            vao = 0;
        }

        if (vbo != 0) {
            try {
                GL15.glDeleteBuffers(vbo);
            } catch (Exception var2) {
            }

            vbo = 0;
        }

        if (ibo != 0) {
            try {
                GL15.glDeleteBuffers(ibo);
            } catch (Exception var1) {
            }

            ibo = 0;
        }

        initialized = false;
        lastSceneFrameStamp = Long.MIN_VALUE;
        lastBlurFrameStamp = Long.MIN_VALUE;
        lastBlurStrengthBits = Integer.MIN_VALUE;
        preparedKernelStrengthBits = Integer.MIN_VALUE;
    }

    public static void draw(
            DrawContext context,
            float x,
            float y,
            float width,
            float height,
            float alpha,
            BlurRenderer.Corner corner) {
        draw(context, x, y, width, height, alpha, defaultRadius, corner);
    }

    public static void draw(
            DrawContext context,
            float x,
            float y,
            float width,
            float height,
            float alpha,
            float strength,
            BlurRenderer.Corner corner) {
        draw(context, x, y, width, height, alpha, strength, corner, 1.0F, 0);
    }

    public static void draw(
            DrawContext context,
            float x,
            float y,
            float width,
            float height,
            float alpha,
            float strength,
            BlurRenderer.Corner corner,
            float brightness,
            int overlayColor) {
        if (context != null && !(width <= 0.0F) && !(height <= 0.0F) && !(alpha <= 0.0F)) {
            ensureInitialized();
            updateBlurTexture(strength);
            if (blurBufferB != null && blurBufferB.texture != 0) {
                drawBlurRegion(
                        x,
                        y,
                        width,
                        height,
                        clamp(alpha, 0.0F, 1.0F),
                        BlurRenderer.Corner.of(corner),
                        clamp(brightness, 0.6F, 1.5F),
                        overlayColor);
            }
        }
    }

    public static void draw(
            DrawContext context, float x, float y, float width, float height, float alpha) {
        draw(context, x, y, width, height, alpha, BlurRenderer.Corner.zero());
    }

    public static void draw(
            DrawContext context,
            float x,
            float y,
            float width,
            float height,
            float alpha,
            float strength) {
        draw(context, x, y, width, height, alpha, strength, BlurRenderer.Corner.zero());
    }

    public static void renderBlur(
            DrawContext context,
            float x,
            float y,
            float width,
            float height,
            float radius,
            float quality,
            float brightness,
            int overlayColor) {
        float alpha = (overlayColor >>> 24 & 0xFF) / 255.0F;
        float round = Math.min(Math.max(0.0F, radius), Math.min(width, height) * 0.5F);
        float strength = clamp(Math.max(radius, quality * 10.0F), 1.0F, 36.0F);
        draw(
                context,
                x,
                y,
                width,
                height,
                alpha <= 0.0F ? 1.0F : alpha,
                strength,
                BlurRenderer.Corner.of(round),
                brightness,
                overlayColor);
    }

    public static void setRadius(float radius) {
        defaultRadius = clamp(radius, 1.0F, 36.0F);
        lastBlurFrameStamp = Long.MIN_VALUE;
    }

    public static float getRadius() {
        return defaultRadius;
    }

    public static void captureScene() {
        invalidate();
    }

    public static void invalidateSceneOnly() {
        lastSceneFrameStamp = Long.MIN_VALUE;
        lastBlurFrameStamp = Long.MIN_VALUE;
        lastBlurStrengthBits = Integer.MIN_VALUE;
    }

    public static void preCaptureScene(float strength) {
        ensureInitialized();
        float resolvedStrength = clamp(strength, 1.0F, 36.0F);
        int downsample = resolveDownsample(resolvedStrength);
        ensureBuffers(downsample);
        if (sceneBuffer != null) {
            copyMainFramebuffer(sceneBuffer);
            lastSceneFrameStamp = getFrameStamp();
            lastBlurFrameStamp = Long.MIN_VALUE;
            lastBlurStrengthBits = Integer.MIN_VALUE;
        }
    }

    public static void invalidate() {
        lastSceneFrameStamp = Long.MIN_VALUE;
        lastBlurFrameStamp = Long.MIN_VALUE;
        lastBlurStrengthBits = Integer.MIN_VALUE;
        preparedKernelStrengthBits = Integer.MIN_VALUE;
    }

    private static void updateBlurTexture(float strength) {
        ensureInitialized();
        float resolvedStrength = clamp(strength, 1.0F, 36.0F);
        int downsample = resolveDownsample(resolvedStrength);
        float kernelRadius = resolveKernelRadius(resolvedStrength, downsample);
        ensureBuffers(downsample);
        if (sceneBuffer != null && blurBufferA != null && blurBufferB != null) {
            long frameStamp = getFrameStamp();
            updateSceneBuffer(frameStamp);
            int strengthBits = Float.floatToIntBits(resolvedStrength);
            if (frameStamp != lastBlurFrameStamp || strengthBits != lastBlurStrengthBits) {
                prepareKernel(kernelRadius);
                applyGaussianPass(sceneBuffer, blurBufferA, 1.0F, 0.0F);
                applyGaussianPass(blurBufferA, blurBufferB, 0.0F, 1.0F);
                lastBlurFrameStamp = frameStamp;
                lastBlurStrengthBits = strengthBits;
            }
        }
    }

    private static void updateSceneBuffer(long frameStamp) {
        if (frameStamp != lastSceneFrameStamp) {
            copyMainFramebuffer(sceneBuffer);
            lastSceneFrameStamp = frameStamp;
            lastBlurFrameStamp = Long.MIN_VALUE;
            lastBlurStrengthBits = Integer.MIN_VALUE;
        }
    }

    private static void ensureInitialized() {
        BlurShaderRegistration.ensureInitialized();
        if (!initialized) {
            vao = GL30.glGenVertexArrays();
            vbo = GL15.glGenBuffers();
            ibo = GL15.glGenBuffers();
            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(34962, vbo);
            GL15.glBufferData(34962, 80L, 35048);
            GL15.glBindBuffer(34963, ibo);
            GL15.glBufferData(34963, new int[] {0, 1, 2, 0, 2, 3}, 35044);
            GL30.glBindVertexArray(0);
            initialized = true;
        }
    }

    private static void ensureBuffers(int downsample) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.getWindow() != null) {
            int framebufferWidth =
                    Math.max(1, client.getWindow().getFramebufferWidth() / Math.max(1, downsample));
            int framebufferHeight =
                    Math.max(
                            1, client.getWindow().getFramebufferHeight() / Math.max(1, downsample));
            sceneBuffer = ensureBuffer(sceneBuffer, framebufferWidth, framebufferHeight);
            blurBufferA = ensureBuffer(blurBufferA, framebufferWidth, framebufferHeight);
            blurBufferB = ensureBuffer(blurBufferB, framebufferWidth, framebufferHeight);
        }
    }

    private static BlurRenderer.RenderTarget ensureBuffer(
            BlurRenderer.RenderTarget target, int width, int height) {
        if (target == null) {
            target = new BlurRenderer.RenderTarget();
            invalidate();
        }

        if (target.width != width || target.height != height) {
            target.ensure(width, height);
            invalidate();
        }

        return target;
    }

    private static int resolveDownsample(float strength) {
        return clamp((int) Math.ceil(strength / 12.0F), 1, 4);
    }

    private static float resolveKernelRadius(float strength, int downsample) {
        return clamp(strength * 1.0F / Math.max(1, downsample), 1.0F, 12.0F);
    }

    private static void copyMainFramebuffer(BlurRenderer.RenderTarget target) {
        if (target != null) {
            int sourceTexture = extractMainFramebufferTexture();
            if (sourceTexture != 0) {
                ShaderProgram program = BlurShaderRegistration.getCopyProgram();
                GlState.Snapshot snapshot = GlState.push();

                try {
                    bindTarget(target);
                    GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
                    GL11.glClear(16384);
                    setupRenderState();
                    program.use();
                    setMatrices(program, target.width, target.height);
                    GL20.glUniform1i(program.getUniformLocation("Sampler0"), 0);
                    bindTexture(sourceTexture);
                    uploadQuad(0.0F, 0.0F, target.width, target.height);
                    bindAttributes(program);
                    GL11.glDrawElements(4, 6, 5125, 0L);
                    unbindAttributes(program);
                } finally {
                    GlState.pop(snapshot);
                }
            }
        }
    }

    private static void applyGaussianPass(
            BlurRenderer.RenderTarget source,
            BlurRenderer.RenderTarget target,
            float dirX,
            float dirY) {
        if (source != null && target != null && source.texture != 0) {
            ShaderProgram program = BlurShaderRegistration.getGaussianProgram();
            GlState.Snapshot snapshot = GlState.push();

            try {
                bindTarget(target);
                GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
                GL11.glClear(16384);
                setupRenderState();
                program.use();
                setMatrices(program, target.width, target.height);
                GL20.glUniform1i(program.getUniformLocation("Sampler0"), 0);
                GL20.glUniform2f(
                        program.getUniformLocation("texelSize"),
                        1.0F / Math.max(1.0F, (float) source.width),
                        1.0F / Math.max(1.0F, (float) source.height));
                GL20.glUniform2f(program.getUniformLocation("direction"), dirX, dirY);
                GL20.glUniform1f(program.getUniformLocation("centerWeight"), centerWeight);
                GL20.glUniform1i(program.getUniformLocation("pairCount"), pairCount);
                GL20.glUniform1fv(program.getUniformLocation("pairWeights"), pairWeights);
                GL20.glUniform1fv(program.getUniformLocation("pairOffsets"), pairOffsets);
                bindTexture(source.texture);
                uploadQuad(0.0F, 0.0F, target.width, target.height);
                bindAttributes(program);
                GL11.glDrawElements(4, 6, 5125, 0L);
                unbindAttributes(program);
            } finally {
                GlState.pop(snapshot);
            }
        }
    }

    private static void drawBlurRegion(
            float x,
            float y,
            float width,
            float height,
            float alpha,
            BlurRenderer.Corner corner,
            float brightness,
            int overlayColor) {
        ShaderProgram program = BlurShaderRegistration.getMaskProgram();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.getWindow() != null) {
            Window window = client.getWindow();
            GlState.Snapshot snapshot = GlState.push();

            try {
                GL30.glBindFramebuffer(36160, snapshot.drawFramebuffer);
                GL11.glViewport(0, 0, window.getFramebufferWidth(), window.getFramebufferHeight());
                setupRenderState();
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                program.use();
                setMatrices(program, window.getScaledWidth(), window.getScaledHeight());
                GL20.glUniform1i(program.getUniformLocation("Sampler0"), 0);
                GL20.glUniform2f(program.getUniformLocation("uSize"), width, height);
                GL20.glUniform4f(
                        program.getUniformLocation("uRound"),
                        corner.lb,
                        corner.lt,
                        corner.rb,
                        corner.rt);
                GL20.glUniform2f(program.getUniformLocation("uSmoothness"), -0.5F, 0.5F);
                GL20.glUniform2f(
                        program.getUniformLocation("uResolution"),
                        window.getFramebufferWidth(),
                        window.getFramebufferHeight());
                GL20.glUniform1i(program.getUniformLocation("uShapeMode"), corner.shapeMode);
                GL20.glUniform1f(program.getUniformLocation("uShapePower"), corner.shapePower);
                GL20.glUniform1f(program.getUniformLocation("uAlpha"), alpha);
                GL20.glUniform1f(program.getUniformLocation("uBrightness"), brightness);
                GL20.glUniform4f(
                        program.getUniformLocation("uOverlayColor"),
                        (overlayColor >> 16 & 0xFF) / 255.0F,
                        (overlayColor >> 8 & 0xFF) / 255.0F,
                        (overlayColor & 0xFF) / 255.0F,
                        (overlayColor >>> 24 & 0xFF) / 255.0F);
                bindTexture(blurBufferB.texture);
                uploadQuad(x, y, width, height);
                bindAttributes(program);
                GL11.glDrawElements(4, 6, 5125, 0L);
                unbindAttributes(program);
            } finally {
                GlState.pop(snapshot);
            }
        }
    }

    private static void setupRenderState() {
        GL11.glDisable(2929);
        GL11.glDisable(2884);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
    }

    private static void setMatrices(ShaderProgram program, float width, float height) {
        int projLoc = program.getUniformLocation("ProjMat");
        if (projLoc != -1) {
            new Matrix4f()
                    .ortho(0.0F, width, height, 0.0F, 1000.0F, 21000.0F)
                    .get(projectionBuffer);
            GL20.glUniformMatrix4fv(projLoc, false, projectionBuffer);
        }

        int mvLoc = program.getUniformLocation("ModelViewMat");
        if (mvLoc != -1) {
            GL20.glUniformMatrix4fv(mvLoc, false, MODEL_VIEW_IDENTITY);
        }
    }

    private static void uploadQuad(float x, float y, float width, float height) {
        float right = x + width;
        float bottom = y + height;
        quadVertices[0] = x;
        quadVertices[1] = y;
        quadVertices[2] = 0.0F;
        quadVertices[3] = 0.0F;
        quadVertices[4] = 1.0F;
        quadVertices[5] = x;
        quadVertices[6] = bottom;
        quadVertices[7] = 0.0F;
        quadVertices[8] = 0.0F;
        quadVertices[9] = 0.0F;
        quadVertices[10] = right;
        quadVertices[11] = bottom;
        quadVertices[12] = 0.0F;
        quadVertices[13] = 1.0F;
        quadVertices[14] = 0.0F;
        quadVertices[15] = right;
        quadVertices[16] = y;
        quadVertices[17] = 0.0F;
        quadVertices[18] = 1.0F;
        quadVertices[19] = 1.0F;
        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(34962, vbo);
        GL15.glBufferSubData(34962, 0L, quadVertices);
    }

    private static void bindAttributes(ShaderProgram program) {
        int posLoc = GL20.glGetAttribLocation(program.id(), "Position");
        int uvLoc = GL20.glGetAttribLocation(program.id(), "UV0");
        if (posLoc != -1) {
            GL20.glEnableVertexAttribArray(posLoc);
            GL20.glVertexAttribPointer(posLoc, 3, 5126, false, 20, 0L);
        }

        if (uvLoc != -1) {
            GL20.glEnableVertexAttribArray(uvLoc);
            GL20.glVertexAttribPointer(uvLoc, 2, 5126, false, 20, 12L);
        }
    }

    private static void unbindAttributes(ShaderProgram program) {
        int posLoc = GL20.glGetAttribLocation(program.id(), "Position");
        int uvLoc = GL20.glGetAttribLocation(program.id(), "UV0");
        if (posLoc != -1) {
            GL20.glDisableVertexAttribArray(posLoc);
        }

        if (uvLoc != -1) {
            GL20.glDisableVertexAttribArray(uvLoc);
        }

        GL30.glBindVertexArray(0);
        GL11.glBindTexture(3553, 0);
    }

    private static void bindTexture(int textureId) {
        GL13.glActiveTexture(33984);
        GL11.glBindTexture(3553, textureId);
    }

    private static void bindTarget(BlurRenderer.RenderTarget target) {
        GL30.glBindFramebuffer(36160, target.fbo);
        GL11.glViewport(0, 0, target.width, target.height);
    }

    private static void prepareKernel(float radius) {
        int strengthBits = Float.floatToIntBits(radius);
        if (preparedKernelStrengthBits != strengthBits) {
            preparedKernelStrengthBits = strengthBits;

            for (int i = 0; i < 6; i++) {
                pairWeights[i] = 0.0F;
                pairOffsets[i] = 0.0F;
            }

            int kernelRadius = Math.min(12, Math.max(1, (int) Math.floor(radius + 0.01F)));
            float sigma = Math.max(radius * 0.5F, 1.0F);
            float[] discreteWeights = new float[kernelRadius + 1];
            float totalWeight = 0.0F;

            for (int offset = 0; offset <= kernelRadius; offset++) {
                float weight = gaussian(offset, sigma);
                discreteWeights[offset] = weight;
                totalWeight += offset == 0 ? weight : weight * 2.0F;
            }

            if (totalWeight <= 0.0F) {
                centerWeight = 1.0F;
                pairCount = 0;
            } else {
                for (int offset = 0; offset <= kernelRadius; offset++) {
                    discreteWeights[offset] /= totalWeight;
                }

                centerWeight = discreteWeights[0];
                pairCount = 0;
                int offset = 1;

                while (offset <= kernelRadius && pairCount < 6) {
                    float firstWeight = discreteWeights[offset];
                    if (offset == kernelRadius) {
                        pairWeights[pairCount] = firstWeight;
                        pairOffsets[pairCount] = offset;
                        pairCount++;
                        offset++;
                    } else {
                        float secondWeight = discreteWeights[offset + 1];
                        float combinedWeight = firstWeight + secondWeight;
                        float combinedOffset =
                                combinedWeight > 0.0F
                                        ? (offset * firstWeight + (offset + 1) * secondWeight)
                                                / combinedWeight
                                        : offset;
                        pairWeights[pairCount] = combinedWeight;
                        pairOffsets[pairCount] = combinedOffset;
                        pairCount++;
                        offset += 2;
                    }
                }
            }
        }
    }

    private static float gaussian(float x, float sigma) {
        return (float) Math.exp(-(x * x) / (2.0F * sigma * sigma));
    }

    private static long getFrameStamp() {
        return Diadlo.getRenderFrameId();
    }

    private static int extractMainFramebufferTexture() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.getFramebuffer() != null) {
            try {
                if (client.getFramebuffer().getColorAttachment() instanceof GlTexture glTexture) {
                    return glTexture.getGlId();
                }
            } catch (Exception var3) {
            }

            return 0;
        } else {
            return 0;
        }
    }

    private static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }

    private static int clamp(int value, int min, int max) {
        return value < min ? min : Math.min(value, max);
    }

    @Environment(EnvType.CLIENT)
    public static final class Corner {
        private static final Map<String, BlurRenderer.Corner> CACHE = new HashMap<>();
        private static final float ROUND_POWER = 2.0F;
        private static final float DEFAULT_SQUIRCLE_POWER = 4.0F;
        private static final float MIN_SQUIRCLE_POWER = 1.0F;
        private final float lb;
        private final float lt;
        private final float rb;
        private final float rt;
        private final int shapeMode;
        private final float shapePower;

        private Corner(float lb, float lt, float rb, float rt, int shapeMode, float shapePower) {
            this.lb = lb;
            this.lt = lt;
            this.rb = rb;
            this.rt = rt;
            this.shapeMode = shapeMode;
            this.shapePower = shapePower;
        }

        public static BlurRenderer.Corner zero() {
            return of(0.0F);
        }

        public static BlurRenderer.Corner of(float round) {
            return of(round, round, round, round);
        }

        public static BlurRenderer.Corner of(float lb, float lt, float rb, float rt) {
            return get(lb, lt, rb, rt, 0, 2.0F);
        }

        public static BlurRenderer.Corner squircle(float round) {
            return squircle(round, 4.0F);
        }

        public static BlurRenderer.Corner squircle(float round, float squirclePower) {
            return squircle(round, round, round, round, squirclePower);
        }

        public static BlurRenderer.Corner squircle(
                float lb, float lt, float rb, float rt, float squirclePower) {
            return get(lb, lt, rb, rt, 1, Math.max(1.0F, squirclePower));
        }

        public static BlurRenderer.Corner of(BlurRenderer.Corner corner) {
            return corner == null
                    ? zero()
                    : get(
                            corner.lb,
                            corner.lt,
                            corner.rb,
                            corner.rt,
                            corner.shapeMode,
                            corner.shapePower);
        }

        private static BlurRenderer.Corner get(
                float lb, float lt, float rb, float rt, int shapeMode, float shapePower) {
            String key = lb + "_" + lt + "_" + rb + "_" + rt + "_" + shapeMode + "_" + shapePower;
            BlurRenderer.Corner corner = CACHE.get(key);
            if (corner != null) {
                return corner;
            } else {
                corner = new BlurRenderer.Corner(lb, lt, rb, rt, shapeMode, shapePower);
                CACHE.put(key, corner);
                return corner;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class RenderTarget {
        private int fbo;
        private int texture;
        private int width;
        private int height;

        private void ensure(int width, int height) {
            if (width > 0 && height > 0) {
                if (this.fbo == 0) {
                    this.fbo = GL30.glGenFramebuffers();
                }

                if (this.texture == 0) {
                    this.texture = GL11.glGenTextures();
                }

                this.width = width;
                this.height = height;
                GL11.glBindTexture(3553, this.texture);
                GL11.glTexParameteri(3553, 10241, 9729);
                GL11.glTexParameteri(3553, 10240, 9729);
                GL11.glTexParameteri(3553, 10242, 33071);
                GL11.glTexParameteri(3553, 10243, 33071);
                GL11.glTexImage2D(3553, 0, 32856, width, height, 0, 6408, 5121, 0L);
                GL30.glBindFramebuffer(36160, this.fbo);
                GL30.glFramebufferTexture2D(36160, 36064, 3553, this.texture, 0);
                GL30.glBindFramebuffer(36160, 0);
                GL11.glBindTexture(3553, 0);
            }
        }
    }
}
