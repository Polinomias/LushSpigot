package net.minecraft.server;

import dev.azurite.spigot.configs.AzuriteConfig;
import org.bukkit.Location;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.vehicle.VehicleDamageEvent;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
import org.bukkit.event.vehicle.VehicleMoveEvent;

import java.util.List;
// CraftBukkit end

public class EntityBoat extends Entity {

    private double b;

    // CraftBukkit start
    public double maxSpeed = 0.4D;
    public double occupiedDeceleration = 0.2D;
    public double unoccupiedDeceleration = -1;
    public boolean landBoats = false;
    private boolean collidedWithAnyone = false; // Rivals
    protected int ticksExisted = 0; // Rivals

    @Override
    public void collide(Entity entity) {
        // Beanes - only call if there is a listener
        if (VehicleEntityCollisionEvent.getHandlerList().getRegisteredListeners().length > 0) {
            org.bukkit.entity.Entity hitEntity = (entity == null) ? null : entity.getBukkitEntity();

            VehicleEntityCollisionEvent event = new VehicleEntityCollisionEvent((Vehicle) this.getBukkitEntity(), hitEntity);
            this.world.getServer().getPluginManager().callEvent(event);

            if (event.isCancelled()) {
                return;
            }
        }

        super.collide(entity);
        this.collidedWithAnyone = true; // Rivals
    }
    // CraftBukkit end

    public EntityBoat(World world) {
        super(world);
        this.b = 0.07D;
        this.k = true;
        this.setSize(1.5F, 0.6F);
    }

    protected boolean s_() {
        return false;
    }

    protected void h() {
        this.datawatcher.a(17, 0);
        this.datawatcher.a(18, 1);
        this.datawatcher.a(19, 0.0F);
    }

    public AxisAlignedBB j(Entity entity) {
        return entity.getBoundingBox();
    }

    public AxisAlignedBB S() {
        return boundingBox;
    }

    public boolean ae() {
        return true;
    }

