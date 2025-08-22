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
