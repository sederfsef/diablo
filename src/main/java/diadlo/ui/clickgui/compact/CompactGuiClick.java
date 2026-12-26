package diadlo.ui.clickgui.compact;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

import org.lwjgl.glfw.GLFW;

import diadlo.Diadlo;
import diadlo.module.Theme;
import diadlo.module.api.Category;
import diadlo.module.api.Module;
import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.visuals.ThemeModule;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.GuiScreen;
import diadlo.ui.clickgui.compact.setting.CompactGuiMouseClickedSetting;
import diadlo.ui.clickgui.compact.setting.CompactGuiRenderSetting;
import diadlo.ui.clickgui.component.render.GuiRenderModePopup;
import diadlo.utils.player.MovementManager;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.utils.ClipboardUtil;
import diadlo.utils.render.utils.KeyUtil;
import diadlo.utils.render.utils.SoundUtil;

import java.util.List;

@Environment(EnvType.CLIENT)
public class CompactGuiClick {
    public static float[] findColorPickerPosition(Renderer2D renderer2D, HueSetting hueSetting) {
        if (hueSetting == null) {
            return null;
        } else {
            int index = 1;
            float downY = GuiScreen.getScrollUtil().getScroll();
            float downYSetting1 = 0.0F;
            float downYSetting2 = 0.0F;

            for (Module module : GuiScreen.modules) {
                float settingsHeight = 12.0F;
                if (GuiScreen.openSettingsModules.contains(module)) {
                    for (Setting setting : module.getSettingsForGUI()) {
                        settingsHeight +=
                                CompactGuiRenderSetting.getSettingHeight(renderer2D, setting);
                    }

                    settingsHeight = Math.max(settingsHeight, 20.0F);
                }

                if (index % 2 == 0) {
                    float currentDownY = downY + downYSetting2 - 30.0F;
                    if (GuiScreen.openSettingsModules.contains(module)) {
                        float settingY = GuiScreen.y + 64.69F + currentDownY + 4.0F;
                        float settingX = GuiScreen.x + 238.35F + 9.0F;
                        float settingWidth = 111.47F;
                        float totalSettingsHeight = 0.0F;

                        for (Setting setting : module.getSettingsForGUI()) {
                            if (setting == hueSetting) {
                                float pickerX = settingX + settingWidth - 15.0F;
                                float pickerY = settingY + totalSettingsHeight - 5.0F;
                                return new float[] {pickerX, pickerY};
                            }

                            totalSettingsHeight +=
                                    CompactGuiRenderSetting.getSettingHeight(renderer2D, setting)
                                            + 3.0F;
                        }

                        downYSetting2 += settingsHeight;
                    }
                } else {
                    float currentDownY = downY + downYSetting1;
                    if (GuiScreen.openSettingsModules.contains(module)) {
                        float settingY = GuiScreen.y + 64.69F + currentDownY + 4.0F;
                        float settingX = GuiScreen.x + 111.885F + 9.0F;
                        float settingWidth = 111.47F;
                        float totalSettingsHeight = 0.0F;

                        for (Setting setting : module.getSettingsForGUI()) {
                            if (setting == hueSetting) {
                                float pickerX = settingX + settingWidth - 15.0F;
                                float pickerY = settingY + totalSettingsHeight - 5.0F;
                                return new float[] {pickerX, pickerY};
                            }

                            totalSettingsHeight +=
                                    CompactGuiRenderSetting.getSettingHeight(renderer2D, setting)
                                            + 3.0F;
                        }

                        downYSetting1 += settingsHeight;
                    }

                    downY += 30.325F;
                }

                index++;
            }

            return null;
        }
    }

