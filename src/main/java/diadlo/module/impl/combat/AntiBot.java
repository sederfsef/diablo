package diadlo.module.impl.combat;

import com.mojang.authlib.GameProfile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Action;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Entry;
import net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket;

import diadlo.event.EventInit;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventPacket;
import diadlo.event.lifecycle.ClientTickEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ModeSetting;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@IModule(
        name = "AntiBot",
        description = "Фильтрует ботов для комбата",
        category = Category.COMBAT,
        bind = -1)
@Environment(EnvType.CLIENT)
public class AntiBot extends Module {
    private final Set<UUID> suspectSet = new HashSet<>();
    private static final Set<UUID> botSet = new HashSet<>();
    public static ModeSetting mode =
            new ModeSetting("Режим", "Matrix", "Matrix", "ReallyWorld", "UniAntiCheat");

    public AntiBot() {
        this.addSettings(mode);
    }

    @EventInit
    public void onPacket(EventPacket event) {
        if (this.enable && !event.isSend()) {
            if (event.getPacket() instanceof PlayerListS2CPacket packet
                    && packet.getActions().contains(Action.ADD_PLAYER)) {
                for (Entry entry : packet.getPlayerAdditionEntries()) {
                    GameProfile profile = entry.profile();
                    if (profile != null && !this.isRealPlayer(entry)) {
                        if (this.isDuplicateProfile(profile)) {
                            botSet.add(profile.id());
                        } else {
                            this.suspectSet.add(profile.id());
                        }
                    }
                }
            }

            if (event.getPacket() instanceof PlayerRemoveS2CPacket packet) {
                for (UUID uuid : packet.profileIds()) {
                    this.suspectSet.remove(uuid);
                    botSet.remove(uuid);
                }
            }
        }
    }

