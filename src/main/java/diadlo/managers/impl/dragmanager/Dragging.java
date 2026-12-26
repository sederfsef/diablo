package diadlo.managers.impl.dragmanager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import diadlo.managers.impl.dragmanager.elements.impl.DraggingBooleanElement;
import diadlo.managers.impl.dragmanager.elements.impl.DraggingModeElement;
import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.animation.Easings;
import diadlo.utils.render.BlurUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.font.Fonts;

import java.util.ArrayList;
import java.util.List;

public class Dragging {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private String name;
    private float x;
    private float y;
    private float width;
    private float height;
    private final float initialX;
    private final float initialY;
    private boolean isDragging;
    private boolean isHovered;
    private boolean settingsVisible;
    private float offsetX;
    private float offsetY;
    private float guideX = -1.0F;
    private float guideY = -1.0F;
    private float settingsX;
    private float settingsY;
    private float settingsOffsetX;
    private float settingsOffsetY;
    private final MultiBooleanSetting elements;
    private final AnimationUtil textAlphaAnimation = new AnimationUtil(0.0F, 15.0F, Easings.LINEAR);
    private final AnimationUtil scaleAnimation = new AnimationUtil(0.0F, 10.0F, Easings.LINEAR);
    private static Dragging currentlyDragging = null;
    private final List<Setting<?>> settings = new ArrayList<>();
    private final List<Object> settingElements = new ArrayList<>();
    private final DraggingManager draggingManager;
    private final boolean draggable;

    public Dragging(String name, float x, float y, MultiBooleanSetting elements) {
        this(name, x, y, elements, true);
    }

