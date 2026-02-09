package me.katze.powerclans.task;

import me.katze.powerclans.PowerClans;
import org.bukkit.scheduler.BukkitRunnable;

public class SaveDataTask extends BukkitRunnable {

    @Override
    public void run() {
        if (PowerClans.getInstance().getDatabase() != null) {
            PowerClans.getInstance().getDatabase().save();
        }
    }
}
