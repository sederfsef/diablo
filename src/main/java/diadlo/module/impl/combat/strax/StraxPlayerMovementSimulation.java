package diadlo.module.impl.combat.strax;

import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.PowderSnowBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.World;
import net.minecraft.client.MinecraftClient;
import diadlo.mixin.LivingEntityAccessor;

public class StraxPlayerMovementSimulation {
   public static final double CONST1 = 0.5;
   public final PlayerEntity player;
   public final PlayerInput playerInput;
   public float f3;
   public float f4;
   public Vec3d f5;
   public Vec3d f6;
   public Box box;
   public float f8;
   public float f9;
   public boolean f10;
   public float f11;
   public int f12;
   public boolean f13;
   public boolean f14;
   public boolean f15;
   public boolean f16;
   public boolean f17;
   public boolean f18;
   public boolean f19;
   public boolean f20;
   public final Object2DoubleMap<TagKey<Fluid>> f21;
   public final HashSet<TagKey<Fluid>> f22;
   public int f23;

   public StraxPlayerMovementSimulation(PlayerEntity var1, PlayerInput var2) {
      this.player = var1;
      this.playerInput = var2 != null ? var2 : PlayerInput.DEFAULT;
      this.f5 = var1.getEntityPos();
      this.f6 = var1.getVelocity();
      this.box = var1.getBoundingBox();
      this.f8 = var1.getYaw();
      this.f9 = var1.getPitch();
      this.f10 = var1.isSprinting();
      this.f11 = (float)var1.fallDistance;
      this.f12 = ((LivingEntityAccessor) var1).getJumpingCooldown();
      this.f13 = this.playerInput.jump();
      this.f14 = var1.isGliding();
      this.f15 = var1.isOnGround();
      this.f16 = var1.horizontalCollision;
      this.f17 = var1.verticalCollision;
      this.f18 = var1.isTouchingWater();
      this.f19 = var1.isSwimming();
      this.f20 = var1.isSubmergedInWater();
      this.f21 = new Object2DoubleArrayMap();
      this.f21.put(FluidTags.WATER, var1.getFluidHeight(FluidTags.WATER));
      this.f21.put(FluidTags.LAVA, var1.getFluidHeight(FluidTags.LAVA));
      this.f22 = new HashSet<>();
      if (var1.isSubmergedIn(FluidTags.WATER)) {
         this.f22.add(FluidTags.WATER);
      }

      if (var1.isSubmergedIn(FluidTags.LAVA)) {
         this.f22.add(FluidTags.LAVA);
      }
   }

   public static StraxPlayerMovementSimulation m662(int var0) {
      ClientPlayerEntity var1 = MinecraftClient.getInstance().player;
      StraxPlayerMovementSimulation var2 = new StraxPlayerMovementSimulation(var1, var1.input != null ? var1.input.playerInput : null);

      for (int var3 = 0; var3 < var0; var3++) {
         var2.m664();
      }

      return var2;
   }

   public World m663() {
      return this.player.getEntityWorld();
   }

   public void m664() {
      this.f23++;
      if (!(this.f5.y <= -70.0)) {
         this.f3 = this.playerInput.forward() ? 1.0F : (this.playerInput.backward() ? -1.0F : 0.0F);
         this.f4 = this.playerInput.left() ? 1.0F : (this.playerInput.right() ? -1.0F : 0.0F);
         this.m691();
         this.m693();
         this.m692();
         if (this.f12 > 0) {
            this.f12--;
         }

         this.f13 = this.playerInput.jump();
         double var1 = Math.abs(this.f6.x) < 0.003 ? 0.0 : this.f6.x;
         double var3 = Math.abs(this.f6.y) < 0.003 ? 0.0 : this.f6.y;
         double var5 = Math.abs(this.f6.z) < 0.003 ? 0.0 : this.f6.z;
         if (this.f15) {
            this.f14 = false;
         }

         this.f6 = new Vec3d(var1, var3, var5);
         if (this.f13) {
            double var7 = this.m690() ? this.m696(FluidTags.LAVA) : this.m696(FluidTags.WATER);
            boolean var9 = this.m689() && var7 > 0.0;
            double var10 = this.m688();
            if (!var9 || this.f15 && !(var7 > var10)) {
               if (!this.m690() || this.f15 && !(var7 > var10)) {
                  if ((this.f15 || var9 && var7 <= var10) && this.f12 == 0) {
                     this.m675();
                     this.f12 = 10;
                  }
               } else {
                  this.m686();
               }
            } else {
               this.m686();
            }
         }

         float var12 = this.f4 * 0.98F;
         float var8 = this.f3 * 0.98F;
         if (this.m700(StatusEffects.SLOW_FALLING) || this.m700(StatusEffects.LEVITATION)) {
            this.f11 = 0.0F;
         }

         this.m666(new Vec3d((double)var12, 0.0, (double)var8));
      }
   }

