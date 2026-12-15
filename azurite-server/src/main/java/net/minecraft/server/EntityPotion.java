package net.minecraft.server;

// CraftBukkit start

import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.knockback.Knockback;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.PotionEffectAddEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class EntityPotion extends EntityProjectile {
    public static boolean IS_HEALTH_POTION_HACK = false; // Azurite - had to do a hack here because of motion code, and cant really replace a lot of nms to keep compatibility..

    public ItemStack item;
    public UUID hitEntity = null;

    public EntityPotion(World world) {
        super(world);
    }

    public EntityPotion(World world, EntityLiving entityliving, int i) {
        this(world, entityliving, new ItemStack(Items.POTION, 1, i));
    }

    public EntityPotion(World world, EntityLiving entityliving, ItemStack itemstack) {
        super(world, entityliving);
        this.item = itemstack;
    }

    public EntityPotion(World world, double d0, double d1, double d2, ItemStack itemstack) {
        super(world, d0, d1, d2);
        this.item = itemstack;
    }

    public boolean isHealPotion() {
        return IS_HEALTH_POTION_HACK || (item != null && (item.getData() == 16421 || item.getData() == 16453));
    }

    protected float m() {
        if (AzuriteConfig.overrideOnlyHealthPotion.getValue() && !isHealPotion()) {
            return 0.05F;
        }
        Knockback knockback = getProfile();
        return knockback.potionFall.getValue();
    }

    protected float j() {
        if (AzuriteConfig.overrideOnlyHealthPotion.getValue() && !isHealPotion()) {
            return 0.5F;
        }
        Knockback knockback = getProfile();
        return knockback.potionSpeed.getValue();
    }

    protected float l() {
        if (AzuriteConfig.overrideOnlyHealthPotion.getValue() && !isHealPotion()) {
            return -20.0F;
        }
        Knockback knockback = getProfile();
        return knockback.potionVerticalOffset.getValue();
    }

    @Override
    public float getRandomness() {
        return AzuriteConfig.potionTrajectoryRandomness.getValue();
    }

    public int getPotionValue() {
        if (this.item == null) {
            this.item = new ItemStack(Items.POTION, 1, 0);
        }

        return this.item.getData();
    }

    public void setPotionValue(int i) {
        if (this.item == null) {
            this.item = new ItemStack(Items.POTION, 1, 0);
        }

        this.item.setData(i);
    }

    protected void a(MovingObjectPosition movingobjectposition) {
        hitEntity = movingobjectposition.entity != null ? movingobjectposition.entity.getUniqueID() : null;

        List<MobEffect> list = Items.POTION.h(this.item);
        AxisAlignedBB axisalignedbb = this.getBoundingBox().grow(4.0D, 2.0D, 4.0D);
        List<EntityLiving> list1 = this.world.a(EntityLiving.class, axisalignedbb);
        Iterator<EntityLiving> iterator = list1.iterator();

        // CraftBukkit
        HashMap<LivingEntity, Double> affected = new HashMap<>();

        while (iterator.hasNext()) {
            EntityLiving entityliving = iterator.next();
            double d0 = this.h(entityliving);

            if (d0 < 16.0D) {
                if (entityliving instanceof EntityPlayer && !((EntityPlayer) entityliving).canSee(this))
                    continue;

                double d1 = 1.0D - Math.sqrt(d0) / 4.0D;

                if (entityliving == movingobjectposition.entity) {
                    d1 = 1.0D;
                }

                // CraftBukkit start
                affected.put((LivingEntity) entityliving.getBukkitEntity(), d1);
            }
        }

        org.bukkit.event.entity.PotionSplashEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPotionSplashEvent(this, affected);

        EntityLiving shooter = getShooter();

        if (!event.isCancelled() && list != null && !list.isEmpty()) { // do not process effects if there are no effects
            // to process
            for (LivingEntity victim : event.getAffectedEntities()) {
                if (!(victim instanceof CraftLivingEntity)) {
                    continue;
                }

                EntityLiving entityliving = ((CraftLivingEntity) victim).getHandle();

                double d1 = event.getIntensity(victim);
                // CraftBukkit end

                for (MobEffect mobeffect : list) {
                    int i = mobeffect.getEffectId();

                    // CraftBukkit start - Abide by PVP settings - for players only!
                    if (!this.world.pvpMode && shooter instanceof EntityPlayer && entityliving instanceof EntityPlayer
                            && entityliving != shooter) {
                        // Block SLOWER_MOVEMENT, SLOWER_DIG, HARM, BLINDNESS, HUNGER, WEAKNESS and
                        // POISON potions
                        if (i == 2 || i == 4 || i == 7 || i == 15 || i == 17 || i == 18 || i == 19)
                            continue;
                    }
                    // CraftBukkit end

                    if (MobEffectList.byId[i].isInstant()) {
                        MobEffectList.byId[i].applyInstantEffect(this, this.getShooter(), entityliving,
                                mobeffect.getAmplifier(), d1);
                    } else {
                        int j = (int) (d1 * mobeffect.getDuration() + 0.5D);

                        if (j > 20) {
                            entityliving.addEffect(new MobEffect(i, j, mobeffect.getAmplifier()), PotionEffectAddEvent.EffectCause.POTION_SPLASH);
                        }
                    }
                }
            }
        }

        /*
            Smooth Potting - Beanes
            Basically often you have full intensity pots that hit your body, but it hits you when the potion is near the ground
            This code offsets the potion upwards if the potion was full intensity on your player while near the ground
             */
        BlockPosition blockPosition;
        if (getProfile().potionBetterVisual.getValue() && movingobjectposition.entity != null) {
            int entityY = MathHelper.floor(movingobjectposition.entity.locY);
            int potionY = MathHelper.floor(this.locY);
            int offset = potionY - entityY;
            if (offset >= 2 || offset < 0) {
                blockPosition = new BlockPosition((int) Math.round(this.locX), (int) Math.round(this.locY), (int) Math.round(this.locZ));
            } else {
                blockPosition = new BlockPosition((int) Math.round(this.locX), entityY + 2, (int) Math.round(this.locZ));
            }
        } else {
            blockPosition = new BlockPosition((int) Math.round(this.locX), (int) Math.round(this.locY), (int) Math.round(this.locZ));
        }

        this.world.triggerEffect(2002, blockPosition, this.getPotionValue());

        this.die();
    }

    public void a(NBTTagCompound nbttagcompound) {
        super.a(nbttagcompound);
        if (nbttagcompound.hasKeyOfType("Potion", 10)) {
            this.item = ItemStack.createStack(nbttagcompound.getCompound("Potion"));
        } else {
            this.setPotionValue(nbttagcompound.getInt("potionValue"));
        }

        if (this.item == null) {
            this.die();
        }

    }

    public void b(NBTTagCompound nbttagcompound) {
        super.b(nbttagcompound);
        if (this.item != null) {
            nbttagcompound.set("Potion", this.item.save(new NBTTagCompound()));
        }

    }
}
