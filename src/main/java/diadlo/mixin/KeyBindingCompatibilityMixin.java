package diadlo.mixin;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(KeyBinding.class)
public class KeyBindingCompatibilityMixin {
    @Unique
    public boolean method_1436() {
        return ((KeyBinding) (Object) this).wasPressed();
    }

    @Unique
    public boolean method_1434() {
        return ((KeyBinding) (Object) this).isPressed();
    }

    @Unique
    public void method_23481(boolean pressed) {
        ((KeyBinding) (Object) this).setPressed(pressed);
    }

    @Unique
    public void method_1422(Key boundKey) {
        ((KeyBinding) (Object) this).setBoundKey(boundKey);
    }

    @Unique
    public void setBoundKey(Key boundKey) {
        ((KeyBinding) (Object) this).setBoundKey(boundKey);
    }

    @Unique
    public Key method_1428() {
        return ((KeyBinding) (Object) this).getDefaultKey();
    }

    @Unique
    public String method_1431() {
        return ((KeyBinding) (Object) this).getBoundKeyTranslationKey();
    }

    @Unique
    public Text method_1433() {
        return ((KeyBinding) (Object) this).getBoundKeyLocalizedText();
    }
}
