package diadlo.mixin;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.ProjectionMatrix3;

import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.engine.core.EventManager;
import diadlo.engine.core.IEvent;
import diadlo.engine.event.RatioEvent;
import diadlo.module.impl.visuals.AspectRatio;

import java.nio.ByteBuffer;

@Environment(EnvType.CLIENT)
@Mixin(ProjectionMatrix3.class)
public abstract class ProjectionMatrix3Mixin {
    @Shadow private float nearZ;
    @Shadow private float farZ;
    @Shadow private GpuBuffer buffer;
    @Shadow private GpuBufferSlice slice;
    @Shadow private int width;
    @Shadow private int height;
    @Shadow private float fov;
    @Unique private float diadlo$lastRatio = -1.0F;

    @Inject(
            method = "set(IIF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$onSet(
            int width, int height, float fov, CallbackInfoReturnable<GpuBufferSlice> cir) {
        float currentRatio = -1.0F;
        RatioEvent event = new RatioEvent(-1.0F);
        EventManager.a((IEvent) event);
        if (event.b() > 0.0F) {
            currentRatio = event.b();
        }

        if (currentRatio <= 0.0F) {
            AspectRatio ar = AspectRatio.getInstance();
            if (ar != null && ar.enable) {
                currentRatio = ar.getRatio();
            }
        }

        boolean ratioChanged = Math.abs(currentRatio - this.diadlo$lastRatio) > 1.0E-4F;
        boolean standardChanged = this.width != width || this.height != height || this.fov != fov;
        if (!ratioChanged && !standardChanged) {
            cir.setReturnValue(this.slice);
        } else {
            this.diadlo$lastRatio = currentRatio;
            this.width = width;
            this.height = height;
            this.fov = fov;
            float effectiveRatio = currentRatio > 0.0F ? currentRatio : (float) width / height;
            Matrix4f matrix4f = new Matrix4f();
            matrix4f.perspective(
                    fov * (float) (Math.PI / 180.0), effectiveRatio, this.nearZ, this.farZ);
            MemoryStack memoryStack = MemoryStack.stackPush();

            try {
                Std140Builder std140Builder =
                        Std140Builder.onStack(memoryStack, RenderSystem.PROJECTION_MATRIX_UBO_SIZE);
                std140Builder.putMat4f(matrix4f);
                ByteBuffer byteBuffer = std140Builder.get();
                RenderSystem.getDevice()
                        .createCommandEncoder()
                        .writeToBuffer(this.buffer.slice(), byteBuffer);
            } catch (Throwable var151) {
                if (memoryStack != null) {
                    try {
                        memoryStack.close();
                    } catch (Throwable var141) {
                        var151.addSuppressed(var141);
                    }
                }

                throw var151;
            }

            if (memoryStack != null) {
                memoryStack.close();
            }

            cir.setReturnValue(this.slice);
        }
    }
}
