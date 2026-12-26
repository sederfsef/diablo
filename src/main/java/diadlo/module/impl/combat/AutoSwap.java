package diadlo.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.api.setting.impl.StringSetting;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.MoveComponent;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.wheel.ItemStorageUtil;
import diadlo.ui.wheel.WheelScreen;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.other.StopWatch;
import diadlo.utils.player.MovementManager;
import diadlo.utils.render.ColorUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@IModule(
        name = "AutoSwap",
        description = "Автоматическая смена предмета в левой руке по бинду",
        category = Category.COMBAT,
        bind = -1)
@Environment(EnvType.CLIENT)
public class AutoSwap extends Module {
    private final ModeSetting mode = new ModeSetting("Режим", "Обычный", "Обычный", "Spookytime");
    private final ModeSetting swapType =
            new ModeSetting("Тип свапа", "Двойной", "Двойной", "Колесо");
    private final ModeSetting firstItemSetting;
    private final ModeSetting secondItemSetting;
    private final BindSettings bind;
    private final BindSettings vortexBind;
    private final BooleanSetting swaprender =
            new BooleanSetting("Отображать свапнутый предмет", true);
    private final BooleanSetting onlyEnchanted;
    private final BooleanSetting ignoreVortex;
    private final BindSettings wheelBind;
    private final SliderSetting wheelSlots;
    private final StringSetting slot1;
    private final StringSetting slot2;
    private final StringSetting slot3;
    private final StringSetting slot4;
    private final StringSetting slot5;
    private final StringSetting slot6;
    private final StringSetting slot7;
    private final StringSetting slot8;
    private boolean swap;
    private boolean hand;
    private final StopWatch swapWatch = new StopWatch();
    private boolean bypassActive;
    private boolean bypassSwapped;
    private int bypassSlot = -1;
    private Text bypassItemText = Text.empty();
    private boolean wasMainPressed = false;
    private boolean wasVortexPressed = false;
    private boolean wasWheelPressed = false;

