package net.minecraft.server;

public abstract class EntityGolem extends EntityCreature implements IAnimal {
    public EntityGolem(World var1) {
        super(var1);
    }

    protected String z() {
        return "none";
    }

    protected String bo() {
        return "none";
    }

    protected String bp() {
        return "none";
    }

    public int w() {
        return 120;
    }

    public boolean isTypeNotPersistent() {
        return false;
    }
}
