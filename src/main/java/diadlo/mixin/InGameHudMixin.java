package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.Diadlo;
import diadlo.engine.core.Delta;
import diadlo.engine.core.IEvent;
import diadlo.engine.event.DrawEvent;
import diadlo.event.EventManager;
import diadlo.event.render.EventScreen;
import diadlo.event.render.EventScreenPre;
import diadlo.module.impl.misc.ItemHelper;
import diadlo.module.impl.visuals.NoRender;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.Interface.elements.impl.SaturationBarRender;
import diadlo.ui.Interface.elements.impl.WatermarkRender;
import diadlo.ui.NeuroScreen;
import diadlo.ui.TestScreen;
import diadlo.utils.render.animation.util.AnimationSystem;
import diadlo.utils.render.text.FontRegistry;

@Environment(EnvType.CLIENT)
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Unique private static int diadlo$cachedFbo = 0;

    @Inject(
            method =
                    "renderVignetteOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$onRenderVignette(CallbackInfo ci) {
        NoRender nr = Diadlo.get.manager.get(NoRender.class);
        if (nr != null && nr.enable && NoRender.elements.get("Виньетка")) {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "renderStatusEffectOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$onRenderStatusEffectOverlay(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(
            method = "renderNauseaOverlay(Lnet/minecraft/client/gui/DrawContext;F)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$onRenderNausea(CallbackInfo ci) {
        NoRender nr = Diadlo.get.manager.get(NoRender.class);
        if (nr != null && nr.enable && NoRender.elements.get("Тошнота")) {
            ci.cancel();
        }
    }

    @Inject(
            method = "renderPortalOverlay(Lnet/minecraft/client/gui/DrawContext;F)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$onRenderPortal(CallbackInfo ci) {
        NoRender nr = Diadlo.get.manager.get(NoRender.class);
        if (nr != null && nr.enable && NoRender.elements.get("Портал на экране")) {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "renderFood(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/entity/player/PlayerEntity;II)V",
            at = @At("TAIL"))
    private void diadlo$renderSaturationBar(
            DrawContext context, PlayerEntity player, int top, int right, CallbackInfo ci) {
        SaturationBarRender.render(context, player, top, right);
    }

    @Inject(
            method =
                    "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onPreRenderHud(
            DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null
                || !(client.currentScreen instanceof TestScreen)
                        && !(client.currentScreen instanceof NeuroScreen)) {
            if (Diadlo.isModInitialized()) {
                if (client != null && client.getOverlay() != null) {
                    return;
                }

                if (client != null
                        && client.player != null
                        && client.world != null
                        && client.getWindow() != null) {
                    int width = client.getWindow().getFramebufferWidth();
                    int height = client.getWindow().getFramebufferHeight();
                    if (width > 0 && height > 0) {
                        GlState.Snapshot snapshot = GlState.push();
                        Framebuffer mainFramebuffer = client.getFramebuffer();
                        int tempFbo = 0;
                        if (mainFramebuffer != null) {
                            if (mainFramebuffer.getColorAttachment() instanceof GlTexture glColor) {
                                int mainFramebufferTextureId = glColor.getGlId();
                                if (diadlo$cachedFbo == 0) {
                                    diadlo$cachedFbo = GL30.glGenFramebuffers();
                                }

                                tempFbo = diadlo$cachedFbo;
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
                                    EventManager.call(
                                            new EventScreenPre(
                                                    client,
                                                    renderer,
                                                    FontRegistry.SF_MEDIUM,
                                                    width,
                                                    height,
                                                    context));
                                } finally {
                                    renderer.end();
                                }
                            }
                        } catch (Exception var22) {
                            System.err.println(
                                    "[Diadlo client] Pre-HUD render error: " + var22.getMessage());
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
        } else {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
            at = @At("RETURN"))
    private void onRenderHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (Diadlo.isModInitialized()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.getOverlay() != null) {
                return;
            }

            if (client != null
                    && client.player != null
                    && client.world != null
                    && client.getWindow() != null) {
                int width = client.getWindow().getFramebufferWidth();
                int height = client.getWindow().getFramebufferHeight();
                if (width > 0 && height > 0) {
                    GlState.Snapshot snapshot = GlState.push();
                    Framebuffer mainFramebuffer = client.getFramebuffer();
                    int tempFbo = 0;
                    if (mainFramebuffer != null) {
                        if (mainFramebuffer.getColorAttachment() instanceof GlTexture glColor) {
                            int mainFramebufferTextureId = glColor.getGlId();
                            if (diadlo$cachedFbo == 0) {
                                diadlo$cachedFbo = GL30.glGenFramebuffers();
                            }

                            tempFbo = diadlo$cachedFbo;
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
                            AnimationSystem.getInstance().tick();
                            renderer.begin(width, height);

                            try {
                                EventManager.call(
                                        new EventScreen(
                                                client,
                                                renderer,
                                                FontRegistry.SF_MEDIUM,
                                                width,
                                                height,
                                                context));
                                if (Delta.h() != null
                                        && Delta.h().d() != null
                                        && Delta.h().d().i() != null) {
                                    diadlo.engine.core.EventManager.a(
                                            (IEvent)
                                                    (new DrawEvent(
                                                            context,
                                                            tickCounter.getTickProgress(false),
                                                            DrawEvent.a.D2D)));
                                }

                                WatermarkRender.renderPinned(
                                        new EventScreen(
                                                client,
                                                renderer,
                                                FontRegistry.SF_MEDIUM,
                                                width,
                                                height,
                                                context));
                            } finally {
                                renderer.end();
                            }
                        }
                    } catch (Exception var22) {
                        System.err.println("[Diadlo client] HUD render error: " + var22.getMessage());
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

    @Inject(
            method =
                    "renderHotbarItem(Lnet/minecraft/client/gui/DrawContext;IILnet/minecraft/client/render/RenderTickCounter;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/item/ItemStack;I)V",
            at = @At("HEAD"))
    private void onRenderHotbarItem(
            DrawContext context,
            int x,
            int y,
            RenderTickCounter tickCounter,
            PlayerEntity player,
            ItemStack stack,
            int seed,
            CallbackInfo ci) {
        if (Diadlo.isModInitialized()) {
            ItemHelper helper = ItemHelper.getInstance();
            if (helper != null && helper.isEnable() && stack != null && !stack.isEmpty()) {
                helper.renderHighlight(context, stack, x, y);
            }
        }
    }
}
