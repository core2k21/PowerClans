package me.katze.powerclans.command.admin;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.listeners.LevelListener;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

@CommandAlias("clan|clans|powerclans")
public class ClanAdmin extends BaseCommand {
    private final PowerClans plugin = PowerClans.getInstance();

    @CommandCompletion("reload|chest|delete|balance|base|withdraw|deposit|addCustomItem|removeCustomItem|customItemList|getCustomItem|addPoints")
    @Subcommand("admin")
    @CommandPermission("powerclans.admin")
    public void onAdmin(CommandSender sender, String arg1, @Optional String arg2, @Optional String arg3) {
        if (arg1.equalsIgnoreCase("reload")) {
            plugin.saveDefaultConfig();
            plugin.reloadConfig();
            plugin.getLanguageManager().reload();
            plugin.loadCommandLocales();
            plugin.setupConfig();
            plugin.getLevelManager().load();
            plugin.getInventoryManager().loadConfig();
            plugin.getInventoryManager().loadInventories();
            send(sender, "admin-reload-success");
        } else if (arg1.equalsIgnoreCase("chest")) {
            if (arg2 == null) {
                send(sender, "admin-usage-chest");
                return;
            }
            if (!clanExists(arg2)) {
                send(sender, "admin-clan-not-found", "{clan}", arg2);
                return;
            }
            if (!(sender instanceof Player)) {
                send(sender, "admin-players-only");
                return;
            }

            Inventory inventory = plugin.getDatabase().getClanChest(arg2);
            ((Player) sender).openInventory(inventory);
            send(sender, "admin-chest-open", "{clan}", arg2);
        } else if (arg1.equalsIgnoreCase("delete")) {
            if (arg2 == null) {
                send(sender, "admin-usage-delete");
                return;
            }
            if (!clanExists(arg2)) {
                send(sender, "admin-clan-not-found", "{clan}", arg2);
                return;
            }

            plugin.getDatabase().deleteClan(arg2);
            send(sender, "admin-delete-success", "{clan}", arg2);
        } else if (arg1.equalsIgnoreCase("balance")) {
            if (arg2 == null) {
                send(sender, "admin-usage-balance");
                return;
            }
            if (!clanExists(arg2)) {
                send(sender, "admin-clan-not-found", "{clan}", arg2);
                return;
            }

            long balance = plugin.getDatabase().getClanBalance(arg2);
            send(sender, "admin-balance", "{clan}", arg2, "{balance}", String.valueOf(balance));
        } else if (arg1.equalsIgnoreCase("base")) {
            if (arg2 == null) {
                send(sender, "admin-usage-base");
                return;
            }
            if (!(sender instanceof Player)) {
                send(sender, "admin-players-only");
                return;
            }
            if (!clanExists(arg2)) {
                send(sender, "admin-clan-not-found", "{clan}", arg2);
                return;
            }

            Location location = plugin.getDatabase().getClanBase(arg2);
            if (location == null) {
                send(sender, "admin-base-not-set", "{clan}", arg2);
                return;
            }
            ((Player) sender).teleport(location);
            send(sender, "admin-base-teleport", "{clan}", arg2);
        } else if (arg1.equalsIgnoreCase("withdraw")) {
            if (arg2 == null || arg3 == null) {
                send(sender, "admin-usage-withdraw");
                return;
            }
            if (!clanExists(arg2)) {
                send(sender, "admin-clan-not-found", "{clan}", arg2);
                return;
            }
            try {
                int amount = Integer.parseInt(arg3);
                plugin.getDatabase().withdrawClan(arg2, amount);
                send(sender, "admin-withdraw", "{amount}", String.valueOf(amount), "{clan}", arg2);
            } catch (NumberFormatException e) {
                send(sender, "admin-invalid-amount");
            }
        } else if (arg1.equalsIgnoreCase("deposit")) {
            if (arg2 == null || arg3 == null) {
                send(sender, "admin-usage-deposit");
                return;
            }
            if (!clanExists(arg2)) {
                send(sender, "admin-clan-not-found", "{clan}", arg2);
                return;
            }
            try {
                int amount = Integer.parseInt(arg3);
                plugin.getDatabase().depositClan(arg2, amount);
                send(sender, "admin-deposit", "{amount}", String.valueOf(amount), "{clan}", arg2);
            } catch (NumberFormatException e) {
                send(sender, "admin-invalid-amount");
            }
        } else if (arg1.equalsIgnoreCase("addCustomItem")) {
            if (arg2 == null) {
                send(sender, "admin-usage-add-custom-item");
                return;
            }
            if (!(sender instanceof Player)) {
                send(sender, "admin-players-only");
                return;
            }

            Player player = (Player) sender;
            ItemStack itemStack = player.getInventory().getItemInMainHand();
            if (itemStack == null || itemStack.getType().isAir()) {
                send(sender, "admin-take-item-in-hand");
                return;
            }

            plugin.getDatabase().addCustomItem(arg2, itemStack);
            send(sender, "admin-custom-item-added", "{name}", arg2);
        } else if (arg1.equalsIgnoreCase("removeCustomItem")) {
            if (arg2 == null) {
                send(sender, "admin-usage-remove-custom-item");
                return;
            }
            if (plugin.getDatabaseManager().getCustomItem(arg2) == null) {
                send(sender, "admin-item-not-found", "{name}", arg2);
                return;
            }

            plugin.getDatabase().deleteCustomItem(arg2);
            send(sender, "admin-custom-item-removed", "{name}", arg2);
        } else if (arg1.equalsIgnoreCase("customItemList")) {
            Map<String, ItemStack> customItems = plugin.getDatabaseManager().getCustomItems();
            if (customItems.isEmpty()) {
                send(sender, "admin-custom-items-empty");
                return;
            }

            send(sender, "admin-custom-items-title", "{count}", String.valueOf(customItems.size()));
            customItems.forEach((name, item) -> {
                String itemName = item.hasItemMeta() && item.getItemMeta().hasDisplayName()
                        ? item.getItemMeta().getDisplayName()
                        : item.getType().toString();
                send(sender, "admin-custom-item-list-entry", "{name}", name, "{item}", itemName);
            });
        } else if (arg1.equalsIgnoreCase("getCustomItem")) {
            if (arg2 == null) {
                send(sender, "admin-usage-get-custom-item");
                return;
            }
            if (!(sender instanceof Player)) {
                send(sender, "admin-players-only");
                return;
            }

            ItemStack itemStack = plugin.getDatabaseManager().getCustomItem(arg2);
            if (itemStack == null) {
                send(sender, "admin-item-not-found", "{name}", arg2);
                return;
            }

            ((Player) sender).getInventory().addItem(itemStack.clone());
            send(sender, "admin-custom-item-received", "{name}", arg2);
        } else if (arg1.equalsIgnoreCase("addPoints")) {
            if (arg2 == null || arg3 == null) {
                send(sender, "admin-usage-add-points");
                return;
            }
            if (!clanExists(arg2)) {
                send(sender, "admin-clan-not-found", "{clan}", arg2);
                return;
            }
            try {
                long pointsToAdd = Long.parseLong(arg3);
                long newPoints = plugin.getDatabase().getClanAdditionalPoints(arg2) + pointsToAdd;
                send(sender, "admin-points-added", "{points}", String.valueOf(pointsToAdd),
                        "{clan}", arg2, "{total}", String.valueOf(newPoints));
                LevelListener.handleLevelUP(arg2, pointsToAdd);
            } catch (NumberFormatException e) {
                send(sender, "admin-invalid-points");
            }
        }
    }

    private boolean clanExists(String clanName) {
        return plugin.getDatabase().getClans().stream().anyMatch(clan -> clan.equalsIgnoreCase(clanName));
    }

    private void send(CommandSender sender, String key, String... replacements) {
        String message = plugin.getLanguageManager().getMessagesConfig().getString(key);
        for (int i = 0; i < replacements.length; i += 2) {
            message = message.replace(replacements[i], replacements[i + 1]);
        }
        sender.sendMessage(StringUtility.getMessage(message));
    }
}
