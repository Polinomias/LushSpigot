package net.minecraft.server;

// CraftBukkit start

import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.knockback.Knockback;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

import java.util.*;

public class EntityArrow extends Entity implements IProjectile {

    public boolean inGround = false; // Spigot - private -> public
    public int fromPlayer;
    public int shake;
    public Entity shooter;
    private float shooterYaw; // Azurite
    public int knockbackStrength;
    private int d = -1;
    private int e = -1;
    private int f = -1;
    private Block g;
    private int h;
    private int ar;
    private int as;
    private double damage = 2.0D;

    public EntityArrow(World world) {
        super(world);
        this.j = 10.0D;
        this.setSize(0.5F, 0.5F);
    }

    public EntityArrow(World world, double d0, double d1, double d2) {
        super(world);
        this.j = 10.0D;
        this.setSize(0.5F, 0.5F);
        this.setPosition(d0, d1, d2);
    }

    public EntityArrow(World world, EntityLiving entityliving, EntityLiving entityliving1, float f, float f1) {
        super(world);
        this.j = 10.0D;
        this.shooter = entityliving;
        this.shooterYaw = shooter.yaw;
        this.projectileSource = (LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        if (entityliving instanceof EntityPlayer) {
            this.fromPlayer = 1;
        }

        this.locY = entityliving.locY + (double) entityliving.getHeadHeight() - 0.10000000149011612D;
        double d0 = entityliving1.locX - entityliving.locX;
        double d1 = entityliving1.boundingBox.b + (double) (entityliving1.length / 3.0F) - this.locY;
        double d2 = entityliving1.locZ - entityliving.locZ;
        double d3 = MathHelper.sqrt(d0 * d0 + d2 * d2);

        if (d3 >= 1.0E-7D) {
            float f2 = (float) (MathHelper.b(d2, d0) * 180.0D / 3.1415927410125732D) - 90.0F;
            float f3 = (float) (-(MathHelper.b(d1, d3) * 180.0D / 3.1415927410125732D));
            setPositionRotation(entityliving.locX + d0 / d3, locY, entityliving.locZ + d2 / d3, f2, f3);

            shoot(d0, d1 + d3 * 0.20000000298023224D, d2, f, f1);
        }
    }
    // Vortex End

    public EntityArrow(World world, EntityLiving entityliving, float f) {
        super(world);
        this.j = 10.0D;
        this.shooter = entityliving;
        this.shooterYaw = shooter.yaw;
        this.projectileSource = (LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        if (entityliving instanceof EntityPlayer) {
            this.fromPlayer = 1;
        }

        this.setSize(0.5F, 0.5F);
        this.setPositionRotation(entityliving.locX, entityliving.locY + (double) entityliving.getHeadHeight(), entityliving.locZ, entityliving.yaw, entityliving.pitch);
        if (!AzuriteConfig.patchProjectileOffset.getValue()) {
            this.locX -= (MathHelper.cos(this.yaw / 180.0F * 3.1415927F) * 0.16F);
            this.locZ -= (MathHelper.sin(this.yaw / 180.0F * 3.1415927F) * 0.16F);
        }

        this.locY -= 0.10000000149011612D;
        this.setPosition(this.locX, this.locY, this.locZ);
        this.motX = (-MathHelper.sin(this.yaw / 180.0F * 3.1415927F) * MathHelper.cos(this.pitch / 180.0F * 3.1415927F));
        this.motZ = (MathHelper.cos(this.yaw / 180.0F * 3.1415927F) * MathHelper.cos(this.pitch / 180.0F * 3.1415927F));
        this.motY = (-MathHelper.sin(this.pitch / 180.0F * 3.1415927F));
        this.shoot(this.motX, this.motY, this.motZ, f * 1.5F, AzuriteConfig.arrowTrajectoryRandomness.getValue());
    }
    // Spigot End



    // Spigot Start
    @Override
    public void inactiveTick() {
        if (this.inGround) {
            this.ar += 1; // Despawn counter. First int after shooter
        }
        super.inactiveTick();
    }

    protected void h() {
        this.datawatcher.a(16, (byte) 0);
    }

    public void shoot(double x, double y, double z, float strength, float randomness) {
        float f2 = MathHelper.sqrt(x * x + y * y + z * z);

        x /= f2;
        y /= f2;
        z /= f2;
        x += random.nextGaussian() * (random.nextBoolean() ? -1 : 1) * 0.007499999832361937D * randomness;
        y += random.nextGaussian() * (random.nextBoolean() ? -1 : 1) * 0.007499999832361937D * randomness;
        z += random.nextGaussian() * (random.nextBoolean() ? -1 : 1) * 0.007499999832361937D * randomness;
        x *= strength;
        y *= strength;
        z *= strength;
        this.motX = x;
        this.motY = y;
        this.motZ = z;

        float f3 = MathHelper.sqrt(x * x + z * z);

        this.lastYaw = this.yaw = (float) (MathHelper.b(x, z) * 180.0D / 3.1415927410125732D);
        this.lastPitch = this.pitch = (float) (MathHelper.b(y, f3) * 180.0D / 3.1415927410125732D);
        this.ar = 0;

        // Beanes - sync server & client values
        this.reEncodeByServerValues();
    }

    public void t_() {
        super.t_();
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            this.lastYaw = this.yaw = (float) (MathHelper.b(this.motX, this.motZ) * 180.0D / 3.1415927410125732D);
            this.lastPitch = this.pitch = (float) (MathHelper.b(this.motY, MathHelper.sqrt(this.motX * this.motX + this.motZ * this.motZ)) * 180.0D / 3.1415927410125732D);
        }

        IBlockData iblockdata = this.world.getType(d, e, f);
        Block block = iblockdata.getBlock();

        if (block.getMaterial() != Material.AIR) {
            BlockPosition blockposition = new BlockPosition(this.d, this.e, this.f);
            block.updateShape(this.world, blockposition);
            AxisAlignedBB axisalignedbb = block.a(this.world, blockposition, iblockdata);

            if (axisalignedbb != null && axisalignedbb.a(new Vec3D(this.locX, this.locY, this.locZ))) {
                this.inGround = true;
            }
        }

        if (this.shake > 0) {
            --this.shake;
        }

        if (this.inGround) {
            int i = block.toLegacyData(iblockdata);

            if (block == this.g && i == this.h) {
                ++this.ar;
                if (this.ar >= world.spigotConfig.arrowDespawnRate) { // Spigot - First int after shooter
                    this.die();
                }
            } else {
                this.inGround = false;
                this.motX *= random.nextFloat() * 0.2F;
                this.motY *= random.nextFloat() * 0.2F;
                this.motZ *= random.nextFloat() * 0.2F;
                this.ar = 0;
                this.as = 0;
            }

        } else {
            ++this.as;
            Vec3D startingPoint = new Vec3D(this.locX, this.locY, this.locZ);
            Vec3D endingPoint = new Vec3D(this.locX + this.motX, this.locY + this.motY, this.locZ + this.motZ);
            MovingObjectPosition movingobjectposition = this.world.rayTrace(startingPoint, endingPoint, false, true, false);

            startingPoint = new Vec3D(this.locX, this.locY, this.locZ);
            endingPoint = new Vec3D(this.locX + this.motX, this.locY + this.motY, this.locZ + this.motZ);
            if (movingobjectposition != null) {
                endingPoint = new Vec3D(movingobjectposition.pos.a, movingobjectposition.pos.b, movingobjectposition.pos.c);
            }

            Entity bestEntity = null;
            double bestDistance = 0.0D;

            int j;

            // Beanes - system for bigger arrow bounding box
            double baseArrowBoundingBox = 0.3D;
            Collection<UUID> noBoxExpand = new HashSet<>();

            if (getBukkitEntity().hasMetadata("noBoxExpand")) {
                List<MetadataValue> values = getBukkitEntity().getMetadata("noBoxExpand");

                for (MetadataValue value : values) {
                    if (value.value() instanceof Collection) {
                        Collection<?> collection = (Collection<?>) value.value();

                        for (Object element : collection) {
                            if (element instanceof UUID) {
                                noBoxExpand.add((UUID) element);
                            }
                        }
                    } else if (value.value() instanceof UUID[]) {
                        UUID[] uuidArray = (UUID[]) value.value();
                        noBoxExpand.addAll(Arrays.asList(uuidArray));
                    }
                }
            }

            // Beanes - grow way bigger as we don't track interpolation positions
            double growFactor = AzuriteConfig.arrowInterpolationRegistration.getValue()  ? 5.0D : 1.0D;

            boolean easyArrows = (shooter instanceof EntityPlayer && ((EntityPlayer) shooter).easierArrows);

            for (Entity entity1 : world.getEntities(this, this.boundingBox.a(this.motX, this.motY, this.motZ).grow(growFactor, growFactor, growFactor))) {
                if (entity1.ad() && (entity1 != this.shooter || this.as >= 5)) {
                    boolean interpolationArrows = AzuriteConfig.arrowInterpolationRegistration.getValue() && entity1 instanceof EntityPlayer && easyArrows;
                    boolean onlyInterpolation = interpolationArrows && AzuriteConfig.arrowInterpolationRegistrationOnly.getValue();

                    double arrowBox = baseArrowBoundingBox;

                    if (easyArrows && entity1 instanceof EntityPlayer && !noBoxExpand.contains(entity1.getUniqueID())) {
                        arrowBox += AzuriteConfig.expandArrowBoundingBox.getValue();
                    }

                    AxisAlignedBB entityBox = entity1.boundingBox.grow(arrowBox, arrowBox, arrowBox);

                    if (entityBox.a(startingPoint) && AzuriteConfig.checkStartOfRay.getValue() && !onlyInterpolation) { // Beanes - make arrows more accurate by checking if the starting point is inside the box (credits to stratus for this patch)
                        bestEntity = entity1;
                        break;
                    } else {
                        if (!onlyInterpolation) {
                            MovingObjectPosition rayResult = entityBox.a(startingPoint, endingPoint);
                            if (rayResult != null) {
                                double distance = startingPoint.distanceSquared(rayResult.pos);

                                if (distance < bestDistance || bestDistance == 0.0D) {
                                    bestEntity = entity1;
                                    bestDistance = distance;
                                }
                            }
                        }

                        // Beanes - improved projectile registration
                        if (interpolationArrows) {
                            EntityPlayer player = (EntityPlayer) entity1;

                            double dist = player.interpolationData.attemptCollision(startingPoint, endingPoint, arrowBox);

                            if (dist == Double.MIN_VALUE) {
                                bestEntity = entity1;
                                break;
                            } else if (dist < Double.MAX_VALUE && (dist < bestDistance || bestDistance == 0.0D)) {
                                bestEntity = entity1;
                                bestDistance = dist;
                            }
                        }
                    }
                }
            }

            if (bestEntity != null) {
                movingobjectposition = new MovingObjectPosition(bestEntity);
            }

            float f2;
            float f3;

            // PaperSpigot start - Allow arrows to fly through vanished players the shooter can't see
            if (movingobjectposition != null && bestEntity instanceof EntityPlayer && shooter != null) {
                EntityHuman entityhuman = (EntityHuman) bestEntity;
                if (entityhuman.abilities.isInvulnerable || this.shooter instanceof EntityPlayer && !((EntityHuman) this.shooter).a(entityhuman)) {
                    movingobjectposition = null;
                } else if (shooter instanceof EntityPlayer && !((EntityPlayer) shooter).getBukkitEntity().canSee(((EntityPlayer) bestEntity).getBukkitEntity())) {
                    movingobjectposition = null;
                }
            }

            if (movingobjectposition != null) {
                org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this); // CraftBukkit - Call event
                Entity entity = movingobjectposition.entity;
                if (entity != null) {
                    f2 = MathHelper.sqrt(this.motX * this.motX + this.motY * this.motY + this.motZ * this.motZ);
                    int k = MathHelper.f(f2 * this.damage);

                    if (this.isCritical()) {
                        if (AzuriteConfig.arrowCriticalDamage.getValue()) {
                            k += random.nextInt(k / 2 + 2);
                        } else if (AzuriteConfig.arrowCriticalDamageMedian.getValue()) {
                            k += (k / 2 + 2) / 2;
                        }
                    }

                    DamageSource damagesource;

                    if (shooter == null) {
                        damagesource = DamageSource.arrow(this, this);
                    } else {
                        damagesource = DamageSource.arrow(this, shooter);
                    }

                    double victimMotX = entity.motX, victimMotY = entity.motY, victimMotZ = entity.motZ;
                    // CraftBukkit start - Moved damage call
                    if (entity.damageEntity(damagesource, k)) {
                        if (isBurning() && !(entity instanceof EntityEnderman) && (!(entity instanceof EntityPlayer) || !(shooter instanceof EntityPlayer) || this.world.pvpMode)) { // CraftBukkit - abide by pvp setting if destination is a player
                            EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 5);
                            org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);
                            if (!combustEvent.isCancelled()) {
                                entity.setOnFire(combustEvent.getDuration());
                            }
                            // CraftBukkit end
                        }

                        if (entity instanceof EntityLiving) {
                            EntityLiving entityliving = (EntityLiving) entity;
                            entityliving.o(entityliving.bv() + 1);

                            boolean overrided = false;
                            if (shooter instanceof EntityPlayer) {
                                EntityPlayer player = (EntityPlayer) shooter;
                                Knockback profile = player.getKnockbackProfile();
                                overrided = AzuriteConfig.overrideArrowKnockback.getValue();
                                if (overrided) {
                                    boolean bowBoost = knockbackStrength > 0 && profile.bowBoostDirectional.getValue();
                                    double punchMod = (knockbackStrength * profile.bowPunchMultiplier.getValue()) + 1;

                                    if (bowBoost && (!profile.bowBoostKbOnlyShooter.getValue() || shooter == entity)) {
                                        entity.motX = (-MathHelper.sin(this.shooterYaw * 3.1415927F / 180.0F) * (float) punchMod) * profile.bowBoostHorizontal.getValue();
                                        entity.motY = profile.bowBoostVertical.getValue();
                                        entity.motZ = (MathHelper.cos(this.shooterYaw * 3.1415927F / 180.0F) * (float) punchMod) * profile.bowBoostHorizontal.getValue();

                                    } else {
                                        Vector unitVector = new Vector(motX, motY, motZ).normalize();
                                        double velX = (unitVector.getX() / 1.6D) * profile.bowHorizontal.getValue();
                                        double velZ = (unitVector.getZ() / 1.6D) * profile.bowHorizontal.getValue();

                                        if (knockbackStrength > 0) {
                                            velX *= punchMod;
                                            velZ *= punchMod;
                                        }

                                        entity.motX = velX;
                                        entity.motY = 0.36D * profile.bowVertical.getValue();
                                        entity.motZ = velZ;
                                    }

                                    // Immediately send the packet to the players to prevent delayed knockback
                                    if (entity instanceof EntityPlayer && entity.velocityChanged) {
                                        ((EntityPlayer) entity).sendVelocityPacket(victimMotX, victimMotY, victimMotZ, bowBoost); // Azurite - only reset fall distance if bow boosting.
                                    }
                                }
                            }

                            if (!overrided) {
                                f3 = MathHelper.sqrt(motX * motX + motZ * motZ);
                                if (f3 > 0.0F) {
                                    if (knockbackStrength > 0) {
                                        entity.g(motX * knockbackStrength * 0.6000000238418579 / f3, 0.1, motZ * knockbackStrength * 0.6000000238418579 / f3);
                                    }
                                }
                            }

                            if (shooter instanceof EntityLiving) {
                                EnchantmentManager.a(entityliving, shooter);
                                EnchantmentManager.b((EntityLiving) shooter, entityliving);
                            }

                            if (entity != shooter && entity instanceof EntityHuman && shooter instanceof EntityPlayer) {
                                ((EntityPlayer) shooter).playerConnection.sendPacket(new PacketPlayOutGameStateChange(6, 0.0F));
                            }
                        }

                        this.makeSound("random.bowhit", 1.0F, 1.2F / (random.nextFloat() * 0.2F + 0.9F));
                        if (!(entity instanceof EntityEnderman))
                            this.die();
                        this.stripNoBoxMetadata(); // Beanes - strip metadata when hit

                    } else {
                        this.motX *= -0.10000000149011612D;
                        this.motY *= -0.10000000149011612D;
                        this.motZ *= -0.10000000149011612D;
                        this.yaw += 180.0F;
                        this.lastYaw += 180.0F;
                        this.as = 0;
                    }
                } else {
                    BlockPosition blockposition1 = movingobjectposition.a();

                    this.d = blockposition1.getX();
                    this.e = blockposition1.getY();
                    this.f = blockposition1.getZ();
                    IBlockData iblockdata1 = this.world.getType(d, e, f);

                    this.g = iblockdata1.getBlock();
                    this.h = this.g.toLegacyData(iblockdata1);
                    this.motX = ((float) (movingobjectposition.pos.a - this.locX));
                    this.motY = ((float) (movingobjectposition.pos.b - this.locY));
                    this.motZ = ((float) (movingobjectposition.pos.c - this.locZ));
                    double f1 = MathHelper.sqrt(this.motX * this.motX + this.motY * this.motY + this.motZ * this.motZ);
                    this.locX -= this.motX / f1 * 0.05000000074505806D;
                    this.locY -= this.motY / f1 * 0.05000000074505806D;
                    this.locZ -= this.motZ / f1 * 0.05000000074505806D;
                    this.makeSound("random.bowhit", 1.0F, 1.2F / (random.nextFloat() * 0.2F + 0.9F));
                    this.inGround = true;
                    this.stripNoBoxMetadata(); // Beanes - strip metadata when hit
                    this.shake = 7;
                    this.setCritical(false);
                    if (this.g.getMaterial() != Material.AIR) {
                        this.g.a(this.world, blockposition1, iblockdata1, this);
                    }
                }
            }

