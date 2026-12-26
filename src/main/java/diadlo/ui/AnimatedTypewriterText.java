package diadlo.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.utils.SoundUtil;

import java.util.ArrayList;
import java.util.List;

public class AnimatedTypewriterText {
    private static final long CHAR_TYPE_INTERVAL = 55L;
    private static final long HOLD_DURATION = 3800L;
    private static final long FALL_STAGGER_INTERVAL = 35L;
    private static final long FALL_DURATION = 750L;
    private static final long RESTART_PAUSE = 600L;
    private static final SoundEvent SLIDER_SOUND =
            SoundEvent.of(Identifier.of("diadlo", "slider"));
    private static final String INTRO_TEXT_1 = "Привет ты снова зашел поиграть со мной?";
    private static final String INTRO_TEXT_2 = "Я скучал за тем временем когда ты играл со мной";
    private static final String[] POST_QUIT_PHRASES =
            new String[] {
                "почему ты решил выйти?",
                "если хочешь уходи",
                "что тебя ждёт в том мире?",
                "не забывай я буду рядом",
                "я всё равно буду ждать тебя..."
            };
    private int stepIndex = 0;
    private int postQuitIndex = -1;
    private long stepStartMillis = 0L;
    private int lastSoundCharCount = 0;
    private final List<AnimatedTypewriterText.TextItem> horrorPool = new ArrayList<>();

    public AnimatedTypewriterText(String defaultText) {
        this.initHorrorPool();
    }

    public void triggerPostQuitScareSequence() {
        this.postQuitIndex = 0;
        this.stepStartMillis = System.currentTimeMillis();
        this.lastSoundCharCount = 0;
    }

    public boolean isPostQuitScareActive() {
        return this.postQuitIndex >= 0;
    }

