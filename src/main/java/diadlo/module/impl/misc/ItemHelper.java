package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.Diadlo;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.TitleSetting;
import diadlo.ui.gui.animate.AnimationUtil;
import diadlo.utils.player.InventoryUtil;
import diadlo.utils.render.ColorUtil;

import java.util.List;

@IModule(
        name = "ItemHelper",
        description = "Позволяет подсвечивать полезные предметы и просматривать компоненты",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ItemHelper extends Module {
    private final TitleSetting healthTitle = new TitleSetting("Здоровье");
    public final BooleanSetting show_instant_health =
            new BooleanSetting("Подсвечивать зелье исцеления", false);
    public final HueSetting color_instant_health =
            new HueSetting("Цвет подсветки зелья исцеления", 88.0F, 0.83F, 1.0F)
                    .hidden(() -> !this.show_instant_health.get());
    public final BooleanSetting show_enchant_golden_apple =
            new BooleanSetting("Подсвечивать чарки", false);
    public final HueSetting color_enchant_golden_apple =
            new HueSetting("Цвет подсветки чарки", 4.0F, 0.42F, 1.0F)
                    .hidden(() -> !this.show_enchant_golden_apple.get());
    public final BooleanSetting show_golden_apple =
            new BooleanSetting("Подсвечивать золотые яблоки", false);
    public final HueSetting color_golden_apple =
            new HueSetting("Цвет подсветки золотого яблока", 17.0F, 0.63F, 0.92F)
                    .hidden(() -> !this.show_golden_apple.get());
    private final TitleSetting otherTitle = new TitleSetting("Остальное");
    public final BooleanSetting decreaseCooldown =
            new BooleanSetting("Уменьшать задержку на предметы", false);
    public final BooleanSetting show_nbt = new BooleanSetting("Отображать nbt предметов", false);
    private final AnimationUtil anim = new AnimationUtil(0.0F, 4.0F);

    public ItemHelper() {
        this.addSettings(this.healthTitle, this.show_instant_health, this.color_instant_health, this.show_enchant_golden_apple, this.color_enchant_golden_apple, this.show_golden_apple, this.color_golden_apple);
    }

    public static ItemHelper getInstance() {
        return Diadlo.get != null && Diadlo.get.manager != null
                ? Diadlo.get.manager.get(ItemHelper.class)
                : null;
    }

    public int getItemHighlightColor(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        } else if (this.show_enchant_golden_apple.get()
                && stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
            return this.color_enchant_golden_apple.getRGBAWithAlpha();
        } else if (this.show_golden_apple.get() && stack.isOf(Items.GOLDEN_APPLE)) {
            return this.color_golden_apple.getRGBAWithAlpha();
        } else {
            return this.show_instant_health.get()
                            && InventoryUtil.stackHasAnyEffect(
                                    stack, true, true, false, StatusEffects.INSTANT_HEALTH)
                    ? this.color_instant_health.getRGBAWithAlpha()
                    : 0;
        }
    }

    public void renderHighlight(DrawContext context, ItemStack stack, int x, int y) {
        if (this.isEnable() && stack != null && !stack.isEmpty()) {
            int color = this.getItemHighlightColor(stack);
            if (color != 0) {
                float pulse = (float) ((Math.sin(System.currentTimeMillis() * 0.005) + 1.0) * 0.5);
                int alpha = (int) (140.0F + pulse * 105.0F);
                int finalColor = ColorUtil.applyOpacity(color, alpha);
                context.fill(x, y, x + 16, y + 16, finalColor);
            }
        }
    }

    public static void appendNbtTooltip(ItemStack stack, List<Text> tooltip) {
        ItemHelper helper = getInstance();
        if (helper != null
                && helper.isEnable()
                && helper.show_nbt.get()
                && stack != null
                && tooltip != null) {
            NbtComponent customData = (NbtComponent) stack.get(DataComponentTypes.CUSTOM_DATA);
            if (customData != null && !customData.isEmpty()) {
                NbtCompound nbt = customData.copyNbt();
                tooltip.add(Text.empty());
                tooltip.add(Text.literal("NBT Custom Data:").formatted(Formatting.DARK_GRAY));
                addNbtLines(tooltip, nbt, 1);
            } else {
                ComponentMap components = stack.getComponents();
                if (components != null && !components.isEmpty()) {
                    tooltip.add(Text.empty());
                    tooltip.add(Text.literal("Components:").formatted(Formatting.DARK_GRAY));

                    for (ComponentType<?> type : components.getTypes()) {
                        String name = type.toString();
                        if (name.contains(":")) {
                            name = name.substring(name.indexOf(58) + 1);
                        }

                        tooltip.add(Text.literal("  - " + name).formatted(Formatting.DARK_GRAY));
                    }
                }
            }
        }
    }

    private static void addNbtLines(List<Text> tooltip, NbtCompound nbt, int depth) {
        String indent = "  ".repeat(depth);

        for (String key : nbt.getKeys()) {
            NbtElement elem = nbt.get(key);
            String typeName =
                    elem != null
                            ? elem.getClass().getSimpleName().replace("Nbt", "").toLowerCase()
                            : "unknown";
            tooltip.add(
                    Text.literal(indent + "- " + typeName + ": " + key)
                            .formatted(Formatting.DARK_GRAY));
            if (elem instanceof NbtCompound subCompound && depth < 3) {
                addNbtLines(tooltip, subCompound, depth + 1);
            }
        }
    }
}
