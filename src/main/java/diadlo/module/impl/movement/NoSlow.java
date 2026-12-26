package diadlo.module.impl.movement;
import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.event.player.UsingItemEvent;
import diadlo.event.player.EventInput;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientTickEndC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import java.util.concurrent.ConcurrentLinkedQueue;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.mixin.LivingEntityAccessor;
import diadlo.Diadlo;


import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.data.DataTracker.SerializedEntry;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.item.consume.UseAction;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntityStatusEffectS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

@IModule(name = "NoSlow", description = "Убирает замедление при использовании предметов", category = Category.MOVEMENT, bind = -1)
public final class NoSlow extends Module {

   public final ModeSetting l = new ModeSetting("Режим предметов", "Обычный", "Обычный", "Блинк", "Holytime", "Spookytime", "FunTime", "Vanilla", "Grim", "SpaceTime", "Skytime");
   private final MultiBooleanSetting items = new MultiBooleanSetting("Предметы", new BooleanSetting("Еда", true), new BooleanSetting("Зелья", true), new BooleanSetting("Лук", true), new BooleanSetting("Щит", false));
   private final SliderSetting strength = new SliderSetting("Сила", 1, .2, 1, .05);
   private final SliderSetting flushPerTick = new SliderSetting("Выплеск за тик", 0, 0, 10, 1).hidden(() -> !l.is("Блинк"));
   private final SliderSetting bufferLimit = new SliderSetting("Лимит буфера", 40, 10, 100, 5).hidden(() -> !l.is("Блинк"));
   private final BooleanSetting flushOnAttack = new BooleanSetting("Выплеск при атаке", true).hidden(() -> !l.is("Блинк"));
   private final ConcurrentLinkedQueue<Packet<?>> blinkPackets = new ConcurrentLinkedQueue<>();
   private volatile boolean blinkActive, blinkReplaying;
   private int blinkTicks;
   private ClientPlayNetworkHandler blinkConnection;
   private final StraxNoSlowState m = new StraxNoSlowState();
   private int n;
   private String o = "Обычный";
   private Object p;
   private final Map<Integer, Integer> q = new ConcurrentHashMap<>();
   private final Deque<CommonPongC2SPacket> r = new ArrayDeque<>();
   private final Deque<Packet<?>> s = new ArrayDeque<>();
   private volatile int t;
   private volatile boolean u;
   private boolean v;
   private boolean w;
   private long x;
   private long y;
   private int z;
   private int A = -1;

   public NoSlow() {

      addSettings(this.l, items, strength, flushPerTick, bufferLimit, flushOnAttack);
   }

   @Override
   public void load(com.google.gson.JsonObject object) {
      super.load(object);
      MovementSettings.restore(l, object);
   }

   @EventInit
   public void onWorldChange(diadlo.event.impl.EventChangeWorld event) {
      blinkPackets.clear(); blinkActive = false; blinkTicks = 0; blinkConnection = null;
      A();
      m.a(false);
      n = 0;
      p = null;
   }

   public static NoSlow getInstance() {
      return Diadlo.get != null && Diadlo.get.manager != null ? Diadlo.get.manager.get(NoSlow.class) : null;
   }
   public boolean allowSprint(ClientPlayerEntity player) { return player == mc.player && ((l.is("Обычный") || l.is("Блинк")) ? selectedItem() : r()); }
   public ModeSetting getMode() { return l; }
   public static NoSlow p() {
      return getInstance();
   }

   public static NoSlow q() {
      return getInstance();
   }

   private boolean v() {
      return this.l.is("Spookytime") || (this.l.is("Holytime") || this.l.is("Skytime"));
   }

   public float a(float var1) {
      if (!this.enable || mc.player == null) {
         return var1;
      } else if ((this.l.is("Grim") || this.l.is("SpaceTime"))) {
         return this.m.a(var1);
      } else {
         return !this.l.is("Vanilla") && (!this.v() || !this.u()) ? var1 : 1.0F;
      }
   }

   public boolean r() {
      return this.enable && (this.l.is("Vanilla") || (this.l.is("Grim") || this.l.is("SpaceTime")) && this.m.c() || this.v() && this.u());
   }

   public boolean s() {
      return this.enable;
   }

   public boolean t() {
      return false;
   }

