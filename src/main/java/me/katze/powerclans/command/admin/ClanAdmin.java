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
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите название клана"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                Inventory inventory = PowerClans.getInstance().getDatabase().getClanChest(arg2);

                if (!(sender instanceof Player)) {
                    sender.sendMessage(StringUtility.getMessage("&cОшибка: Эта команда доступна только игрокам"));
                    return;
                }

                Player player = (Player) sender;
                player.openInventory(inventory);
                sender.sendMessage(StringUtility.getMessage("&aВы открыли сундук клана &e" + arg2));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Клан &e" + arg2 + " &cне найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("delete")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите название клана"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                PowerClans.getInstance().getDatabase().deleteClan(arg2);
                sender.sendMessage(StringUtility.getMessage("&aКлан &e" + arg2 + " &aуспешно удалён! Все данные о клане очищены."));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Клан &e" + arg2 + " &cне найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("balance")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите название клана"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                int balance = PowerClans.getInstance().getDatabase().getClanBalance(arg2);
                sender.sendMessage(StringUtility.getMessage("&aБаланс клана &e" + arg2 + "&a: &6" + balance + " монет"));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Клан &e" + arg2 + " &cне найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("base")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите название клана"));
                return;
            }

            if (!(sender instanceof Player)) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Эта команда доступна только игрокам"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                Location location = PowerClans.getInstance().getDatabase().getClanBase(arg2);
                if (location == null) {
                    sender.sendMessage(StringUtility.getMessage("&cОшибка: У клана &e" + arg2 + " &cне установлена база"));
                    return;
                }

                Player player = (Player) sender;
                player.teleport(location);
                sender.sendMessage(StringUtility.getMessage("&aВы телепортированы на базу клана &e" + arg2));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Клан &e" + arg2 + " &cне найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("withdraw")) {
            if (arg2 == null || arg3 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите название клана и сумму"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                try {
                    int amount = Integer.parseInt(arg3);
                    PowerClans.getInstance().getDatabase().withdrawClan(arg2, amount);
                    sender.sendMessage(StringUtility.getMessage("&aВы сняли &6" + amount + " монет &aс баланса клана &e" + arg2));
                } catch (NumberFormatException e) {
                    sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите корректную сумму"));
                }
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Клан &e" + arg2 + " &cне найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("deposit")) {
            if (arg2 == null || arg3 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите название клана и сумму"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                try {
                    int amount = Integer.parseInt(arg3);
                    PowerClans.getInstance().getDatabase().depositClan(arg2, amount);
                    sender.sendMessage(StringUtility.getMessage("&aВы положили &6" + amount + " монет &aна баланс клана &e" + arg2));
                } catch (NumberFormatException e) {
                    sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите корректную сумму"));
                }
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Клан &e" + arg2 + " &cне найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("addCustomItem")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите уникальное имя для предмета"));
                return;
            }

            if (!(sender instanceof Player)) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Эта команда доступна только игрокам"));
                return;
            }

            Player player = (Player) sender;
            ItemStack itemStack = player.getInventory().getItemInMainHand();

            if (itemStack == null || itemStack.getType().isAir()) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Возьмите предмет в руку"));
                return;
            }

            PowerClans.getInstance().getDatabase().addCustomItem(arg2, itemStack);
            sender.sendMessage(StringUtility.getMessage("&aВы успешно добавили кастомный предмет &e" + arg2 +
                    "&a! Теперь его можно получить через /clan admin getCustomItem " + arg2));
        }
        else if (arg1.equalsIgnoreCase("removeCustomItem")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите имя предмета"));
                return;
            }

            ItemStack item = PowerClans.getInstance().getDatabaseManager().getCustomItem(arg2);
            if (item != null) {
                PowerClans.getInstance().getDatabase().deleteCustomItem(arg2);
                sender.sendMessage(StringUtility.getMessage("&aКастомный предмет &e" + arg2 + " &aуспешно удалён"));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Предмет &e" + arg2 + " &cне найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("customItemList")) {
            Map<String, ItemStack> customItems = PowerClans.getInstance().getDatabaseManager().getCustomItems();
            if (customItems.isEmpty()) {
                sender.sendMessage(StringUtility.getMessage("&eСписок кастомных предметов пуст"));
                return;
            }

            sender.sendMessage(StringUtility.getMessage("&a=== Список кастомных предметов (" + customItems.size() + ") ==="));
            customItems.forEach((name, item) -> {
                String itemName = item.hasItemMeta() && item.getItemMeta().hasDisplayName() ?
                        item.getItemMeta().getDisplayName() : item.getType().toString();
                sender.sendMessage(StringUtility.getMessage("&7- &e" + name + " &7(&f" + itemName + "&7)"));
            });
        }
        else if (arg1.equalsIgnoreCase("getCustomItem")) {
            if (arg2 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите имя предмета"));
                return;
            }

            if (!(sender instanceof Player)) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Эта команда доступна только игрокам"));
                return;
            }

            Player player = (Player) sender;
            ItemStack itemStack = PowerClans.getInstance().getDatabaseManager().getCustomItem(arg2);

            if (itemStack != null) {
                player.getInventory().addItem(itemStack.clone());
                sender.sendMessage(StringUtility.getMessage("&aВы получили кастомный предмет &e" + arg2));
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Предмет &e" + arg2 + " &cне найден"));
            }
        }
        else if (arg1.equalsIgnoreCase("addPoints")) {
            if (arg2 == null || arg3 == null) {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите название клана и количество очков"));
                return;
            }

            boolean clanExists = PowerClans.getInstance().getDatabase().getClans().stream()
                    .anyMatch(clan -> clan.equalsIgnoreCase(arg2));

            if (clanExists) {
                try {
                    long points = Long.parseLong(arg3);
                    PowerClans.getInstance().getDatabase().setClanAdditionalPoints(arg2, points);
                    sender.sendMessage(StringUtility.getMessage("&aВы установили &e" + points + " дополнительных очков &aдля клана &e" + arg2));

                    LevelListener.handleLevelUP(arg2, LevelListener.ActionType.ADDITIONAL_POINTS, points);
                } catch (NumberFormatException e) {
                    sender.sendMessage(StringUtility.getMessage("&cОшибка: Укажите корректное количество очков"));
                }
            } else {
                sender.sendMessage(StringUtility.getMessage("&cОшибка: Клан &e" + arg2 + " &cне найден"));
            }
        }
    }
}