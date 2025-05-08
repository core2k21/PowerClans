package me.katze.powerclans.utility;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.HashMap;
import java.util.Map;

public class ArmorUtility {

    public static Color getColorByName(String name) {
        switch (name.toUpperCase()) {
            case "RED": return Color.fromRGB(255, 0, 0);
            case "BLUE": return Color.fromRGB(0, 0, 255);
            case "GREEN": return Color.fromRGB(0, 255, 0);
            case "YELLOW": return Color.fromRGB(255, 255, 0);
            case "PURPLE": return Color.fromRGB(128, 0, 128);
            case "PINK": return Color.fromRGB(255, 192, 203);
            default: return null;
        }
    }

    public static String getHexColorByName(String name) {
        switch (name.toUpperCase()) {
            case "RED": return "#ff0000";
            case "BLUE": return "#0000ff";
            case "GREEN": return "#00ff00";
            case "YELLOW": return "#ffff00";
            case "PURPLE": return "#800080";
            case "PINK": return "#ffc0cb";
            case "BLACK": return "#000000";
            case "WHITE": return "#ffffff";
            case "GRAY": return "#808080";
            case "ORANGE": return "#ffa500";
            case "BROWN": return "#8b4513";
            case "AQUA": return "#00ffff";
            default: return null;
        }
    }

    private static final Map<String, ItemStack> armorCache = new HashMap<>();

    public static ItemStack createColoredLeatherArmor(Color color, EquipmentSlot slot) {
        String key = slot.name() + "-" + color.asRGB();
        if (armorCache.containsKey(key)) {
            return armorCache.get(key).clone();
        }

        ItemStack itemStack;
        switch (slot) {
            case CHEST_PLATE:
                itemStack = new ItemStack(Material.LEATHER_CHESTPLATE);
                break;
            case LEGGINGS:
                itemStack = new ItemStack(Material.LEATHER_LEGGINGS);
                break;
            case BOOTS:
                itemStack = new ItemStack(Material.LEATHER_BOOTS);
                break;
            case HELMET:
                itemStack = new ItemStack(Material.LEATHER_HELMET);
                break;
            default:
                throw new IllegalArgumentException("Unsupported slot: " + slot);
        }

        LeatherArmorMeta meta = (LeatherArmorMeta) itemStack.getItemMeta();
        meta.setColor(color);
        itemStack.setItemMeta(meta);

        armorCache.put(key, itemStack);
        return itemStack.clone();
    }

    public static ItemStack createColoredLeatherChestPlate(Color color) {
        return createColoredLeatherArmor(color, EquipmentSlot.CHEST_PLATE);
    }
}
