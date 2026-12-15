package net.minecraft.server;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.knockback.Knockback;
import org.bukkit.entity.Fish;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.util.Vector;

import java.util.Arrays;
import java.util.List;

public class EntityFishingHook extends Entity {

    private static final List<PossibleFishingResult> d = Arrays.asList(
            (new PossibleFishingResult(new ItemStack(Items.LEATHER_BOOTS), 10)).a(0.9F),
            new PossibleFishingResult(new ItemStack(Items.LEATHER), 10),
            new PossibleFishingResult(new ItemStack(Items.BONE), 10),
            new PossibleFishingResult(new ItemStack(Items.POTION), 10),
            new PossibleFishingResult(new ItemStack(Items.STRING), 5),
            (new PossibleFishingResult(new ItemStack(Items.FISHING_ROD), 2)).a(0.9F),
            new PossibleFishingResult(new ItemStack(Items.BOWL), 10),
            new PossibleFishingResult(new ItemStack(Items.STICK), 5),
            new PossibleFishingResult(new ItemStack(Items.DYE, 10, EnumColor.BLACK.getInvColorIndex()), 1),
            new PossibleFishingResult(new ItemStack(Blocks.TRIPWIRE_HOOK), 10),
            new PossibleFishingResult(new ItemStack(Items.ROTTEN_FLESH), 10));
    private static final List<PossibleFishingResult> e = Arrays
            .asList(new PossibleFishingResult(new ItemStack(Blocks.WATERLILY), 1),
                    new PossibleFishingResult(new ItemStack(Items.NAME_TAG), 1),
                    new PossibleFishingResult(new ItemStack(Items.SADDLE), 1),
                    (new PossibleFishingResult(new ItemStack(Items.BOW), 1)).a(0.25F).a(),
                    (new PossibleFishingResult(new ItemStack(Items.FISHING_ROD), 1)).a(0.25F).a(),
                    (new PossibleFishingResult(new ItemStack(Items.BOOK), 1)).a());
    private static final List<PossibleFishingResult> f = Arrays.asList(new PossibleFishingResult(new ItemStack(Items.FISH, 1, ItemFish.EnumFish.COD.a()), 60),
            new PossibleFishingResult(new ItemStack(Items.FISH, 1, ItemFish.EnumFish.SALMON.a()), 25),
            new PossibleFishingResult(new ItemStack(Items.FISH, 1, ItemFish.EnumFish.CLOWNFISH.a()), 2),
            new PossibleFishingResult(new ItemStack(Items.FISH, 1, ItemFish.EnumFish.PUFFERFISH.a()), 13));
    public int a;
    public EntityHuman owner;
    public Entity hooked;
    private int g = -1;
    private int h = -1;
    private int i = -1;
    private Block ar;
    private boolean as;
    private int at;
    private int au;
    private int av;
    private int aw;
    private int ax;
    private float ay;
    private int az;

    public EntityFishingHook(World world) {
        super(world);
        this.setSize(0.25F, 0.25F);
        this.ah = true;
    }

    public EntityFishingHook(World world, EntityHuman entityhuman) {
        super(world);
        this.ah = true;
        this.owner = entityhuman;
        this.owner.hookedFish = this;
        this.setSize(0.25F, 0.25F);
        this.setPositionRotation(entityhuman.locX, entityhuman.locY + entityhuman.getHeadHeight(), entityhuman.locZ,
                entityhuman.yaw, entityhuman.pitch);
        this.locY -= 0.10000000149011612D;

        // Beanes - remove projectile offset
        if (!AzuriteConfig.patchProjectileOffset.getValue()) {
            this.locX -= (MathHelper.cos(this.yaw / 180.0F * 3.1415927F) * 0.16F);
            this.locZ -= (MathHelper.sin(this.yaw / 180.0F * 3.1415927F) * 0.16F);
        }

        this.setPosition(this.locX, this.locY, this.locZ);

        this.motX = (-MathHelper.sin(this.yaw / 180.0F * 3.1415927F) * MathHelper.cos(this.pitch / 180.0F * 3.1415927F)
                * 0.4F);
        this.motZ = (MathHelper.cos(this.yaw / 180.0F * 3.1415927F) * MathHelper.cos(this.pitch / 180.0F * 3.1415927F)
                * 0.4F);
        this.motY = (-MathHelper.sin(this.pitch / 180.0F * 3.1415927F) * 0.4F);
        this.c(this.motX, this.motY, this.motZ, 1.5F, AzuriteConfig.rodTrajectoryRandomness.getValue());

        // Beanes - sync server & client values
        this.reEncodeByServerValues();
    }

