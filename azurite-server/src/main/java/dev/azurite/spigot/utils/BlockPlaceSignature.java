package dev.azurite.spigot.utils;


import net.minecraft.server.Item;
import net.minecraft.server.PacketPlayInBlockPlace;

public class BlockPlaceSignature {
    private final Item item;
    private final long timestamp;

    public BlockPlaceSignature(PacketPlayInBlockPlace packet) {
        this.item = packet.getItemStack() == null ? null : packet.getItemStack().getItem();
        this.timestamp = packet.timestamp;
    }

    public boolean matches(PacketPlayInBlockPlace packet) {
        return Math.abs(packet.timestamp - this.timestamp) < 15 && packet.getItemStack() != null && packet.getItemStack().getItem() == this.item;
    }
}
