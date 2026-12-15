package org.bukkit.event.world;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.HandlerList;

public class WorldEffectEvent extends WorldEvent {
    private static final HandlerList handlers = new HandlerList();
    private final int type;
    private final int blockX, blockY, blockZ;
    private final int data;
    private final boolean serverWide;

    public WorldEffectEvent(World world, int type, int blockX, int blockY, int blockZ, int data, boolean serverWide) {
        super(world);
        this.type = type;
        this.blockX = blockX;
        this.blockY = blockY;
        this.blockZ = blockZ;
        this.data = data;
        this.serverWide = serverWide;
    }

    public int getType() {
        return type;
    }

    public int getBlockX() {
        return blockX;
    }

    public int getBlockY() {
        return blockY;
    }

    public int getBlockZ() {
        return blockZ;
    }

    public int getData() {
        return data;
    }

    public boolean isServerWide() {
        return serverWide;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
