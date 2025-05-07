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
import me.katze.powerclans.holder.EquipmentPacketHolder;
import me.katze.powerclans.listeners.cache.ClanCacheListener;
import me.katze.powerclans.utility.ArmorUtility;

import java.util.List;

public class EntityEquipmentPacket extends PacketListenerAbstract {
    public EntityEquipmentPacket() {
        super(PacketListenerPriority.LOW);
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacketType() != PacketType.Play.Server.ENTITY_EQUIPMENT) return;
        if (!PowerClans.getInstance().ENABLED_CLAN_GLOW) return;

        WrapperPlayServerEntityEquipment wrapper = new WrapperPlayServerEntityEquipment(event);
        int entityId = wrapper.getEntityId();

        String receiverName = event.getUser().getName();
        EquipmentPacketHolder receiverHolder = ClanCacheListener.CACHE.get(receiverName);
        if (receiverHolder == null) return;

        String targetName = ClanCacheListener.ENTITY_ID_INDEX.get(entityId);
        if (targetName == null) return;

        EquipmentPacketHolder targetHolder = ClanCacheListener.CACHE.get(targetName);
        if (targetHolder == null) return;

        if (!receiverHolder.getClan().equals(targetHolder.getClan())) return;

        List<Equipment> equipmentList = wrapper.getEquipment();

        for (Equipment equipment : equipmentList) {
            EquipmentSlot slot = equipment.getSlot();

            if (slot == EquipmentSlot.HELMET || slot == EquipmentSlot.CHEST_PLATE ||
                    slot == EquipmentSlot.LEGGINGS || slot == EquipmentSlot.BOOTS) {

                ItemStack item = SpigotConversionUtil.fromBukkitItemStack(
                        ArmorUtility.createColoredLeatherArmor(slot, receiverHolder.getColor())
                );

                equipment.setItem(item);
            }
        }

        wrapper.setEquipment(equipmentList);
    }
}
