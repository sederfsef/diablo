package diadlo.cosmetic.pulse.render;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;

import diadlo.cosmetic.pulse.geckolib.GeckolibCosmeticRenderer;
import diadlo.cosmetic.pulse.model.ModelPosition;
import diadlo.cosmetic.pulse.model.PulseCosmeticModel;

public class PulseCosmeticRenderer {
    private static PulseCosmeticRenderer instance;
    private final RenderStack stack = new RenderStack();
    private final GeckolibCosmeticRenderer geckolibRenderer =
            GeckolibCosmeticRenderer.getInstance();

    public static PulseCosmeticRenderer getInstance() {
        if (instance == null) {
            instance = new PulseCosmeticRenderer();
        }

        return instance;
    }

    public void renderCosmetic(
            PulseCosmeticModel cosmetic,
            MatrixStack matrices,
            VertexConsumer vertexConsumer,
            int light,
            PlayerEntityModel playerModel) {
        this.renderCosmetic(cosmetic, matrices, vertexConsumer, light, 0, playerModel);
    }

    public void renderCosmetic(
            PulseCosmeticModel cosmetic,
            MatrixStack matrices,
            VertexConsumer vertexConsumer,
            int light,
            int overlay,
            PlayerEntityModel playerModel) {
        if (cosmetic != null && vertexConsumer != null) {
            this.stack.update(matrices);
            this.stack.push();
            float yOffset = this.transformToPosition(cosmetic, playerModel);
            this.stack.rotateZDegrees(180.0F);
            this.stack.translate(cosmetic.getX(), cosmetic.getY() + yOffset, cosmetic.getZ());
            this.stack.rotateYDegrees(cosmetic.getYaw());
            this.stack.rotateXDegrees(cosmetic.getPitch());
            this.stack.rotateZDegrees(cosmetic.getRoll());
            this.stack.scale(cosmetic.getScale(), cosmetic.getScale(), cosmetic.getScale());
            this.geckolibRenderer.renderCosmetic(
                    cosmetic, matrices, vertexConsumer, light, overlay);
            this.stack.pop();
        }
    }

    private float transformToPosition(PulseCosmeticModel cosmetic, PlayerEntityModel playerModel) {
        float yOffset = 0.0F;
        ModelPosition pos = cosmetic.getPosition();
        if (playerModel == null) {
            return yOffset;
        } else {
            switch (pos) {
                case HEAD:
                    this.transformToModelPart(playerModel.head);
                    yOffset = 0.0F;
                    break;
                case ABOVE_HEAD:
                    this.transformToModelPart(playerModel.head);
                    yOffset = 0.25F;
                    break;
                case BODY:
                    this.transformToModelPart(playerModel.body);
                    yOffset = -0.3F;
                    break;
                case RIGHT_ARM:
                    this.transformToModelPart(playerModel.rightArm);
                    yOffset = -0.25F;
                    break;
                case LEFT_ARM:
                    this.transformToModelPart(playerModel.leftArm);
                    yOffset = -0.25F;
                    break;
                case RIGHT_LEG:
                    this.transformToModelPart(playerModel.rightLeg);
                    yOffset = -0.35F;
                    break;
                case LEFT_LEG:
                    this.transformToModelPart(playerModel.leftLeg);
                    yOffset = -0.35F;
                case FREE:
            }

            return yOffset;
        }
    }

    private void transformToModelPart(ModelPart part) {
        if (part != null) {
            part.applyTransform(this.stack.get());
        }
    }
}
