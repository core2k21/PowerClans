package me.katze.powerclans.utility;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import io.github.retrooper.packetevents.util.SpigotReflectionUtil;
import me.katze.powerclans.PowerClans;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ArmorUtility {
    private static final Map<String, ItemStack> armorCache = new ConcurrentHashMap<>();

    public static Color getColorByName(String name) {
        switch (name.toUpperCase()) {
            case "RED":
            case "&C":
            case "КРАСНЫЙ":
                return Color.fromRGB(255, 85, 85);
            case "BLUE":
            case "&9":
            case "ГОЛУБОЙ":
                return Color.fromRGB(85, 85, 255);
            case "GREEN":
            case "&A":
            case "ЗЕЛЕНЫЙ":
                return Color.fromRGB(85, 255, 85);
            case "YELLOW":
            case "&E":
            case "ЖЕЛТЫЙ":
                return Color.fromRGB(255, 255, 85);
            case "PURPLE":
            case "&5":
            case "ФИОЛЕТОВЫЙ":
                return Color.fromRGB(170, 0, 170);
            case "PINK":
            case "&D":
            case "РОЗОВЫЙ":
                return Color.fromRGB(255, 85, 255);
            case "GRAY":
            case "&7":
            case "СЕРЫЙ":
                return Color.fromRGB(170, 170, 170);
            case "DARK_GRAY":
            case "&8":
            case "ЧЕРНЫЙ":
                return Color.fromRGB(85, 85, 85);
            case "BLACK":
            case "&0":
                return Color.fromRGB(0, 0, 0);
            case "WHITE":
            case "&F":
            case "БЕЛЫЙ":
                return Color.fromRGB(255, 255, 255);
            case "AQUA":
            case "&B":
            case "БИРЮЗОВЫЙ":
                return Color.fromRGB(85, 255, 255);
            case "DARK_RED":
            case "&4":
            case "ТЕМНО-КРАСНЫЙ":
                return Color.fromRGB(170, 0, 0);
            case "DARK_GREEN":
            case "&2":
            case "ТЕМНО-ЗЕЛЕНЫЙ":
                return Color.fromRGB(0, 170, 0);
            case "DARK_BLUE":
            case "&1":
            case "ТЕМНО-СИНИЙ":
                return Color.fromRGB(0, 0, 170);
            case "GOLD":
            case "&6":
            case "ЗОЛОТОЙ":
                return Color.fromRGB(255, 170, 0);
            case "DARK_AQUA":
            case "&3":
            case "ТЕМНО-БИРЮЗОВЫЙ":
                return Color.fromRGB(0, 170, 170);
            default:
                return null;
        }
    }

    public static ItemStack createColoredLeatherArmor(Color color, EquipmentSlot slot) {
        String key = slot.name() + "-" + color.asRGB();
        return armorCache.computeIfAbsent(key, ignored -> {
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
            return itemStack;
        }).clone();
    }

    public static void refreshArmorPackets(Player target) {
        String glowColor = PowerClans.getInstance().getDatabase().getGlowColor(target.getName());
        if (glowColor == null || glowColor.equalsIgnoreCase("none")) {
            resetArmorPackets(target);
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getUserClan(target.getName());

        if (clanName == null) {
            return;
        }

        Color color = getColorByName(glowColor);
        if (color == null) return;

        ItemStack[] armorItems = new ItemStack[]{
                createColoredLeatherArmor(color, EquipmentSlot.HELMET),
                createColoredLeatherArmor(color, EquipmentSlot.CHEST_PLATE),
                createColoredLeatherArmor(color, EquipmentSlot.LEGGINGS),
                createColoredLeatherArmor(color, EquipmentSlot.BOOTS)
        };

        org.bukkit.inventory.PlayerInventory inv = target.getInventory();
        ItemStack main = inv.getItemInMainHand();
        ItemStack off = inv.getItemInOffHand();

        List<Equipment> equipmentList = new ArrayList<>(6);
        equipmentList.add(new Equipment(EquipmentSlot.HELMET, SpigotReflectionUtil.decodeBukkitItemStack(armorItems[0])));
        equipmentList.add(new Equipment(EquipmentSlot.CHEST_PLATE, SpigotReflectionUtil.decodeBukkitItemStack(armorItems[1])));
        equipmentList.add(new Equipment(EquipmentSlot.LEGGINGS, SpigotReflectionUtil.decodeBukkitItemStack(armorItems[2])));
        equipmentList.add(new Equipment(EquipmentSlot.BOOTS, SpigotReflectionUtil.decodeBukkitItemStack(armorItems[3])));
        equipmentList.add(new Equipment(EquipmentSlot.MAIN_HAND, SpigotReflectionUtil.decodeBukkitItemStack(main)));
        equipmentList.add(new Equipment(EquipmentSlot.OFF_HAND, SpigotReflectionUtil.decodeBukkitItemStack(off)));

        WrapperPlayServerEntityEquipment packet = new WrapperPlayServerEntityEquipment(target.getEntityId(), equipmentList);

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            String viewerClanName = PowerClans.getInstance().getDatabase().getUserClan(viewer.getName());
            if (viewerClanName == null) {
                continue;
            }

            if (!viewer.equals(target) && viewerClanName.equals(clanName)) {
                PacketEvents.getAPI().getPlayerManager().sendPacket(viewer, packet);
            }
        }
    }

    public static void resetArmorPackets(Player target) {
        org.bukkit.inventory.PlayerInventory inv = target.getInventory();
        String clanName = PowerClans.getInstance().getDatabase().getUserClan(target.getName());

        if (clanName == null) {
            return;
        }

        ItemStack main = inv.getItemInMainHand();
        ItemStack off = inv.getItemInOffHand();
        ItemStack helmet = inv.getHelmet();
        ItemStack chest = inv.getChestplate();
        ItemStack legs = inv.getLeggings();
        ItemStack boots = inv.getBoots();

        List<Equipment> equipmentList = new ArrayList<>(6);
        equipmentList.add(new Equipment(EquipmentSlot.HELMET, SpigotReflectionUtil.decodeBukkitItemStack(helmet)));
        equipmentList.add(new Equipment(EquipmentSlot.CHEST_PLATE, SpigotReflectionUtil.decodeBukkitItemStack(chest)));
        equipmentList.add(new Equipment(EquipmentSlot.LEGGINGS, SpigotReflectionUtil.decodeBukkitItemStack(legs)));
        equipmentList.add(new Equipment(EquipmentSlot.BOOTS, SpigotReflectionUtil.decodeBukkitItemStack(boots)));
        equipmentList.add(new Equipment(EquipmentSlot.MAIN_HAND, SpigotReflectionUtil.decodeBukkitItemStack(main)));
        equipmentList.add(new Equipment(EquipmentSlot.OFF_HAND, SpigotReflectionUtil.decodeBukkitItemStack(off)));

        WrapperPlayServerEntityEquipment packet = new WrapperPlayServerEntityEquipment(target.getEntityId(), equipmentList);

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            String viewerClanName = PowerClans.getInstance().getDatabase().getUserClan(viewer.getName());
            if (viewerClanName == null) {
                continue;
            }

            if (!viewer.equals(target) && viewerClanName.equals(clanName)) {
                PacketEvents.getAPI().getPlayerManager().sendPacket(viewer, packet);
            }
        }
    }
}
