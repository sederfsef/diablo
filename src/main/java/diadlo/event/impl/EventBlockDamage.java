package diadlo.event.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

import diadlo.event.Event;

@Environment(EnvType.CLIENT)
public class EventBlockDamage extends Event {
    private BlockState blockState;
    private BlockPos pos;
    private EventBlockDamage.State state;

    public EventBlockDamage(BlockState blockState, BlockPos pos, EventBlockDamage.State state) {
        this.blockState = blockState;
        this.pos = pos;
        this.state = state;
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    public void setBlockState(BlockState blockState) {
        this.blockState = blockState;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public void setPos(BlockPos pos) {
        this.pos = pos;
    }

    public EventBlockDamage.State getState() {
        return this.state;
    }

    public void setState(EventBlockDamage.State state) {
        this.state = state;
    }

    public static enum State {
        START,
        STOP;
    }
}
