package me.katze.powerclans.task;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.manager.DatabaseManager;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

public class SaveDataTask extends BukkitRunnable {

    @Override
    public void run() {
        PowerClans plugin = PowerClans.getInstance();
        DatabaseManager database = plugin.getDatabase();
        if (database == null) {
            return;
        }
        DatabaseManager.DataSnapshot snapshot = database.snapshot();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            if (plugin.isEnabled()) {
                database.save(snapshot);
            }
        });
    }
}