    public EntityBoat(World world, double d0, double d1, double d2) {
        this(world);
        this.setPosition(d0, d1 + (AzuriteConfig.oldBoats.getValue() ? (double) 0.3F : 0.0F), d2); // Rivals - 1.7 Boats
        this.motX = 0.0D;
        this.motY = 0.0D;
        this.motZ = 0.0D;
        this.lastX = d0;
        this.lastY = d1;
        this.lastZ = d2;

        this.world.getServer().getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleCreateEvent((Vehicle) this.getBukkitEntity())); // CraftBukkit
    }

    public double an() {
        return -0.3D;
    }

    public boolean damageEntity(DamageSource damagesource, float f) {
        if (this.isInvulnerable(damagesource)) {
            return false;
        } else if (!this.dead) {
            if (this.passenger != null && this.passenger == damagesource.getEntity() && damagesource instanceof EntityDamageSourceIndirect) {
                return false;
            } else {
                // CraftBukkit start
                Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                org.bukkit.entity.Entity attacker = (damagesource.getEntity() == null) ? null : damagesource.getEntity().getBukkitEntity();

                VehicleDamageEvent event = new VehicleDamageEvent(vehicle, attacker, f);
                this.world.getServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    return false;
                }
                // f = event.getDamage(); // TODO Why don't we do this?
                // CraftBukkit end

                this.b(-this.m());
                this.a(10);
                this.setDamage(this.j() + f * 10.0F);
                this.ac();
                boolean flag = damagesource.getEntity() instanceof EntityHuman && ((EntityHuman) damagesource.getEntity()).abilities.canInstantlyBuild;

                if (flag || this.j() > 40.0F) {
                    // CraftBukkit start
                    VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, attacker);
                    this.world.getServer().getPluginManager().callEvent(destroyEvent);

                    if (destroyEvent.isCancelled()) {
                        this.setDamage(40F); // Maximize damage so this doesn't get triggered again right away
                        return true;
                    }
                    // CraftBukkit end
                    if (this.passenger != null) {
                        this.passenger.mount(this);
                    }

                    if (!flag && this.world.getGameRules().getBoolean("doEntityDrops")) {
                        this.a(Items.BOAT, 1, 0.0F);
                    }

                    this.die();
                }

                return true;
            }
        } else {
            return true;
        }
    }

    public boolean ad() {
        return !this.dead;
    }

    public void t_() {
        this.ticksExisted++;
        // CraftBukkit start
        double prevX = this.locX;
        double prevY = this.locY;
        double prevZ = this.locZ;
        float prevYaw = this.yaw;
        float prevPitch = this.pitch;
        // CraftBukkit end
        super.t_();
        if (this.l() > 0) {
            this.a(this.l() - 1);
        }

        if (this.j() > 0.0F) {
            this.setDamage(this.j() - 1.0F);
        }

        this.lastX = this.locX;
        this.lastY = this.locY;
        this.lastZ = this.locZ;
        byte b0 = 5;
        double d0 = 0.0D;

        for (int i = 0; i < b0; ++i) {
            double d1 = boundingBox.b + (boundingBox.e - boundingBox.b) * i / b0 - 0.125D;
            double d2 = boundingBox.b + (boundingBox.e - boundingBox.b) * (i + 1) / b0 - 0.125D;
            AxisAlignedBB axisalignedbb = new AxisAlignedBB(boundingBox.a, d1, boundingBox.c, boundingBox.d, d2, boundingBox.f);

            if (this.world.b(axisalignedbb, Material.WATER)) {
                d0 += 1.0D / (double) b0;
            }
        }

        double d3 = Math.sqrt(this.motX * this.motX + this.motZ * this.motZ);
        double d4;
        double d5;
        int j;

        if (d3 > 0.2975D) {
            d4 = Math.cos(this.yaw * 3.141592653589793D / 180.0D);
            d5 = Math.sin(this.yaw * 3.141592653589793D / 180.0D);

            for (j = 0; (double) j < 1.0D + d3 * 60.0D; ++j) {
                double d6 = (random.nextFloat() * 2.0F - 1.0F);
                double d7 = (random.nextInt(2) * 2 - 1) * 0.7D;
                double d8;
                double d9;

                if (random.nextBoolean()) {
                    d8 = this.locX - d4 * d6 * 0.8D + d5 * d7;
                    d9 = this.locZ - d5 * d6 * 0.8D - d4 * d7;
                    this.world.addParticle(EnumParticle.WATER_SPLASH, d8, this.locY - 0.125D, d9, this.motX, this.motY, this.motZ, EnumParticle.EMPTY_ARRAY);
                } else {
                    d8 = this.locX + d4 + d5 * d6 * 0.7D;
                    d9 = this.locZ + d5 - d4 * d6 * 0.7D;
                    this.world.addParticle(EnumParticle.WATER_SPLASH, d8, this.locY - 0.125D, d9, this.motX, this.motY, this.motZ, EnumParticle.EMPTY_ARRAY);
                }
            }
        }

        double d10;
        double d11;

        if (d0 < 1.0D) {
            // Rivals start - 1.7 Boats don't start moving until you interact with them if they're on a source block.
            if (!AzuriteConfig.oldBoats.getValue() || checkOldBoats()) {
                d4 = d0 * 2.0D - 1.0D;
                this.motY += 0.03999999910593033D * d4;
            }
            // Rivals end
        } else {
            if (this.motY < 0.0D) {
                this.motY /= 2.0D;
            }

            this.motY += 0.007000000216066837D;
        }

        if (this.passenger instanceof EntityLiving) {
            EntityLiving entityliving = (EntityLiving) this.passenger;
            float f = this.passenger.yaw + -entityliving.aZ * 90.0F;

            this.motX += -Math.sin((f * 3.1415927F / 180.0F)) * this.b * entityliving.ba * 0.05000000074505806D;
            this.motZ += Math.cos((f * 3.1415927F / 180.0F)) * this.b * entityliving.ba * 0.05000000074505806D;
        }
        // CraftBukkit start - Support unoccupied deceleration
        else if (unoccupiedDeceleration >= 0) {
            this.motX *= unoccupiedDeceleration;
            this.motZ *= unoccupiedDeceleration;
            // Kill lingering speed
            if (motX <= 0.00001) {
                motX = 0;
            }
            if (motZ <= 0.00001) {
                motZ = 0;
            }
        }
        // CraftBukkit end

        d4 = Math.sqrt(this.motX * this.motX + this.motZ * this.motZ);
        if (d4 > 0.35D) {
            d5 = 0.35D / d4;
            this.motX *= d5;
            this.motZ *= d5;
            d4 = 0.35D;
        }

        if (d4 > d3 && this.b < 0.35D) {
            this.b += (0.35D - this.b) / 35.0D;
            if (this.b > 0.35D) {
                this.b = 0.35D;
            }
        } else {
            this.b -= (this.b - 0.07D) / 35.0D;
            if (this.b < 0.07D) {
                this.b = 0.07D;
            }
        }

        int k;

        BlockPosition.MutableBlockPosition pos = new BlockPosition.MutableBlockPosition();
        for (k = 0; k < 4; ++k) {
            int l = MathHelper.floor(this.locX + ((double) (k % 2) - 0.5D) * 0.8D);

            j = MathHelper.floor(this.locZ + ((double) (k / 2) - 0.5D) * 0.8D);

            for (int i1 = 0; i1 < 2; ++i1) {
                int j1 = MathHelper.floor(this.locY) + i1;
                Block block = this.world.getType(l, j1, j).getBlock();

                if (block == Blocks.SNOW_LAYER) {
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityChangeBlockEvent(this, l, j1, j, Blocks.AIR, 0).isCancelled()) {
                        continue;
                    }
                    // CraftBukkit end
                    this.world.setAir(pos.c(l, j1, j));
                    this.positionChanged = false;
                } else if (block == Blocks.WATERLILY) {
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityChangeBlockEvent(this, l, j1, j, Blocks.AIR, 0).isCancelled()) {
                        continue;
                    }
                    // CraftBukkit end
                    this.world.setAir(pos.c(l, j1, j), true);
                    this.positionChanged = false;
                }
            }
        }

        if (this.onGround && !this.landBoats) { // CraftBukkit
            this.motX *= 0.5D;
            this.motY *= 0.5D;
            this.motZ *= 0.5D;
        }

        this.move(this.motX, this.motY, this.motZ);
        if (this.positionChanged && d3 > (AzuriteConfig.oldBoats.getValue() ? 0.2975D : 0.2D)) { // Rivals - 1.7 Boats
            if (!this.dead) {
                // CraftBukkit start
                Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, null);
                this.world.getServer().getPluginManager().callEvent(destroyEvent);
                if (!destroyEvent.isCancelled()) {
                    this.die();
                    if (this.world.getGameRules().getBoolean("doEntityDrops")) {
                        breakNaturally(); // PaperSpigot
                    }
                } // CraftBukkit end
            }
        } else {
            this.motX *= 0.9900000095367432D;
            this.motY *= 0.949999988079071D;
            this.motZ *= 0.9900000095367432D;
        }

        this.pitch = 0.0F;
        d5 = this.yaw;
        d10 = this.lastX - this.locX;
        d11 = this.lastZ - this.locZ;
        if (d10 * d10 + d11 * d11 > 0.001D) {
            d5 = (float) (MathHelper.b(d11, d10) * 180.0D / 3.141592653589793D);
        }

        double d12 = MathHelper.g(d5 - (double) this.yaw);

        if (d12 > 20.0D) {
            d12 = 20.0D;
        }

        if (d12 < -20.0D) {
            d12 = -20.0D;
        }

        this.yaw = (float) ((double) this.yaw + d12);
        this.setYawPitch(this.yaw, this.pitch);

        // CraftBukkit start
        org.bukkit.Server server = this.world.getServer();
        org.bukkit.World bworld = this.world.getWorld();

        Location from = new Location(bworld, prevX, prevY, prevZ, prevYaw, prevPitch);
        Location to = new Location(bworld, this.locX, this.locY, this.locZ, this.yaw, this.pitch);
        Vehicle vehicle = (Vehicle) this.getBukkitEntity();

        server.getPluginManager().callEvent(new org.bukkit.event.vehicle.VehicleUpdateEvent(vehicle));

        if (!from.equals(to)) {
            VehicleMoveEvent event = new VehicleMoveEvent(vehicle, from, to);
            server.getPluginManager().callEvent(event);
        }
        // CraftBukkit end

        List<Entity> list = this.world.getEntities(this, boundingBox.grow(0.20000000298023224D, 0.0D, 0.20000000298023224D));

        if (list != null && !list.isEmpty()) {
            for (Entity entity : list) {
                if (entity != this.passenger && entity.ae() && entity instanceof EntityBoat) {
                    entity.collide(this);
                }
            }
        }

        if (this.passenger != null && this.passenger.dead) {
            this.passenger.vehicle = null; // CraftBukkit
            this.passenger = null;
        }

    }

    public void al() {
        if (this.passenger != null) {
            this.passenger.setPosition(this.locX + Math.cos(this.yaw * 3.141592653589793D / 180.0D) * 0.4, this.locY + this.an() + this.passenger.am(), this.locZ + Math.sin(this.yaw * 3.141592653589793D / 180.0D) * 0.4);
        }
    }

    protected void b(NBTTagCompound nbttagcompound) {
    }

    protected void a(NBTTagCompound nbttagcompound) {
    }

    public boolean e(EntityHuman entityhuman) {
        if (this.passenger == null || !(this.passenger instanceof EntityPlayer) || this.passenger == entityhuman) {
            entityhuman.mount(this);
        }
        return true;
    }

    protected void a(double d0, boolean flag, Block block, BlockPosition blockposition) {
        if (flag) {
            if (this.fallDistance > 3.0F) {
                this.e(this.fallDistance, 1.0F);
                if (!this.dead) {
                    // CraftBukkit start
                    Vehicle vehicle = (Vehicle) this.getBukkitEntity();
                    VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, null);
                    this.world.getServer().getPluginManager().callEvent(destroyEvent);
                    if (!destroyEvent.isCancelled()) {
                        this.die();
                        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
                            breakNaturally(); // PaperSpigot
                        }
                    } // CraftBukkit end
                }

                this.fallDistance = 0.0F;
            }
        } else if (this.world.getType(MathHelper.floor(locX), MathHelper.floor(locY) - 1, MathHelper.floor(locZ)).getBlock().getMaterial() != Material.WATER && d0 < 0.0D) {
            this.fallDistance = (float) (this.fallDistance - d0);
        }

    }

    public void setDamage(float f) {
        this.datawatcher.watch(19, f);
    }

    public float j() {
        return this.datawatcher.getFloat(19);
    }

    public void a(int i) {
        this.datawatcher.watch(17, i);
    }

    public int l() {
        return this.datawatcher.getInt(17);
    }

    public void b(int i) {
        this.datawatcher.watch(18, i);
    }

    public int m() {
        return this.datawatcher.getInt(18);
    }

    /**
     * PaperSpigot - Handles boat drops depending on the user's config setting
     */
    public void breakNaturally() {
        if (this.world.paperSpigotConfig.boatsDropBoats) {
            this.a(Items.BOAT, 1, 0.0F);
        } else {
            for (int k = 0; k < 3; ++k) {
                this.a(Item.getItemOf(Blocks.PLANKS), 1, 0.0F);
            }

            for (int k = 0; k < 2; ++k) {
                this.a(Items.STICK, 1, 0.0F);
            }
        }
    }

    // Rivals start - 1.7 Boats don't start moving until you interact with them if they're on a source block.
    private boolean checkOldBoats() {
        IBlockData blockData = this.getWorld().getType(new BlockPosition(this).down());
        // Allow physics if they're not on a source block or not on water at all.
        if (blockData.getBlock() instanceof BlockFluids && blockData.get(BlockFluids.LEVEL) != 0) {
            return true;
        } else if (!(blockData.getBlock() instanceof BlockFluids)) {
            return true;
        }

        return (this.ticksExisted >= 5 && collidedWithAnyone) || passenger != null;
    }
    // Rivals end
}
