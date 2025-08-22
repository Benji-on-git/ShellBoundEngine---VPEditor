/**
 *=================================================

 *                   VarIntUtils
 * 
 *=================================================
 * Utility methods for encoding and decoding VarInt values.
 * 
 * VarInt is a variable-length integer encoding format:
 * - Uses the lower 7 bits of each byte for the number
 * - The MSB (bit 8) is a continuation flag (1 = more bytes follow)
 * - Efficient for small numbers, but can encode up to 32-bit integers
 *
 * Methods:
 * - readVarInt:   Reads a VarInt from a DataInputStream
 * - writeVarInt:  Writes a VarInt to a DataOutputStream
 * - getVarIntLength: Calculates how many bytes a given int would take
 *
 * Typical usage:
 * - Network protocols (e.g. Minecraft, Protobuf) to reduce bandwidth
 * - Compact serialization where small numbers are common
 */

package com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils;

import java.io.*;

public class VarIntUtils {

    public static int readVarInt(DataInputStream in) throws IOException {
        int numRead = 0;
        int result = 0;
        byte read;
        do {
            read = in.readByte();
            int value = (read & 0b01111111);
            result |= (value << (7 * numRead));

            numRead++;
            if (numRead > 5) {
                throw new IOException("VarInt is too big");
            }
        } while ((read & 0b10000000) != 0);

        return result;
    }

    public static void writeVarInt(DataOutputStream out, int value) throws IOException {
        do {
            byte temp = (byte)(value & 0b01111111);
            value >>>= 7;
            if (value != 0) {
                temp |= 0b10000000;
            }
            out.writeByte(temp);
        } while (value != 0);
    }

    public static int getVarIntLength(int value) {
        int length = 0;
        do {
            value >>>= 7;
            length++;
        } while (value != 0);
        return length;
    }
}
