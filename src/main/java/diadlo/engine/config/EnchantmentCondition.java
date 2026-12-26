package diadlo.engine.config;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import net.minecraft.text.Text;

import diadlo.engine.autobuy.ItemType;
import diadlo.engine.core.Interface;
import diadlo.engine.render.AnimationUtil;

public class EnchantmentCondition implements Condition {
    private final AnimationUtil a = new AnimationUtil();
    private final RegistryKey<Enchantment> b;
    private ItemType c;
    private int d;

    @Override
    public AnimationUtil a() {
        return this.a;
    }

    public RegistryKey<Enchantment> i() {
        return this.b;
    }

    @Override
    public void a(ItemType type) {
        this.c = type;
    }

    @Override
    public ItemType h() {
        return this.c;
    }

    @Override
    public void a(int requiredLevel) {
        this.d = requiredLevel;
    }

    @Override
    public int g() {
        return this.d;
    }

    public EnchantmentCondition(RegistryKey<Enchantment> key) {
        this(key, 0, ItemType.ON);
    }

    public EnchantmentCondition(RegistryKey<Enchantment> key, int requiredLevel) {
        this(key, requiredLevel, ItemType.ON);
    }

    public EnchantmentCondition(RegistryKey<Enchantment> key, int requiredLevel, ItemType type) {
        this.b = key;
        this.c = type;
        this.d = type == ItemType.ON ? this.c(requiredLevel) : requiredLevel;
    }

    @Override
    public String f() {
        return this.b.getValue().toString();
    }

    @Override
    public boolean b() {
        return this.c != ItemType.OFF;
    }

    @Override
    public void a(boolean enabled) {
        this.c = enabled ? ItemType.ON : ItemType.OFF;
    }

    @Override
    public boolean c() {
        return this.d > 0;
    }

    @Override
    public boolean d() {
        return this.c == ItemType.DENY;
    }

    @Override
    public void b(int delta) {
        if (this.c == ItemType.ON && this.d != 0) {
            this.d = Math.max(1, this.c(this.d + delta));
        }
    }

    public boolean a(ItemStack stack) {
        if (this.c == ItemType.OFF) {
            return true;
        } else if (Interface.aM_.world == null) {
            return true;
        } else {
            Reference<Enchantment> entry =
                    Interface.aM_
                            .world
                            .getRegistryManager()
                            .getOrThrow(RegistryKeys.ENCHANTMENT)
                            .getOrThrow(this.b);
            ItemEnchantmentsComponent enchantments =
                    (ItemEnchantmentsComponent)
                            stack.getOrDefault(
                                    DataComponentTypes.ENCHANTMENTS,
                                    ItemEnchantmentsComponent.DEFAULT);
            int level = enchantments.getLevel(entry);
            int threshold = this.d == 0 ? 1 : this.d;
            return this.c == ItemType.DENY
                    ? level < threshold
                    : !enchantments.isEmpty() && level >= threshold;
        }
    }

    @Override
    public String e() {
        return Text.translatable(
                                "enchantment."
                                        + this.b.getValue().getNamespace()
                                        + "."
                                        + this.b.getValue().getPath().replace("/", "."))
                        .getString()
                + (this.d == 0 ? "" : " " + this.d);
    }

    private int c(int level) {
        if (level <= 0) {
            return 0;
        } else if (Interface.aM_.world != null
                && Interface.aM_
                        .world
                        .getRegistryManager()
                        .getOrThrow(RegistryKeys.ENCHANTMENT)
                        .contains(this.b)) {
            int max;
            if (this.b.equals(Enchantments.SHARPNESS)) {
                max = 7;
            } else if (!this.b.equals(Enchantments.PROTECTION)
                    && !this.b.equals(Enchantments.FIRE_PROTECTION)) {
                max =
                        ((Enchantment)
                                        Interface.aM_
                                                .world
                                                .getRegistryManager()
                                                .getOrThrow(RegistryKeys.ENCHANTMENT)
                                                .getOrThrow(this.b)
                                                .value())
                                .getMaxLevel();
            } else {
                max = 5;
            }

            return Math.max(1, Math.min(max, level));
        } else {
            return level;
        }
    }
}
