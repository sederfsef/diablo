package diadlo.ui.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import org.lwjgl.glfw.GLFW;

import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.render.RenderEvent;
import diadlo.module.impl.misc.ClickGui;
import diadlo.module.api.Category;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.gui.additionals.Searcher;
import diadlo.ui.gui.elements.Element;
import diadlo.ui.gui.elements.ModuleElement;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.guihandlers.BindingPanelHandler;
import diadlo.ui.gui.guihandlers.ColorPickerHandler;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.GradientUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.ClientSounds;
import diadlo.ui.gui.util.MathUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DropDown extends Screen {
    private static DropDown INSTANCE;
    private static volatile boolean eventsRegistered = false;
    private final List<Panel> panels = new ArrayList<>();
    private final Searcher searchField;
    private final ColorPickerHandler colorPickerManager;
    private final BindingPanelHandler bindingPanelManager;
    private boolean themeEditorVisible;
    public void toggleThemeEditor() {
        this.themeEditorVisible = !this.themeEditorVisible;
    }
    private float fadeAlpha = 0.0F;
    private boolean isClosing = false;
    private long lastAnimationFrame;

    public static synchronized DropDown getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new DropDown();
        }

        return INSTANCE;
    }

    public DropDown() {
        super(Text.literal("DropDown"));
        INSTANCE = this;

        for (Category category : Category.values()) {
            this.panels.add(new Panel(category));
        }

        this.panels.add(new ThemeEditor());
        this.searchField = new Searcher(0.0F, 0.0F, 95.0F, 20.0F);
        this.colorPickerManager = new ColorPickerHandler(this.panels);
        this.bindingPanelManager = new BindingPanelHandler();
        registerEventHandlers();
    }

    public static float getGuiScale() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null) {
            float fbWidth = mc.getWindow().getFramebufferWidth();
            return fbWidth <= 0.0F ? 2.0F : Math.min(2.0F, Math.max(1.0F, fbWidth / 680.0F)) * ClickGui.guiScale.get().floatValue();
        } else {
            return 2.0F;
        }
    }

    public static float getMouseGuiX() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null) {
            float fbWidth = mc.getWindow().getFramebufferWidth();
            float winWidth = mc.getWindow().getWidth();
            return winWidth <= 0.0F
                    ? 0.0F
                    : (float) (mc.mouse.getX() * (fbWidth / winWidth)) / getGuiScale();
        } else {
            return 0.0F;
        }
    }

    public static float getMouseGuiY() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null) {
            float fbHeight = mc.getWindow().getFramebufferHeight();
            float winHeight = mc.getWindow().getHeight();
            return winHeight <= 0.0F
                    ? 0.0F
                    : (float) (mc.mouse.getY() * (fbHeight / winHeight)) / getGuiScale();
        } else {
            return 0.0F;
        }
    }

    public static void registerEventHandlers() {
        if (!eventsRegistered) {
            eventsRegistered = true;
            EventManager.register(
                    new Object() {
                        @EventInit
                        public void onRender(RenderEvent event) {
                            MinecraftClient client = event.client();
                            if (client != null
                                    && client.currentScreen instanceof DropDown dropDown) {
                                RenderUtil.setRenderer(event.renderer());
                                int mouseX = (int) DropDown.getMouseGuiX();
                                int mouseY = (int) DropDown.getMouseGuiY();
                                dropDown.renderDropDown(
                                        event.renderer(),
                                        mouseX,
                                        mouseY,
                                        client.getRenderTickCounter().getDynamicDeltaTicks());
                            }
                        }
                    });
        }
    }

    public BindingPanelHandler getBindingPanelManager() {
        return this.bindingPanelManager;
    }

    public ColorPickerHandler getColorPickerManager() {
        return this.colorPickerManager;
    }

    public boolean isSearchFocused() {
        return this.searchField != null && this.searchField.isFocused();
    }

    protected void init() {
        super.init();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.mouse != null) client.mouse.unlockCursor();
        this.isClosing = false;
        this.fadeAlpha = 0.0F;
        this.themeEditorVisible = false;
        this.lastAnimationFrame = System.nanoTime();
        ClientSounds.getInstance().playMenuOpenSound();
    }

    public void tick() {
        this.updateMovementKeysWhileOpen();
        super.tick();
    }

    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    public void renderDropDown(Renderer2D renderer, int mouseX, int mouseY, float partialTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.mouse != null && mc.mouse.isCursorLocked()) mc.mouse.unlockCursor();
        if (mc.getWindow() != null) {
            long handle = mc.getWindow().getHandle();
            if (GLFW.glfwGetInputMode(handle, GLFW.GLFW_CURSOR) != GLFW.GLFW_CURSOR_NORMAL) {
                GLFW.glfwSetInputMode(handle, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
            }
        }
        if (mc.getWindow() != null) {
            long now = System.nanoTime();
            float elapsed = Math.min(0.05F, Math.max(0.0F,
                    (now - this.lastAnimationFrame) / 1_000_000_000.0F));
            this.lastAnimationFrame = now;
            float speed = Math.max(0.5F, ClickGui.guiAnimationSpeed.get().floatValue());
            if (this.isClosing) {
                this.fadeAlpha -= elapsed * speed / 0.22F;
                if (this.fadeAlpha <= 0.0F) {
                    this.fadeAlpha = 0.0F;
                    this.isClosing = false;
                    this.searchField.setText("");

                    for (Panel panel : this.panels) {
                        if (panel instanceof ThemeEditor te) {
                            te.clearContextMenu();
                        }
                    }

                    MinecraftClient.getInstance().setScreen(null);
                    return;
                }
            } else {
                this.fadeAlpha = Math.min(1.0F, this.fadeAlpha + elapsed * speed / 0.28F);
            }

            float guiScale = getGuiScale();
            renderer.pushScale(guiScale);

            try {
                this.renderWithScale(mouseX, mouseY, this.fadeAlpha, guiScale);
            } finally {
                renderer.popScale();
            }
        }
    }

    private void renderWithScale(int mouseX, int mouseY, float anim, float guiScale) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() != null) {
            int winWidth = (int) (mc.getWindow().getFramebufferWidth() / guiScale);
            int winHeight = (int) (mc.getWindow().getFramebufferHeight() / guiScale);
            float rawAlpha = Math.max(0.0F, Math.min(1.0F, anim));
            float alpha = rawAlpha * rawAlpha * (3.0F - 2.0F * rawAlpha);
            float spring = 1.0F - (float) (Math.exp(-7.0F * rawAlpha) * Math.cos(10.0F * rawAlpha));
            String style = ClickGui.guiAnimation.get();
            float scale = switch (style) {
                case "MacBook" -> 0.82F + 0.18F * spring;
                case "Масштаб" -> 0.72F + 0.28F * alpha;
                case "Затухание", "Сдвиг" -> 1.0F;
                default -> 0.93F + 0.07F * alpha;
            };
            float cx = winWidth / 2.0F;
            float cy = winHeight / 2.0F;
            RenderUtil.scaleStart(cx, cy, scale);

            try {
                MatrixStack matrixStack = new MatrixStack();
                renderWeather(winWidth, winHeight);

                for (Panel panel : this.panels) {
                    if (!this.isPanelHidden(panel)) {
                        this.setPanelPosition(
                                panel,
                                winWidth,
                                winHeight,
                                (Category.values().length - 1) * 128,
                                120.0F,
                                6.0F,
                                275.0F,
                                (float) Math.max(0.0, Math.min(1.0,
                                        ((style.equals("Затухание") || style.equals("Масштаб")) ? 1.0F :
                                        (alpha - (panel.getCategory() == null ? 0.0F
                                                : panel.getCategory().ordinal() * 0.035F)) / 0.86F))));
                        panel.render(matrixStack, mouseX, mouseY, alpha);
                    }
                }

                this.searchField.setX((winWidth - this.searchField.getWidth()) / 2.0F);
                this.searchField.setY(winHeight / 2.0F + 150.0F);
                this.searchField.render(matrixStack);
                this.updatePanelModules();
                this.renderModuleDescriptions(matrixStack, mouseX, mouseY, winWidth);
                this.colorPickerManager.render(matrixStack, mouseX, mouseY);
                this.bindingPanelManager.render(matrixStack, mouseX, mouseY);
            } finally {
                RenderUtil.scaleEnd();
            }
        }
    }

    private void renderWeather(int width, int height) {
        String effect = ClickGui.guiWeather.get();
        if (effect.equals("Выключен")) return;
        Renderer2D renderer = diadlo.Diadlo.getRenderer();
        if (renderer == null || width <= 0 || height <= 0) return;
        int count = Math.min(100, Math.max(10, ClickGui.guiWeatherDensity.get().intValue()));
        double seconds = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < count; i++) {
            double seed = i * 0.6180339887498949;
            float x = (float) ((seed * width * 19.0 + Math.sin(seconds * 0.4 + i) * 13.0) % width);
            if (x < 0.0F) x += width;
            float velocity = effect.equals("Дождь") ? 150.0F : 16.0F + (i % 7) * 4.0F;
            float y = (float) ((seed * height * 13.0 + seconds * velocity) % height);
            int color = switch (effect) {
                case "Дождь" -> 0x805B9FD6;
                case "Хеллоуин" -> i % 4 == 0 ? 0x99BC75DB : 0x99F69239;
                case "Сакура" -> 0xA7F6A2C0;
                case "Звёзды" -> 0xA7DDE5FF;
                default -> 0xAADDEEFF;
            };
            if (effect.equals("Хеллоуин")) {
                renderer.rect(x, y, 5.0F, 5.0F, 1.5F, color);
                renderer.rect(x + 1.0F, y + 1.5F, 0.7F, 0.7F, 0.0F, 0xCC172026);
                renderer.rect(x + 3.2F, y + 1.5F, 0.7F, 0.7F, 0.0F, 0xCC172026);
                renderer.rect(x + 2.1F, y - 1.0F, 0.8F, 1.3F, 0.0F, 0xCC65B976);
                continue;
            }
            float size = effect.equals("Дождь") ? 1.0F : 1.5F + i % 3;
            renderer.rect(x, y, size, effect.equals("Дождь") ? 12.0F : size,
                    effect.equals("Дождь") ? 0.0F : size * 0.5F, color);
        }
    }

    private void updateMovementKeysWhileOpen() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null && mc.getWindow() != null) {
            KeyBinding[] keys =
                    new KeyBinding[] {
                        mc.options.forwardKey,
                        mc.options.backKey,
                        mc.options.leftKey,
                        mc.options.rightKey,
                        mc.options.jumpKey
                    };
            long handle = mc.getWindow().getHandle();

            for (KeyBinding keyBinding : keys) {
                int code =
                        InputUtil.fromTranslationKey(keyBinding.getBoundKeyTranslationKey())
                                .getCode();
                boolean isKeyPressed = code > 0 && GLFW.glfwGetKey(handle, code) == 1;
                keyBinding.setPressed(isKeyPressed);
            }
        }
    }

    private boolean isPanelHidden(Panel panel) {
        return panel instanceof ThemeEditor && !this.themeEditorVisible;
    }

    private void setPanelPosition(
            Panel panel,
            int windowWidth,
            int windowHeight,
            float width,
            float panelWidth,
            float offset,
            float panelHeight,
            float animation) {
        float baseY = windowHeight / 2.0F - panelHeight / 2.0F + 0.5F
                + (1.0F - animation) * 18.0F;
        if (panel instanceof ThemeEditor) {
            panel.setX(10.0F);
            panel.setY(baseY);
        } else if (panel.getCategory() != null) {
            panel.setX(
                    windowWidth / 2.0F
                            - width / 2.0F
                            + panel.getCategory().ordinal() * (panelWidth + offset)
                            + offset / 2.0F
                            + 67.0F
                            - (panelWidth + offset));
            panel.setY(baseY);
        }
    }

    private void renderModuleDescriptions(
            MatrixStack matrixStack, int mouseX, int mouseY, int winWidth) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() != null) {
            for (Panel panel : this.panels) {
                float visibleTop = panel.getY() + 28.0F;
                float visibleBottom = visibleTop + panel.getHeight() - 28.0F;
                if (!(mouseY < visibleTop) && !(mouseY > visibleBottom)) {
                    for (ModuleElement element : panel.getModules()) {
                        if (MathUtil.isHovered(
                                mouseX,
                                mouseY,
                                element.getX(),
                                element.getY(),
                                element.getWidth(),
                                element.getHeight())) {
                            float elementTop = element.getY();
                            float elementBottom = elementTop + element.getHeight();
                            if (elementBottom > visibleTop && elementTop < visibleBottom) {
                                String description = element.getModule().getDescription();
                                if (description != null && !description.isEmpty()) {
                                    int tooltipX =
                                            (int)
                                                    ((winWidth
                                                                    - Fonts.sf_medium[18].getWidth(
                                                                            description))
                                                            / 2.0F);
                                    Text gradientText =
                                            GradientUtil.gradient(
                                                    "b",
                                                    ColorUtil.gradientInterface(90),
                                                    ThemeEditor.getColor(ThemeSettings.LOGO),
                                                    90,
                                                    45.0F);
                                    Fonts.vesence[18].drawText(
                                            matrixStack, gradientText, tooltipX - 6, 96.0F, -1);
                                    Fonts.sf_medium[18].drawString(
                                            matrixStack,
                                            description,
                                            tooltipX + 6,
                                            95.0F,
                                            ThemeEditor.getColor(ThemeSettings.TOOLTIP));
                                }

                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    private void updatePanelModules() {
        String searchText = this.searchField.getText().toLowerCase();

        for (Panel panel : this.panels) {
            if (!(panel instanceof ThemeEditor)) {
                if (searchText.isEmpty()) {
                    panel.setModules(new ArrayList<>(panel.getAllModules()));
                } else {
                    List<ModuleElement> filteredModules =
                            panel.getAllModules().stream()
                                    .filter(
                                            module ->
                                                    module.getModule()
                                                            .getName()
                                                            .toLowerCase()
                                                            .contains(searchText))
                                    .collect(Collectors.toList());
                    panel.setModules(filteredModules);
                }
            }
        }
    }

    public boolean shouldPause() {
        return false;
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    public boolean mouseScrolled(
            double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        float actualMouseX = getMouseGuiX();
        float actualMouseY = getMouseGuiY();

        for (Panel panel : this.panels) {
            if ((!(panel instanceof ThemeEditor) || this.themeEditorVisible)
                    && MathUtil.isHovered(
                            actualMouseX,
                            actualMouseY,
                            panel.getX(),
                            panel.getY(),
                            panel.getWidth(),
                            panel.getHeight())) {
                boolean scrolled = panel.mouseScrolled(actualMouseX, actualMouseY, verticalAmount);
                if (scrolled) {
                    if (this.colorPickerManager.hasOpenColorPicker(panel)) {
                        this.colorPickerManager.closeAllPickers();
                    }

                    if (this.bindingPanelManager.isActive()) {
                        this.bindingPanelManager.close();
                    }

                    return true;
                }
            }
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean charTyped(CharInput input) {
        char codePoint = (char) input.codepoint();
        int modifiers = input.modifiers();

        for (Panel panel : this.panels) {
            if (!(panel instanceof ThemeEditor) || this.themeEditorVisible) {
                panel.charTyped(codePoint, modifiers);
            }
        }

        if (this.searchField.isFocused()) {
            this.searchField.charTyped(codePoint);
            return true;
        } else {
            return super.charTyped(input);
        }
    }

    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        int scanCode = input.scancode();
        int modifiers = input.modifiers();
        for (Panel panel : panels) for (ModuleElement element : panel.getModules()) {
            if (element.isBind()) {
                element.getModule().bind = keyCode == 256 || keyCode == 261 || keyCode == 259 ? -1 : keyCode;
                element.setBind(false);
                if (diadlo.Diadlo.get.configManager != null) diadlo.Diadlo.get.configManager.autoSave();
                return true;
            }
        }
        if (this.searchField.isFocused()) {
            this.searchField.keyPressed(keyCode, scanCode, modifiers);
            return true;
        } else if (this.bindingPanelManager.keyPressed(keyCode)) {
            return true;
        } else {
            for (Panel panel : this.panels) {
                if (!(panel instanceof ThemeEditor) || this.themeEditorVisible) {
                    panel.keyPressed(keyCode, scanCode, modifiers);
                }
            }

            if (keyCode == 256) {
                this.startClose();
                this.searchField.setText("");
                return true;
            } else {
                return super.keyPressed(input);
            }
        }
    }

    public boolean keyReleased(KeyInput input) {
        return super.keyReleased(input);
    }

    public boolean mouseClicked(Click click, boolean doubled) {
        float mouseX = getMouseGuiX();
        float mouseY = getMouseGuiY();
        int button = click.button();
        if (this.colorPickerManager.handleMouseClicked(mouseX, mouseY, button)) {
            return true;
        } else if (this.bindingPanelManager.isActive()
                && this.bindingPanelManager.mouseClicked(mouseX, mouseY, button)) {
            return true;
        } else {
            if (button == 2) {
                ModuleElement hovered =
                        this.findHoveredModuleHeaderElement((int) mouseX, (int) mouseY);
                if (hovered != null) {
                    for (Panel panel : panels) for (ModuleElement element : panel.getModules()) element.setBind(false);
                    hovered.setBind(true);
                    return true;
                }
            }

            for (Panel panel : this.panels) {
                if (panel instanceof ThemeEditor themeEditor
                        && this.themeEditorVisible
                        && MathUtil.isHovered(
                                mouseX,
                                mouseY,
                                themeEditor.getX(),
                                themeEditor.getY(),
                                themeEditor.getWidth(),
                                themeEditor.getHeight())) {
                    themeEditor.mouseClicked(mouseX, mouseY, button);
                    return true;
                }
            }

            if (this.searchField.mouseClicked(mouseX, mouseY)) {
                return true;
            } else {
                if (button == 1) {
                    ModuleElement hovered =
                            this.findHoveredModuleElement((int) mouseX, (int) mouseY);
                    if (hovered != null
                            && hovered.getElements().stream().anyMatch(Element::isVisible)) {
                        for (Panel panelx : this.panels) {
                            if (!this.isPanelHidden(panelx) && !(panelx instanceof ThemeEditor)) {
                                for (ModuleElement element : panelx.getModules()) {
                                    if (element != hovered) {
                                        element.setOpen(false);
                                    }
                                }
                            }
                        }
                    }
                }

                for (Panel panelxx : this.panels) {
                    if (!this.isPanelHidden(panelxx)) {
                        panelxx.mouseClicked(mouseX, mouseY, button);
                    }
                }

                return super.mouseClicked(click, doubled);
            }
        }
    }

    public boolean mouseReleased(Click click) {
        float mouseX = getMouseGuiX();
        float mouseY = getMouseGuiY();
        int button = click.button();

        for (Panel panel : this.panels) {
            panel.mouseReleased(mouseX, mouseY, button);
        }

        return super.mouseReleased(click);
    }

    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        float mouseX = getMouseGuiX();
        float mouseY = getMouseGuiY();
        int button = click.button();
        float scale = getGuiScale();

        for (Panel panel : this.panels) {
            if (!this.isPanelHidden(panel)
                    && MathUtil.isHovered(
                            mouseX,
                            mouseY,
                            panel.getX(),
                            panel.getY(),
                            panel.getWidth(),
                            panel.getHeight())
                    && panel.mouseDragged(
                            mouseX, mouseY, button, offsetX / scale, offsetY / scale)) {
                return true;
            }
        }

        return super.mouseDragged(click, offsetX, offsetY);
    }

    public void startClose() {
        if (!this.isClosing) {
            this.isClosing = true;
            this.colorPickerManager.closeAllPickers();
            this.bindingPanelManager.close();
            ClientSounds.getInstance().playMenuCloseSound();
        }
    }

    public void close() {
        this.startClose();
    }

    private ModuleElement findHoveredModuleElement(int mouseX, int mouseY) {
        for (Panel panel : this.panels) {
            if (!this.isPanelHidden(panel) && !(panel instanceof ThemeEditor)) {
                float visibleTop = panel.getY() + 28.0F;
                float visibleBottom = visibleTop + panel.getHeight() - 35.0F;
                if (!(mouseY < visibleTop) && !(mouseY > visibleBottom)) {
                    for (ModuleElement element : panel.getModules()) {
                        if (MathUtil.isHovered(
                                mouseX,
                                mouseY,
                                element.getX(),
                                element.getY(),
                                element.getWidth(),
                                element.getHeight())) {
                            float elementTop = element.getY();
                            float elementBottom = elementTop + element.getHeight();
                            if (elementBottom > visibleTop && elementTop < visibleBottom) {
                                return element;
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    private ModuleElement findHoveredModuleHeaderElement(int mouseX, int mouseY) {
        for (Panel panel : this.panels) {
            if (!this.isPanelHidden(panel) && !(panel instanceof ThemeEditor)) {
                float visibleTop = panel.getY() + 28.0F;
                float visibleBottom = visibleTop + panel.getHeight() - 35.0F;
                if (!(mouseY < visibleTop) && !(mouseY > visibleBottom)) {
                    for (ModuleElement element : panel.getModules()) {
                        if (MathUtil.isHovered(
                                mouseX,
                                mouseY,
                                element.getX(),
                                element.getY(),
                                element.getWidth(),
                                15.0F)) {
                            float elementTop = element.getY();
                            float elementBottom = elementTop + element.getHeight();
                            if (elementBottom > visibleTop && elementTop < visibleBottom) {
                                return element;
                            }
                        }
                    }
                }
            }
        }

        return null;
    }
}
