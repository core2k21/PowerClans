package me.katze.powerclans.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@CommandAlias("clan|clans|powerclans")
public class ClanAdmin extends BaseCommand {

    @CommandCompletion("reload|chest|delete|balance|base|withdraw|deposit clanName count")
    @Subcommand("admin")
    @CommandPermission("powerclans.admin")
    public void onAdmin(CommandSender sender, String arg1, @Optional String arg2, @Optional String arg3) {
        if (arg1.equalsIgnoreCase("reload")) {
            PowerClans.getInstance().saveDefaultConfig();
            PowerClans.getInstance().reloadConfig();
            PowerClans.getInstance().setupConfig();
            PowerClans.getInstance().getConfig().setDefaults(YamlConfiguration.loadConfiguration(
                    new InputStreamReader(PowerClans.getInstance().getResource("config.yml"), StandardCharsets.UTF_8)));

           // try {
           //     PowerClans.getInstance().getCommandManager().getLocales().loadYamlLanguageFile("command_lang.yml", Locale.ENGLISH);
         //   } catch (IOException | InvalidConfigurationException e) {
        //        e.printStackTrace();
        //    }

            sender.sendMessage("Конфигурация перезагружена.");
        } else if (arg1.equalsIgnoreCase("chest")) {
            boolean constant = false;

            for (String string : PowerClans.getInstance().getDatabase().getClans()) {
                if (arg2.equalsIgnoreCase(string)) {
                    constant = true;
                    break;
                }
            }

            if (constant) {
                Inventory inventory = PowerClans.getInstance().getDatabase().getClanChest(arg2);

                Player player = Bukkit.getPlayer(sender.getName());

                if (player == null) {
                    return;
                }

                player.openInventory(inventory);
            } else {
                sender.sendMessage(StringUtility.getMessage("&cКлан не найден."));
            }
        } else if (arg1.equalsIgnoreCase("delete")) {
            boolean constant = false;

            for (String string : PowerClans.getInstance().getDatabase().getClans()) {
                if (arg2.equalsIgnoreCase(string)) {
                    constant = true;
                    break;
                }
            }

            if (constant) {
                PowerClans.getInstance().getDatabase().deleteClan(arg2);
                sender.sendMessage("Клан успешно удалён");
            } else {
                sender.sendMessage(StringUtility.getMessage("&cКлан не найден."));
            }
        } else if (arg1.equalsIgnoreCase("balance")) {
            boolean constant = false;

            for (String string : PowerClans.getInstance().getDatabase().getClans()) {
                if (arg2.equalsIgnoreCase(string)) {
                    constant = true;
                    break;
                }
            }

            if (constant) {
                int balance = PowerClans.getInstance().getDatabase().getClanBalance(arg2);

                sender.sendMessage("Баланс клана " + arg2 + ": " + balance);
            } else {
                sender.sendMessage(StringUtility.getMessage("&cКлан не найден."));
            }
        } else if (arg1.equalsIgnoreCase("base")) {
            boolean constant = false;

            for (String string : PowerClans.getInstance().getDatabase().getClans()) {
                if (arg2.equalsIgnoreCase(string)) {
                    constant = true;
                    break;
                }
            }

            if (constant) {
                Location location = PowerClans.getInstance().getDatabase().getClanBase(arg2);

                Player player = Bukkit.getPlayer(sender.getName());

                if (player == null) {
                    return;
                }

                player.teleport(location);
                sender.sendMessage("Вы телепортированы на базу клана " + arg2);
            } else {
                sender.sendMessage(StringUtility.getMessage("&cКлан не найден."));
            }
        } else if (arg1.equalsIgnoreCase("withdraw")) {
            boolean constant = false;

            for (String string : PowerClans.getInstance().getDatabase().getClans()) {
                if (arg2.equalsIgnoreCase(string)) {
                    constant = true;
                    break;
                }
            }

            if (constant) {
                PowerClans.getInstance().getDatabase().withdrawClan(arg2, Integer.parseInt(arg3));
                // PowerClans.getInstance().getEconomy().depositPlayer(player,
                // Double.parseDouble(arg3));

                sender.sendMessage("Вы успешно сняли " + arg3 + " с баланса клана " + arg2);
            } else {
                sender.sendMessage(StringUtility.getMessage("&cКлан не найден."));
            }
        } else if (arg1.equalsIgnoreCase("deposit")) {
            boolean constant = false;

            for (String string : PowerClans.getInstance().getDatabase().getClans()) {
                if (arg2.equalsIgnoreCase(string)) {
                    constant = true;
                    break;
                }
            }

            if (constant) {
                PowerClans.getInstance().getDatabase().depositClan(arg2, Integer.parseInt(arg3));
                // PowerClans.getInstance().getEconomy().withdrawPlayer(player,
                // Double.parseDouble(arg3));

                sender.sendMessage("Вы успешно положили " + arg3 + " на баланса клана " + arg2);
            } else {
                sender.sendMessage(StringUtility.getMessage("&cКлан не найден."));
            }
        }
    }
}