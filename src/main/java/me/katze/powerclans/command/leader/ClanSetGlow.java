package me.katze.powerclans.command.leader;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.ArmorUtility;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanSetGlow extends BaseCommand {

    @CommandCompletion("none|отключить|reset|blue|green|pink|purple|red|yellow")
    @Subcommand("setglow")
    @CommandPermission("powerclans.setglow")
    public void onSetGlow(CommandSender sender, String color) {
        if (!(sender instanceof Player)) {
            return;
        }
        Player player = (Player) sender;

        if ((!PowerClans.getInstance().getDatabase().isClanOwner(player.getName()))
                && !PowerClans.getInstance().getDatabase().getClanZam(player.getName()).equals(player.getName())) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-leader")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getClanZam(player.getName()).equals(player.getName())
                && !PowerClans.getInstance().getConfig().getBoolean("settings.ranks.zam.permissions.set-glow")) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-have-zam-perm")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if (color.equalsIgnoreCase("NONE") ||
                color.equalsIgnoreCase("ОТКЛЮЧИТЬ") ||
                color.equalsIgnoreCase("RESET") ||
                color.equalsIgnoreCase("BLUE") ||
                color.equalsIgnoreCase("GREEN") ||
                color.equalsIgnoreCase("PINK") ||
                color.equalsIgnoreCase("PURPLE") ||
                color.equalsIgnoreCase("RED") ||
                color.equalsIgnoreCase("YELLOW")) {

            if (color.equalsIgnoreCase("NONE") || color.equalsIgnoreCase("ОТКЛЮЧИТЬ")) {
                PowerClans.getInstance().getDatabase().setGlowColor(clanName, "none");

                player.sendMessage(StringUtility.getMessage(
                        PowerClans.getInstance().getConfig().getString("messages.set-glow-removed")));
                return;
            }

            if (PowerClans.getInstance().getLevelManager().canUseGlowColor(clanName, color.toUpperCase())) {
                PowerClans.getInstance().getDatabase().setGlowColor(clanName, color.toUpperCase());

                player.sendMessage(StringUtility.getMessage(
                        PowerClans.getInstance().getConfig().getString("messages.set-glow-well")
                                .replace("{color}", ArmorUtility.getHexColorByName(color) + color)
                ));
            } else {
                player.sendMessage(StringUtility.getMessage(
                        PowerClans.getInstance().getConfig().getString("messages.set-glow-need-level")
                ));
            }
        } else {
            player.sendMessage(StringUtility.getMessage(
                    PowerClans.getInstance().getConfig().getString("messages.set-glow-not-found")
            ));
        }
    }
}