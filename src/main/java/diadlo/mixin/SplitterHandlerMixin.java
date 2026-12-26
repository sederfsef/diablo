package diadlo.mixin;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.encoding.VarInts;
import net.minecraft.network.handler.PacketSizeLogger;
import net.minecraft.network.handler.SplitterHandler;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Environment(EnvType.CLIENT)
@Mixin(SplitterHandler.class)
public class SplitterHandlerMixin {
    @Shadow @Final @Mutable private ByteBuf reusableBuf;
    @Shadow @Final private PacketSizeLogger packetSizeLogger;

    @Inject(
            method = "<init>(Lnet/minecraft/network/handler/PacketSizeLogger;)V",
            at = @At("RETURN"))
    private void diadlo$expandBuffer(PacketSizeLogger packetSizeLogger, CallbackInfo ci) {
        if (this.reusableBuf != null) {
            this.reusableBuf.release();
        }

        this.reusableBuf = Unpooled.directBuffer(5);
    }

    @Inject(
            method =
                    "decode(Lio/netty/channel/ChannelHandlerContext;Lio/netty/buffer/ByteBuf;Ljava/util/List;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$safeSplit(
            ChannelHandlerContext ctx, ByteBuf in, List<Object> out, CallbackInfo ci) {
        in.markReaderIndex();
        this.reusableBuf.clear();

        for (int i = 0; i < 5; i++) {
            if (!in.isReadable()) {
                in.resetReaderIndex();
                ci.cancel();
                return;
            }

            byte b = in.readByte();
            this.reusableBuf.writeByte(b);
            if (!VarInts.shouldContinueRead(b)) {
                int length = VarInts.read(this.reusableBuf);
                if (length <= 0) {
                    ci.cancel();
                    return;
                }

                if (in.readableBytes() < length) {
                    in.resetReaderIndex();
                    ci.cancel();
                    return;
                }

                if (this.packetSizeLogger != null) {
                    this.packetSizeLogger.increment(length + VarInts.getSizeInBytes(length));
                }

                out.add(in.readBytes(length));
                ci.cancel();
                return;
            }
        }

        in.resetReaderIndex();
        if (in.isReadable()) {
            in.readByte();
        }

        ci.cancel();
    }
}
