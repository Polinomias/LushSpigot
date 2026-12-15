package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;

import java.util.List;

@ChannelHandler.Sharable
public class PacketPrepender extends MessageToMessageEncoder<ByteBuf> {
    public static final PacketPrepender INSTANCE = new PacketPrepender();

    public PacketPrepender() {
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf buf, List<Object> out) {
        int readableBytes = buf.readableBytes();
        ByteBuf varIntBuffer = ctx.alloc().buffer(ProtocolUtils.varIntBytes(readableBytes));
        ProtocolUtils.writeVarInt(varIntBuffer, readableBytes);
        out.add(varIntBuffer);
        out.add(buf.retain());
    }
}
