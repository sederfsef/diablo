package diadlo.module.impl.combat.strax;

import java.util.Random;

public final class kn {
   public static final float a = 0.4F;
   public static final float b = 0.95F;
   public static final float c = 0.74F;
   public static final float d = 0.34F;
   public static final float e = 0.11F;
   public static final float f = 1.0F;
   public static final float g = 1.0F;
   public static final float h = 1.0F;
   public static final float i = 1.0F;
   public static final float j = 1.0F;
   public static final float k = 0.32F;
   public static final float l = 0.1F;
   public static final float m = 0.32F;
   public static final float n = 0.56F;
   public static final float o = 0.64F;
   public static final float p = 1.0F;
   public static final float q = 1.0F;
   public final float r;
   public final float s;
   public final float t;
   public final float u;
   public final float v;
   public final float w;
   public final float x;
   public final float y;
   public final float z;
   public final float A;
   public final float B;
   public final float C;
   public final float D;
   public final float E;
   public final float F;
   public final float G;
   public final float H;

   private kn(float[] var1) {
      this.r = var1[0];
      this.s = var1[1];
      this.t = var1[2];
      this.u = var1[3];
      this.v = var1[4];
      this.w = var1[5];
      this.x = var1[6];
      this.y = var1[7];
      this.z = var1[8];
      this.A = var1[9];
      this.B = var1[10];
      this.C = var1[11];
      this.D = var1[12];
      this.E = var1[13];
      this.F = var1[14];
      this.G = var1[15];
      this.H = var1[16];
   }

   public static kn a(long var0) {
      Random var2 = new Random(var0 ^ 6003370060466637133L);
      return new kn(
         new float[]{
            a(0.4F, var2),
            a(0.95F, var2),
            a(0.74F, var2),
            a(0.34F, var2),
            a(0.11F, var2),
            a(1.0F, var2),
            a(1.0F, var2),
            a(1.0F, var2),
            a(1.0F, var2),
            a(1.0F, var2),
            a(0.32F, var2),
            a(0.1F, var2),
            a(0.32F, var2),
            a(0.56F, var2),
            a(0.64F, var2),
            a(1.0F, var2),
            a(1.0F, var2)
         }
      );
   }

   public kn b(long var1) {
      Random var3 = new Random(var1 ^ 5064657631932600912L);
      float[] var4 = this.a();
      float[] var5 = new float[var4.length];

      for (int var6 = 0; var6 < var4.length; var6++) {
         var5[var6] = var4[var6] * (0.9F + var3.nextFloat() * 0.2F);
      }

      return new kn(var5);
   }

   public float[] a() {
      return new float[]{
         this.r, this.s, this.t, this.u, this.v, this.w, this.x, this.y, this.z, this.A, this.B, this.C, this.D, this.E, this.F, this.G, this.H
      };
   }

   public static float[] b() {
      return new float[]{0.4F, 0.95F, 0.74F, 0.34F, 0.11F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.32F, 0.1F, 0.32F, 0.56F, 0.64F, 1.0F, 1.0F};
   }

   private static float a(float var0, Random var1) {
      return var0 * (0.9F + var1.nextFloat() * 0.2F);
   }
}
