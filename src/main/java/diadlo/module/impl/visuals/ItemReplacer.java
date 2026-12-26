package diadlo.module.impl.visuals;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

@IModule(
        name = "ItemReplacer",
        description = "Заменяет внешний вид мечей на кастомные 3D модели",
        category = Category.VISUALS)
@Environment(EnvType.CLIENT)
public class ItemReplacer extends Module {
    public static final ItemReplacer.SwordVariant[] SWORD_VARIANTS = createSwordVariants();
    private static int selectedSwordIndex = -1;
    private static int selectedMaceIndex = -1;
    private static ItemReplacer instance;

    public ItemReplacer() {
        this.hiddenFromGui = true;
        instance = this;
    }

    public static ItemReplacer getInstance() {
        return instance;
    }

    public static ItemReplacer.SwordVariant[] getVariants() {
        return SWORD_VARIANTS;
    }

    public static int getSelectedSwordIndex() {
        return selectedSwordIndex;
    }

    public static void setSelectedSwordIndex(int index) {
        if (selectedSwordIndex == index) {
            selectedSwordIndex = -1;
        } else {
            selectedSwordIndex = index;
        }
    }

    public static int getSelectedMaceIndex() {
        return selectedMaceIndex;
    }

    public static void setSelectedMaceIndex(int index) {
        if (selectedMaceIndex == index) {
            selectedMaceIndex = -1;
        } else {
            selectedMaceIndex = index;
        }
    }

    public static void resetSelection() {
        selectedSwordIndex = -1;
        selectedMaceIndex = -1;
    }

    public static ItemReplacer.SwordVariant getSelectedVariant() {
        return selectedSwordIndex >= 0 && selectedSwordIndex < SWORD_VARIANTS.length
                ? SWORD_VARIANTS[selectedSwordIndex]
                : null;
    }

    public static ItemReplacer.SwordVariant getSelectedMaceVariant() {
        return selectedMaceIndex >= 0 && selectedMaceIndex < SWORD_VARIANTS.length
                ? SWORD_VARIANTS[selectedMaceIndex]
                : null;
    }

