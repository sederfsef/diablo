package diadlo.ui.gui.elements;

import diadlo.ui.gui.Panel;
import diadlo.ui.gui.animate.AnimationUtil;
import diadlo.ui.gui.font.StyledFont;

public class Element implements IBuilder {
    private float x;
    private float y;
    private float width;
    private float height;
    private Panel panel;
    private final AnimationUtil visibilityAnimation = new AnimationUtil(0.0F, 15.0F);
    private final StyledFont.TextScrollState scrollState = new StyledFont.TextScrollState();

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

    public Panel getPanel() {
        return this.panel;
    }

    public void setPanel(Panel panel) {
        this.panel = panel;
    }

    public StyledFont.TextScrollState getScrollState() {
        return this.scrollState;
    }

    public boolean isHovered(float mouseX, float mouseY) {
        return mouseX >= this.x
                && mouseX <= this.x + this.width
                && mouseY >= this.y
                && mouseY <= this.y + this.height;
    }

    public boolean isHovered(float mouseX, float mouseY, float height) {
        return mouseX >= this.x
                && mouseX <= this.x + this.width
                && mouseY >= this.y
                && mouseY <= this.y + height;
    }

    public boolean isVisible() {
        return true;
    }

    public float getVisibilityAnimation() {
        this.visibilityAnimation.update(this.isVisible() ? 1.0F : 0.0F);
        return this.visibilityAnimation.getValue();
    }
}
