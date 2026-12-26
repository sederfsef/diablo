package diadlo.module.impl.visuals;

import net.minecraft.client.gui.screen.ChatScreen;

import org.lwjgl.glfw.GLFW;

import diadlo.event.EventInit;
import diadlo.event.render.EventScreen;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.managers.impl.dragmanager.DraggingManager;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ClickSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.ui.Interface.elements.impl.FuntimeEventsRender;
import diadlo.ui.Interface.elements.impl.ArmorRender;
import diadlo.ui.Interface.elements.impl.CooldownsRender;
import diadlo.ui.Interface.elements.impl.EnemyCooldownsRender;
import diadlo.ui.Interface.elements.impl.InventoryRender;
import diadlo.ui.Interface.elements.impl.ItemBindsRender;
import diadlo.ui.Interface.elements.impl.KeybindsRender;
import diadlo.ui.Interface.elements.impl.ModuleListRender;
import diadlo.ui.Interface.elements.impl.NotificationRender;
import diadlo.ui.Interface.elements.impl.PotionsRender;
import diadlo.ui.Interface.elements.impl.StaffListRender;
import diadlo.ui.Interface.elements.impl.TargetHudRender;
import diadlo.ui.Interface.elements.impl.WatermarkRender;
import diadlo.utils.render.RenderUtil;

import java.awt.Color;

@IModule(
        name = "Interface",
        description = "Визуальный интерфейс клиента",
        category = Category.VISUALS,
        bind = 0)
public class Interface extends Module {
    public static final HueSetting themeColor = new HueSetting("Цвет темы", 33.0F);
    public static final BooleanSetting interfaceInThemeColor =
            new BooleanSetting("Интерфейс в цвет темы", true);
    public static MultiBooleanSetting elements =
            new MultiBooleanSetting(
                    "Выбор",
                    new BooleanSetting("Watermark", true),
                    new BooleanSetting("Armor", true),
                    new BooleanSetting("TargetHud", true),
                    new BooleanSetting("Staffs", true),
                    new BooleanSetting("Notify", true),
                    new BooleanSetting("Cooldowns", true),
                    new BooleanSetting("Potions", true),
                    new BooleanSetting("Keybinds", true),
                    new BooleanSetting("Inventory", true),
                    new BooleanSetting("Serverbinds", true),
                    new BooleanSetting("Target", true),
                    new BooleanSetting("ArrayList", true));
    FuntimeEventsRender funtimeEventsRender;
    TargetHudRender targetHudRender;
    WatermarkRender watermarkRender;
    KeybindsRender keybindsRender;
    ArmorRender armorRender;
    NotificationRender notificationRender;
    PotionsRender potionsRender;
    CooldownsRender cooldownsRender;
    StaffListRender staffListRender;
    InventoryRender inventoryRender;
    ItemBindsRender itemBindsRender;
    EnemyCooldownsRender enemyCooldownsRender;
    ModuleListRender moduleListRender;

