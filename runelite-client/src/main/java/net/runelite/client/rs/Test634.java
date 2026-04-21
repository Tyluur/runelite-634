package net.runelite.client.rs;

import net.runelite.client.Client634;

public class Test634 {
    public static void main(String[] args) throws Exception {
        System.out.println("=== 634 Minimal Loader Test ===");
        Object rawClient = Minimal634Loader.load();
        Client634 wrapper = new Client634(rawClient);

        // Poll for 30 seconds to see values change
        for (int i = 0; i < 30; i++) {
            System.out.printf("Tick %d - State: %d, Cycle: %d%n",
                    i, wrapper.getGameState(), wrapper.getGameCycle());
            Thread.sleep(1000);
        }
    }
}