            if (this.isCritical()) {
                for (j = 0; j < 4; ++j) {
                    this.world.addParticle(EnumParticle.CRIT, this.locX + this.motX * j / 4.0D, this.locY + this.motY * j / 4.0D, this.locZ + this.motZ * j / 4.0D, -this.motX, -this.motY + 0.2D, -this.motZ, EnumParticle.EMPTY_ARRAY);
                }
            }

            this.locX += this.motX;
            this.locY += this.motY;
            this.locZ += this.motZ;
            f2 = MathHelper.sqrt(this.motX * this.motX + this.motZ * this.motZ);
            this.yaw = (float) (MathHelper.b(this.motX, this.motZ) * 180.0D / 3.1415927410125732D);

            for (this.pitch = (float) (MathHelper.b(this.motY, f2) * 180.0D / 3.1415927410125732D); this.pitch - this.lastPitch < -180.0F; this.lastPitch -= 360.0F) {
            }

            while (this.pitch - this.lastPitch >= 180.0F) {
                this.lastPitch += 360.0F;
            }

            while (this.yaw - this.lastYaw < -180.0F) {
                this.lastYaw -= 360.0F;
            }

            while (this.yaw - this.lastYaw >= 180.0F) {
                this.lastYaw += 360.0F;
            }

            this.pitch = this.lastPitch + (this.pitch - this.lastPitch) * 0.2F;
            this.yaw = this.lastYaw + (this.yaw - this.lastYaw) * 0.2F;
            float f4 = 0.99F;
            if (this.V()) {
                for (int l = 0; l < 4; ++l)
                    this.world.addParticle(EnumParticle.WATER_BUBBLE, this.locX - this.motX * 0.25F, this.locY - this.motY * 0.25F, this.locZ - this.motZ * 0.25F, this.motX, this.motY, this.motZ, EnumParticle.EMPTY_ARRAY);
                f4 = 0.6F;
            }

