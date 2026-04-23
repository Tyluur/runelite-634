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

        // Create a proxy Client that satisfies RuneLite's Guice injection
        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                String name = method.getName();
                Class<?> ret = method.getReturnType();

                switch (name) {
                    case "getCanvas":
                        return loaderApplet;
                    case "getBuildID":
                    case "getRevision":
                        return 634;
                    case "getGameState":
                        return GameState.LOGGED_IN;
                    case "initialize":
                    case "unblockStartup":
                    case "setConfiguration":
                        return null;
                    case "isClientThread":
                        return true;
                }

                if (ret == boolean.class) return false;
                if (ret == byte.class) return (byte) 0;
                if (ret == short.class) return (short) 0;
                if (ret == int.class) return 0;
                if (ret == long.class) return 0L;
                if (ret == float.class) return 0f;
                if (ret == double.class) return 0d;
                if (ret == char.class) return '\0';
                return null;
            }
        };

        final java.awt.Panel host = new java.awt.Panel(new java.awt.BorderLayout());
        host.add(loaderApplet, java.awt.BorderLayout.CENTER);
        host.setSize(765, 503);

        VOID_HOST = host; // <-- ADD THIS LINE

        return (Client) java.lang.reflect.Proxy.newProxyInstance(
                Client.class.getClassLoader(),
                new Class<?>[]{Client.class},
                (proxy, method, args) -> {
                    String n = method.getName();
                    switch (n) {
                        case "getPlayerMenuTypes": return new String[8];
                        case "getWorldType": return java.util.EnumSet.noneOf(net.runelite.api.WorldType.class);
                        case "getWorld": return 1;
                        case "getVarpValue": return 0;
                        case "getSpriteOverrides": return null;
                        case "getWidgetSprites": return null;
                        case "getCanvas": return null;
                        case "getCanvasWidth": return 765;
                        case "getCanvasHeight": return 503;
                        case "getGameState": return net.runelite.api.GameState.LOGIN_SCREEN;
                        case "isClientThread": return true;
                        case "getVarbitValue": return 0;
                        case "getRealDimensions": return new java.awt.Dimension(765, 503);
                        case "getViewportXOffset": return 0;
                        case "getViewportYOffset": return 0;
                        case "getMouseCanvasPosition": return new net.runelite.api.Point(0, 0);
                        case "getLocalPlayer": return null;
                        case "getWidget": return null;
                        case "createItemSprite": return null;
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

                                public String getName() { return ""; }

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

                                public int getNote() { return -1; }
                                public int getLinkedNoteId() { return -1; }
                                public int getPlaceholderTemplateId() { return -1; }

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

                                public int getPlaceholderId() { return -1; }
                            };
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