package diadlo.ui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;

import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.FontRegistry;

@Environment(EnvType.CLIENT)
public class SettingRenderer {
    private static final float SETTING_ROW_H = 40.0F;
    private static final float SETTING_OPTION_H = 32.0F;
    private static final float SLIDER_ROW_H = 40.0F;
    private static final float IOS_PADDING = 16.0F;

    public static float renderSelector(
            Renderer2D renderer,
            float cX,
            float cY,
            float cW,
            String label,
            String[] options,
            SettingRenderer.SelectorState state,
            int accentColor,
            float lmx,
            float lmy) {
        int labelColor = ColorUtil.getColor(220, 220, 220);
        state.expandAnim.update();
        float expandT = state.expandAnim.get();
        state.rowHover.update();
        boolean rowHovered =
                lmx >= cX + 16.0F
                        && lmx <= cX + cW - 16.0F
                        && lmy >= cY
                        && lmy
                                <= cY
                                        + 40.0F
                                        + (state.expanded
                                                ? options.length * 32.0F * expandT
                                                : 0.0F);
        state.rowHover.run(rowHovered ? 1.0 : 0.0, 0.25, Easings.CUBIC_OUT);
        float rowHT = state.rowHover.get();
        renderer.text(
                FontRegistry.SF_MEDIUM, cX + 16.0F, cY + 20.0F + 5.0F, 27.0F, label, labelColor);
        float selW = 80.0F;
        float selBaseH = 32.0F;
        float selExpandH = options.length * 32.0F * expandT;
        float selTotalH = selBaseH + selExpandH;
        float selX = cX + cW - 16.0F - selW;
        float selY = cY + 4.0F;
        int selBg = ColorUtil.getColor(35);
        renderer.rect(selX, selY, selW, selTotalH, 4.0F, selBg);
        renderer.text(
                FontRegistry.SF_MEDIUM,
                selX + 10.0F,
                selY + selBaseH / 2.0F + 4.0F,
                22.0F,
                options[state.selectedIndex],
                labelColor);
        renderer.textRight(
                FontRegistry.ICON,
                selX + selW - 6.0F,
                selY + selBaseH / 2.0F + 6.0F,
                22.0F,
                "s",
                ColorUtil.overCol(
                        ColorUtil.replAlpha(-1, 80), ColorUtil.replAlpha(-1, 220), rowHT));
        if (expandT > 0.01F) {
            float optStartY = selY + selBaseH;

            for (int i = 0; i < options.length; i++) {
                float optY = optStartY + i * 32.0F * expandT;
                float optH = 32.0F * expandT;
                boolean optHovered =
                        lmx >= selX && lmx <= selX + selW && lmy >= optY && lmy <= optY + optH;
                state.optHover[i].update();
                state.optHover[i].run(optHovered ? 1.0 : 0.0, 0.2, Easings.CUBIC_OUT);
                float optHT = state.optHover[i].get();
                boolean isSelected = i == state.selectedIndex;
                int optLabelColor = isSelected ? accentColor : labelColor;
                if (optHT > 0.01F || isSelected) {
                    int optBg = ColorUtil.replAlpha(accentColor, (int) (255.0F * optHT));
                    if (isSelected) {
                        optBg = ColorUtil.replAlpha(accentColor, 125);
                    }

                    int optBg2 = ColorUtil.replAlpha(accentColor, (int) (25.0F * optHT));
                    if (isSelected) {
                        optBg2 = ColorUtil.replAlpha(accentColor, 35);
                    }

                    renderer.rect(
                            selX + 2.0F,
                            optY + 1.0F,
                            selW - 4.0F,
                            optH - 2.0F,
                            3.0F,
                            ColorUtil.overCol(optBg, optBg2, 1.0F));
                }

                renderer.text(
                        FontRegistry.SF_MEDIUM,
                        selX + 10.0F,
                        optY + optH / 2.0F + 4.0F,
                        22.0F,
                        options[i],
                        optLabelColor);
                if (isSelected) {
                    renderer.textRight(
                            FontRegistry.ICON,
                            selX + selW - 8.0F,
                            optY + optH / 2.0F + 6.0F,
                            18.0F,
                            "q",
                            accentColor);
                }
            }
        }

        return 40.0F + options.length * 32.0F * expandT;
    }

