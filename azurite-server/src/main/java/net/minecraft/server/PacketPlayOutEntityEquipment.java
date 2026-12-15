package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutEntityEquipment implements Packet<PacketListenerPlayOut> {
    public int a;
    public int b;
    public ItemStack c;

    static NBTTagList OBFUSCATED_ENCHANTMENTS;

    static {
        OBFUSCATED_ENCHANTMENTS = new NBTTagList();
        NBTTagCompound nbttagcompound = new NBTTagCompound();
        nbttagcompound.setShort("id", (short) Enchantment.DURABILITY.id);
        nbttagcompound.setShort("lvl", Short.MIN_VALUE);
        OBFUSCATED_ENCHANTMENTS.add(nbttagcompound);
    }

    public PacketPlayOutEntityEquipment() {
    }

    public PacketPlayOutEntityEquipment(int var1, int var2, ItemStack var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3 == null ? null : var3.cloneItemStack();
    }

    public PacketPlayOutEntityEquipment(int var1, int var2, ItemStack var3, boolean obfuscate) {
        this.a = var1;
        this.b = var2;
        this.c = var3 == null ? null : var3.cloneItemStack();
        if (obfuscate && c != null) {
            boolean hadEnchants = c.hasEnchantments();
            if (c.e())
                c.setData(c.j());
            c.r();
            if (c.getTag() == null)
                c.setTag(new NBTTagCompound());
            if (hadEnchants) {
                c.getTag().set("ench", OBFUSCATED_ENCHANTMENTS);
            }
            c.count = 1;
        }
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.b = var1.readShort();
        this.c = var1.i();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(a);
        var1.writeShort(b);
        var1.a(c);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(a) + 2 + ProtocolUtils.getItemSize(c);
    }

    @Override
    public int getId() {
        return 0x04;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
