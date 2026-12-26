package diadlo.module.impl.combat.strax;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public final class km {
   private static final float a = 0.3F;
   private static final float b = 0.7F;
   private static final float c = 0.85F;
   private static final float d = 0.01F;
   private static final float e = 52.0F;
   private static final float f = 34.0F;
   private static final float g = 44.0F;
   private static final float h = 28.0F;
   private static final float i = 11.0F;
   private static final float j = 24.0F;
   private static final float k = 0.15F;
   private static final float l = 40.0F;
   private static final float m = 56.0F;
   private static final int n = 160;
   private static final int o = 80;
   private static final float p = 2.0F;
   private static final int q = 11;
   private static final int r = 15;
   private static final int s = 16;
   private static final int t = 22;
   private static final float u = 0.15F;
   private static final float v = 0.7F;
   private static final float w = 0.035F;
   private static final float x = 0.08F;
   private static final float y = 0.55F;
   private Random z = new Random(1L);
   private kn A = kn.a(1L);
   private kn B = this.A;
   private long C;
   private boolean D;
   private long E = Long.MIN_VALUE;
   private km.Phase F = km.Phase.a;
   private km.c G;
   private double H;
   private double I;
   private double J;
   private float K;
   private float L;
   private float M;
   private float N;
   private float O;
   private float P = 0.15F;
   private float Q;
   private float R;
   private float S;
   private float T;
   private float U;
   private float V;
   private float W;
   private float X;
   private float Y;
   private float Z;
   private float aa = 1.0F;
   private boolean ab;
   private int ac;
   private boolean ad;
   private int ae;
   private int af;
   private int ag;
   private km.MotionState ah = km.MotionState.b;
   private float ai;
   private float aj = 0.17F;
   private float ak;
   private float al;
   private float am;
   private float an;
   private int ao;
   private int ap;
   private float aq;
   private boolean ar;
   private boolean as;
   private int at;
   private int au;
   private float av;
   private float aw;
   private float ax;
   private float ay;
   private float az;
   private float aA;
   private int aB;
   private float aC = 1.0F;
   private float aD = 1.0F;
   private int aE;
   private float aF;
   private float aG;
   private float aH;
   private int aI;
   private int aJ;
   private int aK;
   private float aL;
   private float aM;
   private float aN;
   private float aO;
   private int aP;
   private int aQ;
   private int aR;
   private boolean aS;
   private final boolean[] aT = new boolean[160];
   private int aU;
   private int aV;
   private int aW;
   private boolean aX;
   private boolean aY;
   private int aZ;
   private int ba;
   private int bb;
   private float bc;
   private float bd;
   private float be;
   private int bf;
   private int bg;
   private int bh;
   private boolean bi;
   private int bj;
   private int bk;
   private int bl;
   private int bm;
   private int bn;
   private int bo;
   private int bp = Integer.MAX_VALUE;
   private int bq;
   private int br = Integer.MAX_VALUE;
   private int bs;
   private int bt;
   private int bu;
   private int bv;
   private int bw;
   private int bx;
   private float by;
   private float bz;
   private float bA;
   private float bB;
   private float bC;
   private float bD;
   private boolean bE;
   private int bF;
   private float bG;
   private float bH;
   private float bI = Float.MAX_VALUE;
   private float bJ;
   private int bK;
   private boolean bL;
   private float bM;
   private int bN = 10000;
   private int bO = -1;
   private boolean bP;
   private int bQ = -1;
   private final int[] bR = new int[4];
   private int bS;
   private int bT = 12;
   private int bU = -1;
   private int bV;
   private boolean bW;
   private boolean bX;
   private boolean bY;
   private float bZ;

   public km() {
      this(System.nanoTime() ^ ThreadLocalRandom.current().nextLong());
   }

   public km(long var1) {
      this.a(var1);
   }

   public void a() {
      this.a(System.nanoTime() ^ ThreadLocalRandom.current().nextLong());
   }

   public void a(long var1) {
      this.A = kn.a(var1);
      this.z = new Random(var1 * -7046029254386353131L + 5903417615272000437L);
      this.aV();
      this.b();
   }

   public void b() {
      this.D = false;
      this.E = Long.MIN_VALUE;
      this.F = km.Phase.a;
      this.aI = 0;
      this.aK = 0;
      this.Q = 0.0F;
      this.R = 0.0F;
      this.S = this.T = 0.0F;
      this.U = this.V = 0.0F;
      this.W = this.X = 0.0F;
      this.Y = this.Z = 0.0F;
      this.aP = 0;
      this.aQ = 0;
      this.aS = false;
      this.bE = false;
      this.bu = 0;
      this.ba();
      this.bO = -1;
      this.bP = false;
      this.ab = false;
      this.ac = 0;
      this.ad = false;
      this.bW = false;
      this.bX = false;
      this.bY = false;
      this.bZ = 0.0F;
      this.bL = false;
      this.bM = 0.0F;
      this.al = 0.0F;
      this.am = 0.0F;
      this.an = 0.0F;
      this.aW();
   }

   private void aV() {
      this.bk = 0;
      this.bl = 0;
      this.bm = 0;
      this.bn = 0;
      this.bo = 0;
      this.bp = Integer.MAX_VALUE;
      this.bq = 0;
      this.br = Integer.MAX_VALUE;
      this.bs = 0;
      this.bj = 0;
      this.bF = 0;
      this.bG = 0.0F;
      this.bH = 0.0F;
      this.bI = Float.MAX_VALUE;
      this.bJ = 0.0F;
      this.bK = 0;
      this.at = 0;
      this.au = 0;
      this.aq = 0.0F;
      this.bR[0] = 0;
      this.bR[1] = 0;
      this.bR[2] = 0;
      this.bR[3] = 0;
      this.bQ = -1;
      this.bS = 0;
      this.bN = 10000;
      this.bT = 12;
      this.bU = -1;
      this.bV = 0;
      this.bW = false;
      this.bX = false;
      this.bY = false;
      this.bZ = 0.0F;
      this.ae = 0;
      this.af = 0;
   }

   private void aW() {
      Arrays.fill(this.aT, false);
      this.aU = 0;
      this.aV = 0;
      this.aW = 0;
   }

   private void a(boolean var1) {
      if (this.aV < 160) {
         this.aV++;
      } else if (this.aT[this.aU]) {
         this.aW--;
      }

      this.aT[this.aU] = var1;
      if (var1) {
         this.aW++;
      }

      this.aU = (this.aU + 1) % 160;
   }

   private float aX() {
      return this.aV == 0 ? 0.2F : (float)this.aW / (float)this.aV;
   }

   public km.a a(long var1, km.c var3, double var4, double var6, double var8, float var10, float var11, float var12, boolean var13, float var14) {
      this.C++;
      if (var12 <= 1.0E-4F) {
         var12 = 0.15F;
      }

      this.P = var12;
      this.K = var10;
      this.L = a(var11, -90.0F, 90.0F);
      this.G = var3;
      this.H = var4;
      this.I = var6;
      this.J = var8;
      this.ar = false;
      this.as = false;
      this.aS = false;
      this.bE = false;
      this.ad = false;
      this.ab = false;
      this.ac = 0;
      this.S = 0.0F;
      this.T = 0.0F;
      this.U = 0.0F;
      this.V = 0.0F;
      this.W = 0.0F;
      this.X = 0.0F;
      this.Y = 0.0F;
      this.Z = 0.0F;
      this.bL = var13;
      this.bM = var14;
      this.bW = false;
      this.bX = false;
      this.bY = false;
      this.bZ = 0.0F;
      if (!this.D || var1 != this.E) {
         this.a(var1, var3);
      }

      this.d(var3.moving);
      this.bN = Math.min(this.bN + 1, 10000);
      this.c(var13);
      this.O = var13 ? 1.0F : a((var14 - 0.68F) / 0.24F, 0.0F, 1.0F);
      this.d(this.O);
      this.bb();
      if (this.aI > 0) {
         this.aI--;
         this.Q = 0.0F;
         this.R = 0.0F;
         this.F = km.Phase.b;
         this.bc();
         return this.bo();
      } else {
         if (this.F == km.Phase.b) {
            float[] var15 = this.bc();
            float var16 = e(var15[0] - this.K);
            float var17 = var15[1] - this.L;
            if (Math.hypot((double)var16, (double)var17) > 11.0) {
               this.b(var16, var17);
            } else {
               this.c(var16, var17);
            }
         }

         if (this.F != km.Phase.e) {
            this.bt = Math.max(0, this.bt - 1);
         }

         if (this.O > 0.25F) {
            this.ba();
         }

         if (this.bf > 0 && this.F != km.Phase.e) {
            this.bf--;
         }

         boolean var21 = this.F == km.Phase.d && !this.aX && !this.aY;
         if (var21) {
            this.be();
         }

         float[] var22 = this.bc();
         if (this.F == km.Phase.d && !this.aX && !this.aY && this.O < 0.1F) {
            float var23 = e(var22[0] - this.K);
            float var18 = var22[1] - this.L;
            if (Math.hypot((double)var23, (double)var18) > 24.0) {
               this.ba();
               this.b(var23, var18);
            }
         }

         boolean var24 = this.F == km.Phase.d && !this.aX && !this.aY;
         if (var24) {
            if (this.aP > 0) {
               this.aP--;
               this.aS = true;
            } else {
               this.aQ++;
               if (this.aQ >= this.bl()) {
                  float var25 = this.aX();
                  boolean var19 = this.aV >= 80;
                  if (var19 && var25 > 0.24F) {
                     this.aQ = 0;
                     this.aR = this.bk();
                  } else {
                     boolean var20;
                     if (var19 && var25 < 0.2F) {
                        var20 = this.z.nextFloat() < 0.85F;
                     } else {
                        var20 = this.z.nextFloat() < this.B.B;
                     }

                     this.aP = var20 ? 2 : 1;
                     this.aQ = 0;
                     this.aR = this.bk();
                     this.aP--;
                     this.aS = true;
                  }
               }
            }
         } else {
            this.aP = 0;
            this.aS = false;
            this.aQ = 0;
         }

         if (this.F == km.Phase.d && !this.aS && !this.aX && !this.aY && this.O < 0.05F && this.bt <= 0 && !var13 && var14 < 0.72F) {
            this.aY();
         }

         if (this.F == km.Phase.e) {
            this.b(this.O);
         } else if (this.F == km.Phase.c) {
            this.a(this.O);
         } else if (this.aS) {
            this.a(0.0F, 0.0F, 0, true);
            this.a(this.bc(), this.O);
         } else {
            this.a(this.O, var22, var13, var14);
         }

         this.b(var13);
         return this.bo();
      }
   }

   private void b(boolean var1) {
      float[] var2 = this.bc();
      float var3 = e(var2[0] + this.aF - this.K);
      float var4 = var2[1] + this.aG - this.L;
      this.bZ = (float)Math.hypot((double)var3, (double)var4);
      this.bY = this.a(this.K, this.L);
      this.bX = this.bZ <= 2.0F && this.bY;
      this.bW = this.c() == null;
   }

   private boolean a(float var1, float var2) {
      double var3 = Math.toRadians((double)var1);
      double var5 = Math.toRadians((double)var2);
      double var7 = Math.cos(var5);
      double var9 = -Math.sin(var3) * var7;
      double var11 = -Math.sin(var5);
      double var13 = Math.cos(var3) * var7;
      double var15 = this.G.b() - this.G.e();
      double var17 = this.G.b() + this.G.e();
      double var19 = this.G.c() - this.G.f();
      double var21 = this.G.c() + this.G.f();
      double var23 = this.G.d() - this.G.g();
      double var25 = this.G.d() + this.G.g();
      if (this.H >= var15 && this.H <= var17 && this.I >= var19 && this.I <= var21 && this.J >= var23 && this.J <= var25) {
         return true;
      } else {
         double var27 = 0.0;
         double var29 = Double.POSITIVE_INFINITY;
         double[] var31 = new double[]{this.H, this.I, this.J};
         double[] var32 = new double[]{var9, var11, var13};
         double[] var33 = new double[]{var15, var19, var23};
         double[] var34 = new double[]{var17, var21, var25};

         for (int var35 = 0; var35 < 3; var35++) {
            if (Math.abs(var32[var35]) < 1.0E-9) {
               if (var31[var35] < var33[var35] || var31[var35] > var34[var35]) {
                  return false;
               }
            } else {
               double var36 = 1.0 / var32[var35];
               double var38 = (var33[var35] - var31[var35]) * var36;
               double var40 = (var34[var35] - var31[var35]) * var36;
               if (var38 > var40) {
                  double var42 = var38;
                  var38 = var40;
                  var40 = var42;
               }

               var27 = Math.max(var27, var38);
               var29 = Math.min(var29, var40);
               if (var27 > var29) {
                  return false;
               }
            }
         }

         return var29 >= 0.0;
      }
   }

   private void a(long var1, km.c var3) {
      this.E = var1;
      this.D = true;
      this.B = this.A.b(this.z.nextLong());
      this.F = km.Phase.b;
      this.aI = 1 + this.z.nextInt(3);
      this.aJ = this.aI;
      this.aK = 0;
      this.aL = 0.0F;
      this.aM = 0.0F;
      this.aN = 0.0F;
      this.aO = 0.0F;
      this.Q = 0.0F;
      this.R = 0.0F;
      this.aP = 0;
      this.aQ = 0;
      this.aR = this.bk();
      this.aS = false;
      this.ba();
      this.bf = 0;
      this.bu = 0;
      this.bv = 0;
      this.bw = 0;
      this.bx = 0;
      this.by = 0.0F;
      this.bz = 0.0F;
      this.bA = 0.0F;
      this.bB = 0.0F;
      this.bC = 0.0F;
      this.bD = 0.0F;
      this.bE = false;
      this.bt = Math.max(30, Math.round((float)(70 + this.z.nextInt(56)) * this.B.G));
      this.bO = -1;
      this.bP = false;
      this.bT = this.bn();
      this.bW = false;
      this.bX = false;
      this.bY = false;
      this.bZ = 0.0F;
      this.ag = var3.moving ? 6 : 0;
      this.ah = a(this.ag > 0, this.z.nextFloat());
      this.bg();
      this.ao = this.bi();
      this.ap = this.bj();
      this.aq = 0.0F;
      this.av = 0.0F;
      this.aw = 0.0F;
      this.ax = 0.0F;
      this.ay = 0.0F;
      this.az = (this.z.nextFloat() * 2.0F - 1.0F) * 1.15F * this.B.x;
      this.aA = (this.z.nextFloat() * 2.0F - 1.0F) * 0.75F * this.B.x;
      this.aB = 24 + this.z.nextInt(28);
      this.aC = 1.0F;
      this.aD = 1.0F;
      this.aE = 28 + this.z.nextInt(30);
      this.aH = 0.0F;
      this.aF = 0.0F;
      this.aG = 0.0F;
   }

   private void b(float var1, float var2) {
      this.F = km.Phase.c;
      this.aK = 0;
      this.aL = var1;
      this.aM = var2;
      this.aN = Math.max(Math.abs(var1), 0.5F);
      this.aO = Math.max(Math.abs(var2), 0.3F);
      this.aP = 0;
      this.aS = false;
   }

   private void c(float var1, float var2) {
      this.F = km.Phase.d;
      this.aQ = 0;
      this.aR = this.bk();
      this.aP = 0;
      this.aN = Math.max(Math.abs(var1), 0.5F);
      this.aO = Math.max(Math.abs(var2), 0.3F);
   }

   private void a(float var1) {
      this.ad = true;
      float[] var2 = this.bc();
      float var3 = var2[0] + this.aF;
      float var4 = a(var2[1] + this.aG, -90.0F, 90.0F);
      float var5 = e(var3 - this.K);
      float var6 = var4 - this.L;
      float var7 = 0.84F + this.z.nextFloat() * 0.32F;
      this.aa = var7;
      float var8 = this.B.t * var7;
      float var9 = a(var5 * var8, -44.0F, 44.0F);
      float var10 = a(var6 * var8 * this.B.s, -28.0F, 28.0F);
      this.a(var9, var10, 0, false);
      this.aK++;
      float[] var11 = this.bc();
      float var12 = e(var11[0] + this.aF - this.K);
      float var13 = var11[1] + this.aG - this.L;
      float var14 = (float)Math.hypot((double)var12, (double)var13);
      float var15 = (float)Math.hypot((double)this.aL, (double)this.aM);
      this.aN = Math.max(Math.abs(var12), this.aN * 0.965F);
      this.aO = Math.max(Math.abs(var13), this.aO * 0.965F);
      if (var14 <= Math.max(2.6F, var15 * 0.1F) || this.aK >= 9) {
         this.F = km.Phase.d;
         this.aQ = 0;
         this.aR = this.bk();
         this.aP = 0;
         this.aS = false;
      }
   }

   private void a(float var1, float[] var2, boolean var3, float var4) {
      float var5 = var2[0] + this.aF;
      float var6 = a(var2[1] + this.aG, -90.0F, 90.0F);
      float var7 = e(var5 - this.K);
      float var8 = var6 - this.L;
      if (!this.aX && !this.aY && var1 <= 0.05F && !var3 && var4 < 0.3F && this.bf <= 0) {
         float var9 = Math.max(0.45F, this.aN * 0.07F);
         float var10 = Math.max(0.35F, this.aO * 0.09F);
         boolean var11 = Math.abs(var7) > 0.2F && Math.abs(var7) <= var9;
         boolean var12 = Math.abs(var8) <= var10;
         boolean var13 = Math.signum(this.Q) == Math.signum(var7) || Math.abs(this.Q) < 0.4F;
         if (var11 && var12 && var13 && this.z.nextFloat() < this.B.D) {
            this.d(var7, var8);
         }
      }

      float var18 = var5 + this.bc;
      float var19 = var6 + this.bd;
      float var20 = e(var18 - this.K);
      float var21 = var19 - this.L;
      byte var22 = 0;
      float var14;
      float var15;
      if (!this.aX && !this.aY) {
         float var25 = this.bd();
         float var27 = this.B.r * var25;
         var14 = var20 * var27;
         var15 = var21 * var27 * this.B.s;
         if (var1 <= 0.05F && Math.abs(var14) > 1.0E-4F && Math.abs(var15) > 1.0E-4F) {
            this.ae++;
            if (this.z.nextFloat() < this.B.C) {
               this.af++;
               if (Math.abs(var14) <= Math.abs(var15)) {
                  var22 = 1;
               } else {
                  var22 = 2;
               }
            }
         }
      } else {
         float var16 = this.aX ? this.B.E : this.B.F;
         float var17 = var16 * (0.92F + this.z.nextFloat() * 0.16F);
         var14 = var20 * var17;
         var15 = var21 * var17 * this.B.s;
      }

      var14 = a(var14, -44.0F, 44.0F);
      var15 = a(var15, -28.0F, 28.0F);
      this.a(var14, var15, var22, false);
      if (!this.aX && !this.aY) {
         float var26 = e(var5 - this.K);
         float var28 = var6 - this.L;
         this.aN = Math.max(Math.abs(var26), this.aN * 0.965F);
         this.aO = Math.max(Math.abs(var28), this.aO * 0.965F);
      } else {
         this.c(var5);
      }
   }

   private void b(float var1) {
      float[] var2 = this.bc();
      float var3 = var2[0] + this.aF;
      float var4 = a(var2[1] + this.aG, -90.0F, 90.0F);
      float var5 = this.a(this.bu);
      float var6 = var3 + this.by * var5;
      float var7 = a(var4 + this.bz * var5, -89.5F, 89.5F);
      float var8 = e(var6 - this.K);
      float var9 = var7 - this.L;
      float var10 = this.B.t * (0.92F + this.z.nextFloat() * 0.16F);
      float var11 = a(var8 * var10, -44.0F, 44.0F);
      float var12 = a(var9 * var10 * this.B.s, -28.0F, 28.0F);
      this.bE = true;
      this.a(var11, var12, 0, false);
      float var13 = Math.abs(e(this.K - var2[0]));
      this.bC = Math.max(this.bC, var13);
      this.bD = Math.max(this.bD, Math.abs(this.L - var2[1]));
      this.bu++;
      int var14 = this.bv + this.bw + this.bx;
      if (this.bu >= var14) {
         this.F = km.Phase.d;
         this.bG = this.bA;
         this.bH = this.bC;
         this.bI = Math.min(this.bI, this.bC);
         this.bJ = Math.max(this.bJ, this.bC);
         this.bt = Math.max(50, Math.round((float)(80 + this.z.nextInt(58)) * this.B.G));
         this.aQ = 0;
         this.aR = this.bk();
         this.aN = Math.max(this.aN, var13);
         this.aO = Math.max(this.aO, 2.0F);
      }
   }

   private float a(int var1) {
      if (var1 < this.bv) {
         return ((float)var1 + 1.0F) / (float)this.bv;
      } else if (var1 < this.bv + this.bw) {
         return 1.0F;
      } else {
         int var2 = var1 - this.bv - this.bw;
         return Math.max(0.0F, 1.0F - ((float)var2 + 1.0F) / (float)this.bx);
      }
   }

   private void aY() {
      if (!this.bL && !(this.bM >= 0.72F) && !(this.O >= 0.05F)) {
         this.F = km.Phase.e;
         this.aP = 0;
         this.aS = false;
         this.ba();
         float var1 = this.z.nextBoolean() ? 1.0F : -1.0F;
         this.bA = 40.0F + this.z.nextFloat() * 16.0F;
         this.by = var1 * this.bA;
         this.bB = 6.0F + this.z.nextFloat() * 8.0F;
         this.bz = (this.z.nextBoolean() ? 1.0F : -1.0F) * this.bB;
         this.bv = 2 + this.z.nextInt(2);
         this.bw = 2 + this.z.nextInt(3);
         this.bx = 3 + this.z.nextInt(3);
         this.bu = 0;
         this.bC = 0.0F;
         this.bD = 0.0F;
         this.bF++;
      } else {
         this.bK++;
      }
   }

   private void d(float var1, float var2) {
      float var3 = a(this.aN * (0.03F + this.z.nextFloat() * 0.03F), 0.35F, 2.2F);
      float var4 = a(this.aO * (0.02F + this.z.nextFloat() * 0.03F), 0.18F, 1.3F);
      float var5 = var1 != 0.0F ? Math.signum(var1) : (this.Q != 0.0F ? Math.signum(this.Q) : (this.z.nextBoolean() ? 1.0F : -1.0F));
      float var6 = var2 != 0.0F ? Math.signum(var2) : (this.z.nextBoolean() ? 1.0F : -1.0F);
      this.bc = var5 * var3;
      this.bd = var6 * var4;
      this.be = var1;
      this.bi = false;
      this.aX = true;
      this.aY = false;
      this.aZ = 2 + this.z.nextInt(3);
      this.bg = 0;
      this.bh = 0;
      this.bk++;
      this.bj++;
   }

   private void c(float var1) {
      float var2 = e(var1 - this.K);
      if (!this.bi && (Math.abs(var2) <= 0.05F || Math.signum(var2) != Math.signum(this.be))) {
         this.bi = true;
      }

      if (this.aX) {
         this.bg++;
         this.aZ--;
         if (this.aZ <= 0) {
            this.aX = false;
            this.bc = 0.0F;
            this.bd = 0.0F;
            this.aY = true;
            this.bb = 2 + this.z.nextInt(3);
            this.ba = this.bb;
         }
      } else if (this.aY) {
         this.bh++;
         this.ba--;
         if (this.ba <= 0) {
            this.aZ();
         }
      }
   }

   private void aZ() {
      this.aY = false;
      this.bc = 0.0F;
      this.bd = 0.0F;
      this.ba = 0;
      this.bl++;
      if (this.bi) {
         this.bm++;
      }

      this.bn = this.bn + this.bg;
      this.bo = this.bo + this.bh;
      this.bp = Math.min(this.bp, this.bg);
      this.bq = Math.max(this.bq, this.bg);
      this.br = Math.min(this.br, this.bh);
      this.bs = Math.max(this.bs, this.bh);
      this.bf = 24 + this.z.nextInt(36);
   }

   private void ba() {
      this.aX = false;
      this.aY = false;
      this.bc = 0.0F;
      this.bd = 0.0F;
      this.aZ = 0;
      this.ba = 0;
   }

   private void a(float[] var1, float var2) {
      float var3 = var1[0] + this.aF;
      float var4 = a(var1[1] + this.aG, -90.0F, 90.0F);
      float var5 = e(var3 - this.K);
      float var6 = var4 - this.L;
      this.aN = Math.max(Math.abs(var5), this.aN * 0.965F);
      this.aO = Math.max(Math.abs(var6), this.aO * 0.965F);
   }

   private void c(boolean var1) {
      if (var1) {
         if (this.bO < 0) {
            int var2 = this.bm();
            this.bO = var2;
            this.bQ = var2;
            this.bR[var2]++;
         }

         if (this.bO > 0) {
            this.bO--;
            this.bP = true;
         } else {
            this.bP = false;
         }
      } else {
         this.bO = -1;
         this.bP = false;
      }
   }

   private void a(float var1, float var2, int var3, boolean var4) {
      if (var3 == 1) {
         var1 = 0.0F;
      } else if (var3 == 2) {
         var2 = 0.0F;
      }

      this.Q = 0.3F * this.Q + 0.7F * var1;
      this.R = 0.3F * this.R + 0.7F * var2;
      this.S = var1;
      this.T = var2;
      this.U = this.Q;
      this.V = this.R;
      float var5 = this.Q;
      float var6 = this.R;
      if (var4 || var3 == 1) {
         var5 = 0.0F;
      }

      if (var4 || var3 == 2) {
         var6 = 0.0F;
      }

      var5 = a(var5, -52.0F, 52.0F);
      var6 = a(var6, -34.0F, 34.0F);
      this.W = var5;
      this.X = var6;
      float var7 = this.P;
      int var8 = Math.round(var5 / var7);
      float var9 = (float)var8 * var7;
      int var10 = Math.round(var6 / var7);
      int var11 = Math.max(0, (int)Math.floor((double)((90.0F - this.L) / var7 + 1.0E-4F)));
      int var12 = Math.max(0, (int)Math.floor((double)((this.L + 90.0F) / var7 + 1.0E-4F)));
      var10 = Math.max(-var12, Math.min(var11, var10));
      float var13 = (float)var10 * var7;
      this.K += var9;
      this.L = a(this.L + var13, -90.0F, 90.0F);
      this.Y = var9;
      this.Z = var13;
      this.ab = var3 != 0;
      this.ac = var3;
   }

   private void bb() {
      this.al = a(this.al * 0.7F + (this.z.nextFloat() * 2.0F - 1.0F) * 0.035F, -0.08F, 0.08F);
      this.am = a(this.am * 0.7F + (this.z.nextFloat() * 2.0F - 1.0F) * 0.035F, -0.08F, 0.08F);
      this.an = a(this.an * 0.7F + (this.z.nextFloat() * 2.0F - 1.0F) * 0.035F, -0.08F, 0.08F);
   }

   private float[] bc() {
      float var1 = a(this.ai + this.al, -1.0F, 1.0F);
      float var2 = a(this.aj + this.am, -1.0F, 1.0F);
      float var3 = a(this.ak + this.an, -1.0F, 1.0F);
      double var4 = this.G.b() + (double)var1 * this.G.e();
      double var6 = this.G.c() + (double)var2 * this.G.f();
      double var8 = this.G.d() + (double)var3 * this.G.g();
      double var10 = var4 - this.H;
      double var12 = var6 - this.I;
      double var14 = var8 - this.J;
      double var16 = Math.hypot(var10, var14);
      float var18 = var16 < 1.0E-4 ? this.K : (float)Math.toDegrees(Math.atan2(var14, var10)) - 90.0F;
      float var19 = (float)(-Math.toDegrees(Math.atan2(var12, Math.max(var16, 1.0E-4))));
      var19 = a(var19, -90.0F, 90.0F);
      this.M = var18;
      this.N = var19;
      return new float[]{var18, var19};
   }

   private void d(float var1) {
      this.av = this.av * 0.85F + (this.z.nextFloat() * 2.0F - 1.0F) * 0.01F;
      this.aw = this.aw * 0.85F + (this.z.nextFloat() * 2.0F - 1.0F) * 0.01F;
      if (--this.aB <= 0) {
         this.az = (this.z.nextFloat() * 2.0F - 1.0F) * 1.15F * this.B.x;
         this.aA = (this.z.nextFloat() * 2.0F - 1.0F) * 0.75F * this.B.x;
         this.aB = 24 + this.z.nextInt(28);
      }

      this.ax = this.ax + (this.az - this.ax) * 0.06F;
      this.ay = this.ay + (this.aA - this.ay) * 0.06F;
      if (--this.aE <= 0) {
         this.aD = 1.0F + (this.z.nextFloat() * 2.0F - 1.0F) * 0.14F;
         this.aE = 30 + this.z.nextInt(36);
      }

      this.aC = this.aC + (this.aD - this.aC) * 0.05F;
      float var2 = (1.0F - 0.45F * var1) * this.B.w;
      this.aF = a((this.av * 100.0F + this.ax) * var2, -2.5F, 2.5F);
      this.aG = a((this.aw * 76.0F + this.ay) * var2, -1.6F, 1.6F);
   }

   private float bd() {
      this.aH = a(this.aH * 0.72F + (this.z.nextFloat() * 2.0F - 1.0F) * 0.3F, -1.1F, 1.1F);
      float var1 = 1.0F + this.aH * this.B.u;
      float var2 = this.z.nextFloat();
      if (var2 < this.B.v) {
         var1 *= 1.18F;
      } else if (var2 < this.B.v * 2.0F) {
         var1 *= 0.82F;
      }

      var1 *= this.aC;
      this.aa = a(var1, 0.45F, 1.65F);
      return this.aa;
   }

   private void d(boolean var1) {
      if (var1) {
         this.ag = 6;
      } else if (this.ag > 0) {
         this.ag--;
      }
   }

   private void be() {
      if (--this.ap <= 0) {
         float var1 = this.ai;
         float var2 = this.aj;
         float var3 = this.ak;
         this.ah = a(this.ag > 0, this.z.nextFloat());
         this.bg();
         this.ao = this.bi();
         this.ap = this.bj();
         this.as = true;
         this.ar = true;
         this.au++;
         this.at++;
         this.aq = b(var1 - this.ai, var2 - this.aj, var3 - this.ak);
      } else if (--this.ao <= 0) {
         this.bf();
         this.ao = this.bi();
      }
   }

   private void bf() {
      boolean var1 = this.z.nextFloat() < 0.15F;
      float var2 = var1 ? 0.07F + this.z.nextFloat() * 0.07F : 0.02F + this.z.nextFloat() * 0.04F;
      float var3 = (float)this.z.nextGaussian();
      float var4 = (float)this.z.nextGaussian() * 0.85F;
      float var5 = (float)this.z.nextGaussian();
      float var6 = (float)Math.sqrt((double)(var3 * var3 + var4 * var4 + var5 * var5));
      if (var6 < 1.0E-4F) {
         var3 = 1.0F;
         var4 = 0.0F;
         var5 = 0.0F;
         var6 = 1.0F;
      }

      float var7 = var3 / var6 * var2;
      float var8 = var4 / var6 * var2;
      float var9 = var5 / var6 * var2;
      if (this.ai + var7 > this.ah.f || this.ai + var7 < -this.ah.f) {
         var7 = -var7;
      }

      if (this.ak + var9 > this.ah.g || this.ak + var9 < -this.ah.g) {
         var9 = -var9;
      }

      if (this.aj + var8 > this.ah.e || this.aj + var8 < this.ah.d) {
         var8 = -var8;
      }

      float var10 = this.ai;
      float var11 = this.aj;
      float var12 = this.ak;
      this.ai = a(this.ai + var7, -this.ah.f, this.ah.f);
      this.aj = a(this.aj + var8, this.ah.d, this.ah.e);
      this.ak = a(this.ak + var9, -this.ah.g, this.ah.g);
      this.ar = true;
      this.at++;
      this.aq = b(this.ai - var10, this.aj - var11, this.ak - var12);
   }

   private void bg() {
      this.ai = this.bh() * this.ah.f;
      this.ak = this.bh() * this.ah.g;
      this.aj = a(this.ah.h + this.bh() * (this.ah.e - this.ah.d) * 0.5F, this.ah.d, this.ah.e);
   }

   public static km.MotionState a(boolean var0, float var1) {
      if (var0) {
         if (var1 < 0.55F) {
            return km.MotionState.a;
         } else {
            return var1 < 0.9F ? km.MotionState.b : km.MotionState.c;
         }
      } else if (var1 < 0.68F) {
         return km.MotionState.b;
      } else {
         return var1 < 0.8F ? km.MotionState.a : km.MotionState.c;
      }
   }

   private float bh() {
      return this.z.nextFloat() + this.z.nextFloat() - 1.0F;
   }

   private int bi() {
      return Math.max(3, Math.round((4.0F + (float)this.z.nextInt(6)) * this.B.y));
   }

   private int bj() {
      return Math.max(12, Math.round((16.0F + (float)this.z.nextInt(20)) * this.B.z));
   }

   private int bk() {
      return Math.max(2, Math.round((3.0F + (float)this.z.nextInt(5)) * this.B.A));
   }

   private int bl() {
      if (this.aV < 80) {
         return this.aR;
      } else {
         float var1 = this.aX();
         if (var1 < 0.19F) {
            return Math.max(4, this.aR - 2);
         } else {
            return var1 < 0.205F ? Math.max(4, this.aR - 1) : this.aR;
         }
      }
   }

   private int bm() {
      int var1 = (int)(this.z.nextFloat() * 4.0F * this.B.H);
      return Math.max(0, Math.min(3, var1));
   }

   private int bn() {
      if (this.z.nextFloat() < 0.15F) {
         this.bV++;
         return 16 + this.z.nextInt(7);
      } else {
         return 11 + this.z.nextInt(5);
      }
   }

   private km.a bo() {
      this.bW = this.c() == null;
      this.a(this.Y == 0.0F && this.Z == 0.0F);
      return new km.a(this.K, this.L, this.Y, this.Z, this.F, this.d(), this.ab, this.c());
   }

   public String c() {
      if (this.F == km.Phase.b) {
         return "spacetime: реакция";
      } else if (this.bE || this.F == km.Phase.e) {
         return "spacetime: промах";
      } else if (this.F == km.Phase.c || this.ad) {
         return "spacetime: флик";
      } else if (this.bP) {
         return "spacetime: пауза клика";
      } else if (!this.bL) {
         return "spacetime: кулдаун";
      } else if (this.F != km.Phase.d) {
         return "spacetime: фаза";
      } else if (this.bN < this.bT) {
         return "spacetime: интервал";
      } else {
         return !this.bX ? "spacetime: прицел" : null;
      }
   }

   public boolean d() {
      return this.c() != null;
   }

   public boolean b(long var1) {
      return !this.c(var1) || this.c() != null;
   }

   public boolean c(long var1) {
      return this.D && this.E == var1;
   }

   public void e() {
      this.bS++;
      this.bU = this.bN;
      this.bN = 0;
      this.bO = -1;
      this.bP = false;
      this.bT = this.bn();
      this.bW = false;
      this.bX = false;
   }

   public kn f() {
      return this.A;
   }

   public kn g() {
      return this.B;
   }

   public km.Phase h() {
      return this.F;
   }

   public long i() {
      return this.E;
   }

   public float j() {
      return this.K;
   }

   public float k() {
      return this.L;
   }

   public float l() {
      return this.M;
   }

   public float m() {
      return this.N;
   }

   public float n() {
      return this.O;
   }

   public int o() {
      return this.aI;
   }

   public int p() {
      return this.aJ;
   }

   public int q() {
      return this.aK;
   }

   public float r() {
      return this.aN;
   }

   public float s() {
      return this.aO;
   }

   public km.MotionState t() {
      return this.ah;
   }

   public int u() {
      return this.ag;
   }

   public float v() {
      return this.ai;
   }

   public float w() {
      return this.aj;
   }

   public float x() {
      return this.ak;
   }

   public int y() {
      return this.ao;
   }

   public int z() {
      return this.ap;
   }

   public float A() {
      return this.aq;
   }

   public boolean B() {
      return this.ar;
   }

   public boolean C() {
      return this.as;
   }

   public int D() {
      return this.at;
   }

   public int E() {
      return this.au;
   }

   public float F() {
      return this.aF;
   }

   public float G() {
      return this.aG;
   }

   public float H() {
      return this.av;
   }

   public float I() {
      return this.aw;
   }

   public float J() {
      return this.ax;
   }

   public float K() {
      return this.ay;
   }

   public float L() {
      return this.aC;
   }

   public float M() {
      return this.aH;
   }

   public float N() {
      return this.S;
   }

   public float O() {
      return this.T;
   }

   public float P() {
      return this.U;
   }

   public float Q() {
      return this.V;
   }

   public float R() {
      return this.W;
   }

   public float S() {
      return this.X;
   }

   public float T() {
      return this.aa;
   }

   public boolean U() {
      return this.ab;
   }

   public int V() {
      return this.ac;
   }

   public boolean W() {
      return this.ad;
   }

   public int X() {
      return this.ae;
   }

   public int Y() {
      return this.af;
   }

   public boolean Z() {
      return this.aS;
   }

   public int aa() {
      return this.aP;
   }

   public boolean ab() {
      return this.aX;
   }

   public boolean ac() {
      return this.aY;
   }

   public float ad() {
      return this.bc;
   }

   public float ae() {
      return this.bd;
   }

   public int af() {
      return this.bk;
   }

   public int ag() {
      return this.bl;
   }

   public int ah() {
      return this.bm;
   }

   public int ai() {
      return this.bn;
   }

   public int aj() {
      return this.bo;
   }

   public int ak() {
      return this.bp == Integer.MAX_VALUE ? 0 : this.bp;
   }

   public int al() {
      return this.bq;
   }

   public int am() {
      return this.br == Integer.MAX_VALUE ? 0 : this.br;
   }

   public int an() {
      return this.bs;
   }

   public int ao() {
      return this.bt;
   }

   public int ap() {
      return this.bF;
   }

   public boolean aq() {
      return this.F == km.Phase.e;
   }

   public boolean ar() {
      return this.bE;
   }

   public int as() {
      return this.bu;
   }

   public float at() {
      return this.by;
   }

   public float au() {
      return this.bz;
   }

   public float av() {
      return this.bA;
   }

   public float aw() {
      return this.bB;
   }

   public float ax() {
      return this.bC;
   }

   public float ay() {
      return this.bD;
   }

   public float az() {
      return this.bG;
   }

   public float aA() {
      return this.bH;
   }

   public float aB() {
      return this.bI == Float.MAX_VALUE ? 0.0F : this.bI;
   }

   public float aC() {
      return this.bJ;
   }

   public int aD() {
      return this.bK;
   }

   public int aE() {
      return this.bQ;
   }

   public boolean aF() {
      return this.bP;
   }

   public int[] aG() {
      return (int[])this.bR.clone();
   }

   public int aH() {
      return this.bN;
   }

   public int aI() {
      return this.bS;
   }

   public int aJ() {
      return this.bT;
   }

   public int aK() {
      return this.bU;
   }

   public int aL() {
      return this.bV;
   }

   public boolean aM() {
      return this.bW;
   }

   public boolean aN() {
      return this.bX;
   }

   public boolean aO() {
      return this.bY;
   }

   public float aP() {
      return this.bZ;
   }

   public float aQ() {
      return this.al;
   }

   public float aR() {
      return this.am;
   }

   public float aS() {
      return this.an;
   }

   public float aT() {
      return this.P;
   }

   public long aU() {
      return this.C;
   }

   private static float a(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static float e(float var0) {
      float var1 = var0 % 360.0F;
      if (var1 >= 180.0F) {
         var1 -= 360.0F;
      }

      if (var1 < -180.0F) {
         var1 += 360.0F;
      }

      return var1;
   }

   private static float b(float var0, float var1, float var2) {
      return (float)Math.sqrt((double)(var0 * var0 + var1 * var1 + var2 * var2));
   }

   public static record a(float yaw, float pitch, float deltaYaw, float deltaPitch, km.Phase phase, boolean attackBlocked, boolean decoupled, String blockReason) {
      public float a() {
         return this.yaw;
      }

      public float b() {
         return this.pitch;
      }

      public float c() {
         return this.deltaYaw;
      }

      public float d() {
         return this.deltaPitch;
      }

      public km.Phase e() {
         return this.phase;
      }

      public boolean f() {
         return this.attackBlocked;
      }

      public boolean g() {
         return this.decoupled;
      }

      public String h() {
         return this.blockReason;
      }
   }

   public static enum Phase {
      a,
      b,
      c,
      d,
      e;
   }

   public static record c(long id, double centerX, double centerY, double centerZ, double halfX, double halfY, double halfZ, boolean moving) {

      public long a() {
         return this.id;
      }

      public double b() {
         return this.centerX;
      }

      public double c() {
         return this.centerY;
      }

      public double d() {
         return this.centerZ;
      }

      public double e() {
         return this.halfX;
      }

      public double f() {
         return this.halfY;
      }

      public double g() {
         return this.halfZ;
      }

      public boolean h() {
         return this.moving;
      }
   }

   public static enum MotionState {
      a(-0.48F, -0.22F, 0.36F, 0.36F, -0.35F),
      b(-0.08F, 0.42F, 0.42F, 0.42F, 0.17F),
      c(0.6F, 0.88F, 0.34F, 0.34F, 0.74F);

      public final float d;
      public final float e;
      public final float f;
      public final float g;
      public final float h;

      private MotionState(float var3, float var4, float var5, float var6, float var7) {
         this.d = var3;
         this.e = var4;
         this.f = var5;
         this.g = var6;
         this.h = var7;
      }
   }
}

