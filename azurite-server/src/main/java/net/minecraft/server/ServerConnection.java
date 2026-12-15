package net.minecraft.server;

import com.google.common.collect.Lists;
import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.AzuriteConfig;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.*;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollIoHandler;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.kqueue.KQueue;
import io.netty.channel.kqueue.KQueueIoHandler;
import io.netty.channel.kqueue.KQueueServerSocketChannel;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.channel.uring.IoUring;
import io.netty.channel.uring.IoUringIoHandler;
import io.netty.channel.uring.IoUringServerSocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.util.concurrent.EventExecutor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.InetAddress;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

public class ServerConnection {

    public static boolean IS_USING_IO_URING = false;
    private static final boolean JAVA_9_OR_NEWER =
            Double.parseDouble(System.getProperty("java.specification.version")) >= 9.0;

    private static final Logger e = LogManager.getLogger();
    private static final WriteBufferWaterMark SERVER_WRITE_MARK = new WriteBufferWaterMark(1 << 20, 1 << 21);

    private final MinecraftServer f;
    private final List<ChannelFuture> g = Collections.synchronizedList(Lists.newArrayList());
    private final List<NetworkManager> h = AzuriteConfig.networkBlockingJoin.getValue() ?
            Lists.newArrayList() :
            Collections.synchronizedList(Lists.newArrayList());

    public volatile boolean d;

    // Paper start - prevent blocking on adding a new network manager while the server is ticking
    public final java.util.Queue<NetworkManager> pending = new java.util.concurrent.ConcurrentLinkedQueue<>();

    private void addPending() {
        if (!AzuriteConfig.networkBlockingJoin.getValue()) return;
        NetworkManager manager;
        while ((manager = pending.poll()) != null) {
            this.h.add(manager);
        }
    }
    // Paper end

    public ServerConnection(MinecraftServer minecraftserver) {
        f = minecraftserver;
        d = true;
    }

    // Beanes - copy from epoll
    public EventLoopGroup createEventLoopGroup(EventLoopType type, Supplier<IoHandlerFactory> ioHandlerFactorySupplier) {
        return new MultiThreadIoEventLoopGroup(
                type.getThreads(), ioHandlerFactorySupplier.get());
    }

    private enum EventLoopType {
        PARENT {
            @Override
            public int getThreads() {
                return AzuriteConfig.parentNettyThreads.getValue();
            }
        },
        CHILD {
            @Override
            public int getThreads() {
                return AzuriteConfig.childNettyThreads.getValue();
            }
        };

        public abstract int getThreads();
    }

