package diadlo.cosmetic.pulse.loader;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import diadlo.cosmetic.pulse.model.ModelPosition;
import diadlo.cosmetic.pulse.model.PulseCosmeticModel;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;

public class PulseCosmeticLoader {
    private static PulseCosmeticLoader instance;
    private final Map<Integer, PulseCosmeticModel> loadedCosmetics = new ConcurrentHashMap<>();
    private final Map<String, Identifier> textureCache = new ConcurrentHashMap<>();

    public static PulseCosmeticLoader getInstance() {
        if (instance == null) {
            instance = new PulseCosmeticLoader();
        }

        return instance;
    }

    public PulseCosmeticModel loadFromJson(Path path) {
        try {
            if (!Files.exists(path)) {
                return null;
            } else {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                String filename = path.getFileName().toString().replace(".json", "");
                int defaultId = filename.hashCode();
                if (filename.startsWith("cosmetic_")) {
                    try {
                        defaultId = Integer.parseInt(filename.replace("cosmetic_", ""));
                    } catch (Exception var6) {
                    }
                }

                return this.loadFromJson(json, null, defaultId);
            }
        } catch (Exception var7) {
            System.err.println(
                    "[Diadlo client] Error loading Pulse cosmetic file "
                            + path
                            + ": "
                            + var7.getMessage());
            return null;
        }
    }

    public PulseCosmeticModel loadFromJson(String json, Identifier texId, int overrideId) {
        try {
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            return this.loadFromJson(obj, texId, overrideId);
        } catch (Exception var5) {
            System.err.println("[Diadlo client] Error parsing Pulse cosmetic JSON: " + var5.getMessage());
            return null;
        }
    }

    public PulseCosmeticModel loadFromJson(JsonObject obj, Identifier texId, int overrideId) {
        try {
            if (obj.has("name") && obj.has("model")) {
                String name = obj.get("name").getAsString();
                int id =
                        overrideId > 0
                                ? overrideId
                                : (obj.has("id") ? obj.get("id").getAsInt() : name.hashCode());
                int category = obj.has("category") ? obj.get("category").getAsInt() : 1;
                PulseCosmeticModel model = new PulseCosmeticModel(name, id, category);
                JsonObject modelObj = obj.getAsJsonObject("model");
                model.setRawModelJson(modelObj.toString());
                if (texId != null) {
                    model.setTextureId(texId);
                } else if (obj.has("texture")) {
                    String base64 = obj.get("texture").getAsString();
                    model.setTextureBase64(base64);

                    try {
                        byte[] bytes = Base64.getDecoder().decode(base64);
                        model.setBufferedTexture(ImageIO.read(new ByteArrayInputStream(bytes)));
                    } catch (Exception var12) {
                    }

                    try {
                        Identifier tex = this.loadTextureFromBase64(name, id, base64);
                        if (tex != null) {
                            model.setTextureId(tex);
                        }
                    } catch (Throwable var11) {
                    }
                }

                this.parseModelPosition(obj, model);
                if (obj.has("height")) {
                    model.setHeight(obj.get("height").getAsFloat());
                }

                if (obj.has("scale")) {
                    model.setScale(obj.get("scale").getAsFloat());
                }

                if (obj.has("previewScale")) {
                    model.setPreviewScale(obj.get("previewScale").getAsFloat());
                }

                if (obj.has("previewY")) {
                    model.setPreviewY(obj.get("previewY").getAsFloat());
                }

                if (obj.has("animation")) {
                    model.setAnimationJson(obj.getAsJsonObject("animation"));
                }

                this.loadedCosmetics.put(id, model);
                return model;
            }
        } catch (Exception var13) {
            System.err.println("[Diadlo client] Error loading Pulse cosmetic: " + var13.getMessage());
        }

        return null;
    }

