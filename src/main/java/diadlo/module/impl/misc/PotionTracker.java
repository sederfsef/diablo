package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.Item.TooltipContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEvent.ShowText;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.notifications.Notifications;

import java.util.ArrayList;
import java.util.List;

@IModule(
        name = "PotionTracker",
        description = "Оповещает о наложенных эффектах",
        category = Category.VISUALS)
@Environment(EnvType.CLIENT)
public class PotionTracker extends Module {
    private final BooleanSetting ignoreself = new BooleanSetting("Игнорировать себя", false);

    public PotionTracker() {
        this.addSettings(this.ignoreself);
    }

    @EventInit
    public void onPacket(EventPacket e) {
        if (!e.isSend()
                && mc.world != null
                && e.getPacket() instanceof WorldEventS2CPacket worldEvent
                && (worldEvent.getEventId() == 2002 || worldEvent.getEventId() == 2007)) {
            BlockPos pos = worldEvent.getPos();
            this.handleSplashPotion(pos);
        }
    }

    private void handleSplashPotion(BlockPos pos) {
        if (mc.world != null) {
            Box area = new Box(pos).expand(4.0, 2.0, 4.0);
            List<LivingEntity> entities =
                    mc.world.getEntitiesByClass(LivingEntity.class, area, LivingEntity::isAlive);
            if (!entities.isEmpty()) {
                PotionEntity potionEntity = null;

                for (Entity ent : mc.world.getOtherEntities(null, area)) {
                    if (ent instanceof PotionEntity pe) {
                        potionEntity = pe;
                        break;
                    }
                }

                ItemStack potionStack =
                        potionEntity != null
                                ? potionEntity.getStack()
                                : new ItemStack(Items.SPLASH_POTION);
                PotionContentsComponent contents =
                        (PotionContentsComponent)
                                potionStack.get(DataComponentTypes.POTION_CONTENTS);
                Iterable<StatusEffectInstance> effects =
                        (Iterable<StatusEffectInstance>)
                                (contents != null ? contents.getEffects() : List.of());
                List<StatusEffectInstance> effectList = new ArrayList<>();
                effects.forEach(effectList::add);
                if (!effectList.isEmpty()) {
                    for (LivingEntity entity : entities) {
                        if (!this.ignoreself.get()
                                || !(entity instanceof PlayerEntity player)
                                || !player.equals(mc.player)) {
                            double distSq =
                                    entity.squaredDistanceTo(
                                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                            if (distSq < 16.0) {
                                double distanceFactor = 1.0 - Math.sqrt(distSq) / 4.0;
                                int totalReceivedDuration = 0;
                                int totalMaxDuration = 0;

                                for (StatusEffectInstance effect : effectList) {
                                    totalReceivedDuration +=
                                            (int) (effect.getDuration() * distanceFactor);
                                    totalMaxDuration += effect.getDuration();
                                }

                                int receivedSeconds = totalReceivedDuration / 20;
                                int maxSeconds = totalMaxDuration / 20;
                                int successPercentage =
                                        maxSeconds > 0
                                                ? Math.min(
                                                        100,
                                                        Math.max(
                                                                0,
                                                                receivedSeconds * 100 / maxSeconds))
                                                : 100;
                                MutableText effectsListText = Text.empty();

                                for (int i = 0; i < effectList.size(); i++) {
                                    StatusEffectInstance effect = effectList.get(i);
                                    String effectName =
                                            ((StatusEffect) effect.getEffectType().value())
                                                    .getName()
                                                    .getString();
                                    int duration = (int) (effect.getDuration() * distanceFactor);
                                    int minutes = duration / 20 / 60;
                                    int seconds = duration / 20 % 60;
                                    String romanAmplifier =
                                            toRomanNumeral(effect.getAmplifier() + 1);
                                    effectsListText
                                            .append(
                                                    Text.literal("● ")
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.GRAY)))
                                            .append(
                                                    Text.literal(
                                                                    effectName
                                                                            + " "
                                                                            + romanAmplifier
                                                                            + " ")
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.RED)))
                                            .append(
                                                    Text.literal(
                                                                    String.format(
                                                                            "%d:%02d",
                                                                            minutes, seconds))
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.GRAY)));
                                    if (i < effectList.size() - 1) {
                                        effectsListText.append(Text.literal("\n"));
                                    }
                                }

                                List<Text> tooltipLines =
                                        potionStack.getTooltip(
                                                TooltipContext.DEFAULT,
                                                entity instanceof PlayerEntity p ? p : null,
                                                TooltipType.BASIC);
                                MutableText hoverText = Text.empty();

                                for (int ix = 0; ix < tooltipLines.size(); ix++) {
                                    hoverText.append(tooltipLines.get(ix));
                                    if (ix < tooltipLines.size() - 1) {
                                        hoverText.append(Text.literal("\n"));
                                    }
                                }

                                HoverEvent hoverEvent = new ShowText(hoverText);
                                int colorRgb = interpolateSuccessColor(successPercentage);
                                Text playerDisplayName = getFullPlayerDisplayName(entity);
                                MutableText chatMessage =
                                        Text.empty()
                                                .append(playerDisplayName)
                                                .append(
                                                        Text.literal(" получил эффекты из ")
                                                                .setStyle(
                                                                        Style.EMPTY.withFormatting(
                                                                                Formatting.GRAY)))
                                                .append(potionStack.getName())
                                                .append(
                                                        Text.literal("\n● Успешность ")
                                                                .setStyle(
                                                                        Style.EMPTY.withFormatting(
                                                                                Formatting.GRAY)))
                                                .append(
                                                        Text.literal(successPercentage + "%")
                                                                .setStyle(
                                                                        Style.EMPTY.withColor(
                                                                                TextColor.fromRgb(
                                                                                        colorRgb))))
                                                .append(Text.literal("\n").append(effectsListText));
                                chatMessage.setStyle(
                                        chatMessage.getStyle().withHoverEvent(hoverEvent));
                                ChatUtil.addText(chatMessage);
                                Notifications.add(
                                        playerDisplayName.getString()
                                                + " получил эффекты ("
                                                + successPercentage
                                                + "%)");
                            }
                        }
                    }
                }
            }
        }
    }

    public static Text getFullPlayerDisplayName(LivingEntity living) {
        if (living instanceof PlayerEntity player && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
            if (entry != null && entry.getDisplayName() != null) {
                return entry.getDisplayName();
            }
        }

        return living.getDisplayName();
    }

    private static String toRomanNumeral(int number) {
        return switch (number) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            default -> String.valueOf(number);
        };
    }

    private static int interpolateSuccessColor(int pct) {
        float ratio = pct / 100.0F;
        int r = (int) ((1.0F - ratio) * 255.0F);
        int g = (int) (ratio * 255.0F);
        return r << 16 | g << 8;
    }
}
