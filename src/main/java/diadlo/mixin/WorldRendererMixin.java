package diadlo.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.DynamicUniforms.ChunkSectionsValue;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.chunk.ChunkBuilder.BuiltChunk;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.memory.ObjectAllocator;

import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.event.EventManager;
import diadlo.event.render.EventRender3D;
import diadlo.event.render.WorldRenderEvent;
import diadlo.module.impl.visuals.Animations;
import diadlo.module.impl.visuals.BlockOverlay;
import diadlo.renderengine.EntityFramebufferCaptureManager;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.render.RainRenderer;
import diadlo.renderengine.render.WetWorldRenderer;
import diadlo.utils.other.Mathf;

import java.util.List;

@Environment(EnvType.CLIENT)
@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
    @ModifyVariable(
            method =
                    "render(Lnet/minecraft/client/util/memory/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private boolean suppressVanillaBlockOutline(boolean renderBlockOutline) {
        BlockOverlay overlay = BlockOverlay.getInstance();
        return overlay != null && overlay.enable ? false : renderBlockOutline;
    }

    @Inject(
            method =
                    "render(Lnet/minecraft/client/util/memory/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
            at = @At("RETURN"))
    private void publishWorldRenderEvent(
            ObjectAllocator allocator,
            RenderTickCounter tickCounter,
            boolean renderBlockOutline,
            Camera camera,
            Matrix4f positionMatrix,
            Matrix4f basicProjectionMatrix,
            Matrix4f projectionMatrix,
            GpuBufferSlice fog,
            Vector4f fogColor,
            boolean shouldRenderSky,
            CallbackInfo ci) {
        MatrixStack stack = new MatrixStack();
        Matrix4f basePositionMatrix = new Matrix4f(positionMatrix);
        stack.multiplyPositionMatrix(new Matrix4f(basePositionMatrix));
        Mathf.lastProjMat.set(basicProjectionMatrix);
        Mathf.lastModMat.identity();
        Mathf.lastWorldSpaceMatrix.set(positionMatrix);
        if (camera != null) {
            try {
                WetWorldRenderer.getInstance()
                        .render(
                                camera,
                                positionMatrix,
                                projectionMatrix,
                                tickCounter.getTickProgress(true));
                RainRenderer.getInstance()
                        .render(
                                camera,
                                positionMatrix,
                                projectionMatrix,
                                tickCounter.getTickProgress(true));
            } catch (Throwable var44) {
                var44.printStackTrace();
            }
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            GameRenderer gameRenderer = client.gameRenderer;
            if (gameRenderer != null && camera != null) {
                GlState.Snapshot snapshot = GlState.push();
                diadlo.utils.render.world.WorldRenderer worldRenderer = null;

                try {
                    worldRenderer =
                            diadlo.utils.render.world.WorldRenderer.begin(
                                    client, tickCounter, camera, positionMatrix, projectionMatrix);
                    float frameDepth = worldRenderer.tickDelta();

                    try {
                        EventManager.call(
                                new WorldRenderEvent(
                                        client, gameRenderer, worldRenderer, frameDepth));
                    } finally {
                        if (worldRenderer != null) {
                            try {
                                worldRenderer.flush();
                            } finally {
                                worldRenderer.close();
                            }
                        }
                    }
                } finally {
                    GlState.pop(snapshot);
                }
            }
        }

        EventManager.call(
                new EventRender3D(
                        stack, tickCounter.getTickProgress(true), basicProjectionMatrix, camera));
        EntityFramebufferCaptureManager.getInstance().endFrame();
    }

    @WrapOperation(
            method =
                    "renderBlockLayers(Lorg/joml/Matrix4fc;DDD)Lnet/minecraft/client/render/SectionRenderState;",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
                            ordinal = 0),
            require = 0)
    private boolean onAddChunkSection(
            List instance,
            Object element,
            Operation<Boolean> original,
            @Local BuiltChunk builtChunk) {
        if (element instanceof ChunkSectionsValue val) {
            Animations anim = Animations.getInstance();
            if (anim != null && anim.isChunkAnimationEnabled()) {
                val = anim.animateChunk(val, builtChunk);
            }

            return original.call(instance, val);
        } else {
            return original.call(instance, element);
        }
    }
}
