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

        String receiverGlowColor = PowerClans.getInstance().getDatabase().getGlowColor(receiverName);
        if (receiverGlowColor == null) {
            return;
        }

        Color receiverGlowColorBukkit = ArmorUtility.getColorByName(receiverGlowColor);

        if (receiverGlowColorBukkit == null) {
            return;
        }

        for (Equipment equipment : equipmentList) {
            EquipmentSlot slot = equipment.getSlot();

            if (slot == EquipmentSlot.HELMET || slot == EquipmentSlot.CHEST_PLATE ||
                    slot == EquipmentSlot.LEGGINGS || slot == EquipmentSlot.BOOTS) {

                ItemStack leatherArmor = SpigotConversionUtil.fromBukkitItemStack(
                        ArmorUtility.createColoredLeatherArmor(receiverGlowColorBukkit, slot)
                );
                equipment.setItem(leatherArmor);
            }
        }

        entityEquipment.setEquipment(equipmentList);
    }
}
