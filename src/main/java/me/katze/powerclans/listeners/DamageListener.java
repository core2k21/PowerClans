package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.projectiles.ProjectileSource;

public class DamageListener implements Listener {

    @EventHandler
    public void on(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player)) return;

        Player player = (Player) e.getEntity();
        Player damager = null;

        if (e.getDamager() instanceof Player) {
            damager = (Player) e.getDamager();
        } else if (e.getDamager() instanceof Projectile) {
            Projectile projectile = (Projectile) e.getDamager();
            ProjectileSource shooter = projectile.getShooter();
            if (shooter instanceof Player) {
                damager = (Player) shooter;
            }
        }

        if (damager == null) return;

        for (String worldName : PowerClans.getInstance().DISABLED_WORLDS) {
            if (damager.getWorld().getName().equalsIgnoreCase(worldName)) {
                return;
            }
        }

        PowerClans powerClans = PowerClans.getInstance();

        String playerClan = powerClans.getDatabase().getUserClan(player.getName());
        String damagerClan = powerClans.getDatabase().getUserClan(damager.getName());

        if (playerClan == null || damagerClan == null) return;

        if (playerClan.equals(damagerClan)) {
            if (!powerClans.getDatabase().getPvp(damagerClan)) {
                e.setCancelled(true);
            }
        }
    }
}
