package diadlo.ui.Interface.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;

import diadlo.Diadlo;
import diadlo.event.render.EventScreen;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.module.api.Category;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.ui.Interface.elements.ElementRender;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.misc.KeyMapper;
import diadlo.utils.render.BlurUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.ScissorUtil;
import diadlo.utils.render.font.Fonts;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class KeybindsRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private final Dragging dragging;
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 10.0F);
    private final Map<KeybindsRender.KeybindItem, AnimationUtil[]> itemAnimations = new HashMap<>();
    public static BooleanSetting alphabg = new BooleanSetting("Прозрачный фон", false);
    public static BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static BooleanSetting blur = new BooleanSetting("Блюр", true);
    private final AnimationUtil widthAnimation = new AnimationUtil(0.0F, 15.0F);
    private final AnimationUtil heightAnimation = new AnimationUtil(0.0F, 15.0F);

    public KeybindsRender(Dragging dragging) {
        this.dragging = dragging;
        dragging.setWidth(90.0F);
        dragging.setHeight(15.0F);
    }

    @Override
    public void render(EventScreen event) {
        Object ms = event.drawContext().getMatrices();
        float posX = this.dragging.getX();
        float posY = this.dragging.getY();
        List<KeybindsRender.KeybindItem> activeItems = this.getActiveItems();
        this.alphaAnimation.update(
                !(mc.currentScreen instanceof ChatScreen) && activeItems.isEmpty() ? 0.0F : 1.0F);
        float globalAlpha = this.alphaAnimation.getValue();
        int textColor =
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                        ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT) / 255.0F * globalAlpha);
        List<KeybindsRender.KeybindItem> dimsItems = new ArrayList<>(activeItems);
        dimsItems.addAll(this.itemAnimations.keySet());
        float[] dimensions = this.calculateDimensions(dimsItems);
        float width = dimensions[0];
        if (glow.get()) {
            int glowColor = ThemeEditor.getColor(ThemeSettings.LOGO);

            for (int i = 3; i > 0; i--) {
                float offset = i * 1.2F;
                float glowAlpha = globalAlpha * 0.1F / i;
                RenderUtil.drawRoundedRectangle(
                        posX - offset,
                        posY - offset,
                        this.widthAnimation.getValue() + offset * 2.0F,
                        this.heightAnimation.getValue() + offset * 2.0F,
                        3.7F + offset * 0.5F,
                        ColorUtil.applyOpacity(glowColor, glowAlpha));
            }
        }

        BlurUtil.drawBlurredRoundedRectangle(
                posX,
                posY,
                this.widthAnimation.getValue(),
                this.heightAnimation.getValue(),
                3.7F,
                alphabg.get()
                        ? ColorUtil.applyOpacity(ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                        : ThemeEditor.getColor(ThemeSettings.WINDOW_BG),
                globalAlpha,
                blur.get());
        int hudIconColor =
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.HUD_ICONS),
                        ThemeEditor.getAlpha(ThemeSettings.HUD_ICONS) / 255.0F * globalAlpha);
        Fonts.iconkey[13].drawString(
                ms,
                "A",
                (double) (posX - 10.5F + this.widthAnimation.getValue()),
                (double) (posY + 7.2F),
                hudIconColor);
        Fonts.sf_bold[14].drawString(
                ms, "Бинды", (double) (posX + 3.5F), (double) (posY + 5.8F), textColor);
        float baseItemY = posY + 14.0F;
        List<KeybindsRender.KeybindItem> toRemove = new ArrayList<>();

        for (int i = 0; i < activeItems.size(); i++) {
            KeybindsRender.KeybindItem item = activeItems.get(i);
            final int itemIndex = i;
            AnimationUtil[] anims =
                    this.itemAnimations.computeIfAbsent(
                            item,
                            k ->
                                    new AnimationUtil[] {
                                        new AnimationUtil(0.0F, 10.0F),
                                        new AnimationUtil(-5.0F, 10.0F),
                                        new AnimationUtil(itemIndex * 10, 15.0F)
                                    });
            anims[0].update(1.0F);
            anims[1].update(0.0F);
            float targetY = i * 10;
            anims[2].update(targetY);
        }

        for (Entry<KeybindsRender.KeybindItem, AnimationUtil[]> entry :
                this.itemAnimations.entrySet()) {
            if (!activeItems.contains(entry.getKey())) {
                AnimationUtil[] anims = entry.getValue();
                anims[0].update(0.0F);
                anims[1].update(-5.0F);
                if (anims[0].isDone() && anims[1].isDone()) {
                    toRemove.add(entry.getKey());
                }
            }
        }

        toRemove.forEach(this.itemAnimations::remove);
        ScissorUtil.start(
                posX, posY, this.widthAnimation.getValue(), this.heightAnimation.getValue());

        for (Entry<KeybindsRender.KeybindItem, AnimationUtil[]> entryx :
                this.itemAnimations.entrySet()) {
            KeybindsRender.KeybindItem item = entryx.getKey();
            AnimationUtil[] anims = entryx.getValue();
            float itemAlpha = globalAlpha * anims[0].getValue();
            if (!(itemAlpha <= 0.0F) || !anims[0].isDone()) {
                float itemY = baseItemY + anims[2].getValue();
                String nameText = item.getName();
                String bindKey = KeyMapper.getKey(item.getBind());
                boolean fav = item.isFavorite();
                String iconText = fav ? "G" : "F";
                int baseIconColor =
                        fav
                                ? ThemeEditor.getColor(ThemeSettings.LOGO)
                                : ThemeEditor.getColor(ThemeSettings.HUD_ICONS);
                int iconColor = ColorUtil.applyOpacity(baseIconColor, itemAlpha);
                Module mod = this.findModule(item.getName());
                Module.ToggleMode toggleMode =
                        mod != null ? mod.getToggleMode() : item.getToggleMode();
                String modeText = toggleMode == Module.ToggleMode.HOLD ? "Hold" : "Toggle";
                float bindWidth = Fonts.sf_bold[13].getWidth(bindKey);
                int animatedTextColor =
                        ColorUtil.applyOpacity(
                                ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                                ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT)
                                        / 255.0F
                                        * itemAlpha);
                int animatedHudIconColor =
                        ColorUtil.applyOpacity(
                                ThemeEditor.getColor(ThemeSettings.HUD_ICONS),
                                ThemeEditor.getAlpha(ThemeSettings.HUD_ICONS) / 255.0F * itemAlpha);
                Fonts.iconsminced[14].drawString(
                        ms, iconText, (double) (posX + 3.5F), (double) (itemY + 5.3F), iconColor);
                Fonts.sf_bold[13].drawString(
                        ms,
                        nameText,
                        (double) (posX + 14.0F),
                        (double) (itemY + 5.2F),
                        animatedTextColor);
                float nameWidth = Fonts.sf_bold[13].getWidth(nameText);
                Fonts.sf_bold[10].drawString(
                        ms,
                        modeText,
                        (double) (posX + 14.0F + nameWidth + 2.0F),
                        (double) (itemY + 5.5F),
                        animatedHudIconColor);
                Fonts.sf_bold[13].drawString(
                        ms,
                        bindKey,
                        (double) (posX + this.widthAnimation.getValue() - bindWidth - 3.5F),
                        (double) (itemY + 5.2F),
                        animatedHudIconColor);
            }
        }

        ScissorUtil.end();
        this.heightAnimation.update(15 + activeItems.size() * 10);
        this.widthAnimation.update(width);
        this.dragging.setHeight(this.heightAnimation.getValue());
        this.dragging.setWidth(this.widthAnimation.getValue());
    }

    private Module findModule(String name) {
        if (Diadlo.get != null && Diadlo.get.manager != null) {
            for (Module m : Diadlo.get.manager.module) {
                if (m.name.equals(name)) {
                    return m;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private List<KeybindsRender.KeybindItem> getActiveItems() {
        List<KeybindsRender.KeybindItem> activeItems = new ArrayList<>();
        if (Diadlo.get != null && Diadlo.get.manager != null) {
            for (Module module : Diadlo.get.manager.module) {
                if (module.bind > 0 && module.enable && module.isRender) {
                    activeItems.add(
                            new KeybindsRender.KeybindItem(
                                    module.name,
                                    module.bind,
                                    module.category,
                                    module.isFavorite(),
                                    module.getToggleMode()));
                }
            }

            return activeItems;
        } else {
            return activeItems;
        }
    }

    private float[] calculateDimensions(List<KeybindsRender.KeybindItem> activeItems) {
        float maxRowWidth = 0.0F;
        float maxBindWidth = 0.0F;

        for (KeybindsRender.KeybindItem item : activeItems) {
            Module mod = this.findModule(item.getName());
            Module.ToggleMode toggleMode = mod != null ? mod.getToggleMode() : item.getToggleMode();
            String modeText = toggleMode == Module.ToggleMode.HOLD ? "Hold" : "Toggle";
            float nameW = Fonts.sf_bold[13].getWidth(item.getName());
            float modeW = Fonts.sf_bold[10].getWidth(modeText);
            float bindW = Fonts.sf_bold[13].getWidth(KeyMapper.getKey(item.getBind()));
            maxRowWidth = Math.max(maxRowWidth, nameW + 2.0F + modeW);
            maxBindWidth = Math.max(maxBindWidth, bindW);
        }

        float minHeaderWidth = Fonts.sf_bold[14].getWidth("Бинды") + 28.0F;
        float width = Math.max(minHeaderWidth, 14.0F + maxRowWidth + 3.5F + maxBindWidth + 3.5F);
        return new float[] {width, maxBindWidth};
    }

    private static class KeybindItem {
        private final String name;
        private final int bind;
        private final Category category;
        private final boolean favorite;
        private final Module.ToggleMode toggleMode;

        public KeybindItem(
                String name,
                int bind,
                Category category,
                boolean favorite,
                Module.ToggleMode toggleMode) {
            this.name = name;
            this.bind = bind;
            this.category = category;
            this.favorite = favorite;
            this.toggleMode = toggleMode;
        }

        public String getName() {
            return this.name;
        }

        public int getBind() {
            return this.bind;
        }

        public Category getCategory() {
            return this.category;
        }

        public boolean isFavorite() {
            return this.favorite;
        }

        public Module.ToggleMode getToggleMode() {
            return this.toggleMode;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            } else if (o != null && this.getClass() == o.getClass()) {
                KeybindsRender.KeybindItem that = (KeybindsRender.KeybindItem) o;
                return this.bind == that.bind && this.name.equals(that.name);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return 31 * this.name.hashCode() + this.bind;
        }
    }
}