   public boolean m665() {
      return !this.player.getAbilities().flying;
   }

   public void m666(Vec3d var1) {
      if (this.f19 && !this.player.hasVehicle()) {
         double var2 = this.m699().y;
         double var4 = var2 < -0.2 ? 0.085 : 0.06;
         BlockPos var6 = new BlockPos(MathHelper.floor(this.f5.x), MathHelper.floor(this.f5.y + 1.0 - 0.1), MathHelper.floor(this.f5.z));
         if (var2 <= 0.0 || this.playerInput.jump() || !this.m663().getBlockState(var6).getFluidState().isEmpty()) {
            this.f6 = this.f6.add(0.0, (var2 - this.f6.y) * var4, 0.0);
         }
      }

      double var20 = this.f6.y;
      double var21 = 0.08;
      boolean var22 = this.f6.y <= 0.0;
      if (this.f6.y <= 0.0 && this.m700(StatusEffects.SLOW_FALLING)) {
         var21 = 0.01;
         this.f11 = 0.0F;
      }

      if (this.m689() && this.m665()) {
         double var25 = this.f5.y;
         float var28 = this.m681() ? 0.9F : 0.8F;
         float var29 = 0.02F;
         float var31 = (float)this.m702(EntityAttributes.WATER_MOVEMENT_EFFICIENCY);
         if (!this.f15) {
            var31 *= 0.5F;
         }

         if (var31 > 0.0F) {
            var28 += (0.54600006F - var28) * var31 / 3.0F;
            var29 += (this.m672() - var29) * var31 / 3.0F;
         }

         if (this.m700(StatusEffects.DOLPHINS_GRACE)) {
            var28 = 0.96F;
         }

         this.m668(var29, var1);
         this.m673(this.f6);
         Vec3d var12 = this.f6;
         if (this.f16 && this.m677()) {
            var12 = new Vec3d(var12.x, 0.2, var12.z);
         }

         this.f6 = var12.multiply((double)var28, 0.8, (double)var28);
         Vec3d var33 = this.player.applyFluidMovingSpeed(var21, var22, this.f6);
         this.f6 = var33;
         if (this.f16 && this.m685(var33.x, var33.y + 0.6 - this.f5.y + var25, var33.z)) {
            this.f6 = new Vec3d(var33.x, 0.3, var33.z);
         }
      } else if (this.m690() && this.m665()) {
         double var24 = this.f5.y;
         this.m668(0.02F, var1);
         this.m673(this.f6);
         if (this.m696(FluidTags.LAVA) <= this.m688()) {
            this.f6 = this.f6.multiply(0.5, 0.8, 0.5);
            this.f6 = this.player.applyFluidMovingSpeed(var21, var22, this.f6);
         } else {
            this.f6 = this.f6.multiply(0.5);
         }

         if (!this.player.hasNoGravity()) {
            this.f6 = this.f6.add(0.0, -var21 / 4.0, 0.0);
         }

         if (this.f16 && this.m685(this.f6.x, this.f6.y + 0.6 - this.f5.y + var24, this.f6.z)) {
            this.f6 = new Vec3d(this.f6.x, 0.3, this.f6.z);
         }
      } else if (this.f14) {
         if (this.f6.y > -0.5) {
            this.f11 = 1.0F;
         }

         Vec3d var7 = this.m699();
         float var8 = this.f9 * (float) (Math.PI / 180.0);
         double var9 = Math.sqrt(var7.x * var7.x + var7.z * var7.z);
         double var11 = this.f6.horizontalLength();
         double var13 = var7.length();
         float var15 = MathHelper.cos((double)var8);
         float var16 = (float)((double)(var15 * var15) * Math.min(1.0, var13 / 0.4));
         Vec3d var17 = this.f6.add(0.0, var21 * (-1.0 + (double)var16 * 0.75), 0.0);
         if (var17.y < 0.0 && var9 > 0.0) {
            double var18 = var17.y * -0.1 * (double)var16;
            var17 = var17.add(var7.x * var18 / var9, var18, var7.z * var18 / var9);
         }

         if (var8 < 0.0F && var9 > 0.0) {
            double var34 = var11 * (double)(-MathHelper.sin((double)var8)) * 0.04;
            var17 = var17.add(-var7.x * var34 / var9, var34 * 3.2, -var7.z * var34 / var9);
         }

         if (var9 > 0.0) {
            var17 = var17.add((var7.x / var9 * var11 - var17.x) * 0.1, 0.0, (var7.z / var9 * var11 - var17.z) * 0.1);
         }

         this.f6 = var17.multiply(0.99, 0.98, 0.99);
         this.m673(this.f6);
      } else {
         BlockPos var23 = this.m687();
         float var26 = this.m663().getBlockState(var23).getBlock().getSlipperiness();
         float var27 = this.f15 ? var26 * 0.91F : 0.91F;
         Vec3d var10 = this.m667(var1, var26);
         double var30 = var10.y;
         if (this.m700(StatusEffects.LEVITATION)) {
            StatusEffectInstance var32 = this.m701(StatusEffects.LEVITATION);
            if (var32 != null) {
               var30 += (0.05 * (double)(var32.getAmplifier() + 1) - var10.y) * 0.2;
            }
         } else if (this.m663().isClient() && !this.m663().isChunkLoaded(var23)) {
            var30 = this.f5.y > (double)this.m663().getBottomY() ? -0.1 : 0.0;
         } else if (!this.player.hasNoGravity()) {
            var30 -= var21;
         }

         if (this.player.hasNoDrag()) {
            this.f6 = new Vec3d(var10.x, var30, var10.z);
         } else {
            this.f6 = new Vec3d(var10.x * (double)var27, var30 * 0.98F, var10.z * (double)var27);
         }
      }

      if (this.player.getAbilities().flying && !this.player.hasVehicle()) {
         this.f6 = new Vec3d(this.f6.x, var20 * 0.6, this.f6.z);
         this.f11 = 0.0F;
      }
   }

