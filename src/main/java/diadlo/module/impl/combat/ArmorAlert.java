package diadlo.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.event.render.EventScreen;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.animation.Easings;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.font.Fonts;

@IModule(
        name = "ArmorAlert",
        description = "Оповещает о критически низкой прочности элементов брони",
        category = Category.MISC,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ArmorAlert extends Module {
    private final SliderSetting durabilityThreshold =
            new SliderSetting("Порог прочности", 20.0, 5.0, 50.0, 1.0);
    private final BooleanSetting playSound = new BooleanSetting("Звук", true);
    private final SliderSetting soundInterval =
            new SliderSetting("Интервал звука (сек)", 3.0, 1.0, 10.0, 0.5);
    private static final EquipmentSlot[] ARMOR_SLOTS =
            new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
            };
    private boolean lowDurability = false;
    private long lastSoundTime = 0L;
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 8.0F, Easings.CUBIC_OUT);

    public ArmorAlert() {
        this.enable = true;
        this.defaultEnabled = true;
        this.addSettings(this.durabilityThreshold, this.playSound, this.soundInterval);
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (mc.player != null && mc.world != null) {
            boolean hasLow = false;
            float threshold = this.durabilityThreshold.get().floatValue();

            for (EquipmentSlot slot : ARMOR_SLOTS) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (stack != null && !stack.isEmpty() && stack.isDamageable()) {
                    int maxDmg = stack.getMaxDamage();
                    int currentDmg = stack.getDamage();
                    if (maxDmg > 0) {
                        float remainingPercent = (float) (maxDmg - currentDmg) / maxDmg * 100.0F;
                        if (remainingPercent < threshold) {
                            hasLow = true;
                            break;
                        }
                    }
                }
            }

            this.lowDurability = hasLow;
            if (this.lowDurability && this.playSound.get()) {
                long now = System.currentTimeMillis();
                long intervalMs = (long) (this.soundInterval.get() * 1000.0);
                if (now - this.lastSoundTime >= intervalMs) {
                    this.lastSoundTime = now;

                    try {
                        mc.player.playSound(SoundEvents.BLOCK_ANVIL_LAND, 0.6F, 1.4F);
                    } catch (Throwable var12) {
                    }
                }
            }
        } else {
            this.lowDurability = false;
        }
    }

    @EventInit
    public void onScreen(EventScreen e) {
        this.alphaAnimation.update(this.lowDurability ? 1.0F : 0.0F);
        float alpha = this.alphaAnimation.getValue();
        if (!(alpha <= 0.01F) && mc.getWindow() != null) {
            Object ms = e.drawContext().getMatrices();
            float screenW = mc.getWindow().getScaledWidth();
            float screenH = mc.getWindow().getScaledHeight();
            String alertText = "Мало прочности брони поченись";
            float textW = Fonts.sf_bold[15].getWidth(alertText);
            float textX = (screenW - textW) / 2.0F;
            float textY = screenH / 2.0F - 55.0F;
            int textColor = ColorUtil.getColor(255, 75, 75, (int) (255.0F * alpha));
            Fonts.sf_bold[15].drawString(ms, alertText, (double) textX, (double) textY, textColor);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.lowDurability = false;
        this.alphaAnimation.setValue(0.0F);
    }
}
