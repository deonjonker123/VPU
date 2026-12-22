package com.misterd.vpu.api;

import java.lang.reflect.InvocationTargetException;

public class VanillaplusutilsAPI {

    public static final String MOD_ID = "vpu";

    private static final InternalMethods __internalMethods;

    static {
        try {
            __internalMethods = (InternalMethods) Class.forName("com.misterd.vpu.InternalMethodsImpl").getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

}
