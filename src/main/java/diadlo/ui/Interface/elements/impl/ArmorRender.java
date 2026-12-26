package diadlo.ui.Interface.elements.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

import diadlo.Diadlo;
import diadlo.event.render.EventScreen;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.Interface.elements.ElementRender;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.animation.Easings;
import diadlo.utils.render.RenderUtil;

@Environment(EnvType.CLIENT)
public class ArmorRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final Identifier HOTBAR_TEXTURE = Identifier.ofVanilla("hud/hotbar");
    private final Dragging dragging;
    public static final BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static final BooleanSetting blur = new BooleanSetting("Блюр", true);
    private static final float TOTAL_WIDTH = 82.0F;
    private static final float TOTAL_HEIGHT = 22.0F;
    private final AnimationUtil yAnimation = new AnimationUtil(0.0F, 10.0F, Easings.CUBIC_OUT);

    public ArmorRender(Dragging dragging) {
        this.dragging = dragging;
    }

    public ArmorRender() {
        this.dragging = null;
    }

    @Override
    public void render(EventScreen event) {
        if (mc.player != null) {
            EquipmentSlot[] slots =
                    new EquipmentSlot[] {
                        EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS,
                        EquipmentSlot.FEET
                    };
            boolean hasArmor = false;

            for (EquipmentSlot slot : slots) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (stack != null && !stack.isEmpty()) {
                    hasArmor = true;
                    break;
                }
            }

            boolean inEditor = mc.currentScreen instanceof ChatScreen;
            if (hasArmor || inEditor) {
                int screenW = mc.getWindow().getScaledWidth();
                int screenH = mc.getWindow().getScaledHeight();
                float posX = this.dragging.getX();
                boolean hasSaturationRow =
                        !mc.player.isCreative()
                                && !mc.player.isSpectator()
                                && mc.player.getHungerManager().getSaturationLevel() >= 0.5F;
                float targetY = hasSaturationRow ? screenH - 73.0F : screenH - 63.0F;
                if (this.yAnimation.getValue() <= 0.1F) {
                    this.yAnimation.setValue(targetY);
                }

                this.yAnimation.update(targetY);
                float posY = this.dragging.getY();
                DrawContext context = event.drawContext();
                if (context != null) {
                    if (glow.get()) {
                        RenderUtil.drawShadow(posX, posY, 82.0F, 22.0F, 4.0F, 12.0F, 1.0F);
                    }

                    Renderer2D r = Diadlo.getRenderer2D();
                    if (r != null) {
                        r.pauseForVanilla();
                    }

                    int ix = (int) posX;
                    int iy = (int) posY;
                    context.drawGuiTexture(
                            RenderPipelines.GUI_TEXTURED,
                            HOTBAR_TEXTURE,
                            182,
                            22,
                            0,
                            0,
                            ix,
                            iy,
                            21,
                            22);
                    context.drawGuiTexture(
                            RenderPipelines.GUI_TEXTURED,
                            HOTBAR_TEXTURE,
                            182,
                            22,
                            21,
                            0,
                            ix + 21,
                            iy,
                            40,
                            22);
                    context.drawGuiTexture(
                            RenderPipelines.GUI_TEXTURED,
                            HOTBAR_TEXTURE,
                            182,
                            22,
                            161,
                            0,
                            ix + 61,
                            iy,
                            21,
                            22);
                    ItemStack[] sampleArmor =
                            new ItemStack[] {
                                new ItemStack(Items.DIAMOND_HELMET),
                                new ItemStack(Items.DIAMOND_CHESTPLATE),
                                new ItemStack(Items.DIAMOND_LEGGINGS),
                                new ItemStack(Items.DIAMOND_BOOTS)
                            };

                    for (int i = 0; i < slots.length; i++) {
                        EquipmentSlot slotx = slots[i];
                        ItemStack stack = mc.player.getEquippedStack(slotx);
                        if ((stack == null || stack.isEmpty()) && inEditor) {
                            stack = sampleArmor[i];
                        }

                        if (stack != null && !stack.isEmpty()) {
                            int itemX = ix + 3 + i * 20;
                            int itemY = iy + 3;
                            context.drawItem(mc.player, stack, itemX, itemY, i + 1);
                            context.drawStackOverlay(mc.textRenderer, stack, itemX, itemY, "");
                        }
                    }

                    if (r != null) {
                        r.resumeAfterVanilla();
                    }

                    if (this.dragging != null) {
                        this.dragging.setWidth(82.0F);
                        this.dragging.setHeight(22.0F);
                    }
                }
            }
        }
    }
}
