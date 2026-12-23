package me.katze.powerclans.command.base;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@CommandAlias("clan|clans|powerclans")
public class ClanBase extends BaseCommand {

    public static final Map<UUID, Long> cooldownMap = new HashMap<>();

    @Subcommand("base|home")
    @CommandPermission("powerclans.base")
    public void onBase(CommandSender sender) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;
        UUID uuid = player.getUniqueId();

        int cooldownSeconds = PowerClans.getInstance().getConfig().getInt("settings.base.cooldown");
        long currentTime = System.currentTimeMillis();
        long lastUsed = cooldownMap.getOrDefault(uuid, 0L);
        long timePassed = currentTime - lastUsed;

        if (timePassed < cooldownSeconds * 1000L) {
            long remaining = (cooldownSeconds * 1000L - timePassed) / 1000L;
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("base-cooldown")
                    .replace("{time}", String.valueOf(remaining))));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());
        if (clanName == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getClanBase(clanName) == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("base-not-found")));
            return;
        }

        cooldownMap.put(uuid, currentTime);
        player.teleport(PowerClans.getInstance().getDatabase().getClanBase(clanName));
        player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("base-teleport")));
    }
}