   public Vec3d m667(Vec3d var1, float var2) {
      this.m668(this.m670(var2), var1);
      this.f6 = this.m676(this.f6);
      this.m673(this.f6);
      Vec3d var3 = this.f6;
      BlockState var4 = this.m704(m703(this.f5));
      if ((this.f16 || this.f13) && (this.m677() || var4.isOf(Blocks.POWDER_SNOW) && PowderSnowBlock.canWalkOnPowderSnow(this.player))) {
         var3 = new Vec3d(var3.x, 0.2, var3.z);
      }

      return var3;
   }

   public void m668(float var1, Vec3d var2) {
      this.f6 = this.f6.add(m669(var2, var1, this.f8));
   }

   public static Vec3d m669(Vec3d var0, float var1, float var2) {
      double var3 = var0.lengthSquared();
      if (var3 < 1.0E-7) {
         return Vec3d.ZERO;
      } else {
         Vec3d var5 = (var3 > 1.0 ? var0.normalize() : var0).multiply((double)var1);
         float var6 = MathHelper.sin((double)(var2 * (float) (Math.PI / 180.0)));
         float var7 = MathHelper.cos((double)(var2 * (float) (Math.PI / 180.0)));
         return new Vec3d(var5.x * (double)var7 - var5.z * (double)var6, var5.y, var5.z * (double)var7 + var5.x * (double)var6);
      }
   }

   public float m670(float var1) {
      return this.f15 ? this.m672() * (0.21600002F / (var1 * var1 * var1)) : this.m671();
   }

   public float m671() {
      return this.playerInput.sprint() ? 0.026F : 0.02F;
   }

   public float m672() {
      return (float)this.m702(EntityAttributes.MOVEMENT_SPEED);
   }

