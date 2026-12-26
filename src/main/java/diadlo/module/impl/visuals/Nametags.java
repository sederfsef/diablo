package diadlo.module.impl.visuals;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterAnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix3x2fStack;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.render.EventRender3D;
import diadlo.event.render.EventScreenPre;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.misc.NameProtect;
import diadlo.module.impl.visuals.custompet.CustomPetEntity;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.friends.FriendStorage;
import diadlo.utils.other.Mathf;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.text.ColorFormat;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.text.RichTextUtil;

import java.util.ArrayList;
import java.util.List;

@IModule(
        name = "Tags",
        description = "Неймтеги сущностей",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Nametags extends Module {
    private static final int TAG_TEXT_COLOR = ColorUtil.getColor(255, 255, 255, 255);
    private static final int TAG_HEALTH_COLOR = -43691;
    private static final int FRIEND_TAG_BG = ColorUtil.getColor(65, 195, 75, 110);
    private static final int DEFAULT_TAG_BG = ColorUtil.getColor(0, 0, 0, 105);
    private static final int ITEM_TAG_BG = DEFAULT_TAG_BG;
    private static final float FONT_SIZE = 26.0F;
    private static final float PAD_H = 3.5F;
    private static final float PAD_V = 1.0F;
    private static final float ROUND = 0.0F;
    private static final float HEAD_OFFSET = 0.5F;
    private static final float SLOT_SIZE = 18.0F;
    private static final float SLOT_GAP = 3.0F;
    public final BooleanSetting elementTags = new BooleanSetting("Теги", true);
    public final BooleanSetting elementHealth = new BooleanSetting("Здоровье", true);
    public final BooleanSetting elementArmor = new BooleanSetting("Броня и руки", true);
    public final BooleanSetting itemNames = new BooleanSetting("Имена предметов", true);
    public final BooleanSetting targetPlayers = new BooleanSetting("Игроки", true);
    public final BooleanSetting targetMobs = new BooleanSetting("Мобы", true);
    public final BooleanSetting targetAnimals = new BooleanSetting("Животные", true);
    public final BooleanSetting targetItems = new BooleanSetting("Предметы", true);
    public final BooleanSetting targetSelf = new BooleanSetting("Себя", false);
    public final BooleanSetting hideNaked = new BooleanSetting("Скрыть голых", false);
    public final SliderSetting cornerRadius = new SliderSetting("Сглаживание углов", 2.0, 0.0, 8.0, 0.5);
    public final MultiBooleanSetting targets =
            new MultiBooleanSetting(
                    "Отображать",
                    this.targetPlayers,
                    this.targetMobs,
                    this.targetAnimals,
                    this.targetItems,
                    this.targetSelf,
                    this.hideNaked);
    private final List<Nametags.CachedTag> cachedTags = new ArrayList<>();

    public Nametags() {
        this.enable = true;
        this.defaultEnabled = true;
        this.addSettings(this.elementTags, this.elementHealth, this.elementArmor, this.itemNames, this.cornerRadius);
        this.addSettings(this.targets);
    }

    public boolean hidesVanillaLabel(Entity entity) {
        if (!this.enable || !this.elementTags.get()) {
            return false;
        } else if (entity instanceof ArmorStandEntity) {
            return false;
        } else {
            return this.hideNaked.get() && entity instanceof PlayerEntity pl && isNaked(pl)
                    ? false
                    : this.matchesTarget(entity);
        }
    }

    private Vec3d project(Vec3d pos) {
        return Mathf.worldSpaceToScreenSpace(pos);
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        this.cachedTags.clear();
        if (this.enable && mc.world != null && mc.player != null) {
            float tickDelta = event.getTickDelta();
            float scale = (float) Mathf.getScaleFactor();

            for (Entity entity : mc.world.getEntities()) {
                if (!(entity instanceof ArmorStandEntity)
                        && (entity != mc.player || !mc.options.getPerspective().isFirstPerson())
                        && (entity != mc.player || this.targetSelf.get())
                        && this.matchesTarget(entity)) {
                    Vec3d lerped = entity.getLerpedPos(tickDelta);
                    if (entity instanceof ItemEntity itemEntity) {
                        if (this.elementTags.get()) {
                            Vec3d head = new Vec3d(lerped.x, lerped.y + 0.5 + 0.5, lerped.z);
                            Vec3d sp = this.project(head);
                            if (!(sp.z <= 0.0) && !(sp.z >= 1.0)) {
                                ItemStack stack = itemEntity.getStack();
                                String name = RichTextUtil.itemName(stack, 255);
                                this.cachedTags.add(
                                        new Nametags.CachedTag(
                                                itemEntity.getId(),
                                                Nametags.TagType.ITEM,
                                                (float) sp.x * scale,
                                                (float) sp.y * scale,
                                                (float) sp.y * scale,
                                                true,
                                                name,
                                                "",
                                                false,
                                                false,
                                                0.0F,
                                                0.0F,
                                                new ArrayList<>(),
                                                stack,
                                                stack.getCount()));
                            }
                        }
                    } else {
                        LivingEntity living = (LivingEntity) entity;
                        if (!(this.hideNaked.get() && living instanceof PlayerEntity pl)
                                || !isNaked(pl)) {
                            float heightOffset = living.getHeight() + 0.5F;
                            if (living.isSneaking()) {
                                heightOffset -= 0.25F;
                            }

                            Vec3d headPos = new Vec3d(lerped.x, lerped.y + heightOffset, lerped.z);
                            Vec3d footPos = new Vec3d(lerped.x, lerped.y - 0.1, lerped.z);
                            Vec3d sp = this.project(headPos);
                            Vec3d spFoot = this.project(footPos);
                            if (!(sp.z <= 0.0) && !(sp.z >= 1.0)) {
                                float bMinX = 0.0F;
                                float bMinY = 0.0F;
                                float bMaxX = 0.0F;
                                float bMaxY = 0.0F;
                                boolean hasBox = false;
                                boolean isPlayer = living instanceof PlayerEntity;
                                String plainName = living.getName().getString();
                                String colorName = buildColorName(living, isPlayer);
                                float hp = living.getHealth() + living.getAbsorptionAmount();
                                float maxHp = living.getMaxHealth() + living.getAbsorptionAmount();
                                boolean isFriend = isPlayer && FriendStorage.isFriend(plainName);
                                List<ItemStack> equipmentList = new ArrayList<>();
                                if (isPlayer && this.elementArmor.get()) {
                                    PlayerEntity player = (PlayerEntity) living;
                                    ItemStack mainHand = player.getMainHandStack();
                                    if (!mainHand.isEmpty()) {
                                        equipmentList.add(mainHand);
                                    }

                                    for (EquipmentSlot slot :
                                            new EquipmentSlot[] {
                                                EquipmentSlot.HEAD,
                                                EquipmentSlot.CHEST,
                                                EquipmentSlot.LEGS,
                                                EquipmentSlot.FEET
                                            }) {
                                        ItemStack piece = player.getEquippedStack(slot);
                                        if (!piece.isEmpty()) {
                                            equipmentList.add(piece);
                                        }
                                    }

                                    ItemStack offHand = player.getOffHandStack();
                                    if (!offHand.isEmpty()) {
                                        equipmentList.add(offHand);
                                    }
                                }

                                Nametags.CachedTag tag =
                                        new Nametags.CachedTag(
                                                living.getId(),
                                                isPlayer
                                                        ? Nametags.TagType.PLAYER
                                                        : Nametags.TagType.MOB,
                                                (float) sp.x * scale,
                                                (float) sp.y * scale,
                                                spFoot.z > 0.0 && spFoot.z < 1.0
                                                        ? (float) spFoot.y * scale
                                                        : Float.NaN,
                                                true,
                                                colorName,
                                                formatHp(hp),
                                                this.elementHealth.get(),
                                                isFriend,
                                                hp,
                                                maxHp,
                                                equipmentList,
                                                ItemStack.EMPTY,
                                                0);
                                tag.mainHandStack = living.getMainHandStack().copy();
                                tag.offHandStack = living.getOffHandStack().copy();
                                this.cachedTags.add(tag);
                            }
                        }
                    }
                }
            }
        }
    }

    @EventInit
    public void onRender2D(EventScreenPre event) {
        if (this.enable && !this.cachedTags.isEmpty()) {
            Renderer2D renderer = event.renderer();
            FontObject font = FontRegistry.SF_BOLD;
            DrawContext drawContext = event.drawContext();
            float guiScale = (float) Mathf.getScaleFactor();
            int vw = event.viewportWidth();
            int vh = event.viewportHeight();
            List<Nametags.CachedTag> itemTags = new ArrayList<>();

            for (Nametags.CachedTag tag : this.cachedTags) {
                if (tag.type == Nametags.TagType.ITEM) {
                    itemTags.add(tag);
                }
            }

            for (Nametags.CachedTag tagx : this.cachedTags) {
                if (tagx.type != Nametags.TagType.ITEM) {
                    this.drawLivingTag(renderer, font, drawContext, tagx, guiScale, vw, vh);
                }
            }

            if (this.elementTags.get() && !itemTags.isEmpty()) {
                this.drawStackedItems(renderer, font, itemTags);
            }
        }
    }

    private void drawTagRect(
            Renderer2D renderer, float x, float y, float w, float h, boolean friend) {
        renderer.rect(x, y, w, h, cornerRadius.get().floatValue(), friend ? FRIEND_TAG_BG : DEFAULT_TAG_BG);
    }

    private void drawLivingTag(
            Renderer2D renderer,
            FontObject font,
            DrawContext drawContext,
            Nametags.CachedTag tag,
            float guiScale,
            int vw,
            int vh) {
        if (this.itemNames.get()) {
            this.drawFootItemPlates(renderer, font, tag, vw, vh);
        }

        if (!this.elementTags.get()) {
            if (this.elementArmor.get() && !tag.armor.isEmpty()) {
                this.drawEquipmentSlots(
                        renderer, font, drawContext, tag, tag.screenY, guiScale, vw, vh);
            }
        } else {
            String hpColored =
                    tag.showHp
                            ? "  "
                                    + ColorFormat.color(-5592406)
                                    + "["
                                    + ColorFormat.color(-43691)
                                    + Math.max(0, Math.round(tag.health))
                                    + ColorFormat.color(-5592406)
                                    + "]"
                            : "";
            String full = tag.nameText + hpColored;
            String stripped = ColorFormat.strip(full);
            float textW = renderer.measureText(font, stripped, 26.0F).width;
            float refH = renderer.measureText(font, "AgHP", 26.0F).height;
            float tagW = textW + 7.0F;
            float tagH = refH + 2.0F;
            float tagX = tag.screenX - tagW / 2.0F;
            float tagY = tag.screenY - tagH + 10.0F;
            this.drawTagRect(renderer, tagX, tagY, tagW, tagH, tag.isFriend);
            float textStartX = tagX + 3.5F;
            float textY = tagY + 1.0F + refH - 4.2F;
            renderer.pushClipRect(tagX, tagY, tagW, tagH);
            renderer.text(font, textStartX, textY, 26.0F, full, TAG_TEXT_COLOR, "l");
            renderer.popClipRect();
            if (this.elementArmor.get() && !tag.armor.isEmpty()) {
                this.drawEquipmentSlots(renderer, font, drawContext, tag, tagY, guiScale, vw, vh);
            }
        }
    }

    private void drawFootItemPlates(
            Renderer2D renderer, FontObject font, Nametags.CachedTag tag, int vw, int vh) {
        ItemStack main = tag.mainHandStack;
        ItemStack off = tag.offHandStack;
        boolean mainEmpty = main == null || main.isEmpty();
        boolean offEmpty = off == null || off.isEmpty();
        if ((!mainEmpty || !offEmpty)
                && !Float.isNaN(tag.footY)
                && !(tag.footY < -50.0F)
                && !(tag.footY > vh + 50)
                && !(tag.screenX < -100.0F)
                && !(tag.screenX > vw + 100)) {
            float refH = renderer.measureText(font, "AgHP", 26.0F).height;
            float plateH = refH + 2.0F;
            float gap = 2.0F;
            float y = tag.footY + 4.0F;
            if (!mainEmpty) {
                this.drawHandPlate(renderer, font, main, tag.screenX, y, plateH, refH);
                y += plateH + gap;
            }

            if (!offEmpty) {
                this.drawHandPlate(renderer, font, off, tag.screenX, y, plateH, refH);
            }
        }
    }

    private void drawHandPlate(
            Renderer2D renderer,
            FontObject font,
            ItemStack stack,
            float centerX,
            float plateY,
            float plateH,
            float refH) {
        String full = RichTextUtil.itemName(stack, 255);
        if (ColorFormat.strip(full).isEmpty()) {
            full = ColorFormat.color(TAG_TEXT_COLOR) + stack.getName().getString();
        }

        if (stack.getCount() > 1) {
            full = full + ColorFormat.color(-5592406) + " " + stack.getCount() + "x";
        }

        float textW = renderer.measureText(font, ColorFormat.strip(full), 26.0F).width;
        float plateW = textW + 7.0F;
        float plateX = centerX - plateW / 2.0F;
        renderer.rect(plateX, plateY, plateW, plateH, cornerRadius.get().floatValue(), DEFAULT_TAG_BG);
        renderer.pushClipRect(plateX, plateY, plateW, plateH);
        renderer.text(
                font, plateX + 3.5F, plateY + 1.0F + refH - 4.2F, 26.0F, full, TAG_TEXT_COLOR, "l");
        renderer.popClipRect();
    }

    private void drawEquipmentSlots(
            Renderer2D renderer,
            FontObject font,
            DrawContext drawContext,
            Nametags.CachedTag tag,
            float tagY,
            float guiScale,
            int vw,
            int vh) {
        int count = tag.armor.size();
        if (count != 0) {
            float slotPx = 18.0F;
            float rowW = count * slotPx + (count - 1) * 3.0F;
            float rowLeft = tag.screenX - rowW / 2.0F;
            float rowTop = tagY - slotPx - 2.5F;
            if (!(rowLeft < -50.0F)
                    && !(rowLeft + rowW > vw + 50)
                    && !(rowTop < -50.0F)
                    && !(rowTop > vh + 50)) {
                for (int i = 0; i < count; i++) {
                    float slotX = rowLeft + i * (slotPx + 3.0F);
                    ItemStack stack = tag.armor.get(i);
                    int boxBg = this.getItemBoxColor(stack, DEFAULT_TAG_BG);
                    renderer.rect(slotX, rowTop, slotPx, slotPx, cornerRadius.get().floatValue(), boxBg);
                }

                for (int i = 0; i < count; i++) {
                    float slotX = rowLeft + i * (slotPx + 3.0F);
                    ItemStack stack = tag.armor.get(i);
                    this.drawItemIcon(drawContext, stack, slotX, rowTop, slotPx);
                }
            }
        }
    }

    private int getItemDurabilityColor(float ratio) {
        int r = (int) (Math.min(1.0F, (1.0F - ratio) * 2.0F) * 255.0F);
        int g = (int) (Math.min(1.0F, ratio * 2.0F) * 255.0F);
        return 0xFF000000 | r << 16 | g << 8;
    }

    private int getItemBoxColor(ItemStack stack, int defaultColor) {
        if (stack != null && !stack.isEmpty()) {
            boolean hasMending = hasEnchantment(stack, Enchantments.MENDING);
            boolean hasKnockback =
                    hasEnchantment(stack, Enchantments.KNOCKBACK)
                            || hasEnchantment(stack, Enchantments.PUNCH);
            if (hasMending && hasKnockback) {
                return ColorUtil.getColor(225, 175, 25, 145);
            } else if (hasKnockback) {
                return ColorUtil.getColor(220, 30, 30, 150);
            } else {
                return hasMending ? ColorUtil.getColor(190, 45, 45, 140) : defaultColor;
            }
        } else {
            return defaultColor;
        }
    }

    private static boolean hasEnchantment(ItemStack stack, RegistryKey<Enchantment> key) {
        if (stack != null && !stack.isEmpty()) {
            ItemEnchantmentsComponent enchants =
                    (ItemEnchantmentsComponent)
                            stack.getOrDefault(
                                    DataComponentTypes.ENCHANTMENTS,
                                    ItemEnchantmentsComponent.DEFAULT);

            for (Entry<RegistryEntry<Enchantment>> entry : enchants.getEnchantmentEntries()) {
                if (((RegistryEntry) entry.getKey()).matchesKey(key)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private void drawItemIcon(DrawContext ctx, ItemStack stack, float px, float py, float size) {
        if (stack != null && !stack.isEmpty()) {
            float guiScale = (float) Mathf.getScaleFactor();
            Renderer2D r = Diadlo.getRenderer2D();
            if (r != null) {
                r.pauseForVanilla();
            }

            Matrix3x2fStack matrices = ctx.getMatrices();
            matrices.pushMatrix();
            float cx = Math.round(px + size / 2.0F) / guiScale;
            float cy = Math.round(py + size / 2.0F) / guiScale;
            matrices.translate(cx, cy);
            float sc = size / guiScale / 16.0F;
            matrices.scale(sc, sc);
            matrices.translate(-8.0F, -8.0F);

            try {
                ctx.drawItem(stack, 0, 0);
                ctx.drawStackOverlay(mc.textRenderer, stack, 0, 0);
            } catch (Throwable var13) {
            }

            matrices.popMatrix();
            if (r != null) {
                r.resumeAfterVanilla();
            }
        }
    }

    private boolean matchesTarget(Entity entity) {
        if (entity instanceof CustomPetEntity) {
            return false;
        } else if (entity instanceof PlayerEntity) {
            return entity == mc.player ? this.targetSelf.get() : this.targetPlayers.get();
        } else if (entity instanceof ItemEntity) {
            return this.targetItems.get();
        } else if (!(entity instanceof AnimalEntity) && !(entity instanceof WaterAnimalEntity)) {
            return entity instanceof MobEntity ? this.targetMobs.get() : false;
        } else {
            return this.targetAnimals.get();
        }
    }

    private static boolean isNaked(PlayerEntity player) {
        for (EquipmentSlot slot :
                new EquipmentSlot[] {
                    EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
                }) {
            if (!player.getEquippedStack(slot).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private static String buildColorName(LivingEntity living, boolean isPlayer) {
        Text display = living.getDisplayName();
        if (isPlayer && living instanceof PlayerEntity p && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if (entry != null && entry.getDisplayName() != null) {
                display = entry.getDisplayName();
            }
        }

        String raw = RichTextUtil.toColorFormat(display, 16777215, 255);
        if (isPlayer && NameProtect.isEnabled()) {
            String profile =
                    living instanceof PlayerEntity px && px.getGameProfile() != null
                            ? px.getGameProfile().name()
                            : null;
            String plain = living.getName().getString();
            String scoreboard = living.getNameForScoreboard();
            String fake = NameProtect.getReplaced(plain);
            if (profile != null && !profile.isEmpty()) {
                raw = raw.replace(profile, NameProtect.getReplaced(profile));
            }

            if (scoreboard != null && !scoreboard.isEmpty()) {
                raw = raw.replace(scoreboard, NameProtect.getReplaced(scoreboard));
            }

            if (plain != null && !plain.isEmpty()) {
                raw = raw.replace(plain, fake);
            }
        }

        if (ColorFormat.strip(raw).isEmpty()) {
            String fallback =
                    isPlayer
                            ? NameProtect.getReplaced(living.getName().getString())
                            : living.getName().getString();
            return ColorFormat.color(TAG_TEXT_COLOR) + fallback;
        } else {
            return raw;
        }
    }

    private void drawStackedItems(
            Renderer2D renderer, FontObject font, List<Nametags.CachedTag> items) {
        for (Nametags.CachedTag t : items) {
            float lineH = this.m_lineHeight(renderer, font);
            String countSuffix = ColorFormat.color(255, 255, 255, 255) + " " + t.itemCount + "x";
            String line = t.nameText + countSuffix;
            float w = renderer.measureText(font, ColorFormat.strip(line), 26.0F).width;
            float panelW = w + 7.0F;
            float panelH = lineH + 2.0F;
            float panelX = t.screenX - panelW / 2.0F;
            float panelY = t.screenY - panelH;
            renderer.rect(panelX, panelY, panelW, panelH, cornerRadius.get().floatValue(), ITEM_TAG_BG);
            renderer.pushClipRect(panelX, panelY, panelW, panelH);
            float ly = panelY + 1.0F + lineH - 5.8F;
            renderer.text(font, panelX + 3.5F, ly, 26.0F, line, TAG_TEXT_COLOR, "l");
            renderer.popClipRect();
        }
    }

    private float m_lineHeight(Renderer2D renderer, FontObject font) {
        return renderer.measureText(font, "A", 26.0F).height + 3.0F;
    }

    private static String formatHp(float hp) {
        int scaled = Math.round(hp * 10.0F);
        int main = scaled / 10;
        int frac = scaled % 10;
        return frac == 0 ? "[" + main + "]" : "[" + main + "." + frac + "]";
    }

    private static final class CachedTag {
        final int entityId;
        final Nametags.TagType type;
        float screenX;
        float screenY;
        float footY;
        boolean onScreen;
        final String nameText;
        final String hpText;
        final boolean showHp;
        final boolean isFriend;
        final float health;
        final float maxHealth;
        final List<ItemStack> armor;
        final ItemStack itemStack;
        final int itemCount;
        ItemStack mainHandStack = ItemStack.EMPTY;
        ItemStack offHandStack = ItemStack.EMPTY;

        CachedTag(
                int entityId,
                Nametags.TagType type,
                float screenX,
                float screenY,
                float footY,
                boolean onScreen,
                String nameText,
                String hpText,
                boolean showHp,
                boolean isFriend,
                float health,
                float maxHealth,
                List<ItemStack> armor,
                ItemStack itemStack,
                int itemCount) {
            this.entityId = entityId;
            this.type = type;
            this.screenX = screenX;
            this.screenY = screenY;
            this.footY = footY;
            this.onScreen = onScreen;
            this.nameText = nameText;
            this.hpText = hpText;
            this.showHp = showHp;
            this.isFriend = isFriend;
            this.health = health;
            this.maxHealth = maxHealth;
            this.armor = armor;
            this.itemStack = itemStack;
            this.itemCount = itemCount;
        }
    }

    private static enum TagType {
        PLAYER,
        MOB,
        ITEM;
    }
}