    public AutoSwap() {
        this.firstItemSetting =
                new ModeSetting("Первый предмет", "Шар", "Шар", "Золотое яблоко", "Щит", "Тотем")
                        .hidden(() -> !this.swapType.is("Двойной"));
        this.secondItemSetting =
                new ModeSetting("Второй предмет", "Шар", "Шар", "Золотое яблоко", "Щит", "Тотем")
                        .hidden(() -> !this.swapType.is("Двойной"));
        this.bind = new BindSettings("Кнопка", -1).hidden(() -> !this.swapType.is("Двойной"));
        this.vortexBind =
                new BindSettings("Свап на вихрь", -1).hidden(() -> !this.swapType.is("Двойной"));
        this.onlyEnchanted =
                new BooleanSetting("Только зачарованные тотемы", false)
                        .hidden(() -> !this.swapType.is("Двойной"));
        this.ignoreVortex =
                new BooleanSetting("Игнор Вихря", true).hidden(() -> !this.swapType.is("Двойной"));
        this.wheelBind =
                new BindSettings("Бинд колеса", -1).hidden(() -> !this.swapType.is("Колесо"));
        this.wheelSlots =
                new SliderSetting("Ячейки", 3.0, 3.0, 8.0, 1.0, true)
                        .hidden(() -> !this.swapType.is("Колесо"));
        this.slot1 = new StringSetting("Слот 1", "minecraft:air");
        this.slot1.hidden(() -> true);
        this.slot2 = new StringSetting("Слот 2", "minecraft:air");
        this.slot2.hidden(() -> true);
        this.slot3 = new StringSetting("Слот 3", "minecraft:air");
        this.slot3.hidden(() -> true);
        this.slot4 = new StringSetting("Слот 4", "minecraft:air");
        this.slot4.hidden(() -> true);
        this.slot5 = new StringSetting("Слот 5", "minecraft:air");
        this.slot5.hidden(() -> true);
        this.slot6 = new StringSetting("Слот 6", "minecraft:air");
        this.slot6.hidden(() -> true);
        this.slot7 = new StringSetting("Слот 7", "minecraft:air");
        this.slot7.hidden(() -> true);
        this.slot8 = new StringSetting("Слот 8", "minecraft:air");
        this.slot8.hidden(() -> true);
        this.addSettings(
                this.mode,
                this.swapType,
                this.firstItemSetting,
                this.secondItemSetting,
                this.bind,
                this.vortexBind,
                this.swaprender,
                this.onlyEnchanted,
                this.ignoreVortex,
                this.wheelBind,
                this.wheelSlots,
                this.slot1,
                this.slot2,
                this.slot3,
                this.slot4,
                this.slot5,
                this.slot6,
                this.slot7,
                this.slot8);
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (mc.player != null && mc.world != null) {
            if (this.bypassActive) {
                MoveComponent.stopTicks = 1;
                MoveComponent.stop = true;
                MovementManager.getInstance().lockMovement("AutoSwap");
                if (mc.currentScreen == null
                        && this.swapWatch.finished(20.0)
                        && !this.bypassSwapped
                        && this.bypassSlot != -1) {
                    if (mc.interactionManager != null) {
                        mc.interactionManager.clickSlot(
                                0, this.bypassSlot, 40, SlotActionType.SWAP, mc.player);
                    }

                    if (mc.getNetworkHandler() != null) {
                        mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(0));
                    }

                    if (this.swaprender.get()) {
                        ChatUtil.addText(this.buildSwapMessage(this.bypassItemText));
                    }

                    this.bypassSwapped = true;
                }

                if (this.swapWatch.finished(80.0)) {
                    MoveComponent.stop = false;
                    MoveComponent.stopTicks = 0;
                    MovementManager.getInstance().unlockMovement("AutoSwap");
                    this.bypassActive = false;
                    this.bypassSwapped = false;
                    this.bypassSlot = -1;
                }
            } else {
                this.checkBinds();
                if (this.swapType.is("Колесо")
                        && mc.currentScreen instanceof WheelScreen ws
                        && ws.isOwner(this)) {
                    boolean isHeld = this.wheelBind.key != -1 && this.wheelBind.isPressed();
                    if (!isHeld) {
                        ws.releaseAndSwap();
                    }
                }

                if (this.swap && this.hand) {
                    this.doSwapItem(this.firstItemSetting.get());
                    this.hand = false;
                }

                if (this.swap) {
                    this.doSwapItem(this.secondItemSetting.get());
                    this.hand = true;
                }
            }
        }
    }

    private void checkBinds() {
        if (!(mc.currentScreen instanceof ChatScreen)) {
            if (this.swapType.is("Колесо")) {
                boolean wheelPressed = this.wheelBind.key != -1 && this.wheelBind.isPressed();
                if (wheelPressed && !this.wasWheelPressed) {
                    if (mc.currentScreen == null) {
                        mc.setScreen(
                                new WheelScreen(
                                        this,
                                        this::getWheelSlotCount,
                                        this::getStackForIndex,
                                        idx -> {
                                            ItemStack s = this.getStackForIndex(idx);
                                            if (!s.isEmpty()) {
                                                this.performWheelSwap(s);
                                            }
                                        },
                                        this::setSlotString,
                                        idx -> this.setSlotString(idx, "minecraft:air")));
                    } else if (mc.currentScreen instanceof WheelScreen ws && ws.isOwner(this)) {
                        mc.setScreen(null);
                    }
                }

                this.wasWheelPressed = wheelPressed;
            }

            if (this.swapType.is("Двойной")) {
                boolean mainPressed = this.bind.key != -1 && this.bind.isPressed();
                if (mainPressed && !this.wasMainPressed) {
                    this.swap = true;
                }

                this.wasMainPressed = mainPressed;
                boolean vortexPressed = this.vortexBind.key != -1 && this.vortexBind.isPressed();
                if (vortexPressed && !this.wasVortexPressed) {
                    this.swapByName("Талисман вихря", "Талисман вихря");
                }

                this.wasVortexPressed = vortexPressed;
            }
        }
    }

    private void doSwapItem(String itemName) {
        switch (itemName) {
            case "Шар":
                this.swap(Items.PLAYER_HEAD, "Шар", false);
                break;
            case "Тотем":
                this.swap(Items.TOTEM_OF_UNDYING, "Тотем", this.onlyEnchanted.get());
                break;
            case "Золотое яблоко":
                this.swap(Items.GOLDEN_APPLE, "Золотое яблоко", false);
                break;
            case "Щит":
                this.swap(Items.SHIELD, "Щит", false);
        }
    }

    @Override
    public void onDisable() {
        this.swap = false;
        this.hand = false;
        this.bypassActive = false;
        this.bypassSwapped = false;
        this.bypassSlot = -1;
        this.wasMainPressed = false;
        this.wasVortexPressed = false;
        this.wasWheelPressed = false;
        if (mc.currentScreen instanceof WheelScreen ws && ws.isOwner(this)) {
            mc.setScreen(null);
        }

        MovementManager.getInstance().unlockMovement("AutoSwap");
        super.onDisable();
    }

    private ItemStack getStackFromSlot(int slot) {
        if (mc.player == null || slot < 0) {
            return ItemStack.EMPTY;
        } else if (slot == 45) {
            return mc.player.getOffHandStack();
        } else {
            int invIndex = slot >= 36 && slot <= 44 ? slot - 36 : slot;
            return invIndex >= 0 && invIndex < 36
                    ? mc.player.getInventory().getStack(invIndex)
                    : ItemStack.EMPTY;
        }
    }

    private Text getItemText(ItemStack stack, String fallbackName) {
        if (stack != null && !stack.isEmpty()) {
            Text nameComponent = stack.getName();
            String nameStr = nameComponent.getString();
            return nameStr != null && nameStr.contains("§") ? Text.of(nameStr) : nameComponent;
        } else {
            return Text.literal(fallbackName);
        }
    }

    private MutableText buildSwapMessage(Text itemText) {
        String str = "Свапнул на";
        int startColor = Renderer2D.ColorUtil.getClientColor1();
        int endColor = ColorUtil.darker(startColor, 2);
        MutableText gradientPrefix = Text.empty();

        for (int i = 0; i < "Свапнул на".length(); i++) {
            char c = "Свапнул на".charAt(i);
            MutableText letter = Text.literal(String.valueOf(c));
            float progress = (float) i / Math.max(1, "Свапнул на".length() - 1);
            int gradientColor = ColorUtil.getOverallColorFrom(startColor, endColor, progress);
            Style style =
                    Style.EMPTY
                            .withColor(TextColor.fromRgb(gradientColor & 16777215))
                            .withFormatting(Formatting.BOLD);
            letter.setStyle(style);
            gradientPrefix.append(letter);
        }

        return Text.empty().append(gradientPrefix).append(Text.literal(" ")).append(itemText);
    }

    private void swap(Item item, String fallbackName, boolean enchOnly) {
        if (this.bypassActive) {
            this.swap = false;
        } else {
            int slot = this.find(item, enchOnly);
            if (slot != -1 && slot != 45) {
                ItemStack stack = this.getStackFromSlot(slot);
                Text realItemName = this.getItemText(stack, fallbackName);
                MutableText msgText = this.buildSwapMessage(realItemName);
                if (this.mode.is("Обычный")) {
                    if (mc.interactionManager != null) {
                        mc.interactionManager.clickSlot(
                                0, slot, 40, SlotActionType.SWAP, mc.player);
                    }

                    if (mc.getNetworkHandler() != null) {
                        mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(0));
                    }

                    if (this.swaprender.get()) {
                        ChatUtil.addText(msgText);
                    }

                    this.swap = false;
                } else if (this.mode.is("Spookytime")) {
                    MovementManager.getInstance().lockMovement("AutoSwap");
                    this.bypassActive = true;
                    this.bypassSwapped = false;
                    this.bypassSlot = slot;
                    this.bypassItemText = realItemName;
                    this.swapWatch.reset();
                    this.swap = false;
                }
            } else {
                this.swap = false;
            }
        }
    }

    void performWheelSwap(ItemStack target) {
        if (target != null && !target.isEmpty()) {
            int slot = this.findBestMatchingSlot(target);
            if (slot != -1 && slot != 45) {
                ItemStack stack = this.getStackFromSlot(slot);
                Text realItemName = this.getItemText(stack, target.getName().getString());
                MutableText msgText = this.buildSwapMessage(realItemName);
                mc.setScreen(null);
                if (this.mode.is("Spookytime")) {
                    MovementManager.getInstance().lockMovement("AutoSwap");
                    this.bypassActive = true;
                    this.bypassSwapped = false;
                    this.bypassSlot = slot;
                    this.bypassItemText = realItemName;
                    this.swapWatch.reset();
                } else {
                    if (mc.interactionManager != null) {
                        mc.interactionManager.clickSlot(
                                0, slot, 40, SlotActionType.SWAP, mc.player);
                    }

                    if (mc.getNetworkHandler() != null) {
                        mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(0));
                    }

                    if (this.swaprender.get()) {
                        ChatUtil.addText(msgText);
                    }
                }
            }
        }
    }

    private int findBestMatchingSlot(ItemStack target) {
        if (mc.player != null && target != null && !target.isEmpty()) {
            ItemStack offhand = mc.player.getOffHandStack();
            int offhandScore = this.computeMatchScore(offhand, target);
            int bestSlot = -1;
            int bestScore = -1;

            for (int i = 0; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty() && stack.isOf(target.getItem())) {
                    if (this.ignoreVortex.get()) {
                        String name = stack.getName().getString();
                        if (name != null
                                && name.toLowerCase().contains("вихр")
                                && !target.getName().getString().toLowerCase().contains("вихр")) {
                            continue;
                        }
                    }

                    int score = this.computeMatchScore(stack, target);
                    if (score > bestScore) {
                        bestScore = score;
                        bestSlot = i < 9 ? i + 36 : i;
                    }
                }
            }

            if (offhandScore > 0 && offhandScore >= bestScore && offhandScore >= 500) {
                return 45;
            } else {
                return bestScore > 0 ? bestSlot : -1;
            }
        } else {
            return -1;
        }
    }

    private int computeMatchScore(ItemStack stack, ItemStack target) {
        if (stack == null || stack.isEmpty() || target == null || target.isEmpty()) {
            return 0;
        } else if (!stack.isOf(target.getItem())) {
            return 0;
        } else {
            int score = 10;
            if (ItemStack.areItemsAndComponentsEqual(stack, target)) {
                return 10000;
            } else {
                ProfileComponent targetProfile =
                        (ProfileComponent) target.get(DataComponentTypes.PROFILE);
                if (targetProfile != null) {
                    ProfileComponent stackProfile =
                            (ProfileComponent) stack.get(DataComponentTypes.PROFILE);
                    if (Objects.equals(targetProfile, stackProfile)) {
                        score += 5000;
                    } else {
                        score -= 3000;
                    }
                }

                Text targetCustomName = (Text) target.get(DataComponentTypes.CUSTOM_NAME);
                if (targetCustomName != null) {
                    Text stackCustomName = (Text) stack.get(DataComponentTypes.CUSTOM_NAME);
                    if (Objects.equals(targetCustomName, stackCustomName)) {
                        score += 3000;
                    } else {
                        String targetStr = target.getName().getString().toLowerCase().trim();
                        String stackStr = stack.getName().getString().toLowerCase().trim();
                        if (stackStr.equals(targetStr)) {
                            score += 2500;
                        } else if (!stackStr.contains(targetStr) && !targetStr.contains(stackStr)) {
                            score -= 1000;
                        } else {
                            score += 1500;
                        }
                    }
                } else {
                    String targetStr = target.getName().getString().toLowerCase().trim();
                    String stackStr = stack.getName().getString().toLowerCase().trim();
                    if (stackStr.equals(targetStr)) {
                        score += 1000;
                    }
                }

                LoreComponent targetLore = (LoreComponent) target.get(DataComponentTypes.LORE);
                if (targetLore != null) {
                    LoreComponent stackLore = (LoreComponent) stack.get(DataComponentTypes.LORE);
                    if (Objects.equals(targetLore, stackLore)) {
                        score += 2000;
                    }
                }

                PotionContentsComponent targetPotion =
                        (PotionContentsComponent) target.get(DataComponentTypes.POTION_CONTENTS);
                if (targetPotion != null) {
                    PotionContentsComponent stackPotion =
                            (PotionContentsComponent) stack.get(DataComponentTypes.POTION_CONTENTS);
                    if (Objects.equals(targetPotion, stackPotion)) {
                        score += 2000;
                    }
                }

                ItemEnchantmentsComponent targetEnch =
                        (ItemEnchantmentsComponent) target.get(DataComponentTypes.ENCHANTMENTS);
                if (targetEnch != null) {
                    ItemEnchantmentsComponent stackEnch =
                            (ItemEnchantmentsComponent) stack.get(DataComponentTypes.ENCHANTMENTS);
                    if (Objects.equals(targetEnch, stackEnch)) {
                        score += 1000;
                    }
                }

                NbtComponent targetData = (NbtComponent) target.get(DataComponentTypes.CUSTOM_DATA);
                if (targetData != null) {
                    NbtComponent stackData =
                            (NbtComponent) stack.get(DataComponentTypes.CUSTOM_DATA);
                    if (Objects.equals(targetData, stackData)) {
                        score += 3000;
                    }
                }

                return Math.max(1, score);
            }
        }
    }

    private void swapByName(String nameFilter, String displayName) {
        if (mc.player != null) {
            int slot = this.findByName(nameFilter);
            if (slot != -1) {
                ItemStack stack = this.getStackFromSlot(slot);
                Text realItemName = this.getItemText(stack, displayName);
                MutableText msgText = this.buildSwapMessage(realItemName);
                if (this.mode.is("Spookytime")) {
                    MovementManager.getInstance().lockMovement("AutoSwap");
                    this.bypassActive = true;
                    this.bypassSwapped = false;
                    this.bypassSlot = slot;
                    this.bypassItemText = realItemName;
                    this.swapWatch.reset();
                } else {
                    if (mc.interactionManager != null) {
                        mc.interactionManager.clickSlot(
                                0, slot, 40, SlotActionType.SWAP, mc.player);
                    }

                    if (mc.getNetworkHandler() != null) {
                        mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(0));
                    }

                    if (this.swaprender.get()) {
                        ChatUtil.addText(msgText);
                    }
                }
            }
        }
    }

    private int find(Item item, boolean enchOnly) {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (stack.isOf(item)) {
                    if (this.ignoreVortex.get()) {
                        String name = stack.getName().getString();
                        if (name != null && name.toLowerCase().contains("вихр")) {
                            continue;
                        }
                    }

                    if (item != Items.TOTEM_OF_UNDYING || !enchOnly || stack.hasEnchantments()) {
                        return i < 9 ? i + 36 : i;
                    }
                }
            }

            ItemStack offhand = mc.player.getOffHandStack();
            return offhand.isOf(item)
                            && (item != Items.TOTEM_OF_UNDYING
                                    || !enchOnly
                                    || offhand.hasEnchantments())
                    ? 45
                    : -1;
        }
    }

    private int findByName(String filter) {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty()) {
                    String name = stack.getName().getString();
                    if (name != null && name.toLowerCase().contains(filter.toLowerCase())) {
                        return i < 9 ? i + 36 : i;
                    }
                }
            }

            return -1;
        }
    }

    int getWheelSlotCount() {
        return MathHelper.clamp((int) Math.round(this.wheelSlots.get()), 3, 8);
    }

    ItemStack getStackForIndex(int index) {
        List<StringSetting> s = this.getSlots();
        if (index >= 0 && index < s.size()) {
            String raw = s.get(index).get();
            return ItemStorageUtil.decode(raw);
        } else {
            return ItemStack.EMPTY;
        }
    }

    void setSlotString(int index, String value) {
        List<StringSetting> s = this.getSlots();
        if (index >= 0 && index < s.size()) {
            s.get(index).set(value);

            try {
                if (Diadlo.get != null && Diadlo.get.configManager != null) {
                    Diadlo.get.configManager.autoSave();
                }
            } catch (Throwable var5) {
            }
        }
    }

    private List<StringSetting> getSlots() {
        List<StringSetting> list = new ArrayList<>();
        list.add(this.slot1);
        list.add(this.slot2);
        list.add(this.slot3);
        list.add(this.slot4);
        list.add(this.slot5);
        list.add(this.slot6);
        list.add(this.slot7);
        list.add(this.slot8);
        return list;
    }
}
