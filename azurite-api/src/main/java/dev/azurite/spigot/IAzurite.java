package dev.azurite.spigot;

import dev.azurite.spigot.api.knockback.IKnockbackManager;
import dev.azurite.spigot.api.pearls.PearlHandler;
import dev.azurite.spigot.api.protocol.MovementHandler;
import dev.azurite.spigot.api.protocol.PacketHandler;

import java.util.List;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public interface IAzurite {

    void addMovementHandler(MovementHandler movementHandler);

    void addPacketHandler(PacketHandler packetHandler);

    void addPearlHandler(PearlHandler pearlHandler);

    List<MovementHandler> getMovementHandlers();

    List<PacketHandler> getPacketHandlers();

    List<PearlHandler> getPearlHandlers();

    IKnockbackManager getKnockbackManager();

}