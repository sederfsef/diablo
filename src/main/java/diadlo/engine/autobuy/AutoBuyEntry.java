package diadlo.engine.autobuy;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import diadlo.engine.config.DescriptionProcessor;
import diadlo.engine.config.EnchantmentProcessor;
import diadlo.engine.config.PotionCondition;
import diadlo.engine.config.PotionProcessor;

import java.util.List;
import java.util.Optional;

public enum AutoBuyEntry {
    POPPER_POTION(
            "[★] Хлопушка",
            Items.SPLASH_POTION,
            new PotionProcessor()
                    .a(new PotionCondition(StatusEffects.RESISTANCE, 10, 100))
                    .a(new PotionCondition(StatusEffects.STRENGTH, 5, 60))
                    .a(new PotionCondition(StatusEffects.ABSORPTION, 10, 100))
                    .a(new PotionCondition(StatusEffects.FIRE_RESISTANCE, 1, 3600)),
            16711680),
    HOLY_WATER(
            "[★] Святая вода",
            Items.SPLASH_POTION,
            new PotionProcessor()
                    .a(new PotionCondition(StatusEffects.HERO_OF_THE_VILLAGE, 2, 900))
                    .a(new PotionCondition(StatusEffects.REGENERATION, 2, 12000))
                    .a(new PotionCondition(StatusEffects.HASTE, 2, 0)),
            16777215),
    RAGE_POTION(
            "[★] Зелье Гнева",
            Items.SPLASH_POTION,
            new PotionProcessor()
                    .a(new PotionCondition(StatusEffects.STRENGTH, 5, 600))
                    .a(new PotionCondition(StatusEffects.RESISTANCE, 4, 600)),
            10040115),
    PALLADIN_POTION(
            "[★] Зелье Палладина",
            Items.SPLASH_POTION,
            new PotionProcessor()
                    .a(new PotionCondition(StatusEffects.HEALTH_BOOST, 1, 12000))
                    .a(new PotionCondition(StatusEffects.SATURATION, 1, 12000))
                    .a(new PotionCondition(StatusEffects.SPEED, 3, 1200))
                    .a(new PotionCondition(StatusEffects.REGENERATION, 1, 18000)),
            65535),
    ASSASSIN_POTION(
            "[★] Зелье Ассасина",
            Items.SPLASH_POTION,
            new PotionProcessor()
                    .a(new PotionCondition(StatusEffects.STRENGTH, 4, 1200))
                    .a(new PotionCondition(StatusEffects.STRENGTH, 3, 6000))
                    .a(new PotionCondition(StatusEffects.SPEED, 1, 1200))
                    .a(new PotionCondition(StatusEffects.INVISIBILITY, 2, 0)),
            3355443),
    RADIATION_POTION(
            "[★] Зелье Радиации",
            Items.SPLASH_POTION,
            new PotionProcessor()
                    .a(new PotionCondition(StatusEffects.SLOWNESS, 2, 60))
                    .a(new PotionCondition(StatusEffects.POISON, 2, 60))
                    .a(new PotionCondition(StatusEffects.RESISTANCE, 3, 60))
                    .a(new PotionCondition(StatusEffects.MINING_FATIGUE, 5, 60))
                    .a(new PotionCondition(StatusEffects.FIRE_RESISTANCE, 1, 60)),
            3329330),
    SLEEPING_PILL(
            "[★] Снотворное",
            Items.SPLASH_POTION,
            new PotionProcessor()
                    .a(new PotionCondition(StatusEffects.SLOWNESS, 2, 1800))
                    .a(new PotionCondition(StatusEffects.WEAKNESS, 2, 100))
                    .a(new PotionCondition(StatusEffects.POISON, 3, 1800))
                    .a(new PotionCondition(StatusEffects.ABSORPTION, 1, 100)),
            4737096),
    TRAP(
            "[★] Трапка",
            Items.RESPAWN_ANCHOR,
            new DescriptionProcessor().a("Каст: Нерушимая клетка")),
    CLEAR_DUST(
            "[★] Явная пыль",
            Items.GLOWSTONE_DUST,
            new DescriptionProcessor().a("Каст: Световая вспышка")),
    SNOWBALL(
            "[★] Снежок заморозка",
            Items.SNOWBALL,
            new DescriptionProcessor().a("Каст: Ледяная сфера")),
    GOD_AURA(
            "[★] Божья аура",
            Items.TOTEM_OF_UNDYING,
            new DescriptionProcessor().a("Каст: Божественная аура")),
    DISORIENTATION(
            "[★] Дезориентация", Items.SUGAR, new DescriptionProcessor().a("Каст: Звуковая волна")),
    STRATUM(
            "[★] Пласт",
            Items.DRIED_KELP_BLOCK,
            new DescriptionProcessor().a("Каст: Нерушимая стена"));

    private final String displayName;
    private final Item item;
    private final EnchantmentProcessor enchantmentProcessor;
    private final DescriptionProcessor descriptionProcessor;
    private final PotionProcessor potionProcessor;
    private final int color;

    private AutoBuyEntry(String displayName, Item item, DescriptionProcessor descriptionProcessor) {
        this(displayName, item, null, descriptionProcessor, null, 16777215);
    }

    private AutoBuyEntry(
            String displayName, Item item, PotionProcessor potionProcessor, int color) {
        this(displayName, item, null, null, potionProcessor, color);
    }

    private AutoBuyEntry(
            String displayName,
            Item item,
            EnchantmentProcessor enchantmentProcessor,
            DescriptionProcessor descriptionProcessor,
            PotionProcessor potionProcessor,
            int color) {
        this.displayName = displayName;
        this.item = item;
        this.enchantmentProcessor = enchantmentProcessor;
        this.descriptionProcessor = descriptionProcessor;
        this.potionProcessor = potionProcessor;
        this.color = color;
    }

    public String b() {
        return this.displayName;
    }

    public Item d() {
        return this.item;
    }

    public ItemStack a() {
        ItemStack stack = new ItemStack(this.item);
        if (this.potionProcessor != null) {
            List<StatusEffectInstance> effects =
                    this.potionProcessor.a().stream()
                            .map(
                                    cond ->
                                            new StatusEffectInstance(
                                                    cond.a(), cond.c(), Math.max(cond.b() - 1, 0)))
                            .toList();
            stack.set(
                    DataComponentTypes.POTION_CONTENTS,
                    new PotionContentsComponent(
                            Optional.empty(), Optional.of(this.color), effects, Optional.empty()));
        }

        return stack;
    }

    public boolean a(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            if (stack.getItem() != this.item) {
                return false;
            } else if (this.potionProcessor != null) {
                if (this.potionProcessor.a(stack)) {
                    return true;
                } else {
                    String name = stack.getName().getString().toLowerCase();
                    String search = this.displayName.replace("[★] ", "").trim().toLowerCase();
                    return name.contains(search);
                }
            } else if (this.descriptionProcessor != null && !this.descriptionProcessor.a(stack)) {
                String name = stack.getName().getString().toLowerCase();
                String search = this.displayName.replace("[★] ", "").trim().toLowerCase();
                return name.contains(search);
            } else {
                return true;
            }
        } else {
            return false;
        }
    }
}