    @EventInit
    private void onRender(EventScreen e) {
        if (mc.getWindow() == null || !mc.isWindowFocused()
                || mc.getWindow().getWidth() <= 1 || mc.getWindow().getHeight() <= 1) {
            Dragging.stopAllDragging();
            DraggingManager.updateMouseState(mc);
            return;
        }
        if (!Hud.visible()) { Dragging.stopAllDragging(); return; }
        if (!(mc.currentScreen instanceof ChatScreen)) Dragging.stopAllDragging();
        if (mc.getDebugHud() == null || !mc.getDebugHud().shouldShowDebugHud()) {
            RenderUtil.setCurrentDrawContext(e.drawContext());
            if (mc.currentScreen instanceof ChatScreen && mc.getWindow() != null) {
                float mouseX =
                        (float)
                                (mc.mouse.getX()
                                        * mc.getWindow().getScaledWidth()
                                        / mc.getWindow().getWidth());
                float mouseY =
                        (float)
                                (mc.mouse.getY()
                                        * mc.getWindow().getScaledHeight()
                                        / mc.getWindow().getHeight());
                Dragging dragging = Dragging.getCurrentlyDragging();
                if (dragging != null) {
                    long window = mc.getWindow().getHandle();
                    if (window != 0L && GLFW.glfwGetMouseButton(window, 0) != 1) {
                        dragging.stopDragging();
                        DraggingManager.getInstance().save();
                    } else {
                        dragging.updatePosition(mouseX, mouseY);
                    }
                }
            }

            for (Dragging draggable : DraggingManager.getInstance().getRenderOrder()) {
                String name = draggable.getName();
                if (elements.is(name)) {
                    float hudScale = draggable.getHudScale();
                    float anchorX = draggable.getX(), anchorY = draggable.getY();
                    var matrices = e.drawContext().getMatrices();
                    matrices.pushMatrix();
                    matrices.translate(anchorX, anchorY);
                    matrices.scale(hudScale, hudScale);
                    matrices.translate(-anchorX, -anchorY);
                    RenderUtil.scaleStart(anchorX, anchorY, hudScale);
                    Hud.setRendering(true);
                    try {
                    switch (name) {
                        case "FuntimeEvents":
                            this.funtimeEventsRender.render(e);
                            break;
                        case "TargetHud":
                            this.targetHudRender.render(e);
                            break;
                        case "Keybinds":
                            this.keybindsRender.render(e);
                            break;
                        case "Potions":
                            this.potionsRender.render(e);
                            break;
                        case "Cooldowns":
                            this.cooldownsRender.render(e);
                            break;
                        case "Staffs":
                            this.staffListRender.render(e);
                            break;
                        case "Inventory":
                            this.inventoryRender.render(e);
                            break;
                        case "Serverbinds":
                            this.itemBindsRender.render(e);
                            break;
                        case "Target":
                            this.enemyCooldownsRender.render(e);
                            break;
                        case "ArrayList":
                            this.moduleListRender.render(e);
                            break;
                        case "Armor":
                            this.armorRender.render(e);
                    }
                    } finally {
                        Hud.setRendering(false);
                        RenderUtil.scaleEnd();
                        matrices.popMatrix();
                    }
                }
            }

            if (elements.is("Notify")) {
                float sw = mc.getWindow().getScaledWidth() / 2.0F;
                float sh = mc.getWindow().getScaledHeight() / 2.0F + 13.0F;
                float size = Hud.elementScale("Notify");
                var matrices = e.drawContext().getMatrices();
                matrices.pushMatrix();
                matrices.translate(sw, sh); matrices.scale(size, size); matrices.translate(-sw, -sh);
                RenderUtil.scaleStart(sw, sh, size);
                Hud.setRendering(true);
                try { this.notificationRender.render(e); }
                finally { Hud.setRendering(false); RenderUtil.scaleEnd(); matrices.popMatrix(); }
            }

            if (mc.currentScreen instanceof ChatScreen) {
                DraggingManager.updateMouseState(mc);
                float mouseX =
                        (float)
                                (mc.mouse.getX()
                                        * mc.getWindow().getScaledWidth()
                                        / mc.getWindow().getWidth());
                float mouseY =
                        (float)
                                (mc.mouse.getY()
                                        * mc.getWindow().getScaledHeight()
                                        / mc.getWindow().getHeight());
                Dragging openSettingsDrag = null;

                for (Dragging dragging : DraggingManager.getInstance().getRenderOrder()) {
                    if (dragging != null && dragging.isVisible()) {
                        dragging.renderOverlay(e.drawContext().getMatrices(), mouseX, mouseY);
                        if (dragging.isSettingsVisible()) {
                            openSettingsDrag = dragging;
                        }
                    }
                }

                if (openSettingsDrag != null) {
                    openSettingsDrag.renderSettingsWindowTop(
                            e.drawContext().getMatrices(), mouseX, mouseY);
                }
            }
        }
    }