    public Dragging(
            String name, float x, float y, MultiBooleanSetting elements, boolean draggable) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.initialX = x;
        this.initialY = y;
        this.elements = elements;
        this.draggable = draggable;
        this.draggingManager = DraggingManager.getInstance();
        this.draggingManager.addDraggable(this);
    }

    public void addSettings(Setting<?>... settings) {
        for (Setting<?> s : settings) {
            this.settings.add(s);
            if (s instanceof BooleanSetting bs) {
                this.settingElements.add(new DraggingBooleanElement(bs));
            }

            if (s instanceof ModeSetting ms) {
                this.settingElements.add(new DraggingModeElement(ms));
            }
        }
    }

    public String getName() {
        return this.name;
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

    public float getHudScale() { return diadlo.module.impl.visuals.Hud.elementScale(name); }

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

    public boolean isDragging() {
        return this.isDragging;
    }

    public boolean isSettingsVisible() {
        return this.settingsVisible;
    }

    public void setSettingsVisible(boolean settingsVisible) {
        this.settingsVisible = settingsVisible;
        if (!settingsVisible) {
            this.scaleAnimation.setValue(0.0F);
        }
    }

    public List<Setting<?>> getSettings() {
        return this.settings;
    }

    public boolean isDraggable() {
        return this.draggable;
    }

    public static Dragging getCurrentlyDragging() {
        return currentlyDragging;
    }

    public static void stopAllDragging() {
        if (currentlyDragging != null) {
            currentlyDragging.isDragging = false;
            currentlyDragging = null;
        }
    }

    public void clampToBounds() {
        if (mc.getWindow() != null) {
            int screenWidth = mc.getWindow().getScaledWidth();
            int screenHeight = mc.getWindow().getScaledHeight();
            if (screenWidth > 0 && screenHeight > 0 && this.width > 0.0F && this.height > 0.0F) {
                float maxX = Math.max(0.0F, screenWidth - this.width * getHudScale());
                float maxY = Math.max(0.0F, screenHeight - this.height * getHudScale());
                this.x = MathHelper.clamp(this.x, 0.0F, maxX);
                this.y = MathHelper.clamp(this.y, 0.0F, maxY);
            }
        }
    }

    public boolean isInside(float mouseX, float mouseY) {
        if (!this.draggable && "Уведомления".equals(this.name)) {
            this.updateNotificationBounds();
        }

        float hitX = "Notify".equals(name) ? this.x + this.width * (1 - getHudScale()) / 2 : this.x;
        return diadlo.utils.render.HudGeometry.contains(mouseX, mouseY, hitX, this.y,
                this.width, this.height, getHudScale());
    }

    private void updateNotificationBounds() {
        float notifWidth =
                Fonts.icons[16].getWidth("K")
                        + Fonts.sf_regular[12].getWidth(
                                "Это уведомление, кликни на меня для настройки")
                        + 28.0F;
        int sw = mc.getWindow() != null ? mc.getWindow().getScaledWidth() : 960;
        int sh = mc.getWindow() != null ? mc.getWindow().getScaledHeight() : 540;
        this.x = (sw - notifWidth) / 2.0F;
        this.y = sh / 2.0F + 13.0F;
        this.width = notifWidth;
        this.height = 16.0F;
    }

    public boolean isVisible() {
        return this.elements == null || this.elements.is(this.name);
    }

    public void updatePosition(float mouseX, float mouseY) {
        if (!mc.isWindowFocused() || mc.getWindow() == null || !Float.isFinite(mouseX) || !Float.isFinite(mouseY)) {
            stopDragging();
            return;
        }
        if (this.draggable && this.isDragging) {
            int screenWidth = mc.getWindow() != null ? mc.getWindow().getScaledWidth() : 960;
            int screenHeight = mc.getWindow() != null ? mc.getWindow().getScaledHeight() : 540;
            float maxX = Math.max(0.0F, screenWidth - this.width * getHudScale());
            float maxY = Math.max(0.0F, screenHeight - this.height * getHudScale());
            this.x = MathHelper.clamp(mouseX - this.offsetX, 0.0F, maxX);
            this.y = MathHelper.clamp(mouseY - this.offsetY, 0.0F, maxY);
            guideX = guideY = -1.0F;
            if (mc.getWindow() != null) {
                long handle = mc.getWindow().getHandle();
                if (GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
                        || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS) {
                    float nearestX = 5.0F;
                    float nearestY = 5.0F;
                    for (Dragging other : draggingManager.getRenderOrder()) {
                        if (other == this || !other.isVisible()) continue;
                        float[] otherX = {other.x, other.x + other.width * other.getHudScale() / 2.0F, other.x + other.width * other.getHudScale()};
                        float[] otherY = {other.y, other.y + other.height * other.getHudScale() / 2.0F, other.y + other.height * other.getHudScale()};
                        for (int i = 0; i < 3; i++) {
                            float ownX = this.x + this.width * getHudScale() * i / 2.0F;
                            float ownY = this.y + this.height * getHudScale() * i / 2.0F;
                            float dx = Math.abs(ownX - otherX[i]);
                            float dy = Math.abs(ownY - otherY[i]);
                            if (dx < nearestX) {
                                nearestX = dx;
                                this.x = MathHelper.clamp(this.x + otherX[i] - ownX, 0.0F, maxX);
                                guideX = otherX[i];
                            }
                            if (dy < nearestY) {
                                nearestY = dy;
                                this.y = MathHelper.clamp(this.y + otherY[i] - ownY, 0.0F, maxY);
                                guideY = otherY[i];
                            }
                        }
                    }
                }
            }
            if (this.scaleAnimation.getValue() > 0.0F) {
                this.settingsX = this.x + this.settingsOffsetX;
                this.settingsY = this.y + this.settingsOffsetY;
            }
        }
    }

    public void startDragging(float mouseX, float mouseY) {
        if (this.draggable && !this.settingsVisible) {
            this.isDragging = true;
            currentlyDragging = this;
            this.offsetX = mouseX - this.x;
            this.offsetY = mouseY - this.y;
        }
    }

    public void stopDragging() {
        this.isDragging = false;
        guideX = guideY = -1.0F;
        if (currentlyDragging == this) {
            currentlyDragging = null;
        }
    }

    public void resetPosition() {
        this.x = this.initialX;
        this.y = this.initialY;
        this.clampToBounds();
    }

    public void toggleSettings(float mouseX, float mouseY) {
        if (!this.settingElements.isEmpty()) {
            for (Dragging d : this.draggingManager.getRenderOrder()) {
                if (d != this && d.settingsVisible) {
                    d.settingsVisible = false;
                }
            }

            if (!this.settingsVisible) {
                this.settingsOffsetX = mouseX - this.x;
                this.settingsOffsetY = mouseY - this.y;
                this.settingsX = mouseX;
                this.settingsY = mouseY;
                this.scaleAnimation.setValue(0.01F);
                this.settingsVisible = true;
            } else {
                this.settingsVisible = false;
            }
        }
    }

    public void renderOverlay(Object stack, float mouseX, float mouseY) {
        boolean chatOpen = mc.currentScreen instanceof ChatScreen;
        if (!chatOpen) {
            this.settingsVisible = false;
            if (this.isDragging) {
                this.isDragging = false;
                currentlyDragging = null;
                this.draggingManager.save();
            }
        } else {
            if (this.isDragging && mc.getWindow() != null) {
                if (guideX >= 0.0F) RenderUtil.drawRoundedRectangle(guideX, 0.0F, 0.7F,
                        mc.getWindow().getScaledHeight(), 0.0F, 0x99A7E9E2);
                if (guideY >= 0.0F) RenderUtil.drawRoundedRectangle(0.0F, guideY,
                        mc.getWindow().getScaledWidth(), 0.7F, 0.0F, 0x99A7E9E2);
            }
            if (!this.draggable && "Уведомления".equals(this.name)) {
                this.updateNotificationBounds();
            }

            Dragging topmostHovered = this.draggingManager.getTopmostDraggable(mouseX, mouseY);
            this.isHovered =
                    chatOpen
                            && currentlyDragging == null
                            && topmostHovered == this
                            && !this.isAnySettingsOpen()
                            && !this.settingsVisible;
            this.textAlphaAnimation.update(this.isHovered ? 1.0F : 0.0F);
            if (this.textAlphaAnimation.getValue() > 0.0F && this.isVisible()) {
                this.renderTooltip(stack);
            }
        }
    }

    public float[] getSettingsBounds() {
        float elemW = 75.0F;
        float offset = 24.0F;

        for (Object element : this.settingElements) {
            if (element instanceof DraggingBooleanElement dbe) {
                float textWidth = Fonts.sf_medium[12].getWidth(dbe.getSetting().name);
                elemW = Math.max(elemW, textWidth + offset);
            } else if (element instanceof DraggingModeElement dme) {
                float textWidth = Fonts.sf_medium[12].getWidth(dme.getSetting().name);
                elemW = Math.max(elemW, textWidth + offset);
            }
        }

        float totalHeight = 4.0F;

        for (Object elementx : this.settingElements) {
            if (elementx instanceof DraggingBooleanElement dbe) {
                totalHeight += dbe.getHeight();
            } else if (elementx instanceof DraggingModeElement dme) {
                totalHeight += dme.getHeight();
            }
        }

        int screenWidth = mc.getWindow() != null ? mc.getWindow().getScaledWidth() : 960;
        int screenHeight = mc.getWindow() != null ? mc.getWindow().getScaledHeight() : 540;
        float drawSettingsX =
                MathHelper.clamp(this.settingsX, 4.0F, Math.max(4.0F, screenWidth - elemW - 4.0F));
        float drawSettingsY =
                MathHelper.clamp(
                        this.settingsY, 4.0F, Math.max(4.0F, screenHeight - totalHeight - 4.0F));
        return new float[] {drawSettingsX, drawSettingsY, elemW, totalHeight};
    }

    public boolean isMouseOverSettings(float mouseX, float mouseY) {
        if (this.settingsVisible && !this.settingElements.isEmpty()) {
            float[] bounds = this.getSettingsBounds();
            return mouseX >= bounds[0]
                    && mouseX <= bounds[0] + bounds[2]
                    && mouseY >= bounds[1]
                    && mouseY <= bounds[1] + bounds[3];
        } else {
            return false;
        }
    }

    public boolean handleSettingsClick(float mouseX, float mouseY, int button) {
        if (this.settingsVisible && !this.settingElements.isEmpty()) {
            float[] bounds = this.getSettingsBounds();
            float drawSettingsX = bounds[0];
            float drawSettingsY = bounds[1];
            float elemW = bounds[2];
            float totalHeight = bounds[3];
            if (mouseX >= drawSettingsX
                    && mouseX <= drawSettingsX + elemW
                    && mouseY >= drawSettingsY
                    && mouseY <= drawSettingsY + totalHeight) {
                float currentY = drawSettingsY + 1.0F;

                for (Object element : this.settingElements) {
                    if (element instanceof DraggingBooleanElement dbe) {
                        dbe.setX(drawSettingsX);
                        dbe.setY(currentY);
                        dbe.setWidth(elemW);
                        if (dbe.isHovered(mouseX, mouseY)) {
                            dbe.mouseClicked(mouseX, mouseY, button);
                            return true;
                        }

                        currentY += dbe.getHeight();
                    } else if (element instanceof DraggingModeElement dme) {
                        dme.setX(drawSettingsX);
                        dme.setY(currentY);
                        dme.setWidth(elemW);
                        if (dme.isHovered(mouseX, mouseY)) {
                            dme.mouseClicked(mouseX, mouseY, button);
                            return true;
                        }

                        currentY += dme.getHeight();
                    }
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void renderSettingsWindowTop(Object stack, float mouseX, float mouseY) {
        this.scaleAnimation.update(this.settingsVisible ? 1.0F : 0.0F);
        float scaleVal = this.scaleAnimation.getValue();
        if (!(scaleVal <= 0.01F) && !this.settingElements.isEmpty()) {
            float[] bounds = this.getSettingsBounds();
            float drawSettingsX = bounds[0];
            float drawSettingsY = bounds[1];
            float elemW = bounds[2];
            float totalHeight = bounds[3];
            RenderUtil.scaleStart(
                    drawSettingsX + elemW / 2.0F, drawSettingsY + totalHeight / 2.0F, scaleVal);
            int windowBgCol = ThemeEditor.getColor(ThemeSettings.WINDOW_BG);
            BlurUtil.drawBlurredRoundedRectangle(
                    drawSettingsX, drawSettingsY, elemW, totalHeight, 3.0F, windowBgCol, 1.0F);
            float currentY = drawSettingsY + 1.0F;

            for (Object element : this.settingElements) {
                if (element instanceof DraggingBooleanElement dbe) {
                    dbe.setX(drawSettingsX);
                    dbe.setY(currentY);
                    dbe.setWidth(elemW);
                    dbe.render(stack, mouseX, mouseY, 1.0F);
                    currentY += dbe.getHeight();
                } else if (element instanceof DraggingModeElement dme) {
                    dme.setX(drawSettingsX);
                    dme.setY(currentY);
                    dme.setWidth(elemW);
                    dme.render(stack, mouseX, mouseY, 1.0F);
                    currentY += dme.getHeight();
                }
            }

            RenderUtil.scaleEnd();
        }
    }

    private void renderTooltip(Object stack) {
        float textHeight = Fonts.sf_regular[11].getHeight();
        String settingsText = "ПКМ - Дополнительные настройки";
        float settingsTextWidth = Fonts.sf_regular[11].getWidth(settingsText);
        int screenWidth = mc.getWindow() != null ? mc.getWindow().getScaledWidth() : 960;
        int screenHeight = mc.getWindow() != null ? mc.getWindow().getScaledHeight() : 540;
        float screenCenterY = screenHeight / 2.0F;
        float textX = this.x + 2.0F;
        float textY =
                this.y + this.height < screenCenterY
                        ? this.y + this.height + 2.5F
                        : this.y - textHeight - 1.0F;
        textX = Math.min(textX, screenWidth - settingsTextWidth);
        textY = MathHelper.clamp(textY, 0.0F, screenHeight - textHeight);
        float alpha =
                ThemeEditor.getAlpha(ThemeSettings.TOOLTIP)
                        / 255.0F
                        * this.textAlphaAnimation.getValue();
        int color = ColorUtil.applyOpacity(ThemeEditor.getColor(ThemeSettings.TOOLTIP), alpha);
        if (!this.draggable) {
            Fonts.sf_regular[11].drawString(
                    stack, settingsText, (double) textX, (double) textY, color);
        } else {
            String resetText = "СКМ - Сбросить расположение";
            float resetTextWidth = Fonts.sf_regular[11].getWidth(resetText);
            textX = Math.min(textX, screenWidth - Math.max(resetTextWidth, settingsTextWidth));
            textY = MathHelper.clamp(textY, 0.0F, screenHeight - textHeight);
            float settingsTextY =
                    this.y + this.height < screenCenterY
                            ? textY + textHeight + 2.5F
                            : textY - textHeight - 2.5F;
            settingsTextY +=
                    (1.0F - this.textAlphaAnimation.getValue())
                            * (this.y + this.height < screenCenterY
                                    ? -textHeight - 2.0F
                                    : textHeight + 2.0F);
            settingsTextY = MathHelper.clamp(settingsTextY, 0.0F, screenHeight - textHeight);
            Fonts.sf_regular[11].drawString(
                    stack, resetText, (double) textX, (double) textY, color);
            Fonts.sf_regular[11].drawString(
                    stack, settingsText, (double) textX, (double) settingsTextY, color);
        }
    }

    private boolean isAnySettingsOpen() {
        for (Dragging d : this.draggingManager.getRenderOrder()) {
            if (d != null && d.settingsVisible) {
                return true;
            }
        }

        return false;
    }

    private boolean isTopmostUnderMouse(float mouseX, float mouseY) {
        return this.draggingManager.getTopmostDraggable(mouseX, mouseY) == this;
    }
}
