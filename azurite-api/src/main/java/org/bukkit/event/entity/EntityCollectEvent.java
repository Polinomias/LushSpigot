package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.HandlerList;

public class EntityCollectEvent extends EntityEvent  {
    private static final HandlerList handlers = new HandlerList();
    private final LivingEntity collector;

    public EntityCollectEvent(Entity what, LivingEntity collector) {
        super(what);
        this.collector = collector;
    }

    public LivingEntity getCollector() {
        return collector;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
