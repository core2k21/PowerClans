package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.StringUtility;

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
        if (!(sender instanceof Player)) {
            return;
        }

        Player player = ((Player) sender).getPlayer();

        handleChat(player, message);
    }

    public static void handleChat(Player player, String message) {
        long currentTime = System.currentTimeMillis();
        long cooldownTime = PowerClans.getInstance().getConfig().getInt("settings.clan-chat.cooldown") * 1000L;

        if (cooldownMap.containsKey(player.getName())
                && (currentTime - cooldownMap.get(player.getName())) < cooldownTime) {
            long remainingTime = (cooldownTime - (currentTime - cooldownMap.get(player.getName()))) / 1000;

            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("chat-cooldown"))
                            .replace("{time}", String.valueOf(remainingTime)));

            return;
        }

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if (!PowerClans.getInstance().getConfig().getBoolean("settings.clan-chat.enabled")) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("chat-disabled")));
            return;
        }

        for (String string : PowerClans.getInstance().CHAT_BAD_WORDS) {
            if (message.equalsIgnoreCase(string)) {
                player.sendMessage(
                        StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("chat-bad-words"))
                                .replace("{word}", string));
                return;
            }
        }

        List<String> clanMembers = PowerClans.getInstance().getDatabase().getClanMembers(clanName);

        String rank = StringUtility
                .getMessage(PowerClans.getInstance().RANK_PLAYER_PREFIX);

        if (PowerClans.getInstance().getDatabase().getClanOwner(clanName).equals(player.getName())) {
            rank = StringUtility
                    .getMessage(PowerClans.getInstance().RANK_OWNER_PREFIX);
        }

        String clanZam = PowerClans.getInstance().getDatabase().getClanZam(clanName);
        if (clanZam != null && clanZam.equals(player.getName())) {
            rank = StringUtility
                    .getMessage(PowerClans.getInstance().RANK_ZAM_PREFIX);
        }

        for (String member : clanMembers) {
            Player clanMember = Bukkit.getPlayer(member);
            if (clanMember != null) {
                clanMember.sendMessage(
                        StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("chat-style"))
                                .replace("{player}", player.getName())
                                .replace("{message}", message)
                                .replace("{rank}", rank));
            }
        }

        cooldownMap.put(player.getName(), currentTime);
    }
}