    public static boolean mouseClicked(
            Renderer2D renderer, int rawMouseX, int rawMouseY, int button) {
        int mouseX = (int) CompactGuiScreen.toGuiX(rawMouseX);
        int mouseY = (int) CompactGuiScreen.toGuiY(rawMouseY);
        CompactGuiScreen.searchSelectAll = false;
        GuiScreen.textSelectAll = false;
        if (GuiScreen.activeBindSetting != null && button >= 0) {
            GuiScreen.activeBindSetting.key = -100 - button;
            GuiScreen.activeBindSetting.active = false;
            GuiScreen.activeBindSetting = null;
            if (Diadlo.get.configManager != null) {
                Diadlo.get.configManager.autoSave();
            }

            return true;
        } else if (GuiScreen.activeModeSetting != null && GuiScreen.activeModeSetting.opened) {
            if (button == 0 && GuiRenderModePopup.isHovered(mouseX, mouseY)) {
                int hoveredIndex = GuiRenderModePopup.getHoveredIndex(mouseX, mouseY);
                if (hoveredIndex >= 0) {
                    GuiScreen.activeModeSetting.currentMode =
                            GuiScreen.activeModeSetting.modes.get(hoveredIndex);
                    GuiScreen.activeModeSetting.index = hoveredIndex;
                    GuiScreen.activeModeSetting.opened = false;
                    if (Diadlo.get.configManager != null) {
                        Diadlo.get.configManager.autoSave();
                    }

                    GuiScreen.activeModeSetting = null;
                    return true;
                }
            }

            GuiScreen.activeModeSetting.opened = false;
            GuiScreen.activeModeSetting = null;
            return true;
        } else {
            float gx = CompactGuiScreen.x;
            float gy = CompactGuiScreen.y;
            float gw = 400.0F;
            float gh = 270.0F;
            if (CompactModuleWindow.handleClick(mouseX, mouseY, button)) {
                return true;
            } else if (!CompactGuiRender.isHovered(mouseX, mouseY, gx, gy, gw, gh)) {
                return false;
            } else {
                if (GuiScreen.editingSliderSetting != null) {
                    SliderSetting prevEdit = GuiScreen.editingSliderSetting;
                    CompactGuiMouseClickedSetting.commitSliderEdit(prevEdit);
                }

                float lpx = gx + 4.0F;
                float lpy = gy + 4.0F + 25.0F;
                float lpw = 95.0F;
                float lph = gh - 8.0F;
                if (CompactGuiRender.isHovered(mouseX, mouseY, lpx, lpy, lpw, lph)) {
                    return handleLeftPanelClick(
                            renderer, mouseX, mouseY, button, lpx, lpy, lpw, lph);
                } else {
                    float rpx = gx + 95.0F + 8.0F;
                    float rpy = gy + 4.0F;
                    float rpw = 297.0F;
                    float rph = gh - 8.0F;
                    return CompactGuiRender.isHovered(mouseX, mouseY, rpx, rpy, rpw, rph)
                            ? handleRightPanelClick(
                                    renderer, mouseX, mouseY, button, rpx, rpy, rpw, rph)
                            : false;
                }
            }
        }
    }

    private static boolean handleLeftPanelClick(
            Renderer2D renderer,
            int mouseX,
            int mouseY,
            int button,
            float panelX,
            float panelY,
            float panelW,
            float panelH) {
        float sx = panelX + 3.0F;
        float sw = 93.0F;
        if (button == 1) {
            return false;
        } else if (CompactGuiRender.isHovered(
                mouseX, mouseY, sx, panelY + 3.0F - 5.0F, sw, 18.0F)) {
            CompactGuiScreen.searchActive = !CompactGuiScreen.searchActive;
            return true;
        } else {
            float catStartY = panelY + 3.0F + 18.0F + 4.0F;
            Category[] cats = Category.values();

            for (int i = 0; i < cats.length; i++) {
                float cy = catStartY + CompactGuiScreen.getCategoryYOffset(i);
                if (CompactGuiRender.isHovered(mouseX, mouseY, sx, cy, sw, 17.0F)) {
                    boolean changed = !CompactGuiScreen.isCategoryVisuallySelected(cats[i]);
                    CompactGuiScreen.selectCategory(cats[i]);
                    CompactGuiScreen.searchActive = false;
                    CompactGuiScreen.searchText = "";
                    if (changed) {
                        SoundUtil.playUi("switchcategory", 0.2F);
                    }

                    return true;
                }
            }

            CompactGuiScreen.searchActive = false;
            return true;
        }
    }

