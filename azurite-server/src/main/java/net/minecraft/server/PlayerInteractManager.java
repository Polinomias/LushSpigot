package net.minecraft.server;

import dev.azurite.spigot.configs.AzuriteConfig;
import dev.imanity.antixray.sdk.AntiXrayAdapter;
import dev.imanity.antixray.sdk.AntiXraySDK;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.entity.CraftItem;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.entity.Item;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemsEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;
// CraftBukkit end

public class PlayerInteractManager {

    public World world;
    public EntityPlayer player;
    // CraftBukkit start
    public boolean interactResult = false;
    public boolean firedInteract = false;
    private WorldSettings.EnumGamemode gamemode;
    private boolean d;
    private int lastDigTick;
    private BlockPosition f;
    private int currentTick;
    private boolean h;
    private BlockPosition i;
    private int j;
    private int k;

    public PlayerInteractManager(World world) {
        this.gamemode = WorldSettings.EnumGamemode.NOT_SET;
        this.f = BlockPosition.ZERO;
        this.i = BlockPosition.ZERO;
        this.k = -1;
        this.world = world;
    }

    public WorldSettings.EnumGamemode getGameMode() {
        return this.gamemode;
    }

    public void setGameMode(WorldSettings.EnumGamemode worldsettings_enumgamemode) {
        this.gamemode = worldsettings_enumgamemode;
        worldsettings_enumgamemode.a(this.player.abilities);
        this.player.updateAbilities();
        // Azurite - This optimizes logins a ton.
        this.player.server.getPlayerList().sendAllLazily(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.UPDATE_GAME_MODE, this.player), this.player);
    }

    public boolean c() {
        return this.gamemode.e();
    }

    public boolean isCreative() {
        return this.gamemode.d();
    }

    public void b(WorldSettings.EnumGamemode worldsettings_enumgamemode) {
        if (this.gamemode == WorldSettings.EnumGamemode.NOT_SET) {
            this.gamemode = worldsettings_enumgamemode;
        }

        this.setGameMode(this.gamemode);
    }

    public void a() {
        this.currentTick = MinecraftServer.currentTick; // CraftBukkit;
        float f;
        int i;

        if (this.h) {
            int x = this.i.getX(), y = this.i.getY(), z = this.i.getZ();
            Chunk ch = world.getChunkAtWorldCoords(x, z);
            IBlockData iblockdata = world.getType(ch, x, y, z, true);

            if (iblockdata.getBlock().getMaterial() == Material.AIR) {
                this.h = false;
            } else {
                f = iblockdata.getBlock().getDamage(this.player, this.player.world, this.i) * (float) ((currentTick - this.j) + 1);
                i = (int) (f * 10.0F);
                if (i != this.k) {
                    this.world.c(this.player.getId(), this.i, i);
                    this.k = i;
                }

                if (f >= 1.0F) {
                    this.h = false;
                    this.breakBlock(ch.bukkitChunk.getBlock(x, y, z), iblockdata, ch, this.i);
                }
            }
        } else if (this.d) {
            int x = this.f.getX(), y = this.f.getY(), z = this.f.getZ();
            Block block1 = this.world.getType(x, y, z, true).getBlock();

            if (block1.getMaterial() == Material.AIR) {
                this.world.c(this.player.getId(), this.f, -1);
                this.k = -1;
                this.d = false;
            } else {
                f = block1.getDamage(this.player, this.player.world, this.i) * (float) ((this.currentTick - this.lastDigTick) + 1);
                i = (int) (f * 10.0F);
                if (i != this.k) {
                    this.world.c(this.player.getId(), this.f, i);
                    this.k = i;
                }
            }
        }

    }

    // Vortex start - obf helper
    public void a(BlockPosition blockposition, EnumDirection enumdirection) {
        a(world.getChunkAtWorldCoords(blockposition), blockposition, enumdirection);
    }

    private boolean c(BlockPosition blockposition) {
        Chunk chunk = world.getChunkAtWorldCoords(blockposition);
        return c(chunk, world.getType(chunk, blockposition), blockposition);
    }

    public boolean breakBlock(BlockPosition blockposition) {
        Chunk chunk = world.getChunkAtWorldCoords(blockposition);
        IBlockData iblockdata = world.getType(chunk, blockposition);
        return breakBlock(chunk.bukkitChunk.getBlock(blockposition.getX(), blockposition.getY(), blockposition.getZ()), iblockdata, chunk, blockposition);
    }

    public void a(BlockPosition blockposition) {
        Chunk chunk = world.getChunkAtWorldCoords(blockposition);
        a(chunk, world.getType(chunk, blockposition), blockposition);
    }
    // Vortex end

    public void a(Chunk ch, BlockPosition blockposition, EnumDirection enumdirection) {
        // CraftBukkit start

        // Imanity start - AntiXraySDK integration
        AntiXrayAdapter adapter = AntiXraySDK.getAdapter();
        if (adapter != null) {
            adapter.callPlayerLeftClickBlock(player.world.getWorld(), player.getBukkitEntity(), blockposition.getX(), blockposition.getY(), blockposition.getZ());
        }
        // Imanity end

        org.bukkit.block.Block bukkitBlock = ch.bukkitChunk.getBlock(blockposition.getX(), blockposition.getY(), blockposition.getZ());

        PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK, bukkitBlock, blockposition, enumdirection, this.player.inventory.getItemInHand(), false);
        IBlockData blockdata = world.getType(ch, blockposition);

        if (event.isCancelled()) {
            // Let the client know the block still exists
            player.playerConnection.sendPacket(new PacketPlayOutBlockChange(blockposition, blockdata));
            // Update any tile entity data for this block
            TileEntity tileentity = world.getTileEntity(ch, blockposition, blockdata.getBlock());
            if (tileentity != null) {
                this.player.playerConnection.sendPacket(tileentity.getUpdatePacket());
            }
            return;
        }

        // CraftBukkit end
        if (this.isCreative()) {
            if (!this.world.douseFire(null, blockposition, enumdirection)) {
                this.breakBlock(bukkitBlock, blockdata, ch, blockposition);
            }
        } else {
            if (this.gamemode.c()) {
                if (this.gamemode == WorldSettings.EnumGamemode.SPECTATOR) {
                    return;
                }

                if (!this.player.cn()) {
                    ItemStack itemstack = this.player.bZ();

                    if (itemstack == null || !itemstack.c(blockdata.getBlock())) {
                        return;
                    }
                }
            }

            // this.world.douseFire((EntityHuman) null, blockposition, enumdirection); //
            // CraftBukkit - Moved down
            this.lastDigTick = this.currentTick;
            float f = 1.0F;

            // CraftBukkit start - Swings at air do *NOT* exist.
            if (event.useInteractedBlock() == Event.Result.DENY) {
                // If we denied a door from opening, we need to send a correcting update to the
                // client, as it already opened the door.
                if (blockdata.getBlock() == Blocks.WOODEN_DOOR) {
                    // For some reason *BOTH* the bottom/top part have to be marked updated.
                    boolean bottom = blockdata.get(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER;
                    player.playerConnection.sendPacket(new PacketPlayOutBlockChange(blockposition, blockdata));
                    player.playerConnection.sendPacket(new PacketPlayOutBlockChange(world, bottom ? blockposition.up() : blockposition.down()));
                } else if (blockdata.getBlock() == Blocks.TRAPDOOR) {
                    player.playerConnection.sendPacket(new PacketPlayOutBlockChange(blockposition, blockdata));
                }
            } else if (blockdata.getBlock().getMaterial() != Material.AIR) {
                blockdata.getBlock().attack(this.world, blockposition, this.player);
                f = blockdata.getBlock().getDamage(this.player, this.player.world, blockposition);
                // Allow fire punching to be blocked
                this.world.douseFire(null, blockposition, enumdirection);
            }

            if (event.useItemInHand() == Event.Result.DENY) {
                // If we 'insta destroyed' then the client needs to be informed.
                if (f >= 1.0f) {
                    player.playerConnection.sendPacket(new PacketPlayOutBlockChange(blockposition, blockdata));
                }
                return;
            }
            org.bukkit.event.block.BlockDamageEvent blockEvent = CraftEventFactory.callBlockDamageEvent(this.player, bukkitBlock, this.player.inventory.getItemInHand(), f >= 1.0f);

            blockdata = world.getType(ch, blockposition); // after event

            if (blockEvent.isCancelled()) {
                // Let the client know the block still exists
                player.playerConnection.sendPacket(new PacketPlayOutBlockChange(blockposition, blockdata));
                return;
            }

            if (blockEvent.getInstaBreak()) {
                f = 2.0f;
            }
            // CraftBukkit end

            if (blockdata.getBlock().getMaterial() != Material.AIR && f >= 1.0F) {
                this.breakBlock(bukkitBlock, blockdata, ch, blockposition);

                // GSpigot fix ghost blocks
                if (blockEvent.getInstaBreak()) {
                    for (int x = -1; x <= 1; x++) {
                        for (int y = -1; y <= 1; y++) {
                            for (int z = -1; z <= 1; z++) {
                                this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                            }
                        }
                    }
                }
                // GSpigot end
            } else {
                // Beanes - if the block break speed is very low, send out block change incase it was a desync
                // This is because the player could have switched slot (from sword to pickaxe)
                // The slot change is reported after the block break and after the flying packet
                // So to prevent the client from thinking the block was a insta break, send out a block change
                if (f <= 0.1F) {
                    this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(blockposition, blockdata));
                }

                this.d = true;
                this.f = blockposition;
                int i = (int) (f * 10.0F);

                this.world.c(this.player.getId(), blockposition, i);
                this.k = i;
            }

        }
        world.spigotConfig.antiXrayInstance.updateNearbyBlocks(world, blockposition); // Spigot
    }

    public void a(Chunk ch, IBlockData iblockdata, BlockPosition blockposition) {
        if (blockposition.equals(this.f)) {
            this.currentTick = MinecraftServer.currentTick; // CraftBukkit
            if (iblockdata.getBlock().getMaterial() != Material.AIR) {
                if (iblockdata.getBlock().getDamage(this.player, this.player.world, blockposition) * ((currentTick - lastDigTick) + 1) >= 0.7F) {
                    this.d = false;
                    this.world.c(this.player.getId(), blockposition, -1);
                    this.breakBlock(ch.bukkitChunk.getBlock(blockposition.getX(), blockposition.getY(), blockposition.getZ()), iblockdata, ch, blockposition);
                } else if (!this.h) {
                    this.d = false;
                    this.h = true;
                    this.i = blockposition;
                    this.j = this.lastDigTick;
                }
            }
            // CraftBukkit start - Force block reset to client
        } else {
            this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(blockposition, iblockdata));
            // CraftBukkit end
        }

    }

    public void e() {
        this.d = false;
        this.world.c(this.player.getId(), this.f, -1);
    }

    private boolean c(Chunk chunk, IBlockData iblockdata, BlockPosition blockposition) {
        iblockdata.getBlock().a(this.world, blockposition, iblockdata, this.player);
        boolean flag = this.world.setTypeAndData(chunk, blockposition, Blocks.AIR.getBlockData(), 3, true, false);
        if (flag)
            iblockdata.getBlock().postBreak(this.world, blockposition, iblockdata);
        return flag;
    }

    public boolean breakBlock(org.bukkit.block.Block bukkitBlock, IBlockData nmsData, Chunk ch, BlockPosition blockposition) {
        boolean isSwordNoBreak = this.gamemode.d() && this.player.bA() != null && this.player.bA().getItem() instanceof ItemSword;

        BlockBreakEvent event = new BlockBreakEvent(bukkitBlock, this.player.getBukkitEntity());
        // Sword + Creative mode pre-cancel
        event.setCancelled(isSwordNoBreak);

        if (!event.isCancelled() && !this.isCreative() && this.player.b(nmsData.getBlock())) {
            // Copied from block.a(World world, EntityHuman entityhuman, BlockPosition
            // blockposition, IBlockData iblockdata, TileEntity tileentity)
            if (!(nmsData.getBlock().I() && EnchantmentManager.hasSilkTouchEnchantment(this.player))) {
                event.setExpToDrop(nmsData.getBlock().getExpDrop(this.world, nmsData, EnchantmentManager.getBonusBlockLootEnchantmentLevel(this.player)));
            }
        }

        this.world.getServer().getPluginManager().callEvent(event);

        nmsData = this.world.getType(ch, blockposition);

        if (event.isCancelled()) {
            if (isSwordNoBreak)
                return false;
            player.playerConnection.sendPacket(new PacketPlayOutBlockChange(blockposition, nmsData));
            TileEntity tileEntity = world.getTileEntity(ch, blockposition, nmsData.getBlock());
            if (tileEntity != null)
                player.playerConnection.sendPacket(tileEntity.getUpdatePacket());
            return false;
        }

        // We still should notify client even if block got broken by event handler
        TileEntity tileEntity = world.getTileEntity(ch, blockposition, nmsData.getBlock());
        if (!isSwordNoBreak && tileEntity == null) {
            this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(blockposition, Blocks.AIR.getBlockData()));
        }

        // If it's broken by event
        if (nmsData.getBlock() == Blocks.AIR) return false;

        // Special case skulls, their item data comes from a tile entity
        if (nmsData.getBlock() == Blocks.SKULL && !this.isCreative()) {
            nmsData.getBlock().dropNaturally(world, blockposition, nmsData, 1.0F, 0);
            return this.c(ch, nmsData, blockposition);
        }

        if (this.gamemode.c()) {
            if (this.gamemode == WorldSettings.EnumGamemode.SPECTATOR) {
                return false;
            }

            if (!this.player.cn()) {
                ItemStack itemstack = this.player.bZ();
                if (itemstack == null || !itemstack.c(nmsData.getBlock())) {
                    return false;
                }
            }
        }

        this.world.a(this.player, 2001, blockposition, Block.getCombinedId(nmsData));
        boolean flag = c(ch, nmsData, blockposition);
        if (!isCreative()) {
            ItemStack itemstack1 = this.player.bZ();
            boolean flag1 = this.player.b(nmsData.getBlock());
            if (itemstack1 != null) {
                itemstack1.a(this.world, nmsData.getBlock(), blockposition, this.player);
                if (itemstack1.count == 0)
                    this.player.ca();
            }
            if (flag && flag1) {
                Block block = nmsData.getBlock();
                List<Item> items = new ArrayList<>(1);

                block.droppedItemsCatcher = items;
                block.a(this.world, this.player, blockposition, nmsData, tileEntity);
                block.droppedItemsCatcher = null;

                BlockDropItemsEvent dropItemsEvent = new BlockDropItemsEvent(this.world.getWorld().getBlockAt(
                        blockposition.getX(), blockposition.getY(), blockposition.getZ()),
                        this.player.getBukkitEntity(), items);

                Bukkit.getPluginManager().callEvent(dropItemsEvent);

                if (!dropItemsEvent.isCancelled() && dropItemsEvent.getToDrop() != null) {
                    for (final org.bukkit.entity.Item item : dropItemsEvent.getToDrop()) {
                        this.world.addEntity(((CraftItem) item).getHandle());
                    }
                }
            }

            if (flag) {
                nmsData.getBlock().dropExperience(this.world, blockposition, event.getExpToDrop());
            }
        }
        return flag;
    }

    public boolean useItem(EntityHuman entityhuman, World world, ItemStack itemstack) {
        if (this.gamemode == WorldSettings.EnumGamemode.SPECTATOR) {
            return false;
        } else {
            int i = itemstack.count;
            int j = itemstack.getData();
            ItemStack itemstack1 = itemstack.a(world, entityhuman);

            // Vortex - Null item use exploit patch
            if (itemstack1 == null || itemstack1 == itemstack && itemstack1.count == i && itemstack1.l() <= 0 && itemstack1.getData() == j) {
                return false;
            } else {
                entityhuman.inventory.items[entityhuman.inventory.itemInHandIndex] = itemstack1;
                if (this.isCreative()) {
                    itemstack1.count = i;
                    if (itemstack1.e()) {
                        itemstack1.setData(j);
                    }
                }

                if (itemstack1.count == 0) {
                    entityhuman.inventory.items[entityhuman.inventory.itemInHandIndex] = null;
                }

                if (!entityhuman.bS()) {
                    ((EntityPlayer) entityhuman).updateInventory(entityhuman.defaultContainer);
                }

                return true;
            }
        }
    }
    // CraftBukkit end

    public boolean interact(EntityHuman entityhuman, World world, ItemStack itemstack, BlockPosition blockposition, EnumDirection enumdirection, float f, float f1, float f2) {
        Chunk ch = world.getChunkAtWorldCoords(blockposition);
        IBlockData blockdata = world.getType(ch, blockposition);
        Block block = blockdata.getBlock();
        boolean result = false;
        if (block != Blocks.AIR) {
            boolean cancelledBlock = false;
            TileEntity tileentity = world.getTileEntity(ch, blockposition, block);
            org.bukkit.block.Block bukkitBlock = ch.bukkitChunk.getBlock(blockposition.getX(), blockposition.getY(), blockposition.getZ());

            if (this.gamemode == WorldSettings.EnumGamemode.SPECTATOR) {
                cancelledBlock = !(tileentity instanceof IInventory);
            }

            if (!entityhuman.getBukkitEntity().isOp() && itemstack != null && Block.asBlock(itemstack.getItem()) instanceof BlockCommand) {
                cancelledBlock = true;
            }

            // Azurite - Make potions launch when clicking certain blocks
            if (itemstack != null && itemstack.getData() == 16421 && block != null && AzuriteConfig.potionLaunchOnClick.getValue().contains(bukkitBlock.getType().name())) {
                cancelledBlock = true;
                this.player.playerInteractManager.useItem(this.player, this.player.world, itemstack);
            }

            PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(entityhuman, Action.RIGHT_CLICK_BLOCK, bukkitBlock, blockposition, enumdirection, itemstack, cancelledBlock);
            firedInteract = true;
            interactResult = event.useItemInHand() == Event.Result.DENY;

            if (event.useInteractedBlock() == Event.Result.DENY) {
                // If we denied a door from opening, we need to send a correcting update to the
                // client, as it already opened the door.
                if (block instanceof BlockDoor) {
                    boolean bottom = blockdata.get(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER;
                    entityhuman.sendPacket(new PacketPlayOutBlockChange(world, bottom ? blockposition.up() : blockposition.down()));
                }
                result = (event.useItemInHand() != Event.Result.ALLOW);
            } else if (this.gamemode == WorldSettings.EnumGamemode.SPECTATOR) {
                if (tileentity instanceof ITileInventory) {
                    ITileInventory itileinventory = (ITileInventory) tileentity;

                    if (itileinventory instanceof TileEntityChest && block instanceof BlockChest) {
                        itileinventory = ((BlockChest) block).f(world, blockposition);
                    }

                    if (itileinventory != null) {
                        entityhuman.openContainer(itileinventory);
                        return true;
                    }
                } else if (tileentity instanceof IInventory) {
                    entityhuman.openContainer((IInventory) tileentity);
                    return true;
                }

                return false;
            } else if (!entityhuman.isSneaking() || itemstack == null) {
                result = block.interact(world, blockposition, blockdata, entityhuman, enumdirection, f, f1, f2);
            }

            if (itemstack != null && !result && !interactResult) { // add !interactResult SPIGOT-764
                int j1 = itemstack.getData();
                int k1 = itemstack.count;
                // VortexSpigot start
                try {
                    world.interceptSounds();
                    result = itemstack.placeItem(entityhuman, world, blockposition, enumdirection, f, f1, f2);
                } finally {
                    if (result) {
                        world.sendInterceptedSounds();
                    } else {
                        world.clearInterceptedSounds();
                    }
                }
                // The item count should not decrement in Creative mode.
                if (this.isCreative()) {
                    itemstack.setData(j1);
                    itemstack.count = k1;
                }
            }
        }
        return result;
        // CraftBukkit end
    }

    public void a(WorldServer worldserver) {
        this.world = worldserver;
    }
}
