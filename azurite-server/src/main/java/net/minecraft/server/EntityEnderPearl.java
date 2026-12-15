package net.minecraft.server;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.configs.PearlConfig;
import dev.azurite.spigot.utils.PearlUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerPearlRefundEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.Gate;
import org.bukkit.material.Stairs;
import org.bukkit.material.TrapDoor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class EntityEnderPearl extends EntityProjectile {
    private final ImmutableSet<org.bukkit.Material> blocked = Sets.immutableEnumSet(org.bukkit.Material.THIN_GLASS, Material.GLASS, org.bukkit.Material.STAINED_GLASS_PANE, org.bukkit.Material.STAINED_GLASS);
    private final Random random = new Random();
    private EntityLiving c;
    private boolean isEdited;
    private boolean crosspearl;
    private boolean ar;
    private boolean a;

    public EntityEnderPearl(World world) {
        super(world);
        loadChunks = world.paperSpigotConfig.loadUnloadedEnderPearls;
    }

    public EntityEnderPearl(World world, EntityLiving entityliving) {
        super(world, entityliving);
        c = entityliving;
        loadChunks = world.paperSpigotConfig.loadUnloadedEnderPearls;
    }

    @Override
    public float getRandomness() {
        return AzuriteConfig.pearlTrajectoryRandomness.getValue();
    }

    @Override
    protected void a(MovingObjectPosition moving) {
        double pearlDamage = PearlConfig.pearlDamage.getValue();
        EntityLiving entityliving = this.getShooter();
        Entity bukkitEntity = getBukkitEntity();
        org.bukkit.World bukkitWorld = bukkitEntity.getWorld();
        BlockPosition pos = moving.a();
        org.bukkit.block.Block block = (pos != null ? bukkitWorld.getBlockAt(pos.getX(), pos.getY(), pos.getZ()) : null);

        if (moving.entity != null && moving.entity == c) {
            return;
        }

        if (this.inUnloadedChunk && this.world.paperSpigotConfig.removeUnloadedEnderPearls) {
            this.die();
        }

        if (entityliving instanceof EntityPlayer) {
            EntityPlayer entityplayer = (EntityPlayer) entityliving;
            CraftPlayer player = entityplayer.getBukkitEntity();
            if (entityplayer.playerConnection.a().g() && entityplayer.world == this.world && !entityplayer.isSleeping()) {
                Location pl = player.getLocation();
                Location location = bukkitEntity.getLocation();
                location.setPitch(pl.getPitch());
                location.setYaw(pl.getYaw());
                org.bukkit.block.Block block2 = location.getBlock();
                org.bukkit.Material mat = block2.getType();
                String t = mat.toString();

                if (this.checkForEntity(location, player, moving)) {
                    return;
                }
                org.bukkit.block.Block b = block2.getRelative(BlockFace.UP);
                if (t.contains("CHEST") && b.getType().toString().contains("FENCE_GATE") && this.distance(b, pl, 2.0)) {
                    refundPearl(player);
                    this.die();
                    return;
                }
                if (!PearlUtil.thruEnabled(mat) && PearlUtil.isApplicable(mat)) {
                    refundPearl(player);
                    this.die();
                    return;
                }
                if (t.equals("IRON_TRAPDOOR") || t.equals("TRAP_DOOR") && (pl.getBlock().getRelative(BlockFace.UP).getType() == org.bukkit.Material.TRAP_DOOR || pl.getBlock().getRelative(BlockFace.UP).getType().toString().equals("IRON_TRAPDOOR"))) {
                    refundPearl(player);
                    this.die();
                    return;
                }
                if (!this.checkPearlThru(location, player)) {
                    refundPearl(player);
                    this.die();
                    return;
                }
                if (this.checkForTrapDoor(location)) {
                    this.isEdited = true;
                    this.setToBlock(location);
                }
                if (!this.isEdited) {
                    if (PearlConfig.refundRiskyPearl.getValue() && !this.a && !this.checkRisky(location, player, moving)) {
                        refundPearl(player);
                        this.die();
                        return;
                    }
                    if (PearlConfig.refundCloseDistance.getValue() > 0.0D && !this.checkClose(location, player, moving)) {
                        refundPearl(player);
                        this.die();
                        return;
                    }
                    if (PearlConfig.refundSuffocation.getValue() && PearlUtil.customTransparent(block2)) {
                        refundPearl(player);
                        this.die();
                        return;
                    }
                }
                if (PearlConfig.fixBlockGlitch.getValue()) {
                    if (!this.isEdited) {
                        this.setToBlock(location);

                    } else if (this.blocked.contains(mat)) {
                        refundPearl(player);
                        this.die();
                        return;
                    }
                    if (block != null && block2.getRelative(BlockFace.DOWN).getType() == Material.AIR
                            && (blocked.contains(block.getType()) || block.getType() == Material.GLASS)) {
                        location.setY(location.getY() - 0.5D);
                    }
                }
                if (PearlConfig.fixFenceGlitch.getValue() && !this.a && !this.checkFenceGate(location)) {
                    refundPearl(player);
                    this.die();
                    return;
                }

                PlayerTeleportEvent playerTeleportEvent = new PlayerTeleportEvent(player, player.getLocation(), location, PlayerTeleportEvent.TeleportCause.ENDER_PEARL);
                Bukkit.getPluginManager().callEvent(playerTeleportEvent);

                if (!playerTeleportEvent.isCancelled() && !entityplayer.playerConnection.isDisconnected()) {
                    if (PearlConfig.spawnEndermite.getValue() && random.nextFloat() < 0.05F && world.getGameRules().getBoolean("doMobSpawning")) {
                        EntityEndermite entityendermite = new EntityEndermite(world);
                        entityendermite.a(true);
                        entityendermite.setPositionRotation(entityliving.locX, entityliving.locY, entityliving.locZ, entityliving.yaw, entityliving.pitch);
                        world.addEntity(entityendermite);
                    }

                    if (entityplayer.au()) {
                        entityplayer.mount(null);
                    }

                    // Azurite - make pearls smoother
                    entityplayer.playerConnection.teleport(playerTeleportEvent.getTo(), false);
                    entityplayer.fallDistance = 0.0f;

                    if (pearlDamage > 0.0) {
                        // Beanes - reset motion values if player takes damage to fix "boosting" downwards (fixes stuff like getting boosted downwards in pearl fight)
                        entityplayer.motX = 0.0D;
                        entityplayer.motY = 0.0D;
                        entityplayer.motZ = 0.0D;

                        CraftEventFactory.entityDamage = this;
                        entityplayer.damageEntity(DamageSource.FALL, (float) pearlDamage);
                        CraftEventFactory.entityDamage = null;
                    }
                }
            }
        }
        if (PearlConfig.pearlParticlesEnabled.getValue()) {
            for (int i = 0; i < PearlConfig.pearlParticleCount.getValue(); ++i) {
                this.world.addParticle(EnumParticle.PORTAL, this.locX, this.locY + this.random.nextDouble() * 2.0, this.locZ, this.random.nextGaussian(), 0.0, this.random.nextGaussian());
            }
        }
        this.die();
    }

    protected boolean checkForEntity(Location location, Player player, MovingObjectPosition moving) {
        if (moving.entity != null) {
            double pearlDamage = PearlConfig.pearlDamage.getValue();
            if (moving.entity == this.c || location.getBlock().getType().toString().contains("FENCE_GATE")) {
                return false;
            }
            if (pearlDamage > 0.0 && moving.entity != null) {
                if (moving.entity != this.c) {
                    moving.entity.damageEntity(DamageSource.projectile(this, getShooter()), (float) pearlDamage);
                }
            }

            if (PearlConfig.entityTpHitDetection.getValue()) {
                if (PearlConfig.practicePearls.getValue()) { // Beanes - teleport "halfly" in the player
                    // Get the positions
                    double victimX = moving.entity.locX;
                    double victimZ = moving.entity.locZ;
                    double pearlX = this.locX;
                    double pearlZ = this.locZ;

                    // Calculate the direction vector from player to hit player
                    double dirX = pearlX - victimX;
                    double dirZ = pearlZ - victimZ;

                    // Normalize the horizontal direction vector
                    double distance = Math.sqrt(dirX * dirX + dirZ * dirZ);
                    if (distance > 0) {
                        dirX /= distance;
                        dirZ /= distance;
                    }

                    double reverseStrength = 0.3D;

                    location.setX(moving.entity.locX + dirX * reverseStrength);
                    location.setY(moving.entity.locY);
                    location.setZ(moving.entity.locZ + dirZ * reverseStrength);
                } else {
                    String direction = PearlUtil.direction(location);
                    org.bukkit.block.Block block = location.getBlock();
                    List<BlockFace> blockface = this.getBFByDirection(direction);
                    Entity bukkitEntity = moving.entity.getBukkitEntity();
                    Location a = bukkitEntity.getLocation();

                    if (a.getBlock().getType() == Material.AIR) { // Azurite - Patch teleporting to entity while they're in a block.
                        if (!this.isntDiagonal(direction)) {
                            if (this.isGood(block.getRelative(blockface.get(0))) && this.isGood(block.getRelative(blockface.get(1)))) {
                                location.setX(moving.entity.locX);
                                location.setZ(moving.entity.locZ);
                            }
                        } else {
                            org.bukkit.block.Block next = block.getRelative(blockface.get(0));
                            org.bukkit.block.Block nextnext = next.getRelative(blockface.get(0));
                            if (a.distance(player.getLocation()) <= 2.1 && !PearlUtil.customTransparent(block) && this.isGood(next) && this.isGood(nextnext)) {
                                location.setX(moving.entity.locX);
                                location.setZ(moving.entity.locZ);
                            }
                            if (a.distance(location) <= 2.05 && !PearlUtil.customTransparent(block) && this.isGood(next)) {
                                location.setX(moving.entity.locX);
                                location.setZ(moving.entity.locZ);
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    protected boolean isGood(org.bukkit.block.Block block) {
        return !PearlUtil.customTransparent(block) && !block.getType().toString().contains("FENCE_GATE");
    }

    protected boolean checkClose(Location location, Player player, MovingObjectPosition mov) {
        if (mov.entity != null) {
            return true;
        }
        org.bukkit.block.Block tBlock = player.getTargetBlock((Set<org.bukkit.Material>) null, 1);
        org.bukkit.block.Block block = location.getBlock();
        String dr = PearlUtil.direction(player.getLocation());
        org.bukkit.block.Block west = block.getRelative(BlockFace.WEST);
        org.bukkit.block.Block east = block.getRelative(BlockFace.EAST);
        org.bukkit.block.Block north = block.getRelative(BlockFace.NORTH);
        org.bukkit.block.Block south = block.getRelative(BlockFace.SOUTH);
        if (location.distance(player.getLocation()) <= 1.75 && player.getLocation().distance(tBlock.getLocation().clone().add(0.5, 0.0, 0.5)) <= 1.75) {
            if (PearlUtil.thruEnabled(block.getType()) || PearlUtil.thruEnabled(tBlock.getRelative(BlockFace.DOWN).getType())) {
                return true;
            }
            if (PearlUtil.customTransparent(tBlock)) {
                return false;
            }
        }
        if (!PearlUtil.customTransparent(block)) {
            Location pLocation = player.getLocation();
            double d = PearlConfig.refundCloseDistance.getValue();
            return dr.contains("N") ? !PearlUtil.customTransparent(north) || !this.distance(north, pLocation, d) : (dr.contains("S") ? !PearlUtil.customTransparent(south) || !this.distance(south, pLocation, d) : (dr.contains("W") ? !PearlUtil.customTransparent(west) || !this.distance(west, pLocation, d) : !dr.contains("E") || !PearlUtil.customTransparent(east) || !this.distance(east, pLocation, d)));
        }
        return true;
    }

    protected boolean checkRisky(Location location, Player player, MovingObjectPosition mov) {
        org.bukkit.block.Block block = location.getBlock();
        org.bukkit.block.Block west = block.getRelative(BlockFace.WEST);
        org.bukkit.block.Block east = block.getRelative(BlockFace.EAST);
        org.bukkit.block.Block north = block.getRelative(BlockFace.NORTH);
        org.bukkit.block.Block south = block.getRelative(BlockFace.SOUTH);
        if (!PearlUtil.customTransparent(block) && !block.getType().toString().contains("CHEST") && !block.getType().toString().contains("SIGN") && PearlUtil.isRiskyBlock(block.getRelative(BlockFace.DOWN)) && PearlUtil.isRiskyBlock(block.getRelative(BlockFace.UP)) && mov.entity == null) {
            String direction = PearlUtil.direction(player.getLocation());
            if (!(!direction.contains("E") || PearlUtil.customTransparent(east) || east.getType().toString().contains("CHEST") || east.getType().toString().contains("SIGN") || PearlUtil.customTransparent(east.getRelative(BlockFace.UP)))) {
                return true;
            }
            if (!(!direction.contains("W") || PearlUtil.customTransparent(west) || west.getType().toString().contains("CHEST") || west.getType().toString().contains("SIGN") || PearlUtil.customTransparent(west.getRelative(BlockFace.UP)))) {
                return true;
            }
            if (!(!direction.contains("N") || PearlUtil.customTransparent(north) || north.getType().toString().contains("CHEST") || north.getType().toString().contains("SIGN") || PearlUtil.customTransparent(north.getRelative(BlockFace.UP)))) {
                return true;
            }
            return direction.contains("S") && !PearlUtil.customTransparent(south) && !south.getType().toString().contains("CHEST") && !south.getType().toString().contains("SIGN") && !PearlUtil.customTransparent(south.getRelative(BlockFace.UP));
        }
        return true;
    }

    protected boolean checkFenceGate(Location location) {
        org.bukkit.block.Block block = location.getBlock();
        org.bukkit.block.Block down = block.getRelative(BlockFace.DOWN);
        org.bukkit.Material mat = block.getType();
        if (mat.toString().contains("FENCE_GATE")) {
            if (down.getType().toString().contains("CHEST") && PearlConfig.pearlChestUnderFence.getValue()) {
                return true;
            }
            if (down.getType() == org.bukkit.Material.HOPPER && PearlConfig.pearlHopperUnderFence.getValue()) {
                return true;
            }
            if (!((Gate) block.getState().getData()).isOpen()) {
                return down.getType().toString().contains("FENCE_GATE") && ((Gate) down.getState().getData()).isOpen();
            }
            this.isEdited = true;
            location.setX((double) location.getBlockX() + 0.5);
            location.setY(location.getBlockY());
            location.setZ((double) location.getBlockZ() + 0.5);
            return true;
        }
        return true;
    }

    protected boolean checkForTrapDoor(Location location) {
        org.bukkit.block.Block a = location.getBlock();
        String d = PearlUtil.direction(location);
        if (!PearlUtil.customTransparent(a) && this.isntDiagonal(d)) {
            org.bukkit.block.Block e = a.getRelative(this.getBFByDirection(d).get(0));
            org.bukkit.block.Block k = e.getRelative(BlockFace.UP);
            if ((e.getType().toString().contains("FENCE_GATE") && k.getType().toString().equals("TRAP_DOOR") || k.getType().toString().equals("IRON_TRAPDOOR")) && ((TrapDoor) k.getState().getData()).isOpen()) {
                this.addToLocation(d, location);
                this.a = true;
                return true;
            }
        }
        return false;
    }

    protected boolean checkPearlThru(Location location, Player player) {
        Location plocation = player.getLocation();
        String direction = PearlUtil.direction(plocation);
        org.bukkit.block.Block block = this.getThruBlock(location, player);
        if (block != null) {
            org.bukkit.Material mat = block.getType();
            BlockFace blockface = null;
            boolean stairFacing = PearlUtil.isStairs(mat);

            if (stairFacing) {
                Stairs stairs = (Stairs) block.getState().getData();
                blockface = stairs.getFacing();
            }

            if (this.crosspearl) {
                return true;
            }

            boolean b = !PearlConfig.refundOnCritblock.getValue();
            boolean i = PearlConfig.instantlyTaliTeleport.getValue();
            Location loc = block.getLocation().clone();
            boolean diagonal = PearlUtil.diagonalPearl(mat);
            org.bukkit.block.Block west = block.getRelative(BlockFace.WEST);
            org.bukkit.block.Block east = block.getRelative(BlockFace.EAST);
            org.bukkit.block.Block north = block.getRelative(BlockFace.NORTH);
            org.bukkit.block.Block south = block.getRelative(BlockFace.SOUTH);
            if (direction.contains("E")) {
                if (direction.equals("E")) {
                    org.bukkit.block.Block abc;
                    if (stairFacing && blockface != null && blockface != BlockFace.SOUTH && blockface != BlockFace.NORTH && blockface != BlockFace.WEST) {
                        return false;
                    }
                    boolean qe = false;
                    if (!PearlUtil.thruEnabled(east.getType()) && (PearlUtil.customTransparent(east) || !this.ar && PearlUtil.customTransparent(east.getRelative(BlockFace.DOWN)))) {
                        if (i) {
                            location.add(1.0, 0.0, 0.0);
                        }
                        qe = true;
                    }
                    if (!qe) {
                        for (int ia = 0; ia < PearlConfig.maxTeleportBlocks.getValue(); ++ia) {
                            org.bukkit.block.Block nextcurrent = block.getRelative(BlockFace.EAST);
                            if (!PearlUtil.thruEnabled(nextcurrent.getType())) continue;
                            org.bukkit.block.Block l = nextcurrent.getRelative(BlockFace.EAST);
                            if (!PearlUtil.thruEnabled(l.getType())) {
                                if (PearlUtil.customTransparent(l) || !this.ar && l.getRelative(BlockFace.UP).getType().isSolid() && PearlUtil.customTransparent(l.getRelative(BlockFace.DOWN))) {
                                    return false;
                                }
                                if (this.isStairBad(nextcurrent, direction)) {
                                    return false;
                                }
                                location.add(1.0, 0.0, 0.0);
                                break;
                            }
                            if (this.isStairBad(nextcurrent, direction)) {
                                return false;
                            }
                            block = nextcurrent;
                            location.add(1.0, 0.0, 0.0);
                        }
                    }
                    if (this.isClosed(abc = block.getRelative(BlockFace.EAST).getRelative(BlockFace.UP)) || PearlUtil.isCritBlock(abc)) {
                        if (!PearlUtil.isCritblock(block.getType()) || qe) {
                            return b;
                        }
                        location.add(1.5, -0.5, 0.0);
                        this.setToBlock(location);
                    }
                }
                if (direction.equals("SE") && PearlUtil.customTransparent(east) && PearlUtil.customTransparent(south)) {
                    return false;
                }
                if (direction.equals("NE") && PearlUtil.customTransparent(east) && PearlUtil.customTransparent(north)) {
                    return false;
                }
                if (direction.equals("NE") && diagonal) {
                    if (PearlUtil.diagonalPearl(south.getType()) || PearlUtil.diagonalPearl(west.getType())) {
                        if (!PearlUtil.customTransparent(north)) {
                            location.setZ(loc.add(0.0, 0.0, -1.0).getZ());
                            location.setX(loc.getX() + 0.5);
                            location.setZ(loc.getZ() + 0.5);
                            this.isEdited = true;
                            return true;
                        }
                        location.setX(loc.add(1.0, 0.0, 0.0).getX());
                        location.setX(loc.getX() + 0.5);
                        location.setZ(loc.getZ() + 0.5);
                        this.isEdited = true;
                        return true;
                    }
                } else if (direction.equals("SE") && diagonal && (PearlUtil.diagonalPearl(north.getType()) || PearlUtil.diagonalPearl(west.getType()))) {
                    if (!PearlUtil.customTransparent(south)) {
                        location.setZ(loc.add(0.0, 0.0, 1.0).getZ());
                        location.setX(loc.getX() + 0.5);
                        location.setZ(loc.getZ() + 0.5);
                        this.isEdited = true;
                        return true;
                    }
                    location.setX(loc.add(1.0, 0.0, 0.0).getX());
                    location.setX(loc.getX() + 0.5);
                    location.setZ(loc.getZ() + 0.5);
                    this.isEdited = true;
                    return true;
                }
                if (!this.isEdited) {
                    location.setX((double) location.getBlockX() + 0.5);
                    location.setZ((double) location.getBlockZ() + 0.5);
                    this.isEdited = true;
                }
                return true;
            }
            if (direction.contains("W")) {
                if (direction.equals("W")) {
                    org.bukkit.block.Block abc;
                    if (stairFacing && blockface != null && blockface != BlockFace.SOUTH && blockface != BlockFace.NORTH && blockface != BlockFace.EAST) {
                        return false;
                    }
                    boolean qe = false;
                    if (!PearlUtil.thruEnabled(west.getType()) && (PearlUtil.customTransparent(west) || !this.ar && PearlUtil.customTransparent(west.getRelative(BlockFace.DOWN)))) {
                        if (i) {
                            location.add(-1.0, 0.0, 0.0);
                        }
                        qe = true;
                    }
                    if (!qe) {
                        for (int ia = 0; ia < PearlConfig.maxTeleportBlocks.getValue(); ++ia) {
                            org.bukkit.block.Block nextcurrent = block.getRelative(BlockFace.WEST);
                            if (!PearlUtil.thruEnabled(nextcurrent.getType())) continue;
                            org.bukkit.block.Block l = nextcurrent.getRelative(BlockFace.WEST);
                            if (!PearlUtil.thruEnabled(l.getType())) {
                                if (PearlUtil.customTransparent(l) || !this.ar && l.getRelative(BlockFace.UP).getType().isSolid() && PearlUtil.customTransparent(l.getRelative(BlockFace.DOWN))) {
                                    return false;
                                }
                                if (this.isStairBad(nextcurrent, direction)) {
                                    return false;
                                }
                                location.add(-1.0, 0.0, 0.0);
                                break;
                            }
                            if (this.isStairBad(nextcurrent, direction)) {
                                return false;
                            }
                            block = nextcurrent;
                            location.add(-1.0, 0.0, 0.0);
                        }
                    }
                    if (this.isClosed(abc = block.getRelative(BlockFace.WEST).getRelative(BlockFace.UP)) || PearlUtil.isCritBlock(abc)) {
                        if (!PearlUtil.isCritblock(block.getType()) || qe) {
                            return b;
                        }
                        location.add(-1.5, -0.5, 0.0);
                        this.setToBlock(location);
                    }
                }
                if (direction.equals("SW") ? PearlUtil.customTransparent(west) && PearlUtil.customTransparent(south) : direction.equals("NW") && PearlUtil.customTransparent(west) && PearlUtil.customTransparent(north)) {
                    return false;
                }
                if (direction.equals("NW") && diagonal) {
                    if (PearlUtil.diagonalPearl(east.getType()) || PearlUtil.diagonalPearl(south.getType())) {
                        if (!PearlUtil.customTransparent(north)) {
                            location.setZ(loc.add(0.0, 0.0, -1.0).getZ());
                            location.setX(loc.getX() + 0.5);
                            location.setZ(loc.getZ() + 0.5);
                            this.isEdited = true;
                            return true;
                        }
                        location.setX(loc.add(-1.0, 0.0, 0.0).getX());
                        location.setX(loc.getX() + 0.5);
                        location.setZ(loc.getZ() + 0.5);
                        this.isEdited = true;
                        return true;
                    }
                } else if (direction.equals("SW") && diagonal && (PearlUtil.diagonalPearl(north.getType()) || PearlUtil.diagonalPearl(east.getType()))) {
                    if (!PearlUtil.customTransparent(south)) {
                        location.setZ(loc.add(0.0, 0.0, 1.0).getZ());
                        location.setX(loc.getX() + 0.5);
                        location.setZ(loc.getZ() + 0.5);
                        this.isEdited = true;
                        return true;
                    }
                    location.setX(loc.add(-1.0, 0.0, 0.0).getX());
                    location.setX(loc.getX() + 0.5);
                    location.setZ(loc.getZ() + 0.5);
                    this.isEdited = true;
                    return true;
                }
                if (!this.isEdited) {
                    location.setX((double) location.getBlockX() + 0.5);
                    location.setZ((double) location.getBlockZ() + 0.5);
                    this.isEdited = true;
                }
                return true;
            }
            if (direction.equals("N")) {
                org.bukkit.block.Block abc;
                if (stairFacing && blockface != null && blockface != BlockFace.EAST && blockface != BlockFace.WEST && blockface != BlockFace.SOUTH) {
                    return false;
                }
                boolean qe = false;
                if (!PearlUtil.thruEnabled(north.getType()) && (PearlUtil.customTransparent(north) || !this.ar && PearlUtil.customTransparent(north.getRelative(BlockFace.DOWN)))) {
                    if (i) {
                        location.add(0.0, 0.0, -1.0);
                    }
                    qe = true;
                }
                if (!qe) {
                    for (int ia = 0; ia < PearlConfig.maxTeleportBlocks.getValue(); ++ia) {
                        org.bukkit.block.Block nextcurrent = block.getRelative(BlockFace.NORTH);
                        if (!PearlUtil.thruEnabled(nextcurrent.getType())) continue;
                        org.bukkit.block.Block l = nextcurrent.getRelative(BlockFace.NORTH);
                        if (!PearlUtil.thruEnabled(l.getType())) {
                            if (PearlUtil.customTransparent(l) || !this.ar && l.getRelative(BlockFace.UP).getType().isSolid() && PearlUtil.customTransparent(l.getRelative(BlockFace.DOWN))) {
                                return false;
                            }
                            if (this.isStairBad(nextcurrent, direction)) {
                                return false;
                            }
                            location.add(0.0, 0.0, -1.0);
                            break;
                        }
                        if (this.isStairBad(nextcurrent, direction)) {
                            return false;
                        }
                        block = nextcurrent;
                        location.add(0.0, 0.0, -1.0);
                    }
                }
                if (this.isClosed(abc = block.getRelative(BlockFace.NORTH).getRelative(BlockFace.UP)) || PearlUtil.isCritBlock(abc)) {
                    if (!PearlUtil.isCritblock(block.getType()) || qe) {
                        return b;
                    }
                    location.add(0.0, -0.5, -1.5);
                    this.setToBlock(location);
                }
                if (!this.isEdited) {
                    location.setX((double) location.getBlockX() + 0.5);
                    location.setZ((double) location.getBlockZ() + 0.5);
                    this.isEdited = true;
                }
                return true;
            }
            if (direction.equals("S")) {
                if (stairFacing && blockface != null && blockface != BlockFace.EAST && blockface != BlockFace.WEST) {
                    return false;
                }
                boolean qe = false;
                if (!PearlUtil.thruEnabled(south.getType()) && (PearlUtil.customTransparent(south) || !this.ar && PearlUtil.customTransparent(south.getRelative(BlockFace.DOWN)))) {
                    if (i) {
                        location.add(0.0, 0.0, 1.0);
                    }
                    qe = true;
                }
                for (int ia = 0; ia < PearlConfig.maxTeleportBlocks.getValue(); ++ia) {
                    org.bukkit.block.Block nextcurrent = block.getRelative(BlockFace.SOUTH);
                    if (!PearlUtil.thruEnabled(nextcurrent.getType())) continue;
                    org.bukkit.block.Block l = nextcurrent.getRelative(BlockFace.SOUTH);
                    if (!PearlUtil.thruEnabled(l.getType())) {
                        if (PearlUtil.customTransparent(l) || !this.ar && l.getRelative(BlockFace.UP).getType().isSolid() && PearlUtil.customTransparent(l.getRelative(BlockFace.DOWN))) {
                            return false;
                        }
                        if (this.isStairBad(nextcurrent, direction)) {
                            return false;
                        }
                        location.add(0.0, 0.0, 1.0);
                        break;
                    }
                    if (this.isStairBad(nextcurrent, direction)) {
                        return false;
                    }
                    block = nextcurrent;
                    location.add(0.0, 0.0, 1.0);
                }
                org.bukkit.block.Block abc = block.getRelative(BlockFace.SOUTH).getRelative(BlockFace.UP);
                if (this.isClosed(abc) || PearlUtil.isCritBlock(abc)) {
                    if (!PearlUtil.isCritblock(block.getType()) || qe) {
                        return b;
                    }
                    location.add(0.0, -0.5, 1.5);
                    this.setToBlock(location);
                }
                if (!this.isEdited) {
                    location.setX((double) location.getBlockX() + 0.5);
                    location.setZ((double) location.getBlockZ() + 0.5);
                    this.isEdited = true;
                }
                return true;
            }
        }
        return true;
    }

    private boolean isClosed(org.bukkit.block.Block b) {
        String t = b.getType().toString();
        return (t.equals("IRON_TRAPDOOR") || t.equals("TRAP_DOOR")) && ((TrapDoor) b.getState().getData()).isOpen();
    }

    protected org.bukkit.block.Block getThruBlock(Location location, Player player) {
        block89:
        {
            org.bukkit.block.Block block = location.getBlock();
            Location pLoc = player.getLocation();
            String dr = PearlUtil.direction(pLoc);
            org.bukkit.Material mat = block.getType();
            org.bukkit.block.Block down = block.getRelative(BlockFace.DOWN);
            org.bukkit.block.Block west = block.getRelative(BlockFace.WEST);
            org.bukkit.block.Block east = block.getRelative(BlockFace.EAST);
            org.bukkit.block.Block north = block.getRelative(BlockFace.NORTH);
            org.bukkit.block.Block south = block.getRelative(BlockFace.SOUTH);
            org.bukkit.Material eastType = east.getType();
            org.bukkit.Material westType = west.getType();
            org.bukkit.Material northType = north.getType();
            org.bukkit.Material southType = south.getType();
            if (!this.distance(block, pLoc, 6.0)) break block89;
            if (PearlUtil.thruEnabled(mat)) {
                switch (dr) {
                    case "SE":
                        if (PearlUtil.thruEnabled(eastType)) {
                            return east;
                        }
                        if (PearlUtil.thruEnabled(southType)) {
                            return south;
                        }
                        break;
                    case "NE":
                        if (PearlUtil.thruEnabled(eastType)) {
                            return east;
                        }
                        if (PearlUtil.thruEnabled(northType)) {
                            return north;
                        }
                        break;
                    case "SW":
                        if (PearlUtil.thruEnabled(westType)) {
                            return west;
                        }
                        if (PearlUtil.thruEnabled(southType)) {
                            return south;
                        }
                        break;
                    case "NW":
                        if (PearlUtil.thruEnabled(westType)) {
                            return west;
                        }
                        if (PearlUtil.thruEnabled(northType)) {
                            return north;
                        }
                        break;
                }
                return block;
            }
            if (PearlUtil.customTransparent(block)) break block89;
            org.bukkit.block.Block q = player.getTargetBlock((Set<org.bukkit.Material>) null, 4);
            if (!PearlUtil.customTransparent(down)) {
                org.bukkit.block.Block tBlock = player.getTargetBlock((Set<org.bukkit.Material>) null, 1);
                if (PearlConfig.hitBlockTeleport.getValue()) {
                    org.bukkit.block.Block a;
                    if (dr.equals("E")) {
                        org.bukkit.block.Block a2 = down.getRelative(BlockFace.EAST);
                        if (PearlUtil.thruEnabled(a2.getType()) && tBlock.getType() == a2.getType()) {
                            if (this.isStairBad(a2, dr)) {
                                return null;
                            }
                            location.add(0.5, 0.0, 0.0);
                            location.setY(a2.getY());
                            return a2;
                        }
                    } else if (dr.equals("W")) {
                        org.bukkit.block.Block a3 = down.getRelative(BlockFace.WEST);
                        if (PearlUtil.thruEnabled(a3.getType()) && tBlock.getType() == a3.getType()) {
                            if (this.isStairBad(a3, dr)) {
                                return null;
                            }
                            location.add(-0.5, 0.0, 0.0);
                            location.setY(a3.getY());
                            return a3;
                        }
                    } else if (dr.equals("N")) {
                        org.bukkit.block.Block a4 = down.getRelative(BlockFace.NORTH);
                        if (PearlUtil.thruEnabled(a4.getType()) && tBlock.getType() == a4.getType()) {
                            if (this.isStairBad(a4, dr)) {
                                return null;
                            }
                            location.setY(a4.getY());
                            location.add(0.0, 0.0, -0.5);
                            return a4;
                        }
                    } else if (dr.equals("S") && PearlUtil.thruEnabled((a = down.getRelative(BlockFace.SOUTH)).getType()) && tBlock.getType() == a.getType()) {
                        if (this.isStairBad(a, dr)) {
                            return null;
                        }
                        location.add(0.0, 0.0, 0.5);
                        location.setY(a.getY());
                        return a;
                    }
                }
            }
            if ((q.getType().toString().contains("WALL") || q.getType().toString().equals("IRON_TRAPDOOR") || q.getType().toString().equals("TRAP_DOOR")) && !PearlUtil.customTransparent(q.getRelative(BlockFace.UP)) && PearlUtil.getBehind(dr) != null && !PearlUtil.customTransparent(q.getRelative(PearlUtil.getBehind(dr)).getRelative(BlockFace.UP)) && q.getRelative(PearlUtil.getBehind(dr)).getRelative(BlockFace.UP).getLocation().add(0.5, 0.0, 0.5).distance(pLoc) <= 2.0) {
                if (dr.equals("W") || dr.equals("E")) {
                    this.ar = true;
                    if (dr.equals("E")) {
                        location.setX(location.getX() + 0.7);
                    } else {
                        location.setX(location.getX() - 0.7);
                    }
                    return q;
                }
                this.ar = true;
                if (dr.equals("N")) {
                    location.setZ(location.getZ() - 0.7);
                } else {
                    location.setZ(location.getZ() + 0.7);
                }
                return q;
            }
            if (down.getType() == Material.AIR) break block89;
            switch (dr) {
                case "SE": {
                    double d = PearlConfig.crossPearlMoveHelper.getValue();
                    if (this.isCannable(east, location)) {
                        if (!PearlUtil.thruEnabled(block.getRelative(BlockFace.SOUTH_EAST).getType()) && PearlUtil.crossPearl(east.getType()) && !south.getType().toString().contains("FENCE_GATE")) {
                            location.setZ(location.getZ() + d);
                            location.setX(location.getX() + d);
                            this.crosspearl = true;
                            this.isEdited = true;
                            return east;
                        }
                        return block.getRelative(BlockFace.SOUTH_EAST);
                    }
                    if (this.isCannable(south, location)) {
                        if (!PearlUtil.thruEnabled(block.getRelative(BlockFace.SOUTH_EAST).getType()) && PearlUtil.crossPearl(south.getType()) && !east.getType().toString().contains("FENCE_GATE")) {
                            location.setZ(location.getZ() + d);
                            location.setX(location.getX() + d);
                            this.crosspearl = true;
                            this.isEdited = true;
                            return south;
                        }
                        return block.getRelative(BlockFace.SOUTH_EAST);
                    }
                    break;
                }
                case "NE": {
                    double d = PearlConfig.crossPearlMoveHelper.getValue();
                    if (this.isCannable(north, location)) {
                        if (!PearlUtil.thruEnabled(block.getRelative(BlockFace.NORTH_EAST).getType()) && PearlUtil.crossPearl(north.getType()) && !east.getType().toString().contains("FENCE_GATE")) {
                            location.setZ(location.getZ() - d);
                            location.setX(location.getX() + d);
                            this.crosspearl = true;
                            this.isEdited = true;
                            return north;
                        }
                        return block.getRelative(BlockFace.NORTH_EAST);
                    }
                    if (this.isCannable(east, location)) {
                        if (!PearlUtil.thruEnabled(block.getRelative(BlockFace.NORTH_EAST).getType()) && PearlUtil.crossPearl(east.getType()) && !north.getType().toString().contains("FENCE_GATE")) {
                            location.setZ(location.getZ() - d);
                            location.setX(location.getX() + d);
                            this.crosspearl = true;
                            this.isEdited = true;
                            return east;
                        }
                        return block.getRelative(BlockFace.NORTH_EAST);
                    }
                    break;
                }
                case "NW": {
                    double d = PearlConfig.crossPearlMoveHelper.getValue();
                    if (this.isCannable(west, location)) {
                        if (!PearlUtil.thruEnabled(block.getRelative(BlockFace.NORTH_WEST).getType()) && PearlUtil.crossPearl(west.getType()) && !north.getType().toString().contains("FENCE_GATE")) {
                            location.setZ(location.getZ() - d);
                            location.setX(location.getX() - d);
                            this.crosspearl = true;
                            this.isEdited = true;
                            return west;
                        }
                        return block.getRelative(BlockFace.NORTH_WEST);
                    }
                    if (this.isCannable(north, location)) {
                        if (!PearlUtil.thruEnabled(block.getRelative(BlockFace.NORTH_WEST).getType()) && PearlUtil.crossPearl(north.getType()) && !west.getType().toString().contains("FENCE_GATE")) {
                            location.setZ(location.getZ() - d);
                            location.setX(location.getX() - d);
                            this.crosspearl = true;
                            this.isEdited = true;
                            return north;
                        }
                        return block.getRelative(BlockFace.NORTH_WEST);
                    }
                    break;
                }
                case "SW": {
                    double d = PearlConfig.crossPearlMoveHelper.getValue();
                    if (this.isCannable(south, location)) {
                        if (!PearlUtil.thruEnabled(block.getRelative(BlockFace.SOUTH_WEST).getType()) && PearlUtil.crossPearl(south.getType()) && !west.getType().toString().contains("FENCE_GATE")) {
                            location.setZ(location.getZ() + d);
                            location.setX(location.getX() - d);
                            this.crosspearl = true;
                            this.isEdited = true;
                            return south;
                        }
                        return block.getRelative(BlockFace.SOUTH_WEST);
                    }
                    if (this.isCannable(west, location)) {
                        if (!PearlUtil.thruEnabled(block.getRelative(BlockFace.SOUTH_WEST).getType()) && PearlUtil.crossPearl(west.getType()) && !south.getType().toString().contains("FENCE_GATE")) {
                            location.setZ(location.getZ() + d);
                            location.setX(location.getX() - d);
                            this.crosspearl = true;
                            this.isEdited = true;
                            return west;
                        }
                        return block.getRelative(BlockFace.SOUTH_WEST);
                    }
                    break;
                }
            }
            if (!PearlConfig.beforeBlockTeleport.getValue()) break block89;
            switch (dr) {
                case "E": {
                    if (!PearlUtil.thruEnabled(eastType) || !this.distance(east, location, 0.8)) break;
                    if (this.isStairBad(east, dr)) {
                        return null;
                    }
                    if (!PearlUtil.customTransparent(east.getRelative(BlockFace.DOWN))) break;
                    location.setX(location.getX() + 0.3);
                    return east;
                }
                case "W": {
                    if (!PearlUtil.thruEnabled(westType) || !this.distance(west, location, 0.8)) break;
                    if (this.isStairBad(west, dr)) {
                        return null;
                    }
                    if (!PearlUtil.customTransparent(west.getRelative(BlockFace.DOWN))) break;
                    location.setX(location.getX() - 0.3);
                    return west;
                }
                case "N": {
                    if (!PearlUtil.thruEnabled(northType) || !this.distance(north, location, 0.8)) break;
                    if (this.isStairBad(north, dr)) {
                        return null;
                    }
                    if (!PearlUtil.customTransparent(north.getRelative(BlockFace.DOWN))) break;
                    location.setZ(location.getZ() - 0.3);
                    return north;
                }
                case "S": {
                    if (!PearlUtil.thruEnabled(southType) || !this.distance(south, location, 0.8)) break;
                    if (this.isStairBad(south, dr)) {
                        return null;
                    }
                    if (!PearlUtil.customTransparent(south.getRelative(BlockFace.DOWN))) break;
                    location.setZ(location.getZ() + 0.3);
                    return south;
                }
            }
        }
        return null;
    }

    private List<BlockFace> getBFByDirection(String d) {
        ArrayList<BlockFace> l = new ArrayList<>();
        switch (d) {
            case "E":
                l.add(BlockFace.EAST);
                return l;
            case "N":
                l.add(BlockFace.NORTH);
                return l;
            case "W":
                l.add(BlockFace.WEST);
                return l;
            case "S":
                l.add(BlockFace.SOUTH);
                return l;
            case "NW":
                l.add(BlockFace.NORTH);
                l.add(BlockFace.WEST);
                return l;
            case "SW":
                l.add(BlockFace.SOUTH);
                l.add(BlockFace.WEST);
                return l;
            case "NE":
                l.add(BlockFace.NORTH);
                l.add(BlockFace.EAST);
                return l;
            case "SE":
                l.add(BlockFace.SOUTH);
                l.add(BlockFace.EAST);
                return l;
        }
        return l;
    }

    public void refundPearl(Player player) {
        if (PearlConfig.glitchReturnPearl.getValue()) {
            player.getInventory().addItem(new ItemStack(Material.ENDER_PEARL));
            player.updateInventory();
        }

        String message = PearlConfig.glitchReturnMessage.getValue(), consoleCommand = PearlConfig.glitchReturnCommand.getValue();

        if (message != null && !message.isEmpty()) {
            player.sendMessage(message);
        }

        if (consoleCommand != null && !consoleCommand.isEmpty()) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), consoleCommand.replace("%player%", player.getName()));
        }

        if (PlayerPearlRefundEvent.getHandlerList().getRegisteredListeners().length != 0) {
            Bukkit.getPluginManager().callEvent(new PlayerPearlRefundEvent(player));
        }
    }

    private boolean isntDiagonal(String d) {
        return d.equals("W") || d.equals("S") || d.equals("E") || d.equals("N");
    }

    private boolean isStairBad(org.bukkit.block.Block block, String dr) {
        boolean u = PearlUtil.isStairs(block.getType());
        BlockFace m = null;
        if (u) {
            Stairs t = (Stairs) block.getState().getData();
            m = t.getFacing();
        }
        if (u && m != null) {
            if (dr.equals("E") && (m == BlockFace.WEST || m == BlockFace.EAST)) {
                this.isEdited = true;
                return true;
            }
            if (dr.equals("W") && (m == BlockFace.WEST || m == BlockFace.EAST)) {
                this.isEdited = true;
                return true;
            }
            if (dr.equals("N") && (m == BlockFace.NORTH || m == BlockFace.SOUTH)) {
                this.isEdited = true;
                return true;
            }
            if (dr.equals("S") && (m == BlockFace.NORTH || m == BlockFace.SOUTH)) {
                this.isEdited = true;
                return true;
            }
        }
        return false;
    }

    private boolean isCannable(org.bukkit.block.Block b, Location l) {
        if (this.distance(b, l, 1.0)) {
            return PearlUtil.thruEnabled(b.getType());
        }
        return false;
    }

    private void setToBlock(Location l) {
        l.setX((double) l.getBlockX() + 0.5);
        l.setY(l.getBlockY());
        l.setZ((double) l.getBlockZ() + 0.5);
    }

    protected void addToLocation(String d, Location location) {
        switch (d) {
            case "E": {
                location.setX(location.getX() + 1.0);
                break;
            }
            case "W": {
                location.setX(location.getX() - 1.0);
                break;
            }
            case "N": {
                location.setZ(location.getZ() - 1.0);
                break;
            }
            case "S": {
                location.setZ(location.getZ() + 1.0);
            }
        }
    }

    private boolean distance(org.bukkit.block.Block b, Location l, double d) {
        return b.getLocation().clone().add(0.5, 0.0, 0.5).distance(l) <= d;
    }
}