    private void parseModelPosition(JsonObject obj, PulseCosmeticModel model) {
        if (obj.has("pos")) {
            model.setPosition(ModelPosition.getById(obj.get("pos").getAsInt()));
        }

        if (obj.has("scale")) {
            model.setScale(obj.get("scale").getAsFloat());
        }

        if (obj.has("x")) {
            model.setX(obj.get("x").getAsFloat());
        }

        if (obj.has("y")) {
            model.setY(obj.get("y").getAsFloat());
        }

        if (obj.has("z")) {
            model.setZ(obj.get("z").getAsFloat());
        }

        if (obj.has("yaw")) {
            model.setYaw(obj.get("yaw").getAsFloat());
        }

        if (obj.has("pitch")) {
            model.setPitch(obj.get("pitch").getAsFloat());
        }

        if (obj.has("roll")) {
            model.setRoll(obj.get("roll").getAsFloat());
        }
    }

    public Identifier getOrUploadTexture(PulseCosmeticModel model) {
        if (model == null) {
            return null;
        } else {
            String key =
                    "cosmetic_"
                            + model.getName().replace(" ", "").toLowerCase()
                            + "_"
                            + model.getId();
            if (this.textureCache.containsKey(key)) {
                return this.textureCache.get(key);
            } else {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc != null && mc.getTextureManager() != null) {
                    try {
                        NativeImage img = null;
                        if (model.getTextureBase64() != null
                                && !model.getTextureBase64().isEmpty()) {
                            byte[] bytes = Base64.getDecoder().decode(model.getTextureBase64());
                            img = NativeImage.read(new ByteArrayInputStream(bytes));
                        } else if (model.getBufferedTexture() != null) {
                            BufferedImage bImg = model.getBufferedTexture();
                            int w = bImg.getWidth();
                            int h = bImg.getHeight();
                            img = new NativeImage(w, h, false);

                            for (int y = 0; y < h; y++) {
                                for (int x = 0; x < w; x++) {
                                    img.setColorArgb(x, y, bImg.getRGB(x, y));
                                }
                            }
                        }

                        if (img == null) {
                            return null;
                        } else {
                            NativeImageBackedTexture texture =
                                    new NativeImageBackedTexture(
                                            () -> "pulse cosmetic " + key, img);
                            texture.upload();
                            Identifier idTex = Identifier.of("diadlo", "dynamic_cosmetic/" + key);
                            mc.getTextureManager().registerTexture(idTex, texture);
                            this.textureCache.put(key, idTex);
                            System.out.println(
                                    "[Diadlo client] Pulse cosmetic texture loaded: "
                                            + key
                                            + " -> "
                                            + idTex);
                            return idTex;
                        }
                    } catch (Throwable var10) {
                        System.err.println(
                                "[Diadlo client] Failed to register texture for Pulse cosmetic "
                                        + model.getName()
                                        + ": "
                                        + var10.getMessage());
                        return null;
                    }
                } else {
                    return null;
                }
            }
        }
    }

    private Identifier loadTextureFromBase64(String name, int id, String base64) {
        try {
            String key = "cosmetic_" + name.replace(" ", "").toLowerCase() + "_" + id;
            if (this.textureCache.containsKey(key)) {
                return this.textureCache.get(key);
            } else {
                byte[] bytes = Base64.getDecoder().decode(base64);
                ByteArrayInputStream in = new ByteArrayInputStream(bytes);
                NativeImage img = NativeImage.read(in);
                NativeImageBackedTexture texture =
                        new NativeImageBackedTexture(() -> "pulse cosmetic " + key, img);
                texture.upload();
                Identifier idTex = Identifier.of("diadlo", "dynamic_cosmetic/" + key);
                MinecraftClient.getInstance().getTextureManager().registerTexture(idTex, texture);
                this.textureCache.put(key, idTex);
                return idTex;
            }
        } catch (Exception var10) {
            return null;
        }
    }

    public Map<Integer, PulseCosmeticModel> getLoadedCosmetics() {
        return this.loadedCosmetics;
    }
}
