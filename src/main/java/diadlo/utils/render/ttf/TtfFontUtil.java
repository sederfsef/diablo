package diadlo.utils.render.ttf;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.awt.Font;
import java.io.InputStream;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public final class TtfFontUtil {
    private TtfFontUtil() {}

    public static Font load(Identifier resource, float size) {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && mc.getResourceManager() != null) {
                Optional<Resource> r = mc.getResourceManager().getResource(resource);
                if (r.isEmpty()) {
                    return null;
                } else {
                    Font var6;
                    try (InputStream in = r.get().getInputStream()) {
                        Font base = Font.createFont(0, in);
                        var6 = base.deriveFont(size);
                    }

                    return var6;
                }
            } else {
                return null;
            }
        } catch (Exception var9) {
            var9.printStackTrace();
            return null;
        }
    }
}
