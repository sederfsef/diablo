package diadlo.mixin;

import net.minecraft.client.render.chunk.AbstractChunkRenderData;
import net.minecraft.client.render.chunk.ChunkBuilder.BuiltChunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.module.impl.visuals.IBuiltChunkAnimation;

@Mixin(BuiltChunk.class)
public class BuiltChunkMixin implements IBuiltChunkAnimation {
    @Unique private long diadlo$compileTime = -1L;

    @Inject(method = "clear()V", at = @At("HEAD"), require = 0)
    private void onClear(CallbackInfo ci) {
        this.diadlo$compileTime = -1L;
    }

    @Inject(method = "scheduleRebuild(Z)V", at = @At("RETURN"), require = 0)
    private void onScheduleRebuild(CallbackInfo ci) {
        this.diadlo$compileTime = System.currentTimeMillis();
    }

    @Inject(
            method =
                    "setCurrentRenderData(Lnet/minecraft/client/render/chunk/AbstractChunkRenderData;)V",
            at = @At("RETURN"),
            require = 0)
    private void onSetCurrentRenderData(AbstractChunkRenderData data, CallbackInfo ci) {
        this.diadlo$compileTime = System.currentTimeMillis();
    }

    @Override
    public long diadlo_getCompileTime() {
        return this.diadlo$compileTime;
    }

    @Override
    public void diadlo_setCompileTime(long time) {
        this.diadlo$compileTime = time;
    }
}
