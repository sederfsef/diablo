package diadlo.module.impl.visuals;

import com.google.gson.JsonObject;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.cosmetic.CosmeticCategory;
import diadlo.cosmetic.CosmeticItem;
import diadlo.cosmetic.CosmeticRegistry;
import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ClickSetting;
import diadlo.module.api.setting.impl.StringSetting;
import diadlo.ui.CosmeticsScreen;

import java.util.List;

@IModule(
        name = "Cosmetics",
        description = "Открывает GUI окно Cosmetics",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Cosmetics extends Module {
    private static Cosmetics instance;
    public final ClickSetting openMenu =
            new ClickSetting("Открыть меню", () -> mc.setScreen(new CosmeticsScreen()));
    public final StringSetting swordModel = new StringSetting("Меч", "none").hidden(() -> true);
    public final StringSetting maceModel = new StringSetting("Мейс", "none").hidden(() -> true);
    public final StringSetting headCosmetic =
            new StringSetting("Голова", "none").hidden(() -> true);
    public final StringSetting wingsCosmetic =
            new StringSetting("Крылья", "none").hidden(() -> true);
    public final StringSetting backCosmetic = new StringSetting("Спина", "none").hidden(() -> true);
    public final StringSetting petCosmetic =
            new StringSetting("Питомец", "none").hidden(() -> true);
    private boolean pendingApply = false;

    public Cosmetics() {
        instance = this;
        this.addSettings(
                this.openMenu,
                this.swordModel,
                this.maceModel,
                this.headCosmetic,
                this.wingsCosmetic,
                this.backCosmetic,
                this.petCosmetic);
    }

    public static Cosmetics getInstance() {
        return instance;
    }

    public void updateSettingsFromCurrent() {
        int sIdx = ItemReplacer.getSelectedSwordIndex();
        if (sIdx >= 0 && sIdx < ItemReplacer.SWORD_VARIANTS.length) {
            this.swordModel.set(ItemReplacer.SWORD_VARIANTS[sIdx].modelName);
        } else {
            this.swordModel.set("none");
        }

        int mIdx = ItemReplacer.getSelectedMaceIndex();
        if (mIdx >= 0 && mIdx < ItemReplacer.SWORD_VARIANTS.length) {
            this.maceModel.set(ItemReplacer.SWORD_VARIANTS[mIdx].modelName);
        } else {
            this.maceModel.set("none");
        }

        if (CosmeticRegistry.getInstance().isLoaded()) {
            this.saveCat(CosmeticCategory.HEAD, this.headCosmetic);
            this.saveCat(CosmeticCategory.WINGS, this.wingsCosmetic);
            this.saveCat(CosmeticCategory.BACK, this.backCosmetic);
            this.saveCat(CosmeticCategory.PETS, this.petCosmetic);
        }
    }

    private void saveCat(CosmeticCategory cat, StringSetting setting) {
        CosmeticItem item = CosmeticRegistry.getInstance().getSelected(cat);
        if (item != null) {
            setting.set(item.getId());
        } else {
            setting.set("none");
        }
    }

    public void applySavedCosmetics() {
        String swordId = this.swordModel.get();
        if (swordId != null && !swordId.equals("none")) {
            for (int i = 0; i < ItemReplacer.SWORD_VARIANTS.length; i++) {
                if (ItemReplacer.SWORD_VARIANTS[i].modelName.equalsIgnoreCase(swordId)) {
                    ItemReplacer.setSelectedSwordIndex(i);
                    break;
                }
            }
        }

        String maceId = this.maceModel.get();
        if (maceId != null && !maceId.equals("none")) {
            for (int ix = 0; ix < ItemReplacer.SWORD_VARIANTS.length; ix++) {
                if (ItemReplacer.SWORD_VARIANTS[ix].modelName.equalsIgnoreCase(maceId)) {
                    ItemReplacer.setSelectedMaceIndex(ix);
                    break;
                }
            }
        }

        if (!CosmeticRegistry.getInstance().isLoaded()) {
            this.pendingApply = true;
        } else {
            this.pendingApply = false;
            this.applyCat(CosmeticCategory.HEAD, this.headCosmetic);
            this.applyCat(CosmeticCategory.WINGS, this.wingsCosmetic);
            this.applyCat(CosmeticCategory.BACK, this.backCosmetic);
            this.applyCat(CosmeticCategory.PETS, this.petCosmetic);
        }
    }

    private void applyCat(CosmeticCategory cat, StringSetting setting) {
        String id = setting.get();
        if (id != null && !id.equals("none")) {
            List<CosmeticItem> list = CosmeticRegistry.getInstance().getByCategory(cat);

            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getId().equalsIgnoreCase(id)) {
                    CosmeticRegistry.getInstance().setSelected(cat, i);
                    return;
                }
            }

            CosmeticRegistry.getInstance().setSelected(cat, -1);
        } else {
            CosmeticRegistry.getInstance().setSelected(cat, -1);
        }
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (this.pendingApply && CosmeticRegistry.getInstance().isLoaded()) {
            this.applySavedCosmetics();
        }
    }

    @Override
    public JsonObject save() {
        this.updateSettingsFromCurrent();
        return super.save();
    }

    @Override
    public void load(JsonObject object) {
        super.load(object);
        this.applySavedCosmetics();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.applySavedCosmetics();
    }
}
