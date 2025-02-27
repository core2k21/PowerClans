package me.katze.powerclans.task;

import me.katze.powerclans.PowerClans;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class GlowTask extends BukkitRunnable {

    @Override
    public void run() {
        for (String clan : PowerClans.getInstance().getDatabase().getClans()) {
            boolean pvp_enabled = PowerClans.getInstance().getDatabase().getPvp(clan);

            if (pvp_enabled) {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()).equals(clan)) {
                        // выдать
                    }
                }
            } else {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()).equals(clan)) {
                        // убрать
                    }
                }
            }
        }
    }

}
