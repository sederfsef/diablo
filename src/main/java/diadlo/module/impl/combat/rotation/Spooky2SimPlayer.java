package diadlo.module.impl.combat.rotation;

import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.PowderSnowBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

import diadlo.mixin.LivingEntityAccessor;
import diadlo.utils.other.IMinecraft;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;

@Environment(EnvType.CLIENT)
public class Spooky2SimPlayer {
    private static final double STEP_HEIGHT = 0.5;
    public final PlayerEntity player;
    public final Spooky2SimInput input;
    public Vec3d pos;
    public Vec3d velocity;
    public Box boundingBox;
    public float yaw;
    public float pitch;
    public boolean sprinting;
    public float fallDistance;
    public int jumpingCooldown;
    public boolean isJumping;
    public boolean isFallFlying;
    public boolean onGround;
    public boolean horizontalCollision;
    public boolean verticalCollision;
    public boolean touchingWater;
    public boolean isSwimming;
    public boolean submergedInWater;
    private boolean inLavaInitial;
    private final Object2DoubleMap<TagKey<Fluid>> fluidHeight;
    private final HashSet<TagKey<Fluid>> submergedFluidTag;
    private int simulatedTicks = 0;
    private boolean clipLedged = false;

    public Spooky2SimPlayer(
            PlayerEntity player,
            Spooky2SimInput input,
            Vec3d pos,
            Vec3d velocity,
            Box boundingBox,
            float yaw,
            float pitch,
            boolean sprinting,
            float fallDistance,
            int jumpingCooldown,
            boolean isJumping,
            boolean isFallFlying,
            boolean onGround,
            boolean horizontalCollision,
            boolean verticalCollision,
            boolean touchingWater,
            boolean isSwimming,
            boolean submergedInWater,
            boolean inLavaInitial,
            Object2DoubleMap<TagKey<Fluid>> fluidHeight,
            HashSet<TagKey<Fluid>> submergedFluidTag) {
        this.player = player;
        this.input = input;
        this.pos = pos;
        this.velocity = velocity;
        this.boundingBox = boundingBox;
        this.yaw = yaw;
        this.pitch = pitch;
        this.sprinting = sprinting;
        this.fallDistance = fallDistance;
        this.jumpingCooldown = jumpingCooldown;
        this.isJumping = isJumping;
        this.isFallFlying = isFallFlying;
        this.onGround = onGround;
        this.horizontalCollision = horizontalCollision;
        this.verticalCollision = verticalCollision;
        this.touchingWater = touchingWater;
        this.isSwimming = isSwimming;
        this.submergedInWater = submergedInWater;
        this.inLavaInitial = inLavaInitial;
        this.fluidHeight = fluidHeight;
        this.submergedFluidTag = submergedFluidTag;
    }

    public static Spooky2SimPlayer simulateLocalPlayer(int ticks) {
        Spooky2SimPlayer simulated = fromClientPlayer(Spooky2SimInput.fromClientPlayer());

        for (int i = 0; i < ticks; i++) {
            simulated.tick();
        }

        return simulated;
    }

    public static Spooky2SimPlayer fromClientPlayer(Spooky2SimInput input) {
        PlayerEntity player = IMinecraft.mc.player;
        int jumpCd = 0;
        boolean jumping = input.jumping;

        try {
            jumpCd = ((LivingEntityAccessor) player).getJumpingCooldown();
        } catch (Throwable var5) {
        }

        return new Spooky2SimPlayer(
                player,
                input,
                new Vec3d(player.getX(), player.getY(), player.getZ()),
                player.getVelocity(),
                player.getBoundingBox(),
                player.getYaw(),
                player.getPitch(),
                player.isSprinting(),
                (float) player.fallDistance,
                jumpCd,
                jumping,
                player.isGliding(),
                player.isOnGround(),
                player.horizontalCollision,
                player.verticalCollision,
                player.isTouchingWater(),
                player.isSwimming(),
                player.isSubmergedInWater(),
                player.isInLava(),
                new Object2DoubleArrayMap(),
                new HashSet<>());
    }