    private static boolean handleRightPanelClick(
            Renderer2D renderer,
            int mouseX,
            int mouseY,
            int button,
            float panelX,
            float panelY,
            float panelW,
            float panelH) {
        if (button != 0 && button != 1) {
            return false;
        } else {
            List<Module> modules = CompactGuiRender.getCurrentModules();
            float cPad = 4.0F;
            float cX = panelX + cPad;
            float cY = panelY + cPad;
            float cW = panelW - cPad * 2.0F;
            int cols = 2;
            float colGap = 4.0F;
            float colW = (cW - colGap) / cols;
            float scrollOff = CompactGuiScreen.moduleScroll.getScroll();
            float[] colY = new float[cols];

            for (int i = 0; i < modules.size(); i++) {
                Module mod = modules.get(i);
                float cardH = CompactGuiRender.computeCardHeight(renderer, mod, colW);
                int shortestCol = 0;

                for (int c = 1; c < cols; c++) {
                    if (colY[c] < colY[shortestCol]) {
                        shortestCol = c;
                    }
                }

                float cardX = cX + shortestCol * (colW + colGap);
                float cardY = cY + colY[shortestCol] + scrollOff;
                if (CompactGuiRender.isHovered(mouseX, mouseY, cardX, cardY, colW, cardH)) {
                    if (button == 0) {
                        float pad = 5.0F;
                        float innerW = colW - pad * 2.0F;
                        float togW = 16.0F;
                        float togH = 8.0F;
                        float togX = cardX + colW - pad - togW;
                        float togY = cardY + pad + 1.5F;
                        float headerH = pad + 18.0F;
                        if (CompactGuiRender.isHovered(
                                mouseX, mouseY, cardX, cardY, colW, headerH)) {
                            mod.toggle();
                            return true;
                        }

                        float curY = cardY + pad + 18.0F;
                        String desc = mod.description != null ? mod.description : "";
                        if (!desc.isEmpty()) {
                            List<String> descLines =
                                    CompactGuiRender.wrapText(renderer, desc, 11.0F, innerW);
                            curY += descLines.size() * 8.0F;
                        }

                        curY += 6.0F;
                        String bText = mod.binding ? "..." : KeyUtil.getKey(mod.bind);
                        float ktw = renderer.measureText(FontRegistry.SF_MEDIUM, bText, 9.5F).width;
                        float bw = ktw + 5.0F;
                        float bx = cardX + colW - pad - bw;
                        if (CompactGuiRender.isHovered(mouseX, mouseY, bx, curY, bw, 11.0F)) {
                            if (mod.binding) {
                                mod.binding = false;
                                GuiScreen.activeModuleBind = null;
                                GuiScreen.getModuleBindAnimation(mod)
                                        .run(0.0, 0.2, Easings.SINE_OUT);
                            } else {
                                if (GuiScreen.activeModuleBind != null) {
                                    GuiScreen.activeModuleBind.binding = false;
                                    GuiScreen.getModuleBindAnimation(GuiScreen.activeModuleBind)
                                            .run(0.0, 0.2, Easings.SINE_OUT);
                                }

                                GuiScreen.activeModuleBind = mod;
                                mod.binding = true;
                                GuiScreen.getModuleBindAnimation(mod)
                                        .run(1.0, 0.2, Easings.SINE_OUT);
                            }

                            return true;
                        }

                        curY += 13.0F;
                        return true;
                    }

                    if (button == 1) {
                        CompactModuleWindow.open(mod, cardX, cardY, colW, cardH);
                        return true;
                    }

                    if (button == 2) {
                        if (mod.binding) {
                            mod.binding = false;
                            GuiScreen.activeModuleBind = null;
                            GuiScreen.getModuleBindAnimation(mod).run(0.0, 1.0, Easings.SINE_OUT);
                        } else {
                            if (GuiScreen.activeModuleBind != null) {
                                GuiScreen.activeModuleBind.binding = false;
                                GuiScreen.getModuleBindAnimation(GuiScreen.activeModuleBind)
                                        .run(0.0, 1.0, Easings.SINE_OUT);
                            }

                            GuiScreen.activeModuleBind = mod;
                            mod.binding = true;
                            GuiScreen.getModuleBindAnimation(mod).run(1.0, 1.0, Easings.SINE_OUT);
                        }

                        return true;
                    }
                }

                colY[shortestCol] += cardH + 4.0F;
            }

            return false;
        }
    }

    private static void applyTheme(Theme theme) {
        try {
            if (Diadlo.get != null && Diadlo.get.manager != null) {
                ThemeModule tm = Diadlo.get.manager.get(ThemeModule.class);
                if (tm != null && tm.theme != null) {
                    tm.theme.set(theme);
                    if (Diadlo.get.configManager != null) {
                        Diadlo.get.configManager.autoSave();
                    }
                }
            }
        } catch (Exception var2) {
        }
    }

