package diadlo.ui.wheel;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import org.joml.Matrix3x2fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import diadlo.Diadlo;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.other.Mathf;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.text.FontRegistry;

import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Predicate;

@Environment(EnvType.CLIENT)
public class WheelScreen extends Screen {
    private final Object owner;
    private final IntSupplier slotCount;
    private final IntFunction<ItemStack> stackForIndex;
    private final IntConsumer onSwap;
    private final BiConsumer<Integer, String> onSetSlot;
    private final IntConsumer onRemove;
    private long removeFlashUntilMs = 0L;
    private int removeFlashIndex = -1;
    private int pendingPickSlot = -1;
    private int lastHoverIndex = -1;
    private long lastVectorFrameTime = 0L;
    private final float[] hoverAnims = new float[16];
    private float nameAlphaAnim = 0.0F;
    private String lastHoveredName = "";
    private static final float OUTER_R = 92.0F;
    private static final float INNER_R = 54.0F;
    private Predicate<ItemStack> pickFilter = null;

    public void setPickFilter(Predicate<ItemStack> filter) {
        this.pickFilter = filter;
    }

    public WheelScreen(
            Object owner,
            IntSupplier slotCount,
            IntFunction<ItemStack> stackForIndex,
            IntConsumer onSwap,
            BiConsumer<Integer, String> onSetSlot,
            IntConsumer onRemove) {
        super(Text.literal("Diadlo · Предметы"));
        this.owner = owner;
        this.slotCount = slotCount;
        this.stackForIndex = stackForIndex;
        this.onSwap = onSwap;
        this.onSetSlot = onSetSlot;
        this.onRemove = onRemove;
    }

    public WheelScreen(
            IntSupplier slotCount,
            IntFunction<ItemStack> stackForIndex,
            IntConsumer onSwap,
            BiConsumer<Integer, String> onSetSlot,
            IntConsumer onRemove) {
        this(null, slotCount, stackForIndex, onSwap, onSetSlot, onRemove);
    }

    public boolean isOwner(Object possibleOwner) {
        return this.owner == null || this.owner == possibleOwner;
    }

    public Object getOwner() {
        return this.owner;
    }

