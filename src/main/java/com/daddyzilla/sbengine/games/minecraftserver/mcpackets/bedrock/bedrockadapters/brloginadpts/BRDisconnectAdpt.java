package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brloginadpts;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.login.CommonDisconnectPacket;

/**
 * Bedrock-specific disconnect packet that extends the common core structure.
 */
public class BRDisconnectAdpt extends CommonDisconnectPacket {

    public BRDisconnectAdpt() {
        super();
    }

    public BRDisconnectAdpt(String reason) {
        super(reason);
    }

    public void read(DataInputStream in) throws IOException {
        // Read only the reason string (Bedrock usually sends this alone)
        setReason(readBedrockString(in));
        // You can optionally parse flags like `hideDisconnectScreen` if needed
    }

    public void write(DataOutputStream out) throws IOException {
        writeBedrockString(out, getReason());
    }

    private String readBedrockString(DataInputStream in) throws IOException {
        int length = in.readUnsignedShort();
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, "UTF-8");
    }

    private void writeBedrockString(DataOutputStream out, String str) throws IOException {
        byte[] bytes = str.getBytes("UTF-8");
        out.writeShort(bytes.length);
        out.write(bytes);
    }
}
