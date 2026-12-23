package me.katze.powerclans.command.leader;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.StringUtility;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

@CommandAlias("clan|clans|powerclans")
public class ClanInvite extends BaseCommand {

    public static Map<String, String> inviteMap = new HashMap<>();

    @Subcommand("invite")
    @CommandCompletion("@players")
    @CommandPermission("powerclans.invite")
    public void onInvite(CommandSender sender, String inviteName) {
        if (!(sender instanceof Player)) {
            return;
        }

        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if ((!PowerClans.getInstance().getDatabase().isClanOwner(player.getName()))
                && !PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName())) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-leader")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName())
                && !PowerClans.getInstance().getConfig().getBoolean("settings.ranks.zam.permissions.invite")) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-have-zam-perm")));
            return;
        }

        Player invitedPlayer = Bukkit.getPlayer(inviteName);

        if (invitedPlayer == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager()
                    .getMessagesConfig().getString("player-not-found").replace("{player}", inviteName)));
            return;
        }

        if (player.getName().equals(inviteName)) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("player-myself")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getForceUserClan(inviteName) != null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager()
                    .getMessagesConfig().getString("invite-already").replace("{clan}", clanName)));
            return;
        }

        if (inviteMap.containsKey(inviteName) && inviteMap.containsValue(clanName)) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager()
                    .getMessagesConfig().getString("invite-pending").replace("{player}", inviteName)));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getClanMembers(clanName).size() == PowerClans.getInstance()
                .getLevelManager().getMaxMembers(
                        PowerClans.getInstance().getLevelManager().getClanLevel(clanName))) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("max-members")
                            .replace("{count}", String.valueOf(PowerClans.getInstance().getLevelManager().getMaxMembers(
                                    PowerClans.getInstance().getLevelManager().getClanLevel(clanName))))));
            return;
        }

        inviteMap.put(inviteName, clanName);
        player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("invite-send")
                .replace("{player}", inviteName)));
        invitedPlayer.sendMessage(StringUtility.getMessage(
                PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("invite-notify").replace("{clan}", clanName)));

        PowerClans.getInstance().getLogManager().addLog(
                "Игрок " + player.getName() + " отправил приглашение игроку " + inviteName + " в клан " + clanName);
    }
}
