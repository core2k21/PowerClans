package me.katze.powerclans.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.ColorUtility;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@CommandAlias("clan|clans|powerclans")
public class ClanAdmin extends BaseCommand {

    @CommandCompletion("reload|chest|delete|balance|base|withdraw|deposit|addLevel|removeLevel clanName count")
    @Subcommand("admin")
    @CommandPermission("powerclans.admin")
    public void onAdmin(CommandSender sender, String arg1, @Optional String arg2, @Optional String arg3) {
        Player player = (Player) sender;

        if (arg1.equalsIgnoreCase("reload")) {
            PowerClans.getInstance().saveDefaultConfig();
            PowerClans.getInstance().reloadConfig();
            PowerClans.getInstance().setupConfig();
            PowerClans.getInstance().getConfig().setDefaults(YamlConfiguration.loadConfiguration(
                    new InputStreamReader(PowerClans.getInstance().getResource("config.yml"), StandardCharsets.UTF_8)));

            if (player != null) {
                player.sendMessage("Конфигурация перезагружена.");
            } else {
                System.out.println("Конфигурация перезагружена.");
            }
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
                player.openInventory(inventory);
            } else {
                player.sendMessage(ColorUtility.getMsg("&cКлан не найден."));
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
                player.sendMessage("Клан успешно удалён");
            } else {
                player.sendMessage(ColorUtility.getMsg("&cКлан не найден."));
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

                player.sendMessage("Баланс клана " + arg2 + ": " + balance);
            } else {
                player.sendMessage(ColorUtility.getMsg("&cКлан не найден."));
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

                player.teleport(location);
                player.sendMessage("Вы телепортированы на базу клана " + arg2);
            } else {
                player.sendMessage(ColorUtility.getMsg("&cКлан не найден."));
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

                player.sendMessage("Вы успешно сняли " + arg3 + " с баланса клана " + arg2);
            } else {
                player.sendMessage(ColorUtility.getMsg("&cКлан не найден."));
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

                player.sendMessage("Вы успешно положили " + arg3 + " на баланса клана " + arg2);
            } else {
                player.sendMessage(ColorUtility.getMsg("&cКлан не найден."));
            }
        } else if (arg1.equalsIgnoreCase("addLevel")) {
            boolean constant = false;

            for (String string : PowerClans.getInstance().getDatabase().getClans()) {
                if (arg2.equalsIgnoreCase(string)) {
                    constant = true;
                    break;
                }
            }

            if (constant) {
                PowerClans.getInstance().getDatabase().addUserKill(
                        PowerClans.getInstance().getDatabase().getClanOwner(arg2), Integer.parseInt(arg3)
                                * PowerClans.getInstance().getConfig().getInt("settings.levels.level-points"));

                player.sendMessage("Вы увеличили уровень клана на " + arg3);
            } else {
                player.sendMessage(ColorUtility.getMsg("&cКлан не найден."));
            }
        } else if (arg1.equalsIgnoreCase("removeLevel")) {
            boolean constant = false;

            for (String string : PowerClans.getInstance().getDatabase().getClans()) {
                if (arg2.equalsIgnoreCase(string)) {
                    constant = true;
                    break;
                }
            }

            if (constant) {
                PowerClans.getInstance().getDatabase().addUserDeath(
                        PowerClans.getInstance().getDatabase().getClanOwner(arg2), Integer.parseInt(arg3)
                                * PowerClans.getInstance().getConfig().getInt("settings.levels.level-points"));

                player.sendMessage("Вы уменьшили уровень клана на " + arg3);
            } else {
                player.sendMessage(ColorUtility.getMsg("&cКлан не найден."));
            }
        }
    }
}