package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;

public class DamageListener implements Listener {

    // Enchantment.FLAME was renamed from ARROW_FIRE in 1.20.5
    private static final Enchantment FLAME = resolveFlame();

    private static Enchantment resolveFlame() {
        for (String name : new String[]{"FLAME", "ARROW_FIRE"}) {
            try {
                return (Enchantment) Enchantment.class.getField(name).get(null);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onEntityDamage(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player)) return;

        Player player = (Player) e.getEntity();
        Player damager = null;
        
        boolean hasFire = false;

        if (e.getDamager() instanceof Player) {
            damager = (Player) e.getDamager();
            
            ItemStack weapon = damager.getInventory().getItemInMainHand();
            if (weapon != null) {
                hasFire = weapon.containsEnchantment(Enchantment.FIRE_ASPECT) ||
                        (FLAME != null && weapon.containsEnchantment(FLAME));
            }
        } else if (e.getDamager() instanceof Projectile) {
            Projectile projectile = (Projectile) e.getDamager();
            ProjectileSource shooter = projectile.getShooter();
            if (shooter instanceof Player) {
                damager = (Player) shooter;
                
                if (projectile.getFireTicks() > 0) {
                    hasFire = true;
                }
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
                
                if (hasFire) {
                    player.setFireTicks(0);
                }
            }
        }
    }
    
    @EventHandler
    public void onEntityCombustByEntity(EntityCombustByEntityEvent e) {
        if (!(e.getEntity() instanceof Player)) return;
        
        Player player = (Player) e.getEntity();
        Player damager = null;
        
        Entity combuster = e.getCombuster();
        if (combuster instanceof Player) {
            damager = (Player) combuster;
        } else if (combuster instanceof Projectile) {
            Projectile projectile = (Projectile) combuster;
            if (projectile.getShooter() instanceof Player) {
                damager = (Player) projectile.getShooter();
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
        
        if (playerClan.equals(damagerClan) && !powerClans.getDatabase().getPvp(damagerClan)) {
            e.setCancelled(true);
            player.setFireTicks(0);
        }
    }
}
