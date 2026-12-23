package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.inventory.impl.GlowInventory;
import me.katze.powerclans.inventory.impl.MainInventory;
import me.katze.powerclans.utility.ArmorUtility;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanSetGlow extends BaseCommand {

    @Subcommand("setglow|glow")
    @CommandPermission("powerclans.setglow")
    public void onSetGlow(CommandSender sender) {
        if (!(sender instanceof Player)) {
            return;
        }
        Player player = (Player) sender;

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());
        if (clanName == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        if (PowerClans.getInstance().getConfig().getBoolean("settings.setglow.clan")) {
            boolean isOwner = PowerClans.getInstance().getDatabase().isClanOwner(player.getName());
            boolean isZam = PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName());

            if (!isOwner && !isZam) {
                player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-leader")));
                return;
            }

            if (isZam && !PowerClans.getInstance().getConfig().getBoolean("settings.ranks.zam.permissions.setglow")) {
                player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-have-zam-perm")));
                return;
            }
        }

        GlowInventory glowInventory = new GlowInventory();

        glowInventory.open(player);
    }
}
