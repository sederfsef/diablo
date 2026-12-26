package diadlo.utils.shulker;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Environment(EnvType.CLIENT)
public final class ShulkerCache {
    private static final long TTL_MS = 1800000L;
    private static final Map<BlockPos, ShulkerCache.Entry> BY_POS = new ConcurrentHashMap<>();
    private static volatile BlockPos lastOpenedPos;

    private ShulkerCache() {}

    public static void put(BlockPos pos, DefaultedList<ItemStack> items) {
        if (pos != null && items != null && !isAllEmpty(items)) {
            BY_POS.put(
                    pos.toImmutable(), new ShulkerCache.Entry(items, System.currentTimeMillis()));
            cleanup();
        }
    }

    public static DefaultedList<ItemStack> getItems(BlockPos pos) {
        if (pos == null) {
            return null;
        } else {
            ShulkerCache.Entry e = BY_POS.get(pos);
            if (e == null) {
                return null;
            } else if (System.currentTimeMillis() - e.timestamp > 1800000L) {
                BY_POS.remove(pos);
                return null;
            } else {
                return e.items;
            }
        }
    }

    public static DefaultedList<ItemStack> getItemsAround(BlockPos center, int r) {
        if (center == null) {
            return null;
        } else {
            DefaultedList<ItemStack> hit = getItems(center);
            if (hit != null) {
                return hit;
            } else {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dy = -r; dy <= r; dy++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (dx != 0 || dy != 0 || dz != 0) {
                                DefaultedList<ItemStack> v = getItems(center.add(dx, dy, dz));
                                if (v != null) {
                                    return v;
                                }
                            }
                        }
                    }
                }

                return null;
            }
        }
    }

    public static void setLastOpenedPos(BlockPos pos) {
        lastOpenedPos = pos == null ? null : pos.toImmutable();
    }

    public static BlockPos getLastOpenedPos() {
        return lastOpenedPos;
    }

    public static void clear() {
        BY_POS.clear();
        lastOpenedPos = null;
    }

    private static void cleanup() {
        long now = System.currentTimeMillis();
        BY_POS.entrySet().removeIf(e -> now - e.getValue().timestamp > 1800000L);
    }

    private static boolean isAllEmpty(DefaultedList<ItemStack> items) {
        for (ItemStack s : items) {
            if (!s.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private static final class Entry {
        final DefaultedList<ItemStack> items;
        final long timestamp;

        Entry(DefaultedList<ItemStack> items, long timestamp) {
            this.items = items;
            this.timestamp = timestamp;
        }
    }
}