    public Interface() {
        this.defaultEnabled = true;
        this.enable = true;
        float screenW = mc.getWindow() != null ? mc.getWindow().getScaledWidth() : 960.0F;
        float screenH = mc.getWindow() != null ? mc.getWindow().getScaledHeight() : 540.0F;
        Dragging targetHudDrug = new Dragging("TargetHud", 4.0F, 100.0F, elements);
        Dragging watermarkDrag = new Dragging("Watermark", 4.0F, 4.0F, elements);
        Dragging keybinds = new Dragging("Keybinds", 297.0F, 100.0F, elements);
        Dragging potions = new Dragging("Potions", 357.0F, 100.0F, elements);
        Dragging staff = new Dragging("Staffs", 447.0F, 100.0F, elements);
        Dragging cooldowns = new Dragging("Cooldowns", 217.0F, 85.0F, elements);
        Dragging notification =
                new Dragging(
                        "Notify", screenW / 2.0F, screenH / 2.0F + 21.0F, elements, true);
        Dragging armor =
                new Dragging("Armor", screenW / 2.0F + 9.5F, screenH - 63.0F, elements, true);
        this.funtimeEventsRender = new FuntimeEventsRender(new Dragging("FuntimeEvents", 10.0F, 160.0F, elements));
        this.targetHudRender = new TargetHudRender(targetHudDrug);
        this.watermarkRender = new WatermarkRender(watermarkDrag);
        this.keybindsRender = new KeybindsRender(keybinds);
        this.armorRender = new ArmorRender(armor);
        this.notificationRender = new NotificationRender(notification);
        this.potionsRender = new PotionsRender(potions);
        this.cooldownsRender = new CooldownsRender(cooldowns);
        this.staffListRender = new StaffListRender(staff);
        Dragging inventory = new Dragging("Inventory", 4.0F, 250.0F, elements);
        Dragging itemBinds = new Dragging("Serverbinds", 4.0F, 300.0F, elements);
        Dragging enemyCooldowns = new Dragging("Target", 4.0F, 400.0F, elements);
        this.inventoryRender = new InventoryRender(inventory);
        this.itemBindsRender = new ItemBindsRender(itemBinds);
        this.enemyCooldownsRender = new EnemyCooldownsRender(enemyCooldowns);
        Dragging moduleList = new Dragging("ArrayList", screenW - 80.0F, 4.0F, elements);
        this.moduleListRender = new ModuleListRender(moduleList);
        watermarkDrag.addSettings(
                WatermarkRender.position,
                WatermarkRender.clientname,
                WatermarkRender.username,
                WatermarkRender.ping,
                WatermarkRender.fps,
                WatermarkRender.tps,
                WatermarkRender.time,
                WatermarkRender.coords,
                WatermarkRender.bps,
                WatermarkRender.alphabg,
                WatermarkRender.glow,
                WatermarkRender.blur);
        armor.addSettings(ArmorRender.glow, ArmorRender.blur);
        inventory.addSettings(
                InventoryRender.showCount,
                InventoryRender.hideTitle,
                InventoryRender.alphabg,
                InventoryRender.glow,
                InventoryRender.blur);
        itemBinds.addSettings(
                ItemBindsRender.showCount,
                ItemBindsRender.alphabg,
                ItemBindsRender.glow,
                ItemBindsRender.blur);
        enemyCooldowns.addSettings(
                EnemyCooldownsRender.alphabg, EnemyCooldownsRender.glow, EnemyCooldownsRender.blur);
        keybinds.addSettings(KeybindsRender.alphabg, KeybindsRender.glow, KeybindsRender.blur);
        cooldowns.addSettings(CooldownsRender.alphabg, CooldownsRender.glow, CooldownsRender.blur);
        staff.addSettings(
                StaffListRender.skins,
                StaffListRender.alphabg,
                StaffListRender.glow,
                StaffListRender.blur);
        potions.addSettings(
                PotionsRender.badeffects,
                PotionsRender.alphabg,
                PotionsRender.glow,
                PotionsRender.blur);
        notification.addSettings(
                NotificationRender.shield,
                NotificationRender.spec,
                NotificationRender.warps,
                NotificationRender.module,
                NotificationRender.lowstrength,
                NotificationRender.effects,
                NotificationRender.alphabg,
                NotificationRender.glow,
                NotificationRender.blur);
        targetHudDrug.addSettings(
                TargetHudRender.hudStyle,
                TargetHudRender.hpbar,
                TargetHudRender.goldhealth,
                TargetHudRender.ontarget,
                TargetHudRender.armor,
                TargetHudRender.alphabg,
                TargetHudRender.showOutcome,
                TargetHudRender.glow,
                TargetHudRender.blur);
        moduleList.addSettings(
                ModuleListRender.colorMode,
                ModuleListRender.gradientMode,
                ModuleListRender.catCombat,
                ModuleListRender.catMovement,
                ModuleListRender.catVisuals,
                ModuleListRender.catPlayer,
                ModuleListRender.catMisc,
                ModuleListRender.alphabg,
                ModuleListRender.glow,
                ModuleListRender.blur);
        this.addSettings(elements, themeColor);
        DraggingManager.getInstance().load();
    }

    static {
        themeColor.setColor(new Color(168, 249, 156));
    }
}
