package me.katze.powerclans.manager;

import me.katze.powerclans.PowerClans;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LevelManager {

    public int getClanLevel(String clan) {
        int kills = PowerClans.getInstance().getDatabase().getClanKills(clan);
        int deaths = PowerClans.getInstance().getDatabase().getClanDeaths(clan);

        if (kills == 0 && deaths == 0) {
            return 1;
        }

        int add_kills = PowerClans.getInstance().getConfig().getInt("settings.level.add-kill");
        int take_deaths = PowerClans.getInstance().getConfig().getInt("settings.level.take-death");
        int level_points = PowerClans.getInstance().getConfig().getInt("settings.level.level-points");

        int total_points = (kills * add_kills) - (deaths * take_deaths);

        if (total_points <= 0) {
            return 1;
        }

        int level = (total_points / level_points) + 1;
        int max_level = PowerClans.getInstance().getConfig().getInt("settings.level.max-level");

        if (level > max_level) {
            return max_level;
        }

        return level;
    }

    public List<String> getClansLevel() {
        List<String> clans = PowerClans.getInstance().getDatabase().getClans();

        Map<String, Integer> clanKillsMap = new HashMap<>();
        for (String clan : clans) {
            clanKillsMap.put(clan, PowerClans.getInstance().levelManager.getClanLevel(clan));
        }

        clans.sort((clan1, clan2) -> Integer.compare(clanKillsMap.get(clan2), clanKillsMap.get(clan1)));

        return clans;
    }
}
