package diadlo.ui.clickgui.compact.setting;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.Diadlo;
import diadlo.module.Theme;
import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.RangeSliderSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.api.setting.impl.StringSetting;
import diadlo.module.api.setting.impl.ThemeSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.GuiScreen;
import diadlo.ui.clickgui.compact.CompactGuiRender;
import diadlo.ui.clickgui.compact.client.CompactGuiRenderClientSetting;
import diadlo.ui.clickgui.component.mouse.setting.GuiMouseClickedSetting;
import diadlo.utils.player.MovementManager;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.utils.SoundUtil;

import java.util.Locale;

@Environment(EnvType.CLIENT)
public class CompactGuiMouseClickedSetting {
    private static final float LF = 12.0F;
    private static final float CF = 12.0F;
    private static final float PAD = 3.0F;
    private static final float CHIP_H = 12.0F;
    private static final float CHIP_PAD = 3.0F;
    private static final float CHIP_GAP = 4.0F;

    public static boolean handleSettingClick(
            Renderer2D r,
            Setting<?> setting,
            float x,
            float y,
            float w,
            int mouseX,
            int mouseY,
            int button) {
        if (button != 0) {
            return false;
        } else {
            if (setting instanceof BooleanSetting bs) {
                float rowH = 13.0F;
                if (CompactGuiRender.isHovered(mouseX, mouseY, x, y, w, rowH)) {
                    boolean newVal = !bs.get();
                    bs.set(newVal);
                    SoundUtil.playUi(newVal ? "cb_on" : "cb_off", 0.25F, 40L);
                    if (Diadlo.get.configManager != null) {
                        Diadlo.get.configManager.autoSave();
                    }

                    return true;
                }
            }

            if (setting instanceof SliderSetting ss) {
                String vt;
                if (ss.percent) {
                    vt = String.format("%.0f%%", ss.current);
                } else if (ss.increment >= 1.0) {
                    vt = String.valueOf((int) Math.round(ss.current));
                } else {
                    int d = Math.max(1, (int) Math.ceil(-Math.log10(ss.increment)));
                    vt = String.format("%." + d + "f", ss.current);
                }

                float vtw = r.measureText(FontRegistry.MONTSERRAT, vt, 12.0F).width;
                float valX = x + w - vtw - 3.0F;
                if (CompactGuiRender.isHovered(
                        mouseX, mouseY, valX - 3.0F, y, vtw + 3.0F + 4.0F, 13.0F)) {
                    beginSliderEdit(ss);
                    return true;
                }

                float sy = y + 13.5F;
                float sh = 4.5F;
                if (CompactGuiRender.isHovered(mouseX, mouseY, x, sy - 1.0F, w, sh)) {
                    double oldValue = ss.current;
                    if (ss.editing) {
                        commitSliderEdit(ss);
                    }

                    GuiScreen.activeSliderSetting = ss;
                    GuiScreen.sliderX = x + 3.0F;
                    GuiScreen.sliderY = sy;
                    GuiScreen.sliderWidth = w - 6.0F;
                    float progress = (mouseX - x - 3.0F) / (w - 6.0F);
                    progress = Math.max(0.0F, Math.min(1.0F, progress));
                    double raw = ss.minimum + (ss.maximum - ss.minimum) * progress;
                    ss.current =
                            Math.round((raw - ss.minimum) / ss.increment) * ss.increment
                                    + ss.minimum;
                    ss.current = Math.max(ss.minimum, Math.min(ss.maximum, ss.current));
                    if (ss.current != oldValue) {
                        SoundUtil.playUi("slider", 0.12F, 45L);
                    }

                    return true;
                }
            }

            if (setting instanceof RangeSliderSetting rs) {
                float sy = y + 11.0F;
                float sh = 5.0F;
                if (CompactGuiRender.isHovered(mouseX, mouseY, x, sy - 1.0F, w, sh + 2.0F)) {
                    GuiScreen.activeRangeSetting = rs;
                    GuiScreen.sliderX = x + 3.0F;
                    GuiScreen.sliderY = sy;
                    GuiScreen.sliderWidth = w - 6.0F;
                    double span = rs.maximum - rs.minimum;
                    float fromX =
                            x + 3.0F + (float) ((rs.valueFrom - rs.minimum) / span) * (w - 6.0F);
                    float toX = x + 3.0F + (float) ((rs.valueTo - rs.minimum) / span) * (w - 6.0F);
                    rs.draggingThumb = Math.abs(mouseX - fromX) <= Math.abs(mouseX - toX) ? 1 : 2;
                    float progress = (mouseX - x - 3.0F) / (w - 6.0F);
                    progress = Math.max(0.0F, Math.min(1.0F, progress));
                    double raw = rs.minimum + span * progress;
                    if (rs.draggingThumb == 1) {
                        rs.setFrom(raw);
                    } else {
                        rs.setTo(raw);
                    }

                    return true;
                }
            }

            if (setting instanceof ModeSetting ms) {
                return CompactGuiRenderClientSetting.handleDropdownClick(
                        r, ms, x, y, w, mouseX, mouseY, button);
            } else {
                if (setting instanceof BindSettings bsx) {
                    String kt = bsx.active ? "..." : bsx.label();
                    float ktw = r.measureText(FontRegistry.SF_MEDIUM, kt, 12.0F).width;
                    float maxBw = (w - 6.0F) * 0.65F;
                    float bw = Math.min(ktw + 7.0F, maxBw);
                    float bx = x + w - bw - 3.0F;
                    boolean hitButton =
                            CompactGuiRender.isHovered(mouseX, mouseY, bx, y + 0.75F, bw, 11.0F);
                    boolean hitRow = CompactGuiRender.isHovered(mouseX, mouseY, x, y, w, 13.0F);
                    if (hitButton || hitRow) {
                        if (GuiScreen.activeBindSetting != bsx) {
                            if (GuiScreen.activeBindSetting != null) {
                                GuiScreen.activeBindSetting.active = false;
                            }

                            GuiScreen.activeBindSetting = bsx;
                            bsx.active = true;
                        }

                        return true;
                    }
                }

                if (setting instanceof StringSetting sts) {
                    float fw = w - 6.0F;
                    float fy = y + 16.5F;
                    float fh = 13.5F;
                    if (CompactGuiRender.isHovered(mouseX, mouseY, x + 3.0F, fy, fw, fh)) {
                        if (GuiScreen.activeStringSetting != sts) {
                            if (GuiScreen.activeStringSetting != null) {
                                GuiScreen.activeStringSetting.active = false;
                            }

                            GuiScreen.activeStringSetting = sts;
                            sts.active = true;
                            MovementManager.getInstance().lockMovement("StringSetting");
                        }

                        return true;
                    }

                    if (GuiScreen.activeStringSetting == sts) {
                        GuiScreen.activeStringSetting.active = false;
                        GuiScreen.activeStringSetting = null;
                        MovementManager.getInstance().unlockMovement("StringSetting");
                    }
                }

                if (setting instanceof HueSetting hs) {
                    float bsxx = 9.0F;
                    float bx = x + w - bsxx - 3.0F;
                    if (CompactGuiRender.isHovered(mouseX, mouseY, bx, y + 4.0F, bsxx, bsxx)) {
                        hs.opened = !hs.opened;
                        return true;
                    }

                    if (hs.opened && hs.openAnimation.get() > 0.3) {
                        float barX = x + 3.0F;
                        float barW = w - 6.0F;
                        float hitPad = 3.0F;

                        for (int bar = 0; bar < 4; bar++) {
                            float barY = CompactGuiRenderSetting.hueBarY(y, bar);
                            if (CompactGuiRender.isHovered(
                                    mouseX,
                                    mouseY,
                                    barX - 2.0F,
                                    barY - hitPad,
                                    barW + 4.0F,
                                    5.0F + hitPad * 2.0F)) {
                                float t = Math.max(0.0F, Math.min(1.0F, (mouseX - barX) / barW));
                                GuiMouseClickedSetting.applyHueBar(hs, bar, t);
                                hs.draggingBar = bar;
                                GuiScreen.activeHueSetting = hs;
                                GuiScreen.huePickerX = barX;
                                GuiScreen.huePickerY = barY;
                                GuiScreen.huePickerWidth = barW;
                                return true;
                            }
                        }
                    }
                }

                if (setting instanceof MultiBooleanSetting mbs) {
                    return CompactGuiRenderClientSetting.handleDropdownClick(
                            r, mbs, x, y, w, mouseX, mouseY, button);
                } else {
                    if (setting instanceof ThemeSetting ts) {
                        float cx = x + 3.0F;
                        float cy = y + 13.0F;
                        float bsxxx = 8.0F;
                        float sp = 3.0F;

                        for (Theme theme : ts.themes) {
                            if (cx + bsxxx > x + w) {
                                cx = x + 3.0F;
                                cy += bsxxx + sp;
                            }

                            if (CompactGuiRender.isHovered(mouseX, mouseY, cx, cy, bsxxx, bsxxx)) {
                                ts.set(theme);
                                if (Diadlo.get.configManager != null) {
                                    Diadlo.get.configManager.autoSave();
                                }

                                return true;
                            }

                            cx += bsxxx + sp;
                        }
                    }

                    return false;
                }
            }
        }
    }

