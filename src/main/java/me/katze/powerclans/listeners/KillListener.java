package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import org.bukkit.event.entity.PlayerDeathEvent;

public class KillListener implements Listener {

    @EventHandler
    public void on(PlayerDeathEvent e) {

        Player player = e.getEntity().getPlayer();

        Player killer = e.getEntity().getKiller();

        if(player instanceof Player) {
            if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) != null) {
                PowerClans.getInstance().getDatabase().addUserDeath(player.getName());
            }
        }

        if (killer instanceof Player) {
            if (PowerClans.getInstance().getDatabase().getUserClan(killer.getName()) != null) {
                PowerClans.getInstance().getDatabase().addUserKill(killer.getName());
            }
        }
    }
}
