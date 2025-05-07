package me.katze.powerclans.command.user;


import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import me.katze.powerclans.inventory.impl.MainInventory;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanMenu extends BaseCommand {

    @Subcommand("menu|ui")
    @CommandPermission("powerclans.menu")
    public void onMenu(CommandSender sender) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        MainInventory mainInventory = new MainInventory();

        mainInventory.open(player);
    }
}