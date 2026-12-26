package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.lifecycle.ClientTickEvent;
import diadlo.event.player.AttackEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;

import java.util.HashMap;
import java.util.Map;

@IModule(
        name = "ItemsCooldown",
        description =
                "Отображает оставшееся время восстановления для предметов, имеющих перезарядку",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ItemsCooldown extends Module {
    private final MultiBooleanSetting items =
            new MultiBooleanSetting(
                    "Применять на",
                    new BooleanSetting("Золотое яблоко", true),
                    new BooleanSetting("Золотое зачарованное яблоко", true),
                    new BooleanSetting("Эндер жемчуг", true),
                    new BooleanSetting("Хорус", true));
    private final SliderSetting gapple =
            new SliderSetting("Задержка золотого яблока", 4.5, 0.5, 15.0, 0.05);
    private final SliderSetting encgapple =
            new SliderSetting("Задержка золотого зачарованного яблока", 4.5, 0.5, 15.0, 0.05);
    private final SliderSetting pearl =
            new SliderSetting("Задержка эндер жемчуга", 14.05, 0.5, 15.0, 0.05);
    private final SliderSetting chorus = new SliderSetting("Задержка хоруса", 2.3, 0.5, 15.0, 0.05);
    private final BooleanSetting onlypvp = new BooleanSetting("Только при пвп", false);
    private final Map<Item, Long> cooldowns = new HashMap<>();
    private final Map<Item, Integer> lastItemCounts = new HashMap<>();
    private long lastPvPTime = 0L;

    public ItemsCooldown() {
        this.addSettings(
                this.items, this.gapple, this.encgapple, this.pearl, this.chorus, this.onlypvp);
    }

    public static ItemsCooldown getInstance() {
        return Diadlo.get != null && Diadlo.get.manager != null
                ? Diadlo.get.manager.get(ItemsCooldown.class)
                : null;
    }

    @EventInit
    public void onAttack(AttackEvent event) {
        this.lastPvPTime = System.currentTimeMillis();
    }

    @EventInit
    public void onTick(ClientTickEvent event) {
        if (mc.player != null && mc.world != null) {
            boolean inPvP =
                    !this.onlypvp.get() || System.currentTimeMillis() - this.lastPvPTime < 10000L;
            Item[] tracked =
                    new Item[] {
                        Items.GOLDEN_APPLE,
                        Items.ENCHANTED_GOLDEN_APPLE,
                        Items.ENDER_PEARL,
                        Items.CHORUS_FRUIT
                    };

            for (Item item : tracked) {
                if (this.isItemTracked(item)) {
                    int count = this.getItemCount(item);
                    Integer lastCount = this.lastItemCounts.get(item);
                    if (lastCount != null && count < lastCount && inPvP) {
                        float durSec = this.getCooldownDuration(item);
                        if (durSec > 0.0F) {
                            this.cooldowns.put(item, System.currentTimeMillis());
                        }
                    }

                    this.lastItemCounts.put(item, count);
                }
            }

            long now = System.currentTimeMillis();
            this.cooldowns
                    .entrySet()
                    .removeIf(
                            entry -> {
                                float dur = this.getCooldownDuration(entry.getKey()) * 1000.0F;
                                return (float) (now - entry.getValue()) >= dur;
                            });
        } else {
            this.cooldowns.clear();
            this.lastItemCounts.clear();
        }
    }

    private int getItemCount(Item item) {
        if (mc.player == null) {
            return 0;
        } else {
            int count = 0;

            for (int i = 0; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty() && stack.isOf(item)) {
                    count += stack.getCount();
                }
            }

            ItemStack offhand = mc.player.getOffHandStack();
            if (!offhand.isEmpty() && offhand.isOf(item)) {
                count += offhand.getCount();
            }

            return count;
        }
    }

    public boolean isItemTracked(Item item) {
        if (item == Items.GOLDEN_APPLE) {
            return this.items.is("Золотое яблоко");
        } else if (item == Items.ENCHANTED_GOLDEN_APPLE) {
            return this.items.is("Золотое зачарованное яблоко");
        } else if (item == Items.ENDER_PEARL) {
            return this.items.is("Эндер жемчуг");
        } else {
            return item == Items.CHORUS_FRUIT ? this.items.is("Хорус") : false;
        }
    }

    public float getCooldownDuration(Item item) {
        if (item == Items.GOLDEN_APPLE) {
            return this.gapple.get().floatValue();
        } else if (item == Items.ENCHANTED_GOLDEN_APPLE) {
            return this.encgapple.get().floatValue();
        } else if (item == Items.ENDER_PEARL) {
            return this.pearl.get().floatValue();
        } else {
            return item == Items.CHORUS_FRUIT ? this.chorus.get().floatValue() : 0.0F;
        }
    }

    public float getCooldownProgress(Item item) {
        if (!this.isEnable()) {
            return 0.0F;
        } else {
            Long start = this.cooldowns.get(item);
            if (start == null) {
                return 0.0F;
            } else {
                float dur = this.getCooldownDuration(item) * 1000.0F;
                if (dur <= 0.0F) {
                    return 0.0F;
                } else {
                    long elapsed = System.currentTimeMillis() - start;
                    if ((float) elapsed >= dur) {
                        this.cooldowns.remove(item);
                        return 0.0F;
                    } else {
                        return 1.0F - (float) elapsed / dur;
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.cooldowns.clear();
        this.lastItemCounts.clear();
    }
}