   public void m673(Vec3d var1) {
      Vec3d var2 = this.m674(this.m679(var1));
      if (var2.lengthSquared() > 1.0E-7) {
         this.f5 = this.f5.add(var2);
         this.box = this.player.getDimensions(this.player.getPose()).getBoxAt(this.f5);
      }

      boolean var3 = !MathHelper.approximatelyEquals(var1.x, var2.x);
      boolean var4 = !MathHelper.approximatelyEquals(var1.z, var2.z);
      this.f16 = var3 || var4;
      this.f17 = var1.y != var2.y;
      this.f15 = this.f17 && var1.y < 0.0;
      if (!this.m689()) {
         this.m691();
      }

      if (this.f15) {
         this.f11 = 0.0F;
      } else if (var1.y < 0.0) {
         this.f11 = this.f11 - (float)var1.y;
      }

      if (this.f16 || this.f17) {
         this.f6 = new Vec3d(var3 ? 0.0 : this.f6.x, this.f15 ? 0.0 : this.f6.y, var4 ? 0.0 : this.f6.z);
      }
   }

   public Vec3d m674(Vec3d var1) {
      Box var2 = new Box(-0.3, 0.0, -0.3, 0.3, 1.8, 0.3).offset(this.f5);
      List var3 = Collections.emptyList();
      Vec3d var4 = var1.lengthSquared() == 0.0 ? var1 : Entity.adjustMovementForCollisions(this.player, var1, var2, this.m663(), var3);
      boolean var5 = var1.x != var4.x;
      boolean var6 = var1.y != var4.y;
      boolean var7 = var1.z != var4.z;
      boolean var8 = this.f15 || var6 && var1.y < 0.0;
      float var9 = this.player.getStepHeight();
      if (var9 > 0.0F && var8 && (var5 || var7)) {
         Vec3d var10 = Entity.adjustMovementForCollisions(this.player, new Vec3d(var1.x, (double)var9, var1.z), var2, this.m663(), var3);
         Vec3d var11 = Entity.adjustMovementForCollisions(this.player, new Vec3d(0.0, (double)var9, 0.0), var2.stretch(var1.x, 0.0, var1.z), this.m663(), var3);
         Vec3d var12 = Entity.adjustMovementForCollisions(this.player, new Vec3d(var1.x, 0.0, var1.z), var2.offset(var11), this.m663(), var3).add(var11);
         if (var11.y < (double)var9 && var12.horizontalLengthSquared() > var10.horizontalLengthSquared()) {
            var10 = var12;
         }

         if (var10.horizontalLengthSquared() > var4.horizontalLengthSquared()) {
            return var10.add(Entity.adjustMovementForCollisions(this.player, new Vec3d(0.0, -var10.y + var1.y, 0.0), var2.offset(var10), this.m663(), var3));
         }
      }

      return var4;
   }

   public void m675() {
      this.f6 = this.f6.add(0.0, (double)this.m682() - this.f6.y, 0.0);
      if (this.m681()) {
         float var1 = (float)Math.toRadians((double)this.f8);
         this.f6 = this.f6.add((double)(-MathHelper.sin((double)var1)) * 0.2, 0.0, (double)MathHelper.cos((double)var1) * 0.2);
      }
   }

   public Vec3d m676(Vec3d var1) {
      if (!this.m677()) {
         return var1;
      } else {
         this.f11 = 0.0F;
         double var2 = MathHelper.clamp(var1.x, -0.15F, 0.15F);
         double var4 = MathHelper.clamp(var1.z, -0.15F, 0.15F);
         double var6 = Math.max(var1.y, -0.15F);
         if (var6 < 0.0 && !this.m704(m703(this.f5)).isOf(Blocks.SCAFFOLDING) && this.player.isHoldingOntoLadder()) {
            var6 = 0.0;
         }

         return new Vec3d(var2, var6, var4);
      }
   }

   public boolean m677() {
      BlockPos var1 = m703(this.f5);
      BlockState var2 = this.m704(var1);
      return var2.isIn(BlockTags.CLIMBABLE) ? true : var2.getBlock() instanceof TrapdoorBlock && this.m678(var1, var2);
   }

   public boolean m678(BlockPos var1, BlockState var2) {
      if (!(Boolean)var2.get(TrapdoorBlock.OPEN)) {
         return false;
      } else {
         BlockState var3 = this.m663().getBlockState(var1.down());
         return var3.isOf(Blocks.LADDER) && ((Direction)var3.get(LadderBlock.FACING)).equals(var2.get(TrapdoorBlock.FACING));
      }
   }

