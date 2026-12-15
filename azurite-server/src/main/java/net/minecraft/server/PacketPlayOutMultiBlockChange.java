package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

/**
 * @since 12/2/2017
 */
public class PacketPlayOutMultiBlockChange implements Packet<PacketListenerPlayOut> {
	public ChunkCoordIntPair a;
	public MultiBlockChangeInfo[] b;

	public PacketPlayOutMultiBlockChange() {
	}

	public PacketPlayOutMultiBlockChange(int var1, short[] var2, Chunk var3) {
		this.a = new ChunkCoordIntPair(var3.locX, var3.locZ);
		this.b = new MultiBlockChangeInfo[var1];

		for (int var4 = 0; var4 < this.b.length; ++var4) {
			this.b[var4] = new MultiBlockChangeInfo(var2[var4], var3);
		}

	}

	public void a(PacketDataSerializer var1) throws IOException {
		this.a = new ChunkCoordIntPair(var1.readInt(), var1.readInt());
		this.b = new MultiBlockChangeInfo[var1.e()];

		for (int var2 = 0; var2 < this.b.length; ++var2) {
			this.b[var2] = new MultiBlockChangeInfo(var1.readShort(), Block.d.a(var1.e()));
		}

	}

	public void b(PacketDataSerializer var1) throws IOException {
		var1.writeInt(this.a.x);
		var1.writeInt(this.a.z);
		var1.b(this.b.length);
		for (MultiBlockChangeInfo var5 : b) {
			var1.writeShort(var5.b());
			var1.b(Block.d.b(var5.c()));
		}

	}

	@Override
	public int getSize() {
		int size = 4 + 4 + ProtocolUtils.varIntBytes(this.b.length);

		for (MultiBlockChangeInfo var5 : b) {
			size += 2 + ProtocolUtils.varIntBytes(Block.d.b(var5.c()));
		}

		return size;
	}

	@Override
	public int getId() {
		return 0x22;
	}

	public void a(PacketListenerPlayOut var1) {
		var1.a(this);
	}

	public class MultiBlockChangeInfo {
		private final short b;
		private final IBlockData c;

		public MultiBlockChangeInfo(short var2, IBlockData var3) {
			this.b = var2;
			this.c = var3;
		}

		public MultiBlockChangeInfo(short var2, Chunk var3) {
			this.b = var2;
			this.c = var3.getBlockData(this.a());
		}

		public BlockPosition a() {
			return new BlockPosition(PacketPlayOutMultiBlockChange.this.a.a(this.b >> 12 & 15, this.b & 255, this.b >> 8 & 15));
		}

		public short b() {
			return this.b;
		}

		public IBlockData c() {
			return this.c;
		}

	}
}
