package me.you.monsteroptimizer;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class ConfigManager {
    private final MonsterOptimizer plugin;
    private FileConfiguration config;

    public ConfigManager(MonsterOptimizer plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        plugin.reloadConfig();
        config = plugin.getConfig();
    }

    public ConfigurationSection getStageConfig(int stage) {
        return config.getConfigurationSection("tps.stages." + stage);
    }

    public int getViewDistanceForPlayers(int players) {
        ConfigurationSection th = config.getConfigurationSection("view-distance.thresholds");
        if (th == null) return 8;
        return th.getKeys(false).stream()
                .filter(k -> k.equals("default") || Integer.parseInt(k) >= players)
                .mapToInt(k -> th.getInt(k))
                .findFirst()
                .orElse(4);
    }

    public double getSimulationMultiplier() {
        return config.getDouble("view-distance.simulation-multiplier", 0.75);
    }

    public int getMaxDropsPerWorld() { return config.getInt("entity.max-drops-per-world", 100); }
    public int getClearBatchSize() { return config.getInt("entity.clear-batch-size", 10); }
    public int getLogIntervalSeconds() { return config.getInt("stats.log-interval-seconds", 30); }

    public void logStats(double tps, int players, int viewDist, int stage) {
        try {
            File file = new File(plugin.getDataFolder(), "stats.log");
            FileWriter fw = new FileWriter(file, true);
            fw.write(String.format("{\"time\":\"%s\",\"tps\":%.2f,\"players\":%d,\"view\":%d,\"stage\":%d}\n",
                    LocalDateTime.now(), tps, players, viewDist, stage));
            fw.close();
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to write stats.log");
        }
    }
}