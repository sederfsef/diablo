package diadlo.module.impl.misc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.Identifier;

import platform.inject.accessors.HandledScreenAccessor;

import diadlo.engine.autobuy.ItemList;
import diadlo.engine.autosell.AutoSellItemList;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.ui.PotionMenuScreen;
import diadlo.ui.gui.util.ClientSounds;
import diadlo.ui.wheel.ItemStorageUtil;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.render.utils.ClipboardUtil;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@IModule(
        name = "ItemDumper",
        description = "Копирует NBT, иконку и название предмета по кнопке",
        category = Category.MISC,
        bind = 293)
@Environment(EnvType.CLIENT)
public class ItemDumper extends Module {
    private static ItemDumper INSTANCE;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public final ModeSetting targetMode =
            new ModeSetting("Режим", "AutoBuy", "AutoBuy", "AutoSell");
    public final BindSettings dumpKey = new BindSettings("Кнопка копирования", 293);

    public ItemDumper() {
        INSTANCE = this;
        this.addSettings(this.targetMode, this.dumpKey);
    }

    public static ItemDumper getInstance() {
        return INSTANCE;
    }

    public static void checkKey(int key) {
        if (INSTANCE != null && INSTANCE.enable) {
            int targetKey = 293;
            if (INSTANCE.dumpKey != null && INSTANCE.dumpKey.key != -1) {
                targetKey = INSTANCE.dumpKey.key;
            } else if (INSTANCE.bind != -1) {
                targetKey = INSTANCE.bind;
            }

            if (key == targetKey) {
                dumpCurrentItem();
            }
        }
    }

