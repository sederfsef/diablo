package diadlo.cosmetic.pulse.loader;

import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.function.Supplier;

public class PulseTextureHelper {
    public static Identifier register(String key, String base64) {
        try {
            Identifier idTex = Identifier.of("diadlo", "dynamic_cosmetic/" + key);

            try {
                Class<?> clientClass = Class.forName("net.minecraft.client.MinecraftClient");
                Object client = clientClass.getMethod("getInstance").invoke(null);
                if (client != null) {
                    Object texManager = clientClass.getMethod("getTextureManager").invoke(client);
                    if (texManager != null) {
                        byte[] bytes = Base64.getDecoder().decode(base64);
                        ByteArrayInputStream in = new ByteArrayInputStream(bytes);
                        Class<?> nativeImageClass =
                                Class.forName("net.minecraft.client.texture.NativeImage");
                        Object img =
                                nativeImageClass
                                        .getMethod("read", InputStream.class)
                                        .invoke(null, in);
                        Class<?> nativeTexClass =
                                Class.forName(
                                        "net.minecraft.client.texture.NativeImageBackedTexture");
                        Supplier<String> nameSup = () -> key;
                        Object tex =
                                nativeTexClass
                                        .getConstructor(Supplier.class, nativeImageClass)
                                        .newInstance(nameSup, img);
                        texManager
                                .getClass()
                                .getMethod(
                                        "registerTexture",
                                        Identifier.class,
                                        Class.forName(
                                                "net.minecraft.client.texture.AbstractTexture"))
                                .invoke(texManager, idTex, tex);
                    }
                }
            } catch (Throwable var13) {
            }

            return idTex;
        } catch (Throwable var14) {
            return null;
        }
    }
}