    public Vec3d pos() {
        return this.pos;
    }

    public void tick() {
        this.simulatedTicks++;
        this.clipLedged = false;
        if (!(this.pos.y <= -70.0)) {
            this.input.update();
            this.checkWaterState();
            this.updateSubmergedInWaterState();
            this.updateSwimming();
            if (this.jumpingCooldown > 0) {
                this.jumpingCooldown--;
            }

            this.isJumping = this.input.jumping;
            double newX = this.velocity.x;
            double newY = this.velocity.y;
            double newZ = this.velocity.z;
            if (Math.abs(this.velocity.x) < 0.003) {
                newX = 0.0;
            }

            if (Math.abs(this.velocity.y) < 0.003) {
                newY = 0.0;
            }

            if (Math.abs(this.velocity.z) < 0.003) {
                newZ = 0.0;
            }

            if (this.onGround) {
                this.isFallFlying = false;
            }

            this.velocity = new Vec3d(newX, newY, newZ);
            if (this.isJumping) {
                double fluidLevel =
                        this.isInLava()
                                ? this.getFluidHeight(FluidTags.LAVA)
                                : this.getFluidHeight(FluidTags.WATER);
                boolean inWater = this.isTouchingWater() && fluidLevel > 0.0;
                double swimHeight = this.getSwimHeight();
                if (!inWater || this.onGround && !(fluidLevel > swimHeight)) {
                    if (!this.isInLava() || this.onGround && !(fluidLevel > swimHeight)) {
                        if ((this.onGround || inWater && fluidLevel <= swimHeight)
                                && this.jumpingCooldown == 0) {
                            this.jump();
                        }
                    } else {
                        this.swimUpward(FluidTags.LAVA);
                    }
                } else {
                    this.swimUpward(FluidTags.WATER);
                }
            }

            float sidewaysSpeed = this.input.movementSideways * 0.98F;
            float forwardSpeed = this.input.movementForward * 0.98F;
            float upwardsSpeed = 0.0F;
            if (this.hasStatusEffect(StatusEffects.SLOW_FALLING)
                    || this.hasStatusEffect(StatusEffects.LEVITATION)) {
                this.onLanding();
            }

            this.travel(new Vec3d(sidewaysSpeed, upwardsSpeed, forwardSpeed));
        }
    }

    private void travel(Vec3d movementInput) {
        if (this.isSwimming && !this.player.hasVehicle()) {
            double rotY = this.getRotationVector().y;
            double swimAdjust = rotY < -0.2 ? 0.085 : 0.06;
            BlockPos posAbove =
                    new BlockPos(
                            MathHelper.floor(this.pos.x),
                            MathHelper.floor(this.pos.y + 1.0 - 0.1),
                            MathHelper.floor(this.pos.z));
            if (rotY <= 0.0
                    || this.input.jumping
                    || !IMinecraft.mc.world.getBlockState(posAbove).getFluidState().isEmpty()) {
                this.velocity = this.velocity.add(0.0, (rotY - this.velocity.y) * swimAdjust, 0.0);
            }
        }

        double beforeTravelVelocityY = this.velocity.y;
        double gravity = 0.08;
        boolean falling = this.velocity.y <= 0.0;
        if (this.velocity.y <= 0.0 && this.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
            gravity = 0.01;
            this.onLanding();
        }

        if (this.isTouchingWater() && this.player.shouldSwimInFluids()) {
            double startY = this.pos.y;
            float waterDrag = this.isSprinting() ? 0.9F : 0.8F;
            float speed = 0.02F;
            float waterEfficiency =
                    (float)
                            this.player.getAttributeValue(
                                    EntityAttributes.WATER_MOVEMENT_EFFICIENCY);
            if (!this.onGround) {
                waterEfficiency *= 0.5F;
            }

            if (waterEfficiency > 0.0F) {
                waterDrag += (0.54600006F - waterDrag) * waterEfficiency / 3.0F;
                speed += (this.getMovementSpeed() - speed) * waterEfficiency / 3.0F;
            }

            if (this.hasStatusEffect(StatusEffects.DOLPHINS_GRACE)) {
                waterDrag = 0.96F;
            }

            this.updateVelocity(speed, movementInput);
            this.move(this.velocity);
            Vec3d tempVel = this.velocity;
            if (this.horizontalCollision && this.isClimbing()) {
                tempVel = new Vec3d(tempVel.x, 0.2, tempVel.z);
            }

            this.velocity = tempVel.multiply(waterDrag, 0.8, waterDrag);
            Vec3d adjusted = this.applyFluidMovingSpeed(gravity, falling, this.velocity);
            this.velocity = adjusted;
            if (this.horizontalCollision
                    && this.doesNotCollide(
                            adjusted.x, adjusted.y + 0.6 - this.pos.y + startY, adjusted.z)) {
                this.velocity = new Vec3d(adjusted.x, 0.3, adjusted.z);
            }
        } else if (this.isInLava() && this.player.shouldSwimInFluids()) {
            this.travelInLava(movementInput, gravity, falling);
        } else if (this.isFallFlying) {
            this.travelFallFlying(gravity);
        } else {
            this.travelNormal(movementInput, gravity, falling, beforeTravelVelocityY);
        }
    }

