package me.you.monsteroptimizer;

import org.bukkit.Bukkit;

public class TPSMonitor implements Runnable {
    private static final int WINDOW = 60; // 3 ثواني
    private final long[] durations = new long[WINDOW];
    private int index = 0;
    private long lastNano = System.nanoTime();
    private double tps = 20.0;

    @Override
    public void run() {
        long now = System.nanoTime();
        long dur = now - lastNano;
        lastNano = now;
        synchronized (durations) {
            durations[index % WINDOW] = dur;
            index++;
        }
        int count = Math.min(index, WINDOW);
        long sum = 0;
        for (int i = 0; i < count; i++) sum += durations[i];
        double avg = count > 0 ? (double)sum / count : 1_000_000_000.0 / 20;
        tps = avg > 0 ? Math.min(1_000_000_000.0 / avg, 20.0) : 20.0;

        // دمج القيمة من server.getTPS() إن وجدت (للدقة في Paper)
        try {
            double[] serverTPS = Bukkit.getServer().getTPS();
            if (serverTPS.length > 0) {
                tps = (tps + serverTPS[0]) / 2.0; // متوسط القيمتين
            }
        } catch (NoSuchMethodError ignored) {}
    }

    public double getTPS() { return tps; }
}