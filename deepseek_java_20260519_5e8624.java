package me.you.monsteroptimizer;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

public class EmergencyHandler {
    private int currentStage = -1;   // -1 = عادي
    private int manualStage = -1;
    private int currentViewDistance = -1;
    private int normalViewDistance = -1;

    public void evaluate() {
        double tps = MonsterOptimizer.getInstance().getTpsMonitor().getTPS();
        int autoStage = -1;
        for (int stage : new int[]{10, 12, 15, 18}) {
            if (tps < stage) { autoStage = stage; break; }
        }
        int target = manualStage != -1 ? manualStage : autoStage;
        if (target != currentStage) {
            applyStage(target);
        }
    }

    private void applyStage(int stage) {
        ConfigManager cfg = MonsterOptimizer.getInstance().getConfigManager();
        if (stage == -1) {
            restoreNormal();
            return;
        }
        ConfigurationSection sec = cfg.getStageConfig(stage);
        if (sec == null) return;

        int vd = sec.getInt("view-distance", 6);
        int sim = (int)(vd * cfg.getSimulationMultiplier());
        VersionHelper.setAllWorldsViewDistances(vd, sim);
        currentViewDistance = vd;

        boolean mobSpawning = sec.getBoolean("mob-spawning", true);
        for (World w : Bukkit.getWorlds()) w.setGameRule(GameRule.DO_MOB_SPAWNING, mobSpawning);

        int aiRange = sec.getInt("disable-ai-range", 32);
        MonsterOptimizer.getInstance().getEntityManager().setAIDisableRange(aiRange);

        boolean unload = sec.getBoolean("unload-chunks", false);
        MonsterOptimizer.getInstance().getChunkManager().setEnabled(unload);

        currentStage = stage;
        log("Activated emergency stage " + stage);
    }

    public void restoreNormal() {
        if (normalViewDistance <= 0) normalViewDistance = MonsterOptimizer.getInstance()
                .getConfigManager().getViewDistanceForPlayers(Bukkit.getOnlinePlayers().size());
        int sim = (int)(normalViewDistance * MonsterOptimizer.getInstance().getConfigManager().getSimulationMultiplier());
        VersionHelper.setAllWorldsViewDistances(normalViewDistance, sim);
        for (World w : Bukkit.getWorlds()) w.setGameRule(GameRule.DO_MOB_SPAWNING, true);
        MonsterOptimizer.getInstance().getEntityManager().setAIDisableRange(0);
        MonsterOptimizer.getInstance().getChunkManager().setEnabled(false);
        currentViewDistance = normalViewDistance;
        currentStage = -1;
        log("Restored normal operation.");
    }

    public void adjustViewDistanceForPlayerCount() {
        int players = Bukkit.getOnlinePlayers().size();
        normalViewDistance = MonsterOptimizer.getInstance().getConfigManager().getViewDistanceForPlayers(players);
        if (currentStage == -1) {
            int sim = (int)(normalViewDistance * MonsterOptimizer.getInstance().getConfigManager().getSimulationMultiplier());
            VersionHelper.setAllWorldsViewDistances(normalViewDistance, sim);
            currentViewDistance = normalViewDistance;
        }
    }

    public void setManualStage(int stage) { this.manualStage = stage; evaluate(); }
    public int getCurrentStage() { return currentStage; }
    public int getCurrentViewDistance() { return currentViewDistance; }
    public void restoreFullNormal() { manualStage = -1; restoreNormal(); }

    private void log(String msg) {
        MonsterOptimizer.getInstance().getLogger().info("[Emergency] " + msg);
    }
}