    public static boolean isSword(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            String raw = stack.getItem().toString().toLowerCase();
            if (raw.contains("sword")) {
                return true;
            } else {
                try {
                    String name = stack.getName().getString().toLowerCase();
                    if (name.contains("меч")
                            || name.contains("sword")
                            || name.contains("клинок")
                            || name.contains("сабля")
                            || name.contains("катана")) {
                        return true;
                    }
                } catch (Throwable var3) {
                }

                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean isMace(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        } else if (stack.isOf(Items.MACE)) {
            return true;
        } else {
            String raw = stack.getItem().toString().toLowerCase();
            if (raw.contains("mace")) {
                return true;
            } else {
                try {
                    String name = stack.getName().getString().toLowerCase();
                    if (name.contains("булава") || name.contains("мейс") || name.contains("mace")) {
                        return true;
                    }
                } catch (Throwable var3) {
                }

                return false;
            }
        }
    }

    public static boolean renderSwordReplacement(
            ItemStack stack,
            ItemDisplayContext displayContext,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light) {
        if (!isSword(stack)) {
            return false;
        } else {
            ItemReplacer.SwordVariant variant = getSelectedVariant();
            return variant == null
                    ? false
                    : variant.model.render(stack, displayContext, matrices, queue, light);
        }
    }

    public static boolean renderMaceReplacement(
            ItemStack stack,
            ItemDisplayContext displayContext,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light) {
        if (!isMace(stack)) {
            return false;
        } else {
            ItemReplacer.SwordVariant variant = getSelectedMaceVariant();
            return variant == null
                    ? false
                    : variant.model.render(stack, displayContext, matrices, queue, light);
        }
    }

    private static ItemReplacer.SwordVariant[] createSwordVariants() {
        String[][] data =
                new String[][] {
                    {"Abominable Blade", "abominableblade"},
                    {"Abominable Greatsaber", "abominablegreatsaber"},
                    {"Abominable Scythe", "abominablescythe"},
                    {"Acid Demon", "aciddemon"},
                    {"Amethyst Shuriken", "amethyst_shuriken"},
                    {"Ancient Royal Greatsword", "ancient_royal_great_sword"},
                    {"Aquantic Sacred Blade", "aquantic_sacred_blade"},
                    {"Aquantic Trident", "aquantictrident"},
                    {"Arcanethyst", "arcanethyst"},
                    {"Ashura Blade", "ashura_blade"},
                    {"Awakened Lichblade", "awakened_lichblade"},
                    {"Blood Edge", "bloodedge"},
                    {"Bloody Death", "bloodydeath"},
                    {"Bramblethorn", "bramblethorn"},
                    {"Carian Sword", "cariansword"},
                    {"Chrono Blade", "chrono_blade"},
                    {"Corrupted Mythic Blade", "corruptedmythicblade"},
                    {"Creation Splitter", "creationsplitter"},
                    {"Crescent Rose", "crescentrose"},
                    {"Cyber Katana", "cyberkatana"},
                    {"Cyber Mantis Blade", "cybermantisblade"},
                    {"Cybernetic Katana", "cybernetickatana"},
                    {"Cybernetic Knife", "cyberneticknife"},
                    {"Cybernetic Sawblade", "cyberneticsawblade"},
                    {"Cyber Sword", "cybersword"},
                    {"Dainsleif", "dainsleif"},
                    {"Dark Blade", "dark_blade"},
                    {"Dark Cleaver", "dark_cleaver"},
                    {"Death Knight Dagger", "death_knight_dagger"},
                    {"Death Knight Sword", "death_knight_sword"},
                    {"Demigod's Unholy Blade", "demigodsunholyblade"},
                    {"Demigod's Unholy Halberd", "demigodsunholyhalberd"},
                    {"Demonic Cleaver", "demoniccleaver"},
                    {"Demon Lord's Great Axe", "demonlordsgreataxe"},
                    {"Demon Lord's Sword", "demonlordsword"},
                    {"Divine Justice", "divine_justice"},
                    {"Divine Reaper", "divine_reaper"},
                    {"Divine Axe Rhitta", "divineaxerhitta"},
                    {"Divine Punisher", "divinepunisher"},
                    {"Dragon Slaying Blade", "dragonslayingblade"},
                    {"Edge of the Astral Plane", "edgeoftheastralplane"},
                    {"Emberblade", "emberblade"},
                    {"Enigma", "enigma"},
                    {"Epic Sword", "epicsword"},
                    {"Estoc", "estoc"},
                    {"Excalibur", "excalibur"},
                    {"Fallen God Spear", "fallengodspear"},
                    {"Fallen God Sword", "fallengodsword"},
                    {"Floral Longsword", "floral_longsword"},
                    {"Floral Sabre", "floral_sabre"},
                    {"Forest Guardian Glaive", "forest_guardian_glaive"},
                    {"Frost Axe", "frostaxe"},
                    {"Frostblade", "frostblade"},
                    {"Frost Scythe", "frostscythe"},
                    {"Green Scythe", "greenscythe"},
                    {"Hearthflame", "hearthflame"},
                    {"Hero Sword", "herosword"},
                    {"Hornet's Needle", "hornetsneedle"},
                    {"Ice Whisper", "icewhisper"},
                    {"Jade Halberd", "jadehalberd"},
                    {"Katana", "katana"},
                    {"Legendary Sword", "legendarysword"},
                    {"Longsword", "longsword"},
                    {"Magi Scythe", "magiscythe"},
                    {"Masamune", "masamune"},
                    {"Mjolnir", "mjolnir"},
                    {"Molten Blade", "moltenblade"},
                    {"Molten Sword", "moltensword"},
                    {"Muramasa", "muramasa"},
                    {"Mystical Spellblade", "mysticalspellblade"},
                    {"Mythic Blade", "mythicblade"},
                    {"Partisan", "partisan"},
                    {"Pharaoh's Treasure", "pharaohs_treasure"},
                    {"Phoenix Grace", "pheonixgrace"},
                    {"Powerfuse Hammer", "powerfusehammer"},
                    {"Powerfuse Sword", "powerfusesword"},
                    {"Requiem of Hell", "requiem_of_hell"},
                    {"Ribbon Cleaver", "ribboncleaver"},
                    {"Righteous Relic", "righteous_relic"},
                    {"Rivers of Blood", "riversofblood"},
                    {"Royal Chakram", "royalchakram"},
                    {"Royal Rapier", "royalrapier"},
                    {"Sabre", "sabre"},
                    {"Scissor Blade", "scissorblade"},
                    {"Sculk Cleaver", "sculkcleaver"},
                    {"Sculk Scythe", "sculkscythe"},
                    {"Sculk Sword", "sculksword"},
                    {"Sentinel's Will", "sentinels_will"},
                    {"Silverine Blade", "silverine_blade"},
                    {"Soul Claws", "soulclaws"},
                    {"Soul Edge", "souledge"},
                    {"Soul Harvester", "soulharvester"},
                    {"Soul Render", "soulrender"},
                    {"Soul Stealer", "soulstealer"},
                    {"Soul Collector", "soul_collector"},
                    {"Soul Devourer", "soul_devourer"},
                    {"Star's Edge", "stars_edge"},
                    {"Steel Sword", "steelsword"},
                    {"Stop Sign", "stop_sign"},
                    {"Stormbringer", "stormbringer"},
                    {"Storm's Edge", "storms_edge"},
                    {"Sunbreak", "sunbreak"},
                    {"Tengen's Blade", "tengensblade"},
                    {"Terrablade", "terrablade"},
                    {"Thousand Demon Daggers", "thousanddemondaggers"},
                    {"Thunderbrand", "thunderbrand"},
                    {"Thunderbringer", "thunderbringer"},
                    {"Toxic Longsword", "toxic_longsword"},
                    {"Vampiric Needle", "vampiricneedle"},
                    {"Wakizashi", "wakizashi"},
                    {"Watcher Claymore", "watcher_claymore"},
                    {"Watching Warglaive", "watching_warglaive"},
                    {"Whisperwind", "whisperwind"},
                    {"Yoru", "yoru"}
                };
        ItemReplacer.SwordVariant[] variants = new ItemReplacer.SwordVariant[data.length];

        for (int i = 0; i < data.length; i++) {
            variants[i] = new ItemReplacer.SwordVariant(data[i][0], data[i][1]);
        }

        return variants;
    }

    private static final class DisplayTransform {
        private final float translationX;
        private final float mirroredTranslationX;
        private final float translationY;
        private final float translationZ;
        private final Quaternionf rotation;
        private final Quaternionf mirroredRotation;
        private final float scaleX;
        private final float scaleY;
        private final float scaleZ;
        private final boolean hasTranslation;
        private final boolean hasRotation;
        private final boolean hasScale;

        DisplayTransform(float[] rot, float[] trans, float[] scale) {
            this.translationX = trans[0] / 16.0F;
            this.mirroredTranslationX = -this.translationX;
            this.translationY = trans[1] / 16.0F;
            this.translationZ = trans[2] / 16.0F;
            this.hasTranslation = trans[0] != 0.0F || trans[1] != 0.0F || trans[2] != 0.0F;
            Quaternionf q = new Quaternionf();
            if (rot[0] != 0.0F) {
                q.rotateX((float) Math.toRadians(rot[0]));
            }

            if (rot[1] != 0.0F) {
                q.rotateY((float) Math.toRadians(rot[1]));
            }

            if (rot[2] != 0.0F) {
                q.rotateZ((float) Math.toRadians(rot[2]));
            }

            this.rotation = q;
            Quaternionf qm = new Quaternionf(q);
            qm.rotateY((float) Math.toRadians(-rot[1] * 2.0F));
            qm.rotateZ((float) Math.toRadians(-rot[2] * 2.0F));
            this.mirroredRotation = qm;
            this.hasRotation = rot[0] != 0.0F || rot[1] != 0.0F || rot[2] != 0.0F;
            this.scaleX = scale[0];
            this.scaleY = scale[1];
            this.scaleZ = scale[2];
            this.hasScale = scale[0] != 1.0F || scale[1] != 1.0F || scale[2] != 1.0F;
        }

        void apply(MatrixStack matrices, boolean mirror) {
            if (this.hasTranslation) {
                matrices.translate(
                        mirror ? this.mirroredTranslationX : this.translationX,
                        this.translationY,
                        this.translationZ);
            }

            if (this.hasRotation) {
                matrices.multiply(mirror ? this.mirroredRotation : this.rotation);
            }

            if (this.hasScale) {
                matrices.scale(this.scaleX, this.scaleY, this.scaleZ);
            }
        }
    }

    private static final class FaceUv {
        final float u1;
        final float v1;
        final float u2;
        final float v2;

        FaceUv(float u1, float v1, float u2, float v2) {
            this.u1 = u1;
            this.v1 = v1;
            this.u2 = u2;
            this.v2 = v2;
        }
    }

    private static final class ModelCube {
        static final int NO_ROTATION = 0;
        static final int ROTATE_X = 1;
        static final int ROTATE_Y = 2;
        static final int ROTATE_Z = 3;
        final float x1;
        final float y1;
        final float z1;
        final float x2;
        final float y2;
        final float z2;
        ItemReplacer.FaceUv north;
        ItemReplacer.FaceUv south;
        ItemReplacer.FaceUv east;
        ItemReplacer.FaceUv west;
        ItemReplacer.FaceUv up;
        ItemReplacer.FaceUv down;
        float rotationOriginX;
        float rotationOriginY;
        float rotationOriginZ;
        float rotationSin;
        float rotationCos;
        int rotationAxis = 0;

        ModelCube(float x1, float y1, float z1, float x2, float y2, float z2) {
            this.x1 = x1;
            this.y1 = y1;
            this.z1 = z1;
            this.x2 = x2;
            this.y2 = y2;
            this.z2 = z2;
        }

        void setRotation(String axis, float angleDegrees) {
            float rad = (float) Math.toRadians(angleDegrees);
            this.rotationSin = (float) Math.sin(rad);
            this.rotationCos = (float) Math.cos(rad);
            if ("x".equalsIgnoreCase(axis)) {
                this.rotationAxis = 1;
            } else if ("y".equalsIgnoreCase(axis)) {
                this.rotationAxis = 2;
            } else if ("z".equalsIgnoreCase(axis)) {
                this.rotationAxis = 3;
            }
        }

        int countFaces() {
            int count = 0;
            if (this.north != null) {
                count++;
            }

            if (this.south != null) {
                count++;
            }

            if (this.east != null) {
                count++;
            }

            if (this.west != null) {
                count++;
            }

            if (this.up != null) {
                count++;
            }

            if (this.down != null) {
                count++;
            }

            return count;
        }
    }

    public static final class RuntimeSwordModel {
        private static final String MODEL_ROOT = "assets/diadlo/item_replacer/sword/models/";
        private static final String TEXTURE_ROOT = "item_replacer/sword/textures/";
        private static final float PIXEL = 0.0625F;
        private static final float MODEL_CENTER = 0.5F;
        private static final int VERTEX_STRIDE = 8;
        private final String modelName;
        private final ArrayList<ItemReplacer.ModelCube> cubes = new ArrayList<>();
        private final ItemReplacer.DisplayTransform[] displayTransforms =
                new ItemReplacer.DisplayTransform[8];
        private Identifier textureLocation;
        private RenderLayer renderLayer;
        private float[] bakedMesh = new float[0];
        private int vertexCount;
        private boolean loaded;

        public RuntimeSwordModel(String modelName) {
            this.modelName = modelName;
        }

        public boolean render(
                ItemStack stack,
                ItemDisplayContext displayContext,
                MatrixStack matrices,
                OrderedRenderCommandQueue queue,
                int light) {
            this.loadIfNeeded();
            if (this.vertexCount != 0 && this.renderLayer != null) {
                matrices.push();
                this.applyDisplayTransform(matrices, displayContext);
                net.minecraft.client.util.math.MatrixStack.Entry entry = matrices.peek();
                Matrix4f posMatrix = new Matrix4f(entry.getPositionMatrix());
                Matrix3f normalMatrix = new Matrix3f(entry.getNormalMatrix());
                RenderLayer layer = this.renderLayer;
                queue.submitCustom(
                        matrices,
                        layer,
                        (cmdEntry, consumer) ->
                                this.drawMesh(consumer, posMatrix, normalMatrix, light));
                matrices.pop();
                return true;
            } else {
                return false;
            }
        }

        public float[] getBakedMesh() {
            this.loadIfNeeded();
            return this.bakedMesh;
        }

        public int getVertexCount() {
            this.loadIfNeeded();
            return this.vertexCount;
        }

        private void loadIfNeeded() {
            if (!this.loaded) {
                this.loaded = true;
                String path =
                        "assets/diadlo/item_replacer/sword/models/" + this.modelName + ".json";

                try (InputStream input =
                        ItemReplacer.class.getClassLoader().getResourceAsStream(path)) {
                    if (input != null) {
                        try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                            this.readModel(root);
                        }
                    }
                } catch (Exception var10) {
                    System.err.println(
                            "[ItemReplacer] Failed to load model "
                                    + path
                                    + ": "
                                    + var10.getMessage());
                }
            }
        }

        private void readModel(JsonObject root) {
            JsonObject texturesObject = root.getAsJsonObject("textures");
            if (texturesObject != null) {
                Map<String, String> textureMap = new HashMap<>();

                for (Entry<String, JsonElement> entry : texturesObject.entrySet()) {
                    textureMap.put(entry.getKey(), entry.getValue().getAsString());
                }

                String primaryTextureKey = this.resolvePrimaryTextureKey(textureMap, root);
                String primaryTexturePath = textureMap.get(primaryTextureKey);
                if (primaryTexturePath != null) {
                    String textureName =
                            primaryTexturePath.contains("/")
                                    ? primaryTexturePath.substring(
                                            primaryTexturePath.lastIndexOf(47) + 1)
                                    : primaryTexturePath;
                    textureName = textureName.toLowerCase().replace(" ", "_");
                    this.textureLocation =
                            Identifier.of(
                                    "diadlo",
                                    "item_replacer/sword/textures/" + textureName + ".png");
                    this.renderLayer = RenderLayers.entityCutout(this.textureLocation);
                    JsonArray elements = root.getAsJsonArray("elements");
                    if (elements != null) {
                        String primaryTextureReference = "#" + primaryTextureKey;

                        for (JsonElement element : elements) {
                            JsonObject object = element.getAsJsonObject();
                            JsonArray from = object.getAsJsonArray("from");
                            JsonArray to = object.getAsJsonArray("to");
                            if (from != null && to != null) {
                                ItemReplacer.ModelCube cube =
                                        new ItemReplacer.ModelCube(
                                                from.get(0).getAsFloat() * 0.0625F,
                                                from.get(1).getAsFloat() * 0.0625F,
                                                from.get(2).getAsFloat() * 0.0625F,
                                                to.get(0).getAsFloat() * 0.0625F,
                                                to.get(1).getAsFloat() * 0.0625F,
                                                to.get(2).getAsFloat() * 0.0625F);
                                JsonObject faces = object.getAsJsonObject("faces");
                                if (faces != null
                                        && this.readFaces(cube, faces, primaryTextureReference)) {
                                    if (object.has("rotation")) {
                                        this.readRotation(cube, object.getAsJsonObject("rotation"));
                                    }

                                    this.cubes.add(cube);
                                }
                            }
                        }

                        this.bakeMesh();
                        this.readDisplayTransforms(root);
                    }
                }
            }
        }

        private boolean readFaces(
                ItemReplacer.ModelCube cube, JsonObject faces, String primaryTextureReference) {
            boolean hasFace = false;
            if (faces.has("north")) {
                cube.north = this.readFace(faces.getAsJsonObject("north"), primaryTextureReference);
                hasFace |= cube.north != null;
            }

            if (faces.has("south")) {
                cube.south = this.readFace(faces.getAsJsonObject("south"), primaryTextureReference);
                hasFace |= cube.south != null;
            }

            if (faces.has("east")) {
                cube.east = this.readFace(faces.getAsJsonObject("east"), primaryTextureReference);
                hasFace |= cube.east != null;
            }

            if (faces.has("west")) {
                cube.west = this.readFace(faces.getAsJsonObject("west"), primaryTextureReference);
                hasFace |= cube.west != null;
            }

            if (faces.has("up")) {
                cube.up = this.readFace(faces.getAsJsonObject("up"), primaryTextureReference);
                hasFace |= cube.up != null;
            }

            if (faces.has("down")) {
                cube.down = this.readFace(faces.getAsJsonObject("down"), primaryTextureReference);
                hasFace |= cube.down != null;
            }

            return hasFace;
        }

        private ItemReplacer.FaceUv readFace(JsonObject face, String primaryTextureReference) {
            if (face.has("texture")
                    && !face.get("texture").getAsString().equals(primaryTextureReference)) {
                return null;
            } else {
                JsonArray uv = face.getAsJsonArray("uv");
                return uv != null && uv.size() >= 4
                        ? new ItemReplacer.FaceUv(
                                uv.get(0).getAsFloat() * 0.0625F,
                                uv.get(1).getAsFloat() * 0.0625F,
                                uv.get(2).getAsFloat() * 0.0625F,
                                uv.get(3).getAsFloat() * 0.0625F)
                        : null;
            }
        }

        private void readRotation(ItemReplacer.ModelCube cube, JsonObject rotation) {
            if (rotation != null
                    && rotation.has("origin")
                    && rotation.has("axis")
                    && rotation.has("angle")) {
                JsonArray origin = rotation.getAsJsonArray("origin");
                cube.rotationOriginX = origin.get(0).getAsFloat() * 0.0625F;
                cube.rotationOriginY = origin.get(1).getAsFloat() * 0.0625F;
                cube.rotationOriginZ = origin.get(2).getAsFloat() * 0.0625F;
                cube.setRotation(
                        rotation.get("axis").getAsString(), rotation.get("angle").getAsFloat());
            }
        }

        private String resolvePrimaryTextureKey(Map<String, String> textureMap, JsonObject root) {
            return textureMap.containsKey("0") ? "0" : textureMap.keySet().iterator().next();
        }

        private void bakeMesh() {
            int faceCount = 0;

            for (ItemReplacer.ModelCube cube : this.cubes) {
                faceCount += cube.countFaces();
            }

            float[] baked = new float[faceCount * 4 * 8];
            int offset = 0;

            for (ItemReplacer.ModelCube cube : this.cubes) {
                offset = this.bakeCube(baked, offset, cube);
            }

            this.bakedMesh = baked;
            this.vertexCount = offset / 8;
            this.cubes.clear();
            this.cubes.trimToSize();
        }

        private int bakeCube(float[] out, int offset, ItemReplacer.ModelCube cube) {
            float x1 = cube.x1;
            float y1 = cube.y1;
            float z1 = cube.z1;
            float x2 = cube.x2;
            float y2 = cube.y2;
            float z2 = cube.z2;
            if (cube.north != null) {
                ItemReplacer.FaceUv face = cube.north;
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y1, z1, face.u1, face.v2, 0.0F, 0.0F, -1.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y1, z1, face.u2, face.v2, 0.0F, 0.0F, -1.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y2, z1, face.u2, face.v1, 0.0F, 0.0F, -1.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y2, z1, face.u1, face.v1, 0.0F, 0.0F, -1.0F);
            }

            if (cube.south != null) {
                ItemReplacer.FaceUv face = cube.south;
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y1, z2, face.u1, face.v2, 0.0F, 0.0F, 1.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y1, z2, face.u2, face.v2, 0.0F, 0.0F, 1.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y2, z2, face.u2, face.v1, 0.0F, 0.0F, 1.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y2, z2, face.u1, face.v1, 0.0F, 0.0F, 1.0F);
            }