    public static boolean dumpCurrentItem() {
        if (INSTANCE != null && INSTANCE.enable) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null) {
                return false;
            } else {
                boolean isSell = INSTANCE.targetMode != null && INSTANCE.targetMode.is("AutoSell");
                String prefix = isSell ? "§c[AutoSell] " : "§c[AutoBuy] ";
                ItemStack stack = ItemStack.EMPTY;
                if (mc.currentScreen instanceof HandledScreen<?> handledScreen) {
                    try {
                        Slot slot = ((HandledScreenAccessor) handledScreen).getFocusedSlot();
                        if (slot != null && slot.hasStack() && !slot.getStack().isEmpty()) {
                            stack = slot.getStack();
                        }
                    } catch (Throwable var6) {
                    }
                }

                if (stack.isEmpty() && mc.player != null) {
                    ItemStack main = mc.player.getMainHandStack();
                    if (main != null && !main.isEmpty()) {
                        stack = main;
                    } else {
                        ItemStack off = mc.player.getOffHandStack();
                        if (off != null && !off.isEmpty()) {
                            stack = off;
                        }
                    }
                }

                if (stack.isEmpty()) {
                    ChatUtil.addText(
                            prefix
                                    + "Предмет не найден! Возьмите его в руку или наведите курсор в"
                                    + " инвентаре.");
                    return false;
                } else {
                    return processItemDump(stack);
                }
            }
        } else {
            return false;
        }
    }

    public static boolean processItemDump(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            MinecraftClient mc = MinecraftClient.getInstance();
            boolean isSell =
                    INSTANCE != null
                            && INSTANCE.targetMode != null
                            && INSTANCE.targetMode.is("AutoSell");
            String tag = isSell ? "[AutoSell]" : "[AutoBuy]";
            String colorTag = isSell ? "§a[AutoSell]" : "§a[AutoBuy]";
            String rawName = stack.getName().getString();
            if (ItemList.isIgnoredItem(rawName)) {
                ChatUtil.addText("§c" + tag + " Предмет из магазина/ссылка проигнорирован.");
                return false;
            } else {
                String cleanName = ItemList.cleanName(rawName);
                if (cleanName.isEmpty()) {
                    cleanName = stack.getItem().getName().getString();
                }

                if (ItemList.isIgnoredItem(cleanName)) {
                    ChatUtil.addText("§c" + tag + " Предмет из магазина/ссылка проигнорирован.");
                    return false;
                } else {
                    Identifier itemId = Registries.ITEM.getId(stack.getItem());
                    String idStr = itemId != null ? itemId.toString() : "minecraft:air";
                    String jsonEncoded = ItemStorageUtil.encode(stack);
                    String snbtStr = "";

                    try {
                        WrapperLookup lookup = ItemStorageUtil.getLookup();
                        RegistryOps<NbtElement> nbtOps = lookup.getOps(NbtOps.INSTANCE);
                        DataResult<NbtElement> nbtResult =
                                ItemStack.CODEC.encodeStart(nbtOps, stack);
                        if (nbtResult.result().isPresent()) {
                            snbtStr = ((NbtElement) nbtResult.result().get()).toString();
                        }
                    } catch (Throwable var14) {
                    }

                    String searchQuery = ItemList.cleanSearchQuery(cleanName);
                    String escapedJson = jsonEncoded.replace("\\", "\\\\").replace("\"", "\\\"");
                    String javaSnippet =
                            "add(new AutoBuyItem(ItemStorageUtil.decode(\""
                                    + escapedJson
                                    + "\"), \""
                                    + cleanName
                                    + "\", false).searchQuery(\""
                                    + searchQuery
                                    + "\"));";
                    ClipboardUtil.set(javaSnippet);
                    if (isSell) {
                        AutoSellItemList.applyCustomStack(cleanName, stack);
                    } else {
                        ItemList.applyCustomStack(cleanName, stack);
                    }

                    saveToFiles(mc, cleanName, idStr, jsonEncoded, snbtStr, javaSnippet, isSell);
                    if (isPotionStack(stack)) {
                        PotionMenuScreen.addPotion(cleanName, stack);
                        savePotionFile(mc, cleanName, jsonEncoded);
                        ChatUtil.addText(
                                colorTag
                                        + " §fЗелье §e"
                                        + cleanName
                                        + "§f добавлено в меню зелий!");
                    }

                    ClientSounds.getInstance().playModePickSound();
                    ChatUtil.addText(
                            colorTag + " §fПредмет §e" + cleanName + "§f успешно добавлен!");
                    ChatUtil.addText(
                            "§7Код добавлен в буфер обмена (Ctrl+V) и в diadlo_dumped_items.txt");
                    ChatUtil.addText(
                            "§7Иконка в меню "
                                    + (isSell ? "автопродажи" : "автопокупки")
                                    + " обновлена!");
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    private static void saveToFiles(
            MinecraftClient mc,
            String name,
            String idStr,
            String json,
            String snbt,
            String javaSnippet,
            boolean isSell) {
        if (mc != null && mc.runDirectory != null) {
            try {
                File customJsonFile =
                        isSell
                                ? new File(mc.runDirectory, "diadlo_autosell_custom_items.json")
                                : new File(mc.runDirectory, "diadlo_custom_items.json");
                JsonObject map = new JsonObject();
                if (customJsonFile.exists()) {
                    try (FileReader reader =
                            new FileReader(customJsonFile, StandardCharsets.UTF_8)) {
                        JsonElement parsed = JsonParser.parseReader(reader);
                        if (parsed.isJsonObject()) {
                            map = parsed.getAsJsonObject();
                        }
                    } catch (Throwable var21) {
                    }
                }

                map.addProperty(name, json);

                try (FileWriter writer = new FileWriter(customJsonFile, StandardCharsets.UTF_8)) {
                    GSON.toJson(map, writer);
                }
            } catch (Throwable var22) {
            }

            try {
                File txtFile = new File(mc.runDirectory, "diadlo_dumped_items.txt");
                String time = LocalDateTime.now().format(TIME_FORMAT);
                String modeStr = isSell ? "AutoSell" : "AutoBuy";
                String block =
                        "==================================================\n["
                                + time
                                + " | "
                                + modeStr
                                + "] Предмет: "
                                + name
                                + " (ID: "
                                + idStr
                                + ")\nJSON: "
                                + json
                                + "\nSNBT: "
                                + snbt
                                + "\nJava: "
                                + javaSnippet
                                + "\n==================================================\n\n";

                try (FileWriter fw = new FileWriter(txtFile, StandardCharsets.UTF_8, true)) {
                    fw.write(block);
                }
            } catch (Throwable var16) {
            }
        }
    }

    private static boolean isPotionStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        } else if (stack.getItem() instanceof PotionItem) {
            return true;
        } else {
            return stack.contains(DataComponentTypes.POTION_CONTENTS)
                    ? true
                    : stack.getItem() == Items.SPLASH_POTION
                            || stack.getItem() == Items.LINGERING_POTION;
        }
    }

    private static void savePotionFile(MinecraftClient mc, String name, String json) {
        if (mc != null && mc.runDirectory != null) {
            try {
                File customPotionFile = new File(mc.runDirectory, "diadlo_custom_potions.json");
                JsonObject map = new JsonObject();
                if (customPotionFile.exists()) {
                    try (FileReader reader =
                            new FileReader(customPotionFile, StandardCharsets.UTF_8)) {
                        JsonElement parsed = JsonParser.parseReader(reader);
                        if (parsed.isJsonObject()) {
                            map = parsed.getAsJsonObject();
                        }
                    } catch (Throwable var12) {
                    }
                }

                map.addProperty(name, json);

                try (FileWriter writer = new FileWriter(customPotionFile, StandardCharsets.UTF_8)) {
                    GSON.toJson(map, writer);
                }
            } catch (Throwable var13) {
            }
        }
    }
}
