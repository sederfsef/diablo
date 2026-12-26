package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.Diadlo;
import diadlo.engine.core.Delta;
import diadlo.engine.core.GlobalEvent;
import diadlo.engine.core.IEvent;
import diadlo.event.EventManager;
import diadlo.module.impl.player.MineHelper;
import diadlo.event.impl.EventBlockDamage;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.lifecycle.ClientTickEvent;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.MainScreen;
import diadlo.ui.MainScreenHelper;
import diadlo.utils.debug.FreezeWatchdog;

import java.util.Random;
import java.util.concurrent.CompletableFuture;

@Environment(EnvType.CLIENT)
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow private static int currentFps;
    @Shadow @Nullable public HitResult crosshairTarget;
    @Shadow @Nullable public ClientWorld world;
    @Unique private static int diadlo$cachedDisplayFps = 0;
    @Unique private static long diadlo$lastFpsUpdateTime = 0L;
    @Unique private static int diadlo$lastRawFps = 0;
    @Unique private static final Random diadlo$fpsRandom = new Random();

    @Inject(method = "getWindowTitle()Ljava/lang/String;", at = @At("HEAD"), cancellable = true)
    private void diadlo$brandedWindowTitle(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue("Diadlo client 1.21.11");
    }

    @Inject(method = "<init>(Lnet/minecraft/client/RunArgs;)V", at = @At("TAIL"))
    private void diadlo$init(CallbackInfo ci) {
        new Diadlo().onInitializeClient();
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void publishClientTick(CallbackInfo ci) {
        FreezeWatchdog.beat("tick");
        if (Diadlo.isModInitialized()) {
            MinecraftClient client = (MinecraftClient) (Object) this;
            if (!client.isPaused()) {
                ClientPlayerEntity player = client.player;
                ClientWorld world = client.world;
                if (player != null && world != null) {
                    EventManager.call(new ClientTickEvent(client));
                    if (Delta.h() != null && Delta.h().d() != null) {
                        diadlo.engine.core.EventManager.a((IEvent) (new GlobalEvent()));
                    }
                }
            }
        }
    }

    @Inject(method = "joinWorld(Lnet/minecraft/client/world/ClientWorld;)V", at = @At("TAIL"))
    public void loadWorld(CallbackInfo ci) {
        try {
            MainScreen.stopMenuMusic();
        } catch (Throwable var3) {
        }

        EventManager.call(new EventChangeWorld());
        this.diadlo$prewarmFonts();
    }

    private void diadlo$prewarmFonts() {
        try {
            MinecraftClient mc = (MinecraftClient) (Object) this;
            if (mc.textRenderer != null) {
                mc.textRenderer.getWidth("0123456789%+-.,:/ []()<>{}$#@!*&^~`'\"\\|;?_");
            }
        } catch (Throwable var2) {
        }
    }

    @Inject(
            method = "setScreen(Lnet/minecraft/client/gui/screen/Screen;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            expect = 0)
    private void diadlo$redirectTitleScreen(Screen screen, CallbackInfo ci) {
        this.diadlo$prewarmFonts();
        if (screen instanceof TitleScreen) {
            if (MainScreenHelper.bypassOnce) {
                MainScreenHelper.bypassOnce = false;
            } else {
                MinecraftClient mc = (MinecraftClient) (Object) this;
                ci.cancel();
                mc.setScreen(new MainScreen());
            }
        }
    }

    @Inject(method = "setScreen(Lnet/minecraft/client/gui/screen/Screen;)V", at = @At("TAIL"))
    private void diadlo$restoreMainMenu(Screen requested, CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        // Vanilla can create its own title screen while closing a world or submenu.
        // Redirect the final screen too, after vanilla has resolved a null request.
        if (Diadlo.isModInitialized() && client.world == null
                && client.currentScreen instanceof TitleScreen) {
            client.setScreen(new MainScreen());
        }
        if (client.currentScreen != null && client.getWindow() != null) {
            // Keep Minecraft's cursor-lock state in sync with the native window.
            if (client.mouse != null && client.mouse.isCursorLocked()) {
                client.mouse.unlockCursor();
            }
            long handle = client.getWindow().getHandle();
            if (GLFW.glfwGetInputMode(handle, GLFW.GLFW_CURSOR) != GLFW.GLFW_CURSOR_NORMAL) {
                GLFW.glfwSetInputMode(handle, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
            }
            GLFW.glfwSetCursor(handle, 0L);
        }
    }

    @Inject(method = "onResolutionChanged()V", at = @At("TAIL"))
    private void diadlo$onResolutionChanged(CallbackInfo ci) {
        if (Diadlo.isModInitialized()) {
            try {
                Renderer2D.clearImageTextureCache();
            } catch (Exception var3) {
            }
        }
    }

    @Inject(method = "reloadResources()Ljava/util/concurrent/CompletableFuture;", at = @At("HEAD"))
    private void diadlo$onReloadResources(CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        if (Diadlo.isModInitialized()) {
            try {
                Renderer2D.clearImageTextureCache();
            } catch (Exception var3) {
            }
        }
    }

    @Redirect(method = "handleBlockBreaking(Z)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;cancelBlockBreaking()V"))
    private void diadlo$preserveMineHelperProgress(ClientPlayerInteractionManager manager, boolean attackPressed) {
        MineHelper helper = Diadlo.get != null && Diadlo.get.manager != null ? Diadlo.get.manager.get(MineHelper.class) : null;
        if (attackPressed || helper == null || !helper.isAutomaticBreaking()) manager.cancelBlockBreaking();
    }

    @Inject(
            method = "handleBlockBreaking(Z)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/network/ClientPlayerInteractionManager;updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z",
                            shift = Shift.BEFORE))
    private void onBlockBreakingStart(boolean isAttackPressed, CallbackInfo ci) {
        if (this.crosshairTarget instanceof BlockHitResult bhr && this.world != null) {
            BlockPos pos = bhr.getBlockPos();
            EventManager.call(
                    new EventBlockDamage(
                            this.world.getBlockState(pos), pos, EventBlockDamage.State.START));
        }
    }

    @Inject(
            method = "handleBlockBreaking(Z)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/network/ClientPlayerInteractionManager;updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z",
                            shift = Shift.AFTER))
    private void onBlockBreakingStop(boolean isAttackPressed, CallbackInfo ci) {
        if (this.crosshairTarget instanceof BlockHitResult bhr && this.world != null) {
            BlockPos pos = bhr.getBlockPos();
            EventManager.call(
                    new EventBlockDamage(
                            this.world.getBlockState(pos), pos, EventBlockDamage.State.STOP));
        }
    }

    @Inject(
            method = "doAttack()Z",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/network/ClientPlayerInteractionManager;attackBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z",
                            shift = Shift.BEFORE))
    private void onDoAttackStart(CallbackInfoReturnable<Boolean> cir) {
        if (this.crosshairTarget instanceof BlockHitResult bhr && this.world != null) {
            BlockPos pos = bhr.getBlockPos();
            EventManager.call(
                    new EventBlockDamage(
                            this.world.getBlockState(pos), pos, EventBlockDamage.State.START));
        }
    }

    @Inject(
            method = "doAttack()Z",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/network/ClientPlayerInteractionManager;attackBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z",
                            shift = Shift.AFTER))
    private void onDoAttackStop(CallbackInfoReturnable<Boolean> cir) {
        if (this.crosshairTarget instanceof BlockHitResult bhr && this.world != null) {
            BlockPos pos = bhr.getBlockPos();
            EventManager.call(
                    new EventBlockDamage(
                            this.world.getBlockState(pos), pos, EventBlockDamage.State.STOP));
        }
    }
}
