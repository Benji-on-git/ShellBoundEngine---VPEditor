package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaplayer;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaplayerpackets.JavaPlayerInfoPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaplayerpackets.JavaPlayerInfoPacket.PlayerInfoData;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class JavaPlayerInfoAdpt extends JavaPacketAdapter<JavaPlayerInfoPacket> {

    public JavaPlayerInfoAdpt() {
        super(new JavaPlayerInfoPacket(null, null));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        JavaPlayerInfoPacket.Action action = JavaPlayerInfoPacket.Action.values()[VarIntUtils.readVarInt(in)];
        int count = VarIntUtils.readVarInt(in);
        List<PlayerInfoData> entries = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            UUID uuid = new UUID(in.readLong(), in.readLong());
            String name = in.readUTF();
            int latency = VarIntUtils.readVarInt(in);
            int gameMode = VarIntUtils.readVarInt(in);
            boolean hasDisplayName = in.readBoolean();
            String displayName = hasDisplayName ? in.readUTF() : null;

            entries.add(new PlayerInfoData(uuid, name, latency, gameMode, displayName));
        }

        // Use setters or a mutator method if fields are private
        core.setAction(action);
        core.setEntries(entries);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, core.getAction().ordinal());
        VarIntUtils.writeVarInt(out, core.getEntries().size());

        for (PlayerInfoData entry : core.getEntries()) {
            out.writeLong(entry.getUuid().getMostSignificantBits());
            out.writeLong(entry.getUuid().getLeastSignificantBits());
            out.writeUTF(entry.getName());
            VarIntUtils.writeVarInt(out, entry.getLatency());
            VarIntUtils.writeVarInt(out, entry.getGameMode());

            boolean hasDisplayName = entry.getDisplayName() != null;
            out.writeBoolean(hasDisplayName);
            if (hasDisplayName) {
                out.writeUTF(entry.getDisplayName());
            }
        }
    }

    @Override
    public void handle(UUID uuid) {
        // Optional runtime behavior
    }
}
