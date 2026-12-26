package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.math.BlockPos;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin(ClientPlayerInteractionManager.class)
public interface ClientPlayerInteractionManagerAccessor {
    @org.spongepowered.asm.mixin.gen.Invoker("sendSequencedPacket")
    void diadlo$sendSequencedPacket(net.minecraft.client.world.ClientWorld world, net.minecraft.client.network.SequencedPacketCreator creator);

    @Accessor("blockBreakingCooldown")
    void setBlockBreakingCooldown(int var1);

    @Accessor("blockBreakingCooldown")
    int getBlockBreakingCooldown();

    @Accessor("currentBreakingPos")
    BlockPos diadlo$getCurrentBreakingPos();

    @Accessor("currentBreakingProgress")
    float diadlo$getCurrentBreakingProgress();

    @Accessor("breakingBlock")
    boolean diadlo$isBreakingBlock();
}