    private void travelInLava(Vec3d movementInput, double gravity, boolean falling) {
        double startY = this.pos.y;
        this.updateVelocity(0.02F, movementInput);
        this.move(this.velocity);
        if (this.getFluidHeight(FluidTags.LAVA) <= this.getSwimHeight()) {
            this.velocity = this.velocity.multiply(0.5, 0.8, 0.5);
            this.velocity = this.applyFluidMovingSpeed(gravity, falling, this.velocity);
        } else {
            this.velocity = this.velocity.multiply(0.5);
        }

        if (!this.player.hasNoGravity()) {
            this.velocity = this.velocity.add(0.0, -gravity / 4.0, 0.0);
        }

        if (this.horizontalCollision
                && this.doesNotCollide(
                        this.velocity.x,
                        this.velocity.y + 0.6 - this.pos.y + startY,
                        this.velocity.z)) {
            this.velocity = new Vec3d(this.velocity.x, 0.3, this.velocity.z);
        }
    }

    private void travelFallFlying(double gravity) {
        Vec3d vel = this.velocity;
        if (vel.y > -0.5) {
            this.fallDistance = 1.0F;
        }

        Vec3d rotationVec = this.getRotationVector();
        float pitchRad = this.pitch * (float) (Math.PI / 180.0);
        double horizontalLook =
                Math.sqrt(rotationVec.x * rotationVec.x + rotationVec.z * rotationVec.z);
        double horizontalSpeed = this.velocity.horizontalLength();
        double rotationLen = rotationVec.length();
        float cosPitch = MathHelper.cos(pitchRad);
        cosPitch = (float) (cosPitch * (cosPitch * Math.min(1.0, rotationLen / 0.4)));
        vel = this.velocity.add(0.0, gravity * (-1.0 + cosPitch * 0.75), 0.0);
        if (vel.y < 0.0 && horizontalLook > 0.0) {
            double pull = vel.y * -0.1 * cosPitch;
            vel =
                    vel.add(
                            rotationVec.x * pull / horizontalLook,
                            pull,
                            rotationVec.z * pull / horizontalLook);
        }

        if (pitchRad < 0.0F && horizontalLook > 0.0) {
            double riseAdjust = horizontalSpeed * -MathHelper.sin(pitchRad) * 0.04;
            vel =
                    vel.add(
                            -rotationVec.x * riseAdjust / horizontalLook,
                            riseAdjust * 3.2,
                            -rotationVec.z * riseAdjust / horizontalLook);
        }

        if (horizontalLook > 0.0) {
            vel =
                    vel.add(
                            (rotationVec.x / horizontalLook * horizontalSpeed - vel.x) * 0.1,
                            0.0,
                            (rotationVec.z / horizontalLook * horizontalSpeed - vel.z) * 0.1);
        }

        this.velocity = vel.multiply(0.99, 0.98, 0.99);
        this.move(this.velocity);
    }

