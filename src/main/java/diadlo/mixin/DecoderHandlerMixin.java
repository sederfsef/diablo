package diadlo.mixin;

import io.netty.buffer.ByteBuf;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.handler.DecoderHandler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(EnvType.CLIENT)
@Mixin(DecoderHandler.class)
public class DecoderHandlerMixin {
    @Redirect(
            method =
                    "decode(Lio/netty/channel/ChannelHandlerContext;Lio/netty/buffer/ByteBuf;Ljava/util/List;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lio/netty/buffer/ByteBuf;readableBytes()I",
                            ordinal = 1))
    private int diadlo$ignoreExtraBytes(ByteBuf byteBuf) {
        int readable = byteBuf.readableBytes();
        if (readable > 0) {
            byteBuf.skipBytes(readable);
        }

        return 0;
    }
}
