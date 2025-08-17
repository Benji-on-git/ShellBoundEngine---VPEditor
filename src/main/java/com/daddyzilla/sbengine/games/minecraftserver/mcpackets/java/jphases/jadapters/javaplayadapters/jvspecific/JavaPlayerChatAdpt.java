package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.jvspecific;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.jvspecificpackets.JavaPlayerChatPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class JavaPlayerChatAdpt extends JavaPacketAdapter<JavaPlayerChatPacket> {

    public JavaPlayerChatAdpt() {
        super(null);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        String message = readString(in);
        long timestamp = in.readLong();
        long salt = in.readLong();

        int sigLength = VarIntUtils.readVarInt(in);
        byte[] signature = new byte[sigLength];
        in.readFully(signature);

        boolean signedPreview = in.readBoolean();

        int lastSeenCount = VarIntUtils.readVarInt(in);
        List<JavaPlayerChatPacket.LastSeenMessage> lastSeenMessages = new ArrayList<>();

        for (int i = 0; i < lastSeenCount; i++) {
            int id = VarIntUtils.readVarInt(in);
            byte[] msgSig = new byte[32];
            in.readFully(msgSig);
            lastSeenMessages.add(new JavaPlayerChatPacket.LastSeenMessage(id, msgSig));
        }

        this.core = new JavaPlayerChatPacket(message, timestamp, salt, signature, signedPreview, lastSeenMessages);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeString(out, core.getMessage());
        out.writeLong(core.getTimestamp());
        out.writeLong(core.getSalt());

        VarIntUtils.writeVarInt(out, core.getSignature().length);
        out.write(core.getSignature());

        out.writeBoolean(core.isSignedPreview());

        VarIntUtils.writeVarInt(out, core.getLastSeenMessages().size());
        for (JavaPlayerChatPacket.LastSeenMessage msg : core.getLastSeenMessages()) {
            VarIntUtils.writeVarInt(out, msg.id());
            out.write(msg.signature());
        }
    }

    private String readString(DataInputStream in) throws IOException {
        int len = VarIntUtils.readVarInt(in);
        byte[] bytes = new byte[len];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private void writeString(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }
}
