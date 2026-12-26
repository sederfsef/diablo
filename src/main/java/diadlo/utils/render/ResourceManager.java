package diadlo.utils.render;

import com.mojang.blaze3d.textures.GpuTextureView;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.util.Identifier;

import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

public class ResourceManager {
    private static final Map<String, Integer> textureCache = new HashMap<>();
    private static final String DEFAULT_NAMESPACE = "diadlo";
    private final String path;
    private final String namespace;
    private final Identifier identifier;
    private int cachedGlId = -1;

    public ResourceManager(String path) {
        this("diadlo", normalizePath(path));
    }

    private static String normalizePath(String path) {
        if (path == null) {
            return "";
        } else if (path.startsWith("diadlo/")) {
            return path.substring("diadlo/".length());
        } else {
            return path.startsWith("minecraft/") ? path.substring("minecraft/".length()) : path;
        }
    }

    public ResourceManager(String namespace, String path) {
        this.namespace = namespace;
        this.path = path;
        this.identifier = Identifier.of(namespace, path);
    }

    public int getGlId() {
        if (this.cachedGlId > 0) {
            if (GL11.glIsTexture(this.cachedGlId)) {
                return this.cachedGlId;
            }

            this.cachedGlId = -1;
        }

        String cacheKey = this.namespace + ":" + this.path;
        Integer cached = textureCache.get(cacheKey);
        if (cached != null && cached > 0) {
            if (GL11.glIsTexture(cached)) {
                this.cachedGlId = cached;
                return cached;
            }

            textureCache.remove(cacheKey);
        }

        int glId = this.loadTexture();
        if (glId > 0) {
            this.cachedGlId = glId;
            textureCache.put(cacheKey, glId);
        }

        return glId;
    }

    private int loadTexture() {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null) {
                return 0;
            }

            AbstractTexture texture = mc.getTextureManager().getTexture(this.identifier);
            if (texture == null) {
                return 0;
            }

            GpuTextureView view = texture.getGlTextureView();
            if (view == null) {
                return 0;
            }

            if (view.texture() instanceof GlTexture glTexture) {
                return glTexture.getGlId();
            }
        } catch (Exception var6) {
            System.err.println("Failed to load texture: " + this.namespace + ":" + this.path);
            var6.printStackTrace();
        }

        return 0;
    }

    public Identifier getIdentifier() {
        return this.identifier;
    }

    public String getPath() {
        return this.path;
    }

    public String getNamespace() {
        return this.namespace;
    }

    public boolean isLoaded() {
        return this.getGlId() > 0;
    }

    public void invalidateCache() {
        this.cachedGlId = -1;
        String cacheKey = this.namespace + ":" + this.path;
        textureCache.remove(cacheKey);
    }

    public static void clearCache() {
        textureCache.clear();
    }

    public static int getCacheSize() {
        return textureCache.size();
    }

    @Override
    public String toString() {
        return "ResourceManager{namespace='"
                + this.namespace
                + "', path='"
                + this.path
                + "', loaded="
                + this.isLoaded()
                + "}";
    }
}