            if (cube.east != null) {
                ItemReplacer.FaceUv face = cube.east;
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y1, z2, face.u1, face.v2, 1.0F, 0.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y1, z1, face.u2, face.v2, 1.0F, 0.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y2, z1, face.u2, face.v1, 1.0F, 0.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y2, z2, face.u1, face.v1, 1.0F, 0.0F, 0.0F);
            }

            if (cube.west != null) {
                ItemReplacer.FaceUv face = cube.west;
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y1, z1, face.u1, face.v2, -1.0F, 0.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y1, z2, face.u2, face.v2, -1.0F, 0.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y2, z2, face.u2, face.v1, -1.0F, 0.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y2, z1, face.u1, face.v1, -1.0F, 0.0F, 0.0F);
            }

            if (cube.up != null) {
                ItemReplacer.FaceUv face = cube.up;
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y2, z1, face.u1, face.v1, 0.0F, 1.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y2, z2, face.u1, face.v2, 0.0F, 1.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y2, z2, face.u2, face.v2, 0.0F, 1.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y2, z1, face.u2, face.v1, 0.0F, 1.0F, 0.0F);
            }

            if (cube.down != null) {
                ItemReplacer.FaceUv face = cube.down;
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y1, z2, face.u1, face.v1, 0.0F, -1.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x1, y1, z1, face.u1, face.v2, 0.0F, -1.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y1, z1, face.u2, face.v2, 0.0F, -1.0F, 0.0F);
                offset =
                        this.writeBakedVertex(
                                out, offset, cube, x2, y1, z2, face.u2, face.v1, 0.0F, -1.0F, 0.0F);
            }

            return offset;
        }

        private int writeBakedVertex(
                float[] out,
                int offset,
                ItemReplacer.ModelCube cube,
                float x,
                float y,
                float z,
                float u,
                float v,
                float nx,
                float ny,
                float nz) {
            if (cube.rotationAxis != 0) {
                float dx = x - cube.rotationOriginX;
                float dy = y - cube.rotationOriginY;
                float dz = z - cube.rotationOriginZ;
                float sin = cube.rotationSin;
                float cos = cube.rotationCos;
                switch (cube.rotationAxis) {
                    case 1:
                        y = cube.rotationOriginY + dy * cos - dz * sin;
                        z = cube.rotationOriginZ + dy * sin + dz * cos;
                        float rny = ny * cos - nz * sin;
                        float rnz = ny * sin + nz * cos;
                        ny = rny;
                        nz = rnz;
                        break;
                    case 2:
                        x = cube.rotationOriginX + dx * cos + dz * sin;
                        z = cube.rotationOriginZ - dx * sin + dz * cos;
                        float rnx = nx * cos + nz * sin;
                        float rnz2 = -nx * sin + nz * cos;
                        nx = rnx;
                        nz = rnz2;
                        break;
                    case 3:
                        x = cube.rotationOriginX + dx * cos - dy * sin;
                        y = cube.rotationOriginY + dx * sin + dy * cos;
                        float rnx2 = nx * cos - ny * sin;
                        float rny2 = nx * sin + ny * cos;
                        nx = rnx2;
                        ny = rny2;
                }
            }

            out[offset++] = x - 0.5F;
            out[offset++] = y - 0.5F;
            out[offset++] = z - 0.5F;
            out[offset++] = u;
            out[offset++] = v;
            out[offset++] = nx;
            out[offset++] = ny;
            out[offset++] = nz;
            return offset;
        }

        private void readDisplayTransforms(JsonObject root) {
            if (root.has("display")) {
                JsonObject display = root.getAsJsonObject("display");
                this.displayTransforms[0] =
                        this.readDisplayTransform(display, "thirdperson_righthand");
                this.displayTransforms[1] =
                        this.readDisplayTransform(display, "thirdperson_lefthand");
                this.displayTransforms[2] =
                        this.readDisplayTransform(display, "firstperson_righthand");
                this.displayTransforms[3] =
                        this.readDisplayTransform(display, "firstperson_lefthand");
                this.displayTransforms[4] = this.readDisplayTransform(display, "ground");
                this.displayTransforms[5] = this.readDisplayTransform(display, "gui");
                this.displayTransforms[6] = this.readDisplayTransform(display, "head");
                this.displayTransforms[7] = this.readDisplayTransform(display, "fixed");
            }
        }

        private ItemReplacer.DisplayTransform readDisplayTransform(JsonObject display, String key) {
            if (!display.has(key)) {
                return null;
            } else {
                JsonObject object = display.getAsJsonObject(key);
                float[] rotation = new float[] {0.0F, 0.0F, 0.0F};
                float[] translation = new float[] {0.0F, 0.0F, 0.0F};
                float[] scale = new float[] {1.0F, 1.0F, 1.0F};
                if (object.has("rotation")) {
                    this.readFloatArray(object.getAsJsonArray("rotation"), rotation);
                }

                if (object.has("translation")) {
                    this.readFloatArray(object.getAsJsonArray("translation"), translation);
                }

                if (object.has("scale")) {
                    this.readFloatArray(object.getAsJsonArray("scale"), scale);
                }

                return new ItemReplacer.DisplayTransform(rotation, translation, scale);
            }
        }

        private void readFloatArray(JsonArray array, float[] target) {
            for (int i = 0; i < target.length && i < array.size(); i++) {
                target[i] = array.get(i).getAsFloat();
            }
        }

        private void applyDisplayTransform(MatrixStack matrices, ItemDisplayContext type) {
            ItemReplacer.DisplayTransform transform = this.getDisplayTransform(type);
            if (transform != null) {
                boolean leftHand =
                        type == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                                || type == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
                transform.apply(matrices, leftHand);
            }
        }

        private ItemReplacer.DisplayTransform getDisplayTransform(ItemDisplayContext type) {
            if (type == null) {
                return null;
            } else {
                return switch (type) {
                    case THIRD_PERSON_RIGHT_HAND -> this.displayTransforms[0];
                    case THIRD_PERSON_LEFT_HAND -> this.displayTransforms[1];
                    case FIRST_PERSON_RIGHT_HAND -> this.displayTransforms[2];
                    case FIRST_PERSON_LEFT_HAND -> this.displayTransforms[3];
                    case GROUND -> this.displayTransforms[4];
                    case GUI -> this.displayTransforms[5];
                    case HEAD -> this.displayTransforms[6];
                    case FIXED -> this.displayTransforms[7];
                    default -> null;
                };
            }
        }

        private void drawMesh(
                VertexConsumer consumer, Matrix4f posMatrix, Matrix3f normalMatrix, int light) {
            int limit = this.vertexCount * 8;
            Vector3f normal = new Vector3f();

            for (int i = 0; i < limit; i += 8) {
                float nx = this.bakedMesh[i + 5];
                float ny = this.bakedMesh[i + 6];
                float nz = this.bakedMesh[i + 7];
                normal.set(nx, ny, nz).mul(normalMatrix);
                consumer.vertex(
                                posMatrix,
                                this.bakedMesh[i],
                                this.bakedMesh[i + 1],
                                this.bakedMesh[i + 2])
                        .color(255, 255, 255, 255)
                        .texture(this.bakedMesh[i + 3], this.bakedMesh[i + 4])
                        .overlay(OverlayTexture.DEFAULT_UV)
                        .light(light)
                        .normal(normal.x, normal.y, normal.z);
            }
        }
    }

    public static final class SwordVariant {
        public final String label;
        public final String modelName;
        public final ItemReplacer.RuntimeSwordModel model;
        private Identifier textureIdentifier;
        private boolean textureResolved = false;

        public SwordVariant(String label, String modelName) {
            this.label = label;
            this.modelName = modelName;
            this.model = new ItemReplacer.RuntimeSwordModel(modelName);
        }

        public Identifier getTextureIdentifier() {
            if (!this.textureResolved) {
                this.textureResolved = true;
                this.textureIdentifier = this.resolveTexture();
            }

            return this.textureIdentifier;
        }

        private Identifier resolveTexture() {
            String modelPath =
                    "assets/diadlo/item_replacer/sword/models/" + this.modelName + ".json";

            try (InputStream input =
                    ItemReplacer.class.getClassLoader().getResourceAsStream(modelPath)) {
                if (input != null) {
                    try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                        JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                        JsonObject texturesObject = root.getAsJsonObject("textures");
                        if (texturesObject != null) {
                            String texPath = null;
                            if (texturesObject.has("0")) {
                                texPath = texturesObject.get("0").getAsString();
                            } else if (!texturesObject.entrySet().isEmpty()) {
                                texPath =
                                        ((JsonElement)
                                                        ((Entry)
                                                                        texturesObject
                                                                                .entrySet()
                                                                                .iterator()
                                                                                .next())
                                                                .getValue())
                                                .getAsString();
                            }

                            if (texPath != null) {
                                String texName =
                                        texPath.contains("/")
                                                ? texPath.substring(texPath.lastIndexOf(47) + 1)
                                                : texPath;
                                texName = texName.toLowerCase().replace(" ", "_");
                                return Identifier.of(
                                        "diadlo",
                                        "item_replacer/sword/textures/" + texName + ".png");
                            }

                            return Identifier.of(
                                    "diadlo",
                                    "item_replacer/sword/textures/"
                                            + this.modelName.toLowerCase().replace(" ", "_")
                                            + ".png");
                        }
                    }
                }

                return Identifier.of(
                        "diadlo",
                        "item_replacer/sword/textures/"
                                + this.modelName.toLowerCase().replace(" ", "_")
                                + ".png");
            } catch (Exception var13) {
                return Identifier.of(
                        "diadlo",
                        "item_replacer/sword/textures/"
                                + this.modelName.toLowerCase().replace(" ", "_")
                                + ".png");
            }
        }
    }
}
