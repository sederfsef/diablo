package diadlo.engine.autobuy;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

@Environment(EnvType.CLIENT)
public class AutoBuyItem {
    private Item item;
    private final String name;
    private ItemStack stack;
    private boolean enabled;
    private long maxPrice = 0L;
    private String searchQuery = null;
    private Predicate<ItemStack> customMatcher = null;
    private final Map<String, Integer> requiredEnchantments = new HashMap<>();
    private final List<String> requiredLoreKeywords = new ArrayList<>();

    public AutoBuyItem(Item item, String name, boolean enabled) {
        this.item = item;
        this.name = name;
        this.enabled = enabled;
        this.stack = item != null ? new ItemStack(item) : ItemStack.EMPTY;
    }

    public AutoBuyItem(ItemStack stack, String name, boolean enabled) {
        this.item = stack != null ? stack.getItem() : null;
        this.name = name;
        this.enabled = enabled;
        this.stack = stack != null ? stack : ItemStack.EMPTY;
    }

    public void setItem(Item item) {
        this.item = item;
        if ((this.stack == null || this.stack.isEmpty()) && item != null && item != Items.AIR) {
            this.stack = new ItemStack(item);
        }
    }

    public Map<String, Integer> getRequiredEnchantments() {
        return this.requiredEnchantments;
    }

    public AutoBuyItem addRequiredEnchantment(String name, int level) {
        if (name != null && !name.isEmpty() && level > 0) {
            this.requiredEnchantments.put(name.toLowerCase(Locale.ROOT), level);
        }

        return this;
    }

    public List<String> getRequiredLoreKeywords() {
        return this.requiredLoreKeywords;
    }

    public AutoBuyItem addRequiredLoreKeyword(String keyword) {
        if (keyword != null && !keyword.isEmpty()) {
            String lower = keyword.toLowerCase(Locale.ROOT);
            if (!this.requiredLoreKeywords.contains(lower)) {
                this.requiredLoreKeywords.add(lower);
            }
        }

        return this;
    }

    public void setStack(ItemStack stack) {
        this.stack = stack != null ? stack : ItemStack.EMPTY;
        if (stack != null && !stack.isEmpty()) {
            this.item = stack.getItem();
        }
    }

    public ItemStack getStack() {
        if ((this.stack == null || this.stack.isEmpty())
                && this.item != null
                && this.item != Items.AIR) {
            this.stack = new ItemStack(this.item);
        }

        return this.stack;
    }

    public Item getItem() {
        if (this.item != null && this.item != Items.AIR) {
            return this.item;
        } else {
            return this.stack != null && !this.stack.isEmpty() ? this.stack.getItem() : null;
        }
    }

    public String getName() {
        return this.name;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public long getMaxPrice() {
        return this.maxPrice;
    }

    public void setMaxPrice(long maxPrice) {
        this.maxPrice = maxPrice;
    }

    public String getSearchQuery() {
        return this.searchQuery;
    }

    public AutoBuyItem searchQuery(String query) {
        this.searchQuery = query == null ? null : query.trim();
        return this;
    }

    public Predicate<ItemStack> getCustomMatcher() {
        return this.customMatcher;
    }

    public AutoBuyItem setCustomMatcher(Predicate<ItemStack> matcher) {
        this.customMatcher = matcher;
        return this;
    }

    public void setMaxPriceFromString(String priceText) {
        if (priceText == null) {
            this.maxPrice = 0L;
        } else {
            String digits = priceText.replaceAll("[^0-9]", "");
            if (digits.isEmpty()) {
                this.maxPrice = 0L;
            } else {
                try {
                    this.maxPrice = Long.parseLong(digits);
                } catch (NumberFormatException var4) {
                    this.maxPrice = 0L;
                }
            }
        }
    }
}
