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
            default: return Color.fromRGB(255, 0, 0);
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
