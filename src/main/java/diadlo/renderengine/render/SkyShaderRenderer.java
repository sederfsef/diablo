package diadlo.renderengine.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;

@Environment(EnvType.CLIENT)
public final class SkyShaderRenderer {
    public static final String[] SHADER_NAMES =
            new String[] {
                "sky_cosmos",
                "sky_summer",
                "sky_clouds",
                "sky_sunset",
                "sky_aurora",
                "sky_galaxy",
                "sky_dawn",
                "sky_storm",
                "sky_nebula",
                "sky_neon",
                "sky_meteor",
                "sky_inferno",
                "sky_psychedelic",
                "sky_rainbow",
                "sky_moon",
                "sky_eclipse",
                "sky_twilight",
                "sky_crystal",
                "sky_ocean",
                "sky_volcano",
                "sky_winter",
                "sky_lava",
                "sky_prism",
                "sky_matrix",
                "sky_starfall",
                "sky_pastel",
                "sky_glacier",
                "sky_plasma",
                "sky_sakura",
                "sky_void",
                "sky_spectrum",
                "sky_bloodmoon",
                "sky_emerald",
                "sky_halloween"
            };
    public static final String[] MODE_NAMES =
            new String[] {
                "Космос",
                "Лето",
                "Облака",
                "Закат",
                "Сияние",
                "Галактика",
                "Рассвет",
                "Гроза",
                "Туманность",
                "Неон",
                "Метеоры",
                "Инферно",
                "Психоделика",
                "Радуга",
                "Луна",
                "Затмение",
                "Сумерки",
                "Кристалл",
                "Океан",
                "Вулкан",
                "Зима",
                "Лава",
                "Призма",
                "Матрица",
                "Звездопад",
                "Пастель",
                "Ледник",
                "Плазма",
                "Сакура",
                "Бездна",
                "Спектр",
                "Кровавая луна",
                "Изумруд",
                "Хеллоуин"
            };
    private static final Identifier SKY_VSH = Identifier.of("diadlo", "core/sky/sky_fullscreen");
    private static final BlendFunction REPLACE_BLEND =
            new BlendFunction(SourceFactor.ONE, DestFactor.ZERO, SourceFactor.ONE, DestFactor.ZERO);
    private static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
    private static final int SKY_UBO_SIZE = 48;
    private final Map<String, RenderPipeline> skyPipelines = new HashMap<>();
    private GpuBuffer skyUbo;
    private GpuBuffer dummyVertexBuffer;
    private ByteBuffer skyData;
    private boolean initialized = false;
    private final long startTime = System.currentTimeMillis();
    private static SkyShaderRenderer instance;

    public static SkyShaderRenderer getInstance() {
        if (instance == null) {
            instance = new SkyShaderRenderer();
        }

        return instance;
    }

    private void ensureInitialized() {
        if (!this.initialized) {
            this.skyData = MemoryUtil.memAlloc(48);
            ByteBuffer dummy = MemoryUtil.memAlloc(4);
            dummy.putInt(0);
            dummy.flip();
            this.dummyVertexBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:sky_dummy_vertex", 32, dummy);
            MemoryUtil.memFree(dummy);
            this.skyUbo = RenderSystem.getDevice().createBuffer(() -> "diadlo:sky_ubo", 136, 48L);
            this.initialized = true;
        }
    }

    private RenderPipeline getSkyPipeline(String shaderName) {
        RenderPipeline p = this.skyPipelines.get(shaderName);
        if (p != null) {
            return p;
        } else {
            try {
                Identifier fsh = Identifier.of("diadlo", "core/sky/" + shaderName);
                p =
                        RenderPipelines.register(
                                RenderPipeline.builder(
                                                new Snippet[] {
                                                    RenderPipelines
                                                            .TRANSFORMS_AND_PROJECTION_SNIPPET
                                                })
                                        .withLocation(
                                                Identifier.of("diadlo", "pipeline/" + shaderName))
                                        .withVertexShader(SKY_VSH)
                                        .withFragmentShader(fsh)
                                        .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                                        .withUniform("SkyData", UniformType.UNIFORM_BUFFER)
                                        .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                                        .withDepthWrite(false)
                                        .withBlend(REPLACE_BLEND)
                                        .withCull(false)
                                        .build());
                this.skyPipelines.put(shaderName, p);
                return p;
            } catch (Exception var4) {
                System.err.println(
                        "[Diadlo client] Sky pipeline register failed ("
                                + shaderName
                                + "): "
                                + var4.getMessage());
                this.skyPipelines.put(shaderName, null);
                return null;
            }
        }
    }

