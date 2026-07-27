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
import me.katze.powerclans.utility.ArmorUtility;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class EntityEquipmentPacket extends PacketListenerAbstract {
    public static final Map<Integer, String> entityIDCache = new ConcurrentHashMap<>();
    private final Map<String, List<Equipment>> armorCache = new ConcurrentHashMap<>();

    public EntityEquipmentPacket() {
        super(PacketListenerPriority.LOW);
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacketType() != PacketType.Play.Server.ENTITY_EQUIPMENT) return;

        WrapperPlayServerEntityEquipment entityEquipment = new WrapperPlayServerEntityEquipment(event);
        int entityId = entityEquipment.getEntityId();
        String targetName = entityIDCache.get(entityId);
        if (targetName == null) return;

        String receiverName = event.getUser().getName();
        String receiverClan = PowerClans.getInstance().getDatabase().getForceUserClan(receiverName);
        String targetClan = PowerClans.getInstance().getDatabase().getForceUserClan(targetName);

        if (receiverClan == null || targetClan == null || !receiverClan.equals(targetClan)) return;

        String glowColor = PowerClans.getInstance().getDatabase().getGlowColor(targetName);
        if (glowColor == null || glowColor.equalsIgnoreCase("none")) return;

        glowColor = glowColor.toLowerCase();

        List<Equipment> coloredArmor = armorCache.computeIfAbsent(glowColor, colorName -> {
            Color bukkitColor = ArmorUtility.getColorByName(colorName);
            if (bukkitColor == null) return null;

            List<Equipment> list = new ArrayList<>();
            list.add(new Equipment(EquipmentSlot.HELMET,
                    SpigotConversionUtil.fromBukkitItemStack(ArmorUtility.createColoredLeatherArmor(bukkitColor, EquipmentSlot.HELMET))));
            list.add(new Equipment(EquipmentSlot.CHEST_PLATE,
                    SpigotConversionUtil.fromBukkitItemStack(ArmorUtility.createColoredLeatherArmor(bukkitColor, EquipmentSlot.CHEST_PLATE))));
            list.add(new Equipment(EquipmentSlot.LEGGINGS,
                    SpigotConversionUtil.fromBukkitItemStack(ArmorUtility.createColoredLeatherArmor(bukkitColor, EquipmentSlot.LEGGINGS))));
            list.add(new Equipment(EquipmentSlot.BOOTS,
                    SpigotConversionUtil.fromBukkitItemStack(ArmorUtility.createColoredLeatherArmor(bukkitColor, EquipmentSlot.BOOTS))));
            return list;
        });

        if (coloredArmor == null) return;

        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) return;

        List<Equipment> full = new ArrayList<>(coloredArmor);
        full.add(new Equipment(EquipmentSlot.MAIN_HAND,
                SpigotConversionUtil.fromBukkitItemStack(target.getInventory().getItemInMainHand())));
        full.add(new Equipment(EquipmentSlot.OFF_HAND,
                SpigotConversionUtil.fromBukkitItemStack(target.getInventory().getItemInOffHand())));

        entityEquipment.setEquipment(full);
    }
}
