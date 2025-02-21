package me.katze.powerclans.task;

import me.katze.powerclans.PowerClans;
import org.bukkit.scheduler.BukkitRunnable;

public class MultiplyingTask extends BukkitRunnable {

    @Override
    public void run() {
        for (String string : PowerClans.getInstance().getDatabase().getClans()) {

        }
    }
}
