package diadlo.mixin;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.encoding.VarInts;
import net.minecraft.network.handler.PacketInflater;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.zip.Inflater;

@Environment(EnvType.CLIENT)
@Mixin(PacketInflater.class)
public abstract class PacketInflaterMixin {
    @Shadow @Final private Inflater inflater;
    @Shadow private int compressionThreshold;
    @Shadow private boolean rejectsBadPackets;

    @Shadow
    protected abstract void setInputBuf(ByteBuf var1);

    @Inject(
            method =
                    "decode(Lio/netty/channel/ChannelHandlerContext;Lio/netty/buffer/ByteBuf;Ljava/util/List;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$safeDecode(
            ChannelHandlerContext ctx, ByteBuf in, List<Object> out, CallbackInfo ci) {
        if (!in.isReadable()) {
            ci.cancel();
        } else {
            try {
                int uncompressedSize = VarInts.read(in);
                if (uncompressedSize == 0) {
                    out.add(in.readBytes(in.readableBytes()));
                    ci.cancel();
                    return;
                }

                if (this.rejectsBadPackets) {
                    if (uncompressedSize < this.compressionThreshold) {
                        out.add(in.readBytes(in.readableBytes()));
                        ci.cancel();
                        return;
                    }

                    if (uncompressedSize > 8388608) {
                        in.skipBytes(in.readableBytes());
                        ci.cancel();
                        return;
                    }
                }

                this.setInputBuf(in);
                ByteBuf byteBuf = ctx.alloc().directBuffer(uncompressedSize);

                try {
                    ByteBuffer nioBuf = byteBuf.internalNioBuffer(0, uncompressedSize);
                    int posBefore = nioBuf.position();
                    this.inflater.inflate(nioBuf);
                    int actualInflated = nioBuf.position() - posBefore;
                    byteBuf.writerIndex(byteBuf.writerIndex() + actualInflated);
                    out.add(byteBuf);
                } catch (Exception var16) {
                    byteBuf.release();
                } finally {
                    this.inflater.reset();
                }
            } catch (Exception var18) {
                try {
                    this.inflater.reset();
                } catch (Exception var15) {
                }

                if (in.isReadable()) {
                    in.skipBytes(in.readableBytes());
                }
            }

            ci.cancel();
        }
    }
}
