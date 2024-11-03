package me.katze.powerclans.task;

import me.katze.powerclans.PowerClans;
import org.bukkit.Bukkit;

public class MultiplyingTask {

    public static void hourlyTask() {
        Bukkit.getScheduler().runTaskTimer(PowerClans.getInstance(), new Runnable() {
            @Override
            public void run() {
                PowerClans.getInstance().getDatabase().multiplyingClanBalance();
            }
            //}, 0L,
            // 72000L);
        }, 0L, 720L);
    }
}