   @EventInit
   public void a(UsingItemEvent var1) {
      if (mc.player != null && mc.interactionManager != null) {
         switch (this.l.get()) {
            case "Обычный":
            case "Блинк":
               if (selectedItem()) var1.cancel();
               break;
            case "Vanilla":
               var1.cancel();
               break;
            case "SpaceTime":
            case "Grim":
               if (this.m.c()) {
                  var1.cancel();
               }
               break;
            case "FunTime":
               if (mc.player.getActiveItem().isOf(Items.CROSSBOW)) {
                  if (mc.player.input.playerInput.forward()) {
                     mc.player.setSprinting(true);
                  }

                  if (++this.n >= 2) {
                     var1.cancel();
                     this.n = 0;
                  }
               }
               break;
            case "Spookytime":
            case "Skytime":
            case "Holytime":
               if (this.u()) {
                  var1.cancel();
               }
         }
      }
   }

   @EventInit
   public void a(EventUpdate var1) {
      tickBlink();
      ClientPlayNetworkHandler var2 = mc.getNetworkHandler();
      if (this.p != var2) {
         this.A();
         this.m.a(false);
         this.p = var2;
      }

      if (!this.l.get().equals(this.o)) {
         this.y();
         this.A();
         this.m.a(true);
         this.o = this.l.get();
      }

      if (mc.player != null && mc.world != null && mc.interactionManager != null) {
         if (!mc.player.isUsingItem()) {
            this.n = 0;
         }

         this.B();
         if ((this.l.is("Grim") || this.l.is("SpaceTime"))) {
            this.m.a();
         } else {
            this.m.a(true);
         }
      } else {
         this.A();
         this.m.a(false);
         this.n = 0;
      }
   }

   @Override
   public void onEnable() {
      this.A();
      this.m.a(true);
      this.n = 0;
      this.o = this.l.get();
      this.p = mc.getNetworkHandler();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      flushBlink(Integer.MAX_VALUE);
      blinkActive = false;
      this.y();
      this.A();
      this.m.a(true);
      this.n = 0;
      this.p = null;
      super.onDisable();
   }


   private boolean selectedItem() {
      if (!enable || mc.player == null || !mc.player.isUsingItem()) return false;
      return switch (mc.player.getActiveItem().getUseAction()) {
         case EAT -> items.get("Еда");
         case DRINK -> items.get("Зелья");
         case BOW, CROSSBOW, SPEAR -> items.get("Лук");
         case BLOCK -> items.get("Щит");
         default -> false;
      };
   }
   @EventInit
   public void inputStrength(EventInput event) {
      if ((l.is("Обычный") || l.is("Блинк")) && selectedItem()) {
         event.setForward(event.getForward() * strength.get().floatValue());
         event.setStrafe(event.getStrafe() * strength.get().floatValue());
      }
   }
   private void tickBlink() {
      ClientPlayNetworkHandler network = mc.getNetworkHandler();
      if (network != blinkConnection) { blinkPackets.clear(); blinkActive = false; blinkTicks = 0; blinkConnection = network; }
      if (mc.player == null || mc.world == null || network == null) { blinkPackets.clear(); blinkActive = false; return; }
      if (l.is("Блинк") && selectedItem()) {
         if (!blinkActive) { blinkActive = true; blinkTicks = 0; }
         else if (++blinkTicks >= bufferLimit.get().intValue()) { flushBlink(Integer.MAX_VALUE); blinkActive = false; }
      } else {
         blinkActive = false;
         int limit = flushPerTick.get().intValue();
         flushBlink(limit <= 0 ? Integer.MAX_VALUE : Math.max(2, limit));
      }
   }
   private void flushBlink(int limit) {
      if (blinkConnection == null || blinkConnection != mc.getNetworkHandler()) { blinkPackets.clear(); return; }
      blinkReplaying = true;
      try { Packet<?> packet; while (limit-- > 0 && (packet = blinkPackets.poll()) != null) blinkConnection.sendPacket(packet); }
      finally { blinkReplaying = false; }
   }
   private void handleBlinkPacket(EventPacket event) {
      if (blinkReplaying || mc.player == null) return;
      Packet<?> packet = event.getPacket();
      if (!event.isSend()) {
         if (packet instanceof PlayerPositionLookS2CPacket) { blinkPackets.clear(); blinkActive = false; }
         else if (packet instanceof ExplosionS2CPacket || packet instanceof EntityVelocityUpdateS2CPacket velocity && velocity.getEntityId() == mc.player.getId()) {
            mc.execute(() -> { flushBlink(Integer.MAX_VALUE); blinkActive = false; });
         }
         return;
      }
      if (!l.is("Блинк") || !(blinkActive || !blinkPackets.isEmpty()) || event.isCancelled()) return;
      if (flushOnAttack.get() && packet instanceof PlayerInteractEntityC2SPacket) { flushBlink(Integer.MAX_VALUE); blinkActive = false; return; }
      boolean queue = packet instanceof PlayerMoveC2SPacket || packet instanceof ClientTickEndC2SPacket || packet instanceof PlayerInputC2SPacket;
      if (packet instanceof ClientCommandC2SPacket command) {
         queue = switch (command.getMode()) { case START_SPRINTING, STOP_SPRINTING -> true; default -> false; };
      }
      if (queue) { blinkPackets.offer(packet); event.cancel(); }
   }

