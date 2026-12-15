package dev.azurite.spigot.optimizations;

import net.minecraft.server.NetworkManager;
import net.minecraft.server.Packet;

import java.util.LinkedList;

public class EntityTrackerLinkedList extends LinkedList<Packet<?>> {

    public final NetworkManager networkManager;

    public EntityTrackerLinkedList(NetworkManager networkManager) {
        this.networkManager = networkManager;
    }

    @Override
    public boolean add(Packet<?> o) {
        if (!networkManager.shouldSend(o)) {
            return false;
        }
        return super.add(o);
    }
}
