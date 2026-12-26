package diadlo.ui.clickgui.component.main;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.Diadlo;
import diadlo.module.api.setting.impl.StringSetting;
import diadlo.ui.clickgui.GuiScreen;
import diadlo.utils.player.MovementManager;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.utils.ClipboardUtil;

@Environment(EnvType.CLIENT)
public class GuiKeyPressed extends GuiScreen {
    public static boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (GuiScreen.activeModuleBind != null) {
            if (keyCode == 256) {
                GuiScreen.activeModuleBind.binding = false;
                GuiScreen.activeModuleBind = null;
            } else if (keyCode == 261) {
                GuiScreen.activeModuleBind.bind = -1;
                GuiScreen.activeModuleBind.binding = false;
                GuiScreen.getModuleBindAnimation(GuiScreen.activeModuleBind)
                        .run(0.0, 0.2, Easings.SINE_OUT);
                GuiScreen.activeModuleBind = null;
                if (Diadlo.get.configManager != null) {
                    Diadlo.get.configManager.autoSave();
                }
            } else {
                GuiScreen.activeModuleBind.bind = keyCode;
                GuiScreen.activeModuleBind.binding = false;
                GuiScreen.getModuleBindAnimation(GuiScreen.activeModuleBind)
                        .run(1.0, 0.2, Easings.SINE_OUT);
                GuiScreen.activeModuleBind = null;
                if (Diadlo.get.configManager != null) {
                    Diadlo.get.configManager.autoSave();
                }
            }

            return true;
        } else if (GuiScreen.activeBindSetting != null) {
            if (keyCode == 256) {
                GuiScreen.activeBindSetting.active = false;
                GuiScreen.activeBindSetting = null;
            } else if (keyCode == 261) {
                GuiScreen.activeBindSetting.key = -1;
                GuiScreen.activeBindSetting.active = false;
                GuiScreen.activeBindSetting = null;
                if (Diadlo.get.configManager != null) {
                    Diadlo.get.configManager.autoSave();
                }
            } else {
                GuiScreen.activeBindSetting.key = keyCode;
                GuiScreen.activeBindSetting.active = false;
                GuiScreen.activeBindSetting = null;
                if (Diadlo.get.configManager != null) {
                    Diadlo.get.configManager.autoSave();
                }
            }

            return true;
        } else {
            if (GuiScreen.activeStringSetting != null) {
                StringSetting ss = GuiScreen.activeStringSetting;
                boolean ctrl = ClipboardUtil.isCtrl(modifiers);
                if (ctrl && keyCode == 65) {
                    GuiScreen.textSelectAll = ss.input != null && !ss.input.isEmpty();
                    return true;
                }

                if (ctrl && keyCode == 67) {
                    if (ss.input != null && !ss.input.isEmpty()) {
                        ClipboardUtil.set(ss.input);
                    }

                    return true;
                }

                if (ctrl && keyCode == 88) {
                    if (ss.input != null && !ss.input.isEmpty()) {
                        ClipboardUtil.set(ss.input);
                        ss.input = "";
                        if (Diadlo.get.configManager != null) {
                            Diadlo.get.configManager.autoSave();
                        }
                    }

                    GuiScreen.textSelectAll = false;
                    return true;
                }

                if (ctrl && keyCode == 86) {
                    String base = GuiScreen.textSelectAll ? "" : (ss.input == null ? "" : ss.input);
                    ss.input = ClipboardUtil.appendFiltered(base, ClipboardUtil.get(), 16, 0);
                    GuiScreen.textSelectAll = false;
                    if (Diadlo.get.configManager != null) {
                        Diadlo.get.configManager.autoSave();
                    }

                    return true;
                }

                if (keyCode == 256) {
                    GuiScreen.textSelectAll = false;
                    GuiScreen.activeStringSetting.active = false;
                    GuiScreen.activeStringSetting = null;
                    MovementManager.getInstance().unlockMovement("StringSetting");
                    if (Diadlo.get.configManager != null) {
                        Diadlo.get.configManager.autoSave();
                    }

                    return true;
                }

                if (keyCode == 259) {
                    if (GuiScreen.textSelectAll) {
                        ss.input = "";
                        GuiScreen.textSelectAll = false;
                        if (Diadlo.get.configManager != null) {
                            Diadlo.get.configManager.autoSave();
                        }
                    } else if (ss.input != null && !ss.input.isEmpty()) {
                        ss.input = ctrl ? "" : ss.input.substring(0, ss.input.length() - 1);
                        if (Diadlo.get.configManager != null) {
                            Diadlo.get.configManager.autoSave();
                        }
                    }

                    return true;
                }
            }

            if (GuiScreen.activeSearch) {
                boolean ctrlx = ClipboardUtil.isCtrl(modifiers);
                if (ctrlx && keyCode == 65) {
                    GuiScreen.textSelectAll = !GuiScreen.searchText.isEmpty();
                    return true;
                }

                if (ctrlx && keyCode == 67) {
                    if (!GuiScreen.searchText.isEmpty()) {
                        ClipboardUtil.set(GuiScreen.searchText);
                    }

                    return true;
                }

                if (ctrlx && keyCode == 88) {
                    if (!GuiScreen.searchText.isEmpty()) {
                        ClipboardUtil.set(GuiScreen.searchText);
                        GuiScreen.searchText = "";
                    }

                    GuiScreen.textSelectAll = false;
                    return true;
                }

                if (ctrlx && keyCode == 86) {
                    String base = GuiScreen.textSelectAll ? "" : GuiScreen.searchText;
                    GuiScreen.searchText =
                            ClipboardUtil.appendFiltered(base, ClipboardUtil.get(), 50, 1);
                    GuiScreen.textSelectAll = false;
                    return true;
                }

                if (keyCode == 256) {
                    GuiScreen.activeSearch = false;
                    GuiScreen.searchText = "";
                    GuiScreen.textSelectAll = false;
                    return true;
                }

                if (keyCode == 259) {
                    if (GuiScreen.textSelectAll) {
                        GuiScreen.searchText = "";
                        GuiScreen.textSelectAll = false;
                    } else if (!GuiScreen.searchText.isEmpty()) {
                        GuiScreen.searchText =
                                ctrlx
                                        ? ""
                                        : GuiScreen.searchText.substring(
                                                0, GuiScreen.searchText.length() - 1);
                    }

                    return true;
                }
            }

            return false;
        }
    }
}
