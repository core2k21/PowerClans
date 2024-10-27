package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import org.bukkit.event.entity.PlayerDeathEvent;

public class KillListener implements Listener {

    @EventHandler
    public void on(PlayerDeathEvent e) {

        Player target = e.getEntity().getPlayer();

        Player killer = e.getEntity().getKiller();

        if (target instanceof Player && killer instanceof Player) {
            if (PowerClans.getInstance().getDatabase().getUserClan(target.getName()) != null) {
                PowerClans.getInstance().getDatabase().addUserDeath(target.getName());
            }

            if (PowerClans.getInstance().getDatabase().getUserClan(killer.getName()) != null) {
                PowerClans.getInstance().getDatabase().addUserKill(killer.getName());
            }
        }
    }
}
