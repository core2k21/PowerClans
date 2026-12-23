package me.katze.powerclans.manager;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class LevelManager {
    private final PowerClans plugin = PowerClans.getInstance();
    private File levelsFile;
    private FileConfiguration levelsConfig;

    public LevelManager() {
        load();
    }

    public void load() {
        levelsFile = new File(plugin.getDataFolder(), "levels.yml");

        if (!levelsFile.exists()) {
            FileConfiguration config = plugin.getConfig();
            ConfigurationSection section = config.getConfigurationSection("settings.levels");

            boolean hasLevels = false;
            if (section != null) {
                for (String key : section.getKeys(false)) {
                    if (key.startsWith("level-")) {
                        hasLevels = true;
                        break;
                    }
                }
            }

            if (hasLevels) {
                ConfigurationSection newSection = new YamlConfiguration().createSection("levels");

                for (String key : section.getKeys(false)) {
                    if (key.startsWith("level-")) {
                        ConfigurationSection levelData = section.getConfigurationSection(key);
                        if (levelData != null) {
                            newSection.set(key, levelData);
                        }
                    }
                }

                levelsConfig = new YamlConfiguration();
                levelsConfig.set("levels", newSection.getValues(false));
                try {
                    levelsConfig.save(levelsFile);
                } catch (IOException e) {
                    plugin.getLogger().severe(e.toString());
                }

                for (String key : new HashSet<>(section.getKeys(false))) {
                    if (key.startsWith("level-")) {
                        section.set(key, null);
                    }
                }
                plugin.saveConfig();
            } else {
                plugin.saveResource("levels.yml", false);
            }
        }

        levelsConfig = YamlConfiguration.loadConfiguration(levelsFile);
    }


    public int getClanLevel(String clan) {
        if (clan == null) return 1;

        DatabaseManager db = plugin.getDatabase();
        long points = db.getClanKills(clan) * plugin.getConfig().getLong("settings.levels.add-kill")
                + db.getClanMobKills(clan) * plugin.getConfig().getLong("settings.levels.add-mob-kill")
                + db.getClanBlocksBroken(clan) * plugin.getConfig().getLong("settings.levels.add-block-break")
                + db.getClanBlocksPlaced(clan) * plugin.getConfig().getLong("settings.levels.add-block-place")
                + db.getClanAdditionalPoints(clan);

        int level = 1;
        int maxLevel = findMaxLevel();
        for (int i = 1; i <= maxLevel; i++) {
            if (levelsConfig.contains("levels.level-" + i + ".need-points")) {
                int need = levelsConfig.getInt("levels.level-" + i + ".need-points");
                if (points >= need) level = i;
            }
        }
        return level;
    }

    public long getClanPoints(String clan) {
        if (clan == null) return 0;
        DatabaseManager db = plugin.getDatabase();
        return db.getClanKills(clan) * plugin.getConfig().getLong("settings.levels.add-kill")
                + db.getClanMobKills(clan) * plugin.getConfig().getLong("settings.levels.add-mob-kill")
                + db.getClanBlocksBroken(clan) * plugin.getConfig().getLong("settings.levels.add-block-break")
                + db.getClanBlocksPlaced(clan) * plugin.getConfig().getLong("settings.levels.add-block-place")
                + db.getClanAdditionalPoints(clan);
    }

    public List<String> getClansLevel() {
        List<String> clans = plugin.getDatabaseManager().getClans();
        Map<String, Integer> levels = new HashMap<>();
        for (String c : clans) levels.put(c, getClanLevel(c));
        clans.sort((a, b) -> Integer.compare(levels.get(b), levels.get(a)));
        return clans;
    }

    public double getMultiplying(int clanLevel) {
        int maxLevel = findMaxLevel();
        for (int i = Math.min(clanLevel, maxLevel); i >= 1; i--) {
            String path = "levels.level-" + i + ".multiplying-percent";
            if (levelsConfig.contains(path)) {
                return levelsConfig.getDouble(path, 0.0);
            }
        }
        return 0.0;
    }

    public void handlingClanChest(Inventory inv, String clanName) {
        int availableSlots = getChestSlotsForLevel(getClanLevel(clanName));
        ItemStack barrier = new ItemStack(Material.valueOf(plugin.getConfig().getString("settings.chest.block-item-type", "BARRIER")));
        ItemMeta meta = barrier.getItemMeta();
        meta.setDisplayName(StringUtility.getMessage(plugin.getLanguageManager().getMessagesConfig()
                .getString("chest.blocked-item")));
        barrier.setItemMeta(meta);
        
        // Блокируем все слоты после доступного количества
        for (int i = availableSlots; i < inv.getSize(); i++) {
            inv.setItem(i, barrier);
        }
    }

    public int getAvailableChestSlots(String clanName) {
        return getChestSlotsForLevel(getClanLevel(clanName));
    }

    public double getMultiplyingPercent(String clanName) {
        if (!plugin.getConfig().getBoolean("settings.bank.multiplying.enabled")) return 0;
        int clanLevel = getClanLevel(clanName);
        for (int i = clanLevel; i >= 1; i--) {
            String path = "levels.level-" + i + ".multiplying-percent";
            if (levelsConfig.contains(path)) {
                return levelsConfig.getDouble(path, 0);
            }
        }
        return 0;
    }


    public long getMaxBalance(int clanLevel) {
        for (int i = clanLevel; i >= 1; i--) {
            String path = "levels.level-" + i + ".max-balance";
            if (levelsConfig.contains(path)) {
                long maxBalance = levelsConfig.getLong(path, 0);
                // Возвращаем значение из конфига без дополнительных проверок
                return maxBalance;
            }
        }
        return 0;
    }

    public List<String> getLevelRewards(String clanName) {
        for (int i = getClanLevel(clanName); i >= 1; i--) {
            String path = "levels.level-" + i + ".rewards";
            if (levelsConfig.contains(path)) return levelsConfig.getStringList(path);
        }
        return Collections.emptyList();
    }

    public int getMaxMembers(int clanLevel) {
        for (int i = clanLevel; i >= 1; i--) {
            String path = "levels.level-" + i + ".max-members";
            if (levelsConfig.contains(path)) return levelsConfig.getInt(path, 0);
        }
        return 0;
    }

    public int findMaxLevel() {
        ConfigurationSection section = levelsConfig.getConfigurationSection("levels");
        if (section == null) return 1;
        return section.getKeys(false).stream()
                .filter(k -> k.startsWith("level-"))
                .mapToInt(k -> {
                    try {
                        return Integer.parseInt(k.substring(6));
                    } catch (NumberFormatException e) {
                        return -1;
                    }
                })
                .max().orElse(1);
    }

    private int getChestRowsForLevel(int clanLevel) {
        for (int i = clanLevel; i >= 1; i--) {
            String path = "levels.level-" + i + ".chest-rows";
            if (levelsConfig.contains(path)) return levelsConfig.getInt(path, 0);
        }
        return 0;
    }

    public List<String> getAvailableColors(String clanName) {
        int clanLevel = getClanLevel(clanName);
        Map<String, Integer> map = getAllColorToRequiredLevel();

        List<String> available = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (entry.getValue() <= clanLevel) {
                available.add(entry.getKey());
            }
        }
        return available;
    }

    public List<String> getPrefixColorsForLevel(int level) {
        String colorString = null;
        for (int i = 1; i <= level; i++) {
            String path = "levels.level-" + i + ".prefix-color";
            if (levelsConfig.contains(path)) {
                colorString = levelsConfig.getString(path);
            }
        }
        if (colorString == null) {
            return Collections.singletonList("GRAY");
        }
        return parseColors(colorString);
    }

    public Map<String, Integer> getAllColorToRequiredLevel() {
        Map<String, Integer> map = new LinkedHashMap<>();
        int max = findMaxLevel();

        for (int i = 1; i <= max; i++) {
            String path = "levels.level-" + i + ".prefix-color";
            if (!levelsConfig.contains(path)) continue;

            String colorString = levelsConfig.getString(path);
            List<String> colors = parseColors(colorString);

            for (String color : colors) {
                if (!map.containsKey(color) || i < map.get(color)) {
                    map.put(color, i);
                }
            }
        }
        return map;
    }

    private List<String> parseColors(String colors) {
        return Arrays.stream(colors.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private int getChestSlotsForLevel(int clanLevel) {
        for (int i = clanLevel; i >= 1; i--) {
            String path = "levels.level-" + i + ".chest-slots";
            if (levelsConfig.contains(path)) {
                int slots = levelsConfig.getInt(path, 0);
                if (slots > 0) {
                    return slots;
                }
            }
        }
        // Если chest-slots не указан, используем старый метод с chest-rows
        return getChestRowsForLevel(clanLevel) * 9;
    }
}