package diadlo.engine.config;

import diadlo.engine.core.NativeMethodLookup;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public abstract class ConfigProcessor<T> extends BaseProcessor {
    protected final File b = new File(aM_.runDirectory, "diadlo_config");
    protected final File c = new File(aM_.runDirectory, "diadlo_config");
    protected final List<T> d = new ArrayList<>();

    static {
        NativeMethodLookup.lookup(ConfigProcessor.class, 23);
    }

    protected abstract String a(List<T> var1) throws Exception;

    protected abstract List<T> a(String var1) throws Exception;

    protected abstract String b();

    public File c() {
        return this.b;
    }

    public File d() {
        return this.c;
    }

    public List<T> e() {
        return this.d;
    }

    // $VF: Handled exception range with multiple entry points by splitting it
    // $VF: Duplicated exception handlers to handle obfuscated exceptions
    @Override
    public void setup() {
        String var20;
        List<T> var21;
        List<T> var4;
        try {
            var4 = this.d;
        } catch (Exception var15) {
            throw new RuntimeException(var15);
        }

        label94:
        {
            try {
                if (this.b() == null) {
                    break label94;
                }
            } catch (Exception var19) {
                throw new RuntimeException(var19);
            }

            File var2;
            try {
                var2 = this.d();
            } catch (Exception var14) {
                throw new RuntimeException(var14);
            }

            label84:
            {
                try {
                    if (var2.exists()) {
                        break label84;
                    }
                } catch (Exception var18) {
                    throw new RuntimeException(var18);
                }

                try {
                    var2.mkdirs();
                } catch (Exception var13) {
                    throw new RuntimeException(var13);
                }
            }

            File var5;
            try {
                var5 = new File(var2, this.b());
            } catch (Exception var12) {
                throw new RuntimeException(var12);
            }

            label78:
            {
                try {
                    if (var5.exists()) {
                        var20 = Files.readString(var5.toPath());
                        break label78;
                    }
                } catch (Exception var17) {
                    throw new RuntimeException(var17);
                }

                var20 = "";
            }

            int var1;
            try {
                var1 = var20.length();
            } catch (Exception var11) {
                throw new RuntimeException(var11);
            }

            String var3;
            if (var1 == 0) {
                var3 = "[]";
            } else {
                var3 = var20;
            }

            try {
                var21 = this.a(var3);
            } catch (Exception var10) {
                throw new RuntimeException(var10);
            }

            if (var21 != null) {
                try {
                    var4.clear();
                } catch (Exception var9) {
                    throw new RuntimeException(var9);
                }

                try {
                    var4.addAll(var21);
                } catch (Exception var8) {
                    throw new RuntimeException(var8);
                }
            }

            try {
                if (var20.length() != 0) {
                    break label94;
                }
            } catch (Exception var16) {
                throw new RuntimeException(var16);
            }

            try {
                Files.writeString(var5.toPath(), this.a(var4));
            } catch (Exception var7) {
                throw new RuntimeException(var7);
            }
        }

        try {
            ;
        } catch (Exception var6) {
            throw new RuntimeException(var6);
        }
    }

    @Override
    public void unSetup() {
        if (this.b() != null) {
            try {
                File var1 = new File(this.d(), this.b());
                Files.writeString(var1.toPath(), this.a(this.d));
            } catch (Exception var2) {
                throw new RuntimeException(var2);
            }
        }
    }
}