    public String modeToShaderName(String mode) {
        if (!"Хеллоин".equalsIgnoreCase(mode)
                && !"Хеллоуин".equalsIgnoreCase(mode)
                && !"Halloween".equalsIgnoreCase(mode)) {
            for (int i = 0; i < MODE_NAMES.length; i++) {
                if (MODE_NAMES[i].equalsIgnoreCase(mode)) {
                    return SHADER_NAMES[i];
                }
            }

            return SHADER_NAMES[0];
        } else {
            return "sky_halloween";
        }
    }

    public void render(
            String mode,
            Camera camera,
            float speed,
            float intensity,
            boolean fogEnabled,
            int fogColorRgb,
            float fogBlend) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null && mc.world != null && camera != null) {
            Framebuffer mainFb = mc.getFramebuffer();
            if (mainFb != null && mainFb.getColorAttachment() != null) {
                int w = mainFb.textureWidth;
                int h = mainFb.textureHeight;
                if (w > 0 && h > 0) {
                    this.ensureInitialized();
                    RenderPipeline skyPipeline = this.getSkyPipeline(this.modeToShaderName(mode));
                    if (skyPipeline != null) {
                        float time =
                                (float) (System.currentTimeMillis() - this.startTime)
                                        / 1000.0F
                                        * speed;
                        float camYaw = camera.getYaw();
                        float camPitch = camera.getPitch();
                        float fov = ((Integer) mc.options.getFov().getValue()).floatValue();
                        float fr = (fogColorRgb >> 16 & 0xFF) / 255.0F;
                        float fg = (fogColorRgb >> 8 & 0xFF) / 255.0F;
                        float fb = (fogColorRgb & 0xFF) / 255.0F;
                        this.skyData.clear();
                        this.skyData.putFloat(w).putFloat(h).putFloat(time).putFloat(intensity);
                        this.skyData
                                .putFloat(camYaw)
                                .putFloat(camPitch)
                                .putFloat(fov)
                                .putFloat(0.0F);
                        this.skyData
                                .putFloat(fr)
                                .putFloat(fg)
                                .putFloat(fb)
                                .putFloat(fogEnabled ? fogBlend : 0.0F);
                        this.skyData.flip();
                        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
                        encoder.writeToBuffer(this.skyUbo.slice(), this.skyData);
                        GpuBufferSlice dyn =
                                RenderSystem.getDynamicUniforms()
                                        .write(
                                                RenderSystem.getModelViewMatrix(),
                                                COLOR_MODULATOR,
                                                MODEL_OFFSET,
                                                TEXTURE_MATRIX);
                        RenderPass pass =
                                encoder.createRenderPass(
                                        () -> "diadlo:sky_render",
                                        mainFb.getColorAttachmentView(),
                                        OptionalInt.empty());

                        try {
                            pass.setPipeline(skyPipeline);
                            pass.setVertexBuffer(0, this.dummyVertexBuffer);
                            RenderSystem.bindDefaultUniforms(pass);
                            pass.setUniform("DynamicTransforms", dyn);
                            pass.setUniform("SkyData", this.skyUbo);
                            pass.draw(0, 6);
                        } catch (Throwable var26) {
                            if (pass != null) {
                                try {
                                    pass.close();
                                } catch (Throwable var25) {
                                    var26.addSuppressed(var25);
                                }
                            }

                            throw var26;
                        }

                        if (pass != null) {
                            pass.close();
                        }
                    }
                }
            }
        }
    }

    public void close() {
        if (this.skyUbo != null) {
            this.skyUbo.close();
            this.skyUbo = null;
        }

        if (this.dummyVertexBuffer != null) {
            this.dummyVertexBuffer.close();
            this.dummyVertexBuffer = null;
        }

        if (this.skyData != null) {
            MemoryUtil.memFree(this.skyData);
            this.skyData = null;
        }

        this.skyPipelines.clear();
        this.initialized = false;
    }
}
