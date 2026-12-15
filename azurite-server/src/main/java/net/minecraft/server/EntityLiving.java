package net.minecraft.server;

// CraftBukkit start

import com.eatthepath.uuid.FastUUID;
import com.google.common.base.Function;
import com.google.common.base.Predicates;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Multimap;
import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.knockback.Knockback;
import dev.azurite.spigot.knockback.KnockbackType;
import dev.azurite.spigot.knockback.event.ArrowBypassNoDamageTicksEvent;
import dev.azurite.spigot.knockback.types.SimpleKnockback;
import dev.azurite.spigot.utils.CraftPotionUtils;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.entity.*;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.spigotmc.event.entity.EntityDismountEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public abstract class EntityLiving extends Entity {

    private static final UUID a = FastUUID.parseUUID("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
    private static final AttributeModifier b = (new AttributeModifier(EntityLiving.a, "Sprinting speed boost",
            0.30000001192092896D, 2)).a(false);
    public final Map<Integer, MobEffect> effects = new ConcurrentHashMap<>();
    public final ItemStack[] h = new ItemStack[5];
    // Spigot endCombatTracker

    public CombatTracker combatTracker = new CombatTracker(this);
    public boolean ar;
    public int as;
    public int at;
    public int hurtTicks;
    public int av;
    public float aw;
    public int deathTicks;
    public float ay;
    public float az;
    public float aA;
    public float aB;
    public float aC;
    public int maxNoDamageTicks = 20;
    public float aE;
    public float aF;
    public float aG;
    public float aH;
    public float aI;
    public float aJ;
    public float aK;
    public float aL;
    public float aM = 0.02F;
    public EntityHuman killer;
    public float lastDamage;
    public float aZ;
    public float ba;
    public boolean updateEffects = true;
    public EntityLiving lastDamager;
    public int hurtTimestamp;
    // CraftBukkit start
    public int expToDrop;
    public int maxAirTicks = 300;
    protected int lastDamageByPlayerTime;
    protected boolean aP;
    protected int ticksFarFromPlayer;
    protected float aR;
    protected float aS;
    protected float aT;
    protected float aU;
    protected float aV;
    protected int aW;
    protected boolean aY;
    protected float bb;
    protected int bc;
    protected double bd;
    protected double be;
    protected double bf;
    protected double bg;
    protected double bh;
    ArrayList<org.bukkit.inventory.ItemStack> drops = null;
    private AttributeMapBase c;
    private EntityLiving bk;
    private int bl;
    private float bm;
    private int bn;
    private float bo;

    public EntityLiving(World world) {
        super(world);
        this.initAttributes();
        // CraftBukkit - setHealth(getMaxHealth()) inlined and simplified to skip the
        // instanceof check for EntityPlayer, as getBukkitEntity() is not initialized in
        // constructor
        // Beanes - reduce packets
        float hp = (float) this.getAttributeInstance(GenericAttributes.maxHealth).getValue();
        if (hp > 0.0F) {
            this.datawatcher.setWithoutUpdate(6, hp);
        } else {
            this.datawatcher.watch(6, hp);
        }

        this.k = true;
        this.aH = (float) ((Math.random() + 1.0D) * 0.009999999776482582D);
        this.setPosition(this.locX, this.locY, this.locZ);
        this.aG = (float) Math.random() * 12398.0F;
        this.yaw = (float) (Math.random() * 3.1415927410125732D * 2.0D);
        this.aK = this.yaw;
        this.S = 0.6F;
    }

    // CraftBukkit end
    // Spigot start
    public void inactiveTick() {
        super.inactiveTick();
        ++this.ticksFarFromPlayer; // Above all the floats
    }

    public void G() {
        this.damageEntity(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
    }

    protected void h() {
        this.datawatcher.a(7, 0);
        this.datawatcher.a(8, (byte) 0);
        this.datawatcher.a(9, (byte) 0);
        this.datawatcher.a(6, 1.0F);
    }

    protected void initAttributes() {
        this.getAttributeMap().b(GenericAttributes.maxHealth);
        this.getAttributeMap().b(GenericAttributes.c);
        this.getAttributeMap().b(GenericAttributes.MOVEMENT_SPEED);
    }

    protected void a(double d0, boolean flag, Block block, BlockPosition blockposition) {
        if (!this.V()) {
            this.W();
        }
        super.a(d0, flag, block, blockposition);
    }

    public boolean aY() {
        return false;
    }
    // CraftBukkit end

    public void K() {
        ay = az;
        super.K();

        boolean flag = this instanceof EntityHuman;

        if (isAlive()) {
            if (inBlock()) { // Vortex - Don't check inBlock if entity is undamageable
                this.damageEntity(DamageSource.STUCK, 1.0F);
            } else if (AzuriteConfig.playerBorderDamage.getValue() && flag && !world.getWorldBorder().a(boundingBox)) {
                double d0 = world.getWorldBorder().a(this) + world.getWorldBorder().getDamageBuffer();
                if (d0 < 0.0D)
                    damageEntity(DamageSource.STUCK, Math.max(1, MathHelper.floor(-d0 * world.getWorldBorder().getDamageAmount())));
            }
        }

        if (isFireProof()) {
            extinguish();
        }

        boolean flag1 = flag && ((EntityHuman) this).abilities.isInvulnerable;

        if (isAlive()) {
            if (a(Material.WATER)) {
                if (!aY() && !hasEffect(MobEffectList.WATER_BREATHING.id) && !flag1) {
                    setAirTicks(j(getAirTicks()));
                    if (getAirTicks() == -20) {
                        setAirTicks(0);
                        damageEntity(DamageSource.DROWN, 2.0F);
                    }
                }
                if (au() && vehicle instanceof EntityLiving)
                    mount(null);
            } else if (getAirTicks() != 300) {
                setAirTicks(maxAirTicks);
            }
        }

        if (isAlive() && U())
            extinguish();

        aE = aF;

        if (hurtTicks > 0) {
            --hurtTicks;
        }

        if (noDamageTicks > 0 && !(this instanceof EntityPlayer)) {
            --noDamageTicks;
        }

        // Azurite start - Arrow bounce off fix
        if (noDamageTicksArrow > 0 && !(this instanceof EntityPlayer)) {
            --noDamageTicksArrow;
        }
        // Azurite end

        if (getHealth() <= 0.0F)
            aZ();

        if (lastDamageByPlayerTime > 0) {
            --lastDamageByPlayerTime;
        } else {
            killer = null;
        }

        if (bk != null && !bk.isAlive()) {
            bk = null;
        }

        if (lastDamager != null) {
            if (!lastDamager.isAlive()) {
                b((EntityLiving) null);
            } else if (ticksLived - hurtTimestamp > 100) {
                b((EntityLiving) null);
            }
        }

        bi();
        aU = aT;
        aJ = aI;
        aL = aK;
        lastYaw = yaw;
        lastPitch = pitch;
    }

    // CraftBukkit start
    public int getExpReward() {
        int exp = this.getExpValue(this.killer);

        if ((this.lastDamageByPlayerTime > 0 || this.alwaysGivesExp()) && this.ba() && this.world.getGameRules().getBoolean("doMobLoot")) {
            return exp;
        } else {
            return 0;
        }
    }

    public boolean isBaby() {
        return false;
    }

    protected void aZ() {
        ++this.deathTicks;
        if (this.deathTicks >= 20 && !this.dead) { // CraftBukkit - (this.deathTicks == 20) -> (this.deathTicks >= 20 &&
            // !this.dead)
            int i;

            // CraftBukkit start - Update getExpReward() above if the removed if() changes!
            i = this.expToDrop;
            while (i > 0) {
                int j = EntityExperienceOrb.getOrbValue(i);
                i -= j;
                this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY, this.locZ, j));
            }
            this.expToDrop = 0;
            // CraftBukkit end

            this.die();

            for (i = 0; i < 20; ++i)
                this.world.addParticle(EnumParticle.EXPLOSION_NORMAL,
                        this.locX + (random.nextFloat() * this.width * 2.0F) - this.width,
                        this.locY + (random.nextFloat() * this.length),
                        this.locZ + (random.nextFloat() * this.width * 2.0F) - this.width,
                        random.nextGaussian() * 0.02D, random.nextGaussian() * 0.02D,
                        random.nextGaussian() * 0.02D, EnumParticle.EMPTY_ARRAY);
        }

    }

    protected boolean ba() {
        return !this.isBaby();
    }

    protected int j(int i) {
        int j = EnchantmentManager.getOxygenEnchantmentLevel(this);

        return j > 0 && random.nextInt(j + 1) > 0 ? i : i - 1;
    }

    protected int getExpValue(EntityHuman entityhuman) {
        return 0;
    }

    protected boolean alwaysGivesExp() {
        return false;
    }

    public Random bc() {
        return random;
    }

    public EntityLiving getLastDamager() {
        return this.lastDamager;
    }

    public int be() {
        return this.hurtTimestamp;
    }

    public void b(EntityLiving entityliving) {
        this.lastDamager = entityliving;
        this.hurtTimestamp = this.ticksLived;
    }

    public EntityLiving bf() {
        return this.bk;
    }

    public int bg() {
        return this.bl;
    }

    public void p(Entity entity) {
        if (entity instanceof EntityLiving) {
            this.bk = (EntityLiving) entity;
        } else {
            this.bk = null;
        }

        this.bl = this.ticksLived;
    }

    public int bh() {
        return this.ticksFarFromPlayer;
    }

    public void b(NBTTagCompound nbttagcompound) {
        nbttagcompound.setFloat("HealF", this.getHealth());
        nbttagcompound.setShort("Health", (short) ((int) Math.ceil(this.getHealth())));
        nbttagcompound.setShort("HurtTime", (short) this.hurtTicks);
        nbttagcompound.setInt("HurtByTimestamp", this.hurtTimestamp);
        nbttagcompound.setShort("DeathTime", (short) this.deathTicks);
        nbttagcompound.setFloat("AbsorptionAmount", this.getAbsorptionHearts());

        for (ItemStack itemstack : getEquipment()) {
            if (itemstack != null) {
                Multimap<String, AttributeModifier> tag = itemstack.B();
                this.c.a(tag);
                this.c.b(tag);
            }
        }

        nbttagcompound.set("Attributes", GenericAttributes.a(this.getAttributeMap()));

        if (!this.effects.isEmpty()) {
            NBTTagList nbttaglist = new NBTTagList();

            for (MobEffect mobEffect : this.effects.values()) {
                nbttaglist.add(mobEffect.a(new NBTTagCompound()));
            }

            nbttagcompound.set("ActiveEffects", nbttaglist);
        }

    }

    public void a(NBTTagCompound nbttagcompound) {
        this.setAbsorptionHearts(nbttagcompound.getFloat("AbsorptionAmount"));
        if (nbttagcompound.hasKeyOfType("Attributes", 9) && this.world != null) {
            GenericAttributes.a(this.getAttributeMap(), nbttagcompound.getList("Attributes", 10));
        }

        if (nbttagcompound.hasKeyOfType("ActiveEffects", 9)) {
            NBTTagList nbttaglist = nbttagcompound.getList("ActiveEffects", 10);

            for (int i = 0; i < nbttaglist.size(); ++i) {
                NBTTagCompound nbttagcompound1 = nbttaglist.get(i);
                MobEffect mobeffect = MobEffect.b(nbttagcompound1);

                if (mobeffect != null) {
                    this.effects.put(mobeffect.getEffectId(), mobeffect);
                }
            }
        }

        // CraftBukkit start
        if (nbttagcompound.hasKey("Bukkit.MaxHealth")) {
            NBTBase nbtbase = nbttagcompound.get("Bukkit.MaxHealth");
            if (nbtbase.getTypeId() == 5) {
                this.getAttributeInstance(GenericAttributes.maxHealth).setValue((double) ((NBTTagFloat) nbtbase).c());
            } else if (nbtbase.getTypeId() == 3) {
                this.getAttributeInstance(GenericAttributes.maxHealth).setValue(((NBTTagInt) nbtbase).d());
            }
        }
        // CraftBukkit end

        if (nbttagcompound.hasKeyOfType("HealF", 99)) {
            this.setHealth(nbttagcompound.getFloat("HealF"));
        } else {
            NBTBase nbtbase = nbttagcompound.get("Health");

            if (nbtbase == null) {
                this.setHealth(this.getMaxHealth());
            } else if (nbtbase.getTypeId() == 5) {
                this.setHealth(((NBTTagFloat) nbtbase).h());
            } else if (nbtbase.getTypeId() == 2) {
                this.setHealth(((NBTTagShort) nbtbase).e());
            }
        }

        this.hurtTicks = nbttagcompound.getShort("HurtTime");
        this.deathTicks = nbttagcompound.getShort("DeathTime");
        this.hurtTimestamp = nbttagcompound.getInt("HurtByTimestamp");
    }
    // CraftBukkit end

    public void bi() {
        Iterator<Integer> iterator = this.effects.keySet().iterator();

        while (iterator.hasNext()) {
            Integer integer = iterator.next();
            MobEffect mobeffect = this.effects.get(integer);
            if (!mobeffect.tick(this)) {
                PotionEffectExpireEvent event = new PotionEffectExpireEvent((LivingEntity) getBukkitEntity(), new PotionEffect(PotionEffectType.getById(mobeffect.getEffectId()), mobeffect.getDuration(), mobeffect.getAmplifier(), mobeffect.isAmbient()));
                this.world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    CraftPotionUtils.extendDuration(mobeffect, event.getDuration());
                    continue;
                }
                iterator.remove();
                b(mobeffect);
                continue;
            }
            if (mobeffect.getDuration() % 600 == 0)
                a(mobeffect, false);
        }

        if (this.updateEffects) {
            B();
            this.updateEffects = false;
        }

        int i = this.datawatcher.getInt(7);
        boolean flag = this.datawatcher.getByte(8) > 0;

        if (i > 0) {
            boolean flag1;

            if (!this.isInvisible()) {
                flag1 = random.nextBoolean();
            } else {
                flag1 = random.nextInt(15) == 0;
            }

            if (flag) {
                flag1 &= random.nextInt(5) == 0;
            }

            if (flag1) {
                this.world.addParticle(flag ? EnumParticle.SPELL_MOB_AMBIENT : EnumParticle.SPELL_MOB,
                        this.locX + (random.nextDouble() - 0.5D) * this.width,
                        this.locY + random.nextDouble() * (double) this.length,
                        this.locZ + (random.nextDouble() - 0.5D) * this.width, (i >> 16 & 255) / 255.0D,
                        (i >> 8 & 255) / 255.0D, (i & 255) / 255.0D, EnumParticle.EMPTY_ARRAY);
            }
        }

    }

    protected void B() {
        if (this.effects.isEmpty()) {
            bj();
            setInvisible(false);
        } else {
            int i = PotionBrewer.a(effects.values());
            datawatcher.watch(8, (byte) (PotionBrewer.b(effects.values()) ? 1 : 0));
            datawatcher.watch(7, i);
            setInvisible(hasEffect(MobEffectList.INVISIBILITY.id));
        }
    }

    protected void bj() {
        datawatcher.watch(8, (byte) 0);
        datawatcher.watch(7, 0);
    }

    public void removeAllEffects() {
        Iterator<Integer> iterator = this.effects.keySet().iterator();
        while (iterator.hasNext()) {
            Integer integer = iterator.next();
            MobEffect mobeffect = this.effects.get(integer);
            PotionEffectRemoveEvent event = new PotionEffectRemoveEvent((LivingEntity) getBukkitEntity(), new PotionEffect(PotionEffectType.getById(mobeffect.getEffectId()), mobeffect.getDuration(), mobeffect.getAmplifier(), mobeffect.isAmbient()));
            this.world.getServer().getPluginManager().callEvent(event);
            iterator.remove();
            b(mobeffect);
        }
    }

    // Beanes - make an option for milk to only remove bad effects
    private static final Set<Integer> BAD_EFFECTS = ImmutableSet.of(
            MobEffectList.SLOWER_MOVEMENT.getId(),
            MobEffectList.POISON.getId(),
            MobEffectList.BLINDNESS.getId(),
            MobEffectList.WEAKNESS.getId(),
            MobEffectList.WITHER.getId(),
            MobEffectList.CONFUSION.getId(),
            MobEffectList.HUNGER.getId(),
            MobEffectList.SLOWER_DIG.getId()
    );

    public void removeBadEffects() {
        Iterator<Integer> iterator = this.effects.keySet().iterator();

        while (iterator.hasNext()) {
            Integer integer = iterator.next();
            MobEffect mobeffect = this.effects.get(integer);

            if (BAD_EFFECTS.contains(mobeffect.getEffectId())) {
                PotionEffectRemoveEvent event = new PotionEffectRemoveEvent((LivingEntity) getBukkitEntity(), new PotionEffect(PotionEffectType.getById(mobeffect.getEffectId()), mobeffect.getDuration(), mobeffect.getAmplifier(), mobeffect.isAmbient()));
                this.world.getServer().getPluginManager().callEvent(event);
                iterator.remove();
                b(mobeffect);
            }
        }
    }


    public Collection<MobEffect> getEffects() {
        return this.effects.values();
    }

    public boolean hasEffect(int i) {
        return !this.effects.isEmpty() && this.effects.containsKey(i);
    }

    public boolean hasEffect(MobEffectList mobeffectlist) {
        return this.effects.containsKey(mobeffectlist.id);
    }

    public MobEffect getEffect(MobEffectList mobeffectlist) {
        return this.effects.get(mobeffectlist.id);
    }

    public void addEffect(MobEffect mobeffect) {
        addEffect(mobeffect, PotionEffectAddEvent.EffectCause.UNKNOWN);
    }

    public void addEffect(MobEffect mobeffect, PotionEffectAddEvent.EffectCause cause) {
        if (d(mobeffect)) {
            MobEffect current = this.effects.get(mobeffect.getEffectId());

            if (current != null) {
                PotionEffectExtendEvent event = new PotionEffectExtendEvent((LivingEntity) this.getBukkitEntity(),
                        CraftPotionUtils.toBukkit(mobeffect),
                        CraftPotionUtils.toBukkit(current), cause);

                this.world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) return;

                current.a(mobeffect);
                a(current, true);

            } else {
                PotionEffectAddEvent event = new PotionEffectAddEvent((LivingEntity) this.getBukkitEntity(),
                        CraftPotionUtils.toBukkit(mobeffect), cause);
                this.world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) return;
                this.effects.put(mobeffect.getEffectId(), mobeffect);
                a(mobeffect);
            }
        }
    }

    public boolean d(MobEffect mobeffect) {
        if (getMonsterType() == EnumMonsterType.UNDEAD) {
            int i = mobeffect.getEffectId();
            return i != MobEffectList.REGENERATION.id && i != MobEffectList.POISON.id;
        }
        return true;
    }

    public boolean bm() {
        return (getMonsterType() == EnumMonsterType.UNDEAD);
    }

    public void removeEffect(int i) {
        MobEffect mobeffect = this.effects.remove(i);
        if (mobeffect != null) {
            PotionEffectRemoveEvent event = new PotionEffectRemoveEvent((LivingEntity) getBukkitEntity(), CraftPotionUtils.toBukkit(mobeffect));
            this.world.getServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                this.effects.put(i, mobeffect);
                return;
            }
            b(mobeffect);
        }
    }

    protected void a(MobEffect mobeffect) {
        this.updateEffects = true;
        MobEffectList.byId[mobeffect.getEffectId()].b(this, getAttributeMap(), mobeffect.getAmplifier());
    }

    protected void a(MobEffect mobeffect, boolean flag) {
        this.updateEffects = true;
        if (flag) {
            MobEffectList.byId[mobeffect.getEffectId()].a(this, getAttributeMap(), mobeffect.getAmplifier());
            MobEffectList.byId[mobeffect.getEffectId()].b(this, getAttributeMap(), mobeffect.getAmplifier());
        }
    }

    protected void b(MobEffect mobeffect) {
        this.updateEffects = true;
        MobEffectList.byId[mobeffect.getEffectId()].a(this, getAttributeMap(), mobeffect.getAmplifier());
    }

    // CraftBukkit start - Delegate so we can handle providing a reason for health
    // being regained
    public void heal(float f) {
        heal(f, EntityRegainHealthEvent.RegainReason.CUSTOM);
    }

    public void heal(float f, EntityRegainHealthEvent.RegainReason regainReason) {
        float f1 = this.getHealth();

        if (f1 > 0.0F) {
            EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), f, regainReason);
            this.world.getServer().getPluginManager().callEvent(event);

            if (!event.isCancelled()) {
                this.setHealth((float) (this.getHealth() + event.getAmount()));
            }
            // CraftBukkit end
        }

    }

    public final float getHealth() {
        if (this instanceof EntityPlayer)
            return (float) ((EntityPlayer) this).getBukkitEntity().getHealth();
        return datawatcher.getFloat(6);
    }

    public void setHealth(float f) {
        if (this instanceof EntityPlayer) {
            org.bukkit.craftbukkit.entity.CraftPlayer player = ((EntityPlayer) this).getBukkitEntity();

            if (f < 0.0F) {
                player.setRealHealth(0.0D);
            } else if (f > player.getMaxHealth()) {
                player.setRealHealth(player.getMaxHealth());
            } else {
                player.setRealHealth(f);
            }
            if (player.getHealth() != 0.0D || !AzuriteConfig.autoRespawnPlayer.getValue()) {
                // Beanes - reduce packets
                float hp = player.getScaledHealth();
                if (hp > 0.0F) {
                    this.datawatcher.setWithoutUpdate(6, hp);
                } else {
                    this.datawatcher.watch(6, hp);
                }
            }
            return;
        }

        // Beanes - reduce packets
        float hp = MathHelper.a(f, 0.0F, this.getMaxHealth());
        if (hp > 0.0F && (!(this instanceof EntityHorse) || !AzuriteConfig.horseHealthUpdates.getValue())) {
            this.datawatcher.setWithoutUpdate(6, hp);
        } else {
            this.datawatcher.watch(6, hp);
        }
    }

    public boolean damageEntity(DamageSource damagesource, float amountOfDamage) {
        if (isInvulnerable(damagesource))
            return false;
        ticksFarFromPlayer = 0;
        if (getHealth() <= 0.0F || damagesource.o() && hasEffect(MobEffectList.FIRE_RESISTANCE))
            return false;

        this.aB = 1.5F;
        boolean shouldDealVelocity = true;

        // Azurite - Patch arrow bounce bug properly
        boolean shouldUseArrowDamageTicks = AzuriteConfig.patchArrowBounceBug.getValue() && damagesource.translationIndex.equals("arrow");
        int customMaxNoDamageTicks = maxNoDamageTicks;
        Knockback knockback = null;

        if (this instanceof EntityPlayer) {
            EntityPlayer entityPlayer = (EntityPlayer) this;
            knockback = entityPlayer.getKnockbackProfile();

            // Beanes - plugin can cancel the arrow no damage ticks bypass
            if (shouldUseArrowDamageTicks) {
                ArrowBypassNoDamageTicksEvent event = new ArrowBypassNoDamageTicksEvent(entityPlayer.getBukkitEntity(), damagesource.getEntity().getBukkitEntity());
                event.callEvent();

                if (event.isCancelled()) {
                    shouldUseArrowDamageTicks = false;
                }
            }

            customMaxNoDamageTicks = (shouldUseArrowDamageTicks ? knockback.hitDelayArrow.getValue() : knockback.hitDelay.getValue());
        }

        int currentTicks = (shouldUseArrowDamageTicks ? noDamageTicksArrow : noDamageTicks);

        // Beanes - no damage timee
        long currentDamageTime = (shouldUseArrowDamageTicks ? noDamageTimeArrow : noDamageTime);
        boolean isTime = AzuriteConfig.useSystemTimeForNoDamageTicks.getValue();
        boolean hitCooldown = isTime ? System.currentTimeMillis() < currentDamageTime : currentTicks > customMaxNoDamageTicks / 2.0F;

        if (customMaxNoDamageTicks > 0 && hitCooldown) {
            // If damage is less or "patchDoubleHitBug (should be toggleDamageUpgrades)" is enabled don't damage upgrade
            if (amountOfDamage <= this.lastDamage || (AzuriteConfig.patchDoubleHitBug.getValue() && damagesource.translationIndex.equals("player"))) {
                forceExplosionKnockback = true;
                return false;
            }

            float damage = amountOfDamage - this.lastDamage;

            if (!d(damagesource, damage, true)) {
                forceExplosionKnockback = true;
                return false;
            }
            lastDamage = amountOfDamage;
            shouldDealVelocity = false;
        } else {
            if (!d(damagesource, amountOfDamage, false))
                return false;

            lastDamage = amountOfDamage;
            noDamageTicks = (knockback != null ? knockback.hitDelay.getValue() : maxNoDamageTicks);
            noDamageTime = System.currentTimeMillis() + Math.round(noDamageTicks / 2.0D) * 50L; // Beanes - no damage time
            hurtTicks = av = 10;

            // Only set noDamageTicksArrow if they were hit by an arrow
            if (shouldUseArrowDamageTicks && knockback != null) {
                noDamageTicksArrow = knockback.hitDelayArrow.getValue();
                noDamageTimeArrow = System.currentTimeMillis() + Math.round(noDamageTicksArrow / 2.0D) * 50L; // Beanes - no damage time
            }
        }

        if (this instanceof EntityAnimal) {
            ((EntityAnimal) this).cq();
            if (this instanceof EntityTameableAnimal)
                ((EntityTameableAnimal) this).getGoalSit().setSitting(false);
        }

        aw = 0.0F;
        Entity entity = damagesource.getEntity();
        if (entity != null) {
            if (entity instanceof EntityLiving)
                b((EntityLiving) entity);
            if (entity instanceof EntityHuman) {
                lastDamageByPlayerTime = 100;
                killer = (EntityHuman) entity;
            } else if (entity instanceof EntityWolf) {
                EntityWolf entitywolf = (EntityWolf) entity;
                if (entitywolf.isTamed()) {
                    lastDamageByPlayerTime = 100;
                    killer = null;
                }
            }
        }

        boolean knockbackCancelled = false;
        if (shouldDealVelocity)
            if (!(knockbackCancelled = (world.paperSpigotConfig.disableExplosionKnockback && damagesource.isExplosion() && this instanceof EntityHuman))) {
                world.broadcastEntityEffect(this, (byte) 2);
                if (damagesource != DamageSource.DROWN)
                    ac();
                if (entity != null) {
                    double d0 = entity.locX - this.locX;
                    double d1;
                    for (d1 = entity.locZ - this.locZ; d0 * d0 + d1 * d1 < 1.0E-4D; d1 = (Math.random() - Math.random()) * 0.01D)
                        d0 = (Math.random() - Math.random()) * 0.01D;
                    this.aw = (float) (MathHelper.b(d1, d0) * 180.0D / 3.1415927410125732D - this.yaw);
                    a(entity, amountOfDamage, d0, d1);
                } else {
                    this.aw = ((int) (Math.random() * 2.0D) * 180);
                }
            }
        if (knockbackCancelled)
            world.broadcastEntityEffect(this, (byte) 2);

        if (getHealth() <= 0.0F) {
            String s = bp();
            if (shouldDealVelocity && s != null)
                makeSound(s, bB(), bC());
            die(damagesource);

            if (AzuriteConfig.autoRespawnPlayer.getValue()) {
                sendKnockbackRespawn = true;
            }

        } else {
            String s = bo();
            if (shouldDealVelocity && s != null)
                makeSound(s, bB(), bC());
        }
        return true;
    }

    public void b(ItemStack itemstack) {
        // Beanes - add option to hear own item break sound
        this.makeSound("random.break", 0.8F, 0.8F + this.world.random.nextFloat() * 0.4F, AzuriteConfig.itemBreakSoundSelf.getValue());

        for (int i = 0; i < 5; ++i) {
            Vec3D vec3d = new Vec3D((random.nextFloat() - 0.5D) * 0.1D, Math.random() * 0.1D + 0.1D,
                    0.0D);

            vec3d = vec3d.a(-this.pitch * 3.1415927F / 180.0F);
            vec3d = vec3d.b(-this.yaw * 3.1415927F / 180.0F);
            Vec3D vec3d1 = new Vec3D((random.nextFloat() - 0.5D) * 0.3D, -random.nextFloat() * 0.6D - 0.3D, 0.6D);

            vec3d1 = vec3d1.a(-this.pitch * 3.1415927F / 180.0F);
            vec3d1 = vec3d1.b(-this.yaw * 3.1415927F / 180.0F);
            vec3d1 = vec3d1.add(this.locX, this.locY + this.getHeadHeight(), this.locZ);
            this.world.addParticle(EnumParticle.ITEM_CRACK, vec3d1.a, vec3d1.b, vec3d1.c, vec3d.a, vec3d.b + 0.05D,
                    vec3d.c, Item.getId(itemstack.getItem()));
        }
    }

    public void die(DamageSource damagesource) {
        Entity entity = damagesource.getEntity();
        EntityLiving entityliving = bt();
        if (this.aW >= 0 && entityliving != null)
            entityliving.b(this, this.aW);
        if (entity != null)
            entity.a(this);
        this.aP = true;
        bs().g();
        int i = 0;
        if (entity instanceof EntityHuman)
            i = EnchantmentManager.getBonusMonsterLootEnchantmentLevel((EntityLiving) entity);
        if (ba() && this.world.getGameRules().getBoolean("doMobLoot")) {
            this.drops = new ArrayList<>();
            dropDeathLoot((this.lastDamageByPlayerTime > 0), i);
            dropEquipment((this.lastDamageByPlayerTime > 0), i);
            if (this.lastDamageByPlayerTime > 0 && random.nextFloat() < 0.025F + i * 0.01F)
                getRareDrop();
            CraftEventFactory.callEntityDeathEvent(this, this.drops);
            this.drops = null;
        } else {
            CraftEventFactory.callEntityDeathEvent(this);
        }
        this.world.broadcastEntityEffect(this, (byte) 3);
    }

    protected void dropEquipment(boolean flag, int i) {
    }

    public void a(Entity attacker, float dmg, double diffX, double diffZ) {
        if (disableKnockback) // Rivals
            return;

        if (random.nextDouble() >= this.getAttributeInstance(GenericAttributes.c).getValue()) {
            this.ai = true;
            float magnitude = MathHelper.sqrt(diffX * diffX + diffZ * diffZ);

            if (AzuriteConfig.overrideDefaultKnockback.getValue() && this instanceof EntityHuman) {
                Knockback profile = ((EntityHuman) this).getKnockbackProfile();

                if (profile.getKnockbackType() == KnockbackType.SIMPLE) {
                    SimpleKnockback knockback = profile.simpleKnockback;

                    this.motX /= knockback.friction.getValue();
                    this.motY /= knockback.friction.getValue();
                    this.motZ /= knockback.friction.getValue();

                    this.motX -= diffX / magnitude * knockback.horizontal.getValue();
                    this.motY += knockback.vertical.getValue();
                    this.motZ -= diffZ / magnitude * knockback.horizontal.getValue();

                    double verticalLimit = knockback.verticalLimit.getValue();

                    if (this.motY > verticalLimit) {
                        this.motY = verticalLimit;
                    }
                    return;
                }
            }

            this.motX /= 2.0D;
            this.motY /= 2.0D;
            this.motZ /= 2.0D;
            this.motX -= diffX / (double) magnitude * (double) 0.4F;
            this.motY += 0.4F;
            this.motZ -= diffZ / (double) magnitude * (double) 0.4F;
            if (this.motY > 0.4000000059604645D) {
                this.motY = 0.4000000059604645D;
            }
        }
    }

    protected String bo() {
        return "game.neutral.hurt";
    }

    protected String bp() {
        return "game.neutral.die";
    }

    protected void getRareDrop() {
    }

    protected void dropDeathLoot(boolean flag, int i) {
    }

    public boolean k_() {
        if (!(this instanceof EntityHuman) || !((EntityHuman) this).isSpectator()) {
            Block block = world.getType(MathHelper.floor(locX), MathHelper.floor(boundingBox.b), MathHelper.floor(locZ)).getBlock();
            return block == Blocks.LADDER || block == Blocks.VINE;
        }
        return false;
    }

    public boolean isAlive() {
        return !this.dead && this.getHealth() > 0.0F;
    }

    public void e(float f, float f1) {
        super.e(f, f1);
        MobEffect mobeffect = this.getEffect(MobEffectList.JUMP);
        float f2 = mobeffect != null ? (float) (mobeffect.getAmplifier() + 1) : 0.0F;
        int i = MathHelper.f((f - 3.0F - f2) * f1);

        if (i > 0) {
            // CraftBukkit start
            if (!damageEntity(DamageSource.FALL, (float) (i * AzuriteConfig.fallDamageModifier.getValue()))) {
                return;
            }
            // CraftBukkit end
            this.makeSound(this.n(i), 1.0F, 1.0F);

            if (AzuriteConfig.footstepSounds.getValue()) {
                Block block = world.getType(MathHelper.floor(locX), MathHelper.floor(locY - 0.20000000298023224D), MathHelper.floor(locZ)).getBlock();
                if (block.getMaterial() != Material.AIR) {
                    Block.StepSound block_stepsound = block.stepSound;
                    makeSound(block_stepsound.getStepSound(), block_stepsound.getVolume1() * 0.5F, block_stepsound.getVolume2() * 0.75F);
                }
            }
        }

    }

    protected String n(int i) {
        return i > 4 ? "game.neutral.hurt.fall.big" : "game.neutral.hurt.fall.small";
    }

    public int br() {
        int i = 0;
        for (ItemStack itemstack : getEquipment()) {
            if (itemstack != null && itemstack.getItem() instanceof ItemArmor) {
                i += ((ItemArmor) itemstack.getItem()).c;
            }
        }

        return i;
    }

    protected void damageArmor(float f) {
    }

    protected float applyArmorModifier(DamageSource damagesource, float f) {
        if (!damagesource.ignoresArmor()) {
            int i = 25 - br();
            float f1 = f * i;

            f = f1 / 25.0F;
        }

        return f;
    }

    protected float applyMagicModifier(DamageSource damagesource, float f) {
        if (damagesource.isStarvation())
            return f;
        if (f <= 0.0F)
            return 0.0F;
        int i = EnchantmentManager.a(getEquipment(), damagesource);
        if (i > 20)
            i = 20;
        if (i > 0) {
            int j = 25 - i;
            float f1 = f * j;
            f = f1 / AzuriteConfig.protectionModifier.getValue().floatValue();
        }
        return f;
    }

    protected boolean d(final DamageSource damagesource, float f) {
        return this.d(damagesource, f, false);
    }

    // Beanes - add damage upgrade to event
    protected boolean d(final DamageSource damagesource, float f, boolean damageUpgrade) {
        if (!isInvulnerable(damagesource)) {
            boolean human = this instanceof EntityHuman;
            float originalDamage = f;
            ItemStack helmet = damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK ? getEquipment(4) : null;

            Function<Double, Double> hardHat = f12 -> helmet != null ? -(f12 - f12 * 0.75D) : -0.0D;
            float hardHatModifier = hardHat.apply((double) f).floatValue();
            f += hardHatModifier;

            Function<Double, Double> blocking = f13 -> {
                if (human && !damagesource.ignoresArmor() && ((EntityHuman) this).isBlocking() && f13 > 0.0D && ((EntityHuman) this).checkBlock())
                    return -(f13 - (1.0D + f13) * world.paperSpigotConfig.playerBlockingDamageMultiplier);
                return -0.0D;
            };
            float blockingModifier = blocking.apply((double) f).floatValue();
            f += blockingModifier;

            Function<Double, Double> armor = f17 -> -(f17 - applyArmorModifier(damagesource, f17.floatValue()));
            float armorModifier = armor.apply((double) f).floatValue();
            f += armorModifier;

            Function<Double, Double> resistance = f16 -> {
                if (!damagesource.isStarvation() && hasEffect(MobEffectList.RESISTANCE) && damagesource != DamageSource.OUT_OF_WORLD) {
                    int i = (getEffect(MobEffectList.RESISTANCE).getAmplifier() + 1) * 5;
                    int j = 25 - i;
                    float f1 = f16.floatValue() * j;
                    return -(f16 - (f1 / 25.0F));
                }
                return -0.0D;
            };
            float resistanceModifier = resistance.apply((double) f).floatValue();
            f += resistanceModifier;

            Function<Double, Double> magic = f15 -> -(f15 - applyMagicModifier(damagesource, f15.floatValue()));
            float magicModifier = magic.apply((double) f).floatValue();
            f += magicModifier;

            Function<Double, Double> absorption = f14 -> -Math.max(f14 - Math.max(f14 - getAbsorptionHearts(), 0.0D), 0.0D);
            float absorptionModifier = absorption.apply((double) f).floatValue();

            EntityDamageEvent event = CraftEventFactory.handleLivingEntityDamageEvent(this, damagesource, originalDamage, hardHatModifier, blockingModifier, armorModifier, resistanceModifier, magicModifier, absorptionModifier, hardHat, blocking, armor, resistance, magic, absorption, damageUpgrade);
            if (event.isCancelled())
                return false;
            f = (float) event.getFinalDamage();

            if (helmet != null)
                helmet.damage((int) (event.getDamage() * 4.0D + random.nextFloat() * event.getDamage() * 2.0D), this);

            if (!damagesource.ignoresArmor()) {
                float armorDamage = (float) (event.getDamage() + event.getDamage(EntityDamageEvent.DamageModifier.BLOCKING) + event.getDamage(EntityDamageEvent.DamageModifier.HARD_HAT));
                damageArmor(armorDamage);
            }

            absorptionModifier = (float) -event.getDamage(EntityDamageEvent.DamageModifier.ABSORPTION);
            setAbsorptionHearts(Math.max(getAbsorptionHearts() - absorptionModifier, 0.0F));

            if (f != 0.0F) {
                if (human) {
                    ((EntityHuman) this).applyExhaustion(damagesource.getExhaustionCost());
                    if (f < 3.4028235E37F) {
                        ((EntityHuman) this).a(StatisticList.x, Math.round(f * 10.0F));
                    }
                }
                float f2 = getHealth();
                setHealth(f2 - f);
                bs().a(damagesource, f2, f);
                if (human)
                    return true;
                setAbsorptionHearts(getAbsorptionHearts() - f);
            }

            return true;
        }
        return false;
    }

    public CombatTracker bs() {
        return this.combatTracker;
    }

    public EntityLiving bt() {
        return (this.combatTracker.c() != null ? this.combatTracker.c()
                : (this.killer != null ? this.killer : (this.lastDamager != null ? this.lastDamager : null)));
    }

    public final float getMaxHealth() {
        return (float) this.getAttributeInstance(GenericAttributes.maxHealth).getValue();
    }

    public final int bv() {
        return datawatcher.getByte(9);
    }

    public final void o(int i) {
        datawatcher.watch(9, AzuriteConfig.disableStuckArrows.getValue() ? 0 : (byte) i);
    }

    private int n() {
        return this.hasEffect(MobEffectList.FASTER_DIG)
                ? 6 - (1 + getEffect(MobEffectList.FASTER_DIG).getAmplifier())
                : (hasEffect(MobEffectList.SLOWER_DIG)
                ? 6 + (1 + getEffect(MobEffectList.SLOWER_DIG).getAmplifier()) * 2
                : 6);
    }

    public void bw() {
        if (!ar || as >= n() / 2 || as < 0) {
            as = -1;
            ar = true;
            if (world instanceof WorldServer) {
                // Azurite - Queue arm animations
                EntityTrackerEntry entry = ((WorldServer) world).getTracker().trackedEntities.get(getId());

                if (entry != null) {
                    entry.queueBroadcastTracked(new PacketPlayOutAnimation(this, 0), 3);
                }
            }
        }
    }

    // Beanes - Don't care about the client code.
    public void justSwing() {
        EntityTrackerEntry entry = ((WorldServer) world).getTracker().trackedEntities.get(getId());

        if (entry != null) {
            entry.queueBroadcastTracked(new PacketPlayOutAnimation(this, 0), 3);
        }
    }

    protected void O() {
        damageEntity(DamageSource.OUT_OF_WORLD, 4.0F);
    }

    protected void bx() {
        int i = this.n();

        if (this.ar) {
            ++this.as;
            if (this.as >= i) {
                this.as = 0;
                this.ar = false;
            }
        } else {
            this.as = 0;
        }

        this.az = (float) this.as / (float) i;
    }

    public AttributeInstance getAttributeInstance(IAttribute iattribute) {
        return this.getAttributeMap().a(iattribute);
    }

    public AttributeMapBase getAttributeMap() {
        if (this.c == null) {
            this.c = new AttributeMapServer();
        }

        return this.c;
    }

    public EnumMonsterType getMonsterType() {
        return EnumMonsterType.UNDEFINED;
    }

    public abstract ItemStack bA();

    public abstract ItemStack getEquipment(int i);

    public abstract void setEquipment(int i, ItemStack itemstack);

    public void setSprinting(boolean flag) {
        super.setSprinting(flag);
        AttributeInstance attributeinstance = this.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED);

        // Beanes - only remove sprint modifier when it is present
        if (!flag && attributeinstance.a(EntityLiving.a) != null) {
            attributeinstance.c(EntityLiving.b);
        }

        // Beanes - only add sprint modifier when it is not present
        if (flag && attributeinstance.a(EntityLiving.a) == null) {
            attributeinstance.b(EntityLiving.b);
        }

    }

    public abstract ItemStack[] getEquipment();

    protected float bB() {
        return 1.0F;
    }

    protected float bC() {
        return this.isBaby() ? (random.nextFloat() - random.nextFloat()) * 0.2F + 1.5F
                : (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F;
    }

    protected boolean bD() {
        return this.getHealth() <= 0.0F;
    }

    public void q(Entity entity) {
        double d0 = entity.locX;
        double d1 = entity.boundingBox.b + (double) entity.length;
        double d2 = entity.locZ;
        byte b0 = 1;

        for (int i = -b0; i <= b0; ++i) {
            for (int j = -b0; j < b0; ++j) {
                if (i != 0 || j != 0) {
                    int k = (int) (this.locX + (double) i);
                    int l = (int) (this.locZ + (double) j);
                    AxisAlignedBB axisalignedbb = this.boundingBox.c(i, 1.0D, j);

                    if (this.world.a(axisalignedbb).isEmpty()) {
                        if (World.a(this.world, k, (int) this.locY, l)) {
                            this.enderTeleportTo(this.locX + (double) i, this.locY + 1.0D, this.locZ + (double) j);
                            return;
                        }

                        if (World.a(this.world, k, (int) this.locY - 1, l) || this.world.getType(k, (int) this.locY - 1, l).getBlock().getMaterial() == Material.WATER) {
                            d0 = this.locX + (double) i;
                            d1 = this.locY + 1.0D;
                            d2 = this.locZ + (double) j;
                        }
                    }
                }
            }
        }

        this.enderTeleportTo(d0, d1, d2);
    }

    protected float bE() {
        return 0.42F;
    }

    protected void bF() {
        this.motY = this.bE();
        if (this.hasEffect(MobEffectList.JUMP)) {
            this.motY += (this.getEffect(MobEffectList.JUMP).getAmplifier() + 1) * 0.1F;
        }

        if (this.isSprinting()) {
            float f = this.yaw * 0.017453292F;

            this.motX -= MathHelper.sin(f) * 0.2;
            this.motZ += MathHelper.cos(f) * 0.2;
        }

        this.ai = true;
    }

    protected void bG() {
        this.motY += 0.03999999910593033D;
    }

    protected void bH() {
        this.motY += 0.03999999910593033D;
    }

    public void g(float f, float f1) {
        double d0;
        float f2;

        if (this.bM()) {
            float f3;
            float f4;
            if (this.V() && (!(this instanceof EntityHuman) || !((EntityHuman) this).abilities.isFlying)) {
                d0 = this.locY;
                f3 = 0.8F;
                f4 = 0.02F;
                f2 = (float) EnchantmentManager.b(this);
                if (f2 > 3.0F) {
                    f2 = 3.0F;
                }

                if (!this.onGround) {
                    f2 *= 0.5F;
                }

                if (f2 > 0.0F) {
                    f3 += (0.54600006F - f3) * f2 / 3.0F;
                    f4 += (this.bI() - f4) * f2 / 3.0F;
                }

                this.a(f, f1, f4);
                this.move(this.motX, this.motY, this.motZ);
                this.motX *= f3;
                this.motY *= 0.800000011920929D;
                this.motZ *= f3;
                this.motY -= 0.02D;
                if (this.positionChanged && this.c(this.motX, this.motY + 0.6000000238418579D - this.locY + d0, this.motZ)) {
                    this.motY = 0.30000001192092896D;
                }
            } else if (this.ab() && (!(this instanceof EntityHuman) || !((EntityHuman) this).abilities.isFlying)) {
                d0 = this.locY;
                this.a(f, f1, 0.02F);
                this.move(this.motX, this.motY, this.motZ);
                this.motX *= 0.5D;
                this.motY *= 0.5D;
                this.motZ *= 0.5D;
                this.motY -= 0.02D;
                if (this.positionChanged && this.c(this.motX, this.motY + 0.6000000238418579D - this.locY + d0, this.motZ)) {
                    this.motY = 0.30000001192092896D;
                }
            } else {
                float f5 = 0.91F;

                if (this.onGround) {
                    f5 = this.world.getType(MathHelper.floor(this.locX), MathHelper.floor(this.boundingBox.b) - 1, MathHelper.floor(this.locZ)).getBlock().frictionFactor * 0.91F;
                }

                float f6 = 0.16277136F / (f5 * f5 * f5);

                if (this.onGround) {
                    f3 = this.bI() * f6;
                } else {
                    f3 = this.aM;
                }

                this.a(f, f1, f3);
                f5 = 0.91F;
                if (this.onGround) {
                    f5 = this.world.getType(MathHelper.floor(this.locX), MathHelper.floor(this.boundingBox.b) - 1, MathHelper.floor(this.locZ)).getBlock().frictionFactor * 0.91F;
                }

                if (this.k_()) {
                    f4 = 0.15F;
                    this.motX = MathHelper.a(this.motX, -f4, f4);
                    this.motZ = MathHelper.a(this.motZ, -f4, f4);
                    this.fallDistance = 0.0F;
                    if (this.motY < -0.15D) {
                        this.motY = -0.15D;
                    }
                    if (isSneaking() && this instanceof EntityHuman && this.motY < 0.0D) {
                        this.motY = 0.0D;
                    }
                }

                move(this.motX, this.motY, this.motZ);
                if (this.positionChanged && this.k_()) {
                    this.motY = 0.2D;
                }

                this.motY -= 0.08D;

                this.motY *= 0.9800000190734863D;
                this.motX *= f5;
                this.motZ *= f5;
            }
        }
        this.aA = this.aB;
        d0 = this.locX - this.lastX;
        double d1 = this.locZ - this.lastZ;

        f2 = MathHelper.sqrt(d0 * d0 + d1 * d1) * 4.0F;
        if (f2 > 1.0F) {
            f2 = 1.0F;
        }

        this.aB += (f2 - this.aB) * 0.4F;
        this.aC += this.aB;
    }

    public float bI() {
        return this.bm;
    }

    public void k(float f) {
        this.bm = f;
    }

    public boolean r(Entity entity) {
        this.p(entity);
        return false;
    }

    public boolean isSleeping() {
        return false;
    }

    public void t_() {
        super.t_();
        int i = this.bv();

        if (i > 0) {
            if (this.at <= 0) {
                this.at = 20 * (30 - i);
            }

            --this.at;
            if (this.at <= 0) {
                this.o(i - 1);
            }
        }

        // Beanes - check for hand attributes
        if (this instanceof EntityPlayer) {
            ((EntityPlayer) this).checkHandAttributes();
        }

        for (int j = 0; j < 5; ++j) {
            ItemStack previousItem = h[j];
            ItemStack currentItem = getEquipment(j);

            // Beanes - dont check durability to update item
            if (!ItemStack.matchesWithoutDurability(currentItem, previousItem)) { // Spigot
                // Beanes - don't update attributes for player hand here
                if (j != 0 || !(this instanceof EntityPlayer)) {
                    if (previousItem != null) {
                        this.c.a(previousItem.B());
                    }

                    if (currentItem != null) {
                        this.c.b(currentItem.B());
                    }
                }

                this.h[j] = currentItem == null ? null : currentItem.cloneItemStack();
                ((WorldServer) this.world).getTracker().a(this, new PacketPlayOutEntityEquipment(getId(), j, currentItem, AzuriteConfig.obfuscateEntityEquipment.getValue()));

                // Beanes - item use desync fix (pvpgym updated ver)
                if (currentItem != null && this instanceof EntityHuman && j == 0 && ((EntityHuman) this).bS() && !sentFakeMetadata) {
                    this.resolveDesync();
                }
            }
        }

        if (ticksLived % 20 == 0) {
            bs().g();
        }

        this.m();
        double d0 = this.locX - this.lastX;
        double d1 = this.locZ - this.lastZ;
        float f = (float) (d0 * d0 + d1 * d1);
        float f1 = this.aI;
        float f2 = 0.0F;

        this.aR = this.aS;
        float f3 = 0.0F;

        if (f > 0.0025000002F) {
            f3 = 1.0F;
            f2 = (float) Math.sqrt(f) * 3.0F;
            // CraftBukkit - Math -> TrigMath
            f1 = (float) org.bukkit.craftbukkit.TrigMath.atan2(d1, d0) * 180.0F / 3.1415927F - 90.0F;
        }

        if (this.az > 0.0F) {
            f1 = this.yaw;
        }

        if (!this.onGround) {
            f3 = 0.0F;
        }

        this.aS += (f3 - this.aS) * 0.3F;

        f2 = this.h(f1, f2);

        while (this.yaw - this.lastYaw < -180.0F) {
            this.lastYaw -= 360.0F;
        }

        while (this.yaw - this.lastYaw >= 180.0F) {
            this.lastYaw += 360.0F;
        }

        while (this.aI - this.aJ < -180.0F) {
            this.aJ -= 360.0F;
        }

        while (this.aI - this.aJ >= 180.0F) {
            this.aJ += 360.0F;
        }

        while (this.pitch - this.lastPitch < -180.0F) {
            this.lastPitch -= 360.0F;
        }

        while (this.pitch - this.lastPitch >= 180.0F) {
            this.lastPitch += 360.0F;
        }

        while (this.aK - this.aL < -180.0F) {
            this.aL -= 360.0F;
        }

        while (this.aK - this.aL >= 180.0F) {
            this.aL += 360.0F;
        }

        this.aT += f2;
    }

    protected float h(float f, float f1) {
        float f2 = MathHelper.g(f - this.aI);

        this.aI += f2 * 0.3F;
        float f3 = MathHelper.g(this.yaw - this.aI);
        boolean flag = f3 < -90.0F || f3 >= 90.0F;

        if (f3 < -75.0F) {
            f3 = -75.0F;
        }

        if (f3 >= 75.0F) {
            f3 = 75.0F;
        }

        this.aI = this.yaw - f3;
        if (f3 * f3 > 2500.0F) {
            this.aI += f3 * 0.2F;
        }

        if (flag) {
            f1 *= -1.0F;
        }

        return f1;
    }

    public void m() {
        if (this.bn > 0) {
            --this.bn;
        }

        if (this.bc > 0) {
            double d0 = this.locX + (this.bd - this.locX) / this.bc;
            double d1 = this.locY + (this.be - this.locY) / this.bc;
            double d2 = this.locZ + (this.bf - this.locZ) / this.bc;
            double d3 = MathHelper.g(this.bg - this.yaw);

            this.yaw = (float) (this.yaw + d3 / this.bc);
            this.pitch = (float) (this.pitch + (this.bh - this.pitch) / this.bc);
            --this.bc;
            this.setPosition(d0, d1, d2);
            this.setYawPitch(this.yaw, this.pitch);
        } else if (!this.bM()) {
            this.motX *= 0.98D;
            this.motY *= 0.98D;
            this.motZ *= 0.98D;
        }

        if (Math.abs(this.motX) < 0.005D) {
            this.motX = 0.0D;
        }

        if (Math.abs(this.motY) < 0.005D) {
            this.motY = 0.0D;
        }

        if (Math.abs(this.motZ) < 0.005D) {
            this.motZ = 0.0D;
        }

        if (this.bD()) {
            this.aY = false;
            this.aZ = 0.0F;
            this.ba = 0.0F;
            this.bb = 0.0F;
        } else if (this.bM()) {
            this.doTick();
        }

        if (this.aY) {
            if (this.V()) {
                this.bG();
            } else if (this.ab()) {
                this.bH();
            } else if (this.onGround && this.bn == 0) {
                this.bF();
                this.bn = 10;
            }
        } else {
            this.bn = 0;
        }

        this.aZ *= 0.98F;
        this.ba *= 0.98F;
        this.bb *= 0.9F;
        this.g(this.aZ, this.ba);

        // Azurite - Remove vortex breaking entity collisions completely.
        if (AzuriteConfig.entityCollisions.getValue() && ticksLived % AzuriteConfig.entityCollisionsDelay.getValue() == 0) { // Vortex - optimized collisions
            this.bL();
        }
    }

    protected void doTick() {
    }

    protected void bL() {
        List<Entity> list = this.world.a(this, this.boundingBox.grow(0.20000000298023224D, 0.0D, 0.20000000298023224D), Predicates.and(IEntitySelector.d, Entity::ae));

        if (this.ad() && !list.isEmpty()) { // Spigot: Add this.ad() condition
            numCollisions -= world.spigotConfig.maxCollisionsPerEntity; // Spigot

            for (Entity value : list) {
                if (numCollisions > world.spigotConfig.maxCollisionsPerEntity) {
                    break;
                } // Spigot

                // TODO better check now?
                // CraftBukkit start - Only handle mob (non-player) collisions every other tick
                if (value instanceof EntityLiving && !(this instanceof EntityPlayer) && this.ticksLived % 2 == 0) {
                    continue;
                }
                // CraftBukkit end

                value.numCollisions++; // Spigot
                numCollisions++; // Spigot
                this.s(value);
            }
            numCollisions = 0; // Spigot
        }
    }

    protected void s(Entity entity) {
        entity.collide(this);
    }

    public void mount(Entity entity) {
        if (this.vehicle != null && entity == null) {
            // CraftBukkit start
            Entity originalVehicle = this.vehicle;
            if ((this.bukkitEntity instanceof LivingEntity) && (this.vehicle.getBukkitEntity() instanceof Vehicle)) {
                VehicleExitEvent event = new VehicleExitEvent((Vehicle) this.vehicle.getBukkitEntity(),
                        (LivingEntity) this.bukkitEntity);
                getBukkitEntity().getServer().getPluginManager().callEvent(event);

                if (event.isCancelled() || vehicle != originalVehicle) {
                    return;
                }
            }
            // CraftBukkit end
            // PaperSpigot start - make dismountEvent cancellable
            EntityDismountEvent dismountEvent = new EntityDismountEvent(this.getBukkitEntity(),
                    this.vehicle.getBukkitEntity()); // Spigot
            Bukkit.getPluginManager().callEvent(dismountEvent);
            if (dismountEvent.isCancelled())
                return;
            // PaperSpigot end

            this.q(this.vehicle);

            if (this.vehicle != null) {
                this.vehicle.passenger = null;
            }

            this.vehicle = null;
        } else {
            super.mount(entity);
        }
    }

    public void ak() {
        super.ak();
        this.aR = this.aS;
        this.aS = 0.0F;
        this.fallDistance = 0.0F;
    }

    public void i(boolean flag) {
        this.aY = flag;
    }

    public void receive(Entity entity, int i) {
        if (!entity.dead) {
            EntityTracker entitytracker = ((WorldServer) this.world).getTracker();

            if (EntityCollectEvent.getHandlerList().getRegisteredListeners().length > 0) {
                new EntityCollectEvent(entity.getBukkitEntity(), (LivingEntity) this.getBukkitEntity()).callEvent();
            }

            if (entity instanceof EntityItem) {
                entitytracker.a(entity, new PacketPlayOutCollect(entity.getId(), this.getId()));
            } else if (entity instanceof EntityArrow) {
                entitytracker.a(entity, new PacketPlayOutCollect(entity.getId(), this.getId()));
            } else if (entity instanceof EntityExperienceOrb) {
                entitytracker.a(entity, new PacketPlayOutCollect(entity.getId(), this.getId()));
            }
        }

    }

    public boolean hasLineOfSight(Entity entity) {
        return this.world.rayTrace(new Vec3D(this.locX, this.locY + (double) this.getHeadHeight(), this.locZ),
                new Vec3D(entity.locX, entity.locY + (double) entity.getHeadHeight(), entity.locZ)) == null;
    }

    public Vec3D ap() {
        return this.d(1.0F);
    }

    public Vec3D d(float f) {
        if (f == 1.0F) {
            return this.f(this.pitch, this.aK);
        } else {
            float f1 = this.lastPitch + (this.pitch - this.lastPitch) * f;
            float f2 = this.aL + (this.aK - this.aL) * f;

            return this.f(f1, f2);
        }
    }

    public boolean bM() {
        return true;
    }

    public boolean ad() {
        return !this.dead;
    }

    public boolean ae() {
        return !this.dead;
    }

    protected void ac() {
        this.velocityChanged = random.nextDouble() >= this.getAttributeInstance(GenericAttributes.c).getValue();
    }

    public float getHeadRotation() {
        return this.aK;
    }

    public void f(float f) {
        this.aK = f;
    }

    public void g(float f) {
        this.aI = f;
    }

    public float getAbsorptionHearts() {
        return this.bo;
    }

    public void setAbsorptionHearts(float f) {
        if (f < 0.0F) {
            f = 0.0F;
        }

        this.bo = f;
    }

    public ScoreboardTeamBase getScoreboardTeam() {
        return this.world.getScoreboard().getPlayerTeam(FastUUID.toString(this.getUniqueID()));
    }

    public boolean c(EntityLiving entityliving) {
        return this.a(entityliving.getScoreboardTeam());
    }

    public boolean a(ScoreboardTeamBase scoreboardteambase) {
        ScoreboardTeamBase team = getScoreboardTeam();
        return team != null && team.isAlly(scoreboardteambase);
    }

    public void enterCombat() {
    }

    public void exitCombat() {
    }

    protected void bP() {
        this.updateEffects = true;
    }

    // Beanes - item desync resolve (updated ver by pvpgym)
    private boolean sentFakeMetadata;

    private void resolveDesync() {
        DataWatcher.WatchableObject object = this.datawatcher.cloneById(0);
        List<DataWatcher.WatchableObject> list = new java.util.ArrayList<>();
        list.add(object);

        // Disable bit 4
        byte current = this.datawatcher.getByte(0);
        object.a(Byte.valueOf((byte) (current & ~(1 << 4))));

        // Only send to watchers not self
        PacketPlayOutEntityMetadata packet = new PacketPlayOutEntityMetadata(this.getId(), list);
        ((WorldServer) this.world).getTracker().a(this, packet);
        sentFakeMetadata = true;

        Bukkit.getScheduler().runTaskLater(Azurite.getPluginInstance(), () -> {
            byte latest = this.datawatcher.getByte(0);
            object.a(Byte.valueOf(latest)); // Set bit 4 on latest value
            ((WorldServer) this.world).getTracker().a(this, packet);
            sentFakeMetadata = false;
        }, 3L);
    }
}
