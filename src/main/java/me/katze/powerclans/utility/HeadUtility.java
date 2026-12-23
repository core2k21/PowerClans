package me.katze.powerclans.utility;

import com.destroystokyo.paper.profile.PlayerProfile;
import de.tr7zw.changeme.nbtapi.NBTCompound;
import de.tr7zw.changeme.nbtapi.NBTItem;
import de.tr7zw.changeme.nbtapi.NBTListCompound;
import me.katze.powerclans.PowerClans;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class HeadUtility {

    private static volatile boolean mojangEnabled = true;
    private static final AtomicInteger failureCount = new AtomicInteger(0);
    private static final int MAX_FAILURES = 3;

    public static ItemStack getCustomSkull(String base64) {
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        NBTItem nbtItem = new NBTItem(skull);

        NBTCompound skullOwner = nbtItem.addCompound("SkullOwner");
        skullOwner.setString("Id", UUID.randomUUID().toString());

        NBTCompound properties = skullOwner.addCompound("Properties");
        NBTListCompound textures = properties.getCompoundList("textures").addCompound();
        textures.setString("Value", base64);

        return nbtItem.getItem();
    }

    public static ItemStack getPlayerHead(String playerName) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();

        if (meta == null) {
            return head;
        }

        String displayName = PowerClans.getInstance().getLanguageManager().getMessagesConfig()
                .getString("player-head");
        if (playerName == null || playerName.trim().isEmpty() || playerName.equalsIgnoreCase("null")) {
            meta.setDisplayName(StringUtility.getMessage(displayName.replace("{player}", "")));
            head.setItemMeta(meta);
            return head;
        }

        meta.setDisplayName(StringUtility.getMessage(displayName.replace("{player}", playerName)));

        Player onlinePlayer = Bukkit.getPlayerExact(playerName);
        if (onlinePlayer != null) {
            try {
                PlayerProfile profile = onlinePlayer.getPlayerProfile();
                if (profile.hasTextures()) {
                    meta.setPlayerProfile(profile);
                    head.setItemMeta(meta);
                    return head;
                }
            } catch (Throwable ignored) {
            }
        }

        try {
            PlayerProfile cachedProfile = Bukkit.createProfile(playerName);
            if (cachedProfile.completeFromCache(true) && cachedProfile.hasTextures()) {
                meta.setPlayerProfile(cachedProfile);
                head.setItemMeta(meta);
                return head;
            }
        } catch (Throwable ignored) {
        }

        if (!mojangEnabled) {
            head.setItemMeta(meta);
            return head;
        }

        if (!Bukkit.getOnlineMode()) {
            mojangEnabled = false;
            head.setItemMeta(meta);
            return head;
        }

        try {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
            meta.setOwningPlayer(offlinePlayer);
        } catch (Throwable t) {
            if (failureCount.incrementAndGet() >= MAX_FAILURES) {
                mojangEnabled = false;
            }
        }

        head.setItemMeta(meta);
        return head;
    }
}