    public static boolean mouseScrolled(
            double rawMouseX, double rawMouseY, double horizontalAmount, double verticalAmount) {
        double mouseX = CompactGuiScreen.toGuiX(rawMouseX);
        double mouseY = CompactGuiScreen.toGuiY(rawMouseY);
        float gx = CompactGuiScreen.x;
        float gy = CompactGuiScreen.y;
        float gw = 400.0F;
        float gh = 270.0F;
        boolean sliderMode = isSliderAdjustKeyDown();
        if (sliderMode
                && CompactGuiScreen.scrollCapturedSlider != null
                && System.currentTimeMillis() - CompactGuiScreen.scrollCaptureTime <= 400L) {
            scrollSliderValue(CompactGuiScreen.scrollCapturedSlider, verticalAmount);
            CompactGuiScreen.scrollCaptureTime = System.currentTimeMillis();
            return true;
        } else if (CompactModuleWindow.handleScroll(
                (float) mouseX, (float) mouseY, verticalAmount)) {
            return true;
        } else if (!CompactGuiRender.isHovered((float) mouseX, (float) mouseY, gx, gy, gw, gh)) {
            CompactGuiScreen.scrollCapturedSlider = null;
            return false;
        } else {
            float rpx = gx + 95.0F + 8.0F;
            float rpy = gy + 4.0F;
            float rpw = 297.0F;
            float rph = gh - 8.0F;
            if (CompactGuiRender.isHovered((float) mouseX, (float) mouseY, rpx, rpy, rpw, rph)) {
                Renderer2D renderer = Diadlo.getRenderer();
                if (sliderMode && renderer != null) {
                    return scrollModuleSlider(
                                    renderer,
                                    (int) mouseX,
                                    (int) mouseY,
                                    rpx,
                                    rpy,
                                    rpw,
                                    verticalAmount)
                            ? true
                            : true;
                } else {
                    CompactGuiScreen.scrollCapturedSlider = null;
                    CompactGuiScreen.moduleScroll.handleScroll(verticalAmount);
                    return true;
                }
            } else {
                return false;
            }
        }
    }

    private static boolean isSliderAdjustKeyDown() {
        long h = MinecraftClient.getInstance().getWindow().getHandle();
        return GLFW.glfwGetKey(h, 340) == 1 || GLFW.glfwGetKey(h, 344) == 1;
    }

    private static boolean scrollModuleSlider(
            Renderer2D renderer,
            int mouseX,
            int mouseY,
            float panelX,
            float panelY,
            float panelW,
            double amount) {
        List<Module> modules = CompactGuiRender.getCurrentModules();
        float cPad = 4.0F;
        float cX = panelX + cPad;
        float cY = panelY + cPad;
        float cW = panelW - cPad * 2.0F;
        int cols = 2;
        float colGap = 4.0F;
        float colW = (cW - colGap) / cols;
        float scrollOff = CompactGuiScreen.moduleScroll.getScroll();
        float[] colY = new float[cols];

        for (int i = 0; i < modules.size(); i++) {
            Module mod = modules.get(i);
            float cardH = CompactGuiRender.computeCardHeight(renderer, mod, colW);
            int shortestCol = 0;

            for (int c = 1; c < cols; c++) {
                if (colY[c] < colY[shortestCol]) {
                    shortestCol = c;
                }
            }

            float cardX = cX + shortestCol * (colW + colGap);
            float cardY = cY + colY[shortestCol] + scrollOff;
            if (CompactGuiRender.isHovered(mouseX, mouseY, cardX, cardY, colW, cardH)) {
                float pad = 5.0F;
                float innerW = colW - pad * 2.0F;
                float curY = cardY + pad + 18.0F;
                String desc = mod.description != null ? mod.description : "";
                if (!desc.isEmpty()) {
                    List<String> descLines =
                            CompactGuiRender.wrapText(renderer, desc, 11.0F, innerW);
                    curY += descLines.size() * 8.0F;
                }

                curY += 6.0F;
                curY += 13.0F;
                List<Setting<?>> settings = mod.getSettingsForGUI();
                if (!settings.isEmpty()) {
                    curY += 7.0F;

                    for (Setting<?> setting : settings) {
                        if (!setting.hidden.get()) {
                            float sH = CompactGuiRender.getSettingHeight(renderer, setting, innerW);
                            if (setting instanceof SliderSetting ss
                                    && CompactGuiRender.isHovered(
                                            mouseX, mouseY, cardX + pad, curY, innerW, sH)) {
                                scrollSliderValue(ss, amount);
                                CompactGuiScreen.scrollCapturedSlider = ss;
                                CompactGuiScreen.scrollCaptureTime = System.currentTimeMillis();
                                return true;
                            }

                            curY += sH + 2.5F;
                        }
                    }
                }

                return false;
            }

            colY[shortestCol] += cardH + 4.0F;
        }

        return false;
    }

