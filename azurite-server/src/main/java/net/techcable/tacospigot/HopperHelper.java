package net.techcable.tacospigot;

import dev.azurite.spigot.configs.AzuriteConfig;
import net.minecraft.server.*;
import org.bukkit.event.inventory.InventoryMoveItemEvent;

public class HopperHelper {

    public static TileEntityHopper getHopper(World world, BlockPosition pos) {
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        IBlockData iblockdata = null;
        if (world.captureTreeGeneration) {
            iblockdata = world.getCapturedBlockType(x, y, z);
        }

        if (iblockdata == null && !world.isValidLocation(x, y, z))
            return null;

        Chunk chunk = world.getChunkAtWorldCoords(x, z);
        Block block = chunk.getBlockData(x, y, z).getBlock();
        if (block != Blocks.HOPPER) return null;

        TileEntity tileEntity = world.getTileEntity(chunk, pos, block);
        if (tileEntity instanceof TileEntityHopper) {
            return (TileEntityHopper) tileEntity;
        }
        return null;
    }

    public static IInventory getInventory(World world, BlockPosition position) {
        if (!world.isValidLocation(position.getX(), position.getY(), position.getZ()))
            return null;
        Chunk chunk = world.getChunkIfLoaded(position.getX() >> 4, position.getZ() >> 4);
        if (chunk == null)
            return null;
        Block block = world.getType(chunk, position).getBlock();
        if (block instanceof BlockChest) {
            return ((BlockChest) block).f(world, position);
        } else if (block.isTileEntity()) {
            TileEntity tile = world.getTileEntity(position);

            if (tile instanceof TileEntityContainer) {
                return (IInventory) tile;
            }
        }
        return null;
    }

    // Beanes - cached hoppers
    public static IInventory getInventoryForPulling(World world, BlockPosition position, TileEntityHopper toCache) {
        if (!world.isValidLocation(position.getX(), position.getY(), position.getZ()))
            return null;
        Chunk chunk = world.getChunkIfLoaded(position.getX() >> 4, position.getZ() >> 4);
        if (chunk == null)
            return null;
        Block block = world.getType(chunk, position).getBlock();
        if (block instanceof BlockChest) {
            if (AzuriteConfig.optimizeHoppers.getValue()) {
                TileEntity tile = world.getTileEntity(position);
                ((TileEntityContainer) tile).setAsPull(toCache);
            }

            return ((BlockChest) block).f(world, position);
        } else if (block.isTileEntity()) {
            TileEntity tile = world.getTileEntity(position);

            if (AzuriteConfig.optimizeHoppers.getValue()) {
                if (tile instanceof TileEntityContainer) {
                    ((TileEntityContainer) tile).setAsPull(toCache);
                    return (IInventory) tile;
                }
            } else {
                if (tile instanceof IInventory) return (IInventory) tile;
            }
        }
        return null;
    }

    public static IInventory getInventoryForPullingOptimizedPath(World world, BlockPosition position, TileEntityHopper toCache) {
        if (!world.isValidLocation(position.getX(), position.getY(), position.getZ()))
            return null;
        Chunk chunk = world.getChunkIfLoaded(position.getX() >> 4, position.getZ() >> 4);
        if (chunk == null)
            return null;
        Block block = world.getType(chunk, position).getBlock();
        if (block instanceof BlockChest) {
            TileEntity tile = world.getTileEntity(position);
            ((TileEntityContainer) tile).setAsPull(toCache);

            return ((BlockChest) block).f(world, position);
        } else if (block.isTileEntity()) {
            TileEntity tile = world.getTileEntity(position);

            if (tile instanceof TileEntityContainer) {
                ((TileEntityContainer) tile).setAsPull(toCache);
                return (IInventory) tile;
            }
        }
        return null;
    }

    public static IInventory getInventoryForPushing(World world, BlockPosition position, TileEntityHopper toCache) {
        if (!world.isValidLocation(position.getX(), position.getY(), position.getZ()))
            return null;
        Chunk chunk = world.getChunkIfLoaded(position.getX() >> 4, position.getZ() >> 4);
        if (chunk == null)
            return null;
        Block block = world.getType(chunk, position).getBlock();
        if (block instanceof BlockChest) {
            if (AzuriteConfig.optimizeHoppers.getValue()) {
                TileEntity tile = world.getTileEntity(position);
                ((TileEntityContainer) tile).addAsPush(toCache);
            }

            return ((BlockChest) block).f(world, position);
        } else if (block.isTileEntity()) {
            TileEntity tile = world.getTileEntity(position);

            if (AzuriteConfig.optimizeHoppers.getValue()) {
                if (tile instanceof TileEntityContainer) {
                    ((TileEntityContainer) tile).addAsPush(toCache);
                    return (IInventory) tile;
                }
            } else {
                if (tile instanceof IInventory) return (IInventory) tile;
            }
        }
        return null;
    }

    public static IInventory getInventoryForPushingOptimizedPath(World world, BlockPosition position, TileEntityHopper toCache) {
        if (!world.isValidLocation(position.getX(), position.getY(), position.getZ()))
            return null;
        Chunk chunk = world.getChunkIfLoaded(position.getX() >> 4, position.getZ() >> 4);
        if (chunk == null)
            return null;
        Block block = world.getType(chunk, position).getBlock();
        if (block instanceof BlockChest) {
            TileEntity tile = world.getTileEntity(position);
            ((TileEntityContainer) tile).addAsPush(toCache);

            return ((BlockChest) block).f(world, position);
        } else if (block.isTileEntity()) {
            TileEntity tile = world.getTileEntity(position);

            if (tile instanceof TileEntityContainer) {
                ((TileEntityContainer) tile).addAsPush(toCache);
                return (IInventory) tile;
            }
        }
        return null;
    }

    public static boolean isFireInventoryMoveItemEvent(IHopper hopper) {
        return AzuriteConfig.fireHopperMoveItemEvent.getValue() && InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length > 0;
    }
}
