package net.minecraft.server;

import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.optimizations.ProtocolUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.CorruptedFrameException;
import io.netty.handler.codec.EncoderException;
import io.netty.handler.codec.MessageToByteEncoder;
import io.netty.util.ReferenceCountUtil;

import java.io.IOException;

// Beanes: adds estimated size + based on velocity
// We also override the write method so that we do not need to get the packet id twice
// (We do not make our own ChannelOutboundHandlerAdapter as that would make plugins more incompatible)
public class PacketEncoder extends MessageToByteEncoder<Packet<?>> {
    private final boolean shouldCalculateSize = AzuriteConfig.calculatePacketSize.getValue();

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        ByteBuf buf = null;

        try {
            if (msg instanceof Packet<?>) {
                Packet<?> packet = (Packet<?>) msg;
                int id = packet.getId();

                if (id == -1) {
                    throw new IOException("Can't serialize unregistered packet");
                }

                // Beanes - option to pre calculate size of each packet: for chunk packets always do this as it's so big
                if (shouldCalculateSize || packet instanceof PacketPlayOutMapChunk || packet instanceof PacketPlayOutMapChunkBulk) {
                    buf = ctx.alloc().ioBuffer(ProtocolUtils.varIntBytes(id) + packet.getSize());
                } else {
                    buf = ctx.alloc().ioBuffer();
                }

                try {
                    ProtocolUtils.writeVarInt(buf, id);
                    try {
                        packet.b(new PacketDataSerializer(buf));
                    } catch (Throwable throwable) {
                        throw new CorruptedFrameException("Failed to serialize packet " + packet.getClass().getSimpleName() + " with id " + id, throwable);
                    }
                } finally {
                    ReferenceCountUtil.release(packet);
                }

                if (buf.isReadable()) {
                    ctx.write(buf, promise);
                } else {
                    buf.release();
                    ctx.write(Unpooled.EMPTY_BUFFER, promise);
                }

                buf = null;
            } else {
                ctx.write(msg, promise);
            }
        } catch (EncoderException var17) {
            EncoderException e = var17;
            throw e;
        } catch (Throwable var18) {
            Throwable e = var18;
            throw new EncoderException(e);
        } finally {
            if (buf != null) {
                buf.release();
            }

        }
    }

    @Override
    protected void encode(ChannelHandlerContext channelHandlerContext, Packet<?> packet, ByteBuf byteBuf) throws Exception {
        throw new UnsupportedOperationException("LushSpigot replaces this. If you need support for this feature please contact us.");
    }
}