   public Vec3d m679(Vec3d var1) {
      if (var1.y <= 0.0 && this.m680() && this.playerInput.sneak()) {
         double var2 = var1.x;

         double var4;
         for (var4 = var1.z; var2 != 0.0 && this.m663().isSpaceEmpty(this.player, this.box.offset(var2, -0.5, 0.0)); var2 += var2 > 0.0 ? -0.05 : 0.05) {
            if (var2 < 0.05 && var2 >= -0.05) {
               var2 = 0.0;
               break;
            }
         }

         while (var4 != 0.0 && this.m663().isSpaceEmpty(this.player, this.box.offset(0.0, -0.5, var4))) {
            if (var4 < 0.05 && var4 >= -0.05) {
               var4 = 0.0;
               break;
            }

            var4 += var4 > 0.0 ? -0.05 : 0.05;
         }

         while (var2 != 0.0 && var4 != 0.0 && this.m663().isSpaceEmpty(this.player, this.box.offset(var2, -0.5, var4))) {
            var2 = var2 < 0.05 && var2 >= -0.05 ? 0.0 : (var2 > 0.0 ? var2 - 0.05 : var2 + 0.05);
            if (var4 < 0.05 && var4 >= -0.05) {
               var4 = 0.0;
               break;
            }

            var4 += var4 > 0.0 ? -0.05 : 0.05;
         }

         var1 = new Vec3d(var2, var1.y, var4);
      }

      return var1;
   }

   public boolean m680() {
      return this.f15 || (double)this.f11 < 0.5 && !this.m663().isSpaceEmpty(this.player, this.box.offset(0.0, (double)this.f11 - 0.5, 0.0));
   }

   public boolean m681() {
      return this.f10;
   }

   public float m682() {
      return 0.42F * this.m684() + this.m683();
   }

   public float m683() {
      StatusEffectInstance var1 = this.m701(StatusEffects.JUMP_BOOST);
      return var1 != null ? 0.1F * (float)(var1.getAmplifier() + 1) : 0.0F;
   }

   public float m684() {
      Block var1 = this.m704(m703(this.f5)).getBlock();
      float var2 = var1.getJumpVelocityMultiplier();
      float var3 = this.m704(this.m687()).getBlock().getJumpVelocityMultiplier();
      return var2 == 1.0F ? var3 : var2;
   }

   public boolean m685(double var1, double var3, double var5) {
      Box var7 = this.box.offset(var1, var3, var5);
      return this.m663().isSpaceEmpty(this.player, var7) && !this.m663().containsFluid(var7);
   }

   public void m686() {
      this.f6 = this.f6.add(0.0, 0.04F, 0.0);
   }

   public BlockPos m687() {
      return BlockPos.ofFloored(this.f5.x, this.box.minY - 0.5000001, this.f5.z);
   }

   public double m688() {
      return (double)this.player.getStandingEyeHeight() < 0.4 ? 0.0 : 0.4;
   }

   public boolean m689() {
      return this.f18;
   }

   public boolean m690() {
      return this.f21.getDouble(FluidTags.LAVA) > 0.0;
   }

   public void m691() {
      if (this.player.getVehicle() instanceof AbstractBoatEntity var1 && !var1.isSubmergedInWater()) {
         this.f18 = false;
         return;
      }

      if (!this.m697(FluidTags.WATER, 0.014)) {
         this.f18 = false;
      } else {
         this.f11 = 0.0F;
         this.f18 = true;
      }
   }

   public void m692() {
      if (this.f19) {
         this.f19 = this.m681() && this.m689() && !this.player.hasVehicle();
      } else {
         this.f19 = this.m681() && this.m695() && !this.player.hasVehicle() && this.m663().getFluidState(m703(this.f5)).isIn(FluidTags.WATER);
      }
   }

