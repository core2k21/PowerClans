package me.katze.powerclans.task.cache;

import me.katze.powerclans.PowerClans;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class GlowCacheTask extends BukkitRunnable {

    @Override
    public void run() {
        for (String string : PowerClans.getInstance().getDatabase().getClans()) {
            String glowColor = PowerClans.getInstance().getDatabase().getForceGlowColor(string);

            PowerClans.getInstance().getDatabase().glowColorCacheMap.put(string, glowColor);
        }
    }
}