    @EventInit
    public void onTick(ClientTickEvent event) {
        if (this.enable && mc.player != null && mc.world != null) {
            if (!this.suspectSet.isEmpty()) {
                for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
                    if (this.suspectSet.contains(player.getUuid())) {
                        this.evaluateSuspectPlayer(player);
                    }
                }
            }

            if (mode.is("Matrix")) {
                this.matrixMode();
            } else if (mode.is("ReallyWorld")) {
                this.reallyWorldMode();
            } else if (mode.is("UniAntiCheat")) {
                this.uniACMode();
            }
        }
    }

    @EventInit
    public void onWorldChange(EventChangeWorld event) {
        this.reset();
    }

    private boolean isRealPlayer(Entry entry) {
        GameProfile profile = entry.profile();
        return entry.latency() < 5 || profile != null && !profile.properties().isEmpty();
    }

    private boolean isDuplicateProfile(GameProfile profile) {
        return mc.getNetworkHandler() == null
                ? false
                : mc.getNetworkHandler().getPlayerList().stream()
                                .filter(
                                        p ->
                                                p.getProfile().name().equals(profile.name())
                                                        && !p.getProfile()
                                                                .id()
                                                                .equals(profile.id()))
                                .count()
                        == 1L;
    }

    private void evaluateSuspectPlayer(PlayerEntity player) {
        ItemStack prevBoots = null;
        ItemStack prevLeggings = null;
        ItemStack prevChestplate = null;
        ItemStack prevHelmet = null;
        if (!this.isFullyEquipped(player)) {
            prevBoots = this.getArmor((AbstractClientPlayerEntity) player, EquipmentSlot.FEET);
            prevLeggings = this.getArmor((AbstractClientPlayerEntity) player, EquipmentSlot.LEGS);
            prevChestplate =
                    this.getArmor((AbstractClientPlayerEntity) player, EquipmentSlot.CHEST);
            prevHelmet = this.getArmor((AbstractClientPlayerEntity) player, EquipmentSlot.HEAD);
        }

        if (this.isFullyEquipped(player)
                || this.hasArmorChanged(
                        player, prevBoots, prevLeggings, prevChestplate, prevHelmet)) {
            botSet.add(player.getUuid());
        }

        this.suspectSet.remove(player.getUuid());
    }

    private boolean isFullyEquipped(PlayerEntity entity) {
        for (EquipmentSlot slot :
                new EquipmentSlot[] {
                    EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
                }) {
            ItemStack stack = this.getArmor((AbstractClientPlayerEntity) entity, slot);
            if (stack.isEmpty() || !stack.hasEnchantments()) {
                return false;
            }
        }

        return true;
    }

    private boolean hasArmorChanged(
            PlayerEntity entity,
            ItemStack prevBoots,
            ItemStack prevLeggings,
            ItemStack prevChestplate,
            ItemStack prevHelmet) {
        if (prevBoots == null) {
            return true;
        } else {
            ItemStack currentBoots =
                    this.getArmor((AbstractClientPlayerEntity) entity, EquipmentSlot.FEET);
            ItemStack currentLeggings =
                    this.getArmor((AbstractClientPlayerEntity) entity, EquipmentSlot.LEGS);
            ItemStack currentChestplate =
                    this.getArmor((AbstractClientPlayerEntity) entity, EquipmentSlot.CHEST);
            ItemStack currentHelmet =
                    this.getArmor((AbstractClientPlayerEntity) entity, EquipmentSlot.HEAD);
            if (!ItemStack.areItemsAndComponentsEqual(currentBoots, prevBoots)) {
                return true;
            } else if (!ItemStack.areItemsAndComponentsEqual(currentLeggings, prevLeggings)) {
                return true;
            } else {
                return !ItemStack.areItemsAndComponentsEqual(currentChestplate, prevChestplate)
                        ? true
                        : !ItemStack.areItemsAndComponentsEqual(currentHelmet, prevHelmet);
            }
        }
    }

    private ItemStack getArmor(AbstractClientPlayerEntity entity, EquipmentSlot slot) {
        return entity.getEquippedStack(slot);
    }

    private void matrixMode() {
        for (AbstractClientPlayerEntity entity : mc.world.getPlayers()) {
            if (entity != mc.player) {
                ItemStack boots = this.getArmor(entity, EquipmentSlot.FEET);
                ItemStack leggings = this.getArmor(entity, EquipmentSlot.LEGS);
                ItemStack chestplate = this.getArmor(entity, EquipmentSlot.CHEST);
                ItemStack helmet = this.getArmor(entity, EquipmentSlot.HEAD);
                boolean hasBoots = !boots.isEmpty();
                boolean hasLeggings = !leggings.isEmpty();
                boolean hasChestplate = !chestplate.isEmpty();
                boolean hasHelmet = !helmet.isEmpty();
                boolean bootsEnch = boots.isEnchantable();
                boolean leggingsEnch = leggings.isEnchantable();
                boolean chestplateEnch = chestplate.isEnchantable();
                boolean helmetEnch = helmet.isEnchantable();
                boolean emptyOffhand = entity.getOffHandStack().isEmpty();
                boolean hasLeatherOrIron =
                        boots.isOf(Items.LEATHER_BOOTS)
                                || leggings.isOf(Items.LEATHER_LEGGINGS)
                                || chestplate.isOf(Items.LEATHER_CHESTPLATE)
                                || helmet.isOf(Items.LEATHER_HELMET)
                                || boots.isOf(Items.IRON_BOOTS)
                                || leggings.isOf(Items.IRON_LEGGINGS)
                                || chestplate.isOf(Items.IRON_CHESTPLATE)
                                || helmet.isOf(Items.IRON_HELMET);
                boolean hasMainHand = !entity.getMainHandStack().isEmpty();
                boolean notDamaged =
                        !boots.isDamaged()
                                && !leggings.isDamaged()
                                && !chestplate.isDamaged()
                                && !helmet.isDamaged();
                boolean fullHunger = entity.getHungerManager().getFoodLevel() == 20;
                if (hasBoots
                        && hasLeggings
                        && hasChestplate
                        && hasHelmet
                        && bootsEnch
                        && leggingsEnch
                        && chestplateEnch
                        && helmetEnch
                        && emptyOffhand
                        && hasLeatherOrIron
                        && hasMainHand
                        && notDamaged
                        && fullHunger) {
                    botSet.add(entity.getUuid());
                } else {
                    botSet.remove(entity.getUuid());
                }
            }
        }
    }

    private void reallyWorldMode() {
        for (AbstractClientPlayerEntity entity : mc.world.getPlayers()) {
            if (entity != mc.player) {
                String name = entity.getName().getString();
                UUID expectedUUID = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes());
                boolean isFakeUUID = !entity.getUuid().equals(expectedUUID);
                boolean isNotNPC = !name.contains("NPC") && !name.startsWith("[ZNPC]");
                if (isFakeUUID && isNotNPC) {
                    botSet.add(entity.getUuid());
                }
            }
        }
    }

    private void uniACMode() {
        for (AbstractClientPlayerEntity entity : mc.world.getPlayers()) {
            if (entity != mc.player) {
                ItemStack boots = this.getArmor(entity, EquipmentSlot.FEET);
                ItemStack leggings = this.getArmor(entity, EquipmentSlot.LEGS);
                ItemStack chestplate = this.getArmor(entity, EquipmentSlot.CHEST);
                ItemStack helmet = this.getArmor(entity, EquipmentSlot.HEAD);
                boolean b = boots.isEmpty() || !boots.hasEnchantments();
                boolean l = leggings.isEmpty() || !leggings.hasEnchantments();
                boolean c = chestplate.isEmpty() || !chestplate.hasEnchantments();
                boolean h = helmet.isEmpty() || !helmet.hasEnchantments();
                boolean notNaked = entity.getArmor() != 0;
                boolean isDamaged =
                        boots.isDamaged()
                                && leggings.isDamaged()
                                && chestplate.isDamaged()
                                && helmet.isDamaged();
                boolean nameWidth = entity.getName().getString().length() == 6;
                boolean isFullArmor = b && l && c && h;
                if (nameWidth && notNaked && !isDamaged && isFullArmor) {
                    botSet.add(entity.getUuid());
                } else {
                    botSet.remove(entity.getUuid());
                }
            }
        }
    }

    public static boolean isBot(Entity entity) {
        return entity instanceof AbstractClientPlayerEntity player
                ? isInvalidName(player.getGameProfile().name()) || botSet.contains(player.getUuid())
                : isInvalidName(entity.getName().getString()) || botSet.contains(entity.getUuid());
    }

    private static boolean isInvalidName(String name) {
        if (name != null && !name.isEmpty()) {
            for (char c : name.toCharArray()) {
                if (!Character.isLetterOrDigit(c) && c != '_') {
                    return true;
                }
            }

            return false;
        } else {
            return true;
        }
    }

    public void reset() {
        this.suspectSet.clear();
        botSet.clear();
    }

    @Override
    public void toggle() {
        super.toggle();
        this.reset();
    }
}
