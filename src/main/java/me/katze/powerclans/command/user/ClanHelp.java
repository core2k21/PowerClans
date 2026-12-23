package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.command.CommandSender;

@CommandAlias("clan|clans|powerclans")
public class ClanHelp extends BaseCommand {

    @Default
    @Subcommand("help")
    @CommandPermission("powerclans.help")
    public void onHelp(CommandSender sender) {
        for (String string : PowerClans.getInstance().getLanguageManager().getMessagesConfig().getStringList("help")) {
            String replacedString = StringUtility.getMessage(string);
            sender.sendMessage(replacedString);
        }
    }
}
