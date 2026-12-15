package dev.azurite.spigot.betterslowdown.data;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerDataManager {
    private final Map<UUID, PlayerData> userMap = new ConcurrentHashMap<>();

    public void cache(UUID user, PlayerData data) {
        userMap.put(user, data);
    }

    public void remove(UUID user) {
        userMap.remove(user);
    }

    public PlayerData get(UUID user) {
        PlayerData data = userMap.get(user);

        if (data == null) {
            data = new PlayerData();
            userMap.put(user, data);
        }

        return data;
    }
}