package me.katze.powerclans.packet;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.ArmorUtility;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EntityEquipmentPacket extends PacketListenerAbstract {
    public static Map<Integer, String> entityIDCache = new HashMap<>();

    public EntityEquipmentPacket() {
        super(PacketListenerPriority.LOW);
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacketType() != PacketType.Play.Server.ENTITY_EQUIPMENT) return;

        WrapperPlayServerEntityEquipment entityEquipment = new WrapperPlayServerEntityEquipment(event);
        List<Equipment> equipmentList = entityEquipment.getEquipment();

        String receiverName = event.getUser().getName();
        int entityId = entityEquipment.getEntityId();
        String targetName = entityIDCache.get(entityId);

        if (targetName == null) {
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.getEntityId() == entityId) {
                    targetName = online.getName();
                    entityIDCache.put(entityId, targetName);
                    break;
                }
            }
        }

        if (targetName == null) return;

        String receiverClan = PowerClans.getInstance().getDatabase().getForceUserClan(receiverName);
        String targetClan = PowerClans.getInstance().getDatabase().getForceUserClan(targetName);

        if (receiverClan == null || targetClan == null || !receiverClan.equals(targetClan)) {
            return;
        }

        String targetGlowColor = PowerClans.getInstance().getDatabase().getGlowColor(targetName);

        if (targetGlowColor == null || targetGlowColor.equalsIgnoreCase("none")) {
            ArmorUtility.resetArmorPackets(Bukkit.getPlayerExact(targetName));
            return;
        }

        Color targetGlowColorBukkit = ArmorUtility.getColorByName(targetGlowColor);
        if (targetGlowColorBukkit == null) {
            return;
        }

        Player targetPlayer = Bukkit.getPlayerExact(targetName);
        if (targetPlayer == null) return;
        PlayerInventory inventory = targetPlayer.getInventory();

        List<Equipment> fullEquipment = new ArrayList<>();

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack item;
            switch (slot) {
                case HELMET:
                    item = SpigotConversionUtil.fromBukkitItemStack(
                        ArmorUtility.createColoredLeatherArmor(targetGlowColorBukkit, EquipmentSlot.HELMET));
                    break;
                case CHEST_PLATE:
                    item = SpigotConversionUtil.fromBukkitItemStack(
                        ArmorUtility.createColoredLeatherArmor(targetGlowColorBukkit, EquipmentSlot.CHEST_PLATE));
                    break;
                case LEGGINGS:
                    item = SpigotConversionUtil.fromBukkitItemStack(
                        ArmorUtility.createColoredLeatherArmor(targetGlowColorBukkit, EquipmentSlot.LEGGINGS));
                    break;
                case BOOTS:
                    item = SpigotConversionUtil.fromBukkitItemStack(
                        ArmorUtility.createColoredLeatherArmor(targetGlowColorBukkit, EquipmentSlot.BOOTS));
                    break;
                case MAIN_HAND:
                    item = SpigotConversionUtil.fromBukkitItemStack(inventory.getItemInMainHand());
                    break;
                case OFF_HAND:
                    item = SpigotConversionUtil.fromBukkitItemStack(inventory.getItemInOffHand());
                    break;
                default:
                    continue;
            }
            fullEquipment.add(new Equipment(slot, item));
        }

        entityEquipment.setEquipment(fullEquipment);
    }
}