   public boolean u() {
      return this.enable
         && this.v()
         && mc.player != null
         && this.w()
         && mc.player.input.hasForwardMovement()
         && !mc.player.horizontalCollision
         && !mc.player.collidedSoftly
         && mc.player.getHungerManager().getFoodLevel() > 6
         && !mc.player.isTouchingWater()
         && !mc.player.isSubmergedInWater()
         && !mc.player.isGliding()
         && !mc.player.hasVehicle();
   }

   private boolean w() {
      return this.u && this.A == this.z && this.x();
   }

   private boolean x() {
      ClientPlayerEntity var1 = mc.player;
      return var1 != null && var1.isUsingItem() && a(var1.getActiveItem().getUseAction());
   }

   private static boolean a(UseAction var0) {
      return var0 == UseAction.EAT || var0 == UseAction.DRINK || var0 == UseAction.BOW || var0 == UseAction.CROSSBOW;
   }

   private static boolean a(RegistryEntry<StatusEffect> var0) {
      return var0 == StatusEffects.SPEED
         || var0 == StatusEffects.SLOWNESS
         || var0 == StatusEffects.JUMP_BOOST
         || var0 == StatusEffects.LEVITATION
         || var0 == StatusEffects.SLOW_FALLING
         || var0 == StatusEffects.DOLPHINS_GRACE
         || var0 == StatusEffects.BLINDNESS;
   }

   @EventInit
   public void a(EventPacket var1) {
      handleBlinkPacket(var1);
      if (!StraxNoSlowState.replaying && !this.v) {
         if ((this.l.is("Grim") || this.l.is("SpaceTime"))) {
            this.m.a(var1);
         } else if (this.v()) {
            Packet var2 = var1.getPacket();
            if (!var1.isSend()) {
               this.b(var1);
            } else {
               if (var2 instanceof PlayerInteractItemC2SPacket var3) {
                  if (mc.player != null && a(mc.player.getStackInHand(var3.getHand()).getUseAction())) {
                     this.z++;
                     this.y = System.currentTimeMillis();
                  }
               } else if (var2 instanceof PlayerActionC2SPacket var4 && var4.getAction() == Action.RELEASE_USE_ITEM) {
                  if (this.u) {
                     this.y();
                  }
               } else if (var2 instanceof TeleportConfirmC2SPacket) {
                  if (this.u) {
                     this.y();
                  }
               } else if (var2 instanceof CommonPongC2SPacket var5) {
                  if (this.v) {
                     return;
                  }

                  Integer var6 = this.q.remove(var5.getParameter());
                  if (var6 != null && var6 == 1 && this.x()) {
                     if (this.u) {
                        this.z();
                     }

                     this.u = true;
                     this.A = this.z;
                     this.x = System.currentTimeMillis();
                     var1.cancel();
                     this.r.addLast(var5);
                     return;
                  }

                  if (var6 != null && this.u) {
                     this.y();
                     return;
                  }

                  if (this.u) {
                     var1.cancel();
                     this.r.addLast(var5);
                  }
               }
            }
         }
      }
   }

   private void b(EventPacket var1) {
      if (!mc.isOnThread()) {
         Packet var2 = var1.getPacket();
         if (var2 instanceof CommonPingS2CPacket var3) {
            int var4 = this.t;
            if (var4 != 0) {
               this.t = 0;
               if (this.q.size() > 64) {
                  this.q.clear();
               }

               this.q.put(var3.getParameter(), var4);
            }
         } else if (var2 instanceof GameJoinS2CPacket) {
            mc.execute(this::A);
         } else if (!(var2 instanceof PlayerPositionLookS2CPacket) && !(var2 instanceof PlayerRespawnS2CPacket)) {
            ClientPlayerEntity var10 = mc.player;
            if (var10 == null) {
               return;
            }

            if (var2 instanceof EntityTrackerUpdateS2CPacket var5) {
               if (var5.id() == var10.getId()) {
                  for (SerializedEntry var7 : var5.trackedValues()) {
                     if (var7.id() == LivingEntityAccessor.diadlo$livingFlags().id() && var7.value() instanceof Byte var8) {
                        this.t = (var8 & 1) != 0 ? 1 : 2;
                     }
                  }
               }
            } else if (!var1.isCancelled() && this.a(var2, var10)) {
               var1.cancel();
               mc.execute(() -> this.a(var2));
            }
         } else {
            mc.execute(this::y);
         }
      }
   }

