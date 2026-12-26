package diadlo.module.impl.misc.autowarden;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.BiConsumer;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

final class ContainerSignScanner {
    static void scan(World world, Iterable<?> entities, Vec3d origin, BiConsumer<LootableContainerBlockEntity, String> consumer) {
        var signs = new ArrayList<SignBlockEntity>();
        for (Object entity : entities) if (entity instanceof SignBlockEntity sign) signs.add(sign);
        signs.sort(Comparator.comparingDouble(sign -> -origin.distanceTo(Vec3d.ofCenter(sign.getPos()))));
        for (var sign : signs) {
            var state = sign.getCachedState();
            Direction direction = state.contains(WallSignBlock.FACING) ? state.get(WallSignBlock.FACING).getOpposite() : Direction.DOWN;
            BlockEntity blockEntity = world.getBlockEntity(sign.getPos().offset(direction));
            if (blockEntity instanceof LootableContainerBlockEntity container)
                for (var text : sign.getText(true).getMessages(false)) consumer.accept(container, text.getString().toLowerCase(Locale.ROOT));
        }
    }
    static int containerSize(LootableContainerBlockEntity container) {
        var state = container.getCachedState();
        return state.contains(ChestBlock.CHEST_TYPE) && state.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE ? 54 : container.size();
    }
    private static Box box(World world, BlockPos pos, BlockState state) {
        var shape = state.getOutlineShape(world, pos);
        return shape.isEmpty() ? new Box(pos) : shape.getBoundingBox().offset(pos);
    }
    static Box containerBounds(World world, LootableContainerBlockEntity container) {
        BlockPos pos = container.getPos();
        BlockState state = container.getCachedState();
        Box bounds = box(world, pos, state);
        BlockPos other = otherHalf(world, pos, state);
        return other == null ? bounds : bounds.union(box(world, other, world.getBlockState(other)));
    }
    static BlockPos nearestContainerHalf(World world, LootableContainerBlockEntity container, Vec3d origin) {
        BlockPos pos = container.getPos();
        BlockState state = container.getCachedState();
        BlockPos other = otherHalf(world, pos, state);
        if (other == null) return pos;
        return WardenVisibility.closestPoint(box(world, other, world.getBlockState(other)), origin).squaredDistanceTo(origin)
                < WardenVisibility.closestPoint(box(world, pos, state), origin).squaredDistanceTo(origin) ? other : pos;
    }
    private static BlockPos otherHalf(World world, BlockPos pos, BlockState state) {
        if (!state.contains(ChestBlock.CHEST_TYPE) || state.get(ChestBlock.CHEST_TYPE) == ChestType.SINGLE) return null;
        BlockPos other = pos.offset(ChestBlock.getFacing(state));
        return world.getBlockState(other).getBlock() == state.getBlock() && world.getBlockEntity(other) instanceof ChestBlockEntity ? other : null;
    }
}
