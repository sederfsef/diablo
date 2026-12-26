package diadlo.utils.player;

import com.mojang.datafixers.util.Pair;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;

import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Environment(EnvType.CLIENT)
public class PlayerInventoryTracker {
    public static final PlayerInventoryTracker INSTANCE = new PlayerInventoryTracker();
    private final Map<String, TrackedPlayerInventory> trackedByName = new ConcurrentHashMap<>();
    private final Map<UUID, TrackedPlayerInventory> trackedByUuid = new ConcurrentHashMap<>();

    private PlayerInventoryTracker() {
        EventManager.register(this);
    }

    public static void init() {}

    public TrackedPlayerInventory getOrCreate(PlayerEntity player) {
        if (player == null) {
            return null;
        } else {
            UUID uuid = player.getUuid();
            String name = player.getName().getString();
            TrackedPlayerInventory inv = uuid != null ? this.trackedByUuid.get(uuid) : null;
            if (inv == null && name != null) {
                inv = this.trackedByName.get(name.toLowerCase());
            }

            if (inv == null) {
                inv = new TrackedPlayerInventory(name, uuid);
                if (uuid != null) {
                    this.trackedByUuid.put(uuid, inv);
                }

                if (name != null) {
                    this.trackedByName.put(name.toLowerCase(), inv);
                }
            } else {
                if (name != null && (inv.getName() == null || !inv.getName().equals(name))) {
                    inv.setName(name);
                    this.trackedByName.put(name.toLowerCase(), inv);
                }

                if (uuid != null && inv.getUuid() == null) {
                    inv.setUuid(uuid);
                    this.trackedByUuid.put(uuid, inv);
                }
            }

            return inv;
        }
    }

    public TrackedPlayerInventory getOrCreate(String name, UUID uuid) {
        if (name == null && uuid == null) {
            return null;
        } else {
            TrackedPlayerInventory inv = uuid != null ? this.trackedByUuid.get(uuid) : null;
            if (inv == null && name != null) {
                inv = this.trackedByName.get(name.toLowerCase());
            }

            if (inv == null) {
                inv = new TrackedPlayerInventory(name != null ? name : "Unknown", uuid);
                if (uuid != null) {
                    this.trackedByUuid.put(uuid, inv);
                }

                if (name != null) {
                    this.trackedByName.put(name.toLowerCase(), inv);
                }
            }

            return inv;
        }
    }

    public TrackedPlayerInventory findPlayer(String name) {
        if (name != null && !name.isEmpty()) {
            MinecraftClient mc = MinecraftClient.getInstance();
            TrackedPlayerInventory inv = this.trackedByName.get(name.toLowerCase());
            if (inv != null) {
                return inv;
            } else {
                for (Entry<String, TrackedPlayerInventory> entry : this.trackedByName.entrySet()) {
                    if (entry.getKey().equalsIgnoreCase(name)
                            || entry.getValue().getName() != null
                                    && entry.getValue().getName().equalsIgnoreCase(name)) {
                        return entry.getValue();
                    }
                }

                if (mc.world != null) {
                    for (PlayerEntity p : mc.world.getPlayers()) {
                        if (p.getName().getString().equalsIgnoreCase(name)) {
                            TrackedPlayerInventory newInv = this.getOrCreate(p);
                            newInv.updateFromWorldPlayer(p);
                            return newInv;
                        }
                    }
                }

                return null;
            }
        } else {
            return null;
        }
    }

    public List<String> getAllTrackedNames() {
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        MinecraftClient mc = MinecraftClient.getInstance();

        for (TrackedPlayerInventory inv : this.trackedByName.values()) {
            if (inv.getName() != null && !inv.getName().isEmpty()) {
                names.add(inv.getName());
            }
        }

        if (mc.world != null) {
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p != null && p.getName() != null) {
                    names.add(p.getName().getString());
                }
            }
        }

        return new ArrayList<>(names);
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != null && mc.player != null) {
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != null) {
                    TrackedPlayerInventory inv = this.getOrCreate(player);
                    if (inv != null) {
                        inv.updateFromWorldPlayer(player);
                    }
                }
            }
        }
    }

    @EventInit
    public void onPacket(EventPacket event) {
        if (!event.isSend()) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world != null) {
                if (event.getPacket() instanceof EntityEquipmentUpdateS2CPacket packet) {
                    if (mc.world.getEntityById(packet.getEntityId())
                            instanceof PlayerEntity player) {
                        TrackedPlayerInventory inv = this.getOrCreate(player);
                        if (inv != null) {
                            for (Pair<EquipmentSlot, ItemStack> slotPair :
                                    packet.getEquipmentList()) {
                                inv.updateEquipment(
                                        (EquipmentSlot) slotPair.getFirst(),
                                        (ItemStack) slotPair.getSecond());
                            }
                        }
                    }
                } else if (event.getPacket() instanceof EntityStatusS2CPacket packetx
                        && packetx.getStatus() == 35
                        && packetx.getEntity(mc.world) instanceof PlayerEntity playerx) {
                    TrackedPlayerInventory inv = this.getOrCreate(playerx);
                    if (inv != null) {
                        inv.recordObservedItem(new ItemStack(Items.TOTEM_OF_UNDYING));
                    }
                }
            }
        }
    }

    public void clear() {
        this.trackedByName.clear();
        this.trackedByUuid.clear();
    }
}
