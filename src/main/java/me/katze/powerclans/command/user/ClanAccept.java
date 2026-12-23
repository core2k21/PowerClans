package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.api.event.ClanJoinEvent;
import me.katze.powerclans.command.leader.ClanInvite;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanAccept extends BaseCommand {

    @Subcommand("accept")
    @CommandPermission("powerclans.accept")
    public void onAccept(CommandSender sender, String clanName) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabaseManager().getForceUserClan(player.getName()) != null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("already-clan")));
            return;
        }

        if (PowerClans.getInstance().getDatabaseManager().clanExists(clanName) == false) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("clan-absent")).replace("{clan}", clanName));
            return;
        }

        if (PowerClans.getInstance().getDatabaseManager().getClanMembers(clanName).size() == PowerClans.getInstance().getLevelManager().getMaxMembers(
                PowerClans.getInstance().getLevelManager().getClanLevel(clanName)
        )) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("max-members")
                    .replace("{count}", String.valueOf(PowerClans.getInstance().getLevelManager().getMaxMembers(
                            PowerClans.getInstance().getLevelManager().getClanLevel(clanName)
                    )))));
            return;
        }

        if (ClanInvite.inviteMap.containsKey(player.getName()) && ClanInvite.inviteMap.containsValue(clanName)) {
            PowerClans.getInstance().getDatabaseManager().inviteUser(player.getName(), clanName);
            
            // Вызываем событие после входа в клан
            ClanJoinEvent event = new ClanJoinEvent(clanName, player);
            Bukkit.getPluginManager().callEvent(event);
            
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("invite-well")
                    .replace("{clan}", clanName)));

            String owner = PowerClans.getInstance().getDatabaseManager().getClanOwner(clanName);

            if (Bukkit.getPlayer(owner).isOnline()) {
                Bukkit.getPlayer(owner).sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("invite-accepted"))
                        .replace("{player}", player.getName()));
            }
            ClanInvite.inviteMap.remove(player.getName());

            PowerClans.getInstance().getLogManager().addLog("Игрок " + player.getName() + " принял приглашение в клан " + clanName);
        } else {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("invite-not-found").replace("{clan}", clanName)));
        }
    }
}