    private static void scrollSliderValue(SliderSetting ss, double dir) {
        double step = ss.increment * (dir > 0.0 ? 1 : -1);
        double v = ss.current + step;
        v = Math.round((v - ss.minimum) / ss.increment) * ss.increment + ss.minimum;
        v = Math.max(ss.minimum, Math.min(ss.maximum, v));
        if (v != ss.current) {
            ss.current = v;
            SoundUtil.playUi("slider", 0.12F, 45L);
            if (Diadlo.get != null && Diadlo.get.configManager != null) {
                Diadlo.get.configManager.autoSave();
            }
        }
    }

    public static boolean charTyped(char ch, int modifiers) {
        if (GuiScreen.editingSliderSetting == null) {
            if (!CompactGuiScreen.searchActive) {
                return false;
            } else if (ch >= ' ') {
                if (CompactGuiScreen.searchSelectAll) {
                    CompactGuiScreen.searchText = "";
                    CompactGuiScreen.searchSelectAll = false;
                }

                if (CompactGuiScreen.searchText.length() < 64) {
                    CompactGuiScreen.searchText = CompactGuiScreen.searchText + ch;
                    CompactGuiScreen.moduleScroll.reset();
                    SoundUtil.playUi("searchtyping", 0.1F);
                }

                return true;
            } else {
                return false;
            }
        } else {
            SliderSetting es = GuiScreen.editingSliderSetting;
            if ((ch < '0' || ch > '9') && ch != '.' && ch != ',' && ch != '-') {
                return true;
            } else {
                if (GuiScreen.textSelectAll) {
                    es.editBuffer = "";
                    GuiScreen.textSelectAll = false;
                }

                if (es.editBuffer.length() < 12) {
                    es.editBuffer = es.editBuffer + ch;
                    SoundUtil.playUi("searchtyping", 0.1F);
                }

                return true;
            }
        }
    }

