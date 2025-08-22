package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

public final class NamingUtils {
    private NamingUtils(){}

    public static String cleanName(String name,String fallback){
        if (name==null) return fallback;
        String t=name.trim();
        return t.isEmpty()? fallback : t;
    }
}
