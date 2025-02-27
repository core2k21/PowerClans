package me.katze.powerclans.utility;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import org.bukkit.entity.Player;

public class MetaDataUtility {

    public void sendGlowEffect(Player player1, Player player2) {
        User user = PacketEvents.getAPI().getPlayerManager().getUser(player2);

        EntityMetadata.

        PacketEvents.getAPI().getPlayerManager().sendPacket(user, PacketType.Play.Server.ENTITY_METADATA);
    }
}
