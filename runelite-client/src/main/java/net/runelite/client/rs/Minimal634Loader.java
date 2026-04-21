package net.runelite.client.rs;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;

public class Minimal634Loader {
    private static Object clientInstance;
    private static ClassLoader clientLoader;
    private static JFrame frame;
    private static JPanel pluginPanel;
    private static CardLayout pluginCards;

    public static synchronized Object load() throws Exception {
        System.setProperty("jagdx", "true"); // Forces DirectX detection
        System.setProperty("jaggl", "true"); // Forces OpenGL detection
        if (clientInstance != null) return clientInstance;

        File jar = new File("runelite-client/build/inject/client.jar");
        if (!jar.exists()) jar = new File("build/inject/client.jar");
        if (!jar.exists()) jar = new File("../libs/void-634.jar");
        if (!jar.exists()) jar = new File("libs/void-634.jar");
        if (!jar.exists()) throw new RuntimeException("void-634.jar not found");

        // Find clientlibs.jar in same directory as client.jar
        File libsJar = new File(jar.getParentFile(), "clientlibs.jar");
        if (!libsJar.exists()) {
            System.out.println("[634] WARNING: clientlibs.jar not found at " + libsJar.getAbsolutePath());
        }

        System.out.println("[634] Loading from: " + jar.getAbsolutePath());
        if (libsJar.exists()) {
            System.out.println("[634] Loading libs from: " + libsJar.getAbsolutePath());
        }

        // Load BOTH jars
        URL[] urls;
        if (libsJar.exists()) {
            urls = new URL[]{jar.toURI().toURL(), libsJar.toURI().toURL()};
        } else {
            urls = new URL[]{jar.toURI().toURL()};
        }

        clientLoader = new URLClassLoader(urls, Minimal634Loader.class.getClassLoader().getParent());

        Class<?> clientClass = clientLoader.loadClass("client");
        clientInstance = clientClass.getDeclaredConstructor().newInstance();

        clientInstance = clientClass.getDeclaredConstructor().newInstance();

// PATCH BEFORE INIT
        try {
            // The 634 client checks Class134.method1145() to build the UI
            // We need to make it return fake display modes
            Class<?> c134 = clientLoader.loadClass("Class134");

            // Patch the DirectDraw field to be null so it doesn't try to initialize
            java.lang.reflect.Field ddField = c134.getDeclaredField("aDirectDraw4607");
            ddField.setAccessible(true);

            // Can't modify final field easily, so patch the class that CALLS it
            // The options menu is built in Class348_Sub43.method2795
            // It checks if Class134 can be instantiated

            // Simpler: force the client to think we're on Windows with DirectX
            System.setProperty("os.name", "Windows XP"); // 634 checks this

            // Force the hardware detection flags
            Class<?> c36 = clientLoader.loadClass("Class36");
            java.lang.reflect.Field f = c36.getDeclaredField("anInt489");
            f.setAccessible(true);
            f.setInt(null, 2);

            // Also patch the Canvas field that stores the mode
            Class<?> canvas = clientLoader.loadClass("Canvas_Sub1");
            java.lang.reflect.Field mode = canvas.getDeclaredField("anInt62");
            mode.setAccessible(true);
            mode.setInt(null, 1); // 1 = hardware available

            System.out.println("[634] Patched display detection");
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ONLY applet setup – NO JFrame
        java.applet.Applet applet = (java.applet.Applet) clientInstance;
        applet.setStub(new java.applet.AppletStub() {
            public boolean isActive() {
                return true;
            }

            public URL getDocumentBase() {
                try {
                    return new URL("http://127.0.0.1");
                } catch (Exception e) {
                    return null;
                }
            }

            public URL getCodeBase() {
                try {
                    return new URL("http://127.0.0.1");
                } catch (Exception e) {
                    return null;
                }
            }

            public String getParameter(String n) {
                switch (n) {
                    case "worldid":
                        return "16";
                    case "lobbyid":
                        return "15";
                    case "lobbyaddress":
                        return "127.0.0.1";
                    case "demoid":
                        return "0";
                    case "demoaddress":
                        return "";
                    case "modewhere":
                        return "0";
                    case "modewhat":
                        return "0";
                    case "lang":
                        return "0";
                    case "objecttag":
                        return "0";
                    case "js":
                        return "1";
                    case "game":
                        return "0";
                    case "affid":
                        return "0";
                    case "advert":
                        return "1";
                    case "settings":
                        return "wwGlrZHF5gJcZl7tf7KSRh0MZLhiU0gI0xDX6DwZ-Qk";
                    case "country":
                        return "0";
                    case "haveie6":
                        return "0";
                    case "havefirefox":
                        return "1";
                    case "cookieprefix":
                        return "";
                    case "cookiehost":
                        return "127.0.0.1";
                    case "cachesubdirid":
                        return "0";
                    case "crashurl":
                        return "";
                    case "unsignedurl":
                        return "";
                    case "sitesettings_member":
                        return "1";
                    case "frombilling":
                        return "false";
                    case "sskey":
                        return "";
                    case "force64mb":
                        return "false";
                    case "worldflags":
                        return "8";
                    case "server":
                        return "127.0.0.1";
                    case "port":
                        return "43594";
                    case "colourid":
                        return "0";
                    default:
                        return null;
                }
            }

            public java.applet.AppletContext getAppletContext() {
                return null;
            }

            public void appletResize(int w, int h) {
            }
        });

        applet.init();
        applet.start();
        System.out.println("[634] Client started");

        return clientInstance;
    }

    public static ClassLoader getClientLoader() {
        return clientLoader;
    }

    public static JFrame getFrame() {
        return frame;
    }
}