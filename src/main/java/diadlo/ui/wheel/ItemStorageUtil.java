package diadlo.ui.wheel;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class ItemStorageUtil {
    public static WrapperLookup getLookup() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return (WrapperLookup)
                (mc != null && mc.world != null
                        ? mc.world.getRegistryManager()
                        : DynamicRegistryManager.EMPTY);
    }

    public static String encode(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            try {
                WrapperLookup lookup = getLookup();
                RegistryOps<JsonElement> ops = lookup.getOps(JsonOps.INSTANCE);
                DataResult<JsonElement> result = ItemStack.CODEC.encodeStart(ops, stack);
                return result.result()
                        .<String>map(JsonElement::toString)
                        .orElseGet(
                                () -> {
                                    Identifier id = Registries.ITEM.getId(stack.getItem());
                                    return id != null ? id.toString() : "";
                                });
            } catch (Throwable var5) {
                try {
                    Identifier id = Registries.ITEM.getId(stack.getItem());
                    return id != null ? id.toString() : "";
                } catch (Throwable var4) {
                    return "";
                }
            }
        } else {
            return "";
        }
    }

    public static ItemStack decode(String str) {
        if (str != null && !str.isBlank() && !str.equals("minecraft:air")) {
            try {
                if (str.startsWith("{")) {
                    WrapperLookup lookup = getLookup();
                    RegistryOps<JsonElement> ops = lookup.getOps(JsonOps.INSTANCE);
                    JsonElement elem = JsonParser.parseString(str);

                    try {
                        DataResult<ItemStack> parsed = ItemStack.CODEC.parse(ops, elem);
                        if (parsed.result().isPresent()) {
                            ItemStack parsedStack = (ItemStack) parsed.result().get();
                            if (parsedStack != null && !parsedStack.isEmpty()) {
                                return parsedStack;
                            }
                        }
                    } catch (Throwable var15) {
                    }

                    if (elem.isJsonObject()) {
                        JsonObject root = elem.getAsJsonObject();
                        if (root.has("id")) {
                            Identifier id = Identifier.tryParse(root.get("id").getAsString());
                            if (id != null) {
                                Item item = (Item) Registries.ITEM.get(id);
                                if (item != null && item != Items.AIR) {
                                    int count =
                                            root.has("count") ? root.get("count").getAsInt() : 1;
                                    ItemStack stack = new ItemStack(item, count);
                                    if (root.has("components")) {
                                        JsonObject comps = root.getAsJsonObject("components");
                                        if (comps.has("minecraft:custom_name")) {
                                            try {
                                                JsonElement nameElem =
                                                        comps.get("minecraft:custom_name");
                                                DataResult<Text> textParsed =
                                                        TextCodecs.CODEC.parse(ops, nameElem);
                                                if (textParsed.result().isPresent()) {
                                                    stack.set(
                                                            DataComponentTypes.CUSTOM_NAME,
                                                            (Text) textParsed.result().get());
                                                }
                                            } catch (Throwable var14) {
                                            }
                                        }

                                        if (comps.has("minecraft:custom_model_data")) {
                                            try {
                                                JsonObject cmdObj =
                                                        comps.getAsJsonObject(
                                                                "minecraft:custom_model_data");
                                                if (cmdObj.has("floats")) {
                                                    List<Float> floats = new ArrayList<>();

                                                    for (JsonElement fe :
                                                            cmdObj.getAsJsonArray("floats")) {
                                                        floats.add(fe.getAsFloat());
                                                    }

                                                    stack.set(
                                                            DataComponentTypes.CUSTOM_MODEL_DATA,
                                                            new CustomModelDataComponent(
                                                                    floats, List.of(), List.of(),
                                                                    List.of()));
                                                }
                                            } catch (Throwable var16) {
                                            }
                                        }
                                    }

                                    return stack;
                                }
                            }
                        }
                    }
                }

                String[] parts = str.split(";;", 3);
                String idStr = parts[0];
                String customName = parts.length > 1 ? parts[1] : "";
                Identifier id = Identifier.tryParse(idStr);
                if (id != null) {
                    Item item = (Item) Registries.ITEM.get(id);
                    if (item != null && item != Items.AIR) {
                        ItemStack stack = new ItemStack(item);
                        if (!customName.isEmpty()
                                && !customName.equals(item.getName().getString())) {
                            stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(customName));
                        }

                        return stack;
                    }
                }
            } catch (Throwable var17) {
            }

            return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }
    }
}
