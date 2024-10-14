package me.katze.powerclans.utility;

import org.bukkit.ChatColor;

public class ColorUtility {
    public static String getMsg(String str) {
        return ChatColor.translateAlternateColorCodes('&', str);
    }

    public static String removeColor(String input) {
        return ChatColor.stripColor(input);
    }
}