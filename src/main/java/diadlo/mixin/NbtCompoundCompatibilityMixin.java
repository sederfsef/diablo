package diadlo.mixin;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(NbtCompound.class)
public class NbtCompoundCompatibilityMixin {
    @Unique
    public NbtList method_10554(String key, int type) {
        return ((NbtCompound) (Object) this).getListOrEmpty(key);
    }

    @Unique
    public NbtList getList(String key, int type) {
        return ((NbtCompound) (Object) this).getListOrEmpty(key);
    }

    @Unique
    public String method_10558(String key) {
        return ((NbtCompound) (Object) this).getString(key, "");
    }

    @Unique
    public String getString(String key) {
        return ((NbtCompound) (Object) this).getString(key, "");
    }

    @Unique
    public boolean method_10577(String key) {
        return ((NbtCompound) (Object) this).getBoolean(key, false);
    }

    @Unique
    public boolean getBoolean(String key) {
        return ((NbtCompound) (Object) this).getBoolean(key, false);
    }

    @Unique
    public int method_10550(String key) {
        return ((NbtCompound) (Object) this).getInt(key, 0);
    }

    @Unique
    public int getInt(String key) {
        return ((NbtCompound) (Object) this).getInt(key, 0);
    }

    @Unique
    public float method_10574(String key) {
        return ((NbtCompound) (Object) this).getFloat(key, 0.0F);
    }

    @Unique
    public float getFloat(String key) {
        return ((NbtCompound) (Object) this).getFloat(key, 0.0F);
    }

    @Unique
    public double method_10545(String key) {
        return ((NbtCompound) (Object) this).getDouble(key, 0.0);
    }

    @Unique
    public double getDouble(String key) {
        return ((NbtCompound) (Object) this).getDouble(key, 0.0);
    }

    @Unique
    public NbtCompound method_10562(String key) {
        return ((NbtCompound) (Object) this).getCompoundOrEmpty(key);
    }

    @Unique
    public NbtCompound getCompound(String key) {
        return ((NbtCompound) (Object) this).getCompoundOrEmpty(key);
    }
}
