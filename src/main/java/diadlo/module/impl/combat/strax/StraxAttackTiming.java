package diadlo.module.impl.combat.strax;

import java.lang.ref.WeakReference;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;


public final class StraxAttackTiming {
   private static final long HIT_INTERVAL = TimeUnit.MILLISECONDS.toNanos(500L);
   private static final long OPENING_HIT_INTERVAL = TimeUnit.MILLISECONDS.toNanos(400L);
   private static final int OPENING_HIT_STREAK = 19;
   private static final int TRIGGER_HIT_CYCLE = 15;
   private static final int FALL_PREDICTION_LIMIT = 1000;
   private WeakReference<ClientPlayerEntity> player = new WeakReference<>(null);
   private Long lastAttack;
   private Long lastSlotChange;
   private Long lastPlayerAttack;
   private int openingHitStreak;
   private int triggerHitCount;
   private double triggerFallDistance;

   public void recordAttack(ClientPlayerEntity var1, boolean var2, long var3) {
      this.updatePlayer(var1);
      this.lastAttack = var3;
      if (var2) {
         long var5 = this.lastPlayerAttack == null ? Long.MAX_VALUE : var3 - this.lastPlayerAttack;
         boolean var7 = !var1.isOnGround() && isFirstFallingTick(var1.fallDistance, var1.lastY - var1.getY());
         this.openingHitStreak = nextOpeningHitStreak(this.openingHitStreak, var7, var5);
         this.lastPlayerAttack = var3;
      }
   }

   void recordTriggerAttack(ClientPlayerEntity var1) {
      this.updatePlayer(var1);
      this.triggerHitCount = (this.triggerHitCount + 1) % 15;
      if (this.triggerHitCount == 14) {
         this.triggerFallDistance = var1.fallDistance;
      }
   }

   public void recordSlotChange(ClientPlayerEntity var1, long var2) {
      this.updatePlayer(var1);
      this.lastSlotChange = var2;
   }

   public boolean canAttack(ClientPlayerEntity var1, boolean var2, int var3, long var4) {
      this.updatePlayer(var1);
      long var6 = var4 + (long)var3 * TimeUnit.MILLISECONDS.toNanos(50L);
      float var8 = var1.getAttackCooldownProgress(0.5F + (float)var3);
      boolean var9 = this.lastSlotChange != null && var6 - this.lastSlotChange < HIT_INTERVAL;
      if (!isReady(var8, var9, this.lastAttack == null ? HIT_INTERVAL : var6 - this.lastAttack)) {
         return false;
      } else if (!var2) {
         return true;
      } else if (critUnavailable(var1)) {
         return true;
      } else {
         boolean var10 = var1.input != null && var1.input.playerInput.jump() || MinecraftClient.getInstance().options.jumpKey.isPressed();
         if (var3 == 0) {
            double var13 = var1.fallDistance;
            return allowsHit(var1.isOnGround(), var13, var10) && (var1.isOnGround() || !this.waitForOpeningFall(var1, var13, var1.lastY - var1.getY()));
         } else {
            StraxPlayerMovementSimulation var11 = StraxPlayerMovementSimulation.m662(var3);
            return allowsHit(var11.f15, (double)var11.f11, var10)
               && (
                  var11.f15
                     || this.openingHitStreak < 19
                     || !this.waitForOpeningFall(var1, (double)var11.f11, StraxPlayerMovementSimulation.m662(var3 - 1).f5.y - var11.f5.y)
               );
         }
      }
   }

   boolean waitForTriggerFall(ClientPlayerEntity var1, int var2) {
      this.updatePlayer(var1);
      if (this.triggerHitCount == 14 && !critUnavailable(var1)) {
         StraxPlayerMovementSimulation var3 = var2 == 0 ? null : StraxPlayerMovementSimulation.m662(var2);
         double var4 = var3 == null ? var1.fallDistance : (double)var3.f11;
         boolean var6 = var3 == null ? !var1.isOnGround() : !var3.f15;
         return var6 && var4 > 0.0 && (float)var4 == (float)this.triggerFallDistance && hasTwoFallingTicksAhead(var1);
      } else {
         return false;
      }
   }

   private static boolean critUnavailable(ClientPlayerEntity var0) {
      return var0.isGliding()
         || var0.hasVehicle()
         || var0.getAbilities().flying
         || var0.isClimbing()
         || var0.isTouchingWater()
         || var0.isInLava()
         || var0.hasStatusEffect(StatusEffects.BLINDNESS)
         || var0.hasStatusEffect(StatusEffects.LEVITATION)
         || var0.hasStatusEffect(StatusEffects.SLOW_FALLING)
         || touchesCobweb(var0.getBoundingBox().contract(0.001));
   }

   private boolean waitForOpeningFall(ClientPlayerEntity var1, double var2, double var4) {
      return this.openingHitStreak >= 19 && isFirstFallingTick(var2, var4) && hasTwoFallingTicksAhead(var1);
   }

   private static boolean hasTwoFallingTicksAhead(ClientPlayerEntity var0) {
      PlayerInput var1 = var0.input == null ? null : var0.input.playerInput;
      StraxPlayerMovementSimulation var2 = new StraxPlayerMovementSimulation(var0, var1);
      int var3 = 0;

      for (int var4 = 0; var4 < 1000 && !var2.f15; var4++) {
         float var5 = var2.f11;
         Vec3d var6 = var2.f5;
         Vec3d var7 = var2.f6;
         var2.m664();
         if (var2.f11 > 0.0F && var2.f11 != var5) {
            if (++var3 == 2) {
               return true;
            }
         }

         if (var2.f5.equals(var6) && var2.f6.equals(var7)) {
            break;
         }
      }

      return false;
   }

   static int nextOpeningHitStreak(int var0, boolean var1, long var2) {
      if (!var1) {
         return 0;
      } else {
         return var2 > OPENING_HIT_INTERVAL && var0 < 19 ? var0 + 1 : var0;
      }
   }

   static boolean isFirstFallingTick(double var0, double var2) {
      return var0 > 0.0 && var2 > 0.0 && var0 <= var2 + (double)Math.ulp((float)var2);
   }

   static boolean isReady(float var0, boolean var1, long var2) {
      return (var0 > 0.9F || var1) && var2 >= HIT_INTERVAL;
   }

   static boolean allowsHit(boolean var0, double var1, boolean var3) {
      return var0 ? !var3 : var1 > 0.0;
   }

   private void updatePlayer(ClientPlayerEntity var1) {
      if (this.player.get() != var1) {
         this.reset();
         this.player = new WeakReference<>(var1);
      }
   }

   public void reset() {
      this.player.clear();
      this.lastAttack = null;
      this.lastSlotChange = null;
      this.lastPlayerAttack = null;
      this.openingHitStreak = 0;
      this.triggerHitCount = 0;
      this.triggerFallDistance = 0.0;
   }
   private static boolean touchesCobweb(net.minecraft.util.math.Box box) {
      var mc = MinecraftClient.getInstance();
      if (mc.world == null) return false;
      for (var pos : net.minecraft.util.math.BlockPos.iterate(net.minecraft.util.math.BlockPos.ofFloored(box.minX, box.minY, box.minZ), net.minecraft.util.math.BlockPos.ofFloored(box.maxX, box.maxY, box.maxZ))) {
         if (mc.world.getBlockState(pos).getBlock() instanceof net.minecraft.block.CobwebBlock) return true;
      }
      return false;
   }
}