    private void travelNormal(
            Vec3d movementInput, double gravity, boolean falling, double beforeTravelVelocityY) {
        BlockPos blockPos = this.getVelocityAffectingPos();
        float slipperiness =
                IMinecraft.mc.world.getBlockState(blockPos).getBlock().getSlipperiness();
        float friction = this.onGround ? slipperiness * 0.91F : 0.91F;
        Vec3d afterInput = this.applyMovementInput(movementInput, slipperiness);
        double newY = afterInput.y;
        if (this.hasStatusEffect(StatusEffects.LEVITATION)) {
            StatusEffectInstance levitation = this.getStatusEffect(StatusEffects.LEVITATION);
            if (levitation != null) {
                newY += (0.05 * (levitation.getAmplifier() + 1) - afterInput.y) * 0.2;
            }
        } else if (IMinecraft.mc.world.isClient() && !IMinecraft.mc.world.isChunkLoaded(blockPos)) {
            newY = this.pos.y > IMinecraft.mc.world.getBottomY() ? -0.1 : 0.0;
        } else if (!this.player.hasNoGravity()) {
            newY -= gravity;
        }

        this.velocity = new Vec3d(afterInput.x * friction, newY * 0.98F, afterInput.z * friction);
        if (this.player.getAbilities().flying && !this.player.hasVehicle()) {
            this.velocity =
                    new Vec3d(this.velocity.x, beforeTravelVelocityY * 0.6, this.velocity.z);
            this.onLanding();
        }
    }

    private Vec3d applyMovementInput(Vec3d movementInput, float slipperiness) {
        this.updateVelocity(this.getMovementSpeed(slipperiness), movementInput);
        this.velocity = this.applyClimbingSpeed(this.velocity);
        this.move(this.velocity);
        Vec3d result = this.velocity;
        BlockPos posBlock = this.posToBlockPos(this.pos);
        BlockState state = this.getState(posBlock);
        if ((this.horizontalCollision || this.isJumping)
                && (this.isClimbing()
                        || state != null
                                && state.isOf(Blocks.POWDER_SNOW)
                                && PowderSnowBlock.canWalkOnPowderSnow(this.player))) {
            result = new Vec3d(result.x, 0.2, result.z);
        }

        return result;
    }

    private Vec3d applyFluidMovingSpeed(double gravity, boolean falling, Vec3d motion) {
        if (!this.player.hasNoGravity() && !this.sprinting) {
            double y;
            if (falling
                    && Math.abs(motion.y - 0.005) >= 0.003
                    && Math.abs(motion.y - gravity / 16.0) < 0.003) {
                y = -0.005;
            } else {
                y = motion.y - gravity / 16.0;
            }

            return new Vec3d(motion.x, y, motion.z);
        } else {
            return motion;
        }
    }

    private void updateVelocity(float speed, Vec3d movementInput) {
        Vec3d delta = movementInputToVelocity(movementInput, speed, this.yaw);
        this.velocity = this.velocity.add(delta);
    }

    private static Vec3d movementInputToVelocity(Vec3d movementInput, float speed, float yaw) {
        double lenSqr = movementInput.lengthSquared();
        if (lenSqr < 1.0E-7) {
            return Vec3d.ZERO;
        } else {
            Vec3d normalized =
                    (lenSqr > 1.0 ? movementInput.normalize() : movementInput).multiply(speed);
            float sin = MathHelper.sin(yaw * (float) (Math.PI / 180.0));
            float cos = MathHelper.cos(yaw * (float) (Math.PI / 180.0));
            return new Vec3d(
                    normalized.x * cos - normalized.z * sin,
                    normalized.y,
                    normalized.z * cos + normalized.x * sin);
        }
    }

    private float getMovementSpeed(float slipperiness) {
        return this.onGround
                ? this.getMovementSpeed()
                        * (0.21600002F / (slipperiness * slipperiness * slipperiness))
                : this.getAirStrafingSpeed();
    }

