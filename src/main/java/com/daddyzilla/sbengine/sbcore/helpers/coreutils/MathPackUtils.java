/**
 * ============================================================
 *  SBEngine – MathPackUtils
 * ============================================================
 *  Layer: Helpers / CoreUtils
 *
 *  Purpose
 *  -------
 *  Provides compact math and packing utilities for integer pairs.
 *  Encapsulates safe floor division (with correct handling of
 *  negative values) and bit-level packing/unpacking of two ints
 *  into a single 64-bit long.
 *
 *  Features
 *  --------
 *  • {@link #floorDiv(int, int)}  
 *    Integer division that rounds toward negative infinity, unlike
 *    Java’s default truncation toward zero. Equivalent to the
 *    mathematical floor(a / b).
 *
 *  • {@link #pack2i(int, int)}  
 *    Packs two 32-bit ints (x,y) into a single long key using
 *    bit shifting and XOR. Useful for hash keys or tile coords.
 *
 *  • {@link #unpackX(long)}  
 *    Extracts the high 32 bits back into the original x value.
 *
 *  • {@link #unpackY(long)}  
 *    Extracts the low 32 bits back into the original y value.
 *
 *  Usage
 *  -----
 *    int q = MathPackUtils.floorDiv(-7, 3);   // → -3
 *    long k = MathPackUtils.pack2i(12, 34);   // pack into key
 *    int x = MathPackUtils.unpackX(k);        // → 12
 *    int y = MathPackUtils.unpackY(k);        // → 34
 *
 *  Rationale
 *  ---------
 *  Keeps low-level math helpers in one place. Ensures consistent
 *  behavior for integer division and provides an efficient way
 *  to represent 2D coordinates as a single key in maps or caches.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

public final class MathPackUtils {
    private MathPackUtils(){}

    public static int floorDiv(int a,int b){
        int q=a/b, r=a%b;
        return (r!=0 && ((a^b)<0))? q-1 : q;
    }
    public static long pack2i(int x,int y){ return (((long)x)<<32) ^ (y & 0xFFFFFFFFL); }
    public static int unpackX(long k){ return (int)(k>>32); }
    public static int unpackY(long k){ return (int)k; }
}
