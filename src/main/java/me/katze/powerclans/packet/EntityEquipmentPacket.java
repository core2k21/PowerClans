package me.katze.powerclans.packet;

import com.github.retrooper.packetevents.PacketEvents;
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

import java.util.List;

public class EntityEquipmentPacket extends PacketListenerAbstract {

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
        String targetName = null;

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getEntityId() == entityId) {
                targetName = online.getName();
                break;
            }
        }

        if (targetName == null) return;

        String receiverClan = PowerClans.getInstance().getDatabase().getForceUserClan(receiverName);
        String targetClan = PowerClans.getInstance().getDatabase().getForceUserClan(targetName);

        if (receiverClan == null || targetClan == null || !receiverClan.equals(targetClan)) {
            System.out.println(200001);
            return;
        }

        String receiverGlowColor = PowerClans.getInstance().getDatabase().getGlowColor(receiverName);
        if (receiverGlowColor == null) {
            System.out.println(10000001);
            return;
        }

        Color receiverGlowColorBukkit = ArmorUtility.getColorByName(receiverGlowColor);

        if (receiverGlowColorBukkit == null) {
            System.out.println(10000002);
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
