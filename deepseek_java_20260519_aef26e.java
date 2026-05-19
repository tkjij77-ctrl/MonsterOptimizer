package me.you.monsteroptimizer;

import org.bukkit.Bukkit;
import org.bukkit.World;

public class VersionHelper {
    private static Boolean simulationSupported = null;

    public static boolean supportsSimulationDistance() {
        if (simulationSupported == null) {
            try {
                World world = Bukkit.getWorlds().get(0);
                world.getClass().getMethod("setSimulationDistance", int.class);
                simulationSupported = true;
            } catch (NoSuchMethodException e) {
                simulationSupported = false;
            }
        }
        return simulationSupported;
    }

    public static void setAllWorldsViewDistances(int view, int sim) {
        for (World world : Bukkit.getWorlds()) {
            world.setViewDistance(view);
            if (supportsSimulationDistance()) {
                world.setSimulationDistance(sim);
            }
            // في الإصدارات القديمة جداً (أقل من 1.18) سيتم تجاهل محاكاة المسافة
        }
    }
}