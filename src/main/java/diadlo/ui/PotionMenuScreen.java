package diadlo.ui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import org.joml.Matrix3x2fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import diadlo.Diadlo;
import diadlo.module.impl.misc.Assist;
import diadlo.module.impl.misc.ClickGui;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.ClientSounds;
import diadlo.ui.gui.util.KeyMapper;
import diadlo.ui.wheel.ItemStorageUtil;
import diadlo.utils.render.BorderRadius;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.Set;

@Environment(EnvType.CLIENT)
public class PotionMenuScreen extends Screen {
    public static final float WINDOW_WIDTH = 340.0F;
    public static final float WINDOW_HEIGHT = 225.0F;
    public static final float PREVIEW_WIDTH = 150.0F;
    public static final float PREVIEW_HEIGHT = 225.0F;
    public static final float GAP = 12.0F;
    public static final float CORNER_RADIUS = 6.0F;
    public static final int WINDOW_COLOR = -15264235;
    public static final int OUTLINE_COLOR = 872415231;
    public static final float HEADER_LINE_Y_OFFSET = 30.0F;
    public static final int HEADER_LINE_COLOR = -14540512;
    public static final List<PotionMenuScreen.PotionChoice> DUMPED_POTIONS = new ArrayList<>();
    private static final List<PotionMenuScreen.PotionChoice> allPotions = new ArrayList<>();
    private final Set<String> selectedPotionNames = new HashSet<>();
    private final List<PotionMenuScreen.ItemIconDraw> itemIconsToDraw = new ArrayList<>();
    private final List<PotionMenuScreen.ItemIconDraw> wheelIconsToDraw = new ArrayList<>();
    private float windowX = -1.0F;
    private float windowY = -1.0F;
    private boolean isDragging = false;
    private float dragOffsetX = 0.0F;
    private float dragOffsetY = 0.0F;
    private int selectedTopTab = 0;
    private final float[] topTabAnimations = new float[] {1.0F, 0.0F};
    private float activeIndicatorOffset = -1.0F;
    private float activeContentTab = 0.0F;
    private float itemsScrollY = 0.0F;
    private float targetItemsScrollY = 0.0F;
    private final float[] potionHoverAnims = new float[128];
    private float miscScrollY = 0.0F;
    private float targetMiscScrollY = 0.0F;
    private final float[] miscHoverAnims = new float[128];
    private final float[] underSelfHoverAnims = new float[128];
    private final float[] underSelfToggleAnims = new float[128];
    private PotionMenuScreen.PotionChoice bindingPotion = null;
    private final float[] wheelHoverAnims = new float[16];
    private boolean isDraggingWheelSlider = false;
    private float wheelSliderAnim = 4.0F;
    private int lastHoveredWheelSlot = -1;
    private long lastFrameTime = 0L;

    public PotionMenuScreen() {
        super(Text.literal("Меню зелий"));
        this.loadCustomPotions();
        loadCustomPotionBinds();
        loadCustomPotionUnderSelf();
        this.syncSelectedFromAssist();
    }

    public static String cleanPotionName(String raw) {
        if (raw == null) {
            return "";
        } else {
            String s = Assist.decodeMojibake(raw);
            s = s.replaceAll("§.", "").replaceAll("&[0-9a-zA-Z]", "").trim();
            s = s.replaceAll("(?i)\\[★\\]|\\[☠\\]|\\[\\]|\\[ \\]|123|xxx", "").trim();
            return s.replaceAll("\\s+", " ").trim();
        }
    }

    public static String formatPotionDisplayName(String raw) {
        String clean = cleanPotionName(raw);
        return clean.isEmpty() ? "" : "[★] " + clean;
    }

    public static void addPotion(String name, ItemStack stack) {
        String clean = cleanPotionName(name);

        for (int i = 0; i < allPotions.size(); i++) {
            if (cleanPotionName(allPotions.get(i).name).equalsIgnoreCase(clean)) {
                allPotions.set(i, new PotionMenuScreen.PotionChoice(clean, stack, true));
                return;
            }
        }

        allPotions.add(new PotionMenuScreen.PotionChoice(clean, stack, true));
    }

    public static ItemStack getPotionStackByName(String rawName) {
        String clean = cleanPotionName(rawName);

        for (PotionMenuScreen.PotionChoice pc : allPotions) {
            if (cleanPotionName(pc.name).equalsIgnoreCase(clean)) {
                return pc.stack;
            }
        }

        return ItemStack.EMPTY;
    }

    public static int getPotionBind(PotionMenuScreen.PotionChoice pc) {
        if (pc == null) {
            return -1;
        } else {
            Assist assist = Assist.getInstance();
            String clean = cleanPotionName(pc.name).toLowerCase(Locale.ROOT);
            if (assist != null) {
                if (clean.contains("хлопушк")) {
                    return assist.hlopushkaKey.get();
                }

                if (clean.contains("вод")) {
                    return assist.holyWaterKey.get();
                }

                if (clean.contains("гнев")) {
                    return assist.gnevKey.get();
                }

                if (clean.contains("палад") || clean.contains("паллад")) {
                    return assist.paladinKey.get();
                }

                if (clean.contains("ассас") || clean.contains("асас")) {
                    return assist.assassinKey.get();
                }

                if (clean.contains("радиац")) {
                    return assist.radiationKey.get();
                }

                if (clean.contains("снотворн")) {
                    return assist.snotvornoeKey.get();
                }
            }

            return Assist.CUSTOM_POTION_BINDS.getOrDefault(clean, -1);
        }
    }

    public static void setPotionBind(PotionMenuScreen.PotionChoice pc, int key) {
        if (pc != null) {
            Assist assist = Assist.getInstance();
            String clean = cleanPotionName(pc.name).toLowerCase(Locale.ROOT);
            if (assist != null) {
                if (clean.contains("хлопушк")) {
                    assist.hlopushkaKey.set(key);
                    return;
                }

                if (clean.contains("вод")) {
                    assist.holyWaterKey.set(key);
                    return;
                }

                if (clean.contains("гнев")) {
                    assist.gnevKey.set(key);
                    return;
                }

                if (clean.contains("палад") || clean.contains("паллад")) {
                    assist.paladinKey.set(key);
                    return;
                }

                if (clean.contains("ассас") || clean.contains("асас")) {
                    assist.assassinKey.set(key);
                    return;
                }

                if (clean.contains("радиац")) {
                    assist.radiationKey.set(key);
                    return;
                }

                if (clean.contains("снотворн")) {
                    assist.snotvornoeKey.set(key);
                    return;
                }
            }

            Assist.CUSTOM_POTION_BINDS.put(clean, key);
            saveCustomPotionBinds();
        }
    }

