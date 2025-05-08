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

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        GlowInventory glowInventory = new GlowInventory();

        glowInventory.open(player);
    }
}