    private float getAirStrafingSpeed() {
        float airSpeed = 0.02F;
        return this.input.sprinting ? airSpeed + 0.006F : airSpeed;
    }

    private float getMovementSpeed() {
        return 0.1F;
    }

    private void move(Vec3d movement) {
        Vec3d adjustedSneak = this.adjustMovementForSneaking(movement);
        Vec3d adjusted = this.adjustMovementForCollisions(adjustedSneak);
        if (adjusted.lengthSquared() > 1.0E-7) {
            this.pos = this.pos.add(adjusted);
            this.boundingBox = this.player.getDimensions(this.player.getPose()).getBoxAt(this.pos);
        }

        boolean xCollision = !MathHelper.approximatelyEquals(movement.x, adjusted.x);
        boolean zCollision = !MathHelper.approximatelyEquals(movement.z, adjusted.z);
        this.horizontalCollision = xCollision || zCollision;
        this.verticalCollision = movement.y != adjusted.y;
        this.onGround = this.verticalCollision && movement.y < 0.0;
        if (!this.isTouchingWater()) {
            this.checkWaterState();
        }

        if (this.onGround) {
            this.onLanding();
        } else if (movement.y < 0.0) {
            this.fallDistance = this.fallDistance - (float) movement.y;
        }

        Vec3d currentVel = this.velocity;
        if (this.horizontalCollision || this.verticalCollision) {
            this.velocity =
                    new Vec3d(
                            xCollision ? 0.0 : currentVel.x,
                            this.onGround ? 0.0 : currentVel.y,
                            zCollision ? 0.0 : currentVel.z);
        }
    }

    private Vec3d adjustMovementForCollisions(Vec3d movement) {
        Box box = new Box(-0.3, 0.0, -0.3, 0.3, 1.8, 0.3).offset(this.pos);
        List<VoxelShape> collisionShapes = Collections.emptyList();
        Vec3d adjusted;
        if (movement.lengthSquared() == 0.0) {
            adjusted = movement;
        } else {
            adjusted =
                    Entity.adjustMovementForCollisions(
                            this.player, movement, box, IMinecraft.mc.world, collisionShapes);
        }

        boolean xCollide = movement.x != adjusted.x;
        boolean yCollide = movement.y != adjusted.y;
        boolean zCollide = movement.z != adjusted.z;
        boolean stepPossible = this.onGround || yCollide && movement.y < 0.0;
        if (this.player.getStepHeight() > 0.0F && stepPossible && (xCollide || zCollide)) {
            Vec3d stepAdjust =
                    Entity.adjustMovementForCollisions(
                            this.player,
                            new Vec3d(movement.x, this.player.getStepHeight(), movement.z),
                            box,
                            IMinecraft.mc.world,
                            collisionShapes);
            Vec3d stepOffset =
                    Entity.adjustMovementForCollisions(
                            this.player,
                            new Vec3d(0.0, this.player.getStepHeight(), 0.0),
                            box.stretch(movement.x, 0.0, movement.z),
                            IMinecraft.mc.world,
                            collisionShapes);
            Vec3d combined =
                    Entity.adjustMovementForCollisions(
                                    this.player,
                                    new Vec3d(movement.x, 0.0, movement.z),
                                    box.offset(stepOffset),
                                    IMinecraft.mc.world,
                                    collisionShapes)
                            .add(stepOffset);
            if (stepOffset.y < this.player.getStepHeight()
                    && combined.horizontalLengthSquared() > stepAdjust.horizontalLengthSquared()) {
                stepAdjust = combined;
            }

            if (stepAdjust.horizontalLengthSquared() > adjusted.horizontalLengthSquared()) {
                return stepAdjust.add(
                        Entity.adjustMovementForCollisions(
                                this.player,
                                new Vec3d(0.0, -stepAdjust.y + movement.y, 0.0),
                                box.offset(stepAdjust),
                                IMinecraft.mc.world,
                                collisionShapes));
            }
        }

        return adjusted;
    }

    private void onLanding() {
        this.fallDistance = 0.0F;
    }

