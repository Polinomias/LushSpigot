package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.CorruptedFrameException;

import java.util.List;
import java.util.function.Supplier;

// Beanes: this should preferable be a ChannelInboundHandlerAdapter but to keep compatibility with plugins we still extend ByteToMessageDecoder
public class PacketDecoder extends ByteToMessageDecoder {
    private Supplier<Packet<?>>[] packetConstructors = new Supplier[0];

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof ByteBuf) {
            tryDecode(ctx, (ByteBuf) msg);
        } else {
            ctx.fireChannelRead(msg);
        }
    }

    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        throw new UnsupportedOperationException("LushSpigot replaces this with the velocity packet decoding!");
    }

    protected void tryDecode(ChannelHandlerContext ctx, ByteBuf buf) {
        // Only decode if the bytebuf is readable
        if (!ctx.channel().isActive() || !buf.isReadable()) {
            buf.release();
            return;
        }

        int originalReaderIndex = buf.readerIndex();
        int packetId = ProtocolUtils.readVarInt(buf);

        if (packetId < 0 || packetId >= packetConstructors.length) {
            buf.readerIndex(originalReaderIndex);
            ctx.fireChannelRead(buf);
            return;
        }

        Supplier<Packet<?>> supplier = packetConstructors[packetId];
        Packet<?> packet = supplier.get();

        try {
            try {
                packet.a(new PacketDataSerializer(buf));
            } catch (Exception e) {
                throw new CorruptedFrameException("Error decoding " + packet.getClass(), e);
            }

            if (buf.isReadable()) {
                throw new CorruptedFrameException("Packet sent for " + packet.getClass() + " was too "
                        + "big (expected " + buf.readerIndex() + " bytes, got " +  buf.writerIndex() + " bytes)");
            }
            ctx.fireChannelRead(packet);
        } finally {
            buf.release();
        }
    }

    public void setServerBoundConstructors(Supplier<Packet<?>>[] serverBoundConstructors) {
        this.packetConstructors = serverBoundConstructors;
    }
}