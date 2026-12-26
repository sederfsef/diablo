package diadlo.module.impl.misc;

import com.mojang.datafixers.util.Pair;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item.TooltipContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEvent.ShowText;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.notifications.Notifications;
import diadlo.utils.other.TimerUtil;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@IModule(
        name = "Use Tracker",
        description = "Оповещает об использовании еды/зелий и сносе тотемов другими игроками",
        category = Category.MISC)
@Environment(EnvType.CLIENT)
public class UseTracker extends Module {
    private final BooleanSetting totem = new BooleanSetting("Отслеживать снесенные тотемы", true);
    private static final Map<UUID, Boolean> enchanted = new HashMap<>();
    private final Set<Integer> dropSet = new HashSet<>();
    private final TimerUtil timerEat = new TimerUtil();

    public UseTracker() {
        this.addSettings(this.totem);
    }

    @EventInit
    public void onPacket(EventPacket e) {
        if (!e.isSend() && mc.world != null) {
            Object packet = e.getPacket();
            if (packet instanceof EntityStatusS2CPacket statusPacket
                    && this.totem.get()
                    && statusPacket.getStatus() == 35
                    && statusPacket.getEntity(mc.world) instanceof PlayerEntity player) {
                this.onTotemPop(player);
            }

            if (packet instanceof EntityAnimationS2CPacket animatePacket
                    && animatePacket.getAnimationId() == 0) {
                this.dropSet.add(animatePacket.getEntityId());
                this.timerEat.reset();
            }

            if (packet instanceof EntityEquipmentUpdateS2CPacket equipmentPacket) {
                int entityId = equipmentPacket.getEntityId();
                if (this.dropSet.contains(entityId)) {
                    if (!this.timerEat.hasTimeElapsed(300L)) {
                        return;
                    }

                    this.dropSet.remove(entityId);
                }

                if (!(mc.world.getEntityById(entityId) instanceof LivingEntity living)) {
                    return;
                }

                ItemStack var20 = living.getEquippedStack(EquipmentSlot.MAINHAND);

                for (Pair<EquipmentSlot, ItemStack> entry : equipmentPacket.getEquipmentList()) {
                    if (entry.getFirst() == EquipmentSlot.MAINHAND) {
                        ItemStack after = (ItemStack) entry.getSecond();
                        if (!after.isEmpty() && this.isConsumeEvent(var20, after, living)) {
                            MutableText itemDisplayName = after.getName().copy();
                            List<Text> tooltipLines =
                                    after.getTooltip(
                                            TooltipContext.DEFAULT,
                                            living instanceof PlayerEntity p ? p : null,
                                            TooltipType.BASIC);
                            MutableText hoverText = Text.empty();

                            for (int i = 0; i < tooltipLines.size(); i++) {
                                hoverText.append(tooltipLines.get(i));
                                if (i < tooltipLines.size() - 1) {
                                    hoverText.append(Text.literal("\n"));
                                }
                            }

                            HoverEvent hoverEvent = new ShowText(hoverText);
                            Text playerDisplayName = getFullPlayerDisplayName(living);
                            MutableText message =
                                    Text.empty()
                                            .append(playerDisplayName)
                                            .append(
                                                    Text.literal(" юзанул ")
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.GRAY)))
                                            .append(itemDisplayName);
                            message.setStyle(message.getStyle().withHoverEvent(hoverEvent));
                            ChatUtil.addText(message);
                            Notifications.add(
                                    playerDisplayName.getString()
                                            + " юзанул "
                                            + itemDisplayName.getString());
                        }
                        break;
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

    private void onTotemPop(PlayerEntity player) {
        ItemStack totemStack =
                player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)
                        ? player.getOffHandStack()
                        : (player.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING)
                                ? player.getMainHandStack()
                                : new ItemStack(Items.TOTEM_OF_UNDYING));
        boolean isEnchanted = totemStack.hasEnchantments();
        enchanted.put(player.getUuid(), isEnchanted);
        MutableText itemDisplayName = totemStack.getName().copy();
        List<Text> tooltipLines =
                totemStack.getTooltip(TooltipContext.DEFAULT, player, TooltipType.BASIC);
        MutableText hoverText = Text.empty();

        for (int i = 0; i < tooltipLines.size(); i++) {
            hoverText.append(tooltipLines.get(i));
            if (i < tooltipLines.size() - 1) {
                hoverText.append(Text.literal("\n"));
            }
        }

        HoverEvent hoverEvent = new ShowText(hoverText);
        Text playerDisplayName = getFullPlayerDisplayName(player);
        MutableText message =
                Text.empty()
                        .append(playerDisplayName)
                        .append(
                                Text.literal(" потерял ")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)))
                        .append(itemDisplayName)
                        .append(
                                Text.literal(", зачарован: ")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)))
                        .append(
                                Text.literal("●")
                                        .setStyle(
                                                Style.EMPTY.withFormatting(
                                                        isEnchanted
                                                                ? Formatting.GREEN
                                                                : Formatting.RED)));
        message.setStyle(message.getStyle().withHoverEvent(hoverEvent));
        ChatUtil.addText(message);
        Notifications.add(playerDisplayName.getString() + " потерял тотем!");
    }

    private boolean isConsumeEvent(ItemStack before, ItemStack after, LivingEntity living) {
        return ItemStack.areItemsEqual(before, after)
                && after.getCount() < before.getCount()
                && living.isUsingItem();
    }
}