    public static boolean keyPressed(int key, int scancode, int modifiers) {
        if (GuiScreen.activeModuleBind != null) {
            return false;
        } else if (GuiScreen.editingSliderSetting != null) {
            SliderSetting es = GuiScreen.editingSliderSetting;
            boolean ctrl = ClipboardUtil.isCtrl(modifiers);
            if (ctrl && key == 65) {
                GuiScreen.textSelectAll = !es.editBuffer.isEmpty();
                return true;
            } else if (ctrl && key == 67) {
                if (!es.editBuffer.isEmpty()) {
                    ClipboardUtil.set(es.editBuffer);
                }

                return true;
            } else if (ctrl && key == 88) {
                if (!es.editBuffer.isEmpty()) {
                    ClipboardUtil.set(es.editBuffer);
                    es.editBuffer = "";
                }

                GuiScreen.textSelectAll = false;
                return true;
            } else if (ctrl && key == 86) {
                String base = GuiScreen.textSelectAll ? "" : es.editBuffer;
                es.editBuffer = ClipboardUtil.appendFiltered(base, ClipboardUtil.get(), 12, 2);
                GuiScreen.textSelectAll = false;
                return true;
            } else if (key == 257 || key == 335) {
                GuiScreen.textSelectAll = false;
                CompactGuiMouseClickedSetting.commitSliderEdit(es);
                return true;
            } else if (key == 256) {
                GuiScreen.textSelectAll = false;
                CompactGuiMouseClickedSetting.cancelSliderEdit(es);
                return true;
            } else if (key == 259) {
                if (GuiScreen.textSelectAll) {
                    es.editBuffer = "";
                    GuiScreen.textSelectAll = false;
                } else if (!es.editBuffer.isEmpty()) {
                    es.editBuffer =
                            ctrl ? "" : es.editBuffer.substring(0, es.editBuffer.length() - 1);
                }

                return true;
            } else {
                return true;
            }
        } else if (key == 256 && CompactModuleWindow.anyOpen()) {
            CompactModuleWindow.closeTop();
            return true;
        } else if (key == 70 && (modifiers & 2) != 0) {
            CompactGuiScreen.searchActive = true;
            return true;
        } else if (GuiScreen.activeBindSetting != null) {
            if (key == 256) {
                GuiScreen.activeBindSetting.active = false;
                GuiScreen.activeBindSetting = null;
            } else if (key == 261) {
                GuiScreen.activeBindSetting.key = -1;
                GuiScreen.activeBindSetting.active = false;
                GuiScreen.activeBindSetting = null;
                if (Diadlo.get.configManager != null) {
                    Diadlo.get.configManager.autoSave();
                }
            } else {
                GuiScreen.activeBindSetting.key = key;
                GuiScreen.activeBindSetting.active = false;
                GuiScreen.activeBindSetting = null;
                if (Diadlo.get.configManager != null) {
                    Diadlo.get.configManager.autoSave();
                }
            }

            return true;
        } else {
            if (GuiScreen.activeStringSetting != null) {
                if (key == 256) {
                    GuiScreen.activeStringSetting.active = false;
                    GuiScreen.activeStringSetting = null;
                    MovementManager.getInstance().unlockMovement("StringSetting");
                    if (Diadlo.get.configManager != null) {
                        Diadlo.get.configManager.autoSave();
                    }

                    return true;
                }

                if (key == 259) {
                    if (!GuiScreen.activeStringSetting.input.isEmpty()) {
                        GuiScreen.activeStringSetting.input =
                                GuiScreen.activeStringSetting.input.substring(
                                        0, GuiScreen.activeStringSetting.input.length() - 1);
                        if (Diadlo.get.configManager != null) {
                            Diadlo.get.configManager.autoSave();
                        }
                    }

                    return true;
                }
            }

            if (!CompactGuiScreen.searchActive) {
                return false;
            } else {
                boolean ctrl = ClipboardUtil.isCtrl(modifiers);
                if (ctrl && key == 65) {
                    CompactGuiScreen.searchSelectAll = !CompactGuiScreen.searchText.isEmpty();
                    return true;
                } else if (ctrl && key == 67) {
                    if (!CompactGuiScreen.searchText.isEmpty()) {
                        ClipboardUtil.set(CompactGuiScreen.searchText);
                    }

                    return true;
                } else if (ctrl && key == 88) {
                    if (!CompactGuiScreen.searchText.isEmpty()) {
                        ClipboardUtil.set(CompactGuiScreen.searchText);
                        CompactGuiScreen.searchText = "";
                        CompactGuiScreen.moduleScroll.reset();
                    }

                    CompactGuiScreen.searchSelectAll = false;
                    return true;
                } else if (ctrl && key == 86) {
                    String base =
                            CompactGuiScreen.searchSelectAll ? "" : CompactGuiScreen.searchText;
                    CompactGuiScreen.searchText =
                            ClipboardUtil.appendFiltered(base, ClipboardUtil.get(), 64, 0);
                    CompactGuiScreen.searchSelectAll = false;
                    CompactGuiScreen.moduleScroll.reset();
                    return true;
                } else if (key == 259) {
                    if (CompactGuiScreen.searchSelectAll) {
                        CompactGuiScreen.searchText = "";
                        CompactGuiScreen.searchSelectAll = false;
                        CompactGuiScreen.moduleScroll.reset();
                    } else if (!CompactGuiScreen.searchText.isEmpty()) {
                        CompactGuiScreen.searchText =
                                ctrl
                                        ? ""
                                        : CompactGuiScreen.searchText.substring(
                                                0, CompactGuiScreen.searchText.length() - 1);
                        CompactGuiScreen.moduleScroll.reset();
                    }

                    return true;
                } else if (key == 256 && CompactGuiScreen.searchActive) {
                    CompactGuiScreen.searchActive = false;
                    CompactGuiScreen.searchSelectAll = false;
                    return true;
                } else {
                    return false;
                }
            }
        }
    }
}
