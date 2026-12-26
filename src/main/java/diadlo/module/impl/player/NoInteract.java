package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.impl.combat.AttackAura;

@IModule(
        name = "NoInteract",
        description = "Блокирует взаимодействие с блоками",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class NoInteract extends Module {
    private final BooleanSetting allBlocks = new BooleanSetting("Все блоки", false);
    private final BooleanSetting onlyWithAura = new BooleanSetting("Только с Attack Aura", false);
    private final BooleanSetting chests = new BooleanSetting("Сундуки", true);
    private final BooleanSetting trappedChests = new BooleanSetting("Сундуки с ловушкой", true);
    private final BooleanSetting barrels = new BooleanSetting("Бочки", true);
    private final BooleanSetting enderChests = new BooleanSetting("Эндер сундуки", true);
    private final BooleanSetting shulker = new BooleanSetting("Шалкеры", true);
    private final BooleanSetting hoppers = new BooleanSetting("Воронки", true);
    private final BooleanSetting furnaces = new BooleanSetting("Печи", true);
    private final BooleanSetting blastFurnaces = new BooleanSetting("Печи домны", true);
    private final BooleanSetting smokers = new BooleanSetting("Коптильни", true);
    private final BooleanSetting craftingTables = new BooleanSetting("Верстаки", true);
    private final BooleanSetting anvils = new BooleanSetting("Наковальни", true);
    private final BooleanSetting brewingStands = new BooleanSetting("Зельеварки", true);
    private final BooleanSetting enchantingTables = new BooleanSetting("Столы зачарований", true);
    private final BooleanSetting lecterns = new BooleanSetting("Амвоны", true);
    private final BooleanSetting beacons = new BooleanSetting("Биконы", true);
    private final BooleanSetting beds = new BooleanSetting("Кровати", true);
    private final BooleanSetting doors = new BooleanSetting("Двери", true);
    private final BooleanSetting trapdoors = new BooleanSetting("Люки", true);
    private final BooleanSetting buttons = new BooleanSetting("Кнопки", true);
    private final BooleanSetting levers = new BooleanSetting("Рычаги", true);
    private final BooleanSetting noteBlock = new BooleanSetting("Нотный блок", true);
    private final BooleanSetting jukebox = new BooleanSetting("Граммофоны", true);
    private final BooleanSetting minecarts = new BooleanSetting("Вагонетки", true);
    private final BooleanSetting boats = new BooleanSetting("Лодки", true);
    private final MultiBooleanSetting containers =
            new MultiBooleanSetting(
                    "Контейнеры",
                    this.chests,
                    this.trappedChests,
                    this.barrels,
                    this.enderChests,
                    this.shulker,
                    this.hoppers,
                    this.furnaces,
                    this.blastFurnaces,
                    this.smokers,
                    this.craftingTables,
                    this.anvils,
                    this.brewingStands,
                    this.enchantingTables,
                    this.lecterns,
                    this.beacons,
                    this.beds,
                    this.doors,
                    this.trapdoors,
                    this.buttons,
                    this.levers,
                    this.noteBlock,
                    this.jukebox,
                    this.minecarts,
                    this.boats);
    private static NoInteract instance;

    public NoInteract() {
        this.addSettings(this.allBlocks, this.onlyWithAura, this.containers);
        instance = this;
    }

    public static NoInteract getInstance() {
        return instance;
    }

    @EventInit
    public void onPacket(EventPacket e) {
        if (this.enable && e.isSend() && mc.player != null && mc.world != null) {
            if (this.onlyWithAura.get()) {
                AttackAura aura = Diadlo.get.manager.get(AttackAura.class);
                if (aura == null || !aura.enable || AttackAura.target == null) {
                    return;
                }
            }

            if (e.getPacket() instanceof PlayerInteractBlockC2SPacket packet) {
                BlockPos pos = packet.getBlockHitResult().getBlockPos();
                Block block = mc.world.getBlockState(pos).getBlock();
                if (this.shouldBlock(block)) {
                    e.cancel();
                }
            } else if (e.getPacket() instanceof PlayerInteractEntityC2SPacket packetx) {
                if (packetx.isPlayerSneaking()) {
                    return;
                }

                if (mc.crosshairTarget != null && mc.crosshairTarget.getType() == Type.ENTITY) {
                    Entity targetEntity = ((EntityHitResult) mc.crosshairTarget).getEntity();
                    if (targetEntity != null) {
                        if (this.minecarts.get()
                                && targetEntity instanceof AbstractMinecartEntity) {
                            e.cancel();
                        } else if (this.boats.get() && targetEntity instanceof BoatEntity) {
                            e.cancel();
                        }
                    }
                }
            }
        }
    }

    public boolean shouldBlock(Block block) {
        if (this.allBlocks.get()) {
            return true;
        } else if (!this.chests.get() || block != Blocks.CHEST && block != Blocks.TRAPPED_CHEST) {
            if (this.barrels.get() && block == Blocks.BARREL) {
                return true;
            } else if (this.enderChests.get() && block == Blocks.ENDER_CHEST) {
                return true;
            } else if (this.shulker.get() && block instanceof ShulkerBoxBlock) {
                return true;
            } else if (this.hoppers.get() && block == Blocks.HOPPER) {
                return true;
            } else if (this.furnaces.get() && block == Blocks.FURNACE) {
                return true;
            } else if (this.blastFurnaces.get() && block == Blocks.BLAST_FURNACE) {
                return true;
            } else if (this.smokers.get() && block == Blocks.SMOKER) {
                return true;
            } else if (this.craftingTables.get() && block == Blocks.CRAFTING_TABLE) {
                return true;
            } else if (this.anvils.get() && this.isAnvil(block)) {
                return true;
            } else if (this.brewingStands.get() && block == Blocks.BREWING_STAND) {
                return true;
            } else if (this.enchantingTables.get() && block == Blocks.ENCHANTING_TABLE) {
                return true;
            } else if (this.lecterns.get() && block == Blocks.LECTERN) {
                return true;
            } else if (this.beacons.get() && block == Blocks.BEACON) {
                return true;
            } else if (this.beds.get() && block instanceof BedBlock) {
                return true;
            } else if (this.doors.get() && block instanceof DoorBlock) {
                return true;
            } else if (this.trapdoors.get() && block instanceof TrapdoorBlock) {
                return true;
            } else if (this.buttons.get() && block instanceof ButtonBlock) {
                return true;
            } else if (this.levers.get() && block == Blocks.LEVER) {
                return true;
            } else {
                return this.noteBlock.get() && block == Blocks.NOTE_BLOCK
                        ? true
                        : this.jukebox.get() && block == Blocks.JUKEBOX;
            }
        } else {
            return true;
        }
    }

    private boolean isAnvil(Block block) {
        return block == Blocks.ANVIL
                || block == Blocks.CHIPPED_ANVIL
                || block == Blocks.DAMAGED_ANVIL;
    }
}
