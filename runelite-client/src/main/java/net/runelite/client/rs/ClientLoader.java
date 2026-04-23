/*
 * Copyright (c) 2016-2017, Adam <Adam@sigterm.info>
 * Copyright (c) 2018, Tomas Slusny <slusnucky@gmail.com>
 * Copyright (c) 2019 Abex
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package net.runelite.client.rs;

import com.google.common.base.Strings;

import java.applet.Applet;
import java.applet.AppletStub;
import java.awt.*;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URL;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.swing.SwingUtilities;

import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.IterableHashTable;
import net.runelite.api.Node;
import net.runelite.client.RuneLiteProperties;
import net.runelite.client.RuntimeConfig;
import net.runelite.client.RuntimeConfigLoader;
import net.runelite.client.ui.FatalErrorDialog;
import net.runelite.client.ui.SplashScreen;
import net.runelite.http.api.worlds.World;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import org.jetbrains.annotations.Nullable;

@Slf4j
@SuppressWarnings({"deprecation"})
public class ClientLoader implements Supplier<Client> {
    private static final int NUM_ATTEMPTS = 6;

    private final ClientConfigLoader clientConfigLoader;
    private final WorldSupplier worldSupplier;
    private final RuntimeConfigLoader runtimeConfigLoader;
    private final String javConfigUrl;

    private Object client;
    public static java.awt.Component VOID_HOST;

    public ClientLoader(OkHttpClient okHttpClient, RuntimeConfigLoader runtimeConfigLoader, String javConfigUrl) {
        this.clientConfigLoader = new ClientConfigLoader(okHttpClient);
        this.worldSupplier = new WorldSupplier(okHttpClient);
        this.runtimeConfigLoader = runtimeConfigLoader;
        this.javConfigUrl = javConfigUrl;
    }

    @Override
    public synchronized Client get() {
        if (client == null) {
            client = doLoad();
        }

        if (client instanceof Throwable) {
            throw new RuntimeException((Throwable) client);
        }
        return (Client) client;
    }

    private Object doLoad() {
        try {
            // --- VOID-634 PATCH START ---
            if (Boolean.getBoolean("void.local")) {
                SplashScreen.stage(0, null, "Loading void-634");
                return loadVoidClient();
            }
            // --- VOID-634 PATCH END ---

            SplashScreen.stage(0, null, "Fetching client config");
            RSConfig config = downloadConfig();

            SplashScreen.stage(.3, "Starting", "Starting Old School RuneScape");

            Client rs = loadClient(config);

            SplashScreen.stage(.4, null, "Starting core classes");

            return rs;
        } catch (OutageException e) {
            return e;
        } catch (IOException | ClassNotFoundException | InstantiationException | IllegalAccessException |
                 SecurityException e) {
            log.error("Error loading RS!", e);

            if (!checkOutages()) {
                SwingUtilities.invokeLater(() -> FatalErrorDialog.showNetErrorWindow("loading the client", e));
            }
            return e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private RSConfig downloadConfig() throws IOException {
        HttpUrl url = HttpUrl.get(javConfigUrl);
        IOException err = null;
        for (int attempt = 0; attempt < NUM_ATTEMPTS; attempt++) {
            try {
                RSConfig config = clientConfigLoader.fetch(url);

                if (Strings.isNullOrEmpty(config.getCodeBase()) || Strings.isNullOrEmpty(config.getInitialJar()) || Strings.isNullOrEmpty(config.getInitialClass())) {
                    throw new IOException("Invalid or missing jav_config");
                }

                return config;
            } catch (IOException e) {
                log.info("Failed to get jav_config from host \"{}\" ({})", url.host(), e.getMessage());
                if (checkOutages()) {
                    throw new OutageException(e);
                }

                if (!javConfigUrl.equals(RuneLiteProperties.getJavConfig())) {
                    throw e;
                }

                String host = worldSupplier.get().getAddress();
                url = url.newBuilder().host(host).build();
                err = e;
            }
        }

        log.info("Falling back to backup client config");

        try {
            return downloadFallbackConfig();
        } catch (IOException ex) {
            log.debug("error downloading backup config", ex);
            throw err;
        }
    }

    @Nonnull
    private RSConfig downloadFallbackConfig() throws IOException {
        RSConfig backupConfig = clientConfigLoader.fetch(HttpUrl.get(RuneLiteProperties.getJavConfigBackup()));

        if (Strings.isNullOrEmpty(backupConfig.getCodeBase()) || Strings.isNullOrEmpty(backupConfig.getInitialJar()) || Strings.isNullOrEmpty(backupConfig.getInitialClass())) {
            throw new IOException("Invalid or missing jav_config");
        }

        if (Strings.isNullOrEmpty(backupConfig.getRuneLiteWorldParam())) {
            throw new IOException("Backup config does not have RuneLite gamepack url");
        }

        World world = worldSupplier.get();
        backupConfig.setCodebase("http://" + world.getAddress() + "/");

        Map<String, String> appletProperties = backupConfig.getAppletProperties();
        appletProperties.put(backupConfig.getRuneLiteWorldParam(), Integer.toString(world.getId()));

        return backupConfig;
    }

    private Client loadClient(RSConfig config) throws ClassNotFoundException, IllegalAccessException, InstantiationException {
        String initialClass = config.getInitialClass();
        Class<?> clientClass = ClientLoader.class.getClassLoader().loadClass(initialClass);

        Client rs = (Client) clientClass.newInstance();
        rs.setConfiguration(new RSAppletStub(config, runtimeConfigLoader));

        log.info("injected-client {}", rs.getBuildID());

        return rs;
    }

    // --- VOID-634 PATCH START ---
    private Client loadVoidClient() throws Exception {
        final long startTime = System.currentTimeMillis();
        // Configure your Loader statics from system properties
        Class<?> loaderClass = Class.forName("Loader");
        try {
            loaderClass.getField("address").set(null, System.getProperty("void.ip", "127.0.0.1"));
            loaderClass.getField("port").setInt(null, Integer.getInteger("void.port", 43594));
            loaderClass.getField("debug").setBoolean(null, Boolean.getBoolean("void.debug"));
            loaderClass.getField("skipLobby").setBoolean(null, true);
            loaderClass.getField("trace").setBoolean(null, Boolean.getBoolean("void.trace"));
        } catch (NoSuchFieldException ignored) {
        }

        Applet loaderApplet = (Applet) loaderClass.getDeclaredConstructor().newInstance();

        // Minimal stub - Loader.getParameter() reads from its own Properties anyway
        AppletStub stub = new AppletStub() {
            public boolean isActive() {
                return true;
            }

            public URL getDocumentBase() {
                try {
                    return new URL("http://" + System.getProperty("void.ip", "127.0.0.1"));
                } catch (Exception e) {
                    return null;
                }
            }

            public URL getCodeBase() {
                return getDocumentBase();
            }

            public String getParameter(String name) {
                return null;
            }

            public java.applet.AppletContext getAppletContext() {
                return null;
            }

            public void appletResize(int width, int height) {
            }
        };
        loaderApplet.setStub(stub);
        loaderApplet.init(); // calls doApplet() -> setParms() -> startClient() -> new client().init().start()

        log.info("void-634 Loader initialized");

        // --- GET THE REAL 634 ARRAYS VIA REFLECTION ---
        final int[] xpArray;
        final int[] boostedArray;
        final int[] realArray;
        try {
            Class<?> c186 = Class.forName("Class186");
            java.lang.reflect.Field fExp = c186.getDeclaredField("anIntArray2497");
            fExp.setAccessible(true);
            xpArray = (int[]) fExp.get(null);

            Class<?> c161 = Class.forName("Class161");
            java.lang.reflect.Field fBoost = c161.getDeclaredField("anIntArray2145");
            fBoost.setAccessible(true);
            boostedArray = (int[]) fBoost.get(null);

            Class<?> c256 = Class.forName("Class256");
            java.lang.reflect.Field fReal = c256.getDeclaredField("anIntArray3295");
            fReal.setAccessible(true);
            realArray = (int[]) fReal.get(null);

            log.info("hooked 634 skill arrays: xp={}, boost={}, real={}",
                    xpArray != null, boostedArray != null, realArray != null);// DEBUG: watch Strength XP (skill index 2)

            new Thread(() -> {
                int lastXp = -1;
                while (true) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ignored) {
                    }
                    try {
                        int cur = xpArray[2]; // 0=Attack, 1=Defence, 2=Strength
                        if (cur != lastXp) {
                            log.warn(">>> STRENGTH XP: {} -> {} (delta {})", lastXp, cur, cur - lastXp);
                            lastXp = cur;
                        }
                    } catch (Exception e) {
                        log.error("watcher error", e);
                    }
                }
            }, "xp-watcher").start();

// --- FIRE STAT EVENTS + GAMETICKS FOR XP TRACKER ---
            new Thread(() -> {
                try {
                    // wait for RuneLite injector
                    com.google.inject.Injector injector = null;
                    for (int i = 0; i < 60 && injector == null; i++) {
                        Thread.sleep(500);
                        try {
                            Class<?> rl = Class.forName("net.runelite.client.RuneLite");
                            java.lang.reflect.Field f = rl.getDeclaredField("injector");
                            f.setAccessible(true);
                            injector = (com.google.inject.Injector) f.get(null);
                        } catch (Exception ignored) {
                        }
                    }
                    if (injector == null) {
                        log.error("injector never became available");
                        return;
                    }
                    final net.runelite.client.eventbus.EventBus bus = injector.getInstance(net.runelite.client.eventbus.EventBus.class);
                    log.info("stat poster hooked to EventBus");

                    int[] last = xpArray.clone();
                    long lastTick = 0;
                    int limit = Math.min(xpArray.length, net.runelite.api.Skill.values().length);

                    while (true) {
                        Thread.sleep(200);

                        // Post GameTick every 600ms so XP Tracker can finish initializing
                        long now = System.currentTimeMillis();
                        if (now - lastTick > 600) {
                            bus.post(new net.runelite.api.events.GameTick());
                            lastTick = now;
                        }

                        // Post StatChanged for any skill that moved
                        for (int i = 0; i < limit; i++) {
                            if (xpArray[i] != last[i]) {
                                net.runelite.api.Skill skill = net.runelite.api.Skill.values()[i];
                                net.runelite.api.events.StatChanged ev = new net.runelite.api.events.StatChanged(
                                        skill, xpArray[i], realArray[i], boostedArray[i]
                                );
                                bus.post(ev);
                                log.warn("Posted StatChanged {} -> {}", skill, xpArray[i]);
                                last[i] = xpArray[i];
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error("stat poster failed", e);
                }
            }, "stat-poster").start();

        } catch (Exception e) {
            throw new RuntimeException("failed to hook 634 skill arrays", e);
        }

        final java.awt.Panel host = new java.awt.Panel(new java.awt.BorderLayout());
        host.add(loaderApplet, java.awt.BorderLayout.CENTER);
        host.setSize(765, 503);

        VOID_HOST = host; // <-- ADD THIS LINE

        return (Client) java.lang.reflect.Proxy.newProxyInstance(
                Client.class.getClassLoader(),
                new Class<?>[]{Client.class},
                (proxy, method, args) -> {
                    String methodName = method.getName();
                    switch (methodName) {

                        case "getCanvasWidth": return 765;
                        case "getCanvasHeight": return 503;
                        case "getRealDimensions": return new java.awt.Dimension(765, 503);
                        case "getStretchedDimensions": return new java.awt.Dimension(765, 503);

                        case "setStretchedEnabled":
                        case "setStretchedIntegerScaling":
                        case "setStretchedKeepAspectRatio":
                        case "setStretchedFast":
                            // store if you want, or just ignore
                            return null;
                        case "setScalingFactor":
                            return null;
                        case "invalidateStretching":
                            return null;
                        case "isStretchedEnabled":
                        case "isStretchedFast":
                        case "isStretchedIntegerScaling":
                        case "isStretchedKeepAspectRatio":
                            return false;
                        case "getScalingFactor":
                            return 100;

                        case "getItemContainers":
                            return java.util.Collections.emptyList();

                        case "getTopLevelWorldView":
                        case "getWorldView":
                            final Class<?> iosClass = net.runelite.api.IndexedObjectSet.class;
                            final Object emptySet = java.lang.reflect.Proxy.newProxyInstance(
                                    iosClass.getClassLoader(),
                                    new Class[]{iosClass},
                                    (p, m, a) -> {
                                        String n = m.getName();
                                        if (n.equals("size") || n.equals("getSize")) return 0;
                                        if (n.equals("iterator")) return java.util.Collections.emptyIterator();
                                        if (n.equals("forEach")) return null;
                                        if (n.equals("isEmpty")) return true;
                                        if (m.getReturnType() == boolean.class) return false;
                                        if (m.getReturnType() == int.class) return 0;
                                        return null;
                                    });

                            return java.lang.reflect.Proxy.newProxyInstance(
                                    net.runelite.api.WorldView.class.getClassLoader(),
                                    new Class[]{net.runelite.api.WorldView.class},
                                    (wv, m, a) -> {
                                        String n = m.getName();
                                        if (n.equals("npcs") || n.equals("players") || n.equals("worldEntities"))
                                            return emptySet;
                                        if (n.equals("getScene")) {
                                            return java.lang.reflect.Proxy.newProxyInstance(
                                                    net.runelite.api.Scene.class.getClassLoader(),
                                                    new Class[]{net.runelite.api.Scene.class},
                                                    (s, sm, sa) -> sm.getName().equals("getTiles")? new net.runelite.api.Tile[4][104][104] : null);
                                        }
                                        if (n.equals("getSizeX") || n.equals("getSizeY")) return 0;
                                        if (m.getReturnType() == int.class) return 0;
                                        if (m.getReturnType() == boolean.class) return false;
                                        return null;
                                    });

                        case "getScene":
                            // some code calls client.getScene() directly
                            return null;
                        case "getCameraX":
                        case "getCameraY":
                        case "getCameraZ":
                        case "getCameraPitch":
                        case "getCameraYaw":
                            return 0;
                        case "getPlane":
                            return 0;
                        case "getLocalPlayer":
                            return java.lang.reflect.Proxy.newProxyInstance(
                                    net.runelite.api.Player.class.getClassLoader(),
                                    new Class[]{net.runelite.api.Player.class},
                                    (p, m, a) -> {
                                        String name = m.getName();
                                        if (name.equals("getName")) return "You";
                                        if (name.equals("getWorldLocation"))
                                            return new net.runelite.api.coords.WorldPoint(3200, 3200, 0);
                                        if (name.equals("getLocalLocation"))
                                            return new net.runelite.api.coords.LocalPoint(0, 0);
                                        if (name.equals("getCombatLevel")) return 3;
                                        if (m.getReturnType() == int.class) return 0;
                                        if (m.getReturnType() == boolean.class) return false;
                                        return null;
                                    });
                        case "getPlayers":
                            return new java.util.ArrayList<>();
                        case "getPlayerMenuTypes":
                            return new String[8];
                        case "getWorldType":
                            return java.util.EnumSet.noneOf(net.runelite.api.WorldType.class);
                        case "getWorld":
                            return 1;
                        case "getVarpValue":
                            return 0;
                        case "getSpriteOverrides":
                            return null;
                        case "getWidgetSprites":
                            return null;
                        case "getCanvas":
                            return null;
                        case "getGameState":
                            // Stay on login screen for first 20 seconds so plugins can start without NPEs
                            return System.currentTimeMillis() - startTime < 20000
                                    ? net.runelite.api.GameState.LOGIN_SCREEN
                                    : net.runelite.api.GameState.LOGGED_IN;
                        case "isClientThread":
                            return true;
                        case "getVarbitValue":
                            return 0;
                        case "getViewportXOffset":
                            return 0;
                        case "getViewportYOffset":
                            return 0;
                        case "getMouseCanvasPosition":
                            return new net.runelite.api.Point(0, 0);
                        case "getWidget":
                            return null;
                        case "createItemSprite":
                            return null;
                        case "getItemDefinition":
                            // return a dummy that won't NPE on getName()
                            return new net.runelite.api.ItemComposition() {
                                @Override
                                public IterableHashTable<Node> getParams() {
                                    return null;
                                }

                                @Override
                                public int getIntValue(int paramID) {
                                    return 0;
                                }

                                @Override
                                public void setValue(int paramID, int value) {

                                }

                                @Override
                                public String getStringValue(int paramID) {
                                    return "";
                                }

                                @Override
                                public void setValue(int paramID, String value) {

                                }

                                @Override
                                public long getLongValue(int paramID) {
                                    return 0;
                                }

                                @Override
                                public void setValue(int paramID, long value) {

                                }

                                public String getName() {
                                    return "";
                                }

                                @Override
                                public String getMembersName() {
                                    return "";
                                }

                                @Override
                                public void setName(String name) {

                                }

                                @Override
                                public int getId() {
                                    return 0;
                                }

                                public int getNote() {
                                    return -1;
                                }

                                public int getLinkedNoteId() {
                                    return -1;
                                }

                                public int getPlaceholderTemplateId() {
                                    return -1;
                                }

                                @Override
                                public int getPrice() {
                                    return 0;
                                }

                                @Override
                                public int getHaPrice() {
                                    return 0;
                                }

                                @Override
                                public boolean isMembers() {
                                    return false;
                                }

                                @Override
                                public boolean isStackable() {
                                    return false;
                                }

                                @Override
                                public boolean isTradeable() {
                                    return false;
                                }

                                @Override
                                public String[] getInventoryActions() {
                                    return new String[0];
                                }

                                @Override
                                public String[][] getSubops() {
                                    return new String[0][];
                                }

                                @Override
                                public int getShiftClickActionIndex() {
                                    return 0;
                                }

                                @Override
                                public void setShiftClickActionIndex(int shiftClickActionIndex) {

                                }

                                @Override
                                public int getInventoryModel() {
                                    return 0;
                                }

                                @Override
                                public void setInventoryModel(int model) {

                                }

                                @Override
                                public @Nullable short[] getColorToReplace() {
                                    return new short[0];
                                }

                                @Override
                                public void setColorToReplace(short[] colorsToReplace) {

                                }

                                @Override
                                public @Nullable short[] getColorToReplaceWith() {
                                    return new short[0];
                                }

                                @Override
                                public void setColorToReplaceWith(short[] colorToReplaceWith) {

                                }

                                @Override
                                public @Nullable short[] getTextureToReplace() {
                                    return new short[0];
                                }

                                @Override
                                public void setTextureToReplace(short[] textureToFind) {

                                }

                                @Override
                                public @Nullable short[] getTextureToReplaceWith() {
                                    return new short[0];
                                }

                                @Override
                                public void setTextureToReplaceWith(short[] textureToReplaceWith) {

                                }

                                @Override
                                public int getXan2d() {
                                    return 0;
                                }

                                @Override
                                public int getYan2d() {
                                    return 0;
                                }

                                @Override
                                public int getZan2d() {
                                    return 0;
                                }

                                @Override
                                public void setXan2d(int angle) {

                                }

                                @Override
                                public void setYan2d(int angle) {

                                }

                                @Override
                                public void setZan2d(int angle) {

                                }

                                @Override
                                public int getAmbient() {
                                    return 0;
                                }

                                @Override
                                public int getContrast() {
                                    return 0;
                                }

                                public int getPlaceholderId() {
                                    return -1;
                                }
                            };

                        case "getSkillExperiences":
                            return xpArray;
                        case "getBoostedLevels":
                        case "getCurrentLevels":
                            return boostedArray;
                        case "getRealLevels":
                        case "getLevels":
                            return realArray;
                        case "getBoostedSkillLevel":
                            net.runelite.api.Skill skill = (net.runelite.api.Skill) args[0];
                            return boostedArray[skill.ordinal()];
                        case "getRealSkillLevel":
                            net.runelite.api.Skill skill2 = (net.runelite.api.Skill) args[0];
                            return realArray[skill2.ordinal()];
                        case "getSkillExperience":
                            net.runelite.api.Skill skill3 = (net.runelite.api.Skill) args[0];
                            return xpArray[skill3.ordinal()];

                        default:
                            Class<?> rt = method.getReturnType();
                            if (rt == boolean.class) return false;
                            if (rt == int.class) return 0;
                            if (rt == long.class) return 0L;
                            if (rt == float.class) return 0f;
                            if (rt == double.class) return 0d;
                            return null;
                    }
                }
        );
    }
    // --- VOID-634 PATCH END ---

    private static class OutageException extends RuntimeException {
        private OutageException(Throwable cause) {
            super(cause);
        }
    }

    private boolean checkOutages() {
        RuntimeConfig rtc = runtimeConfigLoader.tryGet();
        if (rtc != null) {
            return rtc.showOutageMessage();
        }
        return false;
    }
}