package me.katze.powerclans.task.cache;

import me.katze.powerclans.PowerClans;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ClanCacheTask extends BukkitRunnable {

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            String clan = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

            PowerClans.getInstance().getDatabase().clanCacheMap.put(player.getName(), clan);
        }
    }
}