    public static float renderSlider(
            Renderer2D renderer,
            float cX,
            float cY,
            float cW,
            String label,
            float value,
            int index,
            SettingRenderer.SliderState state,
            int accentColor,
            float lmx,
            float lmy) {
        int labelColor = ColorUtil.getColor(220, 220, 220);
        int subLabelColor = ColorUtil.getColor(160, 160, 165);
        MinecraftClient mc = MinecraftClient.getInstance();
        float vol = state.volumeCache[index];
        if (mc != null && state.dragIndex != index) {
            try {
                float mcVol = mc.options.getCategorySoundVolume(SoundCategory.values()[index]);
                if (mcVol != state.volumeCache[index]) {
                    state.volumeCache[index] = mcVol;
                }
            } catch (Exception var29) {
            }

            vol = state.volumeCache[index];
        }

        if (state.dragIndex == index) {
            float sliderX = cX + 16.0F + 160.0F;
            float sliderW = cW - 32.0F - 200.0F;
            vol = Math.max(0.0F, Math.min(1.0F, (lmx - sliderX) / Math.max(1.0F, sliderW)));
            state.volumeCache[index] = vol;
            if (mc != null) {
                try {
                    mc.options
                            .getSoundVolumeOption(SoundCategory.values()[index])
                            .setValue((double) vol);
                } catch (Exception var28) {
                }
            }
        }

        state.hoverAnims[index].update();
        boolean sliderHovered =
                lmx >= cX + 16.0F && lmx <= cX + cW - 16.0F && lmy >= cY && lmy <= cY + 40.0F;
        state.hoverAnims[index].run(sliderHovered ? 1.0 : 0.0, 0.2, Easings.CUBIC_OUT);
        float slHT = state.hoverAnims[index].get();
        renderer.text(
                FontRegistry.SF_MEDIUM,
                cX + 16.0F,
                cY + 20.0F + 5.0F,
                22.0F,
                label,
                ColorUtil.overCol(subLabelColor, labelColor, slHT));
        float sliderX = cX + 16.0F + 160.0F;
        float sliderW = cW - 32.0F - 200.0F;
        float sliderY = cY + 20.0F - 3.0F;
        float sliderTrackH = 6.0F;
        float sliderR = sliderTrackH / 2.0F;
        int trackOff = ColorUtil.replAlpha(ColorUtil.getColor(40, 40, 45), 100);
        renderer.rect(sliderX, sliderY, sliderW, sliderTrackH, sliderR, trackOff);
        if (vol > 0.001F) {
            int fillColor = ColorUtil.overCol(trackOff, accentColor, 0.6F);
            float fillW = sliderW * vol;
            renderer.rect(
                    sliderX,
                    sliderY,
                    Math.max(sliderTrackH, fillW),
                    sliderTrackH,
                    sliderR,
                    fillColor);
        }

        float handleX = sliderX + sliderW * vol;
        float handleY = cY + 20.0F;
        float handleR = 5.0F * (1.0F + 0.2F * slHT);
        int handleColor = ColorUtil.overCol(-1, accentColor, 0.2F + 0.8F * slHT);
        renderer.circle(
                handleX,
                handleY,
                handleR + 1.5F,
                0.0F,
                1.0F,
                ColorUtil.replAlpha(ColorUtil.getColor(0, 0, 0), 25));
        renderer.circle(handleX, handleY, handleR, 0.0F, 1.0F, handleColor);
        String pctStr = Math.round(vol * 100.0F) + "%";
        renderer.textRight(
                FontRegistry.SF_MEDIUM,
                cX + cW - 16.0F,
                cY + 20.0F + 5.0F,
                22.0F,
                pctStr,
                subLabelColor);
        return 40.0F;
    }

