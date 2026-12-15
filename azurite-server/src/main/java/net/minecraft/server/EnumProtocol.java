package net.minecraft.server;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import dev.azurite.spigot.optimizations.FastEnumProtocol;
import org.apache.logging.log4j.LogManager;

import java.util.Iterator;
import java.util.Map;
import java.util.function.Supplier;

public enum EnumProtocol {

    HANDSHAKING(-1, PacketHandshakingInSetProtocol::new) {
        {
            a(EnumProtocolDirection.SERVERBOUND, PacketHandshakingInSetProtocol.class);
        }
    }, PLAY(0, PacketPlayInKeepAlive::new,
            PacketPlayInChat::new,
            PacketPlayInUseEntity::new,
            PacketPlayInFlying::new,
            PacketPlayInFlying.PacketPlayInPosition::new,
            PacketPlayInFlying.PacketPlayInLook::new,
            PacketPlayInFlying.PacketPlayInPositionLook::new,
            PacketPlayInBlockDig::new,
            PacketPlayInBlockPlace::new,
            PacketPlayInHeldItemSlot::new,
            PacketPlayInArmAnimation::new,
            PacketPlayInEntityAction::new,
            PacketPlayInSteerVehicle::new,
            PacketPlayInCloseWindow::new,
            PacketPlayInWindowClick::new,
            PacketPlayInTransaction::new,
            PacketPlayInSetCreativeSlot::new,
            PacketPlayInEnchantItem::new,
            PacketPlayInUpdateSign::new,
            PacketPlayInAbilities::new,
            PacketPlayInTabComplete::new,
            PacketPlayInSettings::new,
            PacketPlayInClientCommand::new,
            PacketPlayInCustomPayload::new,
            PacketPlayInSpectate::new,
            PacketPlayInResourcePackStatus::new) {
        {
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutKeepAlive.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutLogin.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutChat.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutUpdateTime.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntityEquipment.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutSpawnPosition.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutUpdateHealth.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutRespawn.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutPosition.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutHeldItemSlot.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutBed.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutAnimation.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutNamedEntitySpawn.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutCollect.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutSpawnEntity.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutSpawnEntityLiving.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutSpawnEntityPainting.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutSpawnEntityExperienceOrb.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntityVelocity.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntityDestroy.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntity.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntity.PacketPlayOutRelEntityMove.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntity.PacketPlayOutEntityLook.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntity.PacketPlayOutRelEntityMoveLook.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntityTeleport.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntityHeadRotation.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntityStatus.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutAttachEntity.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntityMetadata.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutEntityEffect.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutRemoveEntityEffect.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutExperience.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutUpdateAttributes.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutMapChunk.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutMultiBlockChange.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutBlockChange.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutBlockAction.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutBlockBreakAnimation.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutMapChunkBulk.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutExplosion.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutWorldEvent.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutNamedSoundEffect.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutWorldParticles.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutGameStateChange.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutSpawnEntityWeather.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutOpenWindow.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutCloseWindow.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutSetSlot.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutWindowItems.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutWindowData.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutTransaction.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutUpdateSign.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutMap.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutTileEntityData.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutOpenSignEditor.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutStatistic.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutPlayerInfo.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutAbilities.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutTabComplete.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutScoreboardObjective.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutScoreboardScore.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutScoreboardDisplayObjective.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutScoreboardTeam.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutCustomPayload.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutKickDisconnect.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutServerDifficulty.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutCombatEvent.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutCamera.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutWorldBorder.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutTitle.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutSetCompression.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutPlayerListHeaderFooter.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutResourcePackSend.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketPlayOutUpdateEntityNBT.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInKeepAlive.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInChat.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInUseEntity.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInFlying.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInFlying.PacketPlayInPosition.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInFlying.PacketPlayInLook.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInFlying.PacketPlayInPositionLook.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInBlockDig.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInBlockPlace.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInHeldItemSlot.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInArmAnimation.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInEntityAction.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInSteerVehicle.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInCloseWindow.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInWindowClick.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInTransaction.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInSetCreativeSlot.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInEnchantItem.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInUpdateSign.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInAbilities.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInTabComplete.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInSettings.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInClientCommand.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInCustomPayload.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInSpectate.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketPlayInResourcePackStatus.class);
        }
    }, STATUS(1, PacketStatusInStart::new,
            PacketStatusInPing::new) {
        {
            a(EnumProtocolDirection.SERVERBOUND, PacketStatusInStart.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketStatusOutServerInfo.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketStatusInPing.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketStatusOutPong.class);
        }
    }, LOGIN(2, PacketLoginInStart::new,
            PacketLoginInEncryptionBegin::new) {
        {
            a(EnumProtocolDirection.CLIENTBOUND, PacketLoginOutDisconnect.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketLoginOutEncryptionBegin.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketLoginOutSuccess.class);
            a(EnumProtocolDirection.CLIENTBOUND, PacketLoginOutSetCompression.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketLoginInStart.class);
            a(EnumProtocolDirection.SERVERBOUND, PacketLoginInEncryptionBegin.class);
        }
    };

    private static int e = -1;
    private static final int f = 2;
    private static final EnumProtocol[] g = new EnumProtocol[EnumProtocol.f - EnumProtocol.e + 1];
    private static final Map<Class<? extends Packet<?>>, EnumProtocol> h = Maps.newHashMap();
    private final int i;
    private final Map<EnumProtocolDirection, BiMap<Integer, Class<? extends Packet<?>>>> j = Maps.newEnumMap(EnumProtocolDirection.class);
    public final FastEnumProtocol fastEnumProtocol;

    EnumProtocol(int i, Object object) {
        this(i);
    }

    @SafeVarargs
    EnumProtocol(int i, Supplier<Packet<?>>... suppliers) {
        this.i = i;
        this.fastEnumProtocol = new FastEnumProtocol(suppliers);
    }

    protected EnumProtocol a(EnumProtocolDirection enumprotocoldirection, Class<? extends Packet<?>> oclass) {
        BiMap<Integer, Class<? extends Packet<?>>> object = j.computeIfAbsent(enumprotocoldirection, k -> HashBiMap.create());

        if (object.containsValue(oclass)) {
            String s = enumprotocoldirection + " packet " + oclass + " is already known to ID " + object.inverse().get(oclass);
            LogManager.getLogger().fatal(s);
            throw new IllegalArgumentException(s);
        } else {
            object.put(object.size(), oclass);
            return this;
        }
    }

    public Integer a(EnumProtocolDirection enumprotocoldirection, Packet<?> packet) {
        return j.get(enumprotocoldirection).inverse().get(packet.getClass());
    }

    public Packet<?> a(EnumProtocolDirection enumprotocoldirection, int i) throws IllegalAccessException, InstantiationException {
        Class<? extends Packet<?>> oclass = j.get(enumprotocoldirection).get(i);
        return oclass == null ? null : oclass.newInstance();
    }

    public int a() {
        return i;
    }

    public static EnumProtocol a(int i) {
        return i >= e && i <= f ? g[i - e] : null;
    }

    public static EnumProtocol a(Packet<?> packet) {
        return h.get(packet.getClass());
    }

    static {
        for (EnumProtocol enumprotocol : values()) {
            int k = enumprotocol.a();

            if (k < e || k > f) {
                throw new Error("Invalid protocol ID " + k);
            }

            g[k - e] = enumprotocol;

            for (EnumProtocolDirection direction : enumprotocol.j.keySet()) {
                Class<? extends Packet<?>> oclass;

                for (Iterator<Class<? extends Packet<?>>> iterator1 = enumprotocol.j.get(direction).values().iterator(); iterator1.hasNext(); h.put(oclass, enumprotocol)) {
                    oclass = iterator1.next();
                    if (h.containsKey(oclass) && h.get(oclass) != enumprotocol) {
                        throw new Error("Packet " + oclass + " is already assigned to protocol " + h.get(oclass) + " - can't reassign to " + enumprotocol);
                    }

                    try {
                        oclass.newInstance();
                    } catch (Throwable throwable) {
                        throw new Error("Packet " + oclass + " fails instantiation checks! " + oclass);
                    }
                }
            }
        }
    }
}
