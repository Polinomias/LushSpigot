package net.minecraft.server;

import com.mojang.authlib.properties.Property;
import com.velocitypowered.natives.compression.VelocityCompressor;
import com.velocitypowered.natives.util.Natives;
import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.api.protocol.PacketHandler;
import dev.azurite.spigot.optimizations.FastNetworkManager;
import dev.azurite.spigot.optimizations.ObjectMapList;
import io.netty.channel.*;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;
import io.netty.handler.timeout.TimeoutException;
import io.netty.util.AttributeKey;
import io.netty.util.ReferenceCountUtil;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.SecretKey;
import java.net.SocketAddress;
import java.util.List;
import java.util.UUID;

// Vortex - Removed useless packet queue
public class NetworkManager extends ChannelInboundHandlerAdapter {

    public static final AttributeKey<EnumProtocol> c = AttributeKey.valueOf("protocol");

    private static final Logger g = LogManager.getLogger();
    public Channel channel;
    public SocketAddress l;
    public UUID spoofedUUID;
    public Property[] spoofedProfile;
    public boolean preparing = true;
    private PacketListener m;
    private IChatBaseComponent n;
    private boolean p;

    // Azurite - Faster entity tracker methods
    public final FastNetworkManager fastNetworkManager;

    // Azurite - optimize protocol attribute by just not using it, we have to keep reference to the packet encoder & decoder ourselves because viaversion wraps around it in the pipeline
    private final PacketEncoder encoder;
    private final PacketDecoder decoder;
    private EnumProtocol currentProtocol;

    // Azurite - Constructor for plugin support that create fake network managers
    public NetworkManager(EnumProtocolDirection h) {
        this.fastNetworkManager = new FastNetworkManager(this);
        this.encoder = new PacketEncoder(); // These need to be created as the plugins wouldn't
        this.decoder = new PacketDecoder();
    }

    public NetworkManager(PacketEncoder encoder, PacketDecoder decoder) {
        this.fastNetworkManager = new FastNetworkManager(this);
        this.encoder = encoder;
        this.decoder = decoder;
    }

    private void setProtocol(EnumProtocol protocol) {
        this.currentProtocol = protocol;

        decoder.setServerBoundConstructors(protocol.fastEnumProtocol.suppliers);

        channel.attr(c).set(protocol); // This is kept for legacy purposes if any plugin uses it
        channel.config().setAutoRead(true);
    }

    private void writeAndFlush(EnumProtocol protocolSwitch, Packet<?> packet, GenericFutureListener<? extends Future<? super Void>>[] agenericfuturelistener) {
        if (protocolSwitch != null) {
            setProtocol(protocolSwitch);
        }
        ChannelFuture future = channel.writeAndFlush(packet);
        if (agenericfuturelistener != null) {
            future.addListeners(agenericfuturelistener);
        }
        future.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }

    public void channelActive(ChannelHandlerContext channelhandlercontext) throws Exception {
        super.channelActive(channelhandlercontext);

        channel = channelhandlercontext.channel();
        l = channel.remoteAddress();
        preparing = false;
        try {
            a(EnumProtocol.HANDSHAKING);
        } catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }

    public void a(EnumProtocol enumprotocol) {
        this.setProtocol(enumprotocol);
    }

    public void channelInactive(ChannelHandlerContext channelhandlercontext) {
        close(new ChatMessage("disconnect.endOfStream"));
    }

    public void exceptionCaught(ChannelHandlerContext channelhandlercontext, Throwable throwable) {
        ChatMessage chatmessage;
        if (throwable instanceof TimeoutException) {
            chatmessage = new ChatMessage("disconnect.timeout");
        } else {
            chatmessage = new ChatMessage("disconnect.genericReason", "Internal Exception: " + throwable);
        }
        close(chatmessage);
    }

    protected void a(ChannelHandlerContext channelhandlercontext, Packet packet) throws Exception {
        if (channel.isActive()) {
            try {
                if (shouldReceive(packet)) {
                    packet.a(m);
                }
            } catch (CancelledPacketHandleException ignored) {
            }
        }
    }

    public void a(PacketListener packetlistener) {
        Validate.notNull(packetlistener, "packetListener");
        m = packetlistener;
    }

    public void handle(Packet<?> packet) {
        if (channel != null && channel.isActive()) {
            a(packet, null);
        }
    }

    // Azurite start
    public void handle(List<Packet<?>> packets) {
        if (channel != null && channel.isActive()) {
            channel.eventLoop().execute(() -> {
                for (Packet<?> packet : packets) {
                    if (!shouldSend(packet)) {
                        continue;
                    }
                    ChannelFuture future = channel.write(packet);
                    future.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
                }
            });
        }
    }

    public void writePacketLazily(Packet<?> packet) {
        if (shouldSend(packet)) {
            fastNetworkManager.writePacketLazily(channel, packet);
        }
    }

    public void flushAndWriteCurrentQueue() {
        fastNetworkManager.flushAndWriteCurrentQueue(channel);
    }