    public boolean shouldPause() {
        return false;
    }

    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        int count = Math.max(1, this.slotCount.getAsInt());
        float cx = this.width / 2.0F;
        float cy = this.height / 2.0F;
        int hover = this.getHoverIndex((float) mouseX, (float) mouseY, cx, cy, 54.0F, 92.0F, count);
        if (hover == -1) {
            if (this.client != null) {
                this.client.setScreen(null);
            }

            return true;
        } else if (button == 1) {
            this.onRemove.accept(hover);
            this.removeFlashIndex = hover;
            this.removeFlashUntilMs = System.currentTimeMillis() + 250L;

            try {
                if (Diadlo.get != null && Diadlo.get.configManager != null) {
                    Diadlo.get.configManager.autoSave();
                }
            } catch (Throwable var13) {
            }

            return true;
        } else if (button != 0) {
            return super.mouseClicked(click, doubled);
        } else {
            ItemStack stack = this.stackForIndex.apply(hover);
            if (!stack.isEmpty() && !stack.isOf(Items.AIR)) {
                this.onSwap.accept(hover);
                if (this.client != null) {
                    this.client.setScreen(null);
                }
            } else {
                this.pendingPickSlot = hover;
                if (this.client != null) {
                    this.client.setScreen(new InventoryPickScreen(this, this.pickFilter));
                }
            }

            return true;
        }
    }

    public void onItemPicked(ItemStack picked) {
        if (this.pendingPickSlot != -1 && picked != null && !picked.isEmpty()) {
            String encoded = ItemStorageUtil.encode(picked);
            if (encoded != null && !encoded.isEmpty()) {
                this.onSetSlot.accept(this.pendingPickSlot, encoded);

                try {
                    if (Diadlo.get != null && Diadlo.get.configManager != null) {
                        Diadlo.get.configManager.autoSave();
                    }
                } catch (Throwable var4) {
                }
            }

            this.pendingPickSlot = -1;
            if (this.client != null) {
                this.client.setScreen(this);
            }
        }
    }

    public void renderWheelVector(Renderer2D renderer, int screenWidth, int screenHeight) {
        float guiScale = (float) Mathf.getScaleFactor();
        if (guiScale <= 0.01F) {
            guiScale = 1.0F;
        }

        int count = Math.max(1, this.slotCount.getAsInt());
        float cx = screenWidth / 2.0F;
        float cy = screenHeight / 2.0F;
        float outerR = 92.0F * guiScale;
        float innerR = 54.0F * guiScale;
        float thickness = outerR - innerR;
        float midR = (innerR + outerR) / 2.0F;
        float gapPx = 4.0F * guiScale;
        float sectorSpanDeg = 360.0F / count;
        float gapDeg = count <= 1 ? 0.0F : (float) (gapPx / ((Math.PI * 2) * midR) * 360.0);
        int baseColor = ColorUtil.getColor(24, 30, 43, 230);
        int hoverColor = ThemeEditor.getColor(ThemeSettings.LOGO);
        long now = System.currentTimeMillis();
        float deltaSec =
                this.lastVectorFrameTime > 0L
                        ? Math.min((float) (now - this.lastVectorFrameTime) / 1000.0F, 0.1F)
                        : 0.016F;
        this.lastVectorFrameTime = now;
        float lerpFactor = 1.0F - (float) Math.exp(-deltaSec * 16.0F);

        for (int i = 0; i < count; i++) {
            float target = i == this.lastHoverIndex ? 1.0F : 0.0F;
            if (i < this.hoverAnims.length) {
                this.hoverAnims[i] =
                        this.hoverAnims[i] + (target - this.hoverAnims[i]) * lerpFactor;
            }
        }

        for (int ix = 0; ix < count; ix++) {
            boolean isFlash =
                    ix == this.removeFlashIndex
                            && System.currentTimeMillis() <= this.removeFlashUntilMs;
            float anim = ix < this.hoverAnims.length ? this.hoverAnims[ix] : 0.0F;
            int color;
            if (isFlash) {
                color = ColorUtil.getColor(255, 70, 70, 220);
            } else {
                color = ColorUtil.getOverallColorFrom(baseColor, hoverColor, anim);
            }

            float curOuterR = outerR + anim * 3.5F * guiScale;
            float curThickness = thickness + anim * 2.0F * guiScale;
            float midAngleDeg = 270.0F + sectorSpanDeg * (ix + 0.5F);
            float midRad = (float) Math.toRadians(midAngleDeg);
            float shift = anim * 5.0F * guiScale;
            float secCx = cx + (float) Math.cos(midRad) * shift;
            float secCy = cy + (float) Math.sin(midRad) * shift;
            float startDeg = 270.0F + sectorSpanDeg * ix + gapDeg / 2.0F;
            float pct = (sectorSpanDeg - gapDeg) / 360.0F;
            renderer.circleOutline(secCx, secCy, curOuterR, startDeg, pct, color, curThickness);
            ItemStack stack = this.stackForIndex.apply(ix);
            if (stack == null || stack.isEmpty() || stack.isOf(Items.AIR)) {
                float secMidX = secCx + (float) Math.cos(midRad) * midR;
                float secMidY = secCy + (float) Math.sin(midRad) * midR;
                renderer.textCenter(
                        FontRegistry.SF_BOLD,
                        secMidX,
                        secMidY + 4.5F * guiScale,
                        16.0F * guiScale,
                        "+",
                        ColorUtil.getColor(255, 255, 255, 180));
            }
        }

        if (this.nameAlphaAnim > 0.01F
                && this.lastHoveredName != null
                && !this.lastHoveredName.isEmpty()) {
            int textColor = ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT);
            int drawColor = ColorUtil.applyOpacity(textColor, this.nameAlphaAnim);
            float textY = cy + outerR + 22.0F * guiScale;
            float fontSize = 16.0F * guiScale;
            renderer.textCenter(
                    FontRegistry.SF_BOLD, cx, textY, fontSize, this.lastHoveredName, drawColor);
        }
    }

    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        if (this.client != null) {
            RenderUtil.setCurrentDrawContext(context);
            RenderUtil.currentItemAlpha = 1.0F;
            int count = Math.max(1, this.slotCount.getAsInt());
            float cx = this.width / 2.0F;
            float cy = this.height / 2.0F;
            int hover = this.getHoverIndex(mouseX, mouseY, cx, cy, 54.0F, 92.0F, count);
            this.lastHoverIndex = hover;
            String hoveredName = "";
            if (hover >= 0 && hover < count) {
                ItemStack st = this.stackForIndex.apply(hover);
                if (st != null && !st.isEmpty() && !st.isOf(Items.AIR)) {
                    hoveredName = st.getName().getString();
                }
            }

            if (!hoveredName.isEmpty()) {
                this.lastHoveredName = hoveredName;
            }

            float targetAlpha = hover >= 0 && !hoveredName.isEmpty() ? 1.0F : 0.0F;
            this.nameAlphaAnim =
                    this.nameAlphaAnim
                            + (targetAlpha - this.nameAlphaAnim)
                                    * Math.min(deltaTicks * 14.0F, 1.0F);
            int fbW = this.client.getWindow().getFramebufferWidth();
            int fbH = this.client.getWindow().getFramebufferHeight();
            if (fbW > 0 && fbH > 0 && Diadlo.isModInitialized()) {
                GlState.Snapshot snapshot = GlState.push();
                Framebuffer mainFb = this.client.getFramebuffer();
                int tempFbo = 0;

                try {
                    if (mainFb != null
                            && mainFb.getColorAttachment() instanceof GlTexture glColor) {
                        tempFbo = GL30.glGenFramebuffers();
                        GL30.glBindFramebuffer(36160, tempFbo);
                        GL30.glFramebufferTexture2D(36160, 36064, 3553, glColor.getGlId(), 0);
                        GL11.glDrawBuffer(36064);
                        if (GL30.glCheckFramebufferStatus(36160) != 36053) {
                            GL30.glDeleteFramebuffers(tempFbo);
                            tempFbo = 0;
                        }
                    } else {
                        GL30.glBindFramebuffer(36160, 0);
                    }

                    Diadlo.ensureRendererInitialized();
                    Renderer2D renderer = Diadlo.getRenderer2D();
                    if (renderer != null) {
                        renderer.begin(fbW, fbH);

                        try {
                            this.renderWheelVector(renderer, fbW, fbH);
                        } finally {
                            renderer.end();
                        }
                    }
                } catch (Exception var35) {
                    System.err.println(
                            "[Diadlo client] WheelScreen vector render error: " + var35.getMessage());
                } finally {
                    if (tempFbo != 0) {
                        GL30.glBindFramebuffer(36160, tempFbo);
                        GL30.glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
                    }

                    GlState.pop(snapshot);
                    if (tempFbo != 0) {
                        GL30.glDeleteFramebuffers(tempFbo);
                    }
                }
            }

            for (int i = 0; i < count; i++) {
                ItemStack stack = this.stackForIndex.apply(i);
                if (stack != null && !stack.isEmpty() && !stack.isOf(Items.AIR)) {
                    float sa = (float) ((-Math.PI / 2) + (Math.PI * 2) * ((double) i / count));
                    float ea = (float) ((-Math.PI / 2) + (Math.PI * 2) * ((i + 1.0) / count));
                    float mid = (sa + ea) / 2.0F;
                    float radius = 73.0F;
                    float anim = i < this.hoverAnims.length ? this.hoverAnims[i] : 0.0F;
                    float shift = anim * 5.0F;
                    float ix = cx + (float) Math.cos(mid) * (radius + shift);
                    float iy = cy + (float) Math.sin(mid) * (radius + shift);

                    try {
                        Matrix3x2fStack matrices = context.getMatrices();
                        matrices.pushMatrix();
                        float scale = 1.0F + 0.18F * anim;
                        matrices.translate(ix, iy);
                        matrices.scale(scale, scale);
                        context.drawItem(this.client.player, stack, -8, -8, i);
                        context.drawStackOverlay(this.client.textRenderer, stack, -8, -8);
                        matrices.popMatrix();
                    } catch (Throwable var34) {
                    }
                }
            }
        }
    }

    public void releaseAndSwap() {
        if (this.lastHoverIndex != -1) {
            ItemStack stack = this.stackForIndex.apply(this.lastHoverIndex);
            if (stack != null && !stack.isEmpty() && !stack.isOf(Items.AIR)) {
                this.onSwap.accept(this.lastHoverIndex);
            }
        }

        if (this.client != null) {
            this.client.setScreen(null);
        }
    }

    private int getHoverIndex(
            float mx, float my, float cx, float cy, float innerR, float outerR, int count) {
        float dx = mx - cx;
        float dy = my - cy;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        if (dist < 10.0F) {
            return -1;
        } else {
            double ang = Math.atan2(dy, dx) + (Math.PI / 2);
            if (ang < 0.0) {
                ang += Math.PI * 2;
            }

            int idx = (int) Math.floor(ang / (Math.PI * 2) * count);
            return MathHelper.clamp(idx, 0, count - 1);
        }
    }
}
