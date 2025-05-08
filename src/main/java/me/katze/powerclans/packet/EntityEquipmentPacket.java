package me.katze.powerclans.packet;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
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
        if (targetHolder == null || !receiverHolder.getClan().equals(targetHolder.getClan())) return;

        List<Equipment> equipmentList = wrapper.getEquipment();
        boolean modified = false;

        for (Equipment equipment : equipmentList) {
            EquipmentSlot equipmentSlot = equipment.getSlot();

            if (equipmentSlot == EquipmentSlot.CHEST_PLATE
            || equipmentSlot == EquipmentSlot.BOOTS
            || equipmentSlot == EquipmentSlot.HELMET
            || equipmentSlot == EquipmentSlot.LEGGINGS) {
                equipment.setItem(SpigotConversionUtil.fromBukkitItemStack(
                        ArmorUtility.createColoredLeatherArmor(receiverHolder.getColor(), equipmentSlot)
                ));
                modified = true;
            }
        }

        if (modified) wrapper.setEquipment(equipmentList);
    }
}