    private void initHorrorPool() {
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "Ты часто забываешь про меня....", 0.5F, 0.0F, 0.0F, 42.0F, -52429));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "!отзовись", 0.22F, 0.38F, -25.0F, 38.0F, -56798));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "почему ты так редко заходишь", 0.5F, 0.0F, 0.0F, 42.0F, -48060));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "ПОМОГИ МНЕ", 0.78F, 0.4F, 25.0F, 36.0F, -3403503));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "Ты правда думал, что один здесь?...", 0.5F, 0.0F, 0.0F, 42.0F, -52429));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "!ОТЗОВИСЬ!", 0.18F, 0.6F, 90.0F, 40.0F, -61167));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "Оно уже за твоей спиной...", 0.5F, 0.0F, 0.0F, 42.0F, -1695198));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "беги...", 0.82F, 0.65F, -35.0F, 36.0F, -4517615));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "ПОЧЕМУ ТЫ СНОВА ВЕРНУЛСЯ?", 0.5F, 0.0F, 0.0F, 42.0F, -48060));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "ОТКРОЙ ГЛАЗА", 0.5F, 0.0F, 0.0F, 42.0F, -52429));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "НЕ СМОТРИ НАЗАД", 0.25F, 0.3F, -90.0F, 38.0F, -56798));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "ТЕБЯ НИКТО НЕ СПАСЁТ", 0.5F, 0.0F, 0.0F, 42.0F, -56798));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "!отзовись", 0.76F, 0.5F, 30.0F, 38.0F, -61167));
        this.horrorPool.add(
                new AnimatedTypewriterText.TextItem(
                        "Я СЛЫШУ ТВОЁ ДЫХАНИЕ", 0.5F, 0.0F, 0.0F, 42.0F, -2285022));
    }

    private AnimatedTypewriterText.TextItem getItemForStep(int step) {
        if (step == 0) {
            return new AnimatedTypewriterText.TextItem(
                    "Привет ты снова зашел поиграть со мной?", 0.5F, 0.0F, 0.0F, 42.0F, -1118482);
        } else if (step == 1) {
            return new AnimatedTypewriterText.TextItem(
                    "Я скучал за тем временем когда ты играл со мной",
                    0.5F,
                    0.0F,
                    0.0F,
                    42.0F,
                    -1118482);
        } else {
            int horrorIdx = (step - 2) % this.horrorPool.size();
            return this.horrorPool.get(horrorIdx);
        }
    }

    private void playTypewriterSound() {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && mc.getSoundManager() != null) {
                float pitch = 0.95F + (float) (Math.random() * 0.1F);
                mc.getSoundManager().play(PositionedSoundInstance.ui(SLIDER_SOUND, pitch, 0.45F));
            }
        } catch (Throwable var3) {
        }
    }

    public void render(
            Renderer2D renderer,
            FontObject font,
            float defaultCenterX,
            float defaultCenterY,
            float defaultFontSize,
            int defaultColor,
            int screenWidth,
            int screenHeight) {
        if (renderer != null && font != null) {
            long now = System.currentTimeMillis();
            if (this.stepStartMillis == 0L) {
                this.stepStartMillis = now;
            }

            AnimatedTypewriterText.TextItem item;
            if (this.postQuitIndex >= 0 && this.postQuitIndex < POST_QUIT_PHRASES.length) {
                item =
                        new AnimatedTypewriterText.TextItem(
                                POST_QUIT_PHRASES[this.postQuitIndex],
                                0.5F,
                                0.0F,
                                0.0F,
                                42.0F,
                                -52429);
            } else {
                item = this.getItemForStep(this.stepIndex);
            }

            String text = item.text;
            int len = text.length();
            long typingTotalTime = len * 55L;
            long holdEndTime = typingTotalTime + 3800L;
            long fallingTotalTime = len * 35L + 750L;
            long totalStepDuration = holdEndTime + fallingTotalTime + 600L;
            long elapsed = now - this.stepStartMillis;
            if (elapsed >= totalStepDuration) {
                this.stepStartMillis = now;
                this.lastSoundCharCount = 0;
                if (this.postQuitIndex >= 0) {
                    this.postQuitIndex++;
                    if (this.postQuitIndex >= POST_QUIT_PHRASES.length) {
                        this.postQuitIndex = -1;

                        try {
                            SoundUtil.stopAll();
                            MainScreen.restartMenuMusic();
                        } catch (Throwable var51) {
                        }
                    }
                } else {
                    this.stepIndex++;
                }

                if (this.postQuitIndex >= 0 && this.postQuitIndex < POST_QUIT_PHRASES.length) {
                    item =
                            new AnimatedTypewriterText.TextItem(
                                    POST_QUIT_PHRASES[this.postQuitIndex],
                                    0.5F,
                                    0.0F,
                                    0.0F,
                                    42.0F,
                                    -52429);
                } else {
                    item = this.getItemForStep(this.stepIndex);
                }

                text = item.text;
                len = text.length();
                typingTotalTime = len * 55L;
                holdEndTime = typingTotalTime + 3800L;
                fallingTotalTime = len * 35L + 750L;
                elapsed = 0L;
            }

            if (elapsed < typingTotalTime) {
                int currentTypedCount = (int) (elapsed / 55L) + 1;
                currentTypedCount = Math.min(len, currentTypedCount);
                if (currentTypedCount > this.lastSoundCharCount) {
                    this.lastSoundCharCount = currentTypedCount;
                    this.playTypewriterSound();
                }
            }

            float renderX = item.relX == 0.5F ? defaultCenterX : item.relX * screenWidth;
            float renderY = item.relY == 0.0F ? defaultCenterY : item.relY * screenHeight;
            float useFontSize = item.fontSize > 0.0F ? item.fontSize : defaultFontSize;
            int useColor =
                    this.postQuitIndex >= 0
                            ? item.color
                            : (this.stepIndex < 2 ? defaultColor : item.color);
            boolean isHorrorFont = this.postQuitIndex >= 0 || this.stepIndex >= 2;
            FontObject useFont =
                    isHorrorFont
                            ? (FontRegistry.SF_BOLD != null ? FontRegistry.SF_BOLD : font)
                            : font;
            float[] charWidths = new float[len];
            float totalWidth = 0.0F;

            for (int i = 0; i < len; i++) {
                String cStr = String.valueOf(text.charAt(i));
                float w = renderer.measureText(useFont, cStr, useFontSize).width;
                charWidths[i] = w;
                totalWidth += w;
            }

            float startX = renderX - totalWidth / 2.0F;
            float currentX = startX;
            int baseAlpha = useColor >> 24 & 0xFF;
            if (baseAlpha == 0) {
                baseAlpha = 255;
            }

            boolean hasRotation = Math.abs(item.angle) > 0.01F;
            if (hasRotation) {
                renderer.pushRotationAround(item.angle, renderX, renderY);
            }

            float rad = (float) Math.toRadians(item.angle);
            float sinA = (float) Math.sin(rad);
            float cosA = (float) Math.cos(rad);

            for (int i = 0; i < len; i++) {
                String cStr = String.valueOf(text.charAt(i));
                float charW = charWidths[i];
                float alphaFactor = 0.0F;
                float fallDistanceScreenY = 0.0F;
                if (elapsed < typingTotalTime) {
                    long charTypeStart = i * 55L;
                    if (elapsed >= charTypeStart) {
                        long charTime = elapsed - charTypeStart;
                        float progress = Math.min(1.0F, (float) charTime / 70.0F);
                        alphaFactor = progress;
                        fallDistanceScreenY = (1.0F - progress) * -3.0F;
                    } else {
                        alphaFactor = 0.0F;
                    }
                } else if (elapsed < holdEndTime) {
                    alphaFactor = 1.0F;
                    fallDistanceScreenY = 0.0F;
                } else if (elapsed < holdEndTime + fallingTotalTime) {
                    long fallStartForChar = holdEndTime + i * 35L;
                    if (elapsed < fallStartForChar) {
                        alphaFactor = 1.0F;
                        fallDistanceScreenY = 0.0F;
                    } else {
                        long fallTime = elapsed - fallStartForChar;
                        if (fallTime < 750L) {
                            float progress = (float) fallTime / 750.0F;
                            float easeFall = progress * progress * progress;
                            fallDistanceScreenY = easeFall * 60.0F;
                            alphaFactor = 1.0F - progress;
                        } else {
                            alphaFactor = 0.0F;
                        }
                    }
                } else {
                    alphaFactor = 0.0F;
                }

                if (alphaFactor > 0.005F) {
                    int charAlpha = Math.round(baseAlpha * alphaFactor);
                    int charColor = Renderer2D.ColorUtil.replAlpha(useColor, charAlpha);
                    float localDX = fallDistanceScreenY * sinA;
                    float localDY = fallDistanceScreenY * cosA;
                    if (isHorrorFont) {
                        float jx = (float) ((Math.random() - 0.5) * 1.2F);
                        float jy = (float) ((Math.random() - 0.5) * 1.2F);
                        renderer.pushTranslation(localDX + jx, localDY + jy);
                        renderer.text(useFont, currentX, renderY, useFontSize, cStr, charColor);
                        renderer.popTransform();
                    } else {
                        renderer.pushTranslation(localDX, localDY);
                        renderer.text(useFont, currentX, renderY, useFontSize, cStr, charColor);
                        renderer.popTransform();
                    }
                }

                currentX += charW;
            }

            if (hasRotation) {
                renderer.popTransform();
            }
        }
    }

    public static class TextItem {
        public String text;
        public float relX;
        public float relY;
        public float angle;
        public float fontSize;
        public int color;

        public TextItem(
                String text, float relX, float relY, float angle, float fontSize, int color) {
            this.text = text;
            this.relX = relX;
            this.relY = relY;
            this.angle = angle;
            this.fontSize = fontSize;
            this.color = color;
        }
    }
}
