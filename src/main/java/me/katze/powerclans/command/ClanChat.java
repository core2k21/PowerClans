package me.katze.powerclans.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.ColorUtility;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CommandAlias("clan|clans|powerclans")
public class ClanChat extends BaseCommand {
    public static Map<String, Long> cooldownMap = new HashMap<>();

    @Subcommand("chat")
    @CommandPermission("powerclans.chat")
    public void onChat(CommandSender sender, String message) {
        if (!(sender instanceof Player))
            return;
        Player player = (Player) sender;

        long currentTime = System.currentTimeMillis();
        long cooldownTime = PowerClans.getInstance().getConfig().getInt("settings.clan-chat.cooldown") * 1000L;

        if (cooldownMap.containsKey(player.getName())
                && (currentTime - cooldownMap.get(player.getName())) < cooldownTime) {
            long remainingTime = (cooldownTime - (currentTime - cooldownMap.get(player.getName()))) / 1000;

            player.sendMessage(
                    ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.chat-cooldown"))
                            .replace("{time}", String.valueOf(remainingTime)));

            return;
        }

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(
                    ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if (!PowerClans.getInstance().getConfig().getBoolean("settings.clan-chat.enabled")) {
            player.sendMessage(
                    ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.chat-disabled")));
            return;
        }

        for (String string : PowerClans.getInstance().getConfig().getStringList("settings.clan-chat.bad-words")) {
            if (message.equalsIgnoreCase(string)) {
                player.sendMessage(
                        ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.chat-bad-words"))
                                .replace("{word}", string));
                return;
            }
        }

        List<String> clanMembers = PowerClans.getInstance().getDatabase().getClanMembers(clanName);

        for (String member : clanMembers) {
            String rank = ColorUtility
                    .getMsg(PowerClans.getInstance().getConfig().getString("settings.ranks.player.prefix"));

            if (PowerClans.getInstance().getDatabase().getClanOwner(clanName).equals(member)) {
                rank = ColorUtility
                        .getMsg(PowerClans.getInstance().getConfig().getString("settings.ranks.owner.prefix"));
            }

            String clanZam = PowerClans.getInstance().getDatabase().getClanZam(clanName);
            if (clanZam != null && clanZam.equals(member)) {
                rank = ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("settings.ranks.zam.prefix"));
            }

            Player clanMember = Bukkit.getPlayer(member);
            if (clanMember != null) {
                clanMember.sendMessage(
                        ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.chat-style"))
                                .replace("{player}", player.getName())
                                .replace("{message}", message)
                                .replace("{rank}", rank));
            }
        }

        cooldownMap.put(player.getName(), currentTime);
    }

}
