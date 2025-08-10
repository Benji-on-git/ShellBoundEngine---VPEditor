package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.javaregistry;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaconfigurationadapters.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javahandshakeadapters.JavaHandshakeAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javakeepaliveadapters.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaanim.JavaAnimationAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaanim.JavaBlockBreakAnimationAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaentity.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaenvironment.JavaTimeUpdateAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaevents.JavaCombatEventAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javainventory.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaplayer.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.jvspecific.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javastatusadapters.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaplayerpackets.JavaPlayerActionAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javastatuspackets.JavaCookieRequestAdpt;

public class JavaPacketRegistry {

    public enum Phase {
        HANDSHAKE,
        STATUS,
        START,
        CONFIGURATION,
        LOGIN,
        JOIN,
        PLAY
    }

    public enum Direction {
        CLIENTBOUND,
        SERVERBOUND
    }

    private record PhaseId(Phase phase, int id, Direction direction) {}

    private static final JavaPacketRegistry instance = new JavaPacketRegistry();
    public static JavaPacketRegistry getInstance() {
        return instance;
    }

    private final Map<PhaseId, Supplier<? extends JavaPacketAdapter<?>>> idToAdapter = new HashMap<>();
    private final Map<Class<?>, PhaseId> adapterToId = new HashMap<>();

