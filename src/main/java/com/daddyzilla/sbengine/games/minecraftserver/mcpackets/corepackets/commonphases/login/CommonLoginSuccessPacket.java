package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.login;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Core data-only login success packet, now with full I/O and JSON support.
 */
public class CommonLoginSuccessPacket implements JavaPacket {

    private String uuid;
    private String username;

    public CommonLoginSuccessPacket() {
        this.uuid = "";
        this.username = "";
    }

    public CommonLoginSuccessPacket(String uuid, String username) {
        this.uuid = uuid;
        this.username = username;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // ===== Binary Serialization =====

    public void write(DataOutputStream out) throws IOException {
        writeString(out, uuid);
        writeString(out, username);
    }

    public void read(DataInputStream in) throws IOException {
        this.uuid = readString(in);
        this.username = readString(in);
    }

    private void writeString(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        out.writeShort(bytes.length);
        out.write(bytes);
    }

    private String readString(DataInputStream in) throws IOException {
        int length = in.readUnsignedShort();
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    // ===== JSON Support =====

    public SBJsonObjectData toJson() {
        SBJsonObjectData obj = new SBJsonObjectData();
        obj.getMembers().put("uuid", new SBJsonPrimitiveData(uuid));
        obj.getMembers().put("username", new SBJsonPrimitiveData(username));
        return obj;
    }

    public static CommonLoginSuccessPacket fromJson(SBJsonObjectData json) {
        SBJsonObjectLogic logic = new SBJsonObjectLogic(json);
        String uuid = logic.getAsPrimitive("uuid").getAsString();
        String username = logic.getAsPrimitive("username").getAsString();
        return new CommonLoginSuccessPacket(uuid, username);
    }
}
