package diadlo.engine.config;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;

import diadlo.engine.autobuy.ItemFilter;
import diadlo.engine.autobuy.ItemType;

import java.util.ArrayList;
import java.util.List;

public class EnchantmentProcessor implements ItemFilter {
    private final List<EnchantmentCondition> a = new ArrayList<>();

    public List<EnchantmentCondition> b() {
        return this.a;
    }

    public EnchantmentProcessor a(EnchantmentCondition condition) {
        this.a.add(condition);
        return this;
    }

    public EnchantmentProcessor a(RegistryKey<Enchantment> key) {
        return this.a(new EnchantmentCondition(key));
    }

    public EnchantmentProcessor a(RegistryKey<Enchantment> key, int requiredLevel) {
        return this.a(new EnchantmentCondition(key, requiredLevel));
    }

    public EnchantmentProcessor b(RegistryKey<Enchantment> key) {
        return this.a(new EnchantmentCondition(key, 0, ItemType.DENY));
    }

    public EnchantmentProcessor b(RegistryKey<Enchantment> key, int maxLevel) {
        return this.a(new EnchantmentCondition(key, maxLevel, ItemType.DENY));
    }

    public EnchantmentProcessor a() {
        return this.b(Enchantments.PROTECTION)
                .b(Enchantments.SHARPNESS)
                .b(Enchantments.KNOCKBACK)
                .b(Enchantments.FIRE_ASPECT);
    }

    @Override
    public boolean a(ItemStack stack) {
        return this.a.stream().allMatch(condition -> condition.a(stack));
    }
}