    public void jump() {
        this.velocity = this.velocity.add(0.0, this.getJumpVelocity() - this.velocity.y, 0.0);
        if (this.isSprinting()) {
            float yawRad = (float) Math.toRadians(this.yaw);
            this.velocity =
                    this.velocity.add(
                            -MathHelper.sin(yawRad) * 0.2, 0.0, MathHelper.cos(yawRad) * 0.2);
        }
    }

    private Vec3d applyClimbingSpeed(Vec3d motion) {
        if (!this.isClimbing()) {
            return motion;
        } else {
            this.onLanding();
            double clampedX = MathHelper.clamp(motion.x, -0.15F, 0.15F);
            double clampedZ = MathHelper.clamp(motion.z, -0.15F, 0.15F);
            double clampedY = Math.max(motion.y, -0.15F);
            if (clampedY < 0.0
                    && !this.getState(this.posToBlockPos(this.pos)).isOf(Blocks.SCAFFOLDING)
                    && this.player.isHoldingOntoLadder()) {
                clampedY = 0.0;
            }

            return new Vec3d(clampedX, clampedY, clampedZ);
        }
    }

    public boolean isClimbing() {
        BlockPos posBlock = this.posToBlockPos(this.pos);
        BlockState state = this.getState(posBlock);
        return state.isIn(BlockTags.CLIMBABLE)
                ? true
                : state.getBlock() instanceof TrapdoorBlock
                        && this.canEnterTrapdoor(posBlock, state);
    }

    private boolean canEnterTrapdoor(BlockPos pos, BlockState state) {
        if (!(Boolean) state.get(TrapdoorBlock.OPEN)) {
            return false;
        } else {
            BlockState below = IMinecraft.mc.world.getBlockState(pos.down());
            return below.isOf(Blocks.LADDER)
                    && ((Direction) below.get(LadderBlock.FACING))
                            .equals(state.get(TrapdoorBlock.FACING));
        }
    }

    private Vec3d adjustMovementForSneaking(Vec3d movement) {
        if (movement.y <= 0.0 && this.canStepOff()) {
            double dx = movement.x;
            double dz = movement.z;

            double step;
            for (step = 0.05;
                    dx != 0.0
                            && IMinecraft.mc.world.isSpaceEmpty(
                                    this.player, this.boundingBox.offset(dx, -0.5, 0.0));
                    dx += dx > 0.0 ? -step : step) {
                if (dx < step && dx >= -step) {
                    dx = 0.0;
                    break;
                }
            }

            while (dz != 0.0
                    && IMinecraft.mc.world.isSpaceEmpty(
                            this.player, this.boundingBox.offset(0.0, -0.5, dz))) {
                if (dz < step && dz >= -step) {
                    dz = 0.0;
                    break;
                }

                dz += dz > 0.0 ? -step : step;
            }

            while (dx != 0.0
                    && dz != 0.0
                    && IMinecraft.mc.world.isSpaceEmpty(
                            this.player, this.boundingBox.offset(dx, -0.5, dz))) {
                dx = dx < step && dx >= -step ? 0.0 : (dx > 0.0 ? dx - step : dx + step);
                if (dz < step && dz >= -step) {
                    dz = 0.0;
                    break;
                }

                dz += dz > 0.0 ? -step : step;
            }

            if (movement.x != dx || movement.z != dz) {
                this.clipLedged = true;
            }

            if (this.shouldClipAtLedge()) {
                movement = new Vec3d(dx, movement.y, dz);
            }
        }

        return movement;
    }

    protected boolean shouldClipAtLedge() {
        return this.input.sneaking || this.input.forceSafeWalk;
    }

    private boolean canStepOff() {
        return this.onGround
                || this.fallDistance < 0.5
                        && !IMinecraft.mc.world.isSpaceEmpty(
                                this.player,
                                this.boundingBox.offset(0.0, this.fallDistance - 0.5, 0.0));
    }

    private boolean isSprinting() {
        return this.sprinting;
    }

    private float getJumpVelocity() {
        return 0.42F * this.getJumpVelocityMultiplier() + this.getJumpBoostVelocityModifier();
    }

