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
            case "WHITE":      return "&#FFFFFF"; // Чистый белый
            case "LIGHT_GRAY": return "&#C0C0C0"; // Светлый серый, мягкий
            case "GRAY":       return "&#888888"; // Средний серый
            case "BLACK":      return "&#1E1E1E"; // Очень тёмно-серый, не угольно-чёрный
            case "RED":        return "&#FF6B6B"; // Ярко-красный, но не режет глаза
            case "DARK_RED":   return "&#A83232"; // Приглушённый тёмно-красный
            case "ORANGE":     return "&#FFA552"; // Тёплый, менее кислотный
            case "YELLOW":     return "&#FFEB6E"; // Мягкий жёлтый, как у ванили
            case "LIME":       return "&#80FF80"; // Светло-зелёный, не кислотный
            case "DARK_GREEN": return "&#2E8B57"; // Цвет морской зелени
            case "CYAN":       return "&#76EEC6"; // Бирюзовый, приятный глазу
            case "BLUE":       return "&#6A8DFF"; // Лёгкий синий, не слишком яркий
            case "DARK_BLUE":  return "&#2A3F9D"; // Глубокий, но не «мрачный» синий
            case "PURPLE":     return "&#B57EDC"; // Лавандовый фиолетовый
            default:           return "&#1E1E1E"; // Мягкий чёрный как fallback
        }
    }
}