package diadlo.utils.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Environment(EnvType.CLIENT)
public class TrackedPlayerInventory {
    private String name;
    private UUID uuid;
    private ItemStack helmet = ItemStack.EMPTY;
    private ItemStack chestplate = ItemStack.EMPTY;
    private ItemStack leggings = ItemStack.EMPTY;
    private ItemStack boots = ItemStack.EMPTY;
    private ItemStack mainHand = ItemStack.EMPTY;
    private ItemStack offHand = ItemStack.EMPTY;
    private final List<ItemStack> observedItems = Collections.synchronizedList(new ArrayList<>());
    private long lastSeenTime = System.currentTimeMillis();
    private float health = 20.0F;
    private float maxHealth = 20.0F;
    private float absorption = 0.0F;

    public TrackedPlayerInventory(String name, UUID uuid) {
        this.name = name;
        this.uuid = uuid;
    }

    public ItemStack getArmor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> this.helmet;
            case CHEST -> this.chestplate;
            case LEGS -> this.leggings;
            case FEET -> this.boots;
            default -> ItemStack.EMPTY;
        };
    }

    public void updateEquipment(EquipmentSlot slot, ItemStack stack) {
        ItemStack copy = stack != null && !stack.isEmpty() ? stack.copy() : ItemStack.EMPTY;
        switch (slot) {
            case HEAD:
                this.helmet = copy;
                break;
            case CHEST:
                this.chestplate = copy;
                break;
            case LEGS:
                this.leggings = copy;
                break;
            case FEET:
                this.boots = copy;
                break;
            case MAINHAND:
                this.mainHand = copy;
                if (!copy.isEmpty()) {
                    this.recordObservedItem(copy);
                }
                break;
            case OFFHAND:
                this.offHand = copy;
                if (!copy.isEmpty()) {
                    this.recordObservedItem(copy);
                }
        }
    }

    public void updateFromWorldPlayer(PlayerEntity player) {
        if (player != null) {
            this.uuid = player.getUuid();
            this.name = player.getName().getString();
            this.health = player.getHealth();
            this.maxHealth = player.getMaxHealth();
            this.absorption = player.getAbsorptionAmount();
            this.lastSeenTime = System.currentTimeMillis();
            this.helmet = player.getEquippedStack(EquipmentSlot.HEAD).copy();
            this.chestplate = player.getEquippedStack(EquipmentSlot.CHEST).copy();
            this.leggings = player.getEquippedStack(EquipmentSlot.LEGS).copy();
            this.boots = player.getEquippedStack(EquipmentSlot.FEET).copy();
            ItemStack currentMain = player.getMainHandStack();
            if (!currentMain.isEmpty()) {
                this.mainHand = currentMain.copy();
                this.recordObservedItem(currentMain);
            } else {
                this.mainHand = ItemStack.EMPTY;
            }

            ItemStack currentOff = player.getOffHandStack();
            if (!currentOff.isEmpty()) {
                this.offHand = currentOff.copy();
                this.recordObservedItem(currentOff);
            } else {
                this.offHand = ItemStack.EMPTY;
            }
        }
    }

    public void syncFromLocalPlayer(PlayerEntity player) {
        if (player != null) {
            this.updateFromWorldPlayer(player);

            for (int i = 0; i < player.getInventory().size(); i++) {
                ItemStack stack = player.getInventory().getStack(i);
                if (!stack.isEmpty()) {
                    this.recordObservedItem(stack);
                }
            }
        }
    }

    public void recordObservedItem(ItemStack stack) {
        if (stack != null
                && !stack.isEmpty()
                && stack.getItem() != Items.DRAGON_HEAD
                && stack.getItem() != Items.PLAYER_HEAD) {
            synchronized (this.observedItems) {
                for (ItemStack existing : this.observedItems) {
                    if (isSameItem(existing, stack)) {
                        if (stack.getCount() > existing.getCount()) {
                            existing.setCount(stack.getCount());
                        }

                        return;
                    }
                }

                this.observedItems.add(stack.copy());
            }
        }
    }

    public static boolean isSameItem(ItemStack a, ItemStack b) {
        if (a == null || b == null) {
            return a == b;
        } else if (!a.isEmpty() && !b.isEmpty()) {
            return a.getItem() != b.getItem() ? false : ItemStack.areItemsAndComponentsEqual(a, b);
        } else {
            return a.isEmpty() == b.isEmpty();
        }
    }

    public String getName() {
        return this.name;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public ItemStack getHelmet() {
        return this.helmet;
    }

    public ItemStack getChestplate() {
        return this.chestplate;
    }

    public ItemStack getLeggings() {
        return this.leggings;
    }

    public ItemStack getBoots() {
        return this.boots;
    }

    public ItemStack getMainHand() {
        return this.mainHand;
    }

    public ItemStack getOffHand() {
        return this.offHand;
    }

    public List<ItemStack> getObservedItems() {
        return this.observedItems;
    }

    public long getLastSeenTime() {
        return this.lastSeenTime;
    }

    public float getHealth() {
        return this.health;
    }

    public float getMaxHealth() {
        return this.maxHealth;
    }

    public float getAbsorption() {
        return this.absorption;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setHelmet(ItemStack helmet) {
        this.helmet = helmet;
    }

    public void setChestplate(ItemStack chestplate) {
        this.chestplate = chestplate;
    }

    public void setLeggings(ItemStack leggings) {
        this.leggings = leggings;
    }

    public void setBoots(ItemStack boots) {
        this.boots = boots;
    }

    public void setMainHand(ItemStack mainHand) {
        this.mainHand = mainHand;
    }

    public void setOffHand(ItemStack offHand) {
        this.offHand = offHand;
    }

    public void setLastSeenTime(long lastSeenTime) {
        this.lastSeenTime = lastSeenTime;
    }

    public void setHealth(float health) {
        this.health = health;
    }

    public void setMaxHealth(float maxHealth) {
        this.maxHealth = maxHealth;
    }

    public void setAbsorption(float absorption) {
        this.absorption = absorption;
    }
}
