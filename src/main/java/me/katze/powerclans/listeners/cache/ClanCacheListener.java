package me.katze.powerclans.listeners.cache;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.holder.EquipmentPacketHolder;
import me.katze.powerclans.utility.ArmorUtility;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClanCacheListener implements Listener {

    public static final Map<String, EquipmentPacketHolder> CACHE = new ConcurrentHashMap<>();
    public static final Map<Integer, String> ENTITY_ID_INDEX = new ConcurrentHashMap<>();

    @EventHandler
    public void onLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();

        Bukkit.getScheduler().runTaskAsynchronously(PowerClans.getInstance(), () -> {
            String name = player.getName();
            String clan = PowerClans.getInstance().getDatabase().getForceUserClan(name);
            if (clan == null) return;

            String colorName = PowerClans.getInstance().getDatabase().getGlowColor(clan);
            if (colorName == null) return;

            Color color = ArmorUtility.getColorByName(colorName);
            if (color == null) return;

            EquipmentPacketHolder holder = new EquipmentPacketHolder(clan, color, player);
            CACHE.put(name, holder);
            ENTITY_ID_INDEX.put(player.getEntityId(), name);
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        CACHE.remove(player.getName());
        ENTITY_ID_INDEX.remove(player.getEntityId());
    }
}

