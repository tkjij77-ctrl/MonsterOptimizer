package me.you.monsteroptimizer;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class ChunkManager {
    private boolean enabled = false;
    private int unloadDistance = 64;

    public void unloadInactiveChunks() {
        if (!enabled) return;
        for (World world : Bukkit.getWorlds()) {
            Chunk[] loaded = world.getLoadedChunks();
            for (Chunk chunk : loaded) {
                if (chunk.isForceLoaded()) continue;
                if (isFarFromPlayers(chunk, unloadDistance)) {
                    world.unloadChunk(chunk);
                }
            }
        }
    }

    private boolean isFarFromPlayers(Chunk chunk, int dist) {
        for (Player p : chunk.getWorld().getPlayers()) {
            if (p.getLocation().getChunk().getX() == chunk.getX()
                    && p.getLocation().getChunk().getZ() == chunk.getZ()) return false;
            int dx = Math.abs(p.getLocation().getChunk().getX() - chunk.getX());
            int dz = Math.abs(p.getLocation().getChunk().getZ() - chunk.getZ());
            if (dx <= dist && dz <= dist) return false;
        }
        return true;
    }

    public void setEnabled(boolean en) { this.enabled = en; }
    public void setUnloadDistance(int dist) { this.unloadDistance = dist; }
}