    public static float renderToggle(
            Renderer2D renderer,
            float cX,
            float cY,
            float cW,
            String label,
            SettingRenderer.ToggleState state,
            int accentColor,
            float lmx,
            float lmy) {
        int labelColor = ColorUtil.getColor(220, 220, 220);
        renderer.text(
                FontRegistry.SF_MEDIUM, cX + 16.0F, cY + 20.0F + 5.0F, 28.0F, label, labelColor);
        float toggleW = 42.0F;
        float toggleH = 20.0F;
        float toggleX = cX + cW - 16.0F - toggleW;
        float toggleY = cY + 20.0F - toggleH / 2.0F;
        float toggleR = toggleH / 2.0F;
        if (state.dragging) {
            float dragDX = (lmx - state.dragStartX) / (toggleW * 0.5F);
            state.dragVal = Math.max(-0.03F, Math.min(1.03F, state.dragStartVal + dragDX));
            state.anim.set(state.dragVal);
        }

        state.dragScaleAnim.update();
        float dragScale = state.dragScaleAnim.get();
        float toggleProgress = state.dragging ? state.dragVal : state.anim.get();
        int trackOff = ColorUtil.replAlpha(ColorUtil.getColor(40, 40, 45), 120);
        int trackColor = ColorUtil.overCol(trackOff, accentColor, toggleProgress);
        renderer.rect(toggleX, toggleY, toggleW, toggleH, toggleR, trackColor);
        float handleBaseH = 15.0F;
        float handleBaseW = handleBaseH * 1.3F;
        float handleH = handleBaseH * dragScale;
        float handleW = handleBaseW * dragScale;
        float baseTravel = toggleW - handleBaseW - 5.0F;
        float handleCenterX = toggleX + 2.0F + handleBaseW / 2.0F + toggleProgress * baseTravel;
        float handleX = handleCenterX - handleW / 2.0F;
        float handleY = toggleY + (toggleH - handleH) / 2.0F;
        renderer.rect(handleX, handleY, handleW, handleH, handleH / 2.0F, -1);
        return 40.0F;
    }