    public boolean shouldSend(Packet<?> packet) {
        ObjectMapList<PacketHandler> packetHandlers = Azurite.getInstance().getPacketHandlers();
        if (packetHandlers.isEmpty()) {
            return true;
        }
        if (m instanceof PlayerConnection) {
            PlayerConnection playerConnection = (PlayerConnection) m;
            for (int p = 0; p < packetHandlers.count; p++) {
                PacketHandler handler = packetHandlers.elements[p];
                if (!handler.handleSentPacket(playerConnection, packet)) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean shouldReceive(Packet<?> packet) {
        ObjectMapList<PacketHandler> packetHandlers = Azurite.getInstance().getPacketHandlers();
        if (packetHandlers.isEmpty()) {
            return true;
        }
        if (m instanceof PlayerConnection) {
            PlayerConnection playerConnection = (PlayerConnection) m;
            for (int p = 0; p < packetHandlers.count; p++) {
                PacketHandler handler = packetHandlers.elements[p];
                if (!handler.handleReceivedPacket(playerConnection, packet)) {
                    return false;
                }
            }
        }
        return true;
    }
    // Azurite end

    public void a(Packet<?> packet, GenericFutureListener<? extends Future<? super Void>> genericfuturelistener, GenericFutureListener<? extends Future<? super Void>>... agenericfuturelistener) {
        if (channel != null && channel.isActive()) {
            a(packet, ArrayUtils.add(agenericfuturelistener, 0, genericfuturelistener));
        }
    }

    // Vortex - Avoid checking protocol & inEventLoop
    public void a(Packet<?> packet, GenericFutureListener<? extends Future<? super Void>>[]
            agenericfuturelistener) {
        EnumProtocol protocolForPacket = EnumProtocol.a(packet);
        EnumProtocol switchProtocol;

        if (protocolForPacket != currentProtocol) {
            switchProtocol = protocolForPacket;
            channel.config().setAutoRead(false);
        } else {
            switchProtocol = null;
        }

        if (channel.eventLoop().inEventLoop()) {
            writeAndFlush(switchProtocol, packet, agenericfuturelistener);
        } else {
            channel.eventLoop().execute(() -> writeAndFlush(switchProtocol, packet, agenericfuturelistener));
        }
    }

    public void a() {
        if (m instanceof IUpdatePlayerListBox) {
            ((IUpdatePlayerListBox) m).c();
        }
    }

    public void close(IChatBaseComponent ichatbasecomponent) {
        preparing = false;
        if (channel != null && channel.isActive()) {
            channel.close();
            n = ichatbasecomponent;
        }
    }

    public void a(SecretKey secretkey) {
        ChannelPipeline pp = channel.pipeline();
        pp.addBefore("splitter", "decrypt", new PacketDecrypter(MinecraftEncryption.a(2, secretkey)));
        pp.addBefore("prepender", "encrypt", new PacketEncrypter(MinecraftEncryption.a(1, secretkey)));
    }

    private static final boolean JAVA_11 = Double.parseDouble(System.getProperty("java.specification.version")) >= 11.0;

    public void a(int compressionThreshold) {
        if (compressionThreshold >= 0) {
            VelocityCompressor compressor = Natives.compress.get().create(-1); // Paper
            if (this.channel.pipeline().get("decompress") instanceof PacketDecompressor) {
                ((PacketDecompressor) this.channel.pipeline().get("decompress")).setThreshold(compressionThreshold);
            } else {
                this.channel.pipeline().addBefore("decoder", "decompress", new PacketDecompressor(compressor, compressionThreshold)); // Paper
            }

            if (this.channel.pipeline().get("compress") instanceof PacketCompressor) {
                ((PacketCompressor) this.channel.pipeline().get("compress")).setThreshold(compressionThreshold); // PandaSpigot - Fix wrong handler name used for cast to PacketCompressor
            } else {
                this.channel.pipeline().addBefore("encoder", "compress", new PacketCompressor(compressor, compressionThreshold)); // Paper
            }
        } else {
            if (this.channel.pipeline().get("decompress") instanceof PacketDecompressor) {
                this.channel.pipeline().remove("decompress");
            }

            if (this.channel.pipeline().get("compress") instanceof PacketCompressor) {
                this.channel.pipeline().remove("compress");
            }
        }
    }

    public void l() {
        if (channel != null && !channel.isActive()) {
            if (!p) {
                p = true;
                if (n != null) {
                    m.a(n);
                } else if (m != null) {
                    m.a(new ChatComponentText("Disconnected"));
                }
            } else {
                g.warn("handleDisconnection() called twice");
            }
        }
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        try {
            if (!channel.isActive()) {
                return;
            }

            if (msg instanceof Packet) {
                try {
                    Packet packet = (Packet<?>) msg;

                    if (!shouldReceive(packet)) {
                        return;
                    }

                    boolean firstNettyThread = packet instanceof PacketPlayInKeepAlive
                            || packet instanceof PacketPlayInChat
                            || packet instanceof PacketStatusInPing
                            || packet instanceof PacketStatusInStart
                            || packet instanceof PacketLoginInStart
                            || packet instanceof PacketLoginInEncryptionBegin
                            || packet instanceof PacketHandshakingInSetProtocol;

                    if (firstNettyThread) {
                        packet.a(m);
                    } else {
                        MinecraftServer.getServer().postToTasks(() -> {
                            packet.a(m);
                        });
                    }
                } catch (CancelledPacketHandleException ignored) {
                }
            }
        } finally {
            ReferenceCountUtil.release(msg);
        }
    }

    public boolean c() {
        return channel instanceof LocalChannel || channel instanceof LocalServerChannel;
    }

    public boolean g() {
        return channel != null && channel.isActive();
    }

    public boolean h() {
        return channel == null;
    }

    public PacketListener getPacketListener() {
        return m;
    }

    public IChatBaseComponent j() {
        return n;
    }

    public void k() {
        channel.config().setAutoRead(false);
    }

    public SocketAddress getSocketAddress() {
        return l;
    }

    public SocketAddress getRawAddress() {
        return channel.remoteAddress();
    }
}