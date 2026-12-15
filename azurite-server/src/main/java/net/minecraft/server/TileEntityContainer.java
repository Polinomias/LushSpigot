package net.minecraft.server;

import java.util.HashSet;
import java.util.Set;

public abstract class TileEntityContainer extends TileEntity implements ITileEntityContainer, ITileInventory {

    private ChestLock a;
    private TileEntityHopper pullingHopper;
    // Beanes - hopper cache
    private Set<TileEntityHopper> usingAsPush;

    public TileEntityContainer() {
        this.a = ChestLock.a;
        this.usingAsPush = new HashSet<>();
    }

    public void a(NBTTagCompound nbttagcompound) {
        super.a(nbttagcompound);
        this.a = ChestLock.b(nbttagcompound);
    }

    public void b(NBTTagCompound nbttagcompound) {
        super.b(nbttagcompound);
        if (this.a != null) {
            this.a.a(nbttagcompound);
        }
    }

    public boolean r_() {
        return this.a != null && !this.a.a();
    }

    public ChestLock i() {
        return this.a;
    }

    public void a(ChestLock chestlock) {
        this.a = chestlock;
    }

    public IChatBaseComponent getScoreboardDisplayName() {
        return this.hasCustomName() ? new ChatComponentText(this.getName()) : new ChatMessage(this.getName(), new Object[0]);
    }

    // Beanes - hoppers cache
    public void y() {
        super.y();
        // This is the invalidate function
        this.invalidateHopperCache();
    }

    public void setAsPull(TileEntityHopper tileentityhopper) {
        this.pullingHopper = tileentityhopper;
    }

    public void addAsPush(TileEntityHopper tileentityhopper) {
        this.usingAsPush.add(tileentityhopper);
    }

    public void invalidateHopperCache() {
        if (this.pullingHopper != null) {
            this.pullingHopper.cachedPullInventory = null;
        }
        this.pullingHopper = null;

        for (TileEntityHopper tileentityhopper : this.usingAsPush) {
            tileentityhopper.cachedPushInventory = null;
        }
        this.usingAsPush.clear();
    }
}