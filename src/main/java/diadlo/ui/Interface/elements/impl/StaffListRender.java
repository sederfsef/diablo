package diadlo.ui.Interface.elements.impl;

import com.mojang.authlib.GameProfile;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import diadlo.event.render.EventScreen;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.ui.Interface.elements.ElementRender;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.render.BlurUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.ScissorUtil;
import diadlo.utils.render.font.Fonts;
import diadlo.utils.staff.StaffStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class StaffListRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    public static BooleanSetting skins = new BooleanSetting("Отображать скин", true);
    public static BooleanSetting alphabg = new BooleanSetting("Прозрачный фон", false);
    public static BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static BooleanSetting blur = new BooleanSetting("Блюр", true);
    private final Dragging dragging;
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 10.0F);
    private final Map<String, AnimationUtil[]> itemAnimations = new HashMap<>();
    private final Map<String, StaffListRender.StaffEntry> lastSeenStaff = new HashMap<>();
    private final AnimationUtil widthAnimation = new AnimationUtil(0.0F, 15.0F);
    private final AnimationUtil heightAnimation = new AnimationUtil(0.0F, 15.0F);

    public StaffListRender(Dragging dragging) {
        this.dragging = dragging;
        dragging.setWidth(90.0F);
        dragging.setHeight(15.0F);
    }

    @Override
    public void render(EventScreen event) {
        if (mc.world != null) {
            Object ms = event.drawContext().getMatrices();
            float posX = this.dragging.getX();
            float posY = this.dragging.getY();
            List<StaffListRender.StaffEntry> activeItems = this.getActiveStaff();
            this.alphaAnimation.update(
                    !(mc.currentScreen instanceof ChatScreen) && activeItems.isEmpty()
                            ? 0.0F
                            : 1.0F);
            float globalAlpha = this.alphaAnimation.getValue();
            int textColor =
                    ColorUtil.applyOpacity(
                            ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                            ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT) / 255.0F * globalAlpha);
            List<StaffListRender.StaffEntry> dimsItems = new ArrayList<>(activeItems);

            for (String name : this.itemAnimations.keySet()) {
                boolean exists = activeItems.stream().anyMatch(s -> s.getName().equals(name));
                if (!exists) {
                    StaffListRender.StaffEntry prev = this.lastSeenStaff.get(name);
                    if (prev != null) {
                        dimsItems.add(prev);
                    }
                }
            }

            float[] dimensions = this.calculateDimensions(dimsItems);
            float width = dimensions[0];
            if (glow.get()) {
                int glowColor = ThemeEditor.getColor(ThemeSettings.LOGO);

                for (int i = 3; i > 0; i--) {
                    float offset = i * 1.2F;
                    float glowAlpha = globalAlpha * 0.1F / i;
                    RenderUtil.drawRoundedRectangle(
                            posX - offset,
                            posY - offset,
                            this.widthAnimation.getValue() + offset * 2.0F,
                            this.heightAnimation.getValue() + offset * 2.0F,
                            3.7F + offset * 0.5F,
                            ColorUtil.applyOpacity(glowColor, glowAlpha));
                }
            }

            BlurUtil.drawBlurredRoundedRectangle(
                    posX,
                    posY,
                    this.widthAnimation.getValue(),
                    this.heightAnimation.getValue(),
                    3.7F,
                    alphabg.get()
                            ? ColorUtil.applyOpacity(
                                    ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                            : ThemeEditor.getColor(ThemeSettings.WINDOW_BG),
                    globalAlpha,
                    blur.get());
            int hudIconColor =
                    ColorUtil.applyOpacity(
                            ThemeEditor.getColor(ThemeSettings.HUD_ICONS),
                            ThemeEditor.getAlpha(ThemeSettings.HUD_ICONS) / 255.0F * globalAlpha);
            Fonts.iconsminced[15].drawString(
                    ms,
                    "H",
                    (double) (posX - 10.5F + this.widthAnimation.getValue()),
                    (double) (posY + 6.8F),
                    hudIconColor);
            Fonts.sf_bold[14].drawString(
                    ms, "Администрация", (double) (posX + 3.5F), (double) (posY + 5.8F), textColor);
            float baseItemY = posY + 14.0F;
            List<String> toRemove = new ArrayList<>();

            for (int i = 0; i < activeItems.size(); i++) {
                StaffListRender.StaffEntry item = activeItems.get(i);
                String key = item.getName();
                final int itemIndex = i;
                AnimationUtil[] anims =
                        this.itemAnimations.computeIfAbsent(
                                key,
                                k ->
                                        new AnimationUtil[] {
                                            new AnimationUtil(0.0F, 10.0F),
                                            new AnimationUtil(-5.0F, 10.0F),
                                            new AnimationUtil(itemIndex * 10, 15.0F)
                                        });
                anims[0].update(1.0F);
                anims[1].update(0.0F);
                float targetY = i * 10;
                anims[2].update(targetY);
                this.lastSeenStaff.put(key, item);
            }

            for (Entry<String, AnimationUtil[]> entry : this.itemAnimations.entrySet()) {
                String namex = entry.getKey();
                boolean stillActive = activeItems.stream().anyMatch(s -> s.getName().equals(namex));
                if (!stillActive) {
                    AnimationUtil[] anims = entry.getValue();
                    anims[0].update(0.0F);
                    anims[1].update(-5.0F);
                    if (anims[0].isDone() && anims[1].isDone()) {
                        toRemove.add(namex);
                    }
                }
            }

            toRemove.forEach(this.itemAnimations::remove);
            ScissorUtil.start(
                    posX, posY, this.widthAnimation.getValue(), this.heightAnimation.getValue());

            for (Entry<String, AnimationUtil[]> entryx : this.itemAnimations.entrySet()) {
                String namex = entryx.getKey();
                AnimationUtil[] anims = entryx.getValue();
                float itemAlpha = globalAlpha * anims[0].getValue();
                if (!(itemAlpha <= 0.01F) || !anims[0].isDone()) {
                    float itemY = baseItemY + anims[2].getValue();
                    StaffListRender.StaffEntry item =
                            activeItems.stream()
                                    .filter(s -> s.getName().equals(namex))
                                    .findFirst()
                                    .orElse(this.lastSeenStaff.get(namex));
                    if (item != null) {
                        Identifier skin = item.getSkin();
                        int animatedTextColor =
                                ColorUtil.applyOpacity(
                                        ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                                        ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT)
                                                / 255.0F
                                                * itemAlpha);
                        float avatarOffset = skins.get() ? 12.0F : 3.0F;
                        if (skins.get() && skin != null) {
                            RenderUtil.drawRoundedHead(
                                    skin,
                                    null,
                                    posX + 2.5F,
                                    itemY + 2.0F,
                                    7.0F,
                                    7.0F,
                                    2.5F,
                                    itemAlpha);
                        }

                        float textX = posX + avatarOffset;
                        String plainName = Formatting.strip(item.getPrefix().getString());
                        Fonts.sf_bold[13].drawText(
                                ms,
                                item.getPrefix(),
                                textX,
                                itemY + 4.5F,
                                ColorUtil.applyOpacity(-1, itemAlpha));
                        Fonts.sf_bold[13].drawString(
                                ms,
                                item.getName(),
                                (double) (textX + Fonts.sf_bold[13].getWidth(plainName)),
                                (double) (itemY + 4.5F),
                                animatedTextColor);
                        PlayerEntity player =
                                mc.world != null
                                        ? mc.world.getPlayers().stream()
                                                .filter(
                                                        p ->
                                                                p.getName()
                                                                        .getString()
                                                                        .equals(item.getName()))
                                                .findFirst()
                                                .orElse(null)
                                        : null;
                        int baseColor =
                                item.isVanished()
                                        ? ColorUtil.getColor(255, 60, 60)
                                        : (player != null
                                                        && mc.player != null
                                                        && mc.player.distanceTo(player) <= 100.0
                                                ? ColorUtil.getColor(255, 200, 0)
                                                : ColorUtil.getColor(60, 255, 60));
                        int color = ColorUtil.applyOpacity(baseColor, itemAlpha);
                        String baseText =
                                item.isVanished()
                                        ? "Spec"
                                        : (player != null
                                                        && mc.player != null
                                                        && mc.player.distanceTo(player) <= 100.0
                                                ? "Near"
                                                : "Active");
                        float statusWidth = Fonts.sf_bold[13].getWidth(baseText);
                        Fonts.sf_bold[13].drawString(
                                ms,
                                baseText,
                                (double)
                                        (textX
                                                - avatarOffset
                                                + this.widthAnimation.getValue()
                                                - statusWidth
                                                - 2.5F),
                                (double) (itemY + 4.5F),
                                color);
                    }
                }
            }

            ScissorUtil.end();
            this.heightAnimation.update(15 + activeItems.size() * 10);
            this.widthAnimation.update(width);
            this.dragging.setHeight(this.heightAnimation.getValue());
            this.dragging.setWidth(this.widthAnimation.getValue());
        }
    }

    private List<StaffListRender.StaffEntry> getActiveStaff() {
        List<StaffListRender.StaffEntry> list = new ArrayList<>();
        if (mc.getNetworkHandler() == null) {
            return list;
        } else {
            for (PlayerListEntry entry : mc.getNetworkHandler().getPlayerList()) {
                GameProfile profile = entry.getProfile();
                String name = profile != null ? profile.name() : null;
                if (name != null && StaffStorage.isStaff(name)) {
                    Text prefix =
                            (Text)
                                    (entry.getDisplayName() != null
                                            ? entry.getDisplayName()
                                            : Text.literal(""));
                    Identifier skin =
                            entry.getSkinTextures() != null
                                            && entry.getSkinTextures().body() != null
                                    ? entry.getSkinTextures().body().texturePath()
                                    : null;
                    list.add(new StaffListRender.StaffEntry(name, prefix, skin, false));
                }
            }

            return list;
        }
    }

    private float[] calculateDimensions(List<StaffListRender.StaffEntry> dimsItems) {
        float maxTextWidth = 0.0F;

        for (StaffListRender.StaffEntry item : dimsItems) {
            PlayerEntity player =
                    mc.world != null
                            ? mc.world.getPlayers().stream()
                                    .filter(p -> p.getName().getString().equals(item.getName()))
                                    .findFirst()
                                    .orElse(null)
                            : null;
            String baseText =
                    item.isVanished()
                            ? "Spec"
                            : (player != null
                                            && mc.player != null
                                            && mc.player.distanceTo(player) <= 100.0
                                    ? "Near"
                                    : "Active");
            String plainName = Formatting.strip(item.getPrefix().getString());
            float prefixWidth = Fonts.sf_bold[13].getWidth(plainName);
            float nameWidth = Fonts.sf_bold[13].getWidth(item.getName() + " - ");
            float statusWidth = Fonts.sf_bold[13].getWidth(baseText);
            maxTextWidth = Math.max(maxTextWidth, prefixWidth + nameWidth + statusWidth);
        }

        float avatarBlock = skins.get() ? 9.5F : 0.0F;
        float minHeaderWidth = Fonts.sf_bold[14].getWidth("Администрация") + 28.0F;
        float width = Math.max(minHeaderWidth, avatarBlock + maxTextWidth + 15.0F);
        return new float[] {width};
    }

    public static class StaffEntry {
        private final String name;
        private final Text prefix;
        private final Identifier skin;
        private final boolean vanished;

        public StaffEntry(String name, Text prefix, Identifier skin, boolean vanished) {
            this.name = name;
            this.prefix = prefix;
            this.skin = skin;
            this.vanished = vanished;
        }

        public String getName() {
            return this.name;
        }

        public Text getPrefix() {
            return this.prefix;
        }

        public Identifier getSkin() {
            return this.skin;
        }

        public boolean isVanished() {
            return this.vanished;
        }
    }
}
