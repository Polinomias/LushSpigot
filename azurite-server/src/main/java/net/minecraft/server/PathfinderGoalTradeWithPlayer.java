package net.minecraft.server;

public class PathfinderGoalTradeWithPlayer extends PathfinderGoal {

    private final EntityVillager a;

    public PathfinderGoalTradeWithPlayer(EntityVillager entityvillager) {
        this.a = entityvillager;
        this.a(5);
    }

    public boolean a() {
        if (!this.a.isAlive()) {
            return false;
        } else if (this.a.V()) {
            return false;
        } else if (!this.a.onGround) {
            return false;
        } else if (this.a.velocityChanged) {
            return false;
        } else {
            EntityHuman entityhuman = this.a.v_();

            return entityhuman != null && (!(this.a.h(entityhuman) > 16.0D) && entityhuman.activeContainer != null);
        }
    }

    public void c() {
        this.a.getNavigation().n();
    }

    public void d() {
        this.a.a_((EntityHuman) null);
    }
}
