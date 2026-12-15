package net.minecraft.server;

public class BlockBeacon extends BlockContainer {

    public BlockBeacon() {
        super(Material.SHATTERABLE, MaterialMapColor.G);
        this.c(3.0F);
        this.a(CreativeModeTab.f);
    }

    // Vortex - do this on main thread
    public static void f(final World world, final BlockPosition blockposition) {
        Chunk chunk = world.getChunkAtWorldCoords(blockposition);
        BlockPosition.MutableBlockPosition mutableBlockPosition = new BlockPosition.MutableBlockPosition()
                .setValues(blockposition.getX(), blockposition.getY(), blockposition.getZ()); // Azurite

        for (int i = blockposition.getY() - 1; i >= 0; --i) {
            mutableBlockPosition.setY(i);

            if (!chunk.d(mutableBlockPosition)) {
                break;
            }

            IBlockData iblockdata = world.getType(mutableBlockPosition);

            if (iblockdata.getBlock() == Blocks.BEACON) {
                TileEntity tileentity = world.getTileEntity(blockposition);

                if (tileentity instanceof TileEntityBeacon) {
                    ((TileEntityBeacon) tileentity).m();
                    world.playBlockAction(blockposition, Blocks.BEACON, 1, 0);
                }
            }
        }
    }

    public TileEntity a(World world, int i) {
        return new TileEntityBeacon();
    }

    public boolean interact(World world, BlockPosition blockposition, IBlockData iblockdata, EntityHuman
            entityhuman, EnumDirection enumdirection, float f, float f1, float f2) {
        TileEntity tileentity = world.getTileEntity(blockposition);

        if (tileentity instanceof TileEntityBeacon) {
            entityhuman.openContainer((TileEntityBeacon) tileentity);
        }

        return true;
    }

    public boolean c() {
        return false;
    }

    public boolean d() {
        return false;
    }

    public int b() {
        return 3;
    }

    public void postPlace(World world, BlockPosition blockposition, IBlockData iblockdata, EntityLiving
            entityliving, ItemStack itemstack) {
        super.postPlace(world, blockposition, iblockdata, entityliving, itemstack);
        if (itemstack.hasName()) {
            TileEntity tileentity = world.getTileEntity(blockposition);

            if (tileentity instanceof TileEntityBeacon) {
                ((TileEntityBeacon) tileentity).a(itemstack.getName());
            }
        }

    }

    public void doPhysics(World world, BlockPosition blockposition, IBlockData iblockdata, Block block) {
        TileEntity tileentity = world.getTileEntity(blockposition);

        if (tileentity instanceof TileEntityBeacon) {
            ((TileEntityBeacon) tileentity).m();
            world.playBlockAction(blockposition, this, 1, 0);
        }

    }
}
