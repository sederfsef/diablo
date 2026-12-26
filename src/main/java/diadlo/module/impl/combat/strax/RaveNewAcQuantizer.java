package diadlo.module.impl.combat.strax;

import net.minecraft.client.MinecraftClient;
import java.util.concurrent.ThreadLocalRandom;

final class RaveNewAcQuantizer {
   private float a;

   public void a() {
      this.a = 0.0F;
   }

   public float a(float var1) {
      float var2 = sensitivityStep();
      if (var2 <= 0.0F) {
         var2 = 0.15F;
      }

      float var3 = var1 + this.a;
      float var4 = (float)Math.round(var3 / var2) * var2;
      this.a = var3 - var4;
      return var4;
   }
   private static float sensitivityStep() { var mc = MinecraftClient.getInstance(); double v = mc != null && mc.options != null ? mc.options.getMouseSensitivity().getValue() : .5; return (float)(Math.pow(v * .6F + .2F, 3) * 8 * .15); }
}
