package me.katze.powerclans.command.admin;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.listeners.LevelListener;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@CommandAlias("clan|clans|powerclans")
public class ClanAdmin extends BaseCommand {

    @CommandCompletion("reload|chest|delete|balance|base|withdraw|deposit|addCustomItem|removeCustomItem|customItemList|getCustomItem|addPoints")
    @Subcommand("admin")
    @CommandPermission("powerclans.admin")
    public void onAdmin(CommandSender sender, String arg1, @Optional String arg2, @Optional String arg3) {
        if (arg1.equalsIgnoreCase("reload")) {
            PowerClans.getInstance().saveDefaultConfig();
            PowerClans.getInstance().reloadConfig();
            PowerClans.getInstance().setupConfig();
            PowerClans.getInstance().getConfig().setDefaults(YamlConfiguration.loadConfiguration(
                    new InputStreamReader(PowerClans.getInstance().getResource("config.yml"), StandardCharsets.UTF_8)));
            PowerClans.getInstance().getLevelManager().load();

            PowerClans.getInstance().getInventoryManager().loadConfig();
            PowerClans.getInstance().getInventoryManager().loadInventories();

            sender.sendMessage(StringUtility.getMessage("&aКонфигурация успешно перезагружена! Все настройки обновлены."));
        }
        else if (arg1.equalsIgnoreCase("chest")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fИспользуйте /clan admin chest <клан>"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                Inventory inventory = PowerClans.getInstance().getDatabase().getClanChest(arg2);

                if (!(sender instanceof Player)) {
                    sender.sendMessage(StringUtility.getMessage("&cОшибка: &fЭта команда доступна только игрокам"));
                    return;
                }

                Player player = (Player) sender;
                player.openInventory(inventory);
                sender.sendMessage(StringUtility.getMessage("&aВы открыли сундук клана " + arg2));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fКлан " + arg2 + " не найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("delete")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fИспользуйте /clan admin delete <клан>"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                PowerClans.getInstance().getDatabase().deleteClan(arg2);
                sender.sendMessage(StringUtility.getMessage("&aКлан " + arg2 + " успешно удалён! Все данные о клане очищены."));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fКлан " + arg2 + " не найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("balance")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fИспользуйте /clan admin balance <клан>"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                int balance = PowerClans.getInstance().getDatabase().getClanBalance(arg2);
                sender.sendMessage(StringUtility.getMessage("&aБаланс клана " + arg2 + ": " + balance + " монет"));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fКлан " + arg2 + " не найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("base")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fИспользуйте /clan admin base <клан>"));
                return;
            }

            if (!(sender instanceof Player)) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fЭта команда доступна только игрокам"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                Location location = PowerClans.getInstance().getDatabase().getClanBase(arg2);
                if (location == null) {
                    sender.sendMessage(StringUtility.getMessage("&cОшибка: &fУ клана " + arg2 + " не установлена база"));
                    return;
                }

                Player player = (Player) sender;
                player.teleport(location);
                sender.sendMessage(StringUtility.getMessage("&aВы телепортированы на базу клана " + arg2));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fКлан " + arg2 + " не найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("withdraw")) {
            if (arg2 == null || arg3 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fИспользуйте /clan admin withdraw <клан> <сумма>"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                try {
                    int amount = Integer.parseInt(arg3);
                    PowerClans.getInstance().getDatabase().withdrawClan(arg2, amount);
                    sender.sendMessage(StringUtility.getMessage("&aВы сняли " + amount + " монет с баланса клана " + arg2));
                } catch (NumberFormatException e) {
                    sender.sendMessage(StringUtility.getMessage("&cОшибка: &fУкажите корректную сумму"));
                }
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fКлан " + arg2 + " не найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("deposit")) {
            if (arg2 == null || arg3 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fИспользуйте /clan admin deposit <клан> <сумма>"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                try {
                    int amount = Integer.parseInt(arg3);
                    PowerClans.getInstance().getDatabase().depositClan(arg2, amount);
                    sender.sendMessage(StringUtility.getMessage("&aВы положили " + amount + " монет на баланс клана " + arg2));
                } catch (NumberFormatException e) {
                    sender.sendMessage(StringUtility.getMessage("&cОшибка: &fУкажите корректную сумму"));
                }
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fКлан " + arg2 + " не найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("addCustomItem")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fИспользуйте /clan admin addCustomItem <имя>"));
                return;
            }

