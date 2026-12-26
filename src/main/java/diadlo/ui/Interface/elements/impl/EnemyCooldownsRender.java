package diadlo.ui.Interface.elements.impl;

import com.mojang.datafixers.util.Pair;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.impl.EventPacket;
import diadlo.event.render.EventScreen;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.ui.Interface.elements.ElementRender;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.render.BlurUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.ScissorUtil;
import diadlo.utils.render.font.Fonts;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EnemyCooldownsRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private final Dragging dragging;
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 10.0F);
    private final Map<EnemyCooldownsRender.CooldownEntry, AnimationUtil[]> entryAnimations =
            new HashMap<>();
    private final Map<EnemyCooldownsRender.CooldownEntry, String> lastCooldownTexts =
            new HashMap<>();
    public static BooleanSetting alphabg = new BooleanSetting("Прозрачный фон", false);
    public static BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static BooleanSetting blur = new BooleanSetting("Блюр", true);
    private final AnimationUtil widthAnimation = new AnimationUtil(0.0F, 15.0F);
    private final AnimationUtil heightAnimation = new AnimationUtil(0.0F, 15.0F);
    private final Map<UUID, Map<EnemyCooldownsRender.ItemType, Long>> enemyCooldowns =
            new ConcurrentHashMap<>();
    private final Map<Integer, Long> lastSwingTimes = new ConcurrentHashMap<>();

    public EnemyCooldownsRender(Dragging dragging) {
        this.dragging = dragging;
        dragging.setWidth(100.0F);
        dragging.setHeight(15.0F);

        try {
            EventManager.register(this);
        } catch (Exception var3) {
        }
    }

    @EventInit
    public void onPacket(EventPacket event) {
        if (!event.isSend() && mc.world != null && mc.player != null) {
            Object packet = event.getPacket();
            if (packet instanceof EntityStatusS2CPacket statusPacket) {
                if (statusPacket.getStatus() == 35) {
                    if (statusPacket.getEntity(mc.world) instanceof PlayerEntity player
                            && player != mc.player) {
                        this.startCooldown(
                                player.getUuid(),
                                player.getName().getString(),
                                EnemyCooldownsRender.ItemType.TOTEM);
                    }
                } else if (statusPacket.getStatus() == 3
                        && statusPacket.getEntity(mc.world) instanceof PlayerEntity player) {
                    this.enemyCooldowns.remove(player.getUuid());
                }
            }

            if (packet instanceof EntityAnimationS2CPacket animatePacket
                    && animatePacket.getAnimationId() == 0) {
                this.lastSwingTimes.put(animatePacket.getEntityId(), System.currentTimeMillis());
            }

            if (packet instanceof EntityEquipmentUpdateS2CPacket equipmentPacket) {
                int entityId = equipmentPacket.getEntityId();
                if (mc.world.getEntityById(entityId) instanceof PlayerEntity player
                        && player != mc.player) {
                    Long lastSwing = this.lastSwingTimes.get(entityId);
                    boolean swungRecently =
                            lastSwing != null && System.currentTimeMillis() - lastSwing < 300L;

                    for (Pair<EquipmentSlot, ItemStack> entry :
                            equipmentPacket.getEquipmentList()) {
                        EquipmentSlot slot = (EquipmentSlot) entry.getFirst();
                        if (slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND) {
                            ItemStack before = player.getEquippedStack(slot);
                            ItemStack after = (ItemStack) entry.getSecond();
                            if (before != null && !before.isEmpty()) {
                                this.handleEquipmentChange(player, before, after, swungRecently);
                            }
                        }
                    }
                }
            }

            if (packet instanceof WorldEventS2CPacket worldEvent
                    && (worldEvent.getEventId() == 2002 || worldEvent.getEventId() == 2007)) {
                this.handleSplashPotion(worldEvent.getPos());
            }
        }
    }

    private void handleEquipmentChange(
            PlayerEntity player, ItemStack before, ItemStack after, boolean swungRecently) {
        boolean countDecreased =
                ItemStack.areItemsEqual(before, after) && after.getCount() < before.getCount()
                        || after.isEmpty() && before.getCount() >= 1;
        if (countDecreased) {
            Item item = before.getItem();
            if (item == Items.GOLDEN_APPLE) {
                if (player.isUsingItem() || !swungRecently) {
                    this.startCooldown(
                            player.getUuid(),
                            player.getName().getString(),
                            EnemyCooldownsRender.ItemType.GOLDEN_APPLE);
                }
            } else if (item == Items.ENCHANTED_GOLDEN_APPLE) {
                if (player.isUsingItem() || !swungRecently) {
                    this.startCooldown(
                            player.getUuid(),
                            player.getName().getString(),
                            EnemyCooldownsRender.ItemType.ENCHANTED_GOLDEN_APPLE);
                }
            } else if (item == Items.CHORUS_FRUIT) {
                if (player.isUsingItem() || !swungRecently) {
                    this.startCooldown(
                            player.getUuid(),
                            player.getName().getString(),
                            EnemyCooldownsRender.ItemType.CHORUS_FRUIT);
                }
            } else if (item == Items.POTION) {
                if (player.isUsingItem() && this.isHealingPotion(before)) {
                    this.startCooldown(
                            player.getUuid(),
                            player.getName().getString(),
                            EnemyCooldownsRender.ItemType.HEALING_POTION);
                }
            } else if (item == Items.ENDER_EYE) {
                if (!swungRecently) {
                    this.startCooldown(
                            player.getUuid(),
                            player.getName().getString(),
                            EnemyCooldownsRender.ItemType.ENDER_EYE);
                }
            } else if (item == Items.ENDER_PEARL && !swungRecently) {
                this.startCooldown(
                        player.getUuid(),
                        player.getName().getString(),
                        EnemyCooldownsRender.ItemType.ENDER_PEARL);
            }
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
                if (contents != null) {
                    boolean isHealing = false;
                    boolean isDisorientation = false;

                    for (StatusEffectInstance effect : contents.getEffects()) {
                        if (effect.getEffectType().equals(StatusEffects.INSTANT_HEALTH)
                                || effect.getEffectType().equals(StatusEffects.REGENERATION)) {
                            isHealing = true;
                        }

                        if (effect.getEffectType().equals(StatusEffects.BLINDNESS)
                                || effect.getEffectType().equals(StatusEffects.NAUSEA)) {
                            isDisorientation = true;
                        }
                    }

                    if (isHealing || isDisorientation) {
                        PlayerEntity thrower = null;
                        if (potionEntity != null
                                && potionEntity.getOwner() instanceof PlayerEntity owner
                                && owner != mc.player) {
                            thrower = owner;
                        }

                        if (thrower == null) {
                            double closestDist = Double.MAX_VALUE;

                            for (LivingEntity le : entities) {
                                if (le instanceof PlayerEntity p && p != mc.player) {
                                    double dist =
                                            p.squaredDistanceTo(
                                                    pos.getX() + 0.5,
                                                    pos.getY() + 0.5,
                                                    pos.getZ() + 0.5);
                                    if (dist < closestDist) {
                                        closestDist = dist;
                                        thrower = p;
                                    }
                                }
                            }
                        }

                        if (thrower != null) {
                            if (isHealing) {
                                this.startCooldown(
                                        thrower.getUuid(),
                                        thrower.getName().getString(),
                                        EnemyCooldownsRender.ItemType.HEALING_POTION);
                            }

                            if (isDisorientation) {
                                this.startCooldown(
                                        thrower.getUuid(),
                                        thrower.getName().getString(),
                                        EnemyCooldownsRender.ItemType.ENDER_EYE);
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean isHealingPotion(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            PotionContentsComponent contents =
                    (PotionContentsComponent) stack.get(DataComponentTypes.POTION_CONTENTS);
            if (contents == null) {
                return false;
            } else {
                for (StatusEffectInstance effect : contents.getEffects()) {
                    if (effect.getEffectType().equals(StatusEffects.INSTANT_HEALTH)
                            || effect.getEffectType().equals(StatusEffects.REGENERATION)) {
                        return true;
                    }
                }

                return false;
            }
        } else {
            return false;
        }
    }

    public void updateLogic() {
        if (mc.world != null && mc.player != null) {
            this.cleanupExpiredCooldowns();
        }
    }

    private void startCooldown(
            UUID playerUUID, String playerName, EnemyCooldownsRender.ItemType itemType) {
        Map<EnemyCooldownsRender.ItemType, Long> cooldowns =
                this.enemyCooldowns.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>());
        long endTime = System.currentTimeMillis() + itemType.cooldownMillis;
        cooldowns.put(itemType, endTime);
    }

    private void cleanupExpiredCooldowns() {
        long currentTime = System.currentTimeMillis();
        Iterator<Entry<UUID, Map<EnemyCooldownsRender.ItemType, Long>>> it =
                this.enemyCooldowns.entrySet().iterator();

        while (it.hasNext()) {
            Entry<UUID, Map<EnemyCooldownsRender.ItemType, Long>> entry = it.next();
            entry.getValue().entrySet().removeIf(cdEntry -> cdEntry.getValue() <= currentTime);
            if (entry.getValue().isEmpty()) {
                it.remove();
            }
        }
    }

    @Override
    public void render(EventScreen event) {
        this.updateLogic();
        Object ms = event.drawContext().getMatrices();
        float posX = this.dragging.getX();
        float posY = this.dragging.getY();
        List<EnemyCooldownsRender.CooldownEntry> activeEntries = this.getActiveEntries();
        this.alphaAnimation.update(
                !(mc.currentScreen instanceof ChatScreen) && activeEntries.isEmpty() ? 0.0F : 1.0F);
        float globalAlpha = this.alphaAnimation.getValue();
        int textColor =
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                        ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT) / 255.0F * globalAlpha);
        List<EnemyCooldownsRender.CooldownEntry> dimsItems = new ArrayList<>(activeEntries);
        dimsItems.addAll(this.entryAnimations.keySet());
        float[] dimensions = this.calculateDimensions(dimsItems);
        float width = dimensions[0];
        if (glow.get()) {
            int glowColor = ThemeEditor.getColor(ThemeSettings.LOGO);

            for (int i = 3; i > 0; i--) {
                float offset = i * 1.2F;
                float glowAlpha = globalAlpha * 0.1F / i;
                RenderUtil.drawRoundedRectangle(
                        posX - offset,
                        posY - offset,
                        this.widthAnimation.getValue() + offset * 2.0F,
                        this.heightAnimation.getValue() + offset * 2.0F,
                        3.7F + offset * 0.5F,
                        ColorUtil.applyOpacity(glowColor, glowAlpha));
            }
        }

        BlurUtil.drawBlurredRoundedRectangle(
                posX,
                posY,
                this.widthAnimation.getValue(),
                this.heightAnimation.getValue(),
                3.7F,
                alphabg.get()
                        ? ColorUtil.applyOpacity(ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                        : ThemeEditor.getColor(ThemeSettings.WINDOW_BG),
                globalAlpha,
                blur.get());
        int hudIconColor =
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.HUD_ICONS),
                        ThemeEditor.getAlpha(ThemeSettings.HUD_ICONS) / 255.0F * globalAlpha);
        float iconW = Fonts.iconsminced[15].getWidth("v");
        Fonts.iconsminced[15].drawString(
                ms,
                "v",
                (double) (posX + this.widthAnimation.getValue() - 3.5F - iconW),
                (double) (posY + 6.8F),
                hudIconColor);
        Fonts.sf_bold[14].drawString(
                ms, "Задержки игроков", (double) (posX + 3.5F), (double) (posY + 5.8F), textColor);
        float baseItemY = posY + 14.0F;
        List<EnemyCooldownsRender.CooldownEntry> toRemove = new ArrayList<>();

        for (int i = 0; i < activeEntries.size(); i++) {
            EnemyCooldownsRender.CooldownEntry entry = activeEntries.get(i);
            final int itemIndex = i;
            AnimationUtil[] anims =
                    this.entryAnimations.computeIfAbsent(
                            entry,
                            k ->
                                    new AnimationUtil[] {
                                        new AnimationUtil(0.0F, 10.0F),
                                        new AnimationUtil(-5.0F, 10.0F),
                                        new AnimationUtil(itemIndex * 10, 15.0F)
                                    });
            anims[0].update(1.0F);
            anims[1].update(0.0F);
            float targetY = i * 10;
            anims[2].update(targetY);
        }

        for (Entry<EnemyCooldownsRender.CooldownEntry, AnimationUtil[]> entry :
                this.entryAnimations.entrySet()) {
            if (!activeEntries.contains(entry.getKey())) {
                AnimationUtil[] anims = entry.getValue();
                anims[0].update(0.0F);
                anims[1].update(-5.0F);
                if (anims[0].isDone() && anims[1].isDone()) {
                    toRemove.add(entry.getKey());
                }
            }
        }

        toRemove.forEach(
                entryx -> {
                    this.entryAnimations.remove(entryx);
                    this.lastCooldownTexts.remove(entryx);
                });
        ScissorUtil.start(
                posX, posY, this.widthAnimation.getValue(), this.heightAnimation.getValue());
        long currentTime = System.currentTimeMillis();

        for (Entry<EnemyCooldownsRender.CooldownEntry, AnimationUtil[]> entryx :
                this.entryAnimations.entrySet()) {
            EnemyCooldownsRender.CooldownEntry cdEntry = entryx.getKey();
            AnimationUtil[] anims = entryx.getValue();
            float itemAlpha = globalAlpha * anims[0].getValue();
            if (!(itemAlpha <= 0.01F) || !anims[0].isDone()) {
                float itemY = baseItemY + anims[2].getValue();
                Map<EnemyCooldownsRender.ItemType, Long> playerCooldowns =
                        this.enemyCooldowns.get(cdEntry.playerUUID);
                long remainingMillis = 0L;
                if (playerCooldowns != null && playerCooldowns.containsKey(cdEntry.itemType)) {
                    remainingMillis = playerCooldowns.get(cdEntry.itemType) - currentTime;
                }

                String cooldownText = this.formatCooldown(remainingMillis);
                this.lastCooldownTexts.put(cdEntry, cooldownText);
                String displayText = cdEntry.playerName + " - " + cdEntry.itemType.displayName;
                float cooldownWidth = Fonts.sf_bold[13].getWidth(cooldownText);
                Identifier texture =
                        Identifier.of(
                                "minecraft",
                                "textures/item/" + cdEntry.itemType.textureName + ".png");
                int animatedTextColor =
                        ColorUtil.applyOpacity(
                                ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                                ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT)
                                        / 255.0F
                                        * itemAlpha);
                int animatedHudIconColor =
                        ColorUtil.applyOpacity(
                                ThemeEditor.getColor(ThemeSettings.HUD_ICONS),
                                ThemeEditor.getAlpha(ThemeSettings.HUD_ICONS) / 255.0F * itemAlpha);
                int animatedRectColor =
                        ColorUtil.applyOpacity(
                                ThemeEditor.getColor(ThemeSettings.SEPARATOR),
                                ThemeEditor.getAlpha(ThemeSettings.SEPARATOR) / 255.0F * itemAlpha);
                Fonts.sf_bold[13].drawString(
                        ms,
                        displayText,
                        (double) (posX + 14.5F),
                        (double) (itemY + 5.3F),
                        animatedTextColor);
                Fonts.sf_bold[13].drawString(
                        ms,
                        cooldownText,
                        (double) (posX + this.widthAnimation.getValue() - 3.5F - cooldownWidth),
                        (double) (itemY + 5.3F),
                        animatedHudIconColor);
                RenderUtil.drawMinecraftRectangle(
                        ms, posX + 12.5F, itemY + 2.8F, 0.5F, 6.0F, animatedRectColor);
                RenderUtil.drawImage2D(
                        texture,
                        posX + 3.5F,
                        itemY + 2.2F,
                        8.0F,
                        8.0F,
                        ColorUtil.applyOpacity(-1, itemAlpha));
            }
        }

        ScissorUtil.end();
        this.widthAnimation.update(width);
        this.heightAnimation.update(15 + activeEntries.size() * 10);
        this.dragging.setHeight(this.heightAnimation.getValue());
        this.dragging.setWidth(this.widthAnimation.getValue());
    }

    private List<EnemyCooldownsRender.CooldownEntry> getActiveEntries() {
        List<EnemyCooldownsRender.CooldownEntry> entries = new ArrayList<>();
        long currentTime = System.currentTimeMillis();
        if (mc.world == null) {
            return entries;
        } else {
            for (Entry<UUID, Map<EnemyCooldownsRender.ItemType, Long>> playerEntry :
                    this.enemyCooldowns.entrySet()) {
                UUID uuid = playerEntry.getKey();
                PlayerEntity player = null;

                for (PlayerEntity p : mc.world.getPlayers()) {
                    if (p.getUuid().equals(uuid)) {
                        player = p;
                        break;
                    }
                }

                if (player != null && player.isAlive()) {
                    String playerName = player.getName().getString();

                    for (Entry<EnemyCooldownsRender.ItemType, Long> cooldownEntry :
                            playerEntry.getValue().entrySet()) {
                        if (cooldownEntry.getValue() > currentTime) {
                            entries.add(
                                    new EnemyCooldownsRender.CooldownEntry(
                                            uuid, playerName, cooldownEntry.getKey()));
                        }
                    }
                }
            }

            return entries;
        }
    }

    private float[] calculateDimensions(List<EnemyCooldownsRender.CooldownEntry> entries) {
        float maxNameWidth = 0.0F;
        float maxCooldownWidth = 0.0F;
        long currentTime = System.currentTimeMillis();

        for (EnemyCooldownsRender.CooldownEntry entry : entries) {
            String displayText = entry.playerName + " - " + entry.itemType.displayName;
            Map<EnemyCooldownsRender.ItemType, Long> playerCooldowns =
                    this.enemyCooldowns.get(entry.playerUUID);
            long remainingMillis = 0L;
            if (playerCooldowns != null && playerCooldowns.containsKey(entry.itemType)) {
                remainingMillis = playerCooldowns.get(entry.itemType) - currentTime;
            }

            String cooldownStr =
                    remainingMillis > 0L
                            ? this.formatCooldown(remainingMillis)
                            : this.lastCooldownTexts.getOrDefault(entry, "0:00");
            maxNameWidth = Math.max(maxNameWidth, Fonts.sf_bold[13].getWidth(displayText));
            maxCooldownWidth = Math.max(maxCooldownWidth, Fonts.sf_bold[13].getWidth(cooldownStr));
        }

        float iconW = Fonts.iconsminced[15].getWidth("v");
        float minHeaderWidth =
                3.5F + Fonts.sf_bold[14].getWidth("Задержки игроков") + 14.0F + iconW + 3.5F;
        float gap = maxCooldownWidth > 0.0F ? 3.5F : 0.0F;
        float contentWidth = 14.5F + maxNameWidth + gap + maxCooldownWidth + 3.5F;
        float width = Math.max(minHeaderWidth, contentWidth);
        return new float[] {width};
    }

    private String formatCooldown(long milliseconds) {
        if (milliseconds <= 0L) {
            return "0:00";
        } else {
            int totalSeconds = (int) Math.ceil(milliseconds / 1000.0);
            int minutes = totalSeconds / 60;
            int seconds = totalSeconds % 60;
            return String.format("%d:%02d", minutes, seconds);
        }
    }

    static class CooldownEntry {
        final UUID playerUUID;
        final String playerName;
        final EnemyCooldownsRender.ItemType itemType;

        CooldownEntry(UUID playerUUID, String playerName, EnemyCooldownsRender.ItemType itemType) {
            this.playerUUID = playerUUID;
            this.playerName = playerName;
            this.itemType = itemType;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            } else if (o != null && this.getClass() == o.getClass()) {
                EnemyCooldownsRender.CooldownEntry that = (EnemyCooldownsRender.CooldownEntry) o;
                return Objects.equals(this.playerUUID, that.playerUUID)
                        && this.itemType == that.itemType;
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.playerUUID, this.itemType);
        }
    }

    static enum ItemType {
        GOLDEN_APPLE("Золотое яблоко", 30000L, "golden_apple"),
        ENCHANTED_GOLDEN_APPLE("Зач. зол. яблоко", 150000L, "golden_apple"),
        CHORUS_FRUIT("Хорус", 20000L, "chorus_fruit"),
        TOTEM("Тотем", 15000L, "totem_of_undying"),
        HEALING_POTION("Зелье исцеления", 20000L, "potion"),
        ENDER_EYE("Дезориентация", 60000L, "ender_eye"),
        ENDER_PEARL("Эндер-жемчуг", 15000L, "ender_pearl");

        final String displayName;
        final long cooldownMillis;
        final String textureName;

        private ItemType(String displayName, long cooldownMillis, String textureName) {
            this.displayName = displayName;
            this.cooldownMillis = cooldownMillis;
            this.textureName = textureName;
        }
    }
}
