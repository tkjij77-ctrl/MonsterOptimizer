package me.you.monsteroptimizer;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class MonsterOptimizer extends JavaPlugin {
    private static MonsterOptimizer instance;
    private ConfigManager config;
    private TPSMonitor tpsMonitor;
    private EmergencyHandler emergencyHandler;
    private EntityManager entityManager;
    private ChunkManager chunkManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        config = new ConfigManager(this);
        tpsMonitor = new TPSMonitor();
        emergencyHandler = new EmergencyHandler();
        entityManager = new EntityManager();
        chunkManager = new ChunkManager();

        getCommand("monster").setExecutor(new MonsterCommand());

        // قياس TPS مستقل كل تكة (1 تكة)
        Bukkit.getScheduler().runTaskTimer(this, tpsMonitor, 1L, 1L);

        // تقييم الطوارئ كل ثانية
        Bukkit.getScheduler().runTaskTimer(this, emergencyHandler::evaluate, 0L, 20L);

        // تطبيق تعطيل AI وتنظيف القطع كل 10 ثوان
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            entityManager.applyAIDisable();
            chunkManager.unloadInactiveChunks();
        }, 0L, 200L);

        // تنظيف الأغراض الزائدة كل 20 ثانية (دفعات صغيرة)
        Bukkit.getScheduler().runTaskTimer(this, entityManager::clearExcessDrops, 0L, 400L);

        // تسجيل إحصائيات غير متزامن
        long logTicks = config.getLogIntervalSeconds() * 20L;
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, this::logStats, logTicks, logTicks);

        // ضبط الرؤية الابتدائي
        emergencyHandler.adjustViewDistanceForPlayerCount();

        // طباعة تحذير إذا كانت المنصة قديمة
        if (!VersionHelper.supportsSimulationDistance()) {
            getLogger().warning("Simulation distance is not supported – using view distance only.");
        }
    }

    @Override
    public void onDisable() {
        emergencyHandler.restoreFullNormal();
    }

    private void logStats() {
        config.logStats(tpsMonitor.getTPS(), Bukkit.getOnlinePlayers().size(),
                emergencyHandler.getCurrentViewDistance(), emergencyHandler.getCurrentStage());
    }

    public static MonsterOptimizer getInstance() { return instance; }
    public ConfigManager getConfigManager() { return config; }
    public TPSMonitor getTpsMonitor() { return tpsMonitor; }
    public EmergencyHandler getEmergencyHandler() { return emergencyHandler; }
    public EntityManager getEntityManager() { return entityManager; }
    public ChunkManager getChunkManager() { return chunkManager; }
}