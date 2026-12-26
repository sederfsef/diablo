package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;

import diadlo.event.EventInit;
import diadlo.event.render.EventRender3D;
import diadlo.event.render.EventScreenPre;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.friends.FriendStorage;
import diadlo.utils.other.Mathf;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.font.Fonts;
import diadlo.utils.render.font.StyledFont;

import java.util.ArrayList;
import java.util.List;

@IModule(
        name = "ArmorIndication",
        description = "Отображение надетой брони и её прочности над игроками",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ArmorIndication extends Module {
    private final ModeSetting position =
            new ModeSetting("Позиция", "Сверху", "Сверху", "Слева", "Справа");
    private final ModeSetting durabilityFormat =
            new ModeSetting("Формат прочности", "Проценты", "Проценты", "Значение");
    private final ModeSetting displayMode =
            new ModeSetting("Режим", "Горизонтальный", "Горизонтальный", "Вертикальный");
    private final SliderSetting heightOffset =
            new SliderSetting("Смещение по высоте", 0.0, -2.0, 3.0, 0.1);
    private final SliderSetting scale = new SliderSetting("Масштаб", 1.0, 0.5, 2.0, 0.05);
    private final BooleanSetting showFriends = new BooleanSetting("Друзья", true);
    private static final EquipmentSlot[] ARMOR_SLOTS =
            new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
            };
    private final List<ArmorIndication.CachedIndicator> cachedList = new ArrayList<>();

    public ArmorIndication() {
        this.addSettings(
                this.position,
                this.durabilityFormat,
                this.displayMode,
                this.heightOffset,
                this.scale,
                this.showFriends);
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        this.cachedList.clear();
        if (this.enable && mc.world != null && mc.player != null) {
            float tickDelta = event.getTickDelta();

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != null && player.isAlive()) {
                    boolean isSelf = player == mc.player;
                    if (isSelf
                            || this.showFriends.get()
                            || !FriendStorage.isFriend(player.getName().getString())) {
                        List<ArmorIndication.ArmorPiece> pieces = new ArrayList<>();

                        for (EquipmentSlot slot : ARMOR_SLOTS) {
                            ItemStack stack = player.getEquippedStack(slot);
                            if (stack != null && !stack.isEmpty()) {
                                int maxDmg = stack.getMaxDamage();
                                int currentDmg = stack.getDamage();
                                float ratio =
                                        maxDmg > 0
                                                ? Math.max(
                                                        0.0F,
                                                        Math.min(
                                                                1.0F,
                                                                (float) (maxDmg - currentDmg)
                                                                        / maxDmg))
                                                : 1.0F;
                                String text;
                                if ("Значение".equalsIgnoreCase(this.durabilityFormat.get())) {
                                    text = String.valueOf(Math.max(0, maxDmg - currentDmg));
                                } else {
                                    text = Math.round(ratio * 100.0F) + "%";
                                }

                                int color = getDurabilityColor(ratio);
                                pieces.add(
                                        new ArmorIndication.ArmorPiece(
                                                stack.copy(), ratio, text, color));
                            }
                        }

                        if (!pieces.isEmpty()) {
                            if (isSelf && mc.options.getPerspective().isFirstPerson()) {
                                ArmorIndication.CachedIndicator ci =
                                        new ArmorIndication.CachedIndicator();
                                float sw = mc.getWindow().getScaledWidth();
                                float sh = mc.getWindow().getScaledHeight();
                                ci.screenX = sw / 2.0F;
                                ci.screenY = sh - 68.0F;
                                ci.pieces.addAll(pieces);
                                this.cachedList.add(ci);
                            } else {
                                Vec3d lerped = player.getLerpedPos(tickDelta);
                                float baseH =
                                        player.getHeight()
                                                + 0.35F
                                                + this.heightOffset.get().floatValue();
                                if (player.isSneaking()) {
                                    baseH -= 0.2F;
                                }

                                Vec3d worldPos = new Vec3d(lerped.x, lerped.y + baseH, lerped.z);
                                Vec3d sp = Mathf.worldSpaceToScreenSpace(worldPos);
                                if (!(sp.z <= 0.0)
                                        && !(sp.z >= 1.0)
                                        && !(sp.x < -100.0)
                                        && !(sp.x > mc.getWindow().getScaledWidth() + 100)
                                        && !(sp.y < -100.0)
                                        && !(sp.y > mc.getWindow().getScaledHeight() + 100)) {
                                    ArmorIndication.CachedIndicator ci =
                                            new ArmorIndication.CachedIndicator();
                                    ci.screenX = (float) sp.x;
                                    ci.screenY = (float) sp.y;
                                    ci.pieces.addAll(pieces);
                                    this.cachedList.add(ci);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @EventInit
    public void onScreenPre(EventScreenPre event) {
        if (this.enable && !this.cachedList.isEmpty()) {
            DrawContext drawContext = event.drawContext();
            Renderer2D renderer = event.renderer();
            if (drawContext != null && renderer != null) {
                Object ms = drawContext.getMatrices();
                float currentScale = this.scale.get().floatValue();
                boolean isHorizontal = "Горизонтальный".equalsIgnoreCase(this.displayMode.get());
                String posMode = this.position.get();

                for (ArmorIndication.CachedIndicator ci : this.cachedList) {
                    if (!ci.pieces.isEmpty()) {
                        float slotSize = 16.0F * currentScale;
                        float textH = 7.0F * currentScale;
                        float itemGap = 3.0F * currentScale;
                        int count = ci.pieces.size();
                        float totalW;
                        float totalH;
                        if (isHorizontal) {
                            totalW = count * slotSize + (count - 1) * itemGap;
                            totalH = slotSize + textH + 1.0F;
                        } else {
                            totalW = slotSize + 24.0F * currentScale;
                            totalH = count * (slotSize + 2.0F) - 2.0F;
                        }

                        float startX = ci.screenX;
                        float startY = ci.screenY;
                        if ("Слева".equalsIgnoreCase(posMode)) {
                            startX -= totalW + 15.0F;
                            startY -= totalH / 2.0F;
                        } else if ("Справа".equalsIgnoreCase(posMode)) {
                            startX += 15.0F;
                            startY -= totalH / 2.0F;
                        } else {
                            startX -= totalW / 2.0F;
                            startY -= totalH + 6.0F;
                        }

                        int fontSize = Math.max(8, Math.min(24, Math.round(11.0F * currentScale)));
                        StyledFont font = Fonts.sf_bold[fontSize];
                        if (font == null) {
                            font = Fonts.sf_bold[11];
                        }

                        for (int i = 0; i < count; i++) {
                            ArmorIndication.ArmorPiece p = ci.pieces.get(i);
                            float tw = font.getWidth(p.text);
                            float itemX;
                            float itemY;
                            float textX;
                            float textY;
                            if (isHorizontal) {
                                itemX = startX + i * (slotSize + itemGap);
                                itemY = startY;
                                textX = itemX + (slotSize - tw) / 2.0F;
                                textY = startY + slotSize + 2.0F;
                            } else {
                                itemX = startX;
                                itemY = startY + i * (slotSize + 2.0F);
                                textX = startX + slotSize + 3.0F;
                                textY = itemY + (slotSize - textH) / 2.0F + 2.0F;
                            }

                            drawContext.getMatrices().pushMatrix();
                            drawContext.getMatrices().translate(itemX, itemY);
                            drawContext.getMatrices().scale(currentScale, currentScale);
                            drawContext.drawItem(p.stack, 0, 0);
                            drawContext.getMatrices().popMatrix();
                            font.drawString(
                                    ms,
                                    p.text,
                                    (double) (textX + 0.5F),
                                    (double) (textY + 0.5F),
                                    -1442840576);
                            font.drawString(ms, p.text, (double) textX, (double) textY, p.color);
                        }
                    }
                }
            }
        }
    }

    private static int getDurabilityColor(float ratio) {
        int r = (int) (Math.min(1.0F, (1.0F - ratio) * 2.0F) * 255.0F);
        int g = (int) (Math.min(1.0F, ratio * 2.0F) * 255.0F);
        return ColorUtil.getColor(r, g, 40, 255);
    }

    private record ArmorPiece(ItemStack stack, float ratio, String text, int color) {}

    private static final class CachedIndicator {
        float screenX;
        float screenY;
        final List<ArmorIndication.ArmorPiece> pieces = new ArrayList<>();
    }
}