   public void m693() {
      this.f20 = this.f22.contains(FluidTags.WATER);
      this.f22.clear();
      double var1 = this.m694() - 0.11111111F;
      if (this.player.getVehicle() instanceof AbstractBoatEntity var3
         && !var3.isSubmergedInWater()
         && var3.getBoundingBox().maxY >= var1
         && var3.getBoundingBox().minY <= var1) {
         return;
      }

      BlockPos var6 = BlockPos.ofFloored(this.f5.x, var1, this.f5.z);
      FluidState var5 = this.m663().getFluidState(var6);
      if ((double)((float)var6.getY() + var5.getHeight(this.m663(), var6)) > var1) {
         var5.streamTags().forEach(this.f22::add);
      }
   }

   public double m694() {
      return this.f5.y + (double)this.player.getStandingEyeHeight();
   }

   public boolean m695() {
      return this.f20 && this.m689();
   }

   public double m696(TagKey<Fluid> var1) {
      return this.f21.getDouble(var1);
   }

   public boolean m697(TagKey<Fluid> var1, double var2) {
      if (this.m698()) {
         return false;
      } else {
         Box var4 = this.box.contract(0.001);
         int var5 = MathHelper.floor(var4.minX);
         int var6 = MathHelper.ceil(var4.maxX);
         int var7 = MathHelper.floor(var4.minY);
         int var8 = MathHelper.ceil(var4.maxY);
         int var9 = MathHelper.floor(var4.minZ);
         int var10 = MathHelper.ceil(var4.maxZ);
         double var11 = 0.0;
         boolean var13 = false;
         Vec3d var14 = Vec3d.ZERO;
         int var15 = 0;
         Mutable var16 = new Mutable();

         for (int var17 = var5; var17 < var6; var17++) {
            for (int var18 = var7; var18 < var8; var18++) {
               for (int var19 = var9; var19 < var10; var19++) {
                  var16.set(var17, var18, var19);
                  FluidState var20 = this.m663().getFluidState(var16);
                  if (var20.isIn(var1)) {
                     double var21 = (double)((float)var18 + var20.getHeight(this.m663(), var16));
                     if (!(var21 < var4.minY)) {
                        var13 = true;
                        var11 = Math.max(var21 - var4.minY, var11);
                        Vec3d var23 = var20.getVelocity(this.m663(), var16);
                        if (var11 < 0.4) {
                           var23 = var23.multiply(var11);
                        }

                        var14 = var14.add(var23);
                        var15++;
                     }
                  }
               }
            }
         }

         if (var14.length() > 0.0) {
            if (var15 > 0) {
               var14 = var14.multiply(1.0 / (double)var15);
            }

            Vec3d var24 = var14.multiply(var2);
            if (Math.abs(this.f6.x) < 0.003 && Math.abs(this.f6.z) < 0.003 && var24.length() < 0.0045) {
               var24 = var24.normalize().multiply(0.0045);
            }

            this.f6 = this.f6.add(var24);
         }

         this.f21.put(var1, var11);
         return var13;
      }
   }

   public boolean m698() {
      Box var1 = this.box.expand(1.0);
      return !this.m663().isRegionLoaded(MathHelper.floor(var1.minX), MathHelper.floor(var1.minZ), MathHelper.ceil(var1.maxX), MathHelper.ceil(var1.maxZ));
   }

   public Vec3d m699() {
      float var1 = this.f9 * (float) (Math.PI / 180.0);
      float var2 = -this.f8 * (float) (Math.PI / 180.0);
      float var3 = MathHelper.cos((double)var1);
      return new Vec3d((double)(MathHelper.sin((double)var2) * var3), (double)(-MathHelper.sin((double)var1)), (double)(MathHelper.cos((double)var2) * var3));
   }

   public boolean m700(RegistryEntry<StatusEffect> var1) {
      return this.m701(var1) != null;
   }

   public StatusEffectInstance m701(RegistryEntry<StatusEffect> var1) {
      StatusEffectInstance var2 = this.player.getStatusEffect(var1);
      return var2 != null && var2.getDuration() >= this.f23 ? var2 : null;
   }

   public double m702(RegistryEntry<EntityAttribute> var1) {
      return this.player.getAttributes().getValue(var1);
   }

   public static BlockPos m703(Vec3d var0) {
      return new BlockPos(MathHelper.floor(var0.x), MathHelper.floor(var0.y), MathHelper.floor(var0.z));
   }

   public BlockState m704(BlockPos var1) {
      return this.m663().getBlockState(var1);
   }
}