    private JavaPacketRegistry() {
        // === Handshake Phase ===
        register(Phase.HANDSHAKE, 0x00, Direction.SERVERBOUND, JavaHandshakeAdpt::new);

        // === Status Phase ===
        register(Phase.STATUS, 0x00, Direction.SERVERBOUND, JavaStatusRequestAdpt::new);
        register(Phase.STATUS, 0x01, Direction.SERVERBOUND, JavaPingAdpt::new);
        register(Phase.STATUS, 0x00, Direction.CLIENTBOUND, JavaStatusResponseAdpt::new);
        register(Phase.STATUS, 0x01, Direction.CLIENTBOUND, JavaCookieRequestAdpt::new);
        register(Phase.STATUS, 0x02, Direction.CLIENTBOUND, JavaPongAdpt::new);


        // === Login Phase ===
        register(Phase.LOGIN, 0x00, Direction.CLIENTBOUND, JavaDisconnectAdpt::new);
        register(Phase.LOGIN, 0x00, Direction.SERVERBOUND, JavaLoginStartAdpt::new);
        register(Phase.LOGIN, 0x01, Direction.CLIENTBOUND, JavaEncryptionRequestAdpt::new);
        register(Phase.LOGIN, 0x01, Direction.SERVERBOUND, JavaEncryptionResponseAdpt::new);
        register(Phase.LOGIN, 0x02, Direction.CLIENTBOUND, JavaLoginSuccessAdpt::new);
        register(Phase.LOGIN, 0x02, Direction.SERVERBOUND, JavaLoginPluginResponseAdpt::new);
        register(Phase.LOGIN, 0x03, Direction.CLIENTBOUND, JavaSetCompressionAdpt::new);
        register(Phase.LOGIN, 0x04, Direction.CLIENTBOUND, JavaLoginPluginRequestAdpt::new);


        // === Configuration Phase ===
        register(Phase.CONFIGURATION, 0x00, Direction.CLIENTBOUND, JavaRegistryDataAdpt::new);
        register(Phase.CONFIGURATION, 0x01, Direction.CLIENTBOUND, JavaUpdateEnabledFeaturesAdpt::new);
        register(Phase.CONFIGURATION, 0x02, Direction.CLIENTBOUND, JavaKnownPacksAdpt::new);
        register(Phase.CONFIGURATION, 0x03, Direction.CLIENTBOUND, JavaResetChatAdpt::new);
        register(Phase.CONFIGURATION, 0x04, Direction.CLIENTBOUND, JavaFinishConfigurationAdpt::new);

        // === Join Phase ===
        register(Phase.JOIN, 0x03, Direction.CLIENTBOUND, JavaJoinGameAdpt::new);

        // === Play Phase ===
        register(Phase.PLAY, 0x00, Direction.CLIENTBOUND, JavaSpawnEntityAdpt::new);
        register(Phase.PLAY, 0x00, Direction.SERVERBOUND, JavaConfirmTeleportAdpt::new);
        register(Phase.PLAY, 0x1A, Direction.CLIENTBOUND, JavaSetContainerPropertyAdpt::new);
        register(Phase.PLAY, 0x1B, Direction.CLIENTBOUND, JavaSetContainerOpenAdpt::new);
        register(Phase.PLAY, 0x1C, Direction.SERVERBOUND, JavaPlayerActionOnBlockAdpt::new);
        register(Phase.PLAY, 0x1C, Direction.CLIENTBOUND, JavaEntityMetadataAdpt::new);
        register(Phase.PLAY, 0x1D, Direction.CLIENTBOUND, JavaUnloadChunkAdpt::new);
        register(Phase.PLAY, 0x02, Direction.CLIENTBOUND, JavaSpawnLivingEntityAdpt::new);
        register(Phase.PLAY, 0x2A, Direction.SERVERBOUND, JavaSwingArmAdpt::new);
        register(Phase.PLAY, 0x2C, Direction.SERVERBOUND, JavaUseItemAdpt::new);
        register(Phase.PLAY, 0x2F, Direction.CLIENTBOUND, JavaSetContainerSetSlotAdpt::new);
        register(Phase.PLAY, 0x03, Direction.SERVERBOUND, JavaChatCommandAdpt::new);
        register(Phase.PLAY, 0x03, Direction.CLIENTBOUND, JavaSpawnExperienceOrbAdpt::new);
        register(Phase.PLAY, 0x3D, Direction.CLIENTBOUND, JavaPlayerRespawnAdpt::new);
        register(Phase.PLAY, 0x3F, Direction.CLIENTBOUND, JavaSetHeldItemAdpt::new);
        register(Phase.PLAY, 0x04, Direction.SERVERBOUND, JavaChatMessageAdpt::new);
        register(Phase.PLAY, 0x4A, Direction.CLIENTBOUND, JavaBossBarAdpt::new);
        register(Phase.PLAY, 0x4B, Direction.CLIENTBOUND, JavaEntityEquipmentAdpt::new);
        register(Phase.PLAY, 0x4E, Direction.CLIENTBOUND, JavaTimeUpdateAdpt::new);
        register(Phase.PLAY, 0x05, Direction.SERVERBOUND, JavaClientInformationAdpt::new);
        register(Phase.PLAY, 0x05, Direction.CLIENTBOUND, JavaSpawnPlayerAdpt::new);
        register(Phase.PLAY, 0x06, Direction.CLIENTBOUND, JavaServerKeepAliveAdpt::new);
        register(Phase.PLAY, 0x07, Direction.CLIENTBOUND, JavaChunkDataAdpt::new);
        register(Phase.PLAY, 0x08, Direction.SERVERBOUND, JavaBlockPlaceAdpt::new);
        register(Phase.PLAY, 0x09, Direction.SERVERBOUND, JavaPlayerActionAdpt::new);
        register(Phase.PLAY, 0x10, Direction.SERVERBOUND, JavaUseEntityAdpt::new);
        register(Phase.PLAY, 0x0A, Direction.SERVERBOUND, JavaInteractEntityAdpt::new);
        register(Phase.PLAY, 0x0B, Direction.CLIENTBOUND, JavaAnimationAdpt::new);
        register(Phase.PLAY, 0x0C, Direction.SERVERBOUND, JavaClickContainerAdpt::new);
        register(Phase.PLAY, 0x0C, Direction.CLIENTBOUND, JavaPlayerAbilitiesAdpt::new);
        register(Phase.PLAY, 0x0D, Direction.SERVERBOUND, JavaCloseContainerAdpt::new);
        register(Phase.PLAY, 0x0D, Direction.CLIENTBOUND, JavaPlayerCommandAdpt::new);
        register(Phase.PLAY, 0x0E, Direction.CLIENTBOUND, JavaPlayerInfoAdpt::new);
        register(Phase.PLAY, 0x0F, Direction.SERVERBOUND, JavaClientKeepAliveAdpt::new);
        register(Phase.PLAY, 0x11, Direction.SERVERBOUND, JavaHeldItemChangeAdpt::new);
        register(Phase.PLAY, 0x11, Direction.CLIENTBOUND, JavaSetContainerCloseAdpt::new);
        register(Phase.PLAY, 0x13, Direction.SERVERBOUND, JavaPlayerPositionAdpt::new);
        register(Phase.PLAY, 0x14, Direction.SERVERBOUND, JavaPlayerLookAdpt::new);
        register(Phase.PLAY, 0x15, Direction.SERVERBOUND, JavaPlayerPosLookAdpt::new);
        register(Phase.PLAY, 0x16, Direction.CLIENTBOUND, JavaSetPlayerPositionAdpt::new);
        register(Phase.PLAY, 0x17, Direction.SERVERBOUND, JavaPluginMessageAdpt::new);
        register(Phase.PLAY, 0x18, Direction.CLIENTBOUND, JavaSetContainerContentAdpt::new);
        register(Phase.PLAY, 0x19, Direction.CLIENTBOUND, JavaSetContainerSlotAdpt::new);
        register(Phase.PLAY, 0x22, Direction.CLIENTBOUND, JavaUpdateLightAdpt::new);
        register(Phase.PLAY, 0x23, Direction.CLIENTBOUND, JavaBlockUpdateAdpt::new);
        register(Phase.PLAY, 0x24, Direction.CLIENTBOUND, JavaMultiBlockUpdateAdpt::new);
        register(Phase.PLAY, 0x25, Direction.CLIENTBOUND, JavaBlockBreakAnimationAdpt::new);
        register(Phase.PLAY, 0x26, Direction.CLIENTBOUND, JavaEntityPositionAdpt::new);
        register(Phase.PLAY, 0x27, Direction.CLIENTBOUND, JavaEntityLookAdpt::new);
        register(Phase.PLAY, 0x28, Direction.CLIENTBOUND, JavaEntityTeleportAdpt::new);
        register(Phase.PLAY, 0x29, Direction.CLIENTBOUND, JavaEntityHeadRotationAdpt::new);
        register(Phase.PLAY, 0x35, Direction.CLIENTBOUND, JavaBlockEntityDataAdpt::new);
        register(Phase.PLAY, 0x36, Direction.SERVERBOUND, JavaRespawnAdpt::new);
        register(Phase.PLAY, 0x39, Direction.CLIENTBOUND, JavaPlayerPositionAndLookAdpt::new);
        register(Phase.PLAY, 0x41, Direction.CLIENTBOUND, JavaCombatEventAdpt::new);
        register(Phase.PLAY, 0x46, Direction.CLIENTBOUND, JavaWorldBorderAdpt::new);
        register(Phase.PLAY, 0x52, Direction.CLIENTBOUND, JavaUpdateHealthAdpt::new);
        register(Phase.PLAY, 0x53, Direction.CLIENTBOUND, JavaSetExperienceAdpt::new);
        register(Phase.PLAY, 0x5A, Direction.CLIENTBOUND, JavaDeclareRecipesAdpt::new);

    }

    public void register(Phase phase, int id, Direction direction, Supplier<? extends JavaPacketAdapter<?>> constructor) {
        PhaseId key = new PhaseId(phase, id, direction);
        idToAdapter.put(key, constructor);
        adapterToId.put(constructor.get().getClass(), key);
    }

    public JavaPacketAdapter<?> createAdapter(Phase phase, int id, Direction direction) {
        Supplier<? extends JavaPacketAdapter<?>> supplier = idToAdapter.get(new PhaseId(phase, id, direction));
        return supplier != null ? supplier.get() : null;
    }

    public int getPacketId(JavaPacketAdapter<?> adapter) {
        PhaseId key = adapterToId.get(adapter.getClass());
        return key == null ? -1 : key.id();
    }

    public Phase getPhase(JavaPacketAdapter<?> adapter) {
        PhaseId key = adapterToId.get(adapter.getClass());
        return key == null ? null : key.phase();
    }

    public Direction getDirection(JavaPacketAdapter<?> adapter) {
        PhaseId key = adapterToId.get(adapter.getClass());
        return key == null ? null : key.direction();
    }

    public void clear() {
        idToAdapter.clear();
        adapterToId.clear();
    }
}
