/**
 * ============================================================
 *  SBEngine - StringUtil
 * ------------------------------------------------------------
 *  UTF-8 string I/O helpers with VarInt-prefixed lengths.
 *
 *  Encoding:
 *    [ VarInt byteLength ][ UTF-8 bytes... ]
 *
 *  Responsibilities:
 *   • readString: VarInt length + UTF-8 decode
 *   • writeString: UTF-8 encode + VarInt length
 *   • Delegates VarInt read/write to VarIntUtils
 *
 *  Notes:
 *   • Throws IOException on negative lengths or stream errors.
 *   • Uses StandardCharsets.UTF_8.
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class StringUtil {

    private StringUtil() { /* no instances */ }

    /** Read a UTF-8 string encoded as [VarInt length][bytes]. */
    public static String readString(DataInputStream in) throws IOException {
        int length = VarIntUtils.readVarInt(in);
        if (length < 0) throw new IOException("Negative string length");
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /** Write a UTF-8 string encoded as [VarInt length][bytes]. */
    public static void writeString(DataOutputStream out, String str) throws IOException {
        byte[] bytes = (str == null ? new byte[0] : str.getBytes(StandardCharsets.UTF_8));
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }
}
