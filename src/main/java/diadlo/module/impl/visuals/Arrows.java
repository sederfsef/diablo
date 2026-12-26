package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

import diadlo.event.EventInit;
import diadlo.event.render.EventScreen;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.friends.FriendStorage;

@IModule(
        name = "Arrows",
        description = "Рисует указатели на позиции разных существ",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Arrows extends Module {
    private final MultiBooleanSetting rendering =
            new MultiBooleanSetting(
                    "Отображать",
                    new BooleanSetting("Игроков", true),
                    new BooleanSetting("Друзей", true),
                    new BooleanSetting("Голых", false),
                    new BooleanSetting("Предметы", false));
    private final HueSetting playerColor =
            new HueSetting("Цвет игроков", 0.0F, 0.0F, 1.0F)
                    .hidden(() -> !this.rendering.is("Игроков") && !this.rendering.is("Голых"));
    private final HueSetting friendColor =
            new HueSetting("Цвет друзей", 120.0F, 1.0F, 1.0F)
                    .hidden(() -> !this.rendering.is("Друзей"));
    private final HueSetting itemColor =
            new HueSetting("Цвет предметов", 0.0F, 1.0F, 1.0F)
                    .hidden(() -> !this.rendering.is("Предметы"));
    private final SliderSetting radius = new SliderSetting("Радиус", 50.0, 20.0, 250.0, 5.0);
    public final SliderSetting size = new SliderSetting("Размер", 46.0, 10.0, 150.0, 1.0);
    private final BooleanSetting onlyIfNotVisible =
            new BooleanSetting("Показывать только если не видишь", false);
    private static final Identifier TRIANGLE_TEXTURE =
            Identifier.of("diadlo", "icons/world_render/triangle.png");

    public Arrows() {
        this.addSettings(
                this.rendering,
                this.playerColor,
                this.friendColor,
                this.itemColor,
                this.radius,
                this.size);
    }

    @EventInit
    public void onRenderScreen(EventScreen event) {
        if (mc.world != null && mc.player != null && !mc.options.hudHidden) {
            Camera camera = mc.gameRenderer.getCamera();
            if (camera != null) {
                double cos = Math.cos(Math.toRadians(camera.getYaw()));
                double sin = Math.sin(Math.toRadians(camera.getYaw()));
                float centerX = event.viewportWidth() / 2.0F;
                float centerY = event.viewportHeight() / 2.0F;
                double baseRadius = this.radius.get();
                float arrowSize = this.size.get().floatValue();
                Vec3d camPos = camera.getCameraPos();
                float partialTicks = mc.getRenderTickCounter().getTickProgress(false);
                Renderer2D renderer = event.renderer();

                for (Entity entity : mc.world.getEntities()) {
                    if (this.isValidEntity(entity)) {
                        double adjustedRadius =
                                entity instanceof ItemEntity
                                        ? Math.max(baseRadius - 20.0, 0.0)
                                        : baseRadius;
                        double xOffset = centerX - adjustedRadius;
                        double yOffset = centerY - adjustedRadius;
                        double entityX = MathHelper.lerp(partialTicks, entity.lastX, entity.getX());
                        double entityZ = MathHelper.lerp(partialTicks, entity.lastZ, entity.getZ());
                        double xWay = (entityX - camPos.x) * 0.01;
                        double zWay = (entityZ - camPos.z) * 0.01;
                        double rotationY = -(zWay * cos - xWay * sin);
                        double rotationX = -(xWay * cos + zWay * sin);
                        double angle = Math.toDegrees(Math.atan2(rotationY, rotationX));
                        double x =
                                adjustedRadius * Math.cos(Math.toRadians(angle))
                                        + xOffset
                                        + adjustedRadius;
                        double y =
                                adjustedRadius * Math.sin(Math.toRadians(angle))
                                        + yOffset
                                        + adjustedRadius;
                        if (this.isValidRotation(rotationX, rotationY, adjustedRadius)) {
                            int selectedColor = this.determineEntityColor(entity);
                            renderer.pushRotationAround((float) angle, (float) x, (float) y);
                            renderer.drawImage(
                                    TRIANGLE_TEXTURE,
                                    (float) (x - arrowSize / 2.0F),
                                    (float) (y - arrowSize / 2.0F),
                                    arrowSize,
                                    arrowSize,
                                    selectedColor);
                            renderer.popRotation();
                        }
                    }
                }
            }
        }
    }

    private boolean isValidEntity(Entity entity) {
        if (entity != null && entity != mc.player && entity.isAlive()) {
            if (entity instanceof PlayerEntity player) {
                boolean isFriend = FriendStorage.isFriend(player.getName().getString());
                if (isFriend && !this.rendering.is("Друзей")) {
                    return false;
                }

                if (!isFriend && !this.rendering.is("Игроков") && !this.rendering.is("Голых")) {
                    return false;
                }

                if (!isFriend
                        && !this.rendering.is("Игроков")
                        && this.rendering.is("Голых")
                        && !this.isNaked(player)) {
                    return false;
                }
            } else {
                if (!(entity instanceof ItemEntity)) {
                    return false;
                }

                if (!this.rendering.is("Предметы")) {
                    return false;
                }
            }

            return !this.onlyIfNotVisible.get() || !this.isEntityVisible(entity);
        } else {
            return false;
        }
    }

    private boolean isNaked(PlayerEntity player) {
        for (EquipmentSlot slot :
                new EquipmentSlot[] {
                    EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
                }) {
            ItemStack armor = player.getEquippedStack(slot);
            if (!armor.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private boolean isEntityVisible(Entity entity) {
        if (mc.world != null && mc.player != null) {
            Vec3d start = mc.player.getEyePos();
            Vec3d end = entity.getEntityPos().add(0.0, entity.getHeight() / 2.0, 0.0);
            RaycastContext ctx =
                    new RaycastContext(
                            start, end, ShapeType.COLLIDER, FluidHandling.NONE, mc.player);
            HitResult result = mc.world.raycast(ctx);
            return result.getType() == Type.MISS;
        } else {
            return true;
        }
    }

    private int determineEntityColor(Entity entity) {
        if (entity instanceof PlayerEntity player) {
            boolean isFriend = FriendStorage.isFriend(player.getName().getString());
            return isFriend
                    ? this.friendColor.getRGBAWithAlpha()
                    : this.playerColor.getRGBAWithAlpha();
        } else {
            return entity instanceof ItemEntity
                    ? this.itemColor.getRGBAWithAlpha()
                    : this.playerColor.getRGBAWithAlpha();
        }
    }

    private boolean isValidRotation(double rotationX, double rotationY, double radius) {
        double mrotY = -rotationY;
        double mrotX = -rotationX;
        return MathHelper.sqrt((float) (mrotX * mrotX + mrotY * mrotY)) < radius;
    }
}
