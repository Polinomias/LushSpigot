package dev.azurite.spigot.optimizations;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.server.IBlockData;
import net.minecraft.server.RegistryID;

// Azurite - more efficient registry
public class ConstantRegistryID extends RegistryID<IBlockData> {
    private final Reference2IntOpenHashMap<IBlockData> identityMap = new Reference2IntOpenHashMap<>(7806); // Azurite - more efficient registry
    private final IBlockData[] objectList = new IBlockData[3164];

    public void a(IBlockData key, int value) {
        this.identityMap.put(key, value);
        this.objectList[value] = key;
    }

    public int b(IBlockData key) {
        return this.identityMap.getOrDefault(key, -1);
    }

    public IBlockData a(int value) {
        return value >= 0 && value < 3164 ? this.objectList[value] : null;
    }

    public IBlockData[] getAllStates() {
        return objectList;
    }
}
