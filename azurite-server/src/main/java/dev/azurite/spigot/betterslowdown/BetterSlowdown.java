package dev.azurite.spigot.betterslowdown;

import com.eatthepath.uuid.FastUUID;
import dev.azurite.spigot.betterslowdown.data.PlayerData;
import dev.azurite.spigot.betterslowdown.data.PlayerDataManager;
import dev.azurite.spigot.configs.AzuriteConfig;
import net.minecraft.server.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class BetterSlowdown {
    private static final UUID SPRINT_MODIFIER_UUID = FastUUID.parseUUID("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
    private static final AttributeModifier SPRINT_MODIFIER = (new AttributeModifier(SPRINT_MODIFIER_UUID, "Sprinting speed boost",
            0.30000001192092896D, 2)).a(false);
    private final PlayerDataManager manager;

    public BetterSlowdown() {
        this.manager = new PlayerDataManager();
    }

    public void disconnect(UUID uuid) {
        this.manager.remove(uuid);
    }


    public void startSprint(UUID uuid) {
        PlayerData data = manager.get(uuid);
        data.setClientSprintingState(true);
    }

    public void stopSprint(UUID uuid) {
        PlayerData data = manager.get(uuid);
        data.setClientSprintingState(false);
    }

    public void respawn(UUID uuid) {
        manager.get(uuid).reset();
    }

    // This can be called from tracker thread so player data manager needs to be threadsafe
    // Method returns whether the update is needed
    public boolean handleEntityMetadata(UUID uuid, PacketPlayOutEntityMetadata wrapper) {
        if (!AzuriteConfig.betterSlowdownEnabled.getValue()) return true;

        Iterator<DataWatcher.WatchableObject> iterator = wrapper.getData().iterator();

        while (iterator.hasNext()) {
            DataWatcher.WatchableObject entityData = iterator.next();

            // Check if the entity metadata bitmask is in this packet
            if (entityData.a() == MetadataValues.BITMASK_INDEX) {
                byte packetBitmask = (byte) entityData.b();
                byte usefulBitmask = packetBitmask;
                // Calculate the useful bitmask
                usefulBitmask &= ~MetadataValues.FLAG_CROUCHING; // Remove crouching
                usefulBitmask &= ~MetadataValues.FLAG_SPRINTING; // Remove sprinting
                usefulBitmask &= ~MetadataValues.FLAG_USING; // Remove using

                // Check if the "useful" bitmask has changed, which means either the client is on fire or invisible
                PlayerData data = manager.get(uuid);
                byte lastUsefulBitmask = data.getLastUsefulBitmask();

                if (lastUsefulBitmask != usefulBitmask) {
                    data.setLastUsefulBitmask(usefulBitmask);

                    // Get the fallback mode as we are 100% sending the bitmask
                    FallbackMode mode;

                    try {
                        mode = Enum.valueOf(FallbackMode.class, AzuriteConfig.betterSlowdownFallbackMode.getValue().toUpperCase());
                    } catch (Exception ex) {
                        mode = FallbackMode.CLIENT;
                    }

                    // We don't have to worry about overwriting sprint or no sprint for self player, (tbh this might change ground particles for other players)
                    if (mode != FallbackMode.SERVER) {
                        if (mode == FallbackMode.SPRINT
                                || (mode == FallbackMode.CLIENT && data.isClientSprintingState())) {
                            // Rewrite with sprinting = true
                            packetBitmask |= MetadataValues.FLAG_SPRINTING;
                            entityData.a(packetBitmask);
                        } else if (mode == FallbackMode.NO_SPRINT
                                || (mode == FallbackMode.CLIENT && !data.isClientSprintingState())) {
                            // Rewrite with sprinting = false
                            packetBitmask &= ~MetadataValues.FLAG_SPRINTING;
                            entityData.a(packetBitmask);
                        }
                    }
                } else {
                    // The bitmask update wasn't useful, either remove this part if there's more metadata or cancel the packet
                    if (wrapper.b.size() != 1) {
                        iterator.remove();
                    } else {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public boolean handleAttributes(UUID uuid, PacketPlayOutUpdateAttributes wrapper) {
        if (!AzuriteConfig.betterSlowdownEnabled.getValue()) return true;

        Iterator<PacketPlayOutUpdateAttributes.AttributeSnapshot> iterator = wrapper.b.iterator();

        while (iterator.hasNext()) {
            PacketPlayOutUpdateAttributes.AttributeSnapshot snapshot = iterator.next();

            if (snapshot.a().equals("generic.movementSpeed")) {
                // Calculate the movement speed without sprint
                boolean exists = snapshot.c().removeIf(modifier -> modifier.a().equals(SPRINT_MODIFIER_UUID));

                double speed = calculateSpeed(snapshot);

                PlayerData data = manager.get(uuid);
                double lastSpeed = data.getLastSpeed();

                if (lastSpeed != speed) {
                    // Update the speed
                    data.setLastSpeed(speed);

                    if (exists) {
                        // Re-add the modifier if packetevents is on default re-encode
                        snapshot.c().add(SPRINT_MODIFIER);
                    } else if (AzuriteConfig.betterSlowdownAlwaysAddSprint.getValue() && data.isClientSprintingState()) {
                        // Add sprint modifier is the client claimed he was sprinting and always add sprint is enabled
                        snapshot.c().add(SPRINT_MODIFIER);
                    }

                } else {
                    // Cancel this attribute packet as it only changes the sprint attribute
                    if (wrapper.b.size() != 1) {
                        iterator.remove();
                    } else {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private double calculateSpeed(PacketPlayOutUpdateAttributes.AttributeSnapshot snapshot) {
        double value = snapshot.b();

        for (AttributeModifier modifier : snapshot.c()) {
            if (modifier.c() == 0) {
                value += modifier.d();
            }
        }

        double newValue = value;
        for (AttributeModifier modifier : snapshot.c()) {
            if (modifier.c() == 1) {
                newValue += value * modifier.d();
            }
        }

        for (AttributeModifier modifier : snapshot.c()) {
            if (modifier.c() == 2) {
                newValue *= 1.0D + modifier.d();
            }
        }

        if (newValue < 0.0D) {
            newValue = 0.0D;
        }

        if (newValue > Double.MAX_VALUE) {
            newValue = Double.MAX_VALUE;
        }

        return newValue;
    }
}
