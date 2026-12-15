package net.minecraft.server;

import com.google.common.collect.Lists;
import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class PacketPlayOutUpdateAttributes implements Packet<PacketListenerPlayOut> {
    public int a;
    public final List<AttributeSnapshot> b = Lists.newArrayList();

    public PacketPlayOutUpdateAttributes() {
    }

    public PacketPlayOutUpdateAttributes(int i, Collection<AttributeInstance> collection) {
        this.a = i;
        for (AttributeInstance attributeinstance : collection) {
            this.b.add(new AttributeSnapshot(attributeinstance.getAttribute().getName(), attributeinstance.b(), attributeinstance.c()));
        }
    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.a = packetdataserializer.e();
        int i = packetdataserializer.readInt();

        for (int j = 0; j < i; ++j) {
            String s = packetdataserializer.c(64);
            double d0 = packetdataserializer.readDouble();
            ArrayList<AttributeModifier> arraylist = Lists.newArrayList();
            int k = packetdataserializer.e();

            for (int l = 0; l < k; ++l) {
                arraylist.add(new AttributeModifier(packetdataserializer.g(), "Unknown synced attribute modifier", packetdataserializer.readDouble(), packetdataserializer.readByte()));
            }

            this.b.add(new AttributeSnapshot(s, d0, arraylist));
        }

    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        packetdataserializer.b(this.a);
        packetdataserializer.writeInt(this.b.size());

        for (AttributeSnapshot snapshot : this.b) {
            packetdataserializer.a(snapshot.a());
            packetdataserializer.writeDouble(snapshot.b());
            packetdataserializer.b(snapshot.c().size());

            for (AttributeModifier modifier : snapshot.c()) {
                packetdataserializer.a(modifier.a());
                packetdataserializer.writeDouble(modifier.d());
                packetdataserializer.writeByte(modifier.c());
            }
        }
    }

    @Override
    public int getSize() {
        int size = ProtocolUtils.varIntBytes(this.a) + 4;

        for (AttributeSnapshot snapshot : this.b) {
            size += ProtocolUtils.getStringSize(snapshot.a()) + 8 + ProtocolUtils.varIntBytes(snapshot.c().size());

            size += (snapshot.c().size() * (16 + 8 + 1));
        }

        return size;
    }

    @Override
    public int getId() {
        return 0x20;
    }

    public void a(PacketListenerPlayOut packetlistenerplayout) {
        packetlistenerplayout.a(this);
    }


    public class AttributeSnapshot {

        public final String b;
        public final double c;
        public final Collection<AttributeModifier> d;

        public AttributeSnapshot(String s, double d0, Collection<AttributeModifier> collection) {
            this.b = s;
            this.c = d0;
            this.d = collection;
        }

        public String a() {
            return this.b;
        }

        public double b() {
            return this.c;
        }

        public Collection<AttributeModifier> c() {
            return this.d;
        }
    }
}