    public static boolean clickSelector(
            float lx,
            float sly,
            float selX,
            float selY,
            float selW,
            float selBaseH,
            float expandH,
            SettingRenderer.SelectorState state,
            String[] options,
            Runnable onSelect) {
        if (lx >= selX && lx <= selX + selW && sly >= selY && sly <= selY + selBaseH + expandH) {
            if (sly < selY + selBaseH) {
                state.expanded = !state.expanded;
                if (state.expanded) {
                    state.expandAnim.run(1.0, 0.35, Easings.CUBIC_OUT);
                } else {
                    state.expandAnim.run(0.0, 0.25, Easings.CUBIC_IN);
                }
            } else if (state.expandAnim.get() > 0.5F) {
                float optStartY = selY + selBaseH;

                for (int i = 0; i < options.length; i++) {
                    float optY = optStartY + i * 32.0F;
                    if (sly >= optY && sly <= optY + 32.0F) {
                        if (i != state.selectedIndex) {
                            state.selectedIndex = i;
                            if (onSelect != null) {
                                onSelect.run();
                            }
                        }

                        state.expanded = false;
                        state.expandAnim.run(0.0, 0.25, Easings.CUBIC_IN);
                        return true;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public static boolean clickSlider(
            float lx,
            float sly,
            float cX,
            float cW,
            float rowY,
            int index,
            SettingRenderer.SliderState state) {
        float sliderX = cX + 16.0F + 160.0F;
        float sliderW = cW - 32.0F - 200.0F;
        if (lx >= sliderX - 5.0F
                && lx <= sliderX + sliderW + 5.0F
                && sly >= rowY
                && sly <= rowY + 40.0F) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null) {
                float vol = mc.options.getCategorySoundVolume(SoundCategory.values()[index]);
                state.volumeCache[index] = vol;
                state.dragIndex = index;
                state.dragStartX = lx;
                state.dragStartVal = vol;
            }

            return true;
        } else {
            return false;
        }
    }

    public static boolean clickToggle(
            float lx,
            float sly,
            float cX,
            float cW,
            float rowY,
            SettingRenderer.ToggleState state,
            Runnable onToggle) {
        float toggleW = 42.0F;
        float toggleH = 20.0F;
        float toggleX = cX + cW - 16.0F - toggleW;
        float toggleY = rowY + 20.0F - toggleH / 2.0F;
        if (lx >= toggleX
                && lx <= toggleX + toggleW
                && sly >= toggleY
                && sly <= toggleY + toggleH) {
            float handleBaseW = 19.5F;
            float baseTravel = toggleW - handleBaseW - 5.0F;
            float toggleProgress = state.anim.get();
            float handleCenterX = toggleX + 2.0F + handleBaseW / 2.0F + toggleProgress * baseTravel;
            float handleX = handleCenterX - handleBaseW / 2.0F;
            float handleY = toggleY + (toggleH - 15.0F) / 2.0F;
            if (lx >= handleX
                    && lx <= handleX + handleBaseW
                    && sly >= handleY
                    && sly <= handleY + 15.0F) {
                state.dragging = true;
                state.dragStartX = lx;
                state.dragStartVal = state.value ? 1.0F : 0.0F;
                state.dragVal = state.dragStartVal;
                state.dragScaleAnim.run(1.15, 0.35, Easings.CUBIC_OUT);
            } else {
                state.value = !state.value;
                state.anim.run(state.value ? 1.0 : 0.0, 0.35, Easings.CUBIC_OUT);
                state.dragScaleAnim.set(0.5);
                state.dragScaleAnim.run(1.0, 0.35, Easings.CUBIC_OUT);
                if (onToggle != null) {
                    onToggle.run();
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public static void releaseToggle(SettingRenderer.ToggleState state, Runnable onToggle) {
        if (state.dragging) {
            state.dragging = false;
            int nearest = Math.round(state.dragVal);
            boolean newVal = nearest >= 1;
            boolean changed = newVal != state.value;
            state.value = newVal;
            state.anim.set(state.dragVal);
            state.anim.run(state.value ? 1.0 : 0.0, 0.35, Easings.CUBIC_OUT);
            if (changed && onToggle != null) {
                onToggle.run();
            }

            state.dragScaleAnim.run(1.0, 0.35, Easings.CUBIC_OUT);
        }
    }

    public static class SelectorState {
        public boolean expanded = false;
        public final Animation2 expandAnim = new Animation2();
        public final Animation2 rowHover = new Animation2();
        public final Animation2[] optHover;
        public int selectedIndex = 0;

        public SelectorState(int optionCount) {
            this.optHover = new Animation2[optionCount];

            for (int i = 0; i < optionCount; i++) {
                this.optHover[i] = new Animation2();
            }
        }
    }

    public static class SliderState {
        public int dragIndex = -1;
        public float dragStartX = 0.0F;
        public float dragStartVal = 0.0F;
        public final float[] volumeCache;
        public final Animation2[] hoverAnims;

        public SliderState(int count) {
            this.volumeCache = new float[count];

            for (int i = 0; i < count; i++) {
                this.volumeCache[i] = 1.0F;
            }

            this.hoverAnims = new Animation2[count];

            for (int i = 0; i < count; i++) {
                this.hoverAnims[i] = new Animation2();
            }
        }
    }

    public static class ToggleState {
        public boolean value = false;
        public final Animation2 anim = new Animation2();
        public boolean dragging = false;
        public float dragStartX = 0.0F;
        public float dragStartVal = 0.0F;
        public float dragVal = 0.0F;
        public final Animation2 dragScaleAnim = new Animation2();

        public ToggleState() {
            this.dragScaleAnim.set(1.0);
        }
    }
}
