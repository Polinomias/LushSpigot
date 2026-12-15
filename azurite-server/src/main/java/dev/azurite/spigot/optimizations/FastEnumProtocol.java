package dev.azurite.spigot.optimizations;

import net.minecraft.server.Packet;

import java.util.function.Supplier;

public class FastEnumProtocol {

    public final Supplier<Packet<?>>[] suppliers;

    public FastEnumProtocol(Supplier<Packet<?>>[] suppliers) {
        this.suppliers = suppliers;
    }
}