    public static void beginSliderEdit(SliderSetting ss) {
        if (GuiScreen.editingSliderSetting != null && GuiScreen.editingSliderSetting != ss) {
            commitSliderEdit(GuiScreen.editingSliderSetting);
        }

        if (GuiScreen.activeStringSetting != null) {
            GuiScreen.activeStringSetting.active = false;
            GuiScreen.activeStringSetting = null;
            MovementManager.getInstance().unlockMovement("StringSetting");
        }

        ss.editing = true;
        ss.editBuffer = formatEditValue(ss);
        GuiScreen.editingSliderSetting = ss;
        GuiScreen.activeSliderSetting = null;
        MovementManager.getInstance().lockMovement("SliderEdit");
    }

    private static String formatEditValue(SliderSetting ss) {
        if (ss.increment >= 1.0) {
            return String.valueOf((int) Math.round(ss.current));
        } else {
            int d = Math.max(1, (int) Math.ceil(-Math.log10(ss.increment)));
            return String.format(Locale.US, "%." + d + "f", ss.current);
        }
    }

    public static void commitSliderEdit(SliderSetting ss) {
        if (ss != null) {
            String buf =
                    ss.editBuffer != null
                            ? ss.editBuffer.trim().replace(',', '.').replace("%", "")
                            : "";
            if (!buf.isEmpty()) {
                try {
                    double v = Double.parseDouble(buf);
                    v = Math.max(ss.minimum, Math.min(ss.maximum, v));
                    v = Math.round((v - ss.minimum) / ss.increment) * ss.increment + ss.minimum;
                    ss.current = Math.max(ss.minimum, Math.min(ss.maximum, v));
                    if (Diadlo.get.configManager != null) {
                        Diadlo.get.configManager.autoSave();
                    }
                } catch (NumberFormatException var4) {
                }
            }

            ss.editing = false;
            ss.editBuffer = "";
            if (GuiScreen.editingSliderSetting == ss) {
                GuiScreen.editingSliderSetting = null;
            }

            MovementManager.getInstance().unlockMovement("SliderEdit");
        }
    }

    public static void cancelSliderEdit(SliderSetting ss) {
        if (ss != null) {
            ss.editing = false;
            ss.editBuffer = "";
            if (GuiScreen.editingSliderSetting == ss) {
                GuiScreen.editingSliderSetting = null;
            }

            MovementManager.getInstance().unlockMovement("SliderEdit");
        }
    }
}
