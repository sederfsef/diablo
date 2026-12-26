package diadlo.ui.gui;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import diadlo.Diadlo;
import diadlo.module.api.Category;
import diadlo.module.api.Module;
import diadlo.module.impl.misc.ClickGui;
import diadlo.ui.gui.animate.AnimationUtil;
import diadlo.ui.gui.animate.Easings;
import diadlo.ui.gui.elements.IBuilder;
import diadlo.ui.gui.elements.ModuleElement;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.BlurUtil;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.GradientUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.render.ScissorUtil;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.MathUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Panel implements IBuilder {
    private Category category;
    protected float x;
    protected float y;
    float maxHeight = 0.0F;
    protected float width = 120.0F;
    protected float height = 275.0F;
    private boolean shellEmbedded = false;
    private List<ModuleElement> modules = new ArrayList<>();
    private final List<ModuleElement> allModules = new ArrayList<>();
    private AnimationUtil scrollAnimation = new AnimationUtil(0.0F, 4.5F, Easings.QUART_OUT);
    private float scroll;

    public Panel() {}

    public Panel(Category category) {
        this.initializePanel(category);
    }

    private void initializePanel(Category category) {
        this.category = category;
        int idx = 0;
        if (Diadlo.get != null && Diadlo.get.manager != null) {
            for (Module module : Diadlo.get.manager.getModules()) {
                if (module.getCategory() == category && !module.hiddenFromGui) {
                    ModuleElement component = new ModuleElement(module);
                    component.setOriginalIndex(idx++);
                    component.setPanel(this);
                    this.allModules.add(component);
                }
            }
        }

        this.sortModules();
    }

    public void sortModules() {
        Map<ModuleElement, Float> oldPositions = new HashMap<>();

        for (ModuleElement element : this.modules) {
            oldPositions.put(element, element.getY());
        }

        Comparator<ModuleElement> secondComp;
        if (ClickGui.sort != null && ClickGui.sort.is("По длине")) {
            secondComp = Comparator.comparingInt(me -> -me.getModule().getName().length());
        } else {
            secondComp =
                    Comparator.comparing(
                            me -> me.getModule().getName(), String.CASE_INSENSITIVE_ORDER);
        }

        this.allModules.sort(secondComp);
        this.modules = new ArrayList<>(this.allModules);
        float offset = 0.0F;

        for (ModuleElement element : this.modules) {
            float componentOffset =
                    (float)
                            element.getElements().stream()
                                    .mapToDouble(
                                            sub -> sub.getHeight() * sub.getVisibilityAnimation())
                                    .sum();
            float openExtra = element.getElements().isEmpty() ? 0.0F : 5.0F + componentOffset;
            float animatedHeight =
                    element.getAnimation().getValue() > 0.0F && !element.getElements().isEmpty()
                            ? 17.5F + openExtra * element.getAnimation().getValue()
                            : 17.5F;
            element.setHeight(animatedHeight);
            float newTargetY = this.getY() + 28.0F + offset + this.scrollAnimation.getValue();
            Float oldY = oldPositions.get(element);
            if (oldY != null && oldY > 0.0F) {
                float diff = oldY - newTargetY;
                if (Math.abs(diff) > 0.5F) {
                    element.getReorderAnimation().setValue(diff);
                }
            }

            offset += element.getHeight() + 3.0F;
        }
    }

    @Override
    public void render(MatrixStack stack, float mouseX, float mouseY, float alpha) {
        this.scrollAnimation.update(this.scroll);
        float animatedScroll = this.scrollAnimation.getValue();
        BlurUtil.drawBlurredRoundedRectangle(
                this.x,
                this.y + 4.0F,
                this.width,
                this.height - 4.0F,
                diadlo.module.impl.misc.ClickGui.getGuiCorner(),
                ThemeEditor.getColor(ThemeSettings.MAIN),
                alpha * ClickGui.guiAlpha.get().floatValue());
        RenderUtil.drawOutlineRectangle(
                this.x,
                this.y + 4.0F,
                this.width,
                this.height - 4.0F,
                diadlo.module.impl.misc.ClickGui.getGuiCorner(),
                ThemeEditor.getColor(ThemeSettings.OUTLINE),
                ThemeEditor.getAlpha(ThemeSettings.OUTLINE) / 255.0F * alpha);
        this.drawHeader(stack, alpha);
        this.drawContent(stack, mouseX, mouseY, alpha, animatedScroll);
    }

    private void drawHeader(MatrixStack stack, float alpha) {
        if (this.category != null) {
            String categoryName = this.category.name();
            String displayName =
                    categoryName.equalsIgnoreCase("MISC")
                            ? "Misc"
                            : categoryName.substring(0, 1).toUpperCase()
                                    + categoryName.substring(1).toLowerCase();
            String iconText =
                    categoryName.equalsIgnoreCase("COMBAT")
                            ? "\ue002"
                            : (categoryName.equalsIgnoreCase("MOVEMENT")
                                    ? "C"
                                    : (categoryName.equalsIgnoreCase("VISUALS")
                                            ? "\ue003"
                                            : (categoryName.equalsIgnoreCase("PLAYER")
                                                    ? "\ue001"
                                                    : "\ue00f")));
            Text gradientText =
                    GradientUtil.gradient(
                            iconText,
                            ColorUtil.gradientInterface(90),
                            ThemeEditor.getColor(ThemeSettings.LOGO),
                            70,
                            45.0F);
            Fonts.sf_medium[19].drawString(
                    stack,
                    displayName,
                    this.getX() + 10.0F,
                    this.getY() + 12.0F + 1.0F,
                    ColorUtil.applyOpacity(
                            ThemeEditor.getColor(ThemeSettings.HEADER),
                            ThemeEditor.getAlpha(ThemeSettings.HEADER) / 255.0F * alpha));
            Fonts.stal_icons[24].drawText(
                    stack,
                    gradientText,
                    this.getX() + this.getWidth() - 19.0F,
                    this.getY() + 14.5F,
                    -1);
        }
    }

    private void drawContent(
            MatrixStack stack, float mouseX, float mouseY, float alpha, float animatedScroll) {
        float contentHeight = this.getHeight() - 34.5F;
        if (this.maxHeight > contentHeight) {
            this.scroll = MathHelper.clamp(this.scroll, -this.maxHeight + contentHeight, 0.0F);
            animatedScroll =
                    MathHelper.clamp(animatedScroll, -this.maxHeight + contentHeight, 0.0F);
        } else {
            this.scroll = 0.0F;
            if (this.scrollAnimation.getValue() != 0.0F) {
                this.scrollAnimation.setValue(0.0F);
            }

            animatedScroll = 0.0F;
        }

        float visibleTop = this.getY() + 25.0F;
        float visibleBottom = visibleTop + this.height - 25.0F;
        ScissorUtil.start(
                this.getX(), this.getY() + 25.0F, this.getWidth(), this.getHeight() - 25.66F);
        float offset = 0.0F;

        for (ModuleElement element : this.modules) {
            element.getAnimation().update(element.isOpen() ? 1.0F : 0.0F);
            element.getAlphaAnimation().update(element.isOpen() ? 1.0F : 0.0F);
            if (element.getAnimation().getValue() > 0.0F && !element.getElements().isEmpty()) {
                float componentOffset =
                        (float)
                                element.getElements().stream()
                                        .mapToDouble(
                                                sub ->
                                                        sub.getHeight()
                                                                * sub.getVisibilityAnimation())
                                        .sum();
                float openExtra = 5.0F + componentOffset;
                float animatedHeight = 17.5F + openExtra * element.getAnimation().getValue();
                element.setHeight(animatedHeight);
            } else {
                element.setHeight(17.5F);
            }

            element.getReorderAnimation().update(0.0F);
            float reorderOffset =
                    Math.abs(element.getReorderAnimation().getValue()) > 0.01F
                            ? element.getReorderAnimation().getValue()
                            : 0.0F;
            element.setX(this.getX() + 8.0F);
            element.setY(this.getY() + 28.0F + offset + animatedScroll + reorderOffset);
            element.setWidth(this.getWidth() - 16.0F);
            offset += element.getHeight() + 3.0F;
        }

        this.maxHeight = offset;

        for (ModuleElement element : this.modules) {
            float moduleTop = element.getY();
            float moduleBottom = moduleTop + element.getHeight();
            if (moduleBottom > visibleTop && moduleTop < visibleBottom) {
                element.render(stack, mouseX, mouseY, alpha);
            }
        }

        ScissorUtil.end();
    }

    @Override
    public void mouseClicked(float mouseX, float mouseY, int button) {
        if (MathUtil.isHovered(
                mouseX,
                mouseY,
                this.getX(),
                this.getY() + 28.0F,
                this.getWidth(),
                this.getHeight() - 35.0F)) {
            for (ModuleElement element : this.modules) {
                float moduleTop = element.getY();
                float moduleBottom = moduleTop + element.getHeight();
                if (moduleBottom > this.getY() + 28.0F
                        && moduleTop < this.getY() + 28.0F + this.getHeight() - 35.0F
                        && MathUtil.isHovered(
                                mouseX,
                                mouseY,
                                element.getX(),
                                element.getY(),
                                element.getWidth(),
                                element.getHeight())) {
                    element.mouseClicked(mouseX, mouseY, button);
                }
            }
        }
    }

    @Override
    public void mouseReleased(float mouseX, float mouseY, int button) {
        for (ModuleElement element : this.modules) {
            element.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public boolean mouseDragged(
            double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (MathUtil.isHovered(
                (float) mouseX,
                (float) mouseY,
                this.getX(),
                this.getY() + 28.0F,
                this.getWidth(),
                this.getHeight() - 35.0F)) {
            float visibleTop = this.getY() + 28.0F;
            float visibleBottom = visibleTop + this.getHeight() - 28.0F;

            for (ModuleElement element : this.modules) {
                float moduleTop = element.getY();
                float moduleBottom = moduleTop + element.getHeight();
                if (moduleBottom > visibleTop
                        && moduleTop < visibleBottom
                        && element.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        for (ModuleElement element : this.modules) {
            element.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    @Override
    public void charTyped(char codePoint, int modifiers) {
        for (ModuleElement element : this.modules) {
            element.charTyped(codePoint, modifiers);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        for (ModuleElement element : this.modules) {
            if (element.mouseScrolled(mouseX, mouseY, delta)) {
                return true;
            }
        }

        if (MathUtil.isHovered(
                (float) mouseX,
                (float) mouseY,
                this.getX(),
                this.getY(),
                this.getWidth(),
                this.getHeight())) {
            float contentHeight = this.getHeight() - 34.5F;
            boolean canScroll = this.maxHeight > contentHeight;
            float previousScroll = this.scroll;
            this.setScroll((float) (this.getScroll() + delta * 30.0));
            this.scroll = MathHelper.clamp(this.scroll, -this.maxHeight + contentHeight, 0.0F);
            return canScroll && this.scroll != previousScroll;
        } else {
            return false;
        }
    }

    public Category getCategory() {
        return this.category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public float getX() {
        return this.x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public float getY() {
        return this.y;
    }

    public void setY(float y) {
        this.y = y;
    }

    public float getWidth() {
        return this.width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getHeight() {
        return this.height;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public List<ModuleElement> getModules() {
        return this.modules;
    }

    public void setModules(List<ModuleElement> modules) {
        this.modules = modules;
    }

    public List<ModuleElement> getAllModules() {
        return this.allModules;
    }

    public float getScroll() {
        return this.scroll;
    }

    public void setScroll(float scroll) {
        this.scroll = scroll;
    }

    public AnimationUtil getScrollAnimation() {
        return this.scrollAnimation;
    }
}