   private boolean a(Packet<?> var1, ClientPlayerEntity var2) {
      int var3 = var2.getId();
      if (var1 instanceof EntityVelocityUpdateS2CPacket var9) {
         return var9.getEntityId() == var3;
      } else if (var1 instanceof ExplosionS2CPacket || var1 instanceof PlayerAbilitiesS2CPacket) {
         return true;
      } else if (var1 instanceof EntityStatusEffectS2CPacket var8) {
         return var8.getEntityId() == var3 && a(var8.getEffectId());
      } else if (var1 instanceof RemoveEntityStatusEffectS2CPacket var7) {
         return var7.entityId() == var3 && a(var7.effect());
      } else if (var1 instanceof BlockUpdateS2CPacket var6) {
         return a(var6.getPos(), var2);
      } else if (var1 instanceof ChunkDeltaUpdateS2CPacket var4) {
         boolean[] var5 = new boolean[]{false};
         var4.visitUpdates((var2x, var3x) -> {
            if (!var5[0] && a(var2x, var2)) {
               var5[0] = true;
            }
         });
         return var5[0];
      } else {
         return false;
      }
   }

   private static boolean a(BlockPos var0, ClientPlayerEntity var1) {
      return var1.squaredDistanceTo(var0.getX() + 0.5, var0.getY() + 0.5, var0.getZ() + 0.5) <= 16.0;
   }

   private void a(Packet<?> var1) {
      if (this.u) {
         this.s.addLast(var1);
      } else {
         this.b(var1);
      }
   }

   private void b(Packet<?> var1) {
      ClientPlayNetworkHandler var2 = mc.getNetworkHandler();
      if (var2 != null) {
         ((Packet<ClientPlayNetworkHandler>)var1).apply(var2);
      }
   }

   private void y() {
      if (this.u || !this.r.isEmpty() || !this.s.isEmpty()) {
         this.u = false;
         this.z();
      }
   }

   private void z() {
      ClientPlayNetworkHandler var1 = mc.getNetworkHandler();
      if (var1 == null) {
         this.r.clear();
         this.s.clear();
      } else {
         this.v = true;

         CommonPongC2SPacket var2;
         try {
            while ((var2 = this.r.pollFirst()) != null) {
               var1.sendPacket(var2);
            }
         } finally {
            this.v = false;
         }

         Packet<?> var2x;
         while ((var2x = this.s.pollFirst()) != null) {
            this.b(var2x);
         }
      }
   }

   private void A() {
      this.r.clear();
      this.s.clear();
      this.q.clear();
      this.t = 0;
      this.u = false;
   }

   private void B() {
      if (mc.player != null) {
         if (this.v()) {
            ClientPlayNetworkHandler var1 = mc.getNetworkHandler();
            if (var1 == null) {
               this.A();
            } else {
               ClientPlayerEntity var2 = mc.player;
               long var3 = System.currentTimeMillis();
               if (!var2.isUsingItem()) {
                  this.w = false;
               }

               if (this.u) {
                  if (var3 - this.x > 4000L) {
                     this.y();
                  } else if (this.u()) {
                     var2.setSprinting(true);
                  }
               } else if (!this.w && this.A != this.z && this.x() && mc.options.useKey.isPressed()) {
                  PlayerListEntry var5 = var1.getPlayerListEntry(var2.getUuid());
                  long var6 = var5 != null ? var5.getLatency() : 100L;
                  if (var3 - this.y > var6 + 150L) {
                     this.w = true;
                     Hand var8 = var2.getActiveHand();
                     mc.interactionManager.stopUsingItem(var2);
                     mc.interactionManager.interactItem(var2, var8);
                  }
               }
            }
         } else {
            if (this.u || !this.r.isEmpty() || !this.s.isEmpty()) {
               this.y();
            }
         }
      }
   }
}

