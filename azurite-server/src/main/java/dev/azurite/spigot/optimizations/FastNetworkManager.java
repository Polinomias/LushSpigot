package dev.azurite.spigot.optimizations;

import dev.azurite.spigot.utils.NonWakeupNettyRunnable;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.server.NetworkManager;
import net.minecraft.server.Packet;

import java.util.List;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
@SuppressWarnings("unchecked")
public class FastNetworkManager {

    // Azurite start - Lazily write/queue entity tracker updates
    public final EntityTrackerLinkedList[] trackerQueue = new EntityTrackerLinkedList[4];

    public FastNetworkManager(NetworkManager networkManager) {
        // Create queues when init
        for (int i = 0; i < 4; i++) {
            trackerQueue[i] = new EntityTrackerLinkedList(networkManager);
        }
    }

    public void writePacketLazily(Channel channel, Packet<?> packet) {
        if (channel != null && channel.isActive()) {
            channel.eventLoop().execute(
                    new NonWakeupNettyRunnable(() -> channel.write(packet).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE))
            );
        }
    }

    public void flushAndWriteCurrentQueue(Channel channel) {
        if (channel != null && channel.isActive()) {
            // Tracker queue
            List<Packet<?>>[] writingTrackerQueues = new List[4];

            for (int i = 0; i < trackerQueue.length; i++) {
                EntityTrackerLinkedList packets = trackerQueue[i];
                writingTrackerQueues[i] = packets; // Copy list
                trackerQueue[i] = new EntityTrackerLinkedList(packets.networkManager);
            }

            // Write cloned & flush
            channel.eventLoop().execute(() -> {
                // Tracker packets
                for (List<Packet<?>> writingTrackerQueue : writingTrackerQueues) {
                    for (Packet<?> packet : writingTrackerQueue) {
                        ChannelFuture future = channel.write(packet);
                        future.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
                    }
                }

                // Flush packets
                channel.flush();
                // No longer needed
                for (int i = 0; i < writingTrackerQueues.length; i++) {
                    writingTrackerQueues[i].clear();
                    writingTrackerQueues[i] = null;
                }
            });
        }
    }
    // Azurite end
}