    public static void loadCustomPotionBinds() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.runDirectory != null) {
            File bindFile = new File(mc.runDirectory, "diadlo_custom_potion_binds.json");
            if (bindFile.exists()) {
                try (FileReader reader = new FileReader(bindFile, StandardCharsets.UTF_8)) {
                    JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();

                    for (String key : obj.keySet()) {
                        String clean = cleanPotionName(key).toLowerCase(Locale.ROOT);
                        int k = obj.get(key).getAsInt();
                        Assist.CUSTOM_POTION_BINDS.put(clean, k);
                    }
                } catch (Throwable var10) {
                }
            }
        }
    }

    public static void saveCustomPotionBinds() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.runDirectory != null) {
            File bindFile = new File(mc.runDirectory, "diadlo_custom_potion_binds.json");

            try (FileWriter writer = new FileWriter(bindFile, StandardCharsets.UTF_8)) {
                JsonObject obj = new JsonObject();

                for (Entry<String, Integer> entry : Assist.CUSTOM_POTION_BINDS.entrySet()) {
                    obj.addProperty(entry.getKey(), entry.getValue());
                }

                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                gson.toJson(obj, writer);
            } catch (Throwable var8) {
            }
        }
    }

    public static boolean isPotionUnderSelf(PotionMenuScreen.PotionChoice pc) {
        if (pc == null) {
            return false;
        } else {
            String clean = cleanPotionName(pc.name).toLowerCase(Locale.ROOT).trim();
            return Assist.isPotionUnderSelf(clean);
        }
    }

    public static void setPotionUnderSelf(PotionMenuScreen.PotionChoice pc, boolean val) {
        if (pc != null) {
            String clean = cleanPotionName(pc.name).toLowerCase(Locale.ROOT).trim();
            String raw = pc.name().toLowerCase(Locale.ROOT).trim();
            String noSpace = clean.replace(" ", "");
            Assist.POTION_UNDER_SELF.put(clean, val);
            Assist.POTION_UNDER_SELF.put(raw, val);
            Assist.POTION_UNDER_SELF.put(noSpace, val);
            Assist assist = Assist.getInstance();
            if (assist != null) {
                if (clean.contains("хлопушк") || clean.contains("вспышк")) {
                    assist.hlopushkaUnderSelf.set(val);
                }

                if (clean.contains("вод") || clean.contains("медик") || clean.contains("свят")) {
                    assist.holyWaterUnderSelf.set(val);
                }

                if (clean.contains("гнев") || clean.contains("киллер")) {
                    assist.gnevUnderSelf.set(val);
                }

                if (clean.contains("палад")
                        || clean.contains("паллад")
                        || clean.contains("победител")) {
                    assist.paladinUnderSelf.set(val);
                }

                if (clean.contains("ассас")
                        || clean.contains("асас")
                        || clean.contains("агент")
                        || clean.contains("флеш")) {
                    assist.assassinUnderSelf.set(val);
                }

                if (clean.contains("радиац")
                        || clean.contains("кислот")
                        || clean.contains("серная")) {
                    assist.radiationUnderSelf.set(val);
                }

                if (clean.contains("снотворн") || clean.contains("отрыжк")) {
                    assist.snotvornoeUnderSelf.set(val);
                }
            }

            if (clean.contains("хлопушк") || clean.contains("вспышк")) {
                Assist.POTION_UNDER_SELF.put("хлопушка", val);
                Assist.POTION_UNDER_SELF.put("хлопушки", val);
                Assist.POTION_UNDER_SELF.put("вспышка", val);
            } else if (clean.contains("вод") || clean.contains("медик") || clean.contains("свят")) {
                Assist.POTION_UNDER_SELF.put("святая вода", val);
                Assist.POTION_UNDER_SELF.put("святаявода", val);
                Assist.POTION_UNDER_SELF.put("святой воды", val);
            } else if (clean.contains("гнев") || clean.contains("киллер")) {
                Assist.POTION_UNDER_SELF.put("зелье гнева", val);
                Assist.POTION_UNDER_SELF.put("зельегнева", val);
                Assist.POTION_UNDER_SELF.put("зелья гнева", val);
            } else if (clean.contains("палад")
                    || clean.contains("паллад")
                    || clean.contains("победител")) {
                Assist.POTION_UNDER_SELF.put("зелье палладина", val);
                Assist.POTION_UNDER_SELF.put("зелье паладина", val);
                Assist.POTION_UNDER_SELF.put("зельепалладина", val);
                Assist.POTION_UNDER_SELF.put("зельепаладина", val);
                Assist.POTION_UNDER_SELF.put("зелья палладина", val);
                Assist.POTION_UNDER_SELF.put("зелья паладина", val);
            } else if (clean.contains("ассас")
                    || clean.contains("асас")
                    || clean.contains("агент")
                    || clean.contains("флеш")) {
                Assist.POTION_UNDER_SELF.put("зелье ассасина", val);
                Assist.POTION_UNDER_SELF.put("зельеассасина", val);
                Assist.POTION_UNDER_SELF.put("зелья ассасина", val);
            } else if (clean.contains("радиац")
                    || clean.contains("кислот")
                    || clean.contains("серная")) {
                Assist.POTION_UNDER_SELF.put("зелье радиации", val);
                Assist.POTION_UNDER_SELF.put("зельерадиации", val);
                Assist.POTION_UNDER_SELF.put("зелья радиации", val);
            } else if (clean.contains("снотворн") || clean.contains("отрыжк")) {
                Assist.POTION_UNDER_SELF.put("снотворное", val);
                Assist.POTION_UNDER_SELF.put("снотворного", val);
            }

            List<String> toUpdate = new ArrayList<>();

            for (String key : Assist.POTION_UNDER_SELF.keySet()) {
                String kClean = cleanPotionName(key).toLowerCase(Locale.ROOT).trim();
                String kNoSpace = kClean.replace(" ", "");
                if (kClean.equals(clean)
                        || kNoSpace.equals(noSpace)
                        || clean.length() >= 4 && kClean.contains(clean)
                        || kClean.length() >= 4 && clean.contains(kClean)) {
                    toUpdate.add(key);
                }
            }

            for (String k : toUpdate) {
                Assist.POTION_UNDER_SELF.put(k, val);
            }

            saveCustomPotionUnderSelf();
        }
    }

    private static void applyPotionUnderSelfJson(Reader reader) {
        JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();

        for (String key : obj.keySet()) {
            String clean = cleanPotionName(key).toLowerCase(Locale.ROOT).trim();
            boolean val = obj.get(key).getAsBoolean();
            Assist.POTION_UNDER_SELF.put(clean, val);
            Assist.POTION_UNDER_SELF.put(clean.replace(" ", ""), val);
            if (clean.contains("хлопушк") || clean.contains("вспышк")) {
                Assist.POTION_UNDER_SELF.put("хлопушка", val);
                Assist.POTION_UNDER_SELF.put("хлопушки", val);
                Assist.POTION_UNDER_SELF.put("вспышка", val);
            } else if (clean.contains("вод") || clean.contains("медик") || clean.contains("свят")) {
                Assist.POTION_UNDER_SELF.put("святая вода", val);
                Assist.POTION_UNDER_SELF.put("святаявода", val);
                Assist.POTION_UNDER_SELF.put("святой воды", val);
            } else if (clean.contains("гнев") || clean.contains("киллер")) {
                Assist.POTION_UNDER_SELF.put("зелье гнева", val);
                Assist.POTION_UNDER_SELF.put("зельегнева", val);
                Assist.POTION_UNDER_SELF.put("зелья гнева", val);
            } else if (clean.contains("палад")
                    || clean.contains("паллад")
                    || clean.contains("победител")) {
                Assist.POTION_UNDER_SELF.put("зелье палладина", val);
                Assist.POTION_UNDER_SELF.put("зелье паладина", val);
                Assist.POTION_UNDER_SELF.put("зельепалладина", val);
                Assist.POTION_UNDER_SELF.put("зельепаладина", val);
                Assist.POTION_UNDER_SELF.put("зелья палладина", val);
                Assist.POTION_UNDER_SELF.put("зелья паладина", val);
            } else if (clean.contains("ассас")
                    || clean.contains("асас")
                    || clean.contains("агент")
                    || clean.contains("флеш")) {
                Assist.POTION_UNDER_SELF.put("зелье ассасина", val);
                Assist.POTION_UNDER_SELF.put("зельеассасина", val);
                Assist.POTION_UNDER_SELF.put("зелья ассасина", val);
            } else if (clean.contains("радиац")
                    || clean.contains("кислот")
                    || clean.contains("серная")) {
                Assist.POTION_UNDER_SELF.put("зелье радиации", val);
                Assist.POTION_UNDER_SELF.put("зельерадиации", val);
                Assist.POTION_UNDER_SELF.put("зелья радиации", val);
            } else if (clean.contains("снотворн") || clean.contains("отрыжк")) {
                Assist.POTION_UNDER_SELF.put("снотворное", val);
                Assist.POTION_UNDER_SELF.put("снотворного", val);
            }
        }
    }

    public static void loadCustomPotionUnderSelf() {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean loaded = false;
        if (mc != null && mc.runDirectory != null) {
            File file = new File(mc.runDirectory, "diadlo_custom_potion_under_self.json");
            if (file.exists()) {
                try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
                    applyPotionUnderSelfJson(reader);
                    loaded = true;
                } catch (Throwable var11) {
                }
            }
        }

        if (!loaded) {
            try (InputStream in =
                    PotionMenuScreen.class.getResourceAsStream(
                            "/assets/diadlo/diadlo_custom_potion_under_self.json")) {
                if (in != null) {
                    try (InputStreamReader reader =
                            new InputStreamReader(in, StandardCharsets.UTF_8)) {
                        applyPotionUnderSelfJson(reader);
                        saveCustomPotionUnderSelf();
                    }
                }
            } catch (Throwable var13) {
            }
        }
    }

    public static void saveCustomPotionUnderSelf() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.runDirectory != null) {
            File file = new File(mc.runDirectory, "diadlo_custom_potion_under_self.json");

            try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
                JsonObject obj = new JsonObject();

                for (Entry<String, Boolean> entry : Assist.POTION_UNDER_SELF.entrySet()) {
                    String k = cleanPotionName(entry.getKey()).toLowerCase(Locale.ROOT).trim();
                    if (!k.isEmpty()) {
                        obj.addProperty(k, entry.getValue());
                    }
                }

                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                gson.toJson(obj, writer);
            } catch (Throwable var9) {
            }
        }
    }

    private static void loadPotionsFromReader(Reader reader, Set<String> seen) {
        JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();

        for (String key : obj.keySet()) {
            String clean = cleanPotionName(key);
            String norm = clean.toLowerCase(Locale.ROOT);
            if (seen.add(norm)) {
                String json = obj.get(key).getAsString();
                ItemStack stack = ItemStorageUtil.decode(json);
                if (stack == null || stack.isEmpty()) {
                    stack = new ItemStack(Items.SPLASH_POTION);
                    stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(clean));
                }

                allPotions.add(new PotionMenuScreen.PotionChoice(clean, stack, true));
            }
        }
    }

    public static void saveCustomPotionsToFile() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.runDirectory != null) {
            File potionFile = new File(mc.runDirectory, "diadlo_custom_potions.json");
            if (!potionFile.exists()) {
                try (InputStream in =
                        PotionMenuScreen.class.getResourceAsStream(
                                "/assets/diadlo/diadlo_custom_potions.json")) {
                    if (in != null) {
                        try (FileWriter writer =
                                new FileWriter(potionFile, StandardCharsets.UTF_8)) {
                            JsonObject obj =
                                    JsonParser.parseReader(
                                                    new InputStreamReader(
                                                            in, StandardCharsets.UTF_8))
                                            .getAsJsonObject();
                            Gson gson = new GsonBuilder().setPrettyPrinting().create();
                            gson.toJson(obj, writer);
                        }
                    }
                } catch (Throwable var10) {
                }
            }
        }
    }

    private void loadCustomPotions() {
        allPotions.clear();
        Set<String> seen = new HashSet<>();

        for (PotionMenuScreen.PotionChoice pc : DUMPED_POTIONS) {
            String clean = cleanPotionName(pc.name);
            String norm = clean.toLowerCase(Locale.ROOT);
            if (seen.add(norm)) {
                allPotions.add(
                        new PotionMenuScreen.PotionChoice(clean, pc.stack, pc.isServerPotion));
            }
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        boolean loadedFromFile = false;
        if (mc != null && mc.runDirectory != null) {
            File potionFile = new File(mc.runDirectory, "diadlo_custom_potions.json");
            if (potionFile.exists()) {
                try (FileReader reader = new FileReader(potionFile, StandardCharsets.UTF_8)) {
                    loadPotionsFromReader(reader, seen);
                    loadedFromFile = true;
                } catch (Throwable var12) {
                }
            }
        }

        if (!loadedFromFile || allPotions.isEmpty()) {
            try (InputStream in =
                    PotionMenuScreen.class.getResourceAsStream(
                            "/assets/diadlo/diadlo_custom_potions.json")) {
                if (in != null) {
                    try (InputStreamReader reader =
                            new InputStreamReader(in, StandardCharsets.UTF_8)) {
                        loadPotionsFromReader(reader, seen);
                        if (!loadedFromFile) {
                            saveCustomPotionsToFile();
                        }
                    }
                }
            } catch (Throwable var15) {
            }
        }
    }

    private void syncSelectedFromAssist() {
        this.selectedPotionNames.clear();
        Assist assist = Assist.getInstance();
        if (assist != null) {
            int count = assist.getPotionWheelSlotCount();

            for (int i = 0; i < count; i++) {
                ItemStack st = assist.getPotionStackForIndex(i);
                if (st != null && !st.isEmpty() && !st.isOf(Items.AIR)) {
                    String stackName = cleanPotionName(st.getName().getString().trim());

                    for (PotionMenuScreen.PotionChoice pc : allPotions) {
                        String cleanPc = cleanPotionName(pc.name);
                        if (cleanPc.equalsIgnoreCase(stackName) || stackName.contains(cleanPc)) {
                            this.selectedPotionNames.add(cleanPc);
                            break;
                        }
                    }
                }
            }
        }
    }

    protected void init() {
        super.init();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null) {
            float sw = mc.getWindow().getScaledWidth();
            float sh = mc.getWindow().getScaledHeight();
            float totalW = 502.0F;
            this.windowX = (sw - totalW) / 2.0F;
            this.windowY = (sh - 225.0F) / 2.0F;
        }

        Assist assist = Assist.getInstance();
        if (assist != null) {
            this.wheelSliderAnim = assist.getPotionWheelSlotCount();
        }
    }

    public boolean shouldPause() {
        return false;
    }

    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    private boolean isPotionActive(PotionMenuScreen.PotionChoice pc) {
        String cleanChoice = cleanPotionName(pc.name);
        if (this.selectedPotionNames.contains(cleanChoice)) {
            return true;
        } else {
            Assist assist = Assist.getInstance();
            if (assist == null) {
                return false;
            } else {
                int count = assist.getPotionWheelSlotCount();

                for (int i = 0; i < count; i++) {
                    ItemStack st = assist.getPotionStackForIndex(i);
                    if (st != null && !st.isEmpty() && !st.isOf(Items.AIR)) {
                        String name = cleanPotionName(st.getName().getString());
                        if (name.equalsIgnoreCase(cleanChoice) || name.contains(cleanChoice)) {
                            return true;
                        }
                    }
                }

                return false;
            }
        }
    }

    private void togglePotion(PotionMenuScreen.PotionChoice choice) {
        ClientSounds.getInstance().playModePickSound();
        Assist assist = Assist.getInstance();
        boolean active = this.isPotionActive(choice);
        String cleanChoice = cleanPotionName(choice.name);
        if (active) {
            this.selectedPotionNames.remove(cleanChoice);
            if (assist != null) {
                int count = assist.getPotionWheelSlotCount();

                for (int i = 0; i < count; i++) {
                    ItemStack st = assist.getPotionStackForIndex(i);
                    if (st != null && !st.isEmpty() && !st.isOf(Items.AIR)) {
                        String name = cleanPotionName(st.getName().getString());
                        if (name.equalsIgnoreCase(cleanChoice) || name.contains(cleanChoice)) {
                            assist.setPotionSlotString(i, "minecraft:air");
                            break;
                        }
                    }
                }
            }
        } else {
            this.selectedPotionNames.add(cleanChoice);
            if (assist != null) {
                int count = assist.getPotionWheelSlotCount();
                int freeSlot = -1;

                for (int ix = 0; ix < count; ix++) {
                    ItemStack st = assist.getPotionStackForIndex(ix);
                    if (st == null || st.isEmpty() || st.isOf(Items.AIR)) {
                        freeSlot = ix;
                        break;
                    }
                }

                if (freeSlot != -1) {
                    assist.setPotionSlotString(freeSlot, ItemStorageUtil.encode(choice.stack));
                }
            }
        }
    }

    private boolean isSamePotion(PotionMenuScreen.PotionChoice a, PotionMenuScreen.PotionChoice b) {
        return a != null && b != null
                ? cleanPotionName(a.name).equalsIgnoreCase(cleanPotionName(b.name))
                : false;
    }

    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        if (context != null && context.state != null) {
            context.state.clear();
        }

        RenderUtil.setCurrentDrawContext(context);
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null && Diadlo.isModInitialized()) {
            int fbW = mc.getWindow().getFramebufferWidth();
            int fbH = mc.getWindow().getFramebufferHeight();
            if (fbW > 0 && fbH > 0) {
                GlState.Snapshot snapshot = GlState.push();
                Framebuffer mainFb = mc.getFramebuffer();
                int tempFbo = 0;

                try {
                    if (mainFb != null
                            && mainFb.getColorAttachment() instanceof GlTexture glColor) {
                        tempFbo = GL30.glGenFramebuffers();
                        GL30.glBindFramebuffer(36160, tempFbo);
                        GL30.glFramebufferTexture2D(36160, 36064, 3553, glColor.getGlId(), 0);
                        GL11.glDrawBuffer(36064);
                        if (GL30.glCheckFramebufferStatus(36160) != 36053) {
                            GL30.glDeleteFramebuffers(tempFbo);
                            tempFbo = 0;
                        }
                    } else {
                        GL30.glBindFramebuffer(36160, 0);
                    }

                    Diadlo.ensureRendererInitialized();
                    Renderer2D renderer = Diadlo.getRenderer2D();
                    if (renderer != null) {
                        renderer.begin(fbW, fbH);

                        try {
                            this.renderWindows(renderer);
                        } finally {
                            renderer.end();
                        }
                    }
                } catch (Exception var26) {
                    System.err.println(
                            "[Diadlo client] PotionMenuScreen vector render error: "
                                    + var26.getMessage());
                } finally {
                    if (tempFbo != 0) {
                        GL30.glBindFramebuffer(36160, tempFbo);
                        GL30.glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
                    }

                    GlState.pop(snapshot);
                    if (tempFbo != 0) {
                        GL30.glDeleteFramebuffers(tempFbo);
                    }
                }
            }
        }

        if (!this.itemIconsToDraw.isEmpty()) {
            float secondLineY = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
            float footerH = 20.0F;
            float bottomLineY = this.windowY + 225.0F - footerH;
            float contentClipY = secondLineY + 2.0F;
            float contentClipH = bottomLineY - contentClipY - 2.0F;
            float contentStartX = this.windowX + 12.0F;
            float contentW = 316.0F;
            int sx1 = (int) Math.floor(contentStartX);
            int sy1 = (int) Math.floor(contentClipY);
            int sx2 = (int) Math.ceil(contentStartX + contentW);
            int sy2 = (int) Math.ceil(contentClipY + contentClipH);
            context.enableScissor(sx1, sy1, sx2, sy2);

            for (PotionMenuScreen.ItemIconDraw icon : this.itemIconsToDraw) {
                this.drawItemIcon(context, icon.stack, icon.screenX, icon.screenY, icon.size);
            }

            context.disableScissor();
            this.itemIconsToDraw.clear();
        }

        if (!this.wheelIconsToDraw.isEmpty()) {
            for (PotionMenuScreen.ItemIconDraw icon : this.wheelIconsToDraw) {
                this.drawItemIcon(context, icon.stack, icon.screenX, icon.screenY, icon.size);
            }

            this.wheelIconsToDraw.clear();
        }

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    private void drawItemIcon(
            DrawContext drawContext, ItemStack stack, float x, float y, float size) {
        if (drawContext != null && stack != null && !stack.isEmpty()) {
            float s = size / 16.0F;
            Matrix3x2fStack matrices = drawContext.getMatrices();
            matrices.pushMatrix();
            matrices.translate(x, y);
            matrices.scale(s, s);
            drawContext.drawItem(stack, 0, 0);
            matrices.popMatrix();
        }
    }

    private void renderWindows(Renderer2D r) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null) {
            float guiScale = mc.getWindow().getScaleFactor();
            if (guiScale <= 0.01F) {
                guiScale = 1.0F;
            }

            float sw = mc.getWindow().getScaledWidth();
            float sh = mc.getWindow().getScaledHeight();
            float totalW = 502.0F;
            if (this.windowX < 0.0F || this.windowY < 0.0F) {
                this.windowX = (sw - totalW) / 2.0F;
                this.windowY = (sh - 225.0F) / 2.0F;
            }

            this.windowX = MathHelper.clamp(this.windowX, 0.0F, Math.max(0.0F, sw - totalW));
            this.windowY = MathHelper.clamp(this.windowY, 0.0F, Math.max(0.0F, sh - 225.0F));
            r.pushScale(guiScale, 0.0F, 0.0F);
            long now = System.currentTimeMillis();
            float deltaSec =
                    this.lastFrameTime > 0L
                            ? Math.min((float) (now - this.lastFrameTime) / 1000.0F, 0.1F)
                            : 0.016F;
            this.lastFrameTime = now;
            int hudIconColor = ThemeEditor.getColor(ThemeSettings.HUD_ICONS);
            float mx = (float) (mc.mouse.getX() / guiScale);
            float my = (float) (mc.mouse.getY() / guiScale);
            FontObject font =
                    FontRegistry.DELTA_SF_REGULAR != null
                            ? FontRegistry.DELTA_SF_REGULAR
                            : FontRegistry.SF_MEDIUM;
            this.renderMainWindow(
                    r,
                    this.windowX,
                    this.windowY,
                    340.0F,
                    225.0F,
                    mx,
                    my,
                    deltaSec,
                    hudIconColor,
                    font);
            float previewX = this.windowX + 340.0F + 12.0F;
            float previewY = this.windowY;
            this.renderWheelPreview(
                    r, previewX, previewY, 150.0F, 225.0F, mx, my, deltaSec, hudIconColor, font);
            r.popScale();
        }
    }

    private void renderMainWindow(
            Renderer2D r,
            float x,
            float y,
            float w,
            float h,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font) {
        if (ClickGui.blurHud.get()) {
            float blurStrength = ClickGui.blurStrengthHud.get().floatValue();
            r.blurSquircle(x, y, w, h, blurStrength, 0.0F, BorderRadius.all(6.0F), 1.0F);
        }

        r.drawSquircle(x, y, w, h, 0.0F, BorderRadius.all(6.0F), -15264235);
        r.drawOutlineRectangle(x, y, w, h, 6.0F, 0.5F, 872415231);
        FontObject headerIconFont = FontRegistry.ABUY != null ? FontRegistry.ABUY : font;
        String headerIcon = "C";
        float headerIconSize = 16.0F;
        float headerIconX = x + 12.0F;
        float headerIconY = y + 15.0F + 3.8F;
        r.text(headerIconFont, headerIconX, headerIconY, headerIconSize, headerIcon, hudIconColor);
        FontObject titleFont =
                FontRegistry.DELTA_SF_MEDIUM != null
                        ? FontRegistry.DELTA_SF_MEDIUM
                        : FontRegistry.SF_MEDIUM;
        float headerIconW = r.measureText(headerIconFont, headerIcon, headerIconSize).width;
        float titleFontSize = 15.0F;
        float titleTextX = headerIconX + headerIconW + 6.0F;
        float titleTextY = y + 15.0F + 3.0F;
        r.text(titleFont, titleTextX, titleTextY, titleFontSize, "Зелья", -1);
        r.rect(x, y + 30.0F, w, 0.6F, 0.0F, -14540512);
        float tabLineY = y + 30.0F;
        float tabY = tabLineY + 6.0F;
        headerIconSize = 19.0F;
        headerIconX = 6.0F;
        headerIconY = (w - 24.0F - headerIconX) / 2.0F;
        float tabRounding = 5.0F;
        float[] tabXs = new float[] {x + 12.0F, x + 12.0F + headerIconY + headerIconX};
        FontObject[] tabFonts =
                new FontObject[] {
                    FontRegistry.ABUY != null ? FontRegistry.ABUY : font,
                    FontRegistry.AUTOBUY != null ? FontRegistry.AUTOBUY : font
                };
        String[] tabLabels = new String[] {"Зелья", "Прочее"};
        String[] tabIcons = new String[] {"D", "C"};
        float fontSize = 12.0F;

        for (int i = 0; i < 2; i++) {
            float tx = tabXs[i];
            boolean hovered =
                    mx >= tx && mx <= tx + headerIconY && my >= tabY && my <= tabY + headerIconSize;
            float targetAnim = this.selectedTopTab == i ? 1.0F : (hovered ? 0.65F : 0.0F);
            this.topTabAnimations[i] =
                    this.topTabAnimations[i]
                            + (targetAnim - this.topTabAnimations[i])
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            float anim = this.topTabAnimations[i];
            if (anim > 0.01F) {
                int bgColor = ColorUtil.getColor(29, 28, 27, (int) (255.0F * anim));
                r.drawSquircle(
                        tx,
                        tabY,
                        headerIconY,
                        headerIconSize,
                        0.0F,
                        BorderRadius.all(tabRounding),
                        bgColor);
                int outlineColor = ColorUtil.getColor(40, 39, 38, (int) (255.0F * anim));
                r.drawOutlineRectangle(
                        tx, tabY, headerIconY, headerIconSize, tabRounding, 0.6F, outlineColor);
            }

            int baseTextColor = -8618621;
            int activeTextColor = -1;
            int curTextColor = ColorUtil.getOverallColorFrom(baseTextColor, activeTextColor, anim);
            FontObject iconFont = tabFonts[i];
            String iconStr = tabIcons[i];
            String label = tabLabels[i];
            float iconSize = 14.0F;
            float iconW = r.measureText(iconFont, iconStr, iconSize).width;
            float textW = r.measureText(font, label, fontSize).width;
            float iconGap = 4.0F;
            float totalContentW = iconW + iconGap + textW;
            float startX = tx + (headerIconY - totalContentW) / 2.0F;
            float iconY = tabY + headerIconSize / 2.0F + 3.6F;
            int curIconColor =
                    ColorUtil.getOverallColorFrom(
                            ColorUtil.reAlphaInt(hudIconColor, 190), hudIconColor, anim);
            r.text(iconFont, startX, iconY, iconSize, iconStr, curIconColor);
            float textX = startX + iconW + iconGap;
            float textY = tabY + headerIconSize / 2.0F + 2.8F;
            r.text(font, textX, textY, fontSize, label, curTextColor);
        }

        float secondLineY = tabY + headerIconSize + 6.0F;
        float lineMargin = 12.0F;
        r.rect(x + lineMargin, secondLineY, w - lineMargin * 2.0F, 0.6F, 0.0F, -14540512);
        float targetIndicatorOffset = tabXs[this.selectedTopTab] - x;
        if (this.activeIndicatorOffset < 0.0F) {
            this.activeIndicatorOffset = targetIndicatorOffset;
        } else {
            this.activeIndicatorOffset =
                    this.activeIndicatorOffset
                            + (targetIndicatorOffset - this.activeIndicatorOffset)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
        }

        float indicatorX = x + this.activeIndicatorOffset;
        r.rect(indicatorX, secondLineY - 0.1F, headerIconY, 0.8F, 0.0F, hudIconColor);
        if (this.activeContentTab < 0.0F) {
            this.activeContentTab = this.selectedTopTab;
        } else {
            this.activeContentTab =
                    this.activeContentTab
                            + (this.selectedTopTab - this.activeContentTab)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
        }

        float contentStartX = x + 12.0F;
        float contentEndX = x + w - 12.0F;
        float contentW = contentEndX - contentStartX;
        float footerH = 20.0F;
        float bottomLineY = y + 225.0F - footerH;
        float contentClipY = secondLineY + 2.0F;
        float contentClipH = bottomLineY - contentClipY - 2.0F;
        r.pushClipRect(contentStartX, contentClipY, contentW, contentClipH);

        for (int t = 0; t < 2; t++) {
            float diff = t - this.activeContentTab;
            float shiftX = diff * (contentW + 24.0F);
            float alpha = MathHelper.clamp(1.0F - Math.abs(diff), 0.0F, 1.0F);
            if (!(alpha <= 0.01F)) {
                r.pushAlpha(alpha);
                r.pushTranslation(shiftX, 0.0F);
                if (t == 0) {
                    this.renderPotionsTab(
                            r,
                            x,
                            w,
                            secondLineY,
                            contentClipY,
                            contentClipH,
                            mx - shiftX,
                            my,
                            deltaSec,
                            hudIconColor,
                            font,
                            shiftX,
                            alpha);
                } else {
                    this.renderMiscTab(
                            r,
                            contentStartX,
                            contentClipY,
                            contentW,
                            contentClipH,
                            mx - shiftX,
                            my,
                            deltaSec,
                            hudIconColor,
                            font,
                            shiftX,
                            alpha);
                }

                r.popTransform();
                r.popAlpha();
            }
        }

        r.popClipRect();
        r.rect(x + lineMargin, bottomLineY, w - lineMargin * 2.0F, 0.6F, 0.0F, -14540512);
        float footerTextY = bottomLineY + footerH / 2.0F + 2.5F;
        float footerFontSize = 11.5F;
        int footerColor = -8618621;
        String footerStatus;
        String footerCount;
        if (this.selectedTopTab == 0) {
            int selectedCount = 0;

            for (PotionMenuScreen.PotionChoice pc : allPotions) {
                if (this.isPotionActive(pc)) {
                    selectedCount++;
                }
            }

            footerStatus = selectedCount > 0 ? "Выбрано зелий" : "Зелья не выбраны";
            footerCount = String.valueOf(selectedCount);
        } else {
            int boundCount = 0;

            for (PotionMenuScreen.PotionChoice pcx : allPotions) {
                if (getPotionBind(pcx) != -1) {
                    boundCount++;
                }
            }

            footerStatus = boundCount > 0 ? "Назначено биндов" : "Бинды не назначены";
            footerCount = String.valueOf(boundCount);
        }

        float footerLeftX = x + lineMargin + 2.0F;
        r.text(font, footerLeftX, footerTextY, footerFontSize, footerStatus, footerColor);
        float countW = r.measureText(font, footerCount, footerFontSize).width;
        float footerRightX = x + w - lineMargin - 2.0F - countW;
        r.text(font, footerRightX, footerTextY, footerFontSize, footerCount, footerColor);
    }

    private void renderPotionsTab(
            Renderer2D r,
            float x,
            float w,
            float secondLineY,
            float contentClipY,
            float contentClipH,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font,
            float shiftX,
            float tabAlpha) {
        float tabH = 19.0F;
        float rowGap = 6.0F;
        float tabRounding = 5.0F;
        List<PotionMenuScreen.PotionChoice> displayPotions = allPotions;
        int totalRows = (displayPotions.size() + 2) / 3;
        float totalItemsH = 8.0F + totalRows * (tabH + rowGap) + 12.0F;
        float maxScroll = Math.max(0.0F, totalItemsH - contentClipH);
        this.targetItemsScrollY = MathHelper.clamp(this.targetItemsScrollY, -maxScroll, 0.0F);
        this.itemsScrollY =
                this.itemsScrollY
                        + (this.targetItemsScrollY - this.itemsScrollY)
                                * Math.min(deltaSec * 14.0F, 1.0F);
        if (displayPotions.isEmpty()) {
            r.textCenter(
                    font,
                    x + w / 2.0F,
                    contentClipY + contentClipH / 2.0F,
                    12.0F,
                    "Зелья не добавлены",
                    1895825407);
        } else {
            float itemBtnW = 100.0F;
            float itemSpacing = 8.0F;
            float[] itemColXs =
                    new float[] {
                        x + 12.0F,
                        x + 12.0F + itemBtnW + itemSpacing,
                        x + 12.0F + (itemBtnW + itemSpacing) * 2.0F
                    };

            for (int k = 0; k < displayPotions.size(); k++) {
                PotionMenuScreen.PotionChoice choice = displayPotions.get(k);
                int col = k % 3;
                int row = k / 3;
                float bx = itemColXs[col];
                float by = secondLineY + 8.0F + row * (tabH + rowGap) + this.itemsScrollY;
                if (!(by + tabH < contentClipY - 10.0F)
                        && !(by > contentClipY + contentClipH + 10.0F)) {
                    boolean isSelected = this.isPotionActive(choice);
                    boolean hovered =
                            mx >= bx
                                    && mx <= bx + itemBtnW
                                    && my >= by
                                    && my <= by + tabH
                                    && my >= contentClipY
                                    && my <= contentClipY + contentClipH;
                    float targetAnim = isSelected ? 1.0F : (hovered ? 0.65F : 0.0F);
                    if (k < this.potionHoverAnims.length) {
                        this.potionHoverAnims[k] =
                                this.potionHoverAnims[k]
                                        + (targetAnim - this.potionHoverAnims[k])
                                                * Math.min(deltaSec * 14.0F, 1.0F);
                    }

                    float anim =
                            k < this.potionHoverAnims.length
                                    ? this.potionHoverAnims[k]
                                    : targetAnim;
                    if (anim > 0.01F) {
                        int baseBg = ColorUtil.getColor(29, 28, 27, (int) (255.0F * anim));
                        int selBg =
                                ColorUtil.getOverallColorFrom(
                                        672996379, hudIconColor, anim * 0.45F);
                        int bgColor = isSelected ? selBg : baseBg;
                        r.drawSquircle(
                                bx,
                                by,
                                itemBtnW,
                                tabH,
                                0.0F,
                                BorderRadius.all(tabRounding),
                                bgColor);
                        int outlineColor =
                                isSelected
                                        ? ColorUtil.getOverallColorFrom(
                                                858269478, hudIconColor, anim * 0.7F)
                                        : ColorUtil.getColor(40, 39, 38, (int) (255.0F * anim));
                        r.drawOutlineRectangle(
                                bx, by, itemBtnW, tabH, tabRounding, 0.6F, outlineColor);
                    }

                    int baseTextColor = -8618621;
                    int activeTextColor = -1;
                    int curTextColor =
                            ColorUtil.getOverallColorFrom(baseTextColor, activeTextColor, anim);
                    float itemIconSize = 13.5F;
                    float iconX = bx + 5.0F;
                    float iconY = by + (tabH - itemIconSize) / 2.0F;
                    if (tabAlpha > 0.05F) {
                        this.itemIconsToDraw.add(
                                new PotionMenuScreen.ItemIconDraw(
                                        choice.stack, iconX + shiftX, iconY, itemIconSize));
                    }

                    FontObject itemFont =
                            FontRegistry.SF_MEDIUM != null ? FontRegistry.SF_MEDIUM : font;
                    float itemTextX = bx + 22.0F;
                    float itemTextY = by + tabH / 2.0F + 2.5F;
                    float itemFontSize = 11.0F;
                    float maxTextW = itemBtnW - 25.0F;
                    String displayName = formatPotionDisplayName(choice.name);
                    if (r.measureText(itemFont, displayName, itemFontSize).width > maxTextW) {
                        while (displayName.length() > 2
                                && r.measureText(itemFont, displayName + "..", itemFontSize).width
                                        > maxTextW) {
                            displayName = displayName.substring(0, displayName.length() - 1);
                        }

                        displayName = displayName + "..";
                    }

                    r.text(itemFont, itemTextX, itemTextY, itemFontSize, displayName, curTextColor);
                }
            }

            if (maxScroll > 0.0F) {
                float scrollbarW = 1.5F;
                float scrollbarX = x + w - 12.0F - scrollbarW;
                float scrollbarH = Math.max(16.0F, contentClipH * (contentClipH / totalItemsH));
                float scrollProgress = -this.itemsScrollY / maxScroll;
                float scrollbarY = contentClipY + scrollProgress * (contentClipH - scrollbarH);
                r.drawSquircle(
                        scrollbarX,
                        scrollbarY,
                        scrollbarW,
                        scrollbarH,
                        0.0F,
                        BorderRadius.all(0.75F),
                        822083583);
            }
        }
    }

    private void renderMiscTab(
            Renderer2D r,
            float contentStartX,
            float contentClipY,
            float contentW,
            float contentClipH,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font,
            float shiftX,
            float tabAlpha) {
        float rowH = 22.0F;
        float rowGap = 4.0F;
        float list1H = allPotions.size() * (rowH + rowGap);
        float totalMiscH = 6.0F + list1H + 14.0F + allPotions.size() * (rowH + rowGap) + 10.0F;
        float maxScroll = Math.max(0.0F, totalMiscH - contentClipH);
        this.targetMiscScrollY = MathHelper.clamp(this.targetMiscScrollY, -maxScroll, 0.0F);
        this.miscScrollY =
                this.miscScrollY
                        + (this.targetMiscScrollY - this.miscScrollY)
                                * Math.min(deltaSec * 14.0F, 1.0F);
        if (allPotions.isEmpty()) {
            r.textCenter(
                    font,
                    contentStartX + contentW / 2.0F,
                    contentClipY + contentClipH / 2.0F,
                    12.0F,
                    "Зелья не добавлены",
                    1895825407);
        } else {
            for (int k = 0; k < allPotions.size(); k++) {
                PotionMenuScreen.PotionChoice choice = allPotions.get(k);
                float ry = contentClipY + 6.0F + k * (rowH + rowGap) + this.miscScrollY;
                if (!(ry + rowH < contentClipY - 10.0F)
                        && !(ry > contentClipY + contentClipH + 10.0F)) {
                    boolean hovered =
                            mx >= contentStartX
                                    && mx <= contentStartX + contentW
                                    && my >= ry
                                    && my <= ry + rowH
                                    && my >= contentClipY
                                    && my <= contentClipY + contentClipH;
                    float targetAnim = hovered ? 1.0F : 0.0F;
                    if (k < this.miscHoverAnims.length) {
                        this.miscHoverAnims[k] =
                                this.miscHoverAnims[k]
                                        + (targetAnim - this.miscHoverAnims[k])
                                                * Math.min(deltaSec * 14.0F, 1.0F);
                    }

                    float anim =
                            k < this.miscHoverAnims.length ? this.miscHoverAnims[k] : targetAnim;
                    int bgColor = ColorUtil.getColor(29, 28, 27, (int) (180.0F + 75.0F * anim));
                    r.drawSquircle(
                            contentStartX,
                            ry,
                            contentW,
                            rowH,
                            0.0F,
                            BorderRadius.all(5.0F),
                            bgColor);
                    int outlineColor =
                            ColorUtil.getColor(40, 39, 38, (int) (160.0F + 95.0F * anim));
                    r.drawOutlineRectangle(
                            contentStartX, ry, contentW, rowH, 5.0F, 0.6F, outlineColor);
                    float iconSize = 14.0F;
                    float iconX = contentStartX + 6.0F;
                    float iconY = ry + (rowH - iconSize) / 2.0F;
                    if (tabAlpha > 0.05F) {
                        this.itemIconsToDraw.add(
                                new PotionMenuScreen.ItemIconDraw(
                                        choice.stack, iconX + shiftX, iconY, iconSize));
                    }

                    int bindKey = getPotionBind(choice);
                    boolean isBindingThis =
                            this.bindingPotion != null
                                    && this.isSamePotion(this.bindingPotion, choice);
                    String bindStr =
                            isBindingThis
                                    ? "..."
                                    : (bindKey != -1 && bindKey != -100
                                            ? KeyMapper.getKey(bindKey)
                                            : "None");
                    float bindTextW = r.measureText(font, bindStr, 11.0F).width;
                    float boxW = Math.max(36.0F, bindTextW + 14.0F);
                    float boxH = 15.0F;
                    float boxX = contentStartX + contentW - boxW - 6.0F;
                    float boxY = ry + (rowH - boxH) / 2.0F;
                    boolean boxHovered =
                            mx >= boxX
                                    && mx <= boxX + boxW
                                    && my >= boxY
                                    && my <= boxY + boxH
                                    && my >= contentClipY
                                    && my <= contentClipY + contentClipH;
                    int boxBg =
                            isBindingThis
                                    ? ColorUtil.reAlphaInt(hudIconColor, 120)
                                    : (boxHovered ? 905969663 : 553648127);
                    r.drawSquircle(boxX, boxY, boxW, boxH, 0.0F, BorderRadius.all(3.5F), boxBg);
                    int boxOutline =
                            isBindingThis ? hudIconColor : (boxHovered ? 1627389951 : 822083583);
                    r.drawOutlineRectangle(boxX, boxY, boxW, boxH, 3.5F, 0.6F, boxOutline);
                    float btx = boxX + (boxW - bindTextW) / 2.0F;
                    float bty = boxY + boxH / 2.0F + 1.8F;
                    int btc = isBindingThis ? -1 : (bindKey != -1 ? -1 : -8618621);
                    r.text(font, btx, bty, 11.0F, bindStr, btc);
                    FontObject itemFont =
                            FontRegistry.SF_MEDIUM != null ? FontRegistry.SF_MEDIUM : font;
                    float textX = iconX + iconSize + 6.0F;
                    float textY = ry + rowH / 2.0F + 2.8F;
                    float fontSize = 11.5F;
                    float maxTextW = boxX - textX - 8.0F;
                    String displayName = formatPotionDisplayName(choice.name);
                    if (r.measureText(itemFont, displayName, fontSize).width > maxTextW) {
                        while (displayName.length() > 2
                                && r.measureText(itemFont, displayName + "..", fontSize).width
                                        > maxTextW) {
                            displayName = displayName.substring(0, displayName.length() - 1);
                        }

                        displayName = displayName + "..";
                    }

                    r.text(itemFont, textX, textY, fontSize, displayName, -1);
                }
            }

            float sepY = contentClipY + 6.0F + list1H + 6.0F + this.miscScrollY;
            if (sepY >= contentClipY - 2.0F && sepY <= contentClipY + contentClipH + 2.0F) {
                r.rect(contentStartX + 4.0F, sepY, contentW - 8.0F, 0.6F, 0.0F, -14540512);
            }

            float list2StartY = sepY + 8.0F;

            for (int kx = 0; kx < allPotions.size(); kx++) {
                PotionMenuScreen.PotionChoice choice = allPotions.get(kx);
                float ry = list2StartY + kx * (rowH + rowGap);
                if (!(ry + rowH < contentClipY - 10.0F)
                        && !(ry > contentClipY + contentClipH + 10.0F)) {
                    boolean hoveredx =
                            mx >= contentStartX
                                    && mx <= contentStartX + contentW
                                    && my >= ry
                                    && my <= ry + rowH
                                    && my >= contentClipY
                                    && my <= contentClipY + contentClipH;
                    float targetAnimx = hoveredx ? 1.0F : 0.0F;
                    if (kx < this.underSelfHoverAnims.length) {
                        this.underSelfHoverAnims[kx] =
                                this.underSelfHoverAnims[kx]
                                        + (targetAnimx - this.underSelfHoverAnims[kx])
                                                * Math.min(deltaSec * 14.0F, 1.0F);
                    }

                    float animx =
                            kx < this.underSelfHoverAnims.length
                                    ? this.underSelfHoverAnims[kx]
                                    : targetAnimx;
                    int bgColorx = ColorUtil.getColor(29, 28, 27, (int) (180.0F + 75.0F * animx));
                    r.drawSquircle(
                            contentStartX,
                            ry,
                            contentW,
                            rowH,
                            0.0F,
                            BorderRadius.all(5.0F),
                            bgColorx);
                    int outlineColorx =
                            ColorUtil.getColor(40, 39, 38, (int) (160.0F + 95.0F * animx));
                    r.drawOutlineRectangle(
                            contentStartX, ry, contentW, rowH, 5.0F, 0.6F, outlineColorx);
                    float iconSizex = 14.0F;
                    float iconXx = contentStartX + 6.0F;
                    float iconYx = ry + (rowH - iconSizex) / 2.0F;
                    if (tabAlpha > 0.05F) {
                        this.itemIconsToDraw.add(
                                new PotionMenuScreen.ItemIconDraw(
                                        choice.stack, iconXx + shiftX, iconYx, iconSizex));
                    }

                    boolean isUnderSelf = isPotionUnderSelf(choice);
                    float targetToggle = isUnderSelf ? 1.0F : 0.0F;
                    if (kx < this.underSelfToggleAnims.length) {
                        this.underSelfToggleAnims[kx] =
                                this.underSelfToggleAnims[kx]
                                        + (targetToggle - this.underSelfToggleAnims[kx])
                                                * Math.min(deltaSec * 16.0F, 1.0F);
                    }

                    float toggleAnim =
                            kx < this.underSelfToggleAnims.length
                                    ? this.underSelfToggleAnims[kx]
                                    : targetToggle;
                    float switchW = 14.0F;
                    float switchH = 9.0F;
                    float switchX = contentStartX + contentW - switchW - 8.0F;
                    float switchY = ry + (rowH - switchH) / 2.0F;
                    float switchRounding = switchH / 2.0F;
                    String toggleLabel = "Под себя";
                    float labelW = r.measureText(font, toggleLabel, 11.0F).width;
                    float labelX = switchX - labelW - 6.0F;
                    float labelY = ry + rowH / 2.0F + 2.5F;
                    int labelColor = ColorUtil.getOverallColorFrom(-8618621, -1, toggleAnim);
                    r.text(font, labelX, labelY, 11.0F, toggleLabel, labelColor);
                    int btnInactive = ColorUtil.getColor(30, 29, 28, 255);
                    int currentBg =
                            ColorUtil.getOverallColorFrom(btnInactive, hudIconColor, toggleAnim);
                    int outlineInactive = -14014168;
                    int outlineActive = ColorUtil.applyOpacity(hudIconColor, 0.9F);
                    int finalOutline =
                            ColorUtil.getOverallColorFrom(
                                    outlineInactive, outlineActive, toggleAnim);
                    r.drawSquircle(
                            switchX,
                            switchY,
                            switchW,
                            switchH,
                            0.0F,
                            BorderRadius.all(switchRounding),
                            currentBg);
                    r.drawOutlineRectangle(
                            switchX, switchY, switchW, switchH, switchRounding, 0.5F, finalOutline);
                    float knobRadius = 3.0F + 0.3F * toggleAnim;
                    float knobY = switchY + switchH / 2.0F;
                    float knobOffX = switchX + 1.2F + 3.0F;
                    float knobOnX = switchX + switchW - 1.2F - 3.3F;
                    float knobX = knobOffX + (knobOnX - knobOffX) * toggleAnim;
                    int knobColor = ColorUtil.getOverallColorFrom(-2763307, -1, toggleAnim);
                    r.drawCircle(knobX, knobY, knobRadius, knobColor);
                    FontObject itemFont =
                            FontRegistry.SF_MEDIUM != null ? FontRegistry.SF_MEDIUM : font;
                    float textX = iconXx + iconSizex + 6.0F;
                    float textY = ry + rowH / 2.0F + 2.8F;
                    float fontSize = 11.5F;
                    float maxTextW = labelX - textX - 8.0F;
                    String displayName = formatPotionDisplayName(choice.name);
                    if (r.measureText(itemFont, displayName, fontSize).width > maxTextW) {
                        while (displayName.length() > 2
                                && r.measureText(itemFont, displayName + "..", fontSize).width
                                        > maxTextW) {
                            displayName = displayName.substring(0, displayName.length() - 1);
                        }

                        displayName = displayName + "..";
                    }

                    r.text(itemFont, textX, textY, fontSize, displayName, -1);
                }
            }

            if (maxScroll > 0.0F) {
                float scrollbarW = 1.5F;
                float scrollbarX = contentStartX + contentW - 2.0F;
                float scrollbarH = Math.max(16.0F, contentClipH * (contentClipH / totalMiscH));
                float scrollProgress = -this.miscScrollY / maxScroll;
                float scrollbarY = contentClipY + scrollProgress * (contentClipH - scrollbarH);
                r.drawSquircle(
                        scrollbarX,
                        scrollbarY,
                        scrollbarW,
                        scrollbarH,
                        0.0F,
                        BorderRadius.all(0.75F),
                        822083583);
            }
        }
    }

    private void renderWheelPreview(
            Renderer2D r,
            float px,
            float py,
            float pw,
            float ph,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font) {
        if (ClickGui.blurHud.get()) {
            float blurStrength = ClickGui.blurStrengthHud.get().floatValue();
            r.blurSquircle(px, py, pw, ph, blurStrength, 0.0F, BorderRadius.all(6.0F), 1.0F);
        }

        r.drawSquircle(px, py, pw, ph, 0.0F, BorderRadius.all(6.0F), -15264235);
        r.drawOutlineRectangle(px, py, pw, ph, 6.0F, 0.5F, 872415231);
        FontObject headerIconFont = FontRegistry.ABUY != null ? FontRegistry.ABUY : font;
        String headerIcon = "B";
        float headerIconSize = 16.0F;
        float headerIconX = px + 12.0F;
        float headerIconY = py + 15.0F + 3.8F;
        r.text(headerIconFont, headerIconX, headerIconY, headerIconSize, headerIcon, hudIconColor);
        FontObject titleFont =
                FontRegistry.DELTA_SF_MEDIUM != null
                        ? FontRegistry.DELTA_SF_MEDIUM
                        : FontRegistry.SF_MEDIUM;
        float headerIconW = r.measureText(headerIconFont, headerIcon, headerIconSize).width;
        float titleFontSize = 14.0F;
        float titleTextX = headerIconX + headerIconW + 6.0F;
        float titleTextY = py + 15.0F + 3.0F;
        r.text(titleFont, titleTextX, titleTextY, titleFontSize, "Колесо зелий", -1);
        r.rect(px, py + 30.0F, pw, 0.6F, 0.0F, -14540512);
        Assist assist = Assist.getInstance();
        int count = assist != null ? assist.getPotionWheelSlotCount() : 4;
        int var47 = MathHelper.clamp(count, 3, 8);
        headerIconSize = 34.0F;
        headerIconX = py + ph - headerIconSize;
        headerIconY = py + 30.0F + (ph - 30.0F - headerIconSize) / 2.0F - 2.0F;
        float contentCenterX = px + pw / 2.0F;
        headerIconW = 44.0F;
        titleFontSize = 18.0F;
        titleTextX = headerIconW - titleFontSize;
        titleTextY = 360.0F / var47;
        float gapDeg = 4.0F;
        int hoveredSlot =
                this.getWheelHoverIndex(
                        mx, my, contentCenterX, headerIconY, titleTextX, headerIconW + 4.0F, var47);
        this.lastHoveredWheelSlot = hoveredSlot;
        float lerpFactor = 1.0F - (float) Math.exp(-deltaSec * 16.0F);

        for (int i = 0; i < var47; i++) {
            float target = i == hoveredSlot ? 1.0F : 0.0F;
            this.wheelHoverAnims[i] =
                    this.wheelHoverAnims[i] + (target - this.wheelHoverAnims[i]) * lerpFactor;
        }

        String hoveredPotionName = "";

        for (int i = 0; i < var47; i++) {
            ItemStack stack = assist != null ? assist.getPotionStackForIndex(i) : ItemStack.EMPTY;
            boolean hasItem = stack != null && !stack.isEmpty() && !stack.isOf(Items.AIR);
            if (i == hoveredSlot && hasItem) {
                hoveredPotionName = stack.getName().getString();
            }

            float anim = this.wheelHoverAnims[i];
            float curOuterR = headerIconW + anim * 2.5F;
            float curThickness = titleFontSize + anim * 1.5F;
            float midAngleDeg = 270.0F + titleTextY * (i + 0.5F);
            float midRad = (float) Math.toRadians(midAngleDeg);
            float shift = anim * 3.0F;
            float secCx = contentCenterX + (float) Math.cos(midRad) * shift;
            float secCy = headerIconY + (float) Math.sin(midRad) * shift;
            float startDeg = 270.0F + titleTextY * i + gapDeg / 2.0F;
            float pct = (titleTextY - gapDeg) / 360.0F;
            int baseArcColor = hasItem ? 721420287 : 452984831;
            int hoverArcColor = hasItem ? ColorUtil.reAlphaInt(hudIconColor, 180) : 1090519039;
            int arcColor = ColorUtil.getOverallColorFrom(baseArcColor, hoverArcColor, anim);
            r.circleOutline(secCx, secCy, curOuterR, startDeg, pct, arcColor, curThickness);
            float midR = headerIconW - titleFontSize / 2.0F;
            float ix = secCx + (float) Math.cos(midRad) * midR;
            float iy = secCy + (float) Math.sin(midRad) * midR;
            if (hasItem) {
                this.wheelIconsToDraw.add(
                        new PotionMenuScreen.ItemIconDraw(stack, ix - 7.0F, iy - 7.0F, 14.0F));
            } else {
                r.textCenter(FontRegistry.SF_BOLD, ix, iy + 3.5F, 11.0F, "+", -2130706433);
            }
        }

        if (!hoveredPotionName.isEmpty()) {
            float infoY = headerIconY + headerIconW + 13.0F;
            String shortName = formatPotionDisplayName(hoveredPotionName);
            if (r.measureText(font, shortName, 10.5F).width > pw - 16.0F) {
                while (shortName.length() > 2
                        && r.measureText(font, shortName + "..", 10.5F).width > pw - 16.0F) {
                    shortName = shortName.substring(0, shortName.length() - 1);
                }

                shortName = shortName + "..";
            }

            r.textCenter(font, contentCenterX, infoY, 10.5F, shortName, -1);
        }

        r.rect(px + 12.0F, headerIconX, pw - 24.0F, 0.6F, 0.0F, -14540512);
        float sliderTrackX = px + 14.0F;
        float sliderTrackW = pw - 28.0F;
        float sliderY = headerIconX + 10.0F;
        float targetSlider = var47;
        this.wheelSliderAnim =
                this.wheelSliderAnim
                        + (targetSlider - this.wheelSliderAnim) * Math.min(deltaSec * 16.0F, 1.0F);
        float ratio = MathHelper.clamp((this.wheelSliderAnim - 3.0F) / 5.0F, 0.0F, 1.0F);
        float fillW = sliderTrackW * ratio;
        r.rect(sliderTrackX, sliderY, sliderTrackW, 0.6F, 0.0F, -14540512);
        if (fillW > 0.5F) {
            r.rect(sliderTrackX, sliderY - 0.1F, fillW, 0.8F, 0.0F, hudIconColor);
        }

        float thumbRadius = 3.0F;
        float thumbX = sliderTrackX + fillW;
        float thumbY = sliderY + 0.3F;
        r.drawCircle(thumbX, thumbY, thumbRadius - 0.8F, -15264235);
        r.circleOutline(thumbX, thumbY, thumbRadius, 0.0F, 1.0F, -1, 0.9F);
        float footerTextY = headerIconX + 23.5F;
        String footerSlotsText = "Ячеек: " + var47 + " / 8";
        r.textCenter(font, contentCenterX, footerTextY, 11.0F, footerSlotsText, -8618621);
    }

    private void applyWheelSlider(float mx, float trackX, float trackW) {
        float ratio = MathHelper.clamp((mx - trackX) / trackW, 0.0F, 1.0F);
        int slots = Math.round(3.0F + ratio * 5.0F);
        slots = MathHelper.clamp(slots, 3, 8);
        Assist assist = Assist.getInstance();
        if (assist != null) {
            assist.potionWheelSlots.set(slots);
            this.syncSelectedFromAssist();
        }
    }

    private int getWheelHoverIndex(
            float mx, float my, float cx, float cy, float innerR, float outerR, int count) {
        float dx = mx - cx;
        float dy = my - cy;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        if (!(dist < innerR) && !(dist > outerR)) {
            double ang = Math.atan2(dy, dx) + (Math.PI / 2);
            if (ang < 0.0) {
                ang += Math.PI * 2;
            }

            int idx = (int) Math.floor(ang / (Math.PI * 2) * count);
            return MathHelper.clamp(idx, 0, count - 1);
        } else {
            return -1;
        }
    }

    public boolean mouseClicked(Click click, boolean doubled) {
        float mx = (float) click.x();
        float my = (float) click.y();
        int button = click.button();
        float previewX = this.windowX + 340.0F + 12.0F;
        float previewY = this.windowY;
        if (this.bindingPotion != null && button > 1) {
            setPotionBind(this.bindingPotion, -(button + 100));
            this.bindingPotion = null;
            ClientSounds.getInstance().playModePickSound();
            return true;
        } else if (!(my >= this.windowY)
                || !(my <= this.windowY + 30.0F)
                || (!(mx >= this.windowX) || !(mx <= this.windowX + 340.0F))
                        && (!(mx >= previewX) || !(mx <= previewX + 150.0F))) {
            float tabLineY = this.windowY + 30.0F;
            float tabY = tabLineY + 6.0F;
            float tabH = 19.0F;
            float tabSpacing = 6.0F;
            float tabW = (316.0F - tabSpacing) / 2.0F;
            float[] tabXs =
                    new float[] {this.windowX + 12.0F, this.windowX + 12.0F + tabW + tabSpacing};

            for (int i = 0; i < 2; i++) {
                float tx = tabXs[i];
                if (mx >= tx && mx <= tx + tabW && my >= tabY && my <= tabY + tabH) {
                    if (this.selectedTopTab != i) {
                        this.selectedTopTab = i;
                        this.bindingPotion = null;
                        this.itemIconsToDraw.clear();
                        ClientSounds.getInstance().playModePickSound();
                    }

                    return true;
                }
            }

            if (this.selectedTopTab == 0) {
                tabLineY = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
                tabY = 20.0F;
                tabH = this.windowY + 225.0F - tabY;
                tabSpacing = tabLineY + 2.0F;
                tabW = tabH - tabSpacing - 2.0F;
                if (my >= tabSpacing && my <= tabSpacing + tabW) {
                    float itemBtnW = 100.0F;
                    float itemSpacing = 8.0F;
                    float[] itemColXs =
                            new float[] {
                                this.windowX + 12.0F,
                                this.windowX + 12.0F + itemBtnW + itemSpacing,
                                this.windowX + 12.0F + (itemBtnW + itemSpacing) * 2.0F
                            };
                    float tabHx = 19.0F;
                    float rowGap = 6.0F;

                    for (int k = 0; k < allPotions.size(); k++) {
                        int col = k % 3;
                        int row = k / 3;
                        float bx = itemColXs[col];
                        float by = tabLineY + 8.0F + row * (tabHx + rowGap) + this.itemsScrollY;
                        if (mx >= bx && mx <= bx + itemBtnW && my >= by && my <= by + tabHx) {
                            this.togglePotion(allPotions.get(k));
                            return true;
                        }
                    }
                }
            } else if (this.selectedTopTab == 1) {
                tabLineY = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
                tabY = 20.0F;
                tabH = this.windowY + 225.0F - tabY;
                tabSpacing = tabLineY + 2.0F;
                tabW = tabH - tabSpacing - 2.0F;
                float contentStartX = this.windowX + 12.0F;
                float contentW = 316.0F;
                if (my >= tabSpacing && my <= tabSpacing + tabW) {
                    float rowH = 22.0F;
                    float rowGap = 4.0F;

                    for (int kx = 0; kx < allPotions.size(); kx++) {
                        PotionMenuScreen.PotionChoice choice = allPotions.get(kx);
                        float ry = tabSpacing + 6.0F + kx * (rowH + rowGap) + this.miscScrollY;
                        if (mx >= contentStartX
                                && mx <= contentStartX + contentW
                                && my >= ry
                                && my <= ry + rowH) {
                            if (button == 1) {
                                setPotionBind(choice, -1);
                                this.bindingPotion = null;
                                ClientSounds.getInstance().playModePickSound();
                                return true;
                            }

                            if (button == 0) {
                                if (this.bindingPotion != null
                                        && this.isSamePotion(this.bindingPotion, choice)) {
                                    this.bindingPotion = null;
                                } else {
                                    this.bindingPotion = choice;
                                }

                                ClientSounds.getInstance().playModePickSound();
                                return true;
                            }
                        }
                    }

                    float list1H = allPotions.size() * (rowH + rowGap);
                    float sepY = tabSpacing + 6.0F + list1H + 6.0F + this.miscScrollY;
                    float list2StartY = sepY + 8.0F;

                    for (int kxx = 0; kxx < allPotions.size(); kxx++) {
                        PotionMenuScreen.PotionChoice choice = allPotions.get(kxx);
                        float ry = list2StartY + kxx * (rowH + rowGap);
                        if (mx >= contentStartX
                                && mx <= contentStartX + contentW
                                && my >= ry
                                && my <= ry + rowH
                                && button == 0) {
                            this.bindingPotion = null;
                            boolean current = isPotionUnderSelf(choice);
                            setPotionUnderSelf(choice, !current);
                            ClientSounds.getInstance().playModePickSound();
                            return true;
                        }
                    }

                    this.bindingPotion = null;
                }
            }

            tabLineY = previewX + 14.0F;
            tabY = 122.0F;
            tabH = previewY + 225.0F - 34.0F + 10.0F;
            if (mx >= tabLineY - 4.0F
                    && mx <= tabLineY + tabY + 4.0F
                    && my >= tabH - 6.0F
                    && my <= tabH + 7.0F) {
                this.isDraggingWheelSlider = true;
                this.applyWheelSlider(mx, tabLineY, tabY);
                return true;
            } else {
                if (this.lastHoveredWheelSlot != -1) {
                    Assist assist = Assist.getInstance();
                    if (assist != null) {
                        ItemStack st = assist.getPotionStackForIndex(this.lastHoveredWheelSlot);
                        if (st != null && !st.isEmpty() && !st.isOf(Items.AIR)) {
                            assist.setPotionSlotString(this.lastHoveredWheelSlot, "minecraft:air");
                            this.syncSelectedFromAssist();
                            ClientSounds.getInstance().playModePickSound();
                            return true;
                        }
                    }
                }

                return super.mouseClicked(click, doubled);
            }
        } else {
            this.isDragging = true;
            this.dragOffsetX = mx - this.windowX;
            this.dragOffsetY = my - this.windowY;
            return true;
        }
    }

    public boolean mouseReleased(Click click) {
        this.isDragging = false;
        this.isDraggingWheelSlider = false;
        return super.mouseReleased(click);
    }

    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        float mx = (float) click.x();
        float my = (float) click.y();
        if (this.isDraggingWheelSlider) {
            float previewX = this.windowX + 340.0F + 12.0F;
            float sliderTrackX = previewX + 14.0F;
            float sliderTrackW = 122.0F;
            this.applyWheelSlider(mx, sliderTrackX, sliderTrackW);
            return true;
        } else if (this.isDragging) {
            this.windowX = mx - this.dragOffsetX;
            this.windowY = my - this.dragOffsetY;
            return true;
        } else {
            return super.mouseDragged(click, offsetX, offsetY);
        }
    }

    public boolean mouseScrolled(
            double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.selectedTopTab == 0) {
            this.targetItemsScrollY += (float) (verticalAmount * 24.0);
            return true;
        } else if (this.selectedTopTab == 1) {
            this.targetMiscScrollY += (float) (verticalAmount * 24.0);
            return true;
        } else {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
    }

    public boolean charTyped(CharInput input) {
        return super.charTyped(input);
    }

    public boolean keyPressed(KeyInput input) {
        if (this.bindingPotion == null) {
            if (input.key() == 256) {
                this.close();
                return true;
            } else {
                return super.keyPressed(input);
            }
        } else {
            int key = input.key();
            if (key != 256 && key != 261 && key != 259) {
                setPotionBind(this.bindingPotion, key);
            } else {
                setPotionBind(this.bindingPotion, -1);
            }

            this.bindingPotion = null;
            ClientSounds.getInstance().playModePickSound();
            return true;
        }
    }

    public void close() {
        this.bindingPotion = null;
        this.isDraggingWheelSlider = false;
        this.itemIconsToDraw.clear();
        this.wheelIconsToDraw.clear();
        super.close();
    }

    private record ItemIconDraw(ItemStack stack, float screenX, float screenY, float size) {}

    public record PotionChoice(String name, ItemStack stack, boolean isServerPotion) {}
}
