package me.you.monsteroptimizer;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import java.util.List;

public class EntityManager {
    private int aiDisableRange = 0;

    public void clearExcessDrops() {
        ConfigManager cfg = MonsterOptimizer.getInstance().getConfigManager();
        int max = cfg.getMaxDropsPerWorld();
        int batch = cfg.getClearBatchSize();
        for (World world : Bukkit.getWorlds()) {
            List<Item> items = world.getEntitiesByClass(Item.class);
            if (items.size() > max) {
                items.sort((a, b) -> Integer.compare(a.getTicksLived(), b.getTicksLived()));
                int toRemove = Math.min(items.size() - max, batch);
                for (int i = 0; i < toRemove; i++) {
                    items.get(i).remove();
                }
            }
        }
    }

    public void setAIDisableRange(int range) { this.aiDisableRange = range; }

    public void applyAIDisable() {
        if (aiDisableRange <= 0) {
            for (World world : Bukkit.getWorlds()) {
                for (LivingEntity e : world.getLivingEntities()) {
                    if (!(e instanceof Player) && !e.hasAI()) e.setAI(true);
                }
            }
            return;
        }
        for (World world : Bukkit.getWorlds()) {
            for (LivingEntity e : world.getLivingEntities()) {
                if (e instanceof Player) continue;
                boolean near = e.getLocation().getNearbyPlayers(aiDisableRange).size() > 0;
                e.setAI(near);
            }
        }
    }
}