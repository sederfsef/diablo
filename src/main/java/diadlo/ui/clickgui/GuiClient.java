package diadlo.ui.clickgui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import org.lwjgl.glfw.GLFW;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.render.RenderEvent;
import diadlo.module.api.Category;
import diadlo.module.api.Module;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.compact.CompactGuiClick;
import diadlo.ui.clickgui.compact.CompactGuiScreen;
import diadlo.ui.clickgui.compact.CompactModuleWindow;
import diadlo.ui.clickgui.compact.setting.CompactGuiMouseClickedSetting;
import diadlo.ui.clickgui.component.main.GuiCharTyped;
import diadlo.ui.clickgui.component.main.GuiInit;
import diadlo.ui.clickgui.component.main.GuiKeyPressed;
import diadlo.ui.clickgui.component.main.GuiMouseDragged;
import diadlo.ui.clickgui.component.main.GuiMouseReleased;
import diadlo.ui.clickgui.component.main.GuiShouldCloseOnEsc;
import diadlo.ui.clickgui.component.render.GuiRender;
import diadlo.utils.player.MovementManager;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class GuiClient extends Screen {
    public MinecraftClient mc = MinecraftClient.getInstance();
    private static volatile boolean eventsRegistered = false;

    public GuiClient() {
        super(Text.literal("Gui"));
    }

    public static void registerEventHandlers() {
        if (!eventsRegistered) {
            eventsRegistered = true;
            EventManager.register(
                    new Object() {
                        @EventInit
                        public void onRender(RenderEvent event) {
                            MinecraftClient client = event.client();
                            if (client != null && client.currentScreen instanceof GuiClient) {
                                double[] mouseX = new double[1];
                                double[] mouseY = new double[1];
                                if (client.getWindow() != null) {
                                    GLFW.glfwGetCursorPos(
                                            client.getWindow().getHandle(), mouseX, mouseY);
                                    if (client.mouse != null) {
                                        client.mouse.unlockCursor();
                                    }
                                }

                                int mouseXInt = (int) mouseX[0];
                                int mouseYInt = (int) mouseY[0];
                                DrawContext drawContext = null;
                                GuiRender.render(
                                        event.renderer(),
                                        drawContext,
                                        mouseXInt,
                                        mouseYInt,
                                        client.getRenderTickCounter().getDynamicDeltaTicks());
                            }
                        }
                    });
        }
    }

    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    public boolean mouseClicked(Click click, boolean doubled) {
        Renderer2D renderer = Diadlo.getRenderer();
        if (renderer != null) {
            int scaledX = (int) click.x();
            int scaledY = (int) click.y();
            if (CompactGuiClick.mouseClicked(renderer, scaledX, scaledY, click.button())) {
                return true;
            }
        }

        return super.mouseClicked(click, doubled);
    }

    public boolean mouseReleased(Click click) {
        GuiMouseReleased.mouseReleased();
        CompactModuleWindow.onRelease();
        return super.mouseReleased(click);
    }

    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        return GuiMouseDragged.mouseDragged(click.x(), click.y(), click.button(), offsetX, offsetY)
                ? true
                : super.mouseDragged(click, offsetX, offsetY);
    }

    public boolean mouseScrolled(
            double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        return CompactGuiClick.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
                ? true
                : super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean keyPressed(KeyInput input) {
        if (CompactGuiClick.keyPressed(input.key(), input.scancode(), input.modifiers())) {
            return true;
        } else {
            return GuiKeyPressed.keyPressed(input.key(), input.scancode(), input.modifiers())
                    ? true
                    : super.keyPressed(input);
        }
    }

    public boolean charTyped(CharInput input) {
        if (CompactGuiClick.charTyped((char) input.codepoint(), input.modifiers())) {
            return true;
        } else {
            return GuiCharTyped.charTyped((char) input.codepoint(), input.modifiers())
                    ? true
                    : super.charTyped(input);
        }
    }

    public boolean shouldCloseOnEsc() {
        return GuiShouldCloseOnEsc.shouldCloseOnEsc();
    }

    public void close() {
        MovementManager.getInstance().unlockMovement("Search");
        MovementManager.getInstance().unlockMovement("StringSetting");
        GuiScreen.activeSearch = false;
        GuiScreen.searchText = "";
        GuiScreen.textSelectAll = false;
        CompactGuiScreen.searchActive = false;
        CompactGuiScreen.searchText = "";
        CompactGuiScreen.searchSelectAll = false;
        if (GuiScreen.activeStringSetting != null) {
            GuiScreen.activeStringSetting.active = false;
            GuiScreen.activeStringSetting = null;
        }

        if (GuiScreen.editingSliderSetting != null) {
            CompactGuiMouseClickedSetting.commitSliderEdit(GuiScreen.editingSliderSetting);
        }

        MovementManager.getInstance().unlockMovement("SliderEdit");
        CompactGuiScreen.unfreezeScale();
        this.saveGuiState();
        super.close();
    }

    public void removed() {
        MovementManager.getInstance().unlockMovement("Search");
        MovementManager.getInstance().unlockMovement("StringSetting");
        MovementManager.getInstance().unlockMovement("SliderEdit");
        this.saveGuiState();
        super.removed();
    }

    private void saveGuiState() {
        if (Diadlo.get.guiManager != null) {
            Category currentCategory =
                    CompactGuiScreen.selectedCategory != null
                            ? CompactGuiScreen.selectedCategory
                            : GuiScreen.selectedCategories;
            Map<Category, Float> savedScrolls = new EnumMap<>(Category.class);

            for (Category category : Category.values()) {
                savedScrolls.put(category, GuiScreen.getPanelScrollUtil(category).getScroll());
            }

            if (currentCategory != null) {
                savedScrolls.put(currentCategory, CompactGuiScreen.moduleScroll.getScroll());
            }

            String openModule =
                    CompactGuiScreen.selectedModule != null
                            ? CompactGuiScreen.selectedModule.name
                            : (GuiScreen.selectedModule != null
                                    ? GuiScreen.selectedModule.name
                                    : "");
            Diadlo.get.guiManager.saveGuiState(currentCategory, openModule, savedScrolls);
        }
    }

    public void tick() {
        super.tick();
        if (GuiScreen.exit && (float) GuiScreen.alphaPC.getValue() <= 0.01F) {
            this.close();
            GuiScreen.exit = false;
        }
    }

    public boolean shouldPause() {
        return false;
    }

    public void init() {
        super.init();
        GuiInit.init();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.mouse != null) {
            client.mouse.unlockCursor();
        }

        List<Category> mainCats = new ArrayList<>();

        for (Category c : Category.values()) {
            if (c.isMain()) {
                mainCats.add(c);
            }
        }

        GuiScreen.categories = mainCats.toArray(new Category[0]);
        GuiScreen.width =
                GuiScreen.categories.length * 105.0F + (GuiScreen.categories.length - 1) * 6.0F;
        GuiScreen.height = 210.0F;
        GuiScreen.x = client.getWindow().getScaledWidth() / 2.0F - GuiScreen.width / 2.0F;
        GuiScreen.y = client.getWindow().getScaledHeight() / 2.0F - GuiScreen.height / 2.0F;
        GuiScreen.mainAnimation.reset();
        if (Diadlo.get.guiManager != null) {
            GuiScreen.selectedCategories = Diadlo.get.guiManager.getCurrentCategory();
        } else {
            GuiScreen.selectedCategories = Category.COMBAT;
        }

        for (Category category : Category.values()) {
            GuiScreen.getPanelScrollUtil(category)
                    .setScroll(
                            Diadlo.get.guiManager != null
                                    ? Diadlo.get.guiManager.getCategoryScroll(category)
                                    : 0.0F);
        }

        CompactGuiScreen.selectedCategory = GuiScreen.selectedCategories;
        CompactGuiScreen.selectedModule = null;
        CompactModuleWindow.closeAll();
        if (Diadlo.get.guiManager != null && Diadlo.get.manager != null) {
            String savedModule = Diadlo.get.guiManager.getCurrentModule();
            if (savedModule != null && !savedModule.isEmpty()) {
                for (Module m : Diadlo.get.manager.getType(GuiScreen.selectedCategories)) {
                    if (m.name.equals(savedModule)) {
                        CompactGuiScreen.selectedModule = m;
                        GuiScreen.selectedModule = m;
                        break;
                    }
                }
            }
        }

        CompactGuiScreen.moduleScroll.setScroll(
                Diadlo.get.guiManager != null
                        ? Diadlo.get.guiManager.getCategoryScroll(
                                CompactGuiScreen.selectedCategory)
                        : 0.0F);
        if (Diadlo.get.manager != null) {
            GuiScreen.modules = Diadlo.get.manager.getType(GuiScreen.selectedCategories);
        }

        CompactGuiScreen.init();
    }
}
