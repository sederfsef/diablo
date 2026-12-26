package diadlo.mixin;

import net.minecraft.text.Style;
import net.minecraft.util.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Style.class)
public class StyleCompatibilityMixin {
    @Unique
    public Style withFont(Identifier font) {
        return (Style) (Object) this;
    }
}
