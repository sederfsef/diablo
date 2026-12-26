package diadlo.ui.clickgui.compact;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.Diadlo;
import diadlo.module.api.Category;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.misc.ClickGui;
import diadlo.utils.math.ScrollUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class CompactGuiScreen {
    public static final float GUI_W = 400.0F;
    public static final float GUI_H = 270.0F;
    public static final float ROUNDING = 8.0F;
    public static final float LEFT_PANEL_W = 95.0F;
    public static final float LEFT_PANEL_GAP = 4.0F;
    public static final float LEFT_SEARCH_H = 18.0F;
    public static final float LEFT_CATEGORY_H = 17.0F;
    public static final float LEFT_CATEGORY_GAP = 4.0F;
    public static final float LEFT_CATEGORY_ICON_SIZE = 12.0F;
    public static final float LEFT_CATEGORY_ICON_FONT = 12.0F;
    public static final float LEFT_CATEGORY_NAME_FONT = 10.0F;
    public static final float GROUP_HEADER_H = 16.0F;
    public static final float OTHER_GROUP_GAP = 8.0F;
    public static final float LEFT_PADDING = 3.0F;
    public static final float RIGHT_PANEL_W = 297.0F;
    public static final float MODULE_COL_GAP = 4.0F;
    public static final float MODULE_ROW_GAP = 4.0F;
    public static final float MODULE_CARD_MIN_H = 32.0F;
    public static final float MODULE_CARD_PADDING = 5.0F;
    public static final float MODULE_NAME_FONT = 13.0F;
    public static final float MODULE_DESC_FONT = 11.0F;
    public static final float MODULE_BIND_FONT = 9.0F;
    public static final float MODULE_DIVIDER_GAP = 3.0F;
    public static final float SEARCH_W = 93.0F;
    public static final float SEARCH_FONT = 12.0F;
    public static final float BRAND_H = 18.0F;
    public static final float BRAND_FONT = 8.0F;
    public static final float TOOLTIP_W = 140.0F;
    public static final float TOOLTIP_MAX_H = 60.0F;
    public static final float TOOLTIP_FONT_SIZE = 9.0F;
    public static final float TOOLTIP_PAD = 4.0F;
    public static float x;
    public static float y;
    public static Category selectedCategory = Category.COMBAT;
    public static Module selectedModule = null;
    public static String searchText = "";
    public static boolean searchActive = false;
    public static boolean searchSelectAll = false;
    public static int currentMouseX;
    public static int currentMouseY;
    public static double guiScale = 1.0;
    public static double guiScaleTarget = 1.0;
    public static final Animation2 guiScaleAnim = new Animation2();
    private static boolean guiScaleInit = false;
    public static SliderSetting scrollCapturedSlider = null;
    public static long scrollCaptureTime = 0L;
    public static final long SCROLL_CAPTURE_WINDOW_MS = 400L;
    private static boolean scaleFrozen = false;
    private static double frozenScale = 1.0;
    public static final Animation2 openAnim = new Animation2();
    public static final Animation2 openAnimY = new Animation2();
    public static final Animation2 categorySwitchAnim = new Animation2();
    public static final Animation2 moduleListAnim = new Animation2();
    public static final Animation2 searchAnim = new Animation2();
    public static final Animation2 categoryIndicatorY = new Animation2();
    public static final Map<Category, Animation2> categoryHoverAnims = new HashMap<>();
    public static final Map<Category, Animation2> categorySelectAnims = new HashMap<>();
    public static final Map<Module, Animation2> moduleEnableAnims = new HashMap<>();
    public static final Map<Module, Animation2> moduleHoverAnims = new HashMap<>();
    public static final ScrollUtil moduleScroll = new ScrollUtil();
    public static Module hoveredModule = null;
    public static final Animation2 tooltipAnim = new Animation2();
    public static float tooltipDelay = 0.0F;
    public static final float TOOLTIP_DELAY_SEC = 0.4F;
    public static final Animation2 scrollBarAlpha = new Animation2();
    public static long moduleStaggerStart = 0L;
    public static boolean moduleStaggerActive = false;
    public static final Animation2 moduleListAlpha = new Animation2();
    private static boolean moduleFadingOut = false;
    private static Category pendingCategory = null;
    private static boolean pendingThemeTab = false;
    private static boolean pendingClientTab = false;

    public static void setGuiScaleTarget(double target) {
        target = Math.max(1.0E-4, target);
        if (!guiScaleInit) {
            guiScaleInit = true;
            guiScaleTarget = target;
            guiScale = target;
            guiScaleAnim.set(target);
        } else {
            if (Math.abs(target - guiScaleTarget) > 1.0E-6) {
                guiScaleTarget = target;
                guiScaleAnim.run(target, 0.3, Easings.CUBIC_OUT);
            }

            guiScaleAnim.update();
            guiScale = guiScaleAnim.get();
        }
    }

    public static void freezeScale() {
        if (!scaleFrozen) {
            scaleFrozen = true;
            frozenScale = guiScale;
        }
    }

    public static void unfreezeScale() {
        scaleFrozen = false;
    }

    private static double activeScale() {
        return Math.max(1.0E-4, scaleFrozen ? frozenScale : guiScale);
    }

    public static float toGuiX(double rawX) {
        float cx = x + 200.0F;
        float s = (float) activeScale();
        return cx + (float) ((rawX - cx) / s);
    }

    public static float toGuiY(double rawY) {
        float cy = y + 135.0F;
        float s = (float) activeScale();
        return cy + (float) ((rawY - cy) / s);
    }

    public static int getCategoryIndex(Category cat) {
        Category[] cats = Category.values();

        for (int i = 0; i < cats.length; i++) {
            if (cats[i] == cat) {
                return i;
            }
        }

        return 0;
    }

    public static float getCategoryYOffset(int index) {
        return 16.0F + index * 21.0F;
    }

    public static void animateCategoryIndicator(Category cat) {
        categoryIndicatorY.run(getCategoryYOffset(getCategoryIndex(cat)), 0.25, Easings.CUBIC_OUT);
    }

    public static boolean isCategoryVisuallySelected(Category cat) {
        return pendingCategory != null ? cat == pendingCategory : cat == selectedCategory;
    }

    public static Animation2 getCategoryHoverAnim(Category cat) {
        return categoryHoverAnims.computeIfAbsent(cat, k -> new Animation2());
    }

    public static Animation2 getCategorySelectAnim(Category cat) {
        return categorySelectAnims.computeIfAbsent(
                cat,
                k -> {
                    Animation2 a = new Animation2();
                    if (cat == selectedCategory) {
                        a.set(1.0);
                    }

                    return a;
                });
    }

    public static Animation2 getModuleEnableAnim(Module mod) {
        return moduleEnableAnims.computeIfAbsent(
                mod,
                k -> {
                    Animation2 a = new Animation2();
                    a.set(mod.enable ? 1.0 : 0.0);
                    return a;
                });
    }

    public static Animation2 getModuleHoverAnim(Module mod) {
        return moduleHoverAnims.computeIfAbsent(mod, k -> new Animation2());
    }

    public static void init() {
        openAnim.set(0.0);
        openAnim.run(1.0, 0.25, Easings.SINE_OUT);
        openAnimY.set(0.0);
        openAnimY.run(1.0, 0.35, Easings.QUAD_OUT);
        categorySwitchAnim.set(1.0);
        categoryIndicatorY.set(getCategoryYOffset(getCategoryIndex(selectedCategory)));
        moduleListAnim.set(1.0);
        searchAnim.set(searchActive ? 1.0 : 0.0);
        moduleStaggerStart = System.currentTimeMillis();
        moduleStaggerActive = true;
        moduleListAlpha.set(1.0);
    }

    public static void selectCategory(Category cat) {
        if (cat != selectedCategory || pendingCategory != null) {
            animateCategoryIndicator(cat);
            if (moduleFadingOut) {
                pendingCategory = cat;
            } else if (cat != selectedCategory) {
                pendingCategory = cat;
                moduleFadingOut = true;
                moduleListAlpha.set(1.0);
                moduleListAlpha.run(0.0, 0.25, Easings.BACK_OUT, true);
                categorySwitchAnim.set(0.0);
                categorySwitchAnim.run(1.0, 0.3, Easings.CUBIC_OUT);
                moduleStaggerStart = System.currentTimeMillis();
                moduleStaggerActive = true;
                moduleScroll.reset();
            }
        }
    }

    public static void updateModuleListTransition() {
        moduleListAlpha.update();
        if (moduleFadingOut && (float) moduleListAlpha.getValue() < 0.02) {
            moduleFadingOut = false;
            if (pendingCategory != null) {
                selectedCategory = pendingCategory;
            }

            pendingCategory = null;
            selectedModule = null;
            moduleListAlpha.set(0.0);
            moduleListAlpha.run(1.0, 0.25, Easings.BACK_OUT, true);
            moduleStaggerStart = System.currentTimeMillis();
            moduleStaggerActive = true;
        }
    }

    public static boolean isModuleFadingOut() {
        return moduleFadingOut;
    }

    public static void selectModule(Module mod) {
        if (mod == selectedModule) {
            selectedModule = null;
        } else {
            selectedModule = mod;
        }
    }

    public static float computeStaggerOffset(int index, float maxOffset, long startTime) {
        long delay = index * 25L;
        long elapsed = System.currentTimeMillis() - startTime - delay;
        if (elapsed < 0L) {
            return maxOffset;
        } else {
            float progress = Math.min(1.0F, (float) elapsed / 200.0F);
            float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
            return maxOffset * (1.0F - eased);
        }
    }

    public static float computeStaggerAlpha(int index, long startTime) {
        long delay = index * 25L;
        long elapsed = System.currentTimeMillis() - startTime - delay;
        if (elapsed < 0L) {
            return 0.0F;
        } else {
            float progress = Math.min(1.0F, (float) elapsed / 200.0F);
            return 1.0F - (1.0F - progress) * (1.0F - progress);
        }
    }

    public static List<Module> getModulesForCategory(Category cat) {
        List<Module> list = new ArrayList<>(Diadlo.get.manager.getType(cat));
        list.removeIf(m -> m.hiddenFromGui);
        if (!searchText.isEmpty()) {
            String lower = searchText.toLowerCase();
            list.removeIf(m -> !m.name.toLowerCase().contains(lower));
        }

        sortModules(list);
        return list;
    }

    public static List<Module> getAllModulesForSearch() {
        List<Module> all = new ArrayList<>();

        for (Category cat : Category.values()) {
            all.addAll(Diadlo.get.manager.getType(cat));
        }

        all.removeIf(m -> m.hiddenFromGui);
        if (!searchText.isEmpty()) {
            String lower = searchText.toLowerCase();
            all.removeIf(m -> !m.name.toLowerCase().contains(lower));
        }

        sortModules(all);
        return all;
    }

    private static void sortModules(List<Module> list) {
        if (ClickGui.sort.is("По длине")) {
            list.sort(
                    Comparator.<Module>comparingInt(m -> m.name.length())
                            .thenComparing(m -> m.name));
        } else {
            list.sort(Comparator.comparing(m -> m.name));
        }
    }
}
