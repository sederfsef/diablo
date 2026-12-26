package diadlo.module.impl.movement;
import diadlo.event.impl.EventPacket;
import net.minecraft.client.MinecraftClient;

import diadlo.mixin.LivingEntityAccessor;
import java.util.ArrayDeque;
import java.util.ArrayList;
import net.minecraft.entity.data.DataTracker.SerializedEntry;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;

final class StraxNoSlowState {
   private static final MinecraftClient mc = MinecraftClient.getInstance();
   static boolean replaying;
   public final Object a = new Object();
   public final ArrayDeque<CommonPongC2SPacket> b = new ArrayDeque<>();
   public boolean c;
   public boolean d;
   public int e;
   public long f;
   public long g;
   public Object h;
   public volatile boolean i;

   public void a() {
      if (mc.player == null) {
         this.g = 0L;
         this.a(false);
      } else {
         if (this.h != null && this.h != mc.getNetworkHandler()) {
            this.a(false);
         }

         if (!mc.player.isUsingItem()) {
            long var1 = System.nanoTime();
            if (this.g == 0L) {
               this.g = var1;
            }

            if (var1 - this.g >= 100000000L) {
               this.a(true);
            }
         } else {
            this.g = 0L;
            if (mc.player.isGliding() || this.e()) {
               this.f();
            }
         }
      }
   }

   public float a(float var1) {
      return this.c() ? 1.0F : (mc.player.getItemUseTimeLeft() % 2 == 0 ? 1.0F : var1);
   }

   public boolean b() {
      return this.c();
   }

   public boolean c() {
      return this.i && mc.player != null && mc.player.isUsingItem() && !mc.player.isGliding();
   }

   public boolean a(Packet<?> var1) {
      return var1 instanceof CommonPongC2SPacket var2 && this.b(var2.getParameter());
   }

   public void a(EventPacket var1) {
      Packet var2 = var1.getPacket();
      if (var1.isReceive()) {
         if (var2 instanceof DisconnectS2CPacket || var2 instanceof GameJoinS2CPacket) {
            this.a(false);
         } else if (var2 instanceof PlayerRespawnS2CPacket) {
            this.a(true);
         } else {
            if (this.c(var2)) {
               this.f();
            }

            if (var2 instanceof EntityTrackerUpdateS2CPacket var4) {
               Boolean var5 = this.a(var4);
               if (var5 != null) {
                  if (!var5) {
                     this.a(true);
                  } else {
                     this.d();
                  }

                  return;
               }
            }

            if (var2 instanceof CommonPingS2CPacket var6) {
               this.a(var6.getParameter());
            }
         }
      } else if (var2 instanceof CommonPongC2SPacket var3) {
         this.a(var1, var3);
      } else if (this.b(var2)) {
         this.a(true);
      }
   }

   public Boolean a(EntityTrackerUpdateS2CPacket var1) {
      if (mc.player != null && var1.id() == mc.player.getId()) {
         int var2 = LivingEntityAccessor.diadlo$livingFlags().id();

         for (SerializedEntry var4 : var1.trackedValues()) {
            if (var4.id() == var2 && var4.value() instanceof Byte var5) {
               return (var5 & 1) != 0;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public void d() {
      this.a(true);
      synchronized (this.a) {
         this.c = true;
         this.h = mc.getNetworkHandler();
      }
   }

   public void a(int var1) {
      if (this.b(var1)) {
         synchronized (this.a) {
            if (this.c) {
               this.c = false;
               this.d = true;
               this.e = var1;
               this.h = mc.getNetworkHandler();
            }
         }
      }
   }

   public void a(EventPacket var1, CommonPongC2SPacket var2) {
      if (this.b(var2.getParameter())) {
         synchronized (this.a) {
            if (this.d && (this.i || var2.getParameter() == this.e)) {
               this.b.addLast(var2);
               if (!this.i) {
                  this.i = true;
                  this.f = System.nanoTime();
               }

               var1.cancel();
            }
         }
      }
   }

   public boolean b(Packet<?> var1) {
      if (var1 instanceof UpdateSelectedSlotC2SPacket) {
         return true;
      } else {
         return !(var1 instanceof PlayerInteractBlockC2SPacket) && !(var1 instanceof PlayerInteractItemC2SPacket)
            ? var1 instanceof PlayerActionC2SPacket var2 && var2.getAction() == Action.RELEASE_USE_ITEM
            : true;
      }
   }

   public boolean e() {
      synchronized (this.a) {
         return this.i && System.nanoTime() - this.f >= 2500000000L;
      }
   }

   public void f() {
      this.a(true, true);
   }

   public void a(boolean var1) {
      this.a(var1, false);
   }

   public boolean c(Packet<?> var1) {
      if (!(var1 instanceof EntityVelocityUpdateS2CPacket var2)) {
         return var1 instanceof ExplosionS2CPacket var3
            ? var3.playerKnockback().filter(var0 -> var0.lengthSquared() > 0.0).isPresent()
            : var1 instanceof PlayerPositionLookS2CPacket;
      } else {
         return mc.player != null && var2.getEntityId() == mc.player.getId();
      }
   }

   public void a(boolean var1, boolean var2) {
      ArrayList<CommonPongC2SPacket> var3;
      Object var4;
      synchronized (this.a) {
         boolean var6 = this.c || this.d || this.i || !this.b.isEmpty();
         if (var2 && !var6) {
            return;
         }

         if (!var6) {
            return;
         }

         this.c = false;
         this.d = false;
         this.i = false;
         this.e = 0;
         this.f = 0L;
         var4 = this.h;
         this.h = null;
         var3 = new ArrayList<>(this.b);
         this.b.clear();
      }

      if (var1 && mc.getNetworkHandler() != null && mc.getNetworkHandler() == var4) {
         for (CommonPongC2SPacket var10 : var3) {
            replaying = true;
            try { mc.getNetworkHandler().sendPacket(var10); } finally { replaying = false; }
         }
      }
   }

   public boolean b(int var1) {
      return true;
   }
}
