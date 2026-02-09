package me.katze.powerclans.utility;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.*;
import java.util.Base64;
import java.util.logging.Logger;

public class InventoryUtility {
    private static final Logger LOGGER = Logger.getLogger("PowerClans");

    public static ItemStack deserializeItemStack(String data) {
        if (data == null || data.isEmpty()) {
            return null;
        }

        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64.getDecoder().decode(data));
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);

            ItemStack itemStack = (ItemStack) dataInput.readObject();

            dataInput.close();
            return itemStack;
        } catch (IOException | ClassNotFoundException e) {
            LOGGER.severe("Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static String serializerItemStack(ItemStack itemStack) {
        if (itemStack == null) {
            return null;
        }

        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);

            dataOutput.writeObject(itemStack);

            dataOutput.close();
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (IOException e) {
            LOGGER.severe("Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static String serializer(Inventory inventory) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);

            dataOutput.writeInt(inventory.getSize());

            for (int i = 0; i < inventory.getSize(); i++) {
                ItemStack item = inventory.getItem(i);
                dataOutput.writeObject(item);
            }

            dataOutput.close();
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (IOException e) {
            LOGGER.severe(e.getMessage());
            return null;
        }
    }
    public static void deserialize(Inventory inventory, String data) {
        if (data == null || data.isEmpty()) {
            inventory.clear();
            return;
        }

        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64.getDecoder().decode(data));
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);

            int size = dataInput.readInt();
            inventory.clear();

            for (int i = 0; i < size; i++) {
                ItemStack item = (ItemStack) dataInput.readObject();

                if (i < inventory.getSize()) {
                    inventory.setItem(i, item);
                }
            }

            dataInput.close();
        } catch (IOException | ClassNotFoundException e) {
            LOGGER.severe("Error: " + e.getMessage());
        }
    }

    public static ItemStack getWoolByColor(String colorName) {
        if (colorName == null) return null;

        String mappedColor = mapToValidDyeColor(colorName.toUpperCase());
        if (mappedColor == null) return null;

        try {
            Material woolMaterial = Material.valueOf(mappedColor + "_WOOL");
            return new ItemStack(woolMaterial);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String mapToValidDyeColor(String colorName) {
        switch (colorName) {
            case "DARK_RED": return "BROWN";
            case "DARK_GREEN": return "GREEN";
            case "DARK_BLUE": return "BLUE";
            case "LIGHT_GRAY": return "LIGHT_GRAY";
            case "GRAY": return "GRAY";
            case "RED": return "RED";
            case "BLACK": return "BLACK";
            case "WHITE": return "WHITE";
            case "ORANGE": return "ORANGE";
            case "YELLOW": return "YELLOW";
            case "LIME": return "LIME";
            case "CYAN": return "CYAN";
            case "BLUE": return "LIGHT_BLUE";
            case "PURPLE": return "PURPLE";
            default: return null;
        }
    }
}