            if (this.U()) {
                this.extinguish();
            }

            this.motX *= f4;
            this.motY *= f4;
            this.motZ *= f4;
            this.motY -= 0.05;
            this.setPosition(this.locX, this.locY, this.locZ);
            this.checkBlockCollisions();
        }
    }

    @Override
    public void die() {
        this.stripNoBoxMetadata();
        super.die();
    }

    private void stripNoBoxMetadata() {
        if (getBukkitEntity().hasMetadata("noBoxExpand")) {
            for (Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
                getBukkitEntity().removeMetadata("noBoxExpand", plugin);
            }
        }
    }

    public void b(NBTTagCompound nbttagcompound) {
        nbttagcompound.setShort("xTile", (short) this.d);
        nbttagcompound.setShort("yTile", (short) this.e);
        nbttagcompound.setShort("zTile", (short) this.f);
        nbttagcompound.setShort("life", (short) this.ar);
        MinecraftKey minecraftkey = Block.REGISTRY.c(this.g);

        nbttagcompound.setString("inTile", minecraftkey == null ? "" : minecraftkey.toString());
        nbttagcompound.setByte("inData", (byte) this.h);
        nbttagcompound.setByte("shake", (byte) this.shake);
        nbttagcompound.setByte("inGround", (byte) (this.inGround ? 1 : 0));
        nbttagcompound.setByte("pickup", (byte) this.fromPlayer);
        nbttagcompound.setDouble("damage", this.damage);
    }

    public void a(NBTTagCompound nbttagcompound) {
        this.d = nbttagcompound.getShort("xTile");
        this.e = nbttagcompound.getShort("yTile");
        this.f = nbttagcompound.getShort("zTile");
        this.ar = nbttagcompound.getShort("life");
        if (nbttagcompound.hasKeyOfType("inTile", 8)) {
            this.g = Block.getByName(nbttagcompound.getString("inTile"));
        } else {
            this.g = Block.getById(nbttagcompound.getByte("inTile") & 255);
        }

        this.h = nbttagcompound.getByte("inData") & 255;
        this.shake = nbttagcompound.getByte("shake") & 255;
        this.inGround = nbttagcompound.getByte("inGround") == 1;
        if (nbttagcompound.hasKeyOfType("damage", 99)) {
            this.damage = nbttagcompound.getDouble("damage");
        }

        if (nbttagcompound.hasKeyOfType("pickup", 99)) {
            this.fromPlayer = nbttagcompound.getByte("pickup");
        } else if (nbttagcompound.hasKeyOfType("player", 99)) {
            this.fromPlayer = nbttagcompound.getBoolean("player") ? 1 : 0;
        }

    }

    public void d(EntityHuman entityhuman) {
        if (this.inGround && this.shake <= 0) {
            if (!((EntityPlayer) entityhuman).canSee(this))
                return;

            // CraftBukkit start
            ItemStack itemstack = new ItemStack(Items.ARROW);
            if (this.fromPlayer == 1 && entityhuman.inventory.canHold(itemstack) > 0) {
                EntityItem item = new EntityItem(this.world, this.locX, this.locY, this.locZ, itemstack);

                PlayerPickupItemEvent event = new PlayerPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), new org.bukkit.craftbukkit.entity.CraftItem(this.world.getServer(), this, item), 0);
                // event.setCancelled(!entityhuman.canPickUpLoot); TODO
                this.world.getServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    return;
                }
            }
            // CraftBukkit end
            boolean flag = this.fromPlayer == 1 || this.fromPlayer == 2 && entityhuman.abilities.canInstantlyBuild;

            if (this.fromPlayer == 1 && !entityhuman.inventory.pickup(new ItemStack(Items.ARROW, 1))) {
                flag = false;
            }

            if (flag) {
                this.makeSound("random.pop", 0.2F, ((random.nextFloat() - random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                entityhuman.receive(this, 1);
                this.die();
            }

        }
    }

    protected boolean s_() {
        return false;
    }

    public void b(double d0) {
        this.damage = d0;
    }

    public double j() {
        return this.damage;
    }

    public void setKnockbackStrength(int i) {
        this.knockbackStrength = i;
    }

    public boolean aD() {
        return false;
    }

    public float getHeadHeight() {
        return 0.0F;
    }

    public boolean isCritical() {
        byte b0 = this.datawatcher.getByte(16);

        return (b0 & 1) != 0;
    }

    public void setCritical(boolean flag) {
        byte b0 = this.datawatcher.getByte(16);

        if (flag) {
            this.datawatcher.watch(16, (byte) (b0 | 1));
        } else {
            this.datawatcher.watch(16, (byte) (b0 & -2));
        }

    }

    // CraftBukkit start
    public boolean isInGround() {
        return inGround;
    }

    // CraftBukkit end
}
