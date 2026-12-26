package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.DynamicUniforms.ChunkSectionsValue;
import net.minecraft.client.render.chunk.ChunkBuilder.BuiltChunk;

import org.joml.Matrix4f;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.utils.render.math.animation.AnimationUtils;
import diadlo.utils.render.math.animation.anim.util.Easings;

import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicLong;

@IModule(
        name = "Animation",
        description = "Анимирует выбранные действия",
        category = Category.VISUALS)
@Environment(EnvType.CLIENT)
public class Animations extends Module {
    private static Animations INSTANCE;
    public MultiBooleanSetting mode = new MultiBooleanSetting("Анимации",
            new BooleanSetting("Чанки", true), new BooleanSetting("Чат", true),
            new BooleanSetting("Таб", true), new BooleanSetting("Инвентарь", true));
    public ModeSetting chunkanim =
            new ModeSetting("Анимация чанков", "Quart", "Quart", "Circ", "Sine", "Cubic")
                    .hidden(() -> true);
    public SliderSetting chunkSpeed =
            new SliderSetting("Скорость", 6.0, 2.0, 10.0, 1.0).hidden(() -> true);
    private final AnimationUtils inventoryOpenAnim =
            new AnimationUtils(0.5F, 12.0F, Easings.CUBIC_OUT);
    private final AnimationUtils playerListAnim =
            new AnimationUtils(0.0F, 12.0F, Easings.CUBIC_OUT);
    private final WeakHashMap<BuiltChunk, AtomicLong> renderChunkMap = new WeakHashMap<>();

    public Animations() {
        this.addSettings(this.mode);
        INSTANCE = this;
    }

    public static Animations getInstance() {
        return INSTANCE;
    }

    public boolean isPlayerListEnabled() {
        return this.enable && this.mode.get("Таб");
    }

    public boolean isInventoryEnabled() {
        return this.enable && this.mode.get("Инвентарь");
    }

    public boolean isCameraZoomEnabled() {
        return this.enable && this.mode.get("Приближение камеры");
    }

    public boolean isPerspectiveEnabled() {
        return this.enable && this.mode.get("Изменение перспективы");
    }

    public boolean isChunkAnimationEnabled() {
        return this.enable && this.mode.get("Чанки");
    }

    public AnimationUtils inventoryOpenAnim() {
        return this.inventoryOpenAnim;
    }

    public AnimationUtils playerListAnim() {
        return this.playerListAnim;
    }

    public WeakHashMap<BuiltChunk, AtomicLong> getRenderChunkMap() {
        return this.renderChunkMap;
    }

    public double applySelectedEasing(double t) {
        String modeName = this.chunkanim.get();
        if ("Circ".equalsIgnoreCase(modeName)) {
            return Easings.CIRC_OUT.ease(t);
        } else if ("Sine".equalsIgnoreCase(modeName)) {
            return Easings.SINE_OUT.ease(t);
        } else {
            return "Cubic".equalsIgnoreCase(modeName)
                    ? Easings.CUBIC_OUT.ease(t)
                    : Easings.QUART_OUT.ease(t);
        }
    }

    public ChunkSectionsValue animateChunk(ChunkSectionsValue val, BuiltChunk builtChunk) {
        if (builtChunk instanceof IBuiltChunkAnimation animChunk) {
            long compileTime = animChunk.diadlo_getCompileTime();
            if (compileTime == -1L) {
                compileTime = System.currentTimeMillis();
                animChunk.diadlo_setCompileTime(compileTime);
            }

            long diff = System.currentTimeMillis() - compileTime;
            double duration = Math.max(100.0, (11.0 - this.chunkSpeed.get()) * 100.0);
            if (diff <= duration && diff >= 0L) {
                double t = diff / duration;
                double easing = this.applySelectedEasing(t);
                float offsetY = (float) (-64.0 * (1.0 - easing));
                Matrix4f animatedMat = new Matrix4f(val.modelView()).translate(0.0F, offsetY, 0.0F);
                return new ChunkSectionsValue(
                        animatedMat,
                        val.x(),
                        val.y(),
                        val.z(),
                        val.visibility(),
                        val.textureAtlasWidth(),
                        val.textureAtlasHeight());
            } else {
                return val;
            }
        } else {
            return val;
        }
    }
}
