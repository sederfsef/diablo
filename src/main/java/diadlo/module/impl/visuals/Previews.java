package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.BundleTooltipComponent;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BundleItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFW;

import diadlo.engine.util.ProjectUtil;
import diadlo.event.EventInit;
import diadlo.event.impl.SlotRenderContext;
import diadlo.event.render.EventScreen;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.renderengine.render.Renderer2D;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@IModule(
        name = "Previews",
        description = "Показывает содержимое шалкеров и мешочков (как в Diadlo 1.16.5)",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Previews extends Module {
    private static final Identifier SHULKER_TEXTURE =
            Identifier.of("diadlo", "textures/shulkerviewer/shulker_box_tooltip.png");
    public final BindSettings button = new BindSettings("Кнопка", 341);
    public final MultiBooleanSetting types =
            new MultiBooleanSetting(
                    "Тип",
                    new BooleanSetting("Мешочек", true),
                    new BooleanSetting("Шалкер", true));
    public final BooleanSetting inWorld = new BooleanSetting("Отображать в мире", true);
    public final BooleanSetting inContainers = new BooleanSetting("В контейнерах", true);

    public Previews() {
        this.addSettings(this.button, this.types, this.inWorld, this.inContainers);
    }

    private boolean isButtonHeld() {
        if (mc.getWindow() == null) {
            return false;
        } else {
            long handle = mc.getWindow().getHandle();
            if (this.button.key != -1) {
                return this.button.key >= 0 && this.button.key <= 7
                        ? GLFW.glfwGetMouseButton(handle, this.button.key) == 1
                        : GLFW.glfwGetKey(handle, this.button.key) == 1;
            } else {
                return GLFW.glfwGetKey(handle, 341) == 1
                        || GLFW.glfwGetKey(handle, 345) == 1
                        || GLFW.glfwGetKey(handle, 340) == 1
                        || GLFW.glfwGetKey(handle, 344) == 1;
            }
        }
    }

    private boolean isShulker(ItemStack stack) {
        return stack != null
                && !stack.isEmpty()
                && stack.getItem() instanceof BlockItem bi
                && bi.getBlock() instanceof ShulkerBoxBlock;
    }

    public static int getShulkerTint(ItemStack stack) {
        if (stack != null
                && stack.getItem() instanceof BlockItem bi
                && bi.getBlock() instanceof ShulkerBoxBlock shulker) {
            DyeColor dye = shulker.getColor();
            return 0xFF000000
                    | (dye != null ? dye.getEntityColor() : DyeColor.PURPLE.getEntityColor());
        } else {
            return 0xFF000000 | DyeColor.PURPLE.getEntityColor();
        }
    }

    public static int getBlockTint(Block block) {
        if (block instanceof ShulkerBoxBlock shulker) {
            DyeColor dye = shulker.getColor();
            return 0xFF000000
                    | (dye != null ? dye.getEntityColor() : DyeColor.PURPLE.getEntityColor());
        } else if (block instanceof ChestBlock) {
            return -6264787;
        } else {
            return block instanceof BarrelBlock ? -6658252 : -7710070;
        }
    }

    @EventInit
    public void onSlotRender(SlotRenderContext event) {
        if (this.enable && this.inContainers.get() && this.isButtonHeld()) {
            Slot slot = event.getSlot();
            if (slot != null && slot.hasStack()) {
                ItemStack stack = slot.getStack();
                if (this.isShulker(stack) && this.types.is("Шалкер")) {
                    this.showShulkerTooltip(
                            event.getContext(), stack, event.getMouseX(), event.getMouseY());
                    event.cancel();
                }
            }
        }
    }

    private void showShulkerTooltip(DrawContext context, ItemStack stack, int mouseX, int mouseY) {
        List<Text> texts = new ArrayList<>();
        texts.add(stack.getName().copy().formatted(Formatting.WHITE));
        texts.add(Text.literal("Содержит 27 предметов").formatted(Formatting.GRAY));
        int maxWidth = 0;

        for (Text t : texts) {
            maxWidth = Math.max(maxWidth, mc.textRenderer.getWidth(t));
        }

        int k = 8;
        if (texts.size() > 1) {
            k += 2 + (texts.size() - 1) * 10;
        }

        int totalW = Math.max(176, maxWidth + 12);
        int totalH = k + 5 + 68 + 6;
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();
        int x = mouseX + 12;
        int y = mouseY - 12;
        if (x + totalW > screenWidth) {
            x = mouseX - 16 - totalW;
            if (x < 4) {
                x = screenWidth - totalW - 4;
            }
        }

        if (y + totalH > screenHeight) {
            y = screenHeight - totalH - 4;
        }

        if (y < 4) {
            y = 4;
        }

        int finalX = x;
        int finalY = y;
        List<OrderedText> orderedTexts =
                texts.stream().<OrderedText>map(Text::asOrderedText).toList();
        context.drawTooltip(
                mc.textRenderer,
                orderedTexts,
                (w, h, mx, my, tw, th) -> new Vector2i(finalX, finalY),
                mouseX,
                mouseY,
                false);
        int tint = getShulkerTint(stack);
        context.drawTexture(
                RenderPipelines.GUI_TEXTURED,
                SHULKER_TEXTURE,
                finalX - 4,
                finalY + k + 5,
                0.0F,
                0.0F,
                176,
                68,
                256,
                256,
                tint);
        ContainerComponent container = (ContainerComponent) stack.get(DataComponentTypes.CONTAINER);
        DefaultedList<ItemStack> items = DefaultedList.ofSize(27, ItemStack.EMPTY);
        if (container != null) {
            container.copyTo(items);
        }

        int startX = finalX + 4;
        int startY = finalY + k + 13;

        for (int i = 0; i < items.size(); i++) {
            ItemStack content = (ItemStack) items.get(i);
            if (!content.isEmpty()) {
                int col = i % 9;
                int row = i / 9;
                int slotX = startX + col * 18;
                int slotY = startY + row * 18;
                context.drawItem(content, slotX, slotY);
                context.drawStackOverlay(mc.textRenderer, content, slotX, slotY);
            }
        }
    }

    @EventInit
    public void onRenderScreen(EventScreen event) {
        if (this.enable
                && mc.world != null
                && mc.player != null
                && !mc.options.hudHidden
                && this.inWorld.get()) {
            DrawContext context = event.drawContext();
            Renderer2D renderer = event.renderer();
            if (context != null && renderer != null) {
                float tickProgress = mc.getRenderTickCounter().getTickProgress(false);
                List<ItemEntity> drops = new ArrayList<>();
                Box box = mc.player.getBoundingBox().expand(32.0);

                for (ItemEntity itemEnt :
                        mc.world.getEntitiesByClass(ItemEntity.class, box, e -> true)) {
                    ItemStack drop = itemEnt.getStack();
                    if (this.isShulker(drop) && this.types.is("Шалкер")) {
                        drops.add(itemEnt);
                    } else if (drop.getItem() instanceof BundleItem && this.types.is("Мешочек")) {
                        drops.add(itemEnt);
                    }
                }

                drops.sort(
                        Comparator.<ItemEntity>comparingDouble(
                                        ie -> ie.squaredDistanceTo(mc.player))
                                .reversed());

                for (ItemEntity itemEntx : drops) {
                    ItemStack drop = itemEntx.getStack();
                    Vec3d interpolatedPos =
                            new Vec3d(
                                    MathHelper.lerp(
                                            tickProgress, itemEntx.lastRenderX, itemEntx.getX()),
                                    MathHelper.lerp(
                                            tickProgress, itemEntx.lastRenderY, itemEntx.getY()),
                                    MathHelper.lerp(
                                            tickProgress, itemEntx.lastRenderZ, itemEntx.getZ()));
                    Vector2f screen =
                            ProjectUtil.a(interpolatedPos.x, interpolatedPos.y, interpolatedPos.z);
                    if (screen != null && ProjectUtil.a(screen)) {
                        if (this.isShulker(drop)) {
                            ContainerComponent container =
                                    (ContainerComponent) drop.get(DataComponentTypes.CONTAINER);
                            if (container != null) {
                                int baseOffsetX = 14;
                                float panelX = screen.x + baseOffsetX;
                                int baseOffset = 20;
                                float panelY = screen.y - baseOffset;
                                int tint = getShulkerTint(drop);
                                DefaultedList<ItemStack> items =
                                        DefaultedList.ofSize(27, ItemStack.EMPTY);
                                container.copyTo(items);
                                renderer.pauseForVanilla();
                                context.drawTexture(
                                        RenderPipelines.GUI_TEXTURED,
                                        SHULKER_TEXTURE,
                                        (int) panelX,
                                        (int) panelY,
                                        0.0F,
                                        0.0F,
                                        89,
                                        35,
                                        176,
                                        68,
                                        256,
                                        256,
                                        tint);

                                for (int i = 0; i < items.size(); i++) {
                                    ItemStack content = (ItemStack) items.get(i);
                                    if (!content.isEmpty()) {
                                        int col = i % 9;
                                        int row = i / 9;
                                        float slotX = panelX + 4.0F + col * 9;
                                        float slotY = panelY + 4.0F + row * 9;
                                        this.drawItemScaled(context, content, slotX, slotY, 0.5F);
                                    }
                                }

                                renderer.resumeAfterVanilla();
                            }
                        } else if (drop.getItem() instanceof BundleItem) {
                            BundleContentsComponent contents = drop.get(DataComponentTypes.BUNDLE_CONTENTS);
                            if (contents != null && !contents.isEmpty()) renderBundlePanel(context, renderer, contents, screen.x, screen.y);
                        }
                    }
                }

                if (this.isButtonHeld() && mc.crosshairTarget instanceof BlockHitResult hit) {
                    BlockPos pos = hit.getBlockPos();
                    if (mc.world.getBlockEntity(pos) instanceof Inventory inv) {
                        Block block = mc.world.getBlockState(pos).getBlock();
                        if (block instanceof ShulkerBoxBlock && this.types.is("Шалкер")) {
                            Vec3d blockPos = Vec3d.ofCenter(pos).add(0.0, 0.6, 0.0);
                            Vector2f screen = ProjectUtil.a(blockPos.x, blockPos.y, blockPos.z);
                            if (screen != null && ProjectUtil.a(screen)) {
                                float panelX = screen.x + 14.0F;
                                float panelY = screen.y - 20.0F;
                                int tint = getBlockTint(block);
                                renderer.pauseForVanilla();
                                context.drawTexture(
                                        RenderPipelines.GUI_TEXTURED,
                                        SHULKER_TEXTURE,
                                        (int) panelX,
                                        (int) panelY,
                                        0.0F,
                                        0.0F,
                                        89,
                                        35,
                                        176,
                                        68,
                                        256,
                                        256,
                                        tint);
                                int invSize = Math.min(inv.size(), 27);

                                for (int ix = 0; ix < invSize; ix++) {
                                    ItemStack content = inv.getStack(ix);
                                    if (!content.isEmpty()) {
                                        int col = ix % 9;
                                        int row = ix / 9;
                                        float slotX = panelX + 4.0F + col * 9;
                                        float slotY = panelY + 4.0F + row * 9;
                                        this.drawItemScaled(context, content, slotX, slotY, 0.5F);
                                    }
                                }

                                renderer.resumeAfterVanilla();
                            }
                        }
                    }
                }
            }
        }
    }

    private void drawItemScaled(
            DrawContext context, ItemStack stack, float x, float y, float scale) {
        if (stack != null && !stack.isEmpty()) {
            Matrix3x2fStack matrices = context.getMatrices();
            matrices.pushMatrix();
            matrices.translate(x, y);
            matrices.scale(scale, scale);
            context.drawItem(stack, 0, 0);
            context.drawStackOverlay(mc.textRenderer, stack, 0, 0);
            matrices.popMatrix();
        }
    }
    private void renderBundlePanel(DrawContext context, diadlo.renderengine.render.Renderer2D renderer,
            BundleContentsComponent contents, float anchorX, float anchorY) {
        var stacks = contents.stream().limit(27).toList();
        int columns = Math.min(9, Math.max(1, stacks.size()));
        int rows = (stacks.size() + columns - 1) / columns;
        int width = Math.max(110, columns * 18 + 12), height = rows * 18 + 34;
        float x = Math.max(4, Math.min(anchorX - width / 2F, mc.getWindow().getScaledWidth() - width - 4));
        float y = Math.max(4, Math.min(anchorY - height - 12, mc.getWindow().getScaledHeight() - height - 4));
        int accent = diadlo.ui.gui.themes.ThemeEditor.getColor(diadlo.ui.gui.themes.ThemeSettings.LOGO);
        renderer.rect(x, y, width, height, 7, 0xED151923);
        renderer.rect(x + 5, y + height - 6, width - 10, 2, 1, 0xFF353B47);
        float occupancy = MathHelper.clamp(contents.getOccupancy().floatValue(), 0, 1);
        renderer.rect(x + 5, y + height - 6, (width - 10) * occupancy, 2, 1, accent);
        renderer.pauseForVanilla();
        context.drawText(mc.textRenderer, "Мешочек · " + contents.size(), (int)x + 6, (int)y + 6, 0xFFE7EAF2, false);
        for (int item = 0; item < stacks.size(); item++) {
            int px = (int)x + 6 + item % columns * 18, py = (int)y + 20 + item / columns * 18;
            context.drawItem(stacks.get(item), px, py);
            context.drawStackOverlay(mc.textRenderer, stacks.get(item), px, py);
        }
        renderer.resumeAfterVanilla();
    }

}
