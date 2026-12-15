package net.minecraft.server;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.knockback.Knockback;
import dev.azurite.spigot.knockback.KnockbackType;
import dev.azurite.spigot.knockback.types.AdvancedKnockback;
import dev.azurite.spigot.knockback.types.ConstantKnockback;
import dev.azurite.spigot.knockback.types.SimpleKnockback;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.entity.CraftItem;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.inventory.EquipmentSetEvent;
import org.bukkit.event.player.*;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public abstract class EntityHuman extends EntityLiving {

    public PlayerInventory inventory = new PlayerInventory(this);
    private InventoryEnderChest enderChest = new InventoryEnderChest();
    public Container defaultContainer;
    public Container activeContainer;
    protected FoodMetaData foodData = new FoodMetaData(this); // CraftBukkit - add "this" to constructor
    protected int bm;
    public float bn;
    public float bo;
    public int bp;
    public double bq;
    public double br;
    public double bs;
    public double bt;
    public double bu;
    public double bv;
    public boolean sleeping;
    public BlockPosition bx;
    public int sleepTicks;
    public float by;
    public float bz;
    private BlockPosition c;
    private boolean d;
    private BlockPosition e;
    public PlayerAbilities abilities = new PlayerAbilities();
    public int expLevel;
    public int expTotal;
    public float exp;
    private int f;
    public ItemStack g;
    private int h;
    protected float bE = 0.1F;
    protected float bF = 0.02F;
    private int i;
    private final GameProfile bH;
    private boolean bI = false;
    public EntityFishingHook hookedFish;
    public boolean affectsSpawning = true; // PaperSpigot
    // CraftBukkit start
    public boolean fauxSleeping;
    public String spawnWorld = "";
    public int oldLevel = -1;
    public boolean shouldDealSprintKnockback = false;
    public boolean shouldDealSprintKnockbackForConstantKnockback = false; // Beanes - constant kb more accurate
    public int ticksDown;

    public EntityHuman(World world, GameProfile gameprofile) {
        super(world);
        uniqueID = a(gameprofile);
        bH = gameprofile;
        defaultContainer = new ContainerPlayer(inventory, true, this);
        activeContainer = defaultContainer;

        BlockPosition blockposition = world.getSpawn();
        setPositionRotation(blockposition.getX() + 0.5D, blockposition.getY() + 1, blockposition.getZ() + 0.5D, 0.0F, 0.0F);

        aV = 180.0F;
        maxFireTicks = 20;
    }
    // CraftBukkit end

    // PaperSpigot start - SPIGOT-1387: Resolve bed issues on unloaded chunks
    public static BlockPosition getBed(World world, BlockPosition blockposition, boolean flag) {
        boolean before = ((WorldServer) world).chunkProviderServer.forceChunkLoad;
        ((WorldServer) world).chunkProviderServer.forceChunkLoad = true;
        final BlockPosition result = getBed0(world, blockposition, flag);
        ((WorldServer) world).chunkProviderServer.forceChunkLoad = before;
        return result;
    }

    private static BlockPosition getBed0(World world, BlockPosition blockposition, boolean flag) {
        // PaperSpigot end
        ((ChunkProviderServer) world.chunkProvider).getChunkAt(blockposition.getX() >> 4, blockposition.getZ() >> 4); // CraftBukkit
        Block block = world.getType(blockposition).getBlock();

        if (block != Blocks.BED) {
            if (!flag) {
                return null;
            } else {
                return block.g() && world.getType(blockposition.getX(), blockposition.getY() + 1, blockposition.getZ()).getBlock().g() ? blockposition : null;
            }
        } else {
            return BlockBed.a(world, blockposition, 0);
        }
    }

    public static UUID a(GameProfile gameprofile) {
        UUID uuid = gameprofile.getId();

        if (uuid == null) {
            uuid = b(gameprofile.getName());
        }

        return uuid;
    }

    public static UUID b(String s) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + s).getBytes(Charsets.UTF_8));
    }

    @Override
    public EntityTrackerEntry getEntry(int i, int j, boolean flag) {
        return new EntityTrackerPlayerEntry(this, i, j, flag);
    }

    @Override
    public CraftHumanEntity getBukkitEntity() {
        return (CraftHumanEntity) super.getBukkitEntity();
    }

    protected void initAttributes() {
        super.initAttributes();
        this.getAttributeMap().b(GenericAttributes.ATTACK_DAMAGE).setValue(1.0D);
        this.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0.10000000149011612D);
    }

    protected void h() {
        super.h();
        this.datawatcher.a(16, (byte) 0);
        this.datawatcher.a(17, 0.0F);
        this.datawatcher.a(18, 0);
        this.datawatcher.a(10, (byte) 0);
    }

    public boolean bS() {
        return this.g != null;
    }

    public void bU() {
        if (g != null) {
            g.b(this.world, this, this.h);
        }

        bV();
    }

    public void bV() {
        g = null; //usingItem
        h = 0; //left using ticks
        f(false);
    }

    public boolean isBlocking() {
        return this.bS() && this.g.getItem().e(this.g) == EnumAnimation.BLOCK;
    }

    public boolean isAnimating() {
        return this.bS() && this.g.getItem().e(this.g) != EnumAnimation.NONE;
    }

    public boolean isEating() {
        return this.bS() && this.g.getItem().e(this.g) == EnumAnimation.EAT;
    }

    // Beanes - add bow check
    public boolean isBowing() {
        return this.bS() && this.g.getItem().e(this.g) == EnumAnimation.BOW;
    }

    public void t_() {
        noclip = isSpectator();
        if (isSpectator()) {
            this.onGround = false;
        }

        if (g != null) {
            ItemStack itemstack = inventory.getItemInHand();

            if (itemstack == g) {
                if (h <= 25 && h % 4 == 0) {
                    b(itemstack, 5); // sendParticles
                }

                if (--h == 0) { // finish
                    s();
                }
            } else {
                bV(); // cleanup
            }
        }

        if (this.bp > 0) {
            --this.bp;
        }

        if (this.isSleeping()) {
            if (++this.sleepTicks > 100) {
                this.sleepTicks = 100;
            }
            if (!this.p()) {
                this.a(true, true, false);
            } else if (this.world.w()) {
                this.a(false, true, true);
            }
        } else if (this.sleepTicks > 0) {
            if (++sleepTicks >= 110) {
                this.sleepTicks = 0;
            }
        }

        super.t_();
        if (this.activeContainer != null && !this.activeContainer.a(this)) {
            this.closeInventory();
            this.activeContainer = this.defaultContainer;
        }

        if (this.isBurning() && this.abilities.isInvulnerable) {
            this.extinguish();
        }

        this.bq = this.bt;
        this.br = this.bu;
        this.bs = this.bv;
        double d0 = this.locX - this.bt;
        double d1 = this.locY - this.bu;
        double d2 = this.locZ - this.bv;
        if (d0 > 10.0) {
            this.bq = this.bt = this.locX;
        }

        if (d2 > 10.0) {
            this.bs = this.bv = this.locZ;
        }

        if (d1 > 10.0) {
            this.br = this.bu = this.locY;
        }

        if (d0 < -10.0) {
            this.bq = this.bt = this.locX;
        }

        if (d2 < -10.0) {
            this.bs = this.bv = this.locZ;
        }

        if (d1 < -10.0) {
            this.br = this.bu = this.locY;
        }

        this.bt += d0 * 0.25D;
        this.bv += d2 * 0.25D;
        this.bu += d1 * 0.25D;
        if (this.vehicle == null) {
            this.e = null;
        }

        foodData.a(this);
        this.b(StatisticList.g);
        if (this.isAlive()) {
            this.b(StatisticList.h);
        }

        double d4 = MathHelper.a(this.locX, -2.9999999E7D, 2.9999999E7D);
        double d5 = MathHelper.a(this.locZ, -2.9999999E7D, 2.9999999E7D);
        if (d4 != this.locX || d5 != this.locZ)
            setPosition(d4, this.locY, d5);
    }

    public int L() {
        return this.abilities.isInvulnerable ? 0 : 80;
    }

    protected String P() {
        return "game.player.swim";
    }

    protected String aa() {
        return "game.player.swim.splash";
    }

    @Override
    public void collide(Entity entity) {
        // Beanes - toggleable collisions movement for players
        if (AzuriteConfig.playerCollisions.getValue()) {
            super.collide(entity);
        }
    }

    public int aq() {
        return 10;
    }

    public void makeSound(String s, float f, float f1) {
        this.world.a(this, s, f, f1);
    }

    protected void b(ItemStack itemstack, int i) {
        switch (itemstack.m()) { // Vortex - use switch case
            case DRINK: {
                makeSound("random.drink", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
                break;
            }
            case EAT: {
                for (int j = 0; j < i; ++j) {
                    Vec3D vec3d = new Vec3D((random.nextFloat() - 0.5D) * 0.1D, Math.random() * 0.1D + 0.1D, 0.0D);

                    vec3d = vec3d.a(-this.pitch * 3.1415927F / 180.0F);
                    vec3d = vec3d.b(-this.yaw * 3.1415927F / 180.0F);
                    double d0 = (-random.nextFloat()) * 0.6D - 0.3D;
                    Vec3D vec3d1 = new Vec3D((random.nextFloat() - 0.5D) * 0.3D, d0, 0.6D);

                    vec3d1 = vec3d1.a(-this.pitch * 3.1415927F / 180.0F);
                    vec3d1 = vec3d1.b(-this.yaw * 3.1415927F / 180.0F);
                    vec3d1 = vec3d1.add(this.locX, this.locY + this.getHeadHeight(), this.locZ);
                    if (itemstack.usesData()) {
                        world.addParticle(EnumParticle.ITEM_CRACK, vec3d1.a, vec3d1.b, vec3d1.c, vec3d.a, vec3d.b + 0.05D, vec3d.c, Item.getId(itemstack.getItem()), itemstack.getData());
                    } else {
                        world.addParticle(EnumParticle.ITEM_CRACK, vec3d1.a, vec3d1.b, vec3d1.c, vec3d.a, vec3d.b + 0.05D, vec3d.c, Item.getId(itemstack.getItem()));
                    }
                }

                this.makeSound("random.eat", 0.5F + 0.5F * random.nextInt(2), (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
                break;
            }
            default:
                break;
        }
    }

    // Beanes - don't send finish using as we replace the item anyways instantly
    protected boolean cancelFinishPacket() {
        return this.g != null && this.g.getItem() instanceof ItemPotion && !this.abilities.canInstantlyBuild;
    }

    protected void s() {
        if (this.g != null) {
            this.b(this.g, 16);
            int i = this.g.count;

            // CraftBukkit start - fire PlayerItemConsumeEvent
            org.bukkit.inventory.ItemStack craftItem = CraftItemStack.asBukkitCopy(this.g);
            PlayerItemConsumeEvent event = new PlayerItemConsumeEvent((Player) this.getBukkitEntity(), craftItem);
            world.getServer().getPluginManager().callEvent(event);

            if (event.isCancelled()) {
                // Update client
                EntityPlayer pl = (EntityPlayer) this;
                pl.playerConnection.sendPacket(new PacketPlayOutSetSlot((byte) 0,
                        activeContainer.getSlot(this.inventory, this.inventory.itemInHandIndex).index,
                        this.g));
                // Spigot Start
                pl.getBukkitEntity().updateInventory();
                pl.getBukkitEntity().updateScaledHealth();
                // Spigot End
                return;
            }

            // Plugin modified the item, process it but don't remove it
            if (!craftItem.equals(event.getItem())) {
                CraftItemStack.asNMSCopy(event.getItem()).b(this.world, this);

                // Update client
                sendPacket(new PacketPlayOutSetSlot((byte) 0, activeContainer.getSlot(this.inventory, this.inventory.itemInHandIndex).index, this.g));
                return;
            }
            // CraftBukkit end

            ItemStack itemstack = this.g.b(this.world, this);

            if ((itemstack != this.g) || ((itemstack != null) && (itemstack.count != i))) {
                this.inventory.items[this.inventory.itemInHandIndex] = itemstack;
                if (itemstack.count == 0) {
                    this.inventory.items[this.inventory.itemInHandIndex] = null;
                }
            }

            this.bV();
        }

    }

    protected boolean bD() {
        return this.getHealth() <= 0.0F || this.isSleeping();
    }

    public void closeInventory() {
        this.activeContainer = this.defaultContainer;
    }

    public void ak() {
        if (this.isSneaking()) {
            this.mount(null);
            this.setSneaking(false);
        } else {
            double d0 = this.locX;
            double d1 = this.locY;
            double d2 = this.locZ;
            float f = this.yaw;
            float f1 = this.pitch;

            super.ak();
            this.bn = this.bo;
            this.bo = 0.0F;
            this.l(this.locX - d0, this.locY - d1, this.locZ - d2);
            if (this.vehicle instanceof EntityPig) {
                this.pitch = f1;
                this.yaw = f;
                this.aI = ((EntityPig) this.vehicle).aI;
            }

        }
    }

    protected void doTick() {
        super.doTick();
        this.bx();
        this.aK = this.yaw;
    }

    public void m() {
        if (this.bm > 0) {
            --this.bm;
        }

        if (this.world.getDifficulty() == EnumDifficulty.PEACEFUL && this.world.getGameRules().getBoolean("naturalRegeneration")) {
            if (this.getHealth() < this.getMaxHealth() && this.ticksLived % 20 == 0) {
                // CraftBukkit - added regain reason of "REGEN" for filtering purposes.
                this.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN);
            }

            if (this.foodData.c() && this.ticksLived % 10 == 0) {
                this.foodData.a(this.foodData.getFoodLevel() + 1);
            }
        }

        this.inventory.k();
        this.bn = this.bo;
        super.m();
        AttributeInstance attributeinstance = this.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED);

        attributeinstance.setValue(this.abilities.b());
        this.aM = this.bF;
        if (this.isSprinting()) {
            this.aM = (float) (this.aM + this.bF * 0.3D);
        }

        this.k((float) attributeinstance.getValue());
        float f = MathHelper.sqrt(this.motX * this.motX + this.motZ * this.motZ);
        float f1 = (float) (org.bukkit.craftbukkit.TrigMath.atan(-this.motY * 0.20000000298023224D) * 15.0D); // CraftBukkit

        if (f > 0.1F) {
            f = 0.1F;
        }

        if (!this.onGround || this.getHealth() <= 0.0F) {
            f = 0.0F;
        }

        if (this.onGround || this.getHealth() <= 0.0F) {
            f1 = 0.0F;
        }

        this.bo += (f - this.bo) * 0.4F;
        this.aF += (f1 - this.aF) * 0.8F;
        if (getHealth() > 0.0F && !isSpectator() && ae()) { // Vortex
            AxisAlignedBB axisalignedbb;

            if (vehicle != null && !vehicle.dead) {
                axisalignedbb = boundingBox.a(vehicle.boundingBox).grow(1.0D, 0.0D, 1.0D);
            } else {
                axisalignedbb = boundingBox.grow(1.0D, 0.5D, 1.0D);
            }

            for (Entity entity : world.getEntities(this, axisalignedbb)) {
                if (!entity.dead) {
                    d(entity);
                }
            }
        }

    }

    private void d(Entity entity) {
        entity.d(this);
    }

    public int getScore() {
        return this.datawatcher.getInt(18);
    }

    public void setScore(int i) {
        this.datawatcher.watch(18, i);
    }

    public void addScore(int i) {
        this.datawatcher.watch(18, getScore() + i);
    }

    public void die(DamageSource damagesource) {
        super.die(damagesource);
        setSize(0.2F, 0.2F);
        setPosition(locX, locY, locZ);
        motY = 0.10000000149011612D;

        if (!world.getGameRules().getBoolean("keepInventory")) {
            inventory.n();
        }

        motX = (-MathHelper.cos((aw + yaw) * 3.1415927F / 180.0F) * 0.1F);
        motZ = (-MathHelper.sin((aw + yaw) * 3.1415927F / 180.0F) * 0.1F);

        this.b(StatisticList.y);
        this.a(StatisticList.h);
    }

    protected String bo() {
        return "game.player.hurt";
    }

    protected String bp() {
        return "game.player.die";
    }

    public void b(Entity entity, int i) {
        this.addScore(i);
        // CraftBukkit - Get our scores instead
        Collection<ScoreboardScore> collection = this.world.getServer().getScoreboardManager()
                .getScoreboardScores(IScoreboardCriteria.f, this.getName(), new java.util.ArrayList<>());

        if (entity instanceof EntityHuman) {
            b(StatisticList.B);
            // CraftBukkit - Get our scores instead
            this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.e, this.getName(),
                    collection);
            collection.addAll(this.e(entity));
        } else {
            b(StatisticList.z);
        }

        for (ScoreboardScore scoreboardScore : collection) {
            scoreboardScore.incrementScore();
        }

    }

    private Collection e(Entity entity) {
        ScoreboardTeam scoreboardteam = this.getScoreboard().getPlayerTeam(this.getName());

        if (scoreboardteam != null) {
            int i = scoreboardteam.l().b();

            if (i >= 0 && i < IScoreboardCriteria.i.length) {

                for (ScoreboardObjective scoreboardobjective : this.getScoreboard().getObjectivesForCriteria(IScoreboardCriteria.i[i])) {
                    ScoreboardScore scoreboardscore = this.getScoreboard().getPlayerScoreForObjective(entity.getName(),
                            scoreboardobjective);

                    scoreboardscore.incrementScore();
                }
            }
        }

        ScoreboardTeam scoreboardteam1 = this.getScoreboard().getPlayerTeam(entity.getName());

        if (scoreboardteam1 != null) {
            int j = scoreboardteam1.l().b();

            if (j >= 0 && j < IScoreboardCriteria.h.length) {
                return this.getScoreboard().getObjectivesForCriteria(IScoreboardCriteria.h[j]);
            }
        }

        return Lists.newArrayList();
    }

    public EntityItem a(boolean dropAllItems) {
        // Called only when dropped by Q or CTRL-Q
        return this.dropWithContext(this.inventory.getItemInHand(), false, true, dropAllItems);
    }

    public EntityItem drop(ItemStack itemstack, boolean flag) {
        return this.a(itemstack, false, false);
    }

    public EntityItem a(ItemStack itemstack, boolean flag, boolean flag1) {
        return this.dropWithContext(itemstack, flag, flag1, false); // Necrozma - Don't send item updates for cancelled drops
    }

    public EntityItem dropWithContext(ItemStack originalItemStack, boolean flag, boolean flag1, boolean dropAll) { // Necrozma - Don't send item updates for cancelled drops
        if (originalItemStack == null) {
            return null;
        }

        // Necrozma start - Don't send item updates for cancelled drops
        ItemStack itemstack = originalItemStack.cloneItemStack();
        if (flag1 && !dropAll) {
            itemstack.count = 1;
        }
        // Necrozma end

        if (itemstack.count == 0) {
            return null;
        }

        double d0 = this.locY - 0.30000001192092896D + (double) this.getHeadHeight();
        EntityItem entityitem = new EntityItem(this.world, this.locX, d0, this.locZ, itemstack);
        entityitem.owner = this;
        entityitem.a(40);
        if (flag1) {
            entityitem.c(this.getName());
        }

        float f;
        float f1;

        if (flag) {
            f = random.nextFloat() * 0.5F;
            f1 = random.nextFloat() * 3.1415927F * 2.0F;
            entityitem.motX = (-MathHelper.sin(f1) * f);
            entityitem.motZ = (MathHelper.cos(f1) * f);
            entityitem.motY = 0.20000000298023224D;
        } else {
            f = 0.3F;
            entityitem.motX = (-MathHelper.sin(this.yaw / 180.0F * 3.1415927F)
                    * MathHelper.cos(this.pitch / 180.0F * 3.1415927F) * f);
            entityitem.motZ = (MathHelper.cos(this.yaw / 180.0F * 3.1415927F)
                    * MathHelper.cos(this.pitch / 180.0F * 3.1415927F) * f);
            entityitem.motY = (-MathHelper.sin(this.pitch / 180.0F * 3.1415927F) * f + 0.1F);
            f1 = random.nextFloat() * 3.1415927F * 2.0F;
            f = 0.02F * random.nextFloat();
            entityitem.motX += Math.cos(f1) * (double) f;
            entityitem.motY += ((random.nextFloat() - random.nextFloat()) * 0.1F);
            entityitem.motZ += Math.sin(f1) * (double) f;
        }

        // CraftBukkit start - fire PlayerDropItemEvent
        Player player = (Player) this.getBukkitEntity();
        org.bukkit.entity.Item drop = (org.bukkit.entity.Item) entityitem.getBukkitEntity(); // Rivals fix - strong reference

        PlayerDropItemEvent event = new PlayerDropItemEvent(player, drop);
        this.world.getServer().getPluginManager().callEvent(event);

        // Necrozma start - Don't send item updates for cancelled drops
        if (event.isCancelled()) {
            if (!flag1) {
                player.getInventory().addItem(drop.getItemStack());
            }
            return null;
        } else if (flag1) {
            this.inventory.splitStack(this.inventory.itemInHandIndex, dropAll && this.inventory.getItemInHand() != null ? this.inventory.getItemInHand().count : 1);
        }
        // Necrozma end
        // CraftBukkit end

        this.a(entityitem);
        if (flag1) {
            this.b(StatisticList.v);
        }
        return entityitem;

    }

    protected void a(EntityItem entityitem) {
        this.world.addEntity(entityitem);
    }

    public float a(Block block) {
        float f = this.inventory.a(block);

        if (f > 1.0F) {
            int i = EnchantmentManager.getDigSpeedEnchantmentLevel(this);
            ItemStack itemstack = this.inventory.getItemInHand();

            if (i > 0 && itemstack != null) {
                f += (float) (i * i + 1);
            }
        }

        if (this.hasEffect(MobEffectList.FASTER_DIG)) {
            f *= 1.0F + (float) (this.getEffect(MobEffectList.FASTER_DIG).getAmplifier() + 1) * 0.2F;
        }

        if (this.hasEffect(MobEffectList.SLOWER_DIG)) {
            float f1;

            switch (this.getEffect(MobEffectList.SLOWER_DIG).getAmplifier()) {
                case 0:
                    f1 = 0.3F;
                    break;

                case 1:
                    f1 = 0.09F;
                    break;

                case 2:
                    f1 = 0.0027F;
                    break;

                case 3:
                default:
                    f1 = 8.1E-4F;
            }

            f *= f1;
        }

        if (this.a(Material.WATER) && !EnchantmentManager.j(this)) {
            f /= 5.0F;
        }

        if (!this.onGround) {
            f /= 5.0F;
        }

        return f;
    }

    public boolean b(Block block) {
        return this.inventory.b(block);
    }

    public void a(NBTTagCompound nbttagcompound) {
        super.a(nbttagcompound);
        this.uniqueID = a(this.bH);

        NBTTagList nbttaglist = nbttagcompound.getList("Inventory", 10);
        inventory.b(nbttaglist);
        inventory.itemInHandIndex = nbttagcompound.getInt("SelectedItemSlot");

        sleeping = nbttagcompound.getBoolean("Sleeping");
        sleepTicks = nbttagcompound.getShort("SleepTimer");
        exp = nbttagcompound.getFloat("XpP");
        expLevel = nbttagcompound.getInt("XpLevel");
        expTotal = nbttagcompound.getInt("XpTotal");
        f = nbttagcompound.getInt("XpSeed");
        if (f == 0) {
            f = random.nextInt();
        }

        setScore(nbttagcompound.getInt("Score"));
        if (sleeping) {
            bx = new BlockPosition(this);
            a(true, true, false);
        }

        // CraftBukkit start
        spawnWorld = nbttagcompound.getString("SpawnWorld");
        if ("".equals(spawnWorld)) {
            spawnWorld = world.getServer().getWorlds().get(0).getName();
        }
        // CraftBukkit end

        if (nbttagcompound.hasKeyOfType("SpawnX", 99) && nbttagcompound.hasKeyOfType("SpawnY", 99)
                && nbttagcompound.hasKeyOfType("SpawnZ", 99)) {
            c = new BlockPosition(nbttagcompound.getInt("SpawnX"), nbttagcompound.getInt("SpawnY"),
                    nbttagcompound.getInt("SpawnZ"));
            d = nbttagcompound.getBoolean("SpawnForced");
        }

        foodData.a(nbttagcompound);
        abilities.b(nbttagcompound);
        if (nbttagcompound.hasKeyOfType("EnderItems", 9)) {
            enderChest.a(nbttagcompound.getList("EnderItems", 10));
        }

    }

    public void b(NBTTagCompound nbttagcompound) {
        super.b(nbttagcompound);
        nbttagcompound.set("Inventory", this.inventory.a(new NBTTagList()));
        nbttagcompound.setInt("SelectedItemSlot", this.inventory.itemInHandIndex);
        nbttagcompound.setBoolean("Sleeping", this.sleeping);
        nbttagcompound.setShort("SleepTimer", (short) this.sleepTicks);
        nbttagcompound.setFloat("XpP", this.exp);
        nbttagcompound.setInt("XpLevel", this.expLevel);
        nbttagcompound.setInt("XpTotal", this.expTotal);
        nbttagcompound.setInt("XpSeed", this.f);
        nbttagcompound.setInt("Score", this.getScore());
        if (this.c != null) {
            nbttagcompound.setInt("SpawnX", this.c.getX());
            nbttagcompound.setInt("SpawnY", this.c.getY());
            nbttagcompound.setInt("SpawnZ", this.c.getZ());
            nbttagcompound.setBoolean("SpawnForced", this.d);
        }

        this.foodData.b(nbttagcompound);
        this.abilities.a(nbttagcompound);
        nbttagcompound.set("EnderItems", this.enderChest.h());
        ItemStack itemstack = this.inventory.getItemInHand();

        if (itemstack != null && itemstack.getItem() != null) {
            nbttagcompound.set("SelectedItem", itemstack.save(new NBTTagCompound()));
        }
        nbttagcompound.setString("SpawnWorld", spawnWorld); // CraftBukkit - fixes bed spawns for multiworld worlds

    }

    public boolean damageEntity(DamageSource damagesource, float f) {
        if (isInvulnerable(damagesource) || abilities.isInvulnerable && !damagesource.ignoresInvulnerability())
            return false;
        ticksFarFromPlayer = 0;
        if (getHealth() <= 0.0F)
            return false;
        if (isSleeping())
            a(true, true, false);
        if (damagesource.r()) {
            if (world.getDifficulty() == EnumDifficulty.PEACEFUL)
                return false;
            else if (world.getDifficulty() == EnumDifficulty.EASY)
                f = f / 2.0F + 1.0F;
            else if (world.getDifficulty() == EnumDifficulty.HARD)
                f = f * 3.0F / 2.0F;
        }
        return super.damageEntity(damagesource, f);
    }

    public boolean a(EntityHuman entityhuman) {
        // CraftBukkit start - Change to check OTHER player's scoreboard team according
        // to API
        // To summarize this method's logic, it's "Can parameter hurt this"
        org.bukkit.scoreboard.Team team;
        if (entityhuman instanceof EntityPlayer) {
            EntityPlayer thatPlayer = (EntityPlayer) entityhuman;
            team = thatPlayer.getBukkitEntity().getScoreboard().getPlayerTeam(thatPlayer.getBukkitEntity());
        } else {
            // This should never be called, but is implemented anyway
            org.bukkit.OfflinePlayer thisPlayer = entityhuman.world.getServer().getOfflinePlayer(entityhuman.getName());
            team = entityhuman.world.getServer().getScoreboardManager().getMainScoreboard().getPlayerTeam(thisPlayer);
        }
        if (team == null || team.allowFriendlyFire()) {
            return true;
        }

        if (this instanceof EntityPlayer) {
            return !team.hasPlayer(((EntityPlayer) this).getBukkitEntity());
        }
        return !team.hasPlayer(this.world.getServer().getOfflinePlayer(this.getName()));
        // CraftBukkit end
    }

    protected void damageArmor(float f) {
        this.inventory.a(f);
    }

    public int br() {
        return this.inventory.m();
    }

    public float bY() {
        int i = 0;
        for (ItemStack itemstack : inventory.armor) {
            if (itemstack != null) {
                ++i;
            }
        }

        return (float) i / (float) this.inventory.armor.length;
    }

    public void openSign(TileEntitySign tileentitysign) {
    }

    public void a(CommandBlockListenerAbstract commandblocklistenerabstract) {
    }

    public void openTrade(IMerchant imerchant) {
    }

    public void openContainer(IInventory iinventory) {
    }

    public void openHorseInventory(EntityHorse entityhorse, IInventory iinventory) {
    }

    public void openTileEntity(ITileEntityContainer itileentitycontainer) {
    }

    public void openBook(ItemStack itemstack) {
    }

    public boolean u(Entity entity) {
        if (this.isSpectator()) {
            if (entity instanceof IInventory) {
                this.openContainer((IInventory) entity);
            }

            return false;
        } else {
            ItemStack itemstack = this.bZ();
            ItemStack itemstack1 = itemstack != null ? itemstack.cloneItemStack() : null;

            if (!entity.e(this)) {
                if (itemstack != null && entity instanceof EntityLiving) {
                    if (this.abilities.canInstantlyBuild) {
                        itemstack = itemstack1;
                    }

                    if (itemstack.a(this, (EntityLiving) entity)) {
                        // CraftBukkit - bypass infinite items; <= 0 -> == 0
                        if (itemstack.count == 0 && !this.abilities.canInstantlyBuild) {
                            this.ca();
                        }

                        return true;
                    }
                }

                return false;
            } else {
                if (itemstack != null && itemstack == this.bZ()) {
                    if (itemstack.count <= 0 && !this.abilities.canInstantlyBuild) {
                        this.ca();
                    } else if (itemstack.count < itemstack1.count && this.abilities.canInstantlyBuild) {
                        itemstack.count = itemstack1.count;
                    }
                }

                return true;
            }
        }
    }

    public ItemStack bZ() {
        return this.inventory.getItemInHand();
    }

    public void ca() {
        this.inventory.setItem(this.inventory.itemInHandIndex, null);
    }

    public double am() {
        return -0.35D;
    }


    // Rivals - block check event
    protected boolean checkBlock() {
        if (this instanceof EntityPlayer) {
            PlayerCanBlockEvent event = new PlayerCanBlockEvent(((EntityPlayer) this).getBukkitEntity());
            Bukkit.getPluginManager().callEvent(event);
            return !event.isCancelled();
        } else {
            return true;
        }
    }

    // Rivals - block check event
    private boolean checkCrit() {
        if (this instanceof EntityPlayer) {
            PlayerCanCritEvent event = new PlayerCanCritEvent(((EntityPlayer) this).getBukkitEntity());
            Bukkit.getPluginManager().callEvent(event);
            return !event.isCancelled();
        } else {
            return true;
        }
    }

    public void attack(Entity entity) {
        if (!entity.aD()) {
            return;
        }

        if (entity.l(this)) {
            return;
        }


        float baseAttackDamage = (float) this.getAttributeInstance(GenericAttributes.ATTACK_DAMAGE).getValue();
        float additionalEnchantmentDamage;

        if (entity instanceof EntityLiving) {
            additionalEnchantmentDamage = EnchantmentManager.a(this.bA(), ((EntityLiving) entity).getMonsterType());
        } else {
            additionalEnchantmentDamage = EnchantmentManager.a(this.bA(), EnumMonsterType.UNDEFINED);
        }

        if (!(baseAttackDamage > 0.0F) && !(additionalEnchantmentDamage > 0.0F)) {
            return;
        }

        boolean isCrit = !world.paperSpigotConfig.disablePlayerCrits && this.fallDistance > 0.0F && !this.onGround && !this.k_() && !this.V() && !this.hasEffect(MobEffectList.BLINDNESS) && this.vehicle == null && entity instanceof EntityLiving; // PaperSpigot

        if (isCrit && baseAttackDamage > 0.0F && checkCrit()) { // Rivals bukkit event check
            baseAttackDamage *= AzuriteConfig.critDamageModifier.getValue();
        }

        baseAttackDamage += additionalEnchantmentDamage;
        boolean wasPutOnFire = false;
        int fireAspectEnchantmentLevel = EnchantmentManager.getFireAspectEnchantmentLevel(this);

        if (entity instanceof EntityLiving && fireAspectEnchantmentLevel > 0 && !entity.isBurning()) {
            // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
            EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 1);
            org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

            if (!combustEvent.isCancelled()) {
                wasPutOnFire = true;
                entity.setOnFire(combustEvent.getDuration());
            }
            // CraftBukkit end
        }

        double victimMotX = entity.motX;
        double victimMotY = entity.motY;
        double victimMotZ = entity.motZ;
        boolean damageSuccess = entity.damageEntity(DamageSource.playerAttack(this).setCrit(isCrit), baseAttackDamage);

        if (damageSuccess) {
            if (!entity.disableKnockback) { // Rivals
                if (AzuriteConfig.overrideDefaultKnockback.getValue() && (AzuriteConfig.nonPlayerEntitiesOverrideDefaultKnockback.getValue() || entity instanceof EntityPlayer)) {
                    if (entity.velocityChanged) {
                        Knockback profile = entity.getKnockbackProfile();
                        KnockbackType type = profile.getKnockbackType();

                        // Azurite - When auto respawn is enabled we need to make sure the last velocity the player receives is 0
                        if (entity.sendKnockbackRespawn && entity instanceof EntityPlayer) {
                            EntityPlayer victimPlayer = (EntityPlayer) entity;
                            Vector vector = new Vector(0, 0, 0);
                            PlayerVelocityEvent event = new PlayerVelocityEvent(victimPlayer.getBukkitEntity(), vector);
                            this.world.getServer().getPluginManager().callEvent(event);
                            if (!event.isCancelled()) {
                                victimPlayer.getBukkitEntity().setVelocityDirect(event.getVelocity());
                                victimPlayer.playerConnection.sendPacket(new PacketPlayOutEntityVelocity(entity));
                                entity.velocityChanged = false;
                            }
                            entity.motX = victimMotX;
                            entity.motY = victimMotY;
                            entity.motZ = victimMotZ;
                            entity.sendKnockbackRespawn = false;

                        } else {
                            if (type == KnockbackType.ADVANCED) {
                                AdvancedKnockback knockback = profile.advancedKnockback;

                                if (knockback.horizontalInherit.getValue()) {
                                    double entityVelX = entity.motX * knockback.horizontalFriction.getValue();
                                    double entityVelZ = entity.motZ * knockback.horizontalFriction.getValue();
                                    entity.motX = entityVelX + Math.sin(Math.toRadians(yaw)) * -1.0F;
                                    entity.motZ = entityVelZ + Math.cos(Math.toRadians(yaw));

                                } else {
                                    entity.motX = Math.sin(Math.toRadians(getHeadRotation())) * -1.0F;
                                    entity.motZ = Math.cos(Math.toRadians(getHeadRotation()));
                                }

                                boolean onePointSeven = knockback.enableOnePointSeven.getValue() &&
                                        getBukkitEntity().getLocation().getDirection().dot(entity.getBukkitEntity().getLocation().getDirection()) > 0.1 &&
                                        entity.isSprinting(); // Azurite - Improve 1.7 KB

                                entity.motX *= (onePointSeven ? knockback.onePointSevenHorizontal.getValue() : knockback.horizontal.getValue());
                                entity.motZ *= (onePointSeven ? knockback.onePointSevenHorizontal.getValue() : knockback.horizontal.getValue());

                                if (knockback.verticalInherit.getValue()) {
                                    double entityVelY = entity.motY * knockback.verticalFriction.getValue();
                                    entity.motY = entityVelY + knockback.vertical.getValue();

                                } else {
                                    entity.motY = knockback.vertical.getValue();
                                }

                                if (entity.onGround) {
                                    entity.motX *= knockback.horizontalOnGround.getValue();
                                    entity.motY *= knockback.verticalOnGround.getValue();
                                    entity.motZ *= knockback.horizontalOnGround.getValue();

                                } else {
                                    entity.motY *= knockback.verticalInAir.getValue();
                                }

                                int enchLvl = EnchantmentManager.getEnchantmentLevel(Enchantment.KNOCKBACK.id, this.inventory.getItemInHand()) + 1;
                                if (enchLvl > 0) {
                                    entity.motX *= enchLvl;
                                    entity.motZ *= enchLvl;
                                    entity.motX /= knockback.horizontalKnockbackDeduction.getValue();
                                    entity.motZ /= knockback.horizontalKnockbackDeduction.getValue();
                                }

                                if (shouldDealSprintKnockback) {
                                    entity.motX *= knockback.horizontalSprinting.getValue();
                                    entity.motY *= knockback.verticalSprinting.getValue();
                                    entity.motZ *= knockback.horizontalSprinting.getValue();
                                    shouldDealSprintKnockback = false;
                                }

                                if (isSprinting()) {
                                    motX *= knockback.slowdown.getValue();
                                    motZ *= knockback.slowdown.getValue();
                                    shouldDealSprintKnockback = false;

                                    if (knockback.cancelSprint.getValue()) {
                                        setSprinting(false);
                                    }
                                }

                                if (profile.comboMode.getValue()) {
                                    double yOff = entity.locY - locY;

                                    if (yOff > profile.comboHeight.getValue())
                                        ticksDown = MinecraftServer.currentTick;

                                    if (yOff > profile.comboHeight.getValue() || MinecraftServer.currentTick - ticksDown < profile.comboTicks.getValue()) {
                                        entity.motY = profile.comboVelocity.getValue();
                                    }
                                }

                                double yOff = entity.locY - locY;

                                if (knockback.enableVerticalLimit.getValue()) {
                                    if (yOff > knockback.verticalLimit.getValue()) {
                                        entity.motY = 0;
                                    }
                                }

                                if (entity instanceof EntityPlayer) {
                                    EntityPlayer victimPlayer = (EntityPlayer) entity;
                                    PlayerVelocityEvent event = new PlayerVelocityEvent(victimPlayer.getBukkitEntity(), entity.getBukkitEntity().getVelocity());
                                    this.world.getServer().getPluginManager().callEvent(event);
                                    if (!event.isCancelled()) {
                                        victimPlayer.getBukkitEntity().setVelocityDirect(event.getVelocity());
                                        ((EntityPlayer) entity).playerConnection.sendPacket(new PacketPlayOutEntityVelocity(entity));
                                    }
                                    entity.velocityChanged = false;
                                }

                                entity.motX = victimMotX;
                                entity.motY = victimMotY;
                                entity.motZ = victimMotZ;

                            } else if (type == KnockbackType.SIMPLE) { // Always true if not advanced, but can be false when we add more types
                                SimpleKnockback knockback = profile.simpleKnockback;
                                int enchLvl = EnchantmentManager.a(this) + 1;
                                boolean onePointSeven = knockback.enableOnePointSeven.getValue() &&
                                        getBukkitEntity().getLocation().getDirection().dot(entity.getBukkitEntity().getLocation().getDirection()) > 0.1 &&
                                        entity.isSprinting();

                                entity.g(
                                        -MathHelper.sin(this.yaw * 3.1415927F / 180.0F) * (float) enchLvl * knockback.extraHorizontal.getValue(),
                                        knockback.extraVertical.getValue(),
                                        MathHelper.cos(this.yaw * 3.1415927F / 180.0F) * (float) enchLvl * knockback.extraHorizontal.getValue()
                                );

                                if (isSprinting()) {
                                    motX *= knockback.slowdown.getValue();
                                    motZ *= knockback.slowdown.getValue();
                                    setSprinting(false);
                                }

                                if (onePointSeven) {
                                    entity.motX *= knockback.onePointSevenMultiplier.getValue();
                                    entity.motZ *= knockback.onePointSevenMultiplier.getValue();
                                }

                                if (entity.velocityChanged) {
                                    if (entity instanceof EntityPlayer) {
                                        EntityPlayer victimPlayer = (EntityPlayer) entity;
                                        PlayerVelocityEvent event = new PlayerVelocityEvent(victimPlayer.getBukkitEntity(), entity.getBukkitEntity().getVelocity());
                                        this.world.getServer().getPluginManager().callEvent(event);
                                        if (!event.isCancelled()) {
                                            victimPlayer.getBukkitEntity().setVelocityDirect(event.getVelocity());
                                            ((EntityPlayer) entity).playerConnection.sendPacket(new PacketPlayOutEntityVelocity(entity));
                                        }
                                        entity.velocityChanged = false;
                                    }

                                    entity.motX = victimMotX;
                                    entity.motY = victimMotY;
                                    entity.motZ = victimMotZ;
                                }
                            } else if (type == KnockbackType.CONSTANT) {
                                entity.velocityChanged = false;

                                ConstantKnockback knockback = profile.constantKnockback;

                                // Get the positions
                                double victimX = entity.locX;
                                double victimZ = entity.locZ;

                                double playerX = this.locX;
                                double playerZ = this.locZ;

                                // Calculate the direction vector from player to victim
                                double dirX = victimX - playerX;
                                double dirZ = victimZ - playerZ;

                                // Normalize the horizontal direction vector
                                double distance = Math.sqrt(dirX * dirX + dirZ * dirZ);
                                if (distance > 0) {
                                    dirX /= distance;
                                    dirZ /= distance;
                                }

                                double strengthModifier = knockback.getHorizontal();

                                if (shouldDealSprintKnockbackForConstantKnockback) {
                                    shouldDealSprintKnockbackForConstantKnockback = false;
                                    strengthModifier = knockback.getHorizontalSprintReset();
                                }

                                dirX *= strengthModifier;
                                dirZ *= strengthModifier;

                                if (knockback.getYawModifier() > 0) {
                                    double addX = (-MathHelper.sin(this.yaw * (float) Math.PI / 180.0F)) * knockback.getYawModifier();
                                    double addZ = MathHelper.cos(this.yaw * (float) Math.PI / 180.0F) * knockback.getYawModifier();

                                    dirX += addX;
                                    dirZ += addZ;
                                }

                                // Calculate vertical
                                int longAirTicks; // Add compensation ticks :P

                                if (entity instanceof EntityPlayer) {
                                    EntityPlayer victimPlayer = (EntityPlayer) entity;
                                    longAirTicks = victimPlayer.airTicks + victimPlayer.getEatCompensationTicks();
                                } else {
                                    longAirTicks = entity.airTicks; // No calculation for non player entiites yet
                                }
                                double vertical = longAirTicks >= 20 && !this.inLava && !this.inWater ? knockback.getVerticalLongAir() : knockback.getVertical();

                                // Reset motion values as we always send the same constant kb
                                entity.motX = 0.0D;
                                entity.motY = 0.0D;
                                entity.motZ = 0.0D;

                                // Beanes - remove 1 from fall distance to fix high ping players taking fall dmg
                                entity.fallDistance = Math.max(0.0F, entity.fallDistance - 1.0F);

                                if (entity instanceof EntityPlayer) {
                                    EntityPlayer victimPlayer = (EntityPlayer) entity;
                                    PlayerVelocityEvent event = new PlayerVelocityEvent(victimPlayer.getBukkitEntity(), entity.getBukkitEntity().getVelocity());
                                    this.world.getServer().getPluginManager().callEvent(event);
                                    if (!event.isCancelled()) {
                                        victimPlayer.getBukkitEntity().setVelocityDirect(event.getVelocity());
                                        ((EntityPlayer) entity).playerConnection.sendPacket(new PacketPlayOutEntityVelocity(entity.getId(), dirX, vertical, dirZ));
                                    }
                                    entity.velocityChanged = false;
                                }
                            }
                        }
                    }
                } else {
                    // Mojang sprint extra kb
                    int kbLevel = EnchantmentManager.a(this);

                    if (isSprinting())
                        kbLevel++;
                    if (kbLevel > 0) {
                        entity.g(
                                -MathHelper.sin(this.yaw * (float) Math.PI / 180.0F) * (float) kbLevel * 0.5F,
                                0.1D,
                                MathHelper.cos(this.yaw * (float) Math.PI / 180.0F) * (float) kbLevel * 0.5F
                        );

                        motX *= 0.6D;
                        motZ *= 0.6D;
                        setSprinting(false);
                    }

                    if (entity instanceof EntityPlayer) {
                        EntityPlayer victim = (EntityPlayer) entity;
                        if (victim.velocityChanged) {
                            PlayerVelocityEvent event = new PlayerVelocityEvent(victim.getBukkitEntity(), victim.getBukkitEntity().getVelocity());
                            this.world.getServer().getPluginManager().callEvent(event);
                            if (!event.isCancelled()) {
                                victim.getBukkitEntity().setVelocityDirect(event.getVelocity());
                                victim.playerConnection.sendPacket(new PacketPlayOutEntityVelocity(victim));
                            }
                            victim.velocityChanged = false;
                            victim.motX = victimMotX;
                            victim.motY = victimMotY;
                            victim.motZ = victimMotZ;
                        }
                    }
                }
            }

            if (isCrit) {
                this.b(entity, this); // Send critical animation, Beanes: pretty sure clientside this is already handled, not sure if the server should send this too
            }

            if (additionalEnchantmentDamage > 0.0F) {
                this.c(entity, this); // Send enchantment particle
            }

            if (baseAttackDamage >= 18.0F) {
                this.b(AchievementList.F); // Give overkill achievement
            }

            this.p(entity); // Set last attacker
            if (entity instanceof EntityLiving) {
                EnchantmentManager.a((EntityLiving) entity, this); // Apply thorn
            }

            EnchantmentManager.b(this, entity);
            ItemStack itemstack = this.bZ();
            Object object = entity;

            if (entity instanceof EntityComplexPart) {
                IComplex icomplex = ((EntityComplexPart) entity).owner;

                if (icomplex instanceof EntityLiving) {
                    object = icomplex;
                }
            }

            if (itemstack != null && object instanceof EntityLiving) {
                itemstack.a((EntityLiving) object, this);
                // CraftBukkit - bypass infinite items; <= 0 -> == 0
                if (itemstack.count == 0) {
                    this.ca();
                }
            }

            if (entity instanceof EntityLiving) {
                this.a(StatisticList.w, Math.round(baseAttackDamage * 10.0F));
                if (fireAspectEnchantmentLevel > 0) {
                    // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                    EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), fireAspectEnchantmentLevel * 4);
                    org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                    if (!combustEvent.isCancelled()) {
                        entity.setOnFire(combustEvent.getDuration());
                    }
                    // CraftBukkit end
                }
            }

            this.applyExhaustion(world.spigotConfig.combatExhaustion); // Spigot - Change to use configurable value
        } else if (wasPutOnFire) {
            entity.extinguish();
        }
    }

    public void sendVelocityPacket(double victimMotX, double victimMotY, double victimMotZ, boolean resetFallDistance) {
        EntityPlayer player = (EntityPlayer) this;
        PlayerVelocityEvent event = new PlayerVelocityEvent(player.getBukkitEntity(), player.getBukkitEntity().getVelocity());
        world.getServer().getPluginManager().callEvent(event);

        if (!event.isCancelled()) {
            player.getBukkitEntity().setVelocityDirect(event.getVelocity(), resetFallDistance);
            player.playerConnection.sendPacket(new PacketPlayOutEntityVelocity(this));
        }

        velocityChanged = false;
        motX = victimMotX;
        motY = victimMotY;
        motZ = victimMotZ;
    }

    public void b(Entity entity) {
    }

    public void b(Entity entity, EntityHuman attacker) {
    }

    public void c(Entity entity) {
    }

    public void c(Entity entity, EntityHuman attacker) {
    }

    public void setSprinting(boolean flag) {
        if (flag) {
            if (!isSprinting())
                shouldDealSprintKnockback = true;
        } else {
            shouldDealSprintKnockback = false;
        }

        super.setSprinting(flag);
    }

    public void die() {
        super.die();
        this.defaultContainer.b(this);

        if (this.activeContainer != null) {
            this.activeContainer.b(this);
        }
    }

    public boolean inBlock() {
        return !this.sleeping && super.inBlock();
    }

    public GameProfile getProfile() {
        return this.bH;
    }

    public EntityHuman.EnumBedResult a(BlockPosition blockposition) {
        if (this.isSleeping() || !this.isAlive()) {
            return EntityHuman.EnumBedResult.OTHER_PROBLEM;
        }

        if (!this.world.worldProvider.d()) {
            return EntityHuman.EnumBedResult.NOT_POSSIBLE_HERE;
        }

        if (this.world.w()) {
            return EntityHuman.EnumBedResult.NOT_POSSIBLE_NOW;
        }

        if (Math.abs(this.locX - blockposition.getX()) > 3.0D
                || Math.abs(this.locY - blockposition.getY()) > 2.0D
                || Math.abs(this.locZ - blockposition.getZ()) > 3.0D) {
            return EntityHuman.EnumBedResult.TOO_FAR_AWAY;
        }

        double d0 = 8.0D;
        double d1 = 5.0D;
        List<EntityMonster> list = this.world.a(EntityMonster.class,
                new AxisAlignedBB(blockposition.getX() - d0, blockposition.getY() - d1,
                        blockposition.getZ() - d0, blockposition.getX() + d0,
                        blockposition.getY() + d1, blockposition.getZ() + d0));

        if (!list.isEmpty()) {
            return EntityHuman.EnumBedResult.NOT_SAFE;
        }

        if (this.au()) {
            this.mount(null);
        }

        // CraftBukkit start - fire PlayerBedEnterEvent
        if (this.getBukkitEntity() instanceof Player) {
            Player player = (Player) this.getBukkitEntity();
            org.bukkit.block.Block bed = this.world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(),
                    blockposition.getZ());

            PlayerBedEnterEvent event = new PlayerBedEnterEvent(player, bed);
            this.world.getServer().getPluginManager().callEvent(event);

            if (event.isCancelled()) {
                return EnumBedResult.OTHER_PROBLEM;
            }
        }
        // CraftBukkit end

        this.setSize(0.2F, 0.2F);
        if (this.world.isLoaded(blockposition)) {
            EnumDirection enumdirection = this.world.getType(blockposition)
                    .get(BlockDirectional.FACING);
            float f = 0.5F;
            float f1 = 0.5F;

            switch (EntityHuman.SyntheticClass_1.a[enumdirection.ordinal()]) {
                case 1:
                    f1 = 0.9F;
                    break;

                case 2:
                    f1 = 0.1F;
                    break;

                case 3:
                    f = 0.1F;
                    break;

                case 4:
                    f = 0.9F;
            }

            this.a(enumdirection);
            this.setPosition(((float) blockposition.getX() + f),
                    ((float) blockposition.getY() + 0.6875F), ((float) blockposition.getZ() + f1));
        } else {
            this.setPosition(((float) blockposition.getX() + 0.5F),
                    ((float) blockposition.getY() + 0.6875F), ((float) blockposition.getZ() + 0.5F));
        }

        this.sleeping = true;
        this.sleepTicks = 0;
        this.bx = blockposition;
        this.motX = this.motZ = this.motY = 0.0D;
        this.world.everyoneSleeping();
        return EntityHuman.EnumBedResult.OK;
    }

    private void a(EnumDirection enumdirection) {
        this.by = 0.0F;
        this.bz = 0.0F;
        switch (EntityHuman.SyntheticClass_1.a[enumdirection.ordinal()]) {
            case 1:
                this.bz = -1.8F;
                break;

            case 2:
                this.bz = 1.8F;
                break;

            case 3:
                this.by = 1.8F;
                break;

            case 4:
                this.by = -1.8F;
        }

    }

    public void a(boolean flag, boolean flag1, boolean flag2) {
        this.setSize(0.6F, 1.8F);
        IBlockData iblockdata = this.world.getType(this.bx);

        if (this.bx != null && iblockdata.getBlock() == Blocks.BED) {
            this.world.setTypeAndData(this.bx, iblockdata.set(BlockBed.OCCUPIED, false), 4);
            BlockPosition blockposition = BlockBed.a(this.world, this.bx, 0);

            if (blockposition == null) {
                blockposition = this.bx.up();
            }

            this.setPosition(((float) blockposition.getX() + 0.5F),
                    ((float) blockposition.getY() + 0.1F), ((float) blockposition.getZ() + 0.5F));
        }

        this.sleeping = false;
        if (flag1) {
            this.world.everyoneSleeping();
        }

        // CraftBukkit start - fire PlayerBedLeaveEvent
        if (this.getBukkitEntity() instanceof Player) {
            Player player = (Player) this.getBukkitEntity();

            org.bukkit.block.Block bed;
            BlockPosition blockposition = this.bx;
            if (blockposition != null) {
                bed = this.world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(),
                        blockposition.getZ());
            } else {
                bed = this.world.getWorld().getBlockAt(player.getLocation());
            }

            PlayerBedLeaveEvent event = new PlayerBedLeaveEvent(player, bed);
            this.world.getServer().getPluginManager().callEvent(event);
        }
        // CraftBukkit end

        this.sleepTicks = flag ? 0 : 100;
        if (flag2) {
            this.setRespawnPosition(this.bx, false);
        }

    }

    private boolean p() {
        return this.world.getType(this.bx).getBlock() == Blocks.BED;
    }

    public boolean isSleeping() {
        return this.sleeping;
    }

    public boolean isDeeplySleeping() {
        return this.sleeping && this.sleepTicks >= 100;
    }

    public void b(IChatBaseComponent ichatbasecomponent) {
    }

    public BlockPosition getBed() {
        return this.c;
    }

    public boolean isRespawnForced() {
        return this.d;
    }

    public void setRespawnPosition(BlockPosition blockposition, boolean flag) {
        if (blockposition != null) {
            this.c = blockposition;
            this.d = flag;
            this.spawnWorld = this.world.worldData.getName(); // CraftBukkit
        } else {
            this.c = null;
            this.d = false;
            this.spawnWorld = ""; // CraftBukkit
        }
    }

    public void b(Statistic statistic) {
        this.a(statistic, 1);
    }

    public void a(Statistic statistic, int i) {
    }

    public void a(Statistic statistic) {
    }

    public void bF() {
        super.bF();
        this.b(StatisticList.u);
        if (this.isSprinting()) {
            this.applyExhaustion(world.spigotConfig.sprintExhaustion); // Spigot - Change to use configurable value
        } else {
            this.applyExhaustion(world.spigotConfig.walkExhaustion); // Spigot - Change to use configurable value
        }

    }

    public void g(float f, float f1) {
        double d0 = this.locX;
        double d1 = this.locY;
        double d2 = this.locZ;

        if (this.abilities.isFlying && this.vehicle == null) {
            double d3 = this.motY;
            float f2 = this.aM;

            this.aM = this.abilities.a() * (float) (this.isSprinting() ? 2 : 1);
            super.g(f, f1);
            this.motY = d3 * 0.6D;
            this.aM = f2;
        } else {
            super.g(f, f1);
        }

        this.checkMovement(this.locX - d0, this.locY - d1, this.locZ - d2);
    }

    public float bI() {
        return (float) this.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).getValue();
    }

    public void sendPacket(Packet<?> packet) {
        PlayerConnection connection = ((EntityPlayer) this).playerConnection;
        if (connection != null)
            connection.sendPacket(packet);
    }

    public void checkMovement(double d0, double d1, double d2) {
        if (this.vehicle == null) {
            int i;

            if (this.a(Material.WATER)) {
                i = Math.round(MathHelper.sqrt(d0 * d0 + d1 * d1 + d2 * d2) * 100.0F);
                if (i > 0) {
                    this.a(StatisticList.p, i);
                    this.applyExhaustion(world.paperSpigotConfig.playerSwimmingExhaustion * (float) i * 0.01F);
                }
            } else if (this.V()) {
                i = Math.round(MathHelper.sqrt(d0 * d0 + d2 * d2) * 100.0F);
                if (i > 0) {
                    this.a(StatisticList.l, i);
                    this.applyExhaustion(world.paperSpigotConfig.playerSwimmingExhaustion * (float) i * 0.01F);
                }
            } else if (this.k_()) {
                if (d1 > 0.0D) {
                    this.a(StatisticList.n, (int) Math.round(d1 * 100.0D));
                }
            } else if (this.onGround) {
                i = Math.round(MathHelper.sqrt(d0 * d0 + d2 * d2) * 100.0F);
                if (i > 0) {
                    this.a(StatisticList.i, i);
                    if (this.isSprinting()) {
                        this.a(StatisticList.k, i);
                        this.applyExhaustion(0.099999994F * (float) i * 0.01F);
                    } else {
                        if (this.isSneaking()) {
                            this.a(StatisticList.j, i);
                        }
                        this.applyExhaustion(0.01F * (float) i * 0.01F);
                    }
                }
            } else {
                i = Math.round(MathHelper.sqrt(d0 * d0 + d2 * d2) * 100.0F);
                if (i > 25) {
                    this.a(StatisticList.o, i);
                }
            }
        }
    }

    private void l(double d0, double d1, double d2) {
        if (this.vehicle != null) {
            int i = Math.round(MathHelper.sqrt(d0 * d0 + d1 * d1 + d2 * d2) * 100.0F);

            if (i > 0) {
                if (this.vehicle instanceof EntityMinecartAbstract) {
                    this.a(StatisticList.q, i);
                    if (this.e == null) {
                        this.e = new BlockPosition(this);
                    } else if (this.e.c(MathHelper.floor(this.locX), MathHelper.floor(this.locY), MathHelper.floor(this.locZ)) >= 1000000.0D) {
                        this.b(AchievementList.q);
                    }
                } else if (this.vehicle instanceof EntityBoat) {
                    this.a(StatisticList.r, i);
                } else if (this.vehicle instanceof EntityPig) {
                    this.a(StatisticList.s, i);
                } else if (this.vehicle instanceof EntityHorse) {
                    this.a(StatisticList.t, i);
                }
            }
        }
    }

    public void e(float f, float f1) {
        if (!this.abilities.canFly) {
            if (f >= 2.0F) {
                this.a(StatisticList.m, (int) Math.round((double) f * 100.0D));
            }
            super.e(f, f1);
        }
    }

    protected void X() {
        if (!this.isSpectator()) {
            super.X();
        }

    }

    protected String n(int i) {
        return i > 4 ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small";
    }

    public void a(EntityLiving entityliving) {
        if (entityliving instanceof IMonster) {
            this.b(AchievementList.s);
        }

        EntityTypes.MonsterEggInfo entitytypes_monsteregginfo = EntityTypes.eggInfo.get(EntityTypes.a(entityliving));

        if (entitytypes_monsteregginfo != null) {
            this.b(entitytypes_monsteregginfo.killEntityStatistic);
        }
    }

    public void aA() {
        if (!this.abilities.isFlying) {
            super.aA();
        }
    }

    public ItemStack q(int i) {
        return this.inventory.e(i);
    }

    public void giveExp(int i) {
        this.addScore(i);
        int j = Integer.MAX_VALUE - this.expTotal;

        if (i > j) {
            i = j;
        }

        this.exp += (float) i / (float) this.getExpToLevel();

        for (this.expTotal += i; this.exp >= 1.0F; this.exp /= (float) this.getExpToLevel()) {
            this.exp = (this.exp - 1.0F) * (float) this.getExpToLevel();
            this.levelDown(1);
        }

    }

    public int cj() {
        return this.f;
    }

    public void enchantDone(int i) {
        this.expLevel -= i;
        if (this.expLevel < 0) {
            this.expLevel = 0;
            this.exp = 0.0F;
            this.expTotal = 0;
        }

        this.f = random.nextInt();
    }

    public void levelDown(int i) {
        this.expLevel += i;
        if (this.expLevel < 0) {
            this.expLevel = 0;
            this.exp = 0.0F;
            this.expTotal = 0;
        }

        if (i > 0 && this.expLevel % 5 == 0 && (float) this.i < (float) this.ticksLived - 100.0F) {
            float f = this.expLevel > 30 ? 1.0F : (float) this.expLevel / 30.0F;

            this.world.makeSound(this, "random.levelup", f * 0.75F, 1.0F);
            this.i = this.ticksLived;
        }

    }

    public int getExpToLevel() {
        // Rivals start - 1.7 exp leveling
        if (AzuriteConfig.oldExpLeveling.getValue()) {
            return this.expLevel >= 30 ? 62 + (this.expLevel - 30) * 7 : (this.expLevel >= 15 ? 17 + (this.expLevel - 15) * 3 : 17);
        }
        // Rivals end
        return this.expLevel >= 30 ? 112 + (this.expLevel - 30) * 9
                : (this.expLevel >= 15 ? 37 + (this.expLevel - 15) * 5 : 7 + this.expLevel * 2);
    }

    public void applyExhaustion(float f) {
        if (!this.abilities.isInvulnerable) {
            this.foodData.a(f);
        }
    }

    public FoodMetaData getFoodData() {
        return this.foodData;
    }

    public boolean j(boolean flag) {
        return (flag || this.foodData.c()) && !this.abilities.isInvulnerable;
    }

    public boolean cm() {
        return this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth();
    }

    public void a(ItemStack itemstack, int i) {
        if (itemstack != g) {
            g = itemstack;
            h = i;
            f(true);
        }
    }

    public boolean cn() {
        return this.abilities.mayBuild;
    }

    public boolean a(BlockPosition blockposition, EnumDirection enumdirection, ItemStack itemstack) {
        if (this.abilities.mayBuild) {
            return true;
        } else if (itemstack == null) {
            return false;
        } else {
            enumdirection = enumdirection.opposite();

            return itemstack.d(world.getType(blockposition.getX() + enumdirection.getAdjacentX(), blockposition.getY() + enumdirection.getAdjacentY(), blockposition.getZ() + enumdirection.getAdjacentZ()).getBlock())
                    || itemstack.x();
        }
    }

    protected int getExpValue(EntityHuman entityhuman) {
        if (this.world.getGameRules().getBoolean("keepInventory")) {
            return 0;
        } else {
            return Math.min(expLevel * 7, 100);
        }
    }

    protected boolean alwaysGivesExp() {
        return true;
    }

    public void copyTo(EntityHuman entityhuman, boolean flag) {
        if (flag) {
            this.inventory.b(entityhuman.inventory);
            this.setHealth(entityhuman.getHealth());
            this.foodData = entityhuman.foodData;
            this.expLevel = entityhuman.expLevel;
            this.expTotal = entityhuman.expTotal;
            this.exp = entityhuman.exp;
            this.setScore(entityhuman.getScore());
            this.an = entityhuman.an;
            this.ao = entityhuman.ao;
            this.ap = entityhuman.ap;
        } else if (this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.b(entityhuman.inventory);
            this.expLevel = entityhuman.expLevel;
            this.expTotal = entityhuman.expTotal;
            this.exp = entityhuman.exp;
            this.setScore(entityhuman.getScore());
        }

        this.f = entityhuman.f;
        this.enderChest = entityhuman.enderChest;
        this.getDataWatcher().watch(10, entityhuman.getDataWatcher().getByte(10));
    }

    protected boolean s_() {
        return !this.abilities.isFlying;
    }

    public void updateAbilities() {
    }

    public void a(WorldSettings.EnumGamemode worldsettings_enumgamemode) {
    }

    public String getName() {
        return this.bH.getName();
    }

    public InventoryEnderChest getEnderChest() {
        return this.enderChest;
    }

    public ItemStack getEquipment(int i) {
        return i == 0 ? inventory.getItemInHand() : inventory.armor[i - 1];
    }

    public ItemStack bA() {
        return this.inventory.getItemInHand();
    }

    public void setEquipment(int i, ItemStack itemstack) {
        ItemStack previous = this.inventory.armor[i];
        if (!Objects.equals(itemstack, previous)) {
            if (previous != null && (EquipmentSetEvent.getHandlerList().getRegisteredListeners()).length > 0)
                previous = previous.cloneItemStack();
            this.inventory.armor[i] = itemstack;
            Bukkit.getPluginManager().callEvent(new EquipmentSetEvent(getBukkitEntity(), i, CraftItemStack.asBukkitCopy(previous), CraftItemStack.asBukkitCopy(itemstack)));
        }
    }

    public abstract boolean isSpectator();

    public ItemStack[] getEquipment() {
        return this.inventory.armor;
    }

    public boolean aL() {
        return !this.abilities.isFlying;
    }

    public Scoreboard getScoreboard() {
        return this.world.getScoreboard();
    }

    public ScoreboardTeamBase getScoreboardTeam() {
        return this.getScoreboard().getPlayerTeam(this.getName());
    }

    public IChatBaseComponent getScoreboardDisplayName() {
        // CraftBukkit - todo: fun
        ChatComponentText chatcomponenttext = new ChatComponentText(
                ScoreboardTeam.getPlayerDisplayName(this.getScoreboardTeam(), this.getName()));

        chatcomponenttext.getChatModifier().setChatClickable(
                new ChatClickable(ChatClickable.EnumClickAction.SUGGEST_COMMAND, "/msg " + this.getName() + " "));
        chatcomponenttext.getChatModifier().setChatHoverable(this.aQ());
        chatcomponenttext.getChatModifier().setInsertion(this.getName());
        return chatcomponenttext;
    }

    public float getHeadHeight() {
        float f = 1.62F;

        if (this.isSleeping()) {
            f = 0.2F;
        }

        if (this.isSneaking()) {
            f -= 0.08F; // from 0.08F to 0.19F
        }

        return f;
    }

    public float getAbsorptionHearts() {
        return this.getDataWatcher().getFloat(17);
    }

    public void setAbsorptionHearts(float f) {
        if (f < 0.0F)
            f = 0.0F;
        getDataWatcher().watch(17, f);
    }

    public boolean a(ChestLock chestlock) {
        if (chestlock.a()) {
            return true;
        } else {
            ItemStack itemstack = this.bZ();

            return itemstack != null && itemstack.hasName() && itemstack.getName().equals(chestlock.b());
        }
    }

    public boolean getSendCommandFeedback() {
        return MinecraftServer.getServer().worldServer[0].getGameRules().getBoolean("sendCommandFeedback");
    }

    public boolean d(int i, ItemStack itemstack) {
        if (i >= 0 && i < this.inventory.items.length) {
            this.inventory.setItem(i, itemstack);
            return true;
        } else {
            int j = i - 100;
            int k;

            if (j >= 0 && j < this.inventory.armor.length) {
                k = j + 1;
                if (itemstack != null && itemstack.getItem() != null) {
                    if (itemstack.getItem() instanceof ItemArmor) {
                        if (EntityInsentient.c(itemstack) != k) {
                            return false;
                        }
                    } else if (k != 4
                            || itemstack.getItem() != Items.SKULL && !(itemstack.getItem() instanceof ItemBlock)) {
                        return false;
                    }
                }

                this.inventory.setItem(j + this.inventory.items.length, itemstack);
                return true;
            } else {
                k = i - 200;
                if (k >= 0 && k < this.enderChest.getSize()) {
                    this.enderChest.setItem(k, itemstack);
                    return true;
                } else {
                    return false;
                }
            }
        }
    }

    public enum EnumBedResult {

        OK, NOT_POSSIBLE_HERE, NOT_POSSIBLE_NOW, TOO_FAR_AWAY, OTHER_PROBLEM, NOT_SAFE;

        EnumBedResult() {
        }
    }

    public enum EnumChatVisibility {

        FULL(0, "options.chat.visibility.full"), SYSTEM(1, "options.chat.visibility.system"),
        HIDDEN(2, "options.chat.visibility.hidden");

        private static final EntityHuman.EnumChatVisibility[] d = new EntityHuman.EnumChatVisibility[values().length];

        static {
            for (EnumChatVisibility entityhuman_enumchatvisibility : values()) {
                EnumChatVisibility.d[entityhuman_enumchatvisibility.e] = entityhuman_enumchatvisibility;
            }

        }

        private final int e;

        EnumChatVisibility(int i, String s) {
            this.e = i;
        }

        public static EntityHuman.EnumChatVisibility a(int i) {
            return EntityHuman.EnumChatVisibility.d[i % EntityHuman.EnumChatVisibility.d.length];
        }

        public int a() {
            return this.e;
        }
    }

    static class SyntheticClass_1 {

        static final int[] a = new int[EnumDirection.values().length];

        static {
            try {
                EntityHuman.SyntheticClass_1.a[EnumDirection.SOUTH.ordinal()] = 1;
            } catch (NoSuchFieldError ignored) {
            }

            try {
                EntityHuman.SyntheticClass_1.a[EnumDirection.NORTH.ordinal()] = 2;
            } catch (NoSuchFieldError ignored) {
            }

            try {
                EntityHuman.SyntheticClass_1.a[EnumDirection.WEST.ordinal()] = 3;
            } catch (NoSuchFieldError ignored) {
            }

            try {
                EntityHuman.SyntheticClass_1.a[EnumDirection.EAST.ordinal()] = 4;
            } catch (NoSuchFieldError ignored) {
            }

        }
    }

}
