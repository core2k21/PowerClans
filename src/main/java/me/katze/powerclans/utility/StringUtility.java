package me.katze.powerclans.utility;

import org.bukkit.ChatColor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringUtility {
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    public static String getMessage(String string) {
        String translated = ChatColor.translateAlternateColorCodes('&', string);

        Matcher matcher = HEX_PATTERN.matcher(translated);
        StringBuffer buffer = new StringBuffer();

        while (matcher.find()) {
            String hexCode = matcher.group(1);
            StringBuilder hex = new StringBuilder("§x");
            for (char c : hexCode.toCharArray()) {
                hex.append('§').append(c);
            }
            matcher.appendReplacement(buffer, hex.toString());
        }

        matcher.appendTail(buffer);
        return buffer.toString();
    }

    public static String removeColor(String input) {
        return ChatColor.stripColor(input);
    }

    public static String getHexCodeByName(String colorName) {
        switch (colorName.toUpperCase()) {
            case "WHITE":      return "&#FFFFFF";
            case "LIGHT_GRAY": return "&#AAAAAA";
            case "GRAY":       return "&#555555";
            case "BLACK":      return "&#000000";
            case "RED":        return "&#FF5555";
            case "DARK_RED":   return "&#AA0000";
            case "ORANGE":     return "&#FFAA00";
            case "YELLOW":     return "&#FFFF55";
            case "LIME":       return "&#55FF55";
            case "DARK_GREEN": return "&#00AA00";
            case "CYAN":       return "&#55FFFF";
            case "BLUE":       return "&#5555FF";
            case "DARK_BLUE":  return "&#0000AA";
            case "PURPLE":     return "&#AA00AA";
            default:           return "&#000000";
        }
    }
}