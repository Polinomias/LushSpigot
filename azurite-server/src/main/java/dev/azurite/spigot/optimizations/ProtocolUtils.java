// Original source: velocity
package dev.azurite.spigot.optimizations;

import dev.azurite.spigot.utils.CountingDataOutput;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.CorruptedFrameException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.server.*;
import org.bukkit.craftbukkit.inventory.CraftItemStack;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

public class ProtocolUtils {
    private static final int MAXIMUM_VARINT_SIZE = 5;
    private static final int[] VAR_INT_LENGTHS = new int[65];

    static {
        for (int i = 0; i <= 32; ++i) {
            VAR_INT_LENGTHS[i] = (int) Math.ceil((31d - (i - 1)) / 7d);
        }
        VAR_INT_LENGTHS[32] = 1; // Special case for the number 0.
    }


    /**
     * Reads a Minecraft-style VarInt from the specified {@code buf}.
     *
     * @param buf the buffer to read from
     * @return the decoded VarInt
     */
    public static int readVarInt(ByteBuf buf) {
        int readable = buf.readableBytes();
        if (readable == 0) {
            // special case for empty buffer
            throw new CorruptedFrameException("VarInt not readable");
        }

        // we can read at least one byte, and this should be a common case
        int k = buf.readByte();
        if ((k & 0x80) != 128) {
            return k;
        }

        // in case decoding one byte was not enough, use a loop to decode up to the next 4 bytes
        int maxRead = Math.min(MAXIMUM_VARINT_SIZE, readable);
        int i = k & 0x7F;
        for (int j = 1; j < maxRead; j++) {
            k = buf.readByte();
            i |= (k & 0x7F) << j * 7;
            if ((k & 0x80) != 128) {
                return i;
            }
        }
        throw new CorruptedFrameException("VarInt is invalid");
    }



    /**
     * Returns the exact byte size of {@code value} if it were encoded as a VarInt.
     *
     * @param value the value to encode
     * @return the byte size of {@code value} if encoded as a VarInt
     */
    public static int varIntBytes(int value) {
        return VAR_INT_LENGTHS[Integer.numberOfLeadingZeros(value)];
    }

    /**
     * Writes a Minecraft-style VarInt to the specified {@code buf}.
     *
     * @param buf   the buffer to read from
     * @param value the integer to write
     */
    public static void writeVarInt(ByteBuf buf, int value) {
        // Peel the one and two byte count cases explicitly as they are the most common VarInt sizes
        // that the proxy will write, to improve inlining.
        if ((value & (0xFFFFFFFF << 7)) == 0) {
            buf.writeByte(value);
        } else if ((value & (0xFFFFFFFF << 14)) == 0) {
            int w = (value & 0x7F | 0x80) << 8 | (value >>> 7);
            buf.writeShort(w);
        } else {
            writeVarIntFull(buf, value);
        }
    }

    private static void writeVarIntFull(ByteBuf buf, int value) {
        // See https://steinborn.me/posts/performance/how-fast-can-you-write-a-varint/

        // This essentially is an unrolled version of the "traditional" VarInt encoding.
        if ((value & (0xFFFFFFFF << 7)) == 0) {
            buf.writeByte(value);
        } else if ((value & (0xFFFFFFFF << 14)) == 0) {
            int w = (value & 0x7F | 0x80) << 8 | (value >>> 7);
            buf.writeShort(w);
        } else if ((value & (0xFFFFFFFF << 21)) == 0) {
            int w = (value & 0x7F | 0x80) << 16 | ((value >>> 7) & 0x7F | 0x80) << 8 | (value >>> 14);
            buf.writeMedium(w);
        } else if ((value & (0xFFFFFFFF << 28)) == 0) {
            int w = (value & 0x7F | 0x80) << 24 | (((value >>> 7) & 0x7F | 0x80) << 16)
                    | ((value >>> 14) & 0x7F | 0x80) << 8 | (value >>> 21);
            buf.writeInt(w);
        } else {
            int w = (value & 0x7F | 0x80) << 24 | ((value >>> 7) & 0x7F | 0x80) << 16
                    | ((value >>> 14) & 0x7F | 0x80) << 8 | ((value >>> 21) & 0x7F | 0x80);
            buf.writeInt(w);
            buf.writeByte(value >>> 28);
        }
    }

    public static int getStringSize(String s) {
        int utf8Bytes = io.netty.buffer.ByteBufUtil.utf8Bytes(s);
        return ProtocolUtils.varIntBytes(utf8Bytes) + utf8Bytes;
    }

    public static int getItemSize(ItemStack itemStack) {
        if (itemStack == null || itemStack.getItem() == null) { // CraftBukkit - NPE fix itemstack.getItem()
            return 2;
        } else {
            int size = 2 + 1 + 2;

            NBTTagCompound nbttagcompound = null;

            if (itemStack.getItem().usesDurability() || itemStack.getItem().p()) {
                // Spigot start - filter
                itemStack = itemStack.cloneItemStack();
                CraftItemStack.setItemMeta(itemStack, CraftItemStack.getItemMeta(itemStack));
                // Spigot end
                nbttagcompound = itemStack.getTag();
            }


            size += getNBTSize(nbttagcompound);

            return size;
        }
    }

    public static int getNBTSize(NBTTagCompound nbt) {
        if (nbt == null) {
            return 1;
        } else {
            CountingDataOutput output = new CountingDataOutput();

            try {
                NBTCompressedStreamTools.a(nbt, output);
            } catch (Exception ioexception) { // CraftBukkit - IOException -> Exception
                throw new EncoderException(ioexception);
            }

            return output.getByteCount();
        }
    }

    public static int getDataWatcherSize(DataWatcher dataWatcher) {
        return 1 + getDataWatcherObjectsSize(dataWatcher.dataValues.values());
    }

    public static int getDataWatcherListSize(Collection<DataWatcher.WatchableObject> watchableObjects) {
        return 1 + getDataWatcherObjectsSize(watchableObjects);
    }

    private static int getDataWatcherObjectsSize(Collection<DataWatcher.WatchableObject> watchableObjects) {
        int size = 0;

        for (DataWatcher.WatchableObject watchableObject : watchableObjects) {
            size += 1;

            switch (watchableObject.c()) {
                case 0:
                    size += 1;
                    break;

                case 1:
                    size += 2;
                    break;

                case 2:
                    size += 4;
                    break;

                case 3:
                    size += 4;
                    break;

                case 4:
                    size += ProtocolUtils.getStringSize((String) watchableObject.b());
                    break;

                case 5:
                    size += ProtocolUtils.getItemSize((ItemStack) watchableObject.b());
                    break;

                case 6:
                case 7:
                    size += (4 + 4 + 4);
                    break;
            }
        }

        return size;
    }

    public static int getChatComponentSize(IChatBaseComponent component) {
        return getStringSize(IChatBaseComponent.ChatSerializer.a(component));
    }

    public static int getChatComponentSize(net.md_5.bungee.api.chat.BaseComponent[] component) {
        return getStringSize(net.md_5.bungee.chat.ComponentSerializer.toString(component));
    }

    public static int getEnumSize(Enum<?> oenum) {
        return varIntBytes(oenum.ordinal());
    }

    public static int getByteArraySize(byte[] arr) {
        return varIntBytes(arr.length) + arr.length;
    }
}