            if (!(sender instanceof Player)) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fЭта команда доступна только игрокам"));
                return;
            }

            Player player = (Player) sender;
            ItemStack itemStack = player.getInventory().getItemInMainHand();

            if (itemStack == null || itemStack.getType().isAir()) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fВозьмите предмет в руку"));
                return;
            }

            PowerClans.getInstance().getDatabase().addCustomItem(arg2, itemStack);
            sender.sendMessage(StringUtility.getMessage("&aВы успешно добавили кастомный предмет " + arg2 + 
                    "! Теперь его можно получить через /clan admin getCustomItem " + arg2));
        }
        else if (arg1.equalsIgnoreCase("removeCustomItem")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fИспользуйте /clan admin removeCustomItem <имя>"));
                return;
            }

            ItemStack item = PowerClans.getInstance().getDatabaseManager().getCustomItem(arg2);
            if (item != null) {
                PowerClans.getInstance().getDatabase().deleteCustomItem(arg2);
                sender.sendMessage(StringUtility.getMessage("&aКастомный предмет " + arg2 + " успешно удалён"));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fПредмет " + arg2 + " не найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("customItemList")) {
            Map<String, ItemStack> customItems = PowerClans.getInstance().getDatabaseManager().getCustomItems();
            if (customItems.isEmpty()) {
                sender.sendMessage(StringUtility.getMessage("&fСписок кастомных предметов пуст"));
                return;
            }

            sender.sendMessage(StringUtility.getMessage("&aСписок кастомных предметов (" + customItems.size() + ")"));
            customItems.forEach((name, item) -> {
                String itemName = item.hasItemMeta() && item.getItemMeta().hasDisplayName() ?
                        item.getItemMeta().getDisplayName() : item.getType().toString();
                sender.sendMessage(StringUtility.getMessage("&f- " + name + " (" + itemName + ")"));
            });
        }
        else if (arg1.equalsIgnoreCase("getCustomItem")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fИспользуйте /clan admin getCustomItem <имя>"));
                return;
            }

            if (!(sender instanceof Player)) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fЭта команда доступна только игрокам"));
                return;
            }

            Player player = (Player) sender;
            ItemStack itemStack = PowerClans.getInstance().getDatabaseManager().getCustomItem(arg2);

            if (itemStack != null) {
                player.getInventory().addItem(itemStack.clone());
                sender.sendMessage(StringUtility.getMessage("&aВы получили кастомный предмет " + arg2));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fПредмет " + arg2 + " не найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("addPoints")) {
            if (arg2 == null || arg3 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fИспользуйте /clan admin addPoints <клан> <очки>"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                try {
                    long pointsToAdd = Long.parseLong(arg3);
                    long currentPoints = PowerClans.getInstance().getDatabase().getClanAdditionalPoints(arg2);
                    long newPoints = currentPoints + pointsToAdd;

                    PowerClans.getInstance().getDatabase().setClanAdditionalPoints(arg2, newPoints);
                    sender.sendMessage(StringUtility.getMessage("&aВы добавили " + pointsToAdd + " очков для клана " + arg2 + " (Всего: " + newPoints + ")"));
        
                    LevelListener.handleLevelUP(arg2, LevelListener.ActionType.ADDITIONAL_POINTS, pointsToAdd);
                } catch (NumberFormatException e) {
                    sender.sendMessage(StringUtility.getMessage("&cОшибка: &fУкажите корректное количество очков"));
                }
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: &fКлан " + arg2 + " не найден"));
            }
        }
    }
}