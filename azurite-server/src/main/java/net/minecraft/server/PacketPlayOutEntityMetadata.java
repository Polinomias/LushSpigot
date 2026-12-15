package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;
import dev.azurite.spigot.utils.FixHealth;

import java.io.IOException;
import java.util.Iterator;
import java.util.List;

public class PacketPlayOutEntityMetadata implements Packet<PacketListenerPlayOut> {
    public int a;
    public List<DataWatcher.WatchableObject> b;

    public PacketPlayOutEntityMetadata(int entityId, DataWatcher watcher, boolean allMetadata) {
        this.a = entityId;
        this.b = allMetadata ? watcher.c() : watcher.b(); // if allmetadata is false it will only send the changed metadata
    }

    public PacketPlayOutEntityMetadata() {
    }

    // Constructor accepting List of change metadata
    public PacketPlayOutEntityMetadata(int entityId, List<DataWatcher.WatchableObject> list) {
        this.a = entityId;
        this.b = list;
    }

    // replaces health with 1.0F
    public PacketPlayOutEntityMetadata obfuscateHealth() {
        Iterator<DataWatcher.WatchableObject> iter = b.iterator();
        boolean found = false;
        while (iter.hasNext()) {
            DataWatcher.WatchableObject watchable = iter.next();
            if (watchable.a() == 6) {
                iter.remove();
                found = true;
            }
        }

        if (found) b.add(new DataWatcher.WatchableObject(3, 6, 1.0F));
        return this;
    }

    // Beanes - round health to fix rendering issue
    public void fixHealth() {
        for (DataWatcher.WatchableObject watchable : b) {
            if (watchable.a() == 6) {
                float hp = (float) watchable.b();
                watchable.a(FixHealth.roundHealth(hp));
            }
        }
    }

    // Beanes - toggleable own player potion particles
    public void removePotionParticles() {
        b.removeIf(w -> w.a() == 7 || w.a() == 8);
    }

    public void stripFireBit() {
        for (DataWatcher.WatchableObject watchable : b) {
            if (watchable.a() == 0) {
                byte bitmask = (byte) watchable.b();
                watchable.a(bitmask & ~0x01); // Strips the fire bit
            }
        }
    }

    public void a(PacketDataSerializer serializer) throws IOException {
        this.a = serializer.e();
        this.b = DataWatcher.b(serializer);
    }

    public void b(PacketDataSerializer serializer) throws IOException {
        serializer.b(this.a);
        DataWatcher.a(this.b, serializer);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a) + ProtocolUtils.getDataWatcherListSize(this.b);
    }

    @Override
    public int getId() {
        return 0x1c;
    }

    public void a(PacketListenerPlayOut listener) {
        listener.a(this);
    }

    public List<DataWatcher.WatchableObject> getData() {
        return this.b;
    }
}
