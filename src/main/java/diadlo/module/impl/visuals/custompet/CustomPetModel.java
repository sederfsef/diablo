package diadlo.module.impl.visuals.custompet;

import net.minecraft.util.Identifier;

import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class CustomPetModel extends GeoModel<CustomPetEntity> {
    private static final Identifier MODEL = Identifier.of("diadlo", "custom_pet");
    private static final Identifier ANIMATIONS = Identifier.of("diadlo", "custom_pet");
    private static final Identifier TEXTURE =
            Identifier.of("diadlo", "textures/entity/custom_pet.png");

    public Identifier getModelResource(GeoRenderState renderState) {
        return MODEL;
    }

    public Identifier getTextureResource(GeoRenderState renderState) {
        return TEXTURE;
    }

    public Identifier getAnimationResource(CustomPetEntity animatable) {
        return ANIMATIONS;
    }
}
