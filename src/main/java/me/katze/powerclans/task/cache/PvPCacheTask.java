package me.katze.powerclans.task.cache;

import me.katze.powerclans.PowerClans;
import org.bukkit.scheduler.BukkitRunnable;

public class PvPCacheTask extends BukkitRunnable {

    @Override
    public void run() {
        for (String string : PowerClans.getInstance().getDatabase().getClans()) {
            boolean pvpEnabled = PowerClans.getInstance().getDatabase().getForcePvp(string);

            PowerClans.getInstance().getDatabase().pvpCacheMap.put(string, pvpEnabled);
        }
    }
}
