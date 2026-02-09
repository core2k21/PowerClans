package me.katze.powerclans.utility;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.katze.powerclans.PowerClans;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;
import java.util.logging.Logger;

public class PlaceholderHook extends PlaceholderExpansion {
    private FileConfiguration config = PowerClans.getInstance().getConfig();
    private static final Logger LOGGER = Logger.getLogger("PowerClans");
    private final PowerClans plugin;

    public PlaceholderHook(PowerClans plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getAuthor() {
        return "katze225";
    }

    @Override
    public String getIdentifier() {
        return "powerclans";
    }

    @Override
    public String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        String playerName = player.getName();

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(playerName);

        if (params.equalsIgnoreCase("clan_chat_name_colored")) {
            if (clanName == null) {
                return StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("settings.placeholders.clan-chat-name.not-found"));
            } else {
                return StringUtility.getMessage(
                        PowerClans.getInstance().getConfig().getString("settings.placeholders.clan-chat-name.found")
                                .replace("{name}", PowerClans.getInstance().getDatabase().getClanFormattedColorPrefix(clanName)
                                        + clanName)
                );
            }
        }

        if (params.startsWith("top_kills_")) {
            try {
                int top = Integer.parseInt(params
                        .replace("top_kills_", "")
                        .replace("_name", "")
                        .replace("_count", ""));
                List<String> killsList = PowerClans.getInstance().getDatabase().getClansKills();

                if (top < 1 || top > killsList.size()) return "-";

                String clan = killsList.get(top - 1);

                if (params.endsWith("_name")) {
                    return clan;
                } else {
                    return String.valueOf(PowerClans.getInstance().getDatabase().getClanKills(clan));
                }
            } catch (Exception exception) {
                return "-";
            }
        }

        if (params.startsWith("top_levels_")) {
            try {
                int top = Integer.parseInt(params
                        .replace("top_levels_", "")
                        .replace("_name", "")
                        .replace("_count", ""));
                List<String> clansLevel = PowerClans.getInstance().getLevelManager().getClansLevel();

                if (top < 1 || top > clansLevel.size()) return "-";

                String clan = clansLevel.get(top - 1);

                if (params.endsWith("_name")) {
                    return clan;
                } else {
                    return String.valueOf(PowerClans.getInstance().getLevelManager().getClanLevel(clan));
                }
            } catch (Exception exception) {
                return "-";
            }
        }

        if (clanName == null) {
            return StringUtility.getMessage(PowerClans.getInstance().PLACEHOLDER_CLAN_NOT_FOUND);
        }

        if (params.equalsIgnoreCase("pvp_status")) {
            return String.valueOf(PowerClans.getInstance().getDatabase().getForcePvp(clanName));
        }

        if (params.equalsIgnoreCase("clan_name")) {
            return clanName;
        }

        if (params.equalsIgnoreCase("clan_name_colored")) {
            return String.valueOf(StringUtility.getMessage(PowerClans.getInstance().getDatabase().getClanFormattedColorPrefix(clanName))
                    + clanName);
        }

        if (params.equalsIgnoreCase("clan_kills")) {
            return String.valueOf(PowerClans.getInstance().getDatabase().getClanKills(clanName));
        }

        if (params.equalsIgnoreCase("clan_color")) {
            return String
                    .valueOf(StringUtility.getMessage(PowerClans.getInstance().getDatabase().getClanFormattedColorPrefix(clanName)));
        }

        if (params.equalsIgnoreCase("clan_deaths")) {
            return String.valueOf(PowerClans.getInstance().getDatabase().getClanDeaths(clanName));
        }

        if (params.equalsIgnoreCase("clan_level")) {
            return String.valueOf(PowerClans.getInstance().getLevelManager().getClanLevel(clanName));
        }

        if (params.equalsIgnoreCase("clan_points")) {
            return String.valueOf(PowerClans.getInstance().getLevelManager().getClanPoints(clanName));
        }

        if (params.equalsIgnoreCase("clan_balance") || params.equalsIgnoreCase("clan_money")) {
            return String.valueOf(PowerClans.getInstance().getDatabase().getClanBalance(clanName));
        }
        
        return null;
    }
}