    private float getJumpBoostVelocityModifier() {
        if (this.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
            StatusEffectInstance boost = this.getStatusEffect(StatusEffects.JUMP_BOOST);
            if (boost != null) {
                return 0.1F * (boost.getAmplifier() + 1);
            }
        }

        return 0.0F;
    }

    private float getJumpVelocityMultiplier() {
        float onBlock = 0.0F;
        Block block = this.getState(this.posToBlockPos(this.pos)).getBlock();
        if (block != null) {
            onBlock = block.getJumpVelocityMultiplier();
        }

        float fromBelow = 0.0F;
        Block blockBelow = this.getState(this.getVelocityAffectingPos()).getBlock();
        if (blockBelow != null) {
            fromBelow = blockBelow.getJumpVelocityMultiplier();
        }

        return onBlock == 1.0F ? fromBelow : onBlock;
    }

    private boolean doesNotCollide(double offsetX, double offsetY, double offsetZ) {
        return this.doesNotCollide(this.boundingBox.offset(offsetX, offsetY, offsetZ));
    }

    private boolean doesNotCollide(Box box) {
        return IMinecraft.mc.world.isSpaceEmpty(this.player, box)
                && !IMinecraft.mc.world.containsFluid(box);
    }

    private void swimUpward(TagKey<Fluid> fluidTag) {
        this.velocity = this.velocity.add(0.0, 0.04F, 0.0);
    }

    private BlockPos getVelocityAffectingPos() {
        return BlockPos.ofFloored(this.pos.x, this.boundingBox.minY - 0.5000001, this.pos.z);
    }

    private double getSwimHeight() {
        return this.player.getEyeHeight(EntityPose.STANDING) < 0.4F ? 0.0 : 0.4;
    }

    private boolean isTouchingWater() {
        return this.touchingWater;
    }

    public boolean isInLava() {
        return this.fluidHeight.getDouble(FluidTags.LAVA) > 0.0
                || this.simulatedTicks == 0 && this.inLavaInitial;
    }

    private void checkWaterState() {
        if (this.updateMovementInFluid(FluidTags.WATER, 0.014)) {
            this.onLanding();
            this.touchingWater = true;
        } else {
            this.touchingWater = false;
        }
    }

    private void updateSwimming() {
        if (this.isSwimming) {
            this.isSwimming =
                    this.isSprinting() && this.isTouchingWater() && !this.player.hasVehicle();
        } else {
            this.isSwimming =
                    this.isSprinting()
                            && this.isSubmergedInWater()
                            && !this.player.hasVehicle()
                            && IMinecraft.mc
                                    .world
                                    .getFluidState(this.posToBlockPos(this.pos))
                                    .isIn(FluidTags.WATER);
        }
    }

    private void updateSubmergedInWaterState() {
        this.submergedInWater = this.submergedFluidTag.contains(FluidTags.WATER);
        this.submergedFluidTag.clear();
        double eyeLevel = this.getEyeY() - 0.11111111F;
        BlockPos posEye = BlockPos.ofFloored(this.pos.x, eyeLevel, this.pos.z);
        FluidState fluidState = IMinecraft.mc.world.getFluidState(posEye);
        double height = posEye.getY() + fluidState.getHeight(IMinecraft.mc.world, posEye);
        if (height > eyeLevel) {
            this.submergedFluidTag.addAll(fluidState.streamTags().toList());
        }
    }

    private double getEyeY() {
        return this.pos.y + this.player.getEyeHeight(EntityPose.STANDING);
    }

    public boolean isSubmergedInWater() {
        return this.submergedInWater && this.isTouchingWater();
    }

    private double getFluidHeight(TagKey<Fluid> tag) {
        return this.fluidHeight.getDouble(tag);
    }

