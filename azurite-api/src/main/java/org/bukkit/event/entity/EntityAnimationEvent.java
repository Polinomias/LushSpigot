package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;

public class EntityAnimationEvent extends EntityEvent  {
    private static final HandlerList handlers = new HandlerList();
    private Animation animation;

    public EntityAnimationEvent(Entity what, Animation animation) {
        super(what);
        this.animation = animation;
    }

    public Animation getAnimation() {
        return this.animation;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public enum Animation {
        SHARPNESS,
        CRITICAL
    }
}
