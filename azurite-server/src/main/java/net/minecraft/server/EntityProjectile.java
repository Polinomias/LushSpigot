package net.minecraft.server;

import com.eatthepath.uuid.FastUUID;
import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.configs.PearlConfig;
import dev.azurite.spigot.knockback.Knockback;

import java.util.List;

public abstract class EntityProjectile extends Entity implements IProjectile {

    public EntityLiving shooter;
    public String shooterName;
    protected boolean inGround;
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private Block inBlockId;
    private int i;
    private int ar;

    public EntityProjectile(World world) {
        super(world);
        this.setSize(0.25F, 0.25F);
    }

    public EntityProjectile(World world, EntityLiving entityliving) {
        super(world);
        this.shooter = entityliving;
        this.projectileSource = (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        this.setSize(0.25F, 0.25F);

        this.setPositionRotation(entityliving.locX, entityliving.locY + entityliving.getHeadHeight(), entityliving.locZ,
                entityliving.yaw, entityliving.pitch);

        // Beanes - remove projectile offset
        if (!AzuriteConfig.patchProjectileOffset.getValue()) {
            this.locX -= (MathHelper.cos(this.yaw / 180.0F * 3.1415927F) * 0.16F);
            this.locZ -= (MathHelper.sin(this.yaw / 180.0F * 3.1415927F) * 0.16F);
        }

        this.locY -= 0.10000000149011612D;

        if (this instanceof EntityPotion) {
            if (((EntityPotion) this).isHealPotion()) {
                Knockback knockback = getProfile();
                this.locY += knockback.potionYOffset.getValue();
            }
        }

        this.setPosition(this.locX, this.locY, this.locZ);
        this.motX = (-MathHelper.sin(this.yaw / 180.0F * 3.1415927F) * MathHelper.cos(this.pitch / 180.0F * 3.1415927F)
                * 0.4F);
        this.motZ = (MathHelper.cos(this.yaw / 180.0F * 3.1415927F) * MathHelper.cos(this.pitch / 180.0F * 3.1415927F)
                * 0.4F);
        this.motY = (-MathHelper.sin((this.pitch + this.l()) / 180.0F * 3.1415927F) * 0.4F);
        this.shoot(this.motX, this.motY, this.motZ, this.j(), getRandomness());
    }

    public EntityProjectile(World world, double d0, double d1, double d2) {
        super(world);
        this.i = 0;
        this.setSize(0.25F, 0.25F);
        this.setPosition(d0, d1, d2);
    }

    protected void h() {
    }

    protected Knockback getProfile() {
        Knockback knockback = (Knockback) Azurite.getInstance().getKnockbackManager().getActiveProfile();

        if (shooter instanceof EntityHuman) {
            EntityHuman entityHuman = (EntityHuman) shooter;
            if (entityHuman.getKnockbackProfile() != null) knockback = entityHuman.getKnockbackProfile();
        }

        return knockback;
    }

    public float getRandomness() {
        return 1.0F;
    }

    protected float j() {
        return 1.5F;
    }

    protected float l() {
        return 0.0F;
    }

    public void shoot(double d0, double d1, double d2, float f, float f1) {
        float f2 = MathHelper.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
        d0 /= f2;
        d1 /= f2;
        d2 /= f2;
        d0 += random.nextGaussian() * 0.007499999832361937D * f1;
        d1 += random.nextGaussian() * 0.007499999832361937D * f1;
        d2 += random.nextGaussian() * 0.007499999832361937D * f1;
        d0 *= f;
        d1 *= f;
        d2 *= f;
        this.motX = d0;
        this.motY = d1;
        this.motZ = d2;
        this.lastYaw = this.yaw = (float) (MathHelper.b(d0, d2) * 180.0D / 3.1415927410125732D);
        this.lastPitch = this.pitch = (float) (MathHelper.b(d1, MathHelper.sqrt(d0 * d0 + d2 * d2)) * 180.0D / 3.1415927410125732D);
        this.i = 0;

        // Beanes - sync server & client values
        this.reEncodeByServerValues();
    }

    public void t_() {
        this.P = this.locX;
        this.Q = this.locY;
        this.R = this.locZ;
        super.t_();

        if (this.inGround) {
            if (this.world.getType(this.blockX, this.blockY, this.blockZ).getBlock() == this.inBlockId) {
                ++this.i;
                if (this.i == 1200) {
                    this.die();
                }

                return;
            }

            this.inGround = false;
            this.motX *= random.nextFloat() * 0.2F;
            this.motY *= random.nextFloat() * 0.2F;
            this.motZ *= random.nextFloat() * 0.2F;
            this.i = 0;
            this.ar = 0;
        } else {
            ++this.ar;
        }
        Vec3D startingPoint = new Vec3D(this.locX, this.locY, this.locZ);
        Vec3D endingPoint = new Vec3D(this.locX + this.motX, this.locY + this.motY, this.locZ + this.motZ);
        MovingObjectPosition movingobjectposition = (this instanceof EntityEnderPearl ?
                this.world.rayTracePearls(startingPoint, endingPoint) :
                this.world.rayTrace(startingPoint, endingPoint));

        // Did we hit any block?
        if (movingobjectposition != null) {
            // Yes we hit a block, set end to there
            endingPoint = new Vec3D(movingobjectposition.pos.a, movingobjectposition.pos.b, movingobjectposition.pos.c);
        }

        // Fetch entities
        Entity entity = null;

        // Beanes - grow way bigger as we don't track interpolation positions
        double growFactor = AzuriteConfig.projectileInterpolationRegistration.getValue() && !(this instanceof EntityPotion) && !(this instanceof EntityEnderPearl) ? 5.0D : 1.075D;

        List<Entity> list = this.world.getEntities(this, this.boundingBox.a(this.motX, this.motY, this.motZ).grow(growFactor, growFactor, growFactor));
        double bestDistance = this instanceof EntityPotion ? Double.MAX_VALUE : startingPoint.distanceSquared(endingPoint); // Beanes - set best distance from start to block
        EntityLiving shooter = this.getShooter();

        int possibleSelfTicks = AzuriteConfig.minimumPotionTicksForSelfSplash.getValue();

        if (shooter instanceof EntityPlayer
                && this instanceof EntityPotion
                && AzuriteConfig.compensatedPotions.getValue()
                && ((EntityPlayer) shooter).sinceLiquidTicks > 10 // Beanes check no liquid (otherwise can pot downwards)
        ) {
            possibleSelfTicks -= ((EntityPlayer) shooter).getPotionCompensationTicks();
        }

        for (Entity possibleEntity : list) {
            if (possibleEntity.ad() && (possibleEntity != shooter || ar >= possibleSelfTicks)) {
                boolean interpolationProjectiles = AzuriteConfig.projectileInterpolationRegistration.getValue() && possibleEntity instanceof EntityPlayer && !(this instanceof EntityPotion);
                boolean onlyInterpolationProjectiles = interpolationProjectiles && AzuriteConfig.projectileInterpolationRegistrationOnly.getValue();
                double projectileBox = 0.3D;

                AxisAlignedBB entityBox = possibleEntity.boundingBox.grow(projectileBox, projectileBox, projectileBox);
                MovingObjectPosition intercept = entityBox.a(startingPoint, endingPoint);

                if (entityBox.a(startingPoint) && AzuriteConfig.checkStartOfRay.getValue() && !onlyInterpolationProjectiles) { // Beanes - make projectiles more accurate
                    entity = possibleEntity;
                    break;
                }

                // Azurite/Vortex - fast pots..
                if (this instanceof EntityPotion
                        && ((EntityPotion) this).isHealPotion()
                        && getProfile().potionFast.getValue()
                        && intercept == null
                        && possibleEntity == shooter
                        && ticksLived % 2 == 0
                        && !possibleEntity.inWater
                        && !possibleEntity.ab()
                        && !possibleEntity.isSneaking()
                        // Azurite - Fix vortex bug with potions when flying.
                        && (possibleEntity instanceof EntityHuman && !((EntityHuman) possibleEntity).abilities.isFlying)) {
                    intercept = new MovingObjectPosition(possibleEntity);
                }

                if (intercept != null && !onlyInterpolationProjectiles) {
                    double d1 = startingPoint.distanceSquared(intercept.pos);
                    if (d1 < bestDistance) {
                        entity = possibleEntity;
                        bestDistance = d1;
                    }
                }

                // Beanes - improved projectile registration
                if (interpolationProjectiles) {
                    EntityPlayer player = (EntityPlayer) possibleEntity;

                    double dist = player.interpolationData.attemptCollision(startingPoint, endingPoint, projectileBox);

                    if (dist == Double.MIN_VALUE) {
                        entity = possibleEntity;
                        break;
                    } else if (dist < bestDistance) {
                        entity = possibleEntity;
                        bestDistance = dist;
                    }
                }
            }
        }

        if (entity != null) {
            boolean visible = true;
            if (entity instanceof EntityPlayer && this.shooter instanceof EntityPlayer) {
                if (!((EntityPlayer) this.shooter).getBukkitEntity().canSee(((EntityPlayer) entity).getBukkitEntity())) {
                    visible = false;
                }
            }
            // Azurite - Don't return entity for tp detection if getOutByOneByOne is enabled
            if (this instanceof EntityEnderPearl && PearlConfig.entityTpGetOutOneByOne.getValue() && shooter != null &&
                    shooter.getBukkitEntity().getLocation().distance(entity.getBukkitEntity().getLocation()) <= 0.5) {
                visible = false;
            }
            if (visible)
                movingobjectposition = new MovingObjectPosition(entity);
        }

        if (movingobjectposition != null) {
            if (movingobjectposition.type == MovingObjectPosition.EnumMovingObjectType.BLOCK && this.world.getType(movingobjectposition.a()).getBlock() == Blocks.PORTAL) {
                this.d(movingobjectposition.a());
            } else {
                this.a(movingobjectposition);
                // CraftBukkit start
                if (this.dead) {
                    org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this);
                }
                // CraftBukkit end
            }
        }

        this.locX += motX;
        this.locY += motY;
        this.locZ += motZ;
        float f1 = MathHelper.sqrt(this.motX * this.motX + this.motZ * this.motZ);

        this.yaw = (float) (MathHelper.b(this.motX, this.motZ) * 180.0D / 3.1415927410125732D);

        for (this.pitch = (float) (MathHelper.b(this.motY, f1) * 180.0D / 3.1415927410125732D); this.pitch
                - this.lastPitch < -180.0F; this.lastPitch -= 360.0F) {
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
        float f2 = 0.99F;
        float f3 = this.m();

        if (this.V()) {
            for (int j = 0; j < 4; ++j) {
                this.world.addParticle(EnumParticle.WATER_BUBBLE, this.locX - this.motX * 0.25F,
                        this.locY - this.motY * 0.25F, this.locZ - this.motZ * 0.25F, this.motX, this.motY, this.motZ, EnumParticle.EMPTY_ARRAY);
            }
            f2 = 0.8F;
        }
        this.motX *= f2;
        this.motY *= f2;
        this.motZ *= f2;
        this.motY -= f3;
        this.setPosition(this.locX, this.locY, this.locZ);
    }

    protected float m() {
        return 0.03F;
    }

    protected abstract void a(MovingObjectPosition movingobjectposition);

    public void b(NBTTagCompound nbttagcompound) {
        nbttagcompound.setShort("xTile", (short) this.blockX);
        nbttagcompound.setShort("yTile", (short) this.blockY);
        nbttagcompound.setShort("zTile", (short) this.blockZ);
        MinecraftKey minecraftkey = Block.REGISTRY.c(this.inBlockId);

        nbttagcompound.setString("inTile", minecraftkey == null ? "" : minecraftkey.toString());
        nbttagcompound.setByte("inGround", (byte) (this.inGround ? 1 : 0));
        if ((this.shooterName == null || this.shooterName.isEmpty()) && this.shooter instanceof EntityHuman) {
            this.shooterName = this.shooter.getName();
        }

        nbttagcompound.setString("ownerName", this.shooterName == null ? "" : this.shooterName);
    }

    public void a(NBTTagCompound nbttagcompound) {
        this.blockX = nbttagcompound.getShort("xTile");
        this.blockY = nbttagcompound.getShort("yTile");
        this.blockZ = nbttagcompound.getShort("zTile");
        if (nbttagcompound.hasKeyOfType("inTile", 8)) {
            this.inBlockId = Block.getByName(nbttagcompound.getString("inTile"));
        } else {
            this.inBlockId = Block.getById(nbttagcompound.getByte("inTile") & 255);
        }

        this.inGround = nbttagcompound.getByte("inGround") == 1;
        this.shooter = null;
        this.shooterName = nbttagcompound.getString("ownerName");
        if (this.shooterName != null && this.shooterName.isEmpty()) {
            this.shooterName = null;
        }

        this.shooter = this.getShooter();
    }

    public EntityLiving getShooter() {
        if (this.shooter == null && this.shooterName != null && !this.shooterName.isEmpty()) {
            this.shooter = this.world.a(this.shooterName);
            if (this.shooter == null && this.world instanceof WorldServer) {
                try {
                    Entity entity = ((WorldServer) this.world).getEntity(FastUUID.parseUUID(this.shooterName));

                    if (entity instanceof EntityLiving) {
                        this.shooter = (EntityLiving) entity;
                    }
                } catch (Throwable throwable) {
                    this.shooter = null;
                }
            }
        }

        return this.shooter;
    }
}
