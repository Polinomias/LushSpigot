package dev.azurite.spigot.api.protocol;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public interface PacketHandler {

    default boolean handleReceivedPacket(Object connection, Object packet) {
        return true;
    }

    default boolean handleSentPacket(Object connection, Object packet) {
        return true;
    }
}