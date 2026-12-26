package diadlo.ui.Interface.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import diadlo.Diadlo;
import diadlo.event.render.EventScreen;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.impl.misc.Assist;
import diadlo.ui.Interface.elements.ElementRender;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.misc.KeyMapper;
import diadlo.utils.render.BlurUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.font.Fonts;
import diadlo.utils.render.utils.KeyUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;

public class ItemBindsRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private final Dragging dragging;
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 10.0F);
    private final AnimationUtil widthAnimation = new AnimationUtil(0.0F, 15.0F);
    private final AnimationUtil heightAnimation = new AnimationUtil(0.0F, 15.0F);
    private final Map<String, AnimationUtil> pillAlphaAnimations = new HashMap<>();
    private final Map<String, AnimationUtil> pillXAnimations = new HashMap<>();
    private final Map<String, AnimationUtil> pillYAnimations = new HashMap<>();
    private final Map<String, AnimationUtil> pillCooldownAnimations = new HashMap<>();
    private final Map<String, ItemBindsRender.BindItem> cachedBindItems = new HashMap<>();
    public static BooleanSetting showCount = new BooleanSetting("Показывать количество", false);
    public static BooleanSetting alphabg = new BooleanSetting("Прозрачный фон", false);
    public static BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static BooleanSetting blur = new BooleanSetting("Блюр", true);
    private static final int MAX_PILLS_PER_ROW = 4;

    public ItemBindsRender(Dragging dragging) {
        this.dragging = dragging;
        dragging.setWidth(80.0F);
        dragging.setHeight(20.0F);
    }

    @Override
    public void render(EventScreen event) {
        RenderUtil.clearPostItemOverlays();
        RenderUtil.setCurrentDrawContext(event.drawContext());
        Object ms = event.drawContext().getMatrices();
        float posX = this.dragging.getX();
        float posY = this.dragging.getY();
        List<ItemBindsRender.BindItem> activeItems = this.getActiveBinds();
        boolean isPreview = mc.currentScreen instanceof ChatScreen && activeItems.isEmpty();
        if (isPreview) {
            activeItems = this.getPreviewBinds();
        }

        for (ItemBindsRender.BindItem item : activeItems) {
            this.cachedBindItems.put(item.getName(), item);
        }

        Set<String> activeNames = new HashSet<>();

        for (ItemBindsRender.BindItem item : activeItems) {
            activeNames.add(item.getName());
            AnimationUtil anim =
                    this.pillAlphaAnimations.computeIfAbsent(
                            item.getName(), k -> new AnimationUtil(0.0F, 15.0F));
            anim.update(1.0F);
        }

        List<String> toRemove = new ArrayList<>();

        for (Entry<String, AnimationUtil> entry : this.pillAlphaAnimations.entrySet()) {
            String name = entry.getKey();
            if (!activeNames.contains(name)) {
                AnimationUtil anim = entry.getValue();
                anim.update(0.0F);
                if (anim.getValue() <= 0.01F) {
                    toRemove.add(name);
                }
            }
        }

        for (String name : toRemove) {
            this.pillAlphaAnimations.remove(name);
            this.pillXAnimations.remove(name);
            this.pillYAnimations.remove(name);
            this.pillCooldownAnimations.remove(name);
            this.cachedBindItems.remove(name);
        }

        this.alphaAnimation.update(
                !(mc.currentScreen instanceof ChatScreen) && this.pillAlphaAnimations.isEmpty()
                        ? 0.0F
                        : 1.0F);
        float globalAlpha = this.alphaAnimation.getValue();
        if (!(globalAlpha <= 0.01F)) {
            List<ItemBindsRender.RenderPill> renderPills = new ArrayList<>();

            for (Entry<String, AnimationUtil> entryx : this.pillAlphaAnimations.entrySet()) {
                String name = entryx.getKey();
                ItemBindsRender.BindItem item = this.cachedBindItems.get(name);
                if (item != null) {
                    float val = entryx.getValue().getValue();
                    if (val > 0.005F) {
                        renderPills.add(new ItemBindsRender.RenderPill(item, val));
                    }
                }
            }

            if (!renderPills.isEmpty()) {
                float badgeHeight = 12.0F;
                float rounding = 3.0F;
                float gapX = 2.0F;
                float gapY = 2.0F;
                int totalPills = renderPills.size();
                int totalRows = (totalPills + 4 - 1) / 4;
                float maxRowWidth = 0.0F;
                int pillIndex = 0;

                for (int row = 0; row < totalRows; row++) {
                    float currentX = 0.0F;
                    float targetY = row * (badgeHeight + gapY);
                    int itemsInThisRow = Math.min(4, totalPills - row * 4);

                    for (int col = 0;
                            col < itemsInThisRow && pillIndex < renderPills.size();
                            col++) {
                        ItemBindsRender.RenderPill rp = renderPills.get(pillIndex++);
                        ItemBindsRender.BindItem item = rp.item;
                        float pillAnimVal = rp.animValue;
                        float pillAlpha = globalAlpha * pillAnimVal;
                        if (!(pillAlpha <= 0.01F)) {
                            boolean coolingDown = false;
                            float cdProgress = 0.0F;
                            if (mc.player != null
                                    && item.getStack() != null
                                    && !item.getStack().isEmpty()
                                    && mc.player
                                            .getItemCooldownManager()
                                            .isCoolingDown(item.getStack())) {
                                coolingDown = true;
                                cdProgress =
                                        mc.player
                                                .getItemCooldownManager()
                                                .getCooldownProgress(item.getStack(), 0.0F);
                            }

                            if (!coolingDown
                                    && isPreview
                                    && ("pearl".equals(item.getName())
                                            || "Эндер-жемчуг".equals(item.getName()))) {
                                coolingDown = true;
                                cdProgress =
                                        1.0F
                                                - (float) (System.currentTimeMillis() % 3000L)
                                                        / 3000.0F;
                            }

                            AnimationUtil cdAnimUtil =
                                    this.pillCooldownAnimations.computeIfAbsent(
                                            item.getName(), k -> new AnimationUtil(0.0F, 15.0F));
                            cdAnimUtil.update(coolingDown ? 1.0F : 0.0F);
                            float cdAnim = cdAnimUtil.getValue();
                            String bindKey = KeyUtil.getKey(item.getBind());
                            if (bindKey == null || bindKey.isEmpty() || "NONE".equals(bindKey)) {
                                bindKey = KeyMapper.getKey(item.getBind());
                            }

                            if (bindKey == null
                                    || bindKey.isEmpty()
                                    || "unk".equalsIgnoreCase(bindKey)) {
                                bindKey = "?";
                            }

                            float keyWidth = Fonts.sf_bold[13].getWidth(bindKey);
                            float paddingLeft = 3.0F;
                            float iconWidth = 9.0F;
                            float baseGap = 2.5F;
                            float circleSlot = 7.5F * cdAnim;
                            float midGap = baseGap + circleSlot;
                            float marginEnd = 3.0F;
                            float badgeWidth =
                                    paddingLeft + iconWidth + midGap + keyWidth + marginEnd;
                            float targetX = currentX;
                            AnimationUtil xAnim =
                                    this.pillXAnimations.computeIfAbsent(
                                            item.getName(), k -> new AnimationUtil(targetX, 15.0F));
                            AnimationUtil yAnim =
                                    this.pillYAnimations.computeIfAbsent(
                                            item.getName(), k -> new AnimationUtil(targetY, 15.0F));
                            xAnim.update(targetX);
                            yAnim.update(targetY);
                            float drawPillX = posX + xAnim.getValue();
                            float drawPillY = posY + yAnim.getValue();
                            if (glow.get()) {
                                int glowColor = ThemeEditor.getColor(ThemeSettings.LOGO);

                                for (int i = 3; i > 0; i--) {
                                    float offset = i * 1.2F;
                                    float glowAlpha = pillAlpha * 0.1F / i;
                                    RenderUtil.drawRoundedRectangle(
                                            drawPillX - offset,
                                            drawPillY - offset,
                                            badgeWidth + offset * 2.0F,
                                            badgeHeight + offset * 2.0F,
                                            rounding + offset * 0.5F,
                                            ColorUtil.applyOpacity(glowColor, glowAlpha));
                                }
                            }

                            BlurUtil.drawBlurredRoundedRectangle(
                                    drawPillX,
                                    drawPillY,
                                    badgeWidth,
                                    badgeHeight,
                                    rounding,
                                    alphabg.get()
                                            ? ColorUtil.applyOpacity(
                                                    ThemeEditor.getColor(ThemeSettings.WINDOW_BG),
                                                    0)
                                            : ThemeEditor.getColor(ThemeSettings.WINDOW_BG),
                                    pillAlpha,
                                    blur.get());
                            float iconX = drawPillX + paddingLeft;
                            float iconY = drawPillY + (badgeHeight - iconWidth) / 2.0F;
                            RenderUtil.disableVanillaCooldown = true;

                            try {
                                if (showCount.get()) {
                                    RenderUtil.drawItemWithOverlay(
                                            item.getStack(), iconX, iconY, 0.55F, pillAlpha);
                                } else {
                                    RenderUtil.drawItemIcon(
                                            item.getStack(), iconX, iconY, 0.55F, pillAlpha);
                                }
                            } finally {
                                RenderUtil.disableVanillaCooldown = false;
                            }

                            float var771 = 3.0F;
                            float var781 = 1.0F;
                            float circleCX = iconX + iconWidth + 2.0F + var771;
                            float circleCY = drawPillY + badgeHeight / 2.0F;
                            if (cdAnim > 0.01F) {
                                float circleAlpha = pillAlpha * cdAnim;
                                float sweepAngle =
                                        Math.max(0.0F, Math.min(360.0F, cdProgress * 360.0F));
                                int trackColor = ColorUtil.getColor(20, 20, 20);
                                int ringColor =
                                        ColorUtil.applyOpacity(
                                                ThemeEditor.getColor(ThemeSettings.LOGO),
                                                circleAlpha);
                                RenderUtil.registerPostItemOverlay(
                                        r -> {
                                            RenderUtil.drawShaderCircleRing(
                                                    circleCX,
                                                    circleCY,
                                                    var771,
                                                    var781,
                                                    trackColor,
                                                    0.45F * circleAlpha);
                                            if (sweepAngle > 1.0F) {
                                                RenderUtil.drawShaderArc(
                                                        circleCX,
                                                        circleCY,
                                                        var771,
                                                        var781,
                                                        -90.0F,
                                                        sweepAngle,
                                                        ringColor,
                                                        circleAlpha);
                                            }
                                        });
                            }

                            float textX = iconX + iconWidth + midGap;
                            float textY =
                                    drawPillY
                                            + (badgeHeight - Fonts.sf_bold[13].getHeight()) / 2.0F
                                            + 3.0F;
                            int keyColor =
                                    ColorUtil.applyOpacity(
                                            ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                                            ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT)
                                                    / 255.0F
                                                    * pillAlpha);
                            Fonts.sf_bold[13].drawString(
                                    ms, bindKey, (double) textX, (double) textY, keyColor);
                            currentX += badgeWidth + gapX;
                        }
                    }

                    maxRowWidth = Math.max(maxRowWidth, currentX - gapX);
                }

                float totalHeight = totalRows * badgeHeight + Math.max(0, totalRows - 1) * gapY;
                this.widthAnimation.update(maxRowWidth);
                this.heightAnimation.update(totalHeight);
                this.dragging.setWidth(this.widthAnimation.getValue());
                this.dragging.setHeight(this.heightAnimation.getValue());
            }
        }
    }

    private boolean matches(
            ItemStack stack, Item item, String nameFilter, Assist.Action action, Assist assist) {
        if (stack == null || stack.isEmpty()) {
            return false;
        } else if (action != null && assist != null) {
            return assist.matchesAction(stack, action);
        } else if (item != null && stack.getItem() != item) {
            return false;
        } else if (nameFilter != null && !nameFilter.isEmpty()) {
            String displayName = Assist.normalizeName(stack.getName().getString());
            String query = Assist.normalizeName(nameFilter);
            return displayName.contains(query)
                    || displayName.contains(Assist.decodeMojibake(query));
        } else {
            return true;
        }
    }

    private ItemStack findMatchingStack(
            Item item, String nameFilter, Assist.Action action, Assist assist) {
        if (mc.player == null) {
            return ItemStack.EMPTY;
        } else {
            int size = mc.player.getInventory().size();

            for (int i = 0; i < size; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (this.matches(stack, item, nameFilter, action, assist)) {
                    return stack.copy();
                }

                if (stack.contains(DataComponentTypes.BUNDLE_CONTENTS)) {
                    BundleContentsComponent contents =
                            (BundleContentsComponent) stack.get(DataComponentTypes.BUNDLE_CONTENTS);
                    if (contents != null) {
                        for (int idx = 0; idx < contents.size(); idx++) {
                            ItemStack inner = contents.get(idx);
                            if (this.matches(inner, item, nameFilter, action, assist)) {
                                return inner.copy();
                            }
                        }
                    }
                }
            }

            return ItemStack.EMPTY;
        }
    }

    private int getItemCount(Item item, String nameFilter, Assist.Action action, Assist assist) {
        if (mc.player == null) {
            return 0;
        } else {
            int count = 0;
            int size = mc.player.getInventory().size();

            for (int i = 0; i < size; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (this.matches(stack, item, nameFilter, action, assist)) {
                    count += stack.getCount();
                }

                if (stack.contains(DataComponentTypes.BUNDLE_CONTENTS)) {
                    BundleContentsComponent contents =
                            (BundleContentsComponent) stack.get(DataComponentTypes.BUNDLE_CONTENTS);
                    if (contents != null) {
                        for (int idx = 0; idx < contents.size(); idx++) {
                            ItemStack inner = contents.get(idx);
                            if (this.matches(inner, item, nameFilter, action, assist)) {
                                count += inner.getCount();
                            }
                        }
                    }
                }
            }

            return count;
        }
    }

    private List<ItemBindsRender.BindItem> getActiveBinds() {
        List<ItemBindsRender.BindItem> active = new ArrayList<>();
        if (mc.player == null) {
            return active;
        } else {
            Assist assist =
                    Diadlo.get != null && Diadlo.get.getManager() != null
                            ? Diadlo.get.getManager().get(Assist.class)
                            : null;
            if (assist != null && assist.isEnable()) {
                String mode = assist.mode.get();
                if (!"SpookyTime".equalsIgnoreCase(mode) && !"Funtime".equalsIgnoreCase(mode)) {
                    if ("HolyWorld".equalsIgnoreCase(mode)) {
                        Object[][] bindsList =
                                new Object[][] {
                                    {assist.hwExplosiveThingBind, Items.FIRE_CHARGE, null},
                                    {assist.hwStanBind, Items.NETHER_STAR, null},
                                    {assist.hwExplosiveTrapBind, Items.PRISMARINE_SHARD, null},
                                    {assist.hwTrapBind, Items.POPPED_CHORUS_FRUIT, null},
                                    {assist.hwSnowballBind, Items.SNOWBALL, null},
                                    {assist.windChargeBind, Items.WIND_CHARGE, null}
                                };

                        for (Object[] bindData : bindsList) {
                            BindSettings bind = (BindSettings) bindData[0];
                            Item item = (Item) bindData[1];
                            String filter = (String) bindData[2];
                            if (bind != null && bind.key != -1) {
                                int count = this.getItemCount(item, filter, null, assist);
                                if (count > 0) {
                                    ItemStack realStack =
                                            this.findMatchingStack(item, filter, null, assist);
                                    if (realStack.isEmpty()) {
                                        realStack = new ItemStack(item, count);
                                    } else {
                                        realStack.setCount(count);
                                    }

                                    active.add(
                                            new ItemBindsRender.BindItem(
                                                    bind.getName(), realStack, bind.key, count));
                                }
                            }
                        }
                    }
                } else if (assist.actionBinds != null && assist.actionMap != null) {
                    for (int i = 0;
                            i < assist.actionBinds.length && i < assist.actionMap.length;
                            i++) {
                        BindSettings bind = assist.actionBinds[i];
                        Assist.Action action = assist.actionMap[i];
                        if (bind != null && bind.key != -1 && action != null) {
                            Item item = action.item;
                            int count = this.getItemCount(item, null, action, assist);
                            if (count > 0) {
                                ItemStack realStack =
                                        this.findMatchingStack(item, null, action, assist);
                                if (realStack.isEmpty()) {
                                    realStack = new ItemStack(item, count);
                                } else {
                                    realStack.setCount(count);
                                }

                                active.add(
                                        new ItemBindsRender.BindItem(
                                                bind.getName(), realStack, bind.key, count));
                            }
                        }
                    }
                }

                return active;
            } else {
                return active;
            }
        }
    }

    private List<ItemBindsRender.BindItem> getPreviewBinds() {
        List<ItemBindsRender.BindItem> preview = new ArrayList<>();
        preview.add(
                new ItemBindsRender.BindItem(
                        "Огненный шар", new ItemStack(Items.FIRE_CHARGE, 3), 71, 3));
        preview.add(
                new ItemBindsRender.BindItem(
                        "Дезориентация", new ItemStack(Items.ENDER_EYE, 1), 86, 1));
        preview.add(
                new ItemBindsRender.BindItem(
                        "Эндер-жемчуг", new ItemStack(Items.ENDER_PEARL, 16), 82, 16));
        return preview;
    }

    private static class BindItem {
        private final String name;
        private final ItemStack stack;
        private final int bind;
        private final int count;

        public BindItem(String name, ItemStack stack, int bind, int count) {
            this.name = name;
            this.stack = stack;
            this.bind = bind;
            this.count = count;
        }

        public BindItem(String name, ItemStack stack, int bind) {
            this(name, stack, bind, stack != null ? stack.getCount() : 1);
        }

        public String getName() {
            return this.name;
        }

        public ItemStack getStack() {
            return this.stack;
        }

        public int getBind() {
            return this.bind;
        }

        public int getCount() {
            return this.count;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            } else if (o != null && this.getClass() == o.getClass()) {
                ItemBindsRender.BindItem bindItem = (ItemBindsRender.BindItem) o;
                return this.bind == bindItem.bind && Objects.equals(this.name, bindItem.name);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return 31 * (this.name != null ? this.name.hashCode() : 0) + this.bind;
        }
    }

    private static class RenderPill {
        final ItemBindsRender.BindItem item;
        final float animValue;

        RenderPill(ItemBindsRender.BindItem item, float animValue) {
            this.item = item;
            this.animValue = animValue;
        }
    }
}