    public static List<PossibleFishingResult> j() {
        return EntityFishingHook.f;
    }

    protected void h() {
    }

    public void c(double d0, double d1, double d2, float f, float f1) {
        f *= (float) (owner != null ? owner.getKnockbackProfile() : Azurite.getInstance().getKnockbackManager().getActiveProfile()).getRodSpeed();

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
        float f3 = MathHelper.sqrt(d0 * d0 + d2 * d2);

        this.lastYaw = this.yaw = (float) (MathHelper.b(d0, d2) * 180.0D / 3.1415927410125732D);
        this.lastPitch = this.pitch = (float) (MathHelper.b(d1, f3) * 180.0D / 3.1415927410125732D);
        this.at = 0;
    }

    @Override
    public void t_() {
        super.t_();
        if (this.az > 0) {
            this.yaw = (this.yaw + MathHelper.g(0 - this.yaw) / this.az);
            this.pitch = (this.pitch + (0 - this.pitch) / this.az);
            --this.az;
            this.setPosition(this.locX + (0 - this.locX) / this.az, this.locY + (0 - this.locY) / this.az, this.locZ + (0 - this.locZ) / this.az);
            this.setYawPitch(this.yaw, this.pitch);
        } else {
            ItemStack itemstack = this.owner.bZ();

            if (this.owner.dead || !this.owner.isAlive() || itemstack == null || itemstack.getItem() != Items.FISHING_ROD || this.h(this.owner) > 1024.0D) {
                this.die();
                this.owner.hookedFish = null;
                return;
            }

            if (this.hooked != null) {
                if (!this.hooked.dead) {
                    this.motX = 0;
                    this.motY = 0;
                    this.motZ = 0;

                    this.locX = this.hooked.locX;
                    double d4 = this.hooked.length;

                    this.locY = this.hooked.boundingBox.b + d4 * 0.55D;
                    this.locZ = this.hooked.locZ;
                    return;
                }

                this.hooked = null;

                // Beanes - smoother rods
                // Whoever was hooked is no longer hooked, the entity tracker can stop tracking the rod
                if (AzuriteConfig.rodTrackedToCenterOfHooked.getValue()) {
                    WorldServer worldServer = (WorldServer) world;
                    EntityTrackerEntry entry = worldServer.tracker.trackedEntities.get(getId());
                    entry.c = Integer.MAX_VALUE;
                }
            }

            if (this.a > 0) {
                --this.a;
            }

            if (this.as) {
                if (this.world.getType(this.g, this.h, this.i).getBlock() == this.ar) {
                    ++this.at;
                    if (this.at == 1200) {
                        this.die();
                    }

                    return;
                }

                this.as = false;
                this.motX *= (random.nextFloat() * 0.2F);
                this.motY *= (random.nextFloat() * 0.2F);
                this.motZ *= (random.nextFloat() * 0.2F);
                this.at = 0;
                this.au = 0;
            } else {
                ++this.au;
            }

            Vec3D startingPoint = new Vec3D(this.locX, this.locY, this.locZ);
            Vec3D endingPoint = new Vec3D(this.locX + this.motX, this.locY + this.motY, this.locZ + this.motZ);
            MovingObjectPosition movingobjectposition = this.world.rayTrace(startingPoint, endingPoint);

            startingPoint = new Vec3D(this.locX, this.locY, this.locZ);
            endingPoint = new Vec3D(this.locX + this.motX, this.locY + this.motY, this.locZ + this.motZ);
            if (movingobjectposition != null) {
                endingPoint = new Vec3D(movingobjectposition.pos.a, movingobjectposition.pos.b, movingobjectposition.pos.c);
            }

            Entity bestEntity = null;
            double bestDistance = Double.MAX_VALUE;

            double d6;

            // Beanes - grow way bigger as we don't track interpolation positions
            double growFactor = AzuriteConfig.rodInterpolationRegistration.getValue() ? 5.0D : 1.0D;

            for (Entity possibleEntity : world.getEntities(this, boundingBox.a(motX, motY, motZ).grow(growFactor, growFactor, growFactor))) {
                if (possibleEntity.ad() && (possibleEntity != owner || au >= 5)) {
                    boolean interpolationRods = AzuriteConfig.rodInterpolationRegistration.getValue() && possibleEntity instanceof EntityPlayer;
                    boolean onlyInterpolationRods = interpolationRods && AzuriteConfig.rodInterpolationRegistrationOnly.getValue();

                    double rodBox = 0.3;

                    AxisAlignedBB axisalignedbb = possibleEntity.boundingBox.grow(rodBox, rodBox, rodBox);

                    // Beanes - make rods smoother by checking if the start of the ray is inside the box
                    if (!this.as && axisalignedbb.a(startingPoint) && AzuriteConfig.checkStartOfRay.getValue() && !onlyInterpolationRods) {
                        d6 = 0.0D;
                        bestEntity = possibleEntity;
                        break;
                    } else {
                        if (!onlyInterpolationRods) {
                            MovingObjectPosition movingobjectposition1 = axisalignedbb.a(startingPoint, endingPoint);

                            if (movingobjectposition1 != null) {
                                d6 = startingPoint.distanceSquared(movingobjectposition1.pos);
                                if (d6 < bestDistance) {
                                    bestEntity = possibleEntity;
                                    bestDistance = d6;
                                }
                            }
                        }

                        // Beanes - improved projectile registration
                        if (interpolationRods) {
                            EntityPlayer player = (EntityPlayer) possibleEntity;

                            double dist = player.interpolationData.attemptCollision(startingPoint, endingPoint, rodBox);

                            if (dist == Double.MIN_VALUE) {
                                bestEntity = possibleEntity;
                                break;
                            } else if (dist < bestDistance) {
                                bestEntity = possibleEntity;
                                bestDistance = dist;
                            }
                        }
                    }
                }
            }

            if (bestEntity != null) {
                movingobjectposition = new MovingObjectPosition(bestEntity);
            }

            // PaperSpigot start - Allow fishing hooks to fly through vanished players the
            // shooter can't see
            if (movingobjectposition != null && bestEntity instanceof EntityPlayer && owner instanceof EntityPlayer) {
                if (!((EntityPlayer) owner).getBukkitEntity().canSee(((EntityPlayer) bestEntity).getBukkitEntity())) {
                    movingobjectposition = null;
                    bestEntity = null;
                }
            }
            // PaperSpigot end

            if (movingobjectposition != null) {
                org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this); // Craftbukkit - Call event

                if (bestEntity != null) {
                    if (owner != null) {
                        double victimMotX = bestEntity.motX, victimMotY = bestEntity.motY, victimMotZ = bestEntity.motZ;
                        if (bestEntity.damageEntity(DamageSource.projectile(this, this.owner), 0.0F)) {
                            Knockback profile = owner.getKnockbackProfile();
                            if (AzuriteConfig.overrideRodKnockback.getValue()) {
                                Vector unitVector = new Vector(motX, motY, motZ).normalize();
                                double horizontal = profile.rodHorizontal.getValue();
                                bestEntity.motX = (unitVector.getX() / 1.6D) * horizontal;
                                bestEntity.motY = 0.36D * profile.rodVertical.getValue();
                                bestEntity.motZ = (unitVector.getZ() / 1.6D) * horizontal;

                                // Immediately send the packet for players to prevent delayed knockback
                                if (bestEntity instanceof EntityPlayer && bestEntity.velocityChanged) {
                                    ((EntityPlayer) bestEntity).sendVelocityPacket(victimMotX, victimMotY, victimMotZ, false);
                                }
                            }
                            hooked = bestEntity;

                            // Beanes - smooth rods
                            // Someone is hooked so now we have to make the entity tracker update
                            // Reset motion values because the rod is hooked
                            if (AzuriteConfig.rodTrackedToCenterOfHooked.getValue()) {
                                this.motX = 0;
                                this.motY = 0;
                                this.motZ = 0;

                                WorldServer worldServer = (WorldServer) world;
                                EntityTrackerEntry entry = worldServer.tracker.trackedEntities.get(getId());
                                entry.c = 1;
                            }
                        }
                    }
                } else if (movingobjectposition.direction == EnumDirection.UP) {
                    this.as = true;

                    // Beanes - fix inGround
                    g = movingobjectposition.a().getX();
                    h = movingobjectposition.a().getY();
                    i = movingobjectposition.a().getZ();
                    this.ar = this.world.getType(new BlockPosition(this.g, this.h, this.i)).getBlock();
                }
            }

            if (!this.as) {
                this.move(this.motX, this.motY, this.motZ);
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
                float f2 = 0.92F;

                if (this.onGround || this.positionChanged) {
                    f2 = 0.5F;
                }

                byte b0 = 5;
                double d7 = 0.0D;

                double d8;

                for (int j = 0; j < b0; ++j) {
                    AxisAlignedBB axisalignedbb1 = this.boundingBox;
                    double d9 = axisalignedbb1.e - axisalignedbb1.b;
                    double d10 = axisalignedbb1.b + d9 * j / b0;

                    d8 = axisalignedbb1.b + d9 * (j + 1) / b0;
                    AxisAlignedBB axisalignedbb2 = new AxisAlignedBB(axisalignedbb1.a, d10, axisalignedbb1.c,
                            axisalignedbb1.d, d8, axisalignedbb1.f);

                    if (this.world.b(axisalignedbb2, Material.WATER)) {
                        d7 += 1.0D / (double) b0;
                        // Update entity hook if we are in water
                        WorldServer worldServer = (WorldServer) world;
                        EntityTrackerEntry entry = worldServer.tracker.trackedEntities.get(getId());
                        entry.c = 1;
                    }
                }

                if (d7 > 0.0D) {
                    WorldServer worldserver = (WorldServer) this.world;
                    int k = 1;

                    int x = MathHelper.floor(locX), y = MathHelper.floor(locY + 1), z = MathHelper.floor(locZ);

                    if (random.nextFloat() < 0.25F && this.world.isRainingAt(x, y, z)) {
                        k = 2;
                    }

                    if (random.nextFloat() < 0.5F && !this.world.i(x, y, z)) {
                        --k;
                    }

                    if (this.av > 0) {
                        --this.av;
                        if (this.av <= 0) {
                            this.aw = 0;
                            this.ax = 0;
                        }
                    } else {
                        float f3;
                        float f4;
                        double d11;
                        Block block;
                        float f5;
                        double d12;

                        if (this.ax > 0) {
                            this.ax -= k;
                            if (this.ax <= 0) {
                                this.motY -= 0.20000000298023224D;

                                this.makeSound("random.splash", 0.25F, 1.0F + (random.nextFloat() - random.nextFloat()) * 0.4F);
                                f3 = (float) MathHelper.floor(this.boundingBox.b);
                                worldserver.a(EnumParticle.WATER_BUBBLE, this.locX, f3 + 1.0F, this.locZ, (int) (1.0F + this.width * 20.0F), this.width, 0.0D, this.width, 0.20000000298023224D);
                                worldserver.a(EnumParticle.WATER_WAKE, this.locX, f3 + 1.0F, this.locZ, (int) (1.0F + this.width * 20.0F), this.width, 0.0D, this.width, 0.20000000298023224D);

                                this.av = MathHelper.nextInt(random, 10, 30);
                            } else {
                                this.ay = (float) (this.ay + random.nextGaussian() * 4.0D);
                                f3 = this.ay * 0.017453292F;
                                f5 = MathHelper.sin(f3);
                                f4 = MathHelper.cos(f3);
                                d8 = this.locX + (f5 * this.ax * 0.1F);
                                d12 = (float) MathHelper.floor(this.boundingBox.b) + 1.0F;
                                d11 = this.locZ + (f4 * this.ax * 0.1F);
                                block = worldserver.getType((int) d8, (int) d12 - 1, (int) d11).getBlock();
                                if (block == Blocks.WATER || block == Blocks.FLOWING_WATER) {
                                    if (random.nextFloat() < 0.15F) {
                                        worldserver.a(EnumParticle.WATER_BUBBLE, d8, d12 - 0.10000000149011612D, d11, 1,
                                                f5, 0.1D, f4, 0.0D);
                                    }

                                    float f6 = f5 * 0.04F;
                                    float f7 = f4 * 0.04F;

                                    worldserver.a(EnumParticle.WATER_WAKE, d8, d12, d11, 0, f7, 0.01D, -f6, 1.0D);
                                    worldserver.a(EnumParticle.WATER_WAKE, d8, d12, d11, 0, -f7, 0.01D, f6, 1.0D);
                                }
                            }
                        } else if (this.aw > 0) {
                            this.aw -= k;
                            f3 = 0.15F;
                            if (this.aw < 20) {
                                f3 = (float) (f3 + (20 - this.aw) * 0.05D);
                            } else if (this.aw < 40) {
                                f3 = (float) (f3 + (40 - this.aw) * 0.02D);
                            } else if (this.aw < 60) {
                                f3 = (float) (f3 + (60 - this.aw) * 0.01D);
                            }

                            if (random.nextFloat() < f3) {
                                f5 = MathHelper.a(random, 0.0F, 360.0F) * 0.017453292F;
                                f4 = MathHelper.a(random, 25.0F, 60.0F);
                                d8 = this.locX + (MathHelper.sin(f5) * f4 * 0.1F);
                                d12 = (float) MathHelper.floor(this.boundingBox.b) + 1.0F;
                                d11 = this.locZ + (MathHelper.cos(f5) * f4 * 0.1F);
                                block = worldserver.getType((int) d8, (int) d12 - 1, (int) d11).getBlock();
                                if (block == Blocks.WATER || block == Blocks.FLOWING_WATER) {
                                    worldserver.a(EnumParticle.WATER_SPLASH, d8, d12, d11, 2 + random.nextInt(2),
                                            0.10000000149011612D, 0.0D, 0.10000000149011612D, 0.0D, EnumParticle.EMPTY_ARRAY);
                                }
                            }

                            if (this.aw <= 0) {
                                this.ay = MathHelper.a(random, 0.0F, 360.0F);
                                this.ax = MathHelper.nextInt(random, 20, 80);
                            }
                        } else {
                            this.aw = MathHelper.nextInt(random, this.world.paperSpigotConfig.fishingMinTicks,
                                    this.world.paperSpigotConfig.fishingMaxTicks); // PaperSpigot - Configurable fishing
                            // tick range
                            this.aw -= EnchantmentManager.h(this.owner) * 20 * 5;
                        }
                    }

                    if (this.av > 0) {
                        this.motY -= (double) (random.nextFloat() * random.nextFloat()
                                * random.nextFloat()) * 0.2D;
                    }
                }

                d6 = d7 * 2.0D - 1.0D;
                this.motY += 0.03999999910593033D * d6;
                if (d7 > 0.0D) {
                    f2 = (float) ((double) f2 * 0.9D);
                    this.motY *= 0.8D;
                }

                this.motX *= f2;
                this.motY *= f2;
                this.motZ *= f2;
                this.setPosition(this.locX, this.locY, this.locZ);
                if (this.ak) this.die(); // PandaSpigot - Prevent going through portals
            }
        }
    }

    public void b(NBTTagCompound nbttagcompound) {
        nbttagcompound.setShort("xTile", (short) this.g);
        nbttagcompound.setShort("yTile", (short) this.h);
        nbttagcompound.setShort("zTile", (short) this.i);
        MinecraftKey minecraftkey = Block.REGISTRY.c(this.ar);

        nbttagcompound.setString("inTile", minecraftkey == null ? "" : minecraftkey.toString());
        nbttagcompound.setByte("shake", (byte) this.a);
        nbttagcompound.setByte("inGround", (byte) (this.as ? 1 : 0));
    }

    public void a(NBTTagCompound nbttagcompound) {
        this.g = nbttagcompound.getShort("xTile");
        this.h = nbttagcompound.getShort("yTile");
        this.i = nbttagcompound.getShort("zTile");
        if (nbttagcompound.hasKeyOfType("inTile", 8)) {
            this.ar = Block.getByName(nbttagcompound.getString("inTile"));
        } else {
            this.ar = Block.getById(nbttagcompound.getByte("inTile") & 255);
        }

        this.a = nbttagcompound.getByte("shake") & 255;
        this.as = nbttagcompound.getByte("inGround") == 1;
    }

    public int l() {
        byte b0 = 0;

        if (this.hooked != null) {
            // CraftBukkit start
            PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(),
                    this.hooked.getBukkitEntity(), (Fish) this.getBukkitEntity(), PlayerFishEvent.State.CAUGHT_ENTITY);
            this.world.getServer().getPluginManager().callEvent(playerFishEvent);

            if (playerFishEvent.isCancelled()) {
                return 0;
            }
            // CraftBukkit end

            double d0 = this.owner.locX - this.locX;
            double d1 = this.owner.locY - this.locY;
            double d2 = this.owner.locZ - this.locZ;
            double d3 = MathHelper.sqrt(d0 * d0 + d1 * d1 + d2 * d2);

            this.hooked.motX += d0 * 0.1;
            this.hooked.motY += d1 * 0.1 + MathHelper.sqrt(d3) * 0.08D;
            this.hooked.motZ += d2 * 0.1;
            b0 = 3;
        } else if (this.av > 0) {
            EntityItem entityitem = new EntityItem(this.world, this.locX, this.locY, this.locZ, this.m());
            // CraftBukkit start
            PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(),
                    entityitem.getBukkitEntity(), (Fish) this.getBukkitEntity(), PlayerFishEvent.State.CAUGHT_FISH);
            playerFishEvent.setExpToDrop(random.nextInt(6) + 1);
            this.world.getServer().getPluginManager().callEvent(playerFishEvent);

            if (playerFishEvent.isCancelled()) {
                return 0;
            }
            // CraftBukkit end
            double d5 = this.owner.locX - this.locX;
            double d6 = this.owner.locY - this.locY;
            double d7 = this.owner.locZ - this.locZ;
            double d8 = MathHelper.sqrt(d5 * d5 + d6 * d6 + d7 * d7);

            entityitem.motX = d5 * 0.1;
            entityitem.motY = d6 * 0.1 + MathHelper.sqrt(d8) * 0.08D;
            entityitem.motZ = d7 * 0.1;
            this.world.addEntity(entityitem);
            // CraftBukkit start - random.nextInt(6) + 1 ->
            // playerFishEvent.getExpToDrop()
            if (playerFishEvent.getExpToDrop() > 0) {
                this.owner.world.addEntity(new EntityExperienceOrb(this.owner.world, this.owner.locX,
                        this.owner.locY + 0.5D, this.owner.locZ + 0.5D, playerFishEvent.getExpToDrop()));
            } // CraftBukkit end
            b0 = 1;
        }

        if (this.as) {
            // CraftBukkit start
            PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null,
                    (Fish) this.getBukkitEntity(), PlayerFishEvent.State.IN_GROUND);
            this.world.getServer().getPluginManager().callEvent(playerFishEvent);

            if (playerFishEvent.isCancelled()) {
                return 0;
            }
            // CraftBukkit end
            b0 = 2;
        }

        // CraftBukkit start
        if (b0 == 0) {
            PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null,
                    (Fish) this.getBukkitEntity(), PlayerFishEvent.State.FAILED_ATTEMPT);
            this.world.getServer().getPluginManager().callEvent(playerFishEvent);

            if (playerFishEvent.isCancelled()) {
                return 0;
            }
        }
        // CraftBukkit end

        this.die();
        this.owner.hookedFish = null;
        return b0;

    }

    private ItemStack m() {
        float f = this.world.random.nextFloat();
        int i = EnchantmentManager.g(this.owner);
        int j = EnchantmentManager.h(this.owner);
        float f1 = 0.1F - (float) i * 0.025F - (float) j * 0.01F;
        float f2 = 0.05F + (float) i * 0.01F - (float) j * 0.01F;

        f1 = MathHelper.a(f1, 0.0F, 1.0F);
        f2 = MathHelper.a(f2, 0.0F, 1.0F);
        if (f < f1) {
            this.owner.b(StatisticList.D);
            return (WeightedRandom.a(this.random, EntityFishingHook.d)).a(this.random);
        } else {
            f -= f1;
            if (f < f2) {
                this.owner.b(StatisticList.E);
                return (WeightedRandom.a(this.random, EntityFishingHook.e)).a(this.random);
            } else {
                this.owner.b(StatisticList.C);
                return (WeightedRandom.a(this.random, EntityFishingHook.f)).a(this.random);
            }
        }
    }

    public void die() {
        super.die();
        if (this.owner != null) {
            this.owner.hookedFish = null;
        }
    }

}
