package me.katze.powerclans.utility;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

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

    public static ItemStack createColoredLeatherArmor(EquipmentSlot slot, Color color) {
        ItemStack itemStack = null;

        if (slot == EquipmentSlot.BOOTS) {
            itemStack = new ItemStack(Material.LEATHER_BOOTS);
        } else if (slot == EquipmentSlot.CHEST_PLATE) {
            itemStack = new ItemStack(Material.LEATHER_CHESTPLATE);
        } else if (slot == EquipmentSlot.HELMET) {
            itemStack = new ItemStack(Material.LEATHER_HELMET);
        } else if (slot == EquipmentSlot.LEGGINGS) {
            itemStack = new ItemStack(Material.LEATHER_LEGGINGS);
        } else {
            itemStack = new ItemStack(Material.LEATHER_CHESTPLATE);
        }

        LeatherArmorMeta meta = (LeatherArmorMeta) itemStack.getItemMeta();
        meta.setColor(color);
        itemStack.setItemMeta(meta);

        return itemStack;
    }
}
