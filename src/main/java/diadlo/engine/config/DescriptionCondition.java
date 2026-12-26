package diadlo.engine.config;

import net.minecraft.item.Item.TooltipContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;

import diadlo.engine.autobuy.ItemType;
import diadlo.engine.core.Interface;
import diadlo.engine.render.AnimationUtil;
import diadlo.engine.util.MathUtil;

import java.util.stream.Collectors;

public class DescriptionCondition implements Condition {
    private final AnimationUtil a = new AnimationUtil();
    private final String b;
    private ItemType c;
    private int d;

    @Override
    public AnimationUtil a() {
        return this.a;
    }

    public String i() {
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

    public DescriptionCondition(String description) {
        this(description, 0, ItemType.ON);
    }

    public DescriptionCondition(String description, int requiredLevel) {
        this(description, requiredLevel, ItemType.ON);
    }

    public DescriptionCondition(String description, int requiredLevel, ItemType type) {
        this.b = description;
        this.c = type;
        this.d =
                type == ItemType.ON && requiredLevel > 0
                        ? Math.min(this.j(), requiredLevel)
                        : requiredLevel;
    }

    @Override
    public String f() {
        return this.b;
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
            this.d = Math.max(1, Math.min(this.j(), this.d + delta));
        }
    }

    public boolean a(ItemStack stack) {
        if (this.c == ItemType.OFF) {
            return true;
        } else {
            String tooltip =
                    stack
                            .getTooltip(
                                    TooltipContext.DEFAULT, Interface.aM_.player, TooltipType.BASIC)
                            .stream()
                            .skip(1L)
                            .map(
                                    line ->
                                            line.getString()
                                                    .replaceAll("§.", "")
                                                    .toLowerCase()
                                                    .replaceAll("\\s+", " ")
                                                    .trim())
                            .collect(Collectors.joining(" "));
            String needle =
                    this.b.replaceAll("§.", "").toLowerCase().replaceAll("\\s+", " ").trim();
            if (this.c == ItemType.DENY) {
                return !tooltip.contains(needle);
            } else if (!tooltip.contains(needle)) {
                return false;
            } else if (this.d == 0) {
                return true;
            } else {
                String after = tooltip.substring(tooltip.indexOf(needle) + needle.length()).trim();
                int space = after.indexOf(32);
                int level;
                if (after.isEmpty()) {
                    level = 0;
                } else {
                    level = MathUtil.a(space > 0 ? after.substring(0, space) : after);
                }

                return Math.max(1, level) >= this.d;
            }
        }
    }

    @Override
    public String e() {
        return this.d == 0 ? this.b : this.b + " " + MathUtil.a(this.d - 1);
    }

    private int j() {
        return !"Окисление".equals(this.b) && !"Вампиризм".equals(this.b) ? 3 : 2;
    }
}
