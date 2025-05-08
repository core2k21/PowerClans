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
            case "RED":
            case "&C": return Color.fromRGB(255, 85, 85);
            case "BLUE":
            case "&9": return Color.fromRGB(85, 85, 255);
            case "GREEN":
            case "&A": return Color.fromRGB(85, 255, 85);
            case "YELLOW":
            case "&E": return Color.fromRGB(255, 255, 85);
            case "PURPLE":
            case "&5": return Color.fromRGB(170, 0, 170);
            case "PINK":
            case "&D": return Color.fromRGB(255, 85, 255);
            case "GRAY":
            case "&7": return Color.fromRGB(170, 170, 170);
            case "DARK_GRAY":
            case "&8": return Color.fromRGB(85, 85, 85);
            case "BLACK":
            case "&0": return Color.fromRGB(0, 0, 0);
            case "WHITE":
            case "&F": return Color.fromRGB(255, 255, 255);
            case "AQUA":
            case "&B": return Color.fromRGB(85, 255, 255);
            case "DARK_RED":
            case "&4": return Color.fromRGB(170, 0, 0);
            case "DARK_GREEN":
            case "&2": return Color.fromRGB(0, 170, 0);
            case "DARK_BLUE":
            case "&1": return Color.fromRGB(0, 0, 170);
            case "GOLD":
            case "&6": return Color.fromRGB(255, 170, 0);
            case "DARK_AQUA":
            case "&3": return Color.fromRGB(0, 170, 170);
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
