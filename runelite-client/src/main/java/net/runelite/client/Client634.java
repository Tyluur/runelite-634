package net.runelite.client;

import net.runelite.client.rs.Minimal634Loader;

import java.io.File;
import java.lang.reflect.Field;

public final class Client634 {
    private final Object client;
    private final ClassLoader loader;

    // Cache classes and fields after loader is ready
    private Class<?> C_CLIENT, C_240, C_132;
    private Field GAME_STATE, GAME_CYCLE, LOCAL_PLAYER;

    public Client634(Object client) {
        this.client = client;
        this.loader = Minimal634Loader.getClientLoader();
        try {
            C_CLIENT = loader.loadClass("client");
            C_240 = loader.loadClass("Class240");
            C_132 = loader.loadClass("Class132");
            GAME_STATE = f(C_240, "anInt4674");
            GAME_CYCLE = f(C_CLIENT, "anInt5188");
            LOCAL_PLAYER = f(C_132, "aPlayer_1907");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Field f(Class<?> c, String name) throws Exception {
        Field f = c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private int i(Field f) {
        try { return f.getInt(null); } catch (Exception e) { return -1; }
    }

    private Object o(Field f) {
        try { return f.get(null); } catch (Exception e) { return null; }
    }

    public int getGameState() {
        return i(GAME_STATE);
    }

    public int getGameCycle() {
        return i(GAME_CYCLE);
    }

    public Object getLocalPlayer() {
        return o(LOCAL_PLAYER);
    }

    public int getPlane() {
        try {
            Class<?> c = loader.loadClass("Class367_Sub4");
            Field f = c.getDeclaredField("anInt7319");
            f.setAccessible(true);
            return f.getInt(null);
        } catch (Exception e) { return 0; }
    }

    public int getBaseX() {
        try {
            Class<?> c = loader.loadClass("za_Sub2");
            Field f = c.getField("regionTileX");
            f.setAccessible(true);
            return f.getInt(null);
        } catch (Exception e) { return 0; }
    }

    public int getBaseY() {
        try {
            Class<?> c = loader.loadClass("Class90");
            Field f = c.getField("regionTileY");
            f.setAccessible(true);
            return f.getInt(null);
        } catch (Exception e) { return 0; }
    }
}