    public void a(InetAddress inetaddress, int i) throws IOException {
        synchronized (g) {
            this.addPending();

            EventLoopGroup parentGroup = null, childGroup = null;
            Class<? extends ServerChannel> channel = null;

            if (f.ai()) {
                if (JAVA_9_OR_NEWER && AzuriteConfig.ioUring.getValue() && IoUring.isAvailable()) {
                    IS_USING_IO_URING = true;

                    channel = IoUringServerSocketChannel.class;
                    parentGroup = createEventLoopGroup(EventLoopType.PARENT, IoUringIoHandler::newFactory);
                    childGroup = createEventLoopGroup(EventLoopType.CHILD, IoUringIoHandler::newFactory);
                    e.info("Using IO Uring channel type, compression will be disabled");
                } else if (Epoll.isAvailable()) {
                    channel = EpollServerSocketChannel.class;
                    parentGroup = createEventLoopGroup(EventLoopType.PARENT, EpollIoHandler::newFactory);
                    childGroup = createEventLoopGroup(EventLoopType.CHILD, EpollIoHandler::newFactory);
                    e.info("Using Epoll channel type");
                } else if (KQueue.isAvailable()) {
                    channel = KQueueServerSocketChannel.class;
                    parentGroup = createEventLoopGroup(EventLoopType.PARENT, KQueueIoHandler::newFactory);
                    childGroup = createEventLoopGroup(EventLoopType.CHILD, KQueueIoHandler::newFactory);
                    e.info("Using kqueue channel type");
                }
            }
            if (channel == null) {
                channel = NioServerSocketChannel.class;
                parentGroup = createEventLoopGroup(EventLoopType.PARENT, NioIoHandler::newFactory);
                childGroup = createEventLoopGroup(EventLoopType.CHILD, NioIoHandler::newFactory);
                e.info("Using default channel type");
            }

            // Beanes - netty thread watchdog
            for (EventExecutor executor : childGroup) {
                executor.execute(() -> {
                    Azurite.getInstance().getNettyWatchdog().watchEventLoop(executor);
                });
            }

            g.add(new ServerBootstrap().channel(channel).childOption(ChannelOption.WRITE_BUFFER_WATER_MARK, SERVER_WRITE_MARK).childHandler(new ChannelInitializer<Channel>() {
                @Override
                protected void initChannel(Channel channel) {
                    try {
                        ChannelConfig config = channel.config();
                        config.setOption(ChannelOption.TCP_NODELAY, true);
                        config.setOption(ChannelOption.IP_TOS, 24); // IPTOS_LOWDELAY & IPTOS_THROUGHPUT
                        config.setOption(ChannelOption.TCP_FASTOPEN, 1);
                        config.setOption(ChannelOption.TCP_FASTOPEN_CONNECT, true);
                        config.setAllocator(ByteBufAllocator.DEFAULT);
                    } catch (ChannelException ignored) {
                    }

                    PacketDecoder decoder = new PacketDecoder();
                    PacketEncoder encoder = new PacketEncoder();

                    channel.pipeline()
                            .addLast("timeout", new ReadTimeoutHandler(30))
                            .addLast("splitter", new PacketSplitter())
                            .addLast("prepender", PacketPrepender.INSTANCE)
                            .addLast("decoder", decoder)
                            .addLast("encoder", encoder);

                    NetworkManager networkmanager = new NetworkManager(encoder, decoder);

                    // Azurite - Make network blocking toggleable
                    if (AzuriteConfig.networkBlockingJoin.getValue()) {
                        pending.add(networkmanager);

                    } else h.add(networkmanager);

                    channel.pipeline().addLast("packet_handler", networkmanager);
                    networkmanager.a(new HandshakeListener(f, networkmanager));

                    // Beanes - prevent netty watchdog errors on java compile (I assume)
                    Azurite.getInstance().getNettyWatchdog().newConnection();
                }
            }).group(parentGroup, childGroup).localAddress(inetaddress, i).bind().syncUninterruptibly());
        }
    }

    public void b() {
        this.d = false;
        for (ChannelFuture future : g) {
            try {
                future.channel().close().sync();
            } catch (InterruptedException interruptedexception) {
                e.error("Interrupted whilst closing channel");
            }
        }
    }

    public void c() {
        synchronized (h) {
            this.addPending(); // Paper

            Iterator<NetworkManager> iterator = h.iterator();
            while (iterator.hasNext()) {
                NetworkManager networkmanager = iterator.next();

                if (!networkmanager.h()) {
                    if (!networkmanager.g()) {
                        // Spigot Start
                        // Fix a race condition where a NetworkManager could be unregistered just before connection.
                        if (networkmanager.preparing) continue;
                        // Spigot End
                        iterator.remove();
                        networkmanager.l();
                    } else {
                        try {
                            networkmanager.a();
                        } catch (Exception exception) {
                            if (networkmanager.c()) {
                                CrashReport crashreport = CrashReport.a(exception, "Ticking memory connection");
                                CrashReportSystemDetails crashreportsystemdetails = crashreport.a("Ticking connection");

                                crashreportsystemdetails.a("Connection", networkmanager::toString);
                                throw new ReportedException(crashreport);
                            }

                            ServerConnection.e.warn("Failed to handle packet for {}", networkmanager.getSocketAddress(), exception);
                            ChatComponentText chatcomponenttext = new ChatComponentText("Internal server error");

                            networkmanager.a(new PacketPlayOutKickDisconnect(chatcomponenttext), future -> networkmanager.close(chatcomponenttext));
                            networkmanager.k();
                        }
                    }
                }
            }
        }
    }

    public MinecraftServer d() {
        return this.f;
    }
}
