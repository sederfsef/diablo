package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;

@IModule(
        name = "Item Physic",
        description = "Придает предметам физику",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ItemPhysic extends Module {}