    private boolean updateMovementInFluid(TagKey<Fluid> tag, double speed) {
        if (this.isRegionUnloaded()) {
            return false;
        } else {
            Box box = this.boundingBox.contract(0.001);
            int minX = MathHelper.floor(box.minX);
            int maxX = MathHelper.ceil(box.maxX);
            int minY = MathHelper.floor(box.minY);
            int maxY = MathHelper.ceil(box.maxY);
            int minZ = MathHelper.floor(box.minZ);
            int maxZ = MathHelper.ceil(box.maxZ);
            double maxFluidHeight = 0.0;
            boolean foundFluid = false;
            Vec3d fluidVelocity = Vec3d.ZERO;
            int count = 0;
            Mutable mutable = new Mutable();

            for (int x = minX; x < maxX; x++) {
                for (int y = minY; y < maxY; y++) {
                    for (int z = minZ; z < maxZ; z++) {
                        mutable.set(x, y, z);
                        FluidState fluidState = IMinecraft.mc.world.getFluidState(mutable);
                        if (fluidState.isIn(tag)) {
                            double topOfFluid =
                                    y + fluidState.getHeight(IMinecraft.mc.world, mutable);
                            if (topOfFluid >= box.minY) {
                                foundFluid = true;
                                maxFluidHeight = Math.max(topOfFluid - box.minY, maxFluidHeight);
                                Vec3d velocityHere =
                                        fluidState.getVelocity(IMinecraft.mc.world, mutable);
                                if (maxFluidHeight < 0.4) {
                                    velocityHere = velocityHere.multiply(maxFluidHeight);
                                }

                                fluidVelocity = fluidVelocity.add(velocityHere);
                                count++;
                            }
                        }
                    }
                }
            }

            if (fluidVelocity.length() > 0.0) {
                if (count > 0) {
                    fluidVelocity = fluidVelocity.multiply(1.0 / count);
                }

                fluidVelocity = fluidVelocity.multiply(speed);
                if (Math.abs(this.velocity.x) < 0.003
                        && Math.abs(this.velocity.z) < 0.003
                        && fluidVelocity.length() < 0.0045) {
                    fluidVelocity = fluidVelocity.normalize().multiply(0.0045);
                }

                this.velocity = this.velocity.add(fluidVelocity);
            }

            this.fluidHeight.put(tag, maxFluidHeight);
            return foundFluid;
        }
    }

    private boolean isRegionUnloaded() {
        Box box = this.boundingBox.expand(1.0);
        int minX = MathHelper.floor(box.minX);
        int maxX = MathHelper.ceil(box.maxX);
        int minZ = MathHelper.floor(box.minZ);
        int maxZ = MathHelper.ceil(box.maxZ);
        return !IMinecraft.mc.world.isRegionLoaded(minX, minZ, maxX, maxZ);
    }

    private Vec3d getRotationVector() {
        return this.getRotationVector(this.pitch, this.yaw);
    }

    private Vec3d getRotationVector(float pitch, float yaw) {
        float pitchRad = (float) (pitch * Math.PI / 180.0);
        float negYawRad = (float) (-yaw * Math.PI / 180.0);
        float cosYaw = MathHelper.cos(negYawRad);
        float sinYaw = MathHelper.sin(negYawRad);
        float cosPitch = MathHelper.cos(pitchRad);
        float sinPitch = MathHelper.sin(pitchRad);
        return new Vec3d(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
    }

    public boolean hasStatusEffect(RegistryEntry<StatusEffect> effect) {
        StatusEffectInstance instance = this.player.getStatusEffect(effect);
        return instance != null && instance.getDuration() >= this.simulatedTicks;
    }

    private StatusEffectInstance getStatusEffect(RegistryEntry<StatusEffect> effect) {
        StatusEffectInstance instance = this.player.getStatusEffect(effect);
        return instance != null && instance.getDuration() >= this.simulatedTicks ? instance : null;
    }

    public double getAttributeValue(RegistryEntry<EntityAttribute> attribute) {
        return this.player.getAttributes().getValue(attribute);
    }

    public BlockPos posToBlockPos(Vec3d pos) {
        return new BlockPos(
                MathHelper.floor(pos.x), MathHelper.floor(pos.y), MathHelper.floor(pos.z));
    }

    public BlockState getState(BlockPos pos) {
        return IMinecraft.mc.world.getBlockState(